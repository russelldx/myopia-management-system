package com.swpu.myopia_management.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.constant.UserVoucherStateEnum;
import com.swpu.myopia_management.constant.VoucherStateEnum;
import com.swpu.myopia_management.constant.VoucherTypeEnum;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.mapper.UserMapper;
import com.swpu.myopia_management.mapper.UserVoucherMapper;
import com.swpu.myopia_management.mapper.VoucherMapper;
import com.swpu.myopia_management.model.dto.ReceiveVoucherRequestDTO;
import com.swpu.myopia_management.model.entity.User;
import com.swpu.myopia_management.model.entity.UserVoucher;
import com.swpu.myopia_management.model.entity.Voucher;
import com.swpu.myopia_management.model.vo.UserVoucherVO;
import com.swpu.myopia_management.model.vo.VoucherVO;
import com.swpu.myopia_management.redis.RedisService;
import com.swpu.myopia_management.redis.key.VoucherPrefix;
import com.swpu.myopia_management.service.HospitalInfoService;
import com.swpu.myopia_management.service.UserVoucherService;
import com.swpu.myopia_management.service.VoucherService;
import com.swpu.myopia_management.util.SessionUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


/**
 * UserVoucherServiceImpl
 * 用户优惠券关联表服务实现类
 * @author russell
 * @date 2026/2/3
 * @deprecated 优惠券功能已废弃
 */
@Deprecated
@Service
@Slf4j
public class UserVoucherServiceImpl extends ServiceImpl<UserVoucherMapper, UserVoucher> implements UserVoucherService {

    @Resource
    private RedisService redisService;

    @Resource
    private VoucherMapper voucherMapper;

    @Resource
    private HospitalInfoService hospitalInfoService;

    @Resource
    private UserMapper userMapper;

    @Resource
    private RedissonClient redissonClient;

    @Resource
    private ApplicationContext applicationContext;

    @Resource
    private VoucherService voucherService;

    /**
     * 用户领取优惠券
     * @param requestDTO 优惠券ID
     */
    @Override
    public void receiveVoucher(ReceiveVoucherRequestDTO requestDTO) {
        // 查询家长剩余可领取次数
        User user = getUser();
//        Integer remainingCouponCount = user.getRemainingCouponCount();
//        if (remainingCouponCount == null || remainingCouponCount <= 0) {
//            throw new BusinessException("用户本月领取优惠券次数已到上限");
//        }
        // 检查该优惠券是否合法
        String voucherId = requestDTO.getVoucherId();
        String institutionId = requestDTO.getInstitutionId();
        Voucher voucher = null;
        List<VoucherVO> cache = redisService.getHashList(VoucherPrefix.getVoucher, institutionId, VoucherVO.class);
        if (CollectionUtil.isNotEmpty(cache)) {
            for (VoucherVO voucherVO : cache) {
                if (voucherVO.getId().equals(voucherId)) {
                    if (!voucherVO.getStatus().equals(VoucherStateEnum.AVAILABLE.getCode())) {
                        throw new BusinessException("该优惠券已失效");
                    }
                    voucher = BeanUtil.copyProperties(voucherVO, Voucher.class);
                }
            }
        } else {
            voucher = voucherMapper.selectById(voucherId);
        }
        if (voucher == null || !voucher.getStatus().equals(VoucherStateEnum.AVAILABLE.getCode())) {
            throw new BusinessException("该优惠券已失效");
        }
        // 判断优惠券设置的过期时间是否已过期，防止定时任务更新状态失败
        if (voucher.getValidEndDate().isBefore(LocalDate.now())) {
            voucherService.changeVoucherStatusToExpired(voucherId);
            throw new BusinessException("该优惠券已过期");
        }
        RLock lock = redissonClient.getLock(VoucherPrefix.getLock.getPrefix() + user.getId());
        boolean isLocked = lock.tryLock();
        if (!isLocked) {
            throw new BusinessException("请勿重复领取");
        }
        try {
            // 通过代理调用事务方法，确保锁释放时事务已提交
            UserVoucherService proxy = applicationContext.getBean(UserVoucherService.class);
            proxy.doReceiveVoucher(requestDTO.getInstitutionId(), user, voucher);
        } catch (BusinessException e) {
            throw e;
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }

    }

    private static User getUser() {
        User user = (User) SessionUtil.getUserInfo();
        if (user == null) {
            throw new BusinessException("请先获取用户当前登录信息");
        }
        return user;
    }

    /**
     * 实际领取优惠券的事务方法
     *
     * @param institutionId 机构ID
     * @param user          用户信息
     * @param voucher       优惠券
     */
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW)
    @Override
    public String doReceiveVoucher(String institutionId, User user, Voucher voucher) {
        String userVoucherId;
        // 查询用户是否有同类型的未使用优惠券 且 同类型优惠券数量是否超出数量限制
        check(getUserVoucherVOByDB(user.getId()), institutionId, voucher);
        // 领取优惠券
        userVoucherId = saveUserVoucher(user.getId(), voucher);
        // 减少用户剩余可领取次数
//        user.setRemainingCouponCount(user.getRemainingCouponCount() - 1);
        userMapper.updateById(user);
        // 刷新缓存
        redisService.delete(VoucherPrefix.getUserVoucher, user.getId());
        try {
            SessionUtil.setUserInfo(user);
        } catch (Exception e) {
            // 新用户注册时忽略该异常
        }
        return userVoucherId;
    }

    /**
     * 保存用户优惠券
     */
    private String saveUserVoucher(String userId, Voucher voucher) {
        UserVoucher userVoucher = UserVoucher.builder()
                .userId(userId)
                .voucherId(voucher.getId())
                .voucherCode(RandomUtil.randomString(50))
                .status(UserVoucherStateEnum.UNUSED.getCode())
                .receiveTime(LocalDateTime.now())
                .expireDate(voucher.getValidEndDate())
                .build();
        this.save(userVoucher);
        return userVoucher.getId();
    }

    /**
     * 检查用户是否有同类型的未使用优惠券 且 同类型优惠券数量是否超出数量限制
     * @param userVouchers 用户优惠券列表
     * @param institutionId 机构ID
     * @param voucher 优惠券
     */
    @Override
    public void check(List<UserVoucherVO> userVouchers, String institutionId, Voucher voucher) {
        int count = 0;
        boolean hasUnused = false;
        for (UserVoucherVO userVoucher : userVouchers) {
            if (userVoucher.getInstitutionId().equals(institutionId)) {
                if (userVoucher.getVoucherId().equals(voucher.getId())) {
                    // 同类型领取过的所有优惠券
                    count++;
                    if (userVoucher.getStatus().equals(UserVoucherStateEnum.UNUSED.getCode())) {
                        hasUnused = true;
                    }
                }
            }
        }
        if (count >= voucher.getMaxCouponCount()) {
            throw new BusinessException("该类型优惠券领取次数已到上限");
        }
        if (hasUnused) {
            throw new BusinessException("已领取过该优惠券，请先使用");
        }
    }

    /**
     * 获取用户优惠券列表
     * @param userId 用户ID
     * @return 优惠券列表
     */
    @Override
    public List<UserVoucherVO> getUserVouchers(String userId) {
        // 查缓存
        List<UserVoucherVO> userVouchers = redisService.getList(VoucherPrefix.getUserVoucher, userId, UserVoucherVO.class);
        if (CollectionUtil.isNotEmpty(userVouchers)) {
            return userVouchers;
        }
        // 数据库
        List<UserVoucherVO> list = getUserVoucherVOByDB(userId);
        redisService.setList(VoucherPrefix.getUserVoucher, userId, list);
        return list;
    }

    private List<UserVoucherVO> getUserVoucherVOByDB(String userId) {
        List<UserVoucher> vouchers = this.list(new LambdaQueryWrapper<UserVoucher>()
                .eq(UserVoucher::getUserId, userId)
                .orderByDesc(UserVoucher::getReceiveTime)
                .orderByAsc(UserVoucher::getStatus));
        List<UserVoucherVO> list = BeanUtil.copyToList(vouchers, UserVoucherVO.class);
        for (UserVoucherVO userVoucherVO : list) {
            userVoucherVO.setInstitutionId(voucherMapper.getInstitutionId(userVoucherVO.getVoucherId()));
            userVoucherVO.setType(voucherMapper.getVoucherType(userVoucherVO.getVoucherId()));
            String usedInstitutionId = userVoucherVO.getUsedInstitutionId();
            if (usedInstitutionId != null) {
                userVoucherVO.setUsedInstitutionName(hospitalInfoService.getInfo(usedInstitutionId).getName());
            }
        }
        return list;
    }

    /**
     * 用户查看优惠券
     * @return 优惠券列表
     */
    @Override
    public List<UserVoucherVO> viewVouchers() {
        User user = (User) SessionUtil.getUserInfo();
        if (user == null) {
            throw new BusinessException("请先获取用户当前登录信息");
        }
        String userId = user.getId();
        return getUserVouchers(userId);
    }


    /**
     * 新注册用户自动领取通用优惠券  或者 预约时如果没有指定优惠券，系统自动领取通用优惠券
     * @return 用户优惠券ID
     */
    @Override
    public String autoReceiveVoucher(User user) {
        if(user.getUserDetailType()==null||!user.getUserDetailType().equals(UserType.PARENT)){
            log.info("用户类型不是家长，无需自动领取通用优惠券，userId：{}", user.getId());
            return null;
        }
        // 查询通用优惠券
        String userVoucherId = null;
        try {
            Voucher voucher = voucherMapper.selectOne(new LambdaQueryWrapper<Voucher>()
                    .eq(Voucher::getType, VoucherTypeEnum.UNIVERSAL_COUPON.getCode())
                    .eq(Voucher::getStatus, VoucherStateEnum.FORBIDDEN.getCode())
                    .orderByDesc(Voucher::getCreatedAt)
                    .last("LIMIT 1"),false);
            if (voucher == null) {
                log.error("通用优惠券不存在");
            } else {
                UserVoucherService proxy = applicationContext.getBean(UserVoucherService.class);
                userVoucherId = proxy.doReceiveVoucher(voucher.getInstitutionId(), user, voucher);
                log.info("自动领取通用优惠券成功userId：{}，userVoucherId：{}", user.getId(), userVoucherId);
            }
        } catch (Exception e) {
            log.error("自动领取通用优惠券失败", e);
        }
        return userVoucherId;
    }
}
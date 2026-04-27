package com.swpu.myopia_management.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swpu.myopia_management.annotation.ChangeVoucherVOStatus;
import com.swpu.myopia_management.constant.UserVoucherStateEnum;
import com.swpu.myopia_management.constant.VoucherStateEnum;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.mapper.UserVoucherMapper;
import com.swpu.myopia_management.mapper.VoucherMapper;
import com.swpu.myopia_management.model.dto.SendCouponRequestDTO;
import com.swpu.myopia_management.model.entity.User;
import com.swpu.myopia_management.model.entity.UserVoucher;
import com.swpu.myopia_management.model.entity.Voucher;
import com.swpu.myopia_management.model.vo.VoucherVO;
import com.swpu.myopia_management.redis.RedisService;
import com.swpu.myopia_management.redis.key.VoucherPrefix;
import com.swpu.myopia_management.service.VoucherService;
import com.swpu.myopia_management.util.SessionUtil;
import com.swpu.myopia_management.util.TimeUtil;
import jakarta.annotation.Resource;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * VoucherServiceImpl
 * 公益券表服务实现类
 * @author russell
 * @date 2026/2/3
 * @deprecated 优惠券功能已废弃
 */
@Deprecated
@Service
public class VoucherServiceImpl extends ServiceImpl<VoucherMapper, Voucher> implements VoucherService {
    @Resource
    private RedisService redisService;

    @Resource
    private UserVoucherMapper userVoucherMapper;

    @Override
    public void sendCoupon(SendCouponRequestDTO requestDTO) {
        // 查询该机构是否有相同的优惠券(按类型)
        Voucher one = this.getOne(new LambdaQueryWrapper<Voucher>()
                .select(Voucher::getId)
                .eq(Voucher::getInstitutionId, requestDTO.getInstitutionId())
                .eq(Voucher::getType, requestDTO.getType())
                .eq(Voucher::getStatus, VoucherStateEnum.AVAILABLE.getCode()));
        // 有，直接更新
        Voucher voucher = BeanUtil.copyProperties(requestDTO, Voucher.class);
        User user = (User) SessionUtil.getUserInfo();
        if (user == null) {
            throw new BusinessException("请先获取用户当前登录信息");
        }
        voucher.setCreatedBy(user.getId());
        voucher.setStatus(VoucherStateEnum.AVAILABLE.getCode());
        voucher.setValidStartDate(LocalDate.now());
        voucher.setValidEndDate(TimeUtil.getLastDayOfMonth(LocalDate.now()));
        if (one != null) {
            voucher.setId(one.getId());
            this.updateById(voucher);
        } else {
            // 否则，插入
            this.save(voucher);
        }
        // 删除缓存
        redisService.delete(VoucherPrefix.getVoucher);
    }

    /**
     * 获取机构已发放公益券列表
     * @param institutionId 机构ID
     * @return 公益券列表
     */
    @Override
    @ChangeVoucherVOStatus
    public List<VoucherVO> getVouchers(String institutionId) {
        if (institutionId == null) {
            return getAllVouchers();
        }
        // 查缓存
        List<VoucherVO> vouchers = redisService.getHashList(VoucherPrefix.getVoucher, institutionId, VoucherVO.class);
        if (CollectionUtil.isNotEmpty(vouchers)) {
            return vouchers;
        }
        // 数据库
        List<Voucher> list = this.list(new LambdaQueryWrapper<Voucher>()
                .eq(Voucher::getInstitutionId, institutionId)
                .eq(Voucher::getStatus, VoucherStateEnum.AVAILABLE.getCode()));
        vouchers = BeanUtil.copyToList(list, VoucherVO.class);
        redisService.setHashList(VoucherPrefix.getVoucher, institutionId, vouchers);
        return vouchers;
    }

    /**
     * 获取所有公益券列表
     * @return 公益券列表
     */
    private List<VoucherVO> getAllVouchers() {
        List<VoucherVO> cache = new ArrayList<>();
        // 缓存中查询
        // 获得所有key
        Set<String> keys = redisService.getAllHashKey(VoucherPrefix.getVoucher, String.class);
        for (String key : keys) {
            List<VoucherVO> temp = redisService.getHashList(VoucherPrefix.getVoucher, key, VoucherVO.class);
            cache.addAll(temp);
        }
        if (CollectionUtil.isNotEmpty(cache)) {
            return cache;
        }
        // 数据库
        List<Voucher> voucherList = this.list(new LambdaQueryWrapper<Voucher>()
                .eq(Voucher::getStatus, VoucherStateEnum.AVAILABLE.getCode()));
        List<VoucherVO> vouchers = BeanUtil.copyToList(voucherList, VoucherVO.class);

        // 刷新缓存
        Map<String, List<VoucherVO>> map = vouchers.stream()
                .collect(Collectors.groupingBy(VoucherVO::getInstitutionId));
        for (String institutionId : map.keySet()) {
            redisService.setHashList(VoucherPrefix.getVoucher, institutionId, map.get(institutionId));
        }
        return vouchers;
    }

    /**
     * 更改优惠券状态为已过期
     * @param voucherId 优惠券ID
     */
    @Override
    @Async
    public void changeVoucherStatusToExpired(String voucherId) {
        Voucher voucher = this.getById(voucherId);
        if (voucher == null) {
            throw new BusinessException("优惠券不存在");
        }
        voucher.setStatus(VoucherStateEnum.EXPIRED.getCode());
        this.updateById(voucher);
        userVoucherMapper.update(new LambdaUpdateWrapper<UserVoucher>()
                .eq(UserVoucher::getVoucherId, voucherId)
                .set(UserVoucher::getStatus, UserVoucherStateEnum.INVALIDITY.getCode()));
        // 删除所有优惠券相关缓存
        redisService.delete(VoucherPrefix.getVoucher);
        redisService.deleteByPattern(VoucherPrefix.getUserVoucher);
        redisService.deleteByPattern(VoucherPrefix.getVoucherByAppointmentId);
    }
}
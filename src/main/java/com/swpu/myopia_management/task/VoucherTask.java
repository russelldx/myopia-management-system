package com.swpu.myopia_management.task;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.constant.UserVoucherStateEnum;
import com.swpu.myopia_management.constant.VoucherStateEnum;
import com.swpu.myopia_management.constant.VoucherTypeEnum;
import com.swpu.myopia_management.mapper.InstitutionMapper;
import com.swpu.myopia_management.mapper.UserMapper;
import com.swpu.myopia_management.mapper.UserVoucherMapper;
import com.swpu.myopia_management.mapper.VoucherMapper;
import com.swpu.myopia_management.model.entity.Institution;
import com.swpu.myopia_management.model.entity.User;
import com.swpu.myopia_management.model.entity.UserVoucher;
import com.swpu.myopia_management.model.entity.Voucher;
import com.swpu.myopia_management.redis.RedisService;
import com.swpu.myopia_management.redis.key.VoucherPrefix;
import com.swpu.myopia_management.util.TimeUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * VoucherTask
 * 优惠券状态定时任务
 * @author russell
 * @date 2026/2/11
 * @deprecated 优惠券功能已废弃，定时任务已停用
 */
@Deprecated
@Component
@Slf4j
public class VoucherTask {
    @Resource
    private UserMapper userMapper;

    @Resource
    private InstitutionMapper institutionMapper;

    @Resource
    private VoucherMapper voucherMapper;

    @Resource
    private UserVoucherMapper userVoucherMapper;

    @Resource
    private RedisService redisService;


//    @Value("${system.user.voucher}")
//    private Integer resetUserVoucherCount;

//    /**
//     * 重置用户可领取优惠券数量
//     * 每月1日0点10分执行
//     */
//    @Scheduled(cron = "0 10 0 1 * ?")
//    public void resetUserVoucherCount() {
//        log.info("线程{}重置用户每月可领取优惠券数量", Thread.currentThread().getName());
//        userMapper.update(new LambdaUpdateWrapper<User>()
//                .set(User::getRemainingCouponCount, resetUserVoucherCount)
//                .eq(User::getRole, UserType.PARENT));
//        List<User> usersPhone = getUserInfo();
//        for (User user : usersPhone) {
//            try {
//                if (StpUtil.isLogin(user.getPhone())) {
//                    User u = (User) StpUtil.getSessionByLoginId(user.getPhone()).get("userInfo");
//                    if (u != null) {
//                        u.setRemainingCouponCount(resetUserVoucherCount);
//                        StpUtil.getSessionByLoginId(user.getPhone()).set("userInfo", u);
//                    }
//                }
//            } catch (Exception e) {
//                log.warn("更新用户 {} 的 Session 失败: {}", user.getPhone(), e.getMessage());
//            }
//        }
//    }

    /**
     * 每月设置优惠券过期状态
     * 每月1日0点0分执行
     */
//    @Scheduled(cron = "0 0 0 1 * ?")
    public void setVoucherExpire() {
        log.info("线程{}设置优惠券过期状态", Thread.currentThread().getName());
        voucherMapper.update(new LambdaUpdateWrapper<Voucher>()
                .eq(Voucher::getStatus, VoucherStateEnum.AVAILABLE.getCode())
                .or(wrapper -> wrapper.eq(Voucher::getType, VoucherTypeEnum.UNIVERSAL_COUPON.getCode()))
                .set(Voucher::getStatus, VoucherStateEnum.EXPIRED.getCode()));
        redisService.delete(VoucherPrefix.getVoucher);

        userVoucherMapper.update(new LambdaUpdateWrapper<UserVoucher>()
                .eq(UserVoucher::getStatus, UserVoucherStateEnum.UNUSED.getCode())
                .set(UserVoucher::getStatus, UserVoucherStateEnum.INVALIDITY.getCode()));
        for (User user : getUserInfo()) {
            redisService.delete(VoucherPrefix.getUserVoucher, user.getId());
        }
    }

    /**
     * 获取家长信息
     */
    private List<User> getUserInfo() {
        return userMapper.selectList(new LambdaQueryWrapper<User>()
                .eq(User::getRole, UserType.PARENT)
                .select(User::getPhone, User::getId));
    }

    /**
     * 发送默认优惠券
     * 每月1日0点0分执行
     */
//    @Scheduled(cron = "0 0 0 1 * ?")
    public void sendDefaultCoupon() {
        log.info("系统定时发放默认优惠券");
        String institutionId = institutionMapper.selectOne(new LambdaQueryWrapper<Institution>()
                    .eq(Institution::getType, "其他")
                    .last("LIMIT 1")
                    .select(Institution::getId, Institution::getName))
                .getId();
        voucherMapper.insert(Voucher.builder()
                .institutionId(institutionId)
                .institutionName("系统")
                .name("通用优惠券")
                .type(VoucherTypeEnum.UNIVERSAL_COUPON.getCode())
                .description("系统自动赠送优惠券，可直接进行任意类型挂号")
                .maxCouponCount(1)
                .validStartDate(LocalDate.now())
                .validEndDate(TimeUtil.getLastDayOfMonth(LocalDate.now()))
                .usageRules("单次使用")
                .status(VoucherStateEnum.FORBIDDEN.getCode())
                .createdBy(null)
                .build());
        log.info("系统定时发放默认优惠券完成");
    }
}

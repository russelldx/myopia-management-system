package com.swpu.myopia_management.aop;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.constant.VoucherStateEnum;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.model.entity.User;
import com.swpu.myopia_management.model.entity.Voucher;
import com.swpu.myopia_management.model.vo.VoucherVO;
import com.swpu.myopia_management.service.UserVoucherService;
import com.swpu.myopia_management.util.SessionUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * ChangeVoucherVOStatusAspect
 * 更改优惠券VO中的可领取状态, 便于前端展示
 * @author russell
 * @date 2026/3/7
 * @deprecated 优惠券功能已废弃
 */
@Deprecated
@Aspect
@Component
@Slf4j
public class ChangeVoucherVOStatusAspect {

    @Resource
    private UserVoucherService userVoucherService;

    @Around("@annotation(com.swpu.myopia_management.annotation.ChangeVoucherVOStatus)")
    @SuppressWarnings("unchecked")
    public List<VoucherVO> changeStatus(ProceedingJoinPoint joinPoint) throws Throwable {
        List<VoucherVO> voucherVOList = (List<VoucherVO>) joinPoint.proceed();
        if (CollectionUtil.isEmpty(voucherVOList)) {
            return voucherVOList;
        }
        try {
            User user = (User) SessionUtil.getUserInfo();
            if (!UserType.PARENT.equals(user.getRole())) {
                // 非家长端用户，不进行优惠券状态更改
                return voucherVOList;
            }
            String userId = user.getId();
            for (VoucherVO voucherVO : voucherVOList) {
                // 检查用户是否有同类型的未使用优惠券 且 同类型优惠券数量是否超出数量限制
                try {
                    userVoucherService.check(userVoucherService.getUserVouchers(userId), voucherVO.getInstitutionId(), BeanUtil.toBean(voucherVO, Voucher.class));
                } catch (BusinessException e) {
                    voucherVO.setStatus(VoucherStateEnum.RECEIVED.getCode());
                }
            }

        } catch (Exception e) {
            log.warn("更改优惠券可领取状态失败，返回原始数据", e);
        }

        return voucherVOList;
    }
}

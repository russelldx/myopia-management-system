package com.swpu.myopia_management.constant;

import lombok.Getter;

/**
 * VoucherTypeEnum
 * 优惠券类型枚举
 * @author russell
 * @date 2026/2/3
 * @deprecated 优惠券功能已废弃
 */
@Deprecated
@Getter
public enum VoucherTypeEnum {
    CHECK_COUPON(1, "检查券"),
    TRAINING_COUPON(2, "训练券"),
    GOGGLE_COUPON(3, "配镜券"),
    COMPREHENSIVE_COUPON(4, "综合券"),
    // 通用券为系统每月自动生成，仅新用户发放（1张），可以预约检查和训练，其他用户只有在未领取指定优惠券时 进行预约 系统自动领取
    UNIVERSAL_COUPON(5, "通用券");

    private final int code;
    private final String description;

    VoucherTypeEnum(int code, String description) {
        this.code = code;
        this.description = description;
    }
}

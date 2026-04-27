package com.swpu.myopia_management.constant;

import lombok.Getter;

/**
 * VoucherStateEnum
 * 优惠券状态(1:可领取, 2:已过期, 3:已下架)
 * @author russell
 * @date 2026/2/3
 * @deprecated 优惠券功能已废弃
 */
@Deprecated
@Getter
public enum VoucherStateEnum {
    AVAILABLE(1, "可领取"),
    EXPIRED(2, "已过期"),
    OFF_SHELF(3, "已下架"),

    // 该状态仅用于前端页面展示, 实际不存入数据库
    RECEIVED(4, "已领取"),

    // 禁止领取, 该状态为系统发放的通用优惠券专属，禁止任何人手动领取，新用户注册时自动发放 或者 预约时没有指定优惠券 系统自动领取
    FORBIDDEN(5, "禁止领取");

    private final int code;
    private final String message;

    VoucherStateEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }
}

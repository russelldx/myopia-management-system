package com.swpu.myopia_management.constant;


import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 *  用户已优惠券状态
 * @deprecated 优惠券功能已废弃
 */
@Deprecated
@Getter
@AllArgsConstructor
public enum UserVoucherStateEnum {
    UNUSED(1, "未使用"),
    USED(2, "已使用"),
    INVALIDITY(3, "已失效");

    private final int code;
    private final String info;

}

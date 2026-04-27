package com.swpu.myopia_management.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 家长礼包状态枚举
 */
@Getter
@AllArgsConstructor
public enum ParentGiftStatusEnum {
    UNCLAIMED(1, "未领取"),
    CLAIMED(2, "已领取"),
    USED(3, "已使用"),
    INVALID(4, "已失效");

    private final int code;
    private final String info;

    /**
     * 根据code获取枚举
     */
    public static ParentGiftStatusEnum getByCode(int code) {
        for (ParentGiftStatusEnum value : values()) {
            if (value.getCode() == code) {
                return value;
            }
        }
        return null;
    }
}

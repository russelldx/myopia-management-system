package com.swpu.myopia_management.constant;


import lombok.Getter;

/**
 * 预约状态
 */
@Getter
public enum AppointmentStateEnum {
    WAITING(0, "待就诊"),
    IN_PROGRESS(1, "就诊中"),
    COMPLETED(2, "已就诊"),
    EXPIRED(3, "已过期"),
    CANCELLED(-1, "已取消");

    private final int code;
    private final String message;

    AppointmentStateEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }


}

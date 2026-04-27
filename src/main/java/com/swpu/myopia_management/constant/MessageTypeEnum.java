package com.swpu.myopia_management.constant;

import lombok.Getter;

/**
 * 消息类型枚举
 * 消息类型：1-配镜提醒 2-叫号通知 3-报告生成 4-复查提醒 5-视力预警 6-系统通知 7-意见反馈
 */
@Getter
public enum MessageTypeEnum {
    GOGGLE_REMINDER(1, "配镜提醒"),
    CALL_NUMBER_NOTICE(2, "叫号通知"),
    REPORT_GENERATION(3, "报告生成"),
    RECHECK_REMINDER(4, "复查提醒"),
    VISION_WARNING(5, "视力预警"),
    SYSTEM_NOTIFICATION(6, "系统通知"),
    FEEDBACK(7, "意见反馈");
    private final int code;
    private final String message;
    MessageTypeEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }
}

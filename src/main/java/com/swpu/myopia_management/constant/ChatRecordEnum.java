package com.swpu.myopia_management.constant;

import lombok.Getter;

/**
 * ChatRecordEnum
 * 聊天记录类型枚举
 * @author russell
 * @date 2026/3/25
 */
@Getter
public enum ChatRecordEnum {
    TEXT(1, "文本"),
    IMAGE(2, "图片");
    private final int code;
    private final String description;

    ChatRecordEnum(int code, String description) {
        this.code = code;
        this.description = description;
    }
}

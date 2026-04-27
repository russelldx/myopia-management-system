package com.swpu.myopia_management.constant;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * SourceTypeEnum
 * 号源类型枚举，用于家长端预约或医生放号类型
 * 
 * @author russell
 * @date 2026/1/28
 */
@Getter
@AllArgsConstructor
public enum SourceTypeEnum {

    /**
     * 常规检查
     */
    REGULAR_CHECK(1, "常规检查"),

    /**
     * 视功能训练
     */
    VISUAL_FUNCTION_TRAINING(2, "视功能训练"),

    /**
     * 通用类型
     */
    GENERAL_TYPE(3, "通用类型(用于放号)");

    @JsonValue
    private final Integer code;

    private final String description;

    /**
     * 根据代码获取枚举
     *
     * @param code 类型代码
     * @return 对应的枚举，如果不存在则返回null
     */
    public static SourceTypeEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (SourceTypeEnum type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }

    public static String getDescriptionByCode(Integer appointmentType) {
        return fromCode(appointmentType).getDescription();
    }
}

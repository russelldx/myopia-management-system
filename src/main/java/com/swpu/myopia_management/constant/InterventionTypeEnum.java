package com.swpu.myopia_management.constant;

import lombok.Getter;

/**
 * InterventionTypeEnum
 * 干预类型枚举
 * @author russell
 * @date 2026/2/5
 */
@Getter
public enum InterventionTypeEnum {
    INITIAL_INTERVENTION(1, "初诊方案"),
    REVISIT_ADJUSTMENT(2, "复诊调整");

    private final Integer code;
    private final String description;
    InterventionTypeEnum(Integer code, String description) {
        this.code = code;
        this.description = description;
    }


    public static InterventionTypeEnum of(Integer code) {
        for (InterventionTypeEnum value : InterventionTypeEnum.values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }

    // 根据代码获取描述
    public static String getDescriptionByCode(Integer code) {
        InterventionTypeEnum interventionTypeEnum = of(code);
        if (interventionTypeEnum == null) {
            return null;
        }
        return interventionTypeEnum.getDescription();
    }
}

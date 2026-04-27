package com.swpu.myopia_management.constant;

import lombok.Getter;

/**
 * TreatmentTypeEnum
 * 治疗类型枚举
 * @author russell
 * @date 2026/2/5
 */
@Getter
public enum TreatmentTypeEnum {
    OPTICAL_INTERVENTION(1, "光学干预"),
    DRUG_INTERVENTION(2, "药物干预"),
    VISUAL_TRAINING(3, "视觉训练"),
    ENVIRONMENTAL_INTERVENTION(4, "环境干预");

    private final Integer code;
    private final String description;
    TreatmentTypeEnum(Integer code, String description) {
        this.code = code;
        this.description = description;
    }
    public static TreatmentTypeEnum fromCode(Integer code) {
        for (TreatmentTypeEnum treatmentType : TreatmentTypeEnum.values()) {
            if (treatmentType.code.equals(code)) {
                return treatmentType;
            }
        }
        return null;
    }
    public static String getDescriptionByCode(Integer code) {
        return fromCode(code).getDescription();
    }
}

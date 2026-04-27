package com.swpu.myopia_management.constant;

import lombok.Getter;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * DiagnosisType
 * 诊断类型
 * @author russell
 * @date 2026/2/5
 */
@Getter
public enum DiagnosisType {

    MYOPIA_RESERVATION_INSUFFICIENT(1, "远视储备不足"),
    MYOPIA(2, "近视"),
    HYPEROPIA(3, "远视"),
    ASTIGMATISM(4, "散光"),
    AMBLYOPIA(5, "弱视");
    private final Integer code;
    private final String description;

    DiagnosisType(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static DiagnosisType fromCode(Integer code) {
        for (DiagnosisType diagnosisType : DiagnosisType.values()) {
            if (diagnosisType.code.equals(code)) {
                return diagnosisType;
            }
        }
        throw new IllegalArgumentException("Invalid code: " + code);
    }

    public static String getDescriptionByCode(Integer code) {
        return fromCode(code).getDescription();
    }

    /**
     * 根据代码集合字符串获取描述字符串
     * @param codes 代码集合字符串，多个代码用逗号分隔
     * @return 描述字符串，多个描述用逗号分隔
     */
    public static String getDescriptionsByCodes(String codes) {
        return Arrays.stream(codes.split(","))
                .map(code -> fromCode(Integer.parseInt(code)).getDescription())
                .collect(Collectors.joining(","));
    }
}

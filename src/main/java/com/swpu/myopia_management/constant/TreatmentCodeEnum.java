package com.swpu.myopia_management.constant;

import lombok.*;

import java.util.List;

/**
 * TreatmentCodeEnum
 * 治疗子方案编码枚举
 * @author russell
 * @date 2026/2/5
 */
@Getter
public enum TreatmentCodeEnum {
    // 光学干预（有近视）
    OPTICAL_SINGLE_LENS(1001, "单光镜片", TreatmentTypeEnum.OPTICAL_INTERVENTION, DefaultReviewRule.FRAME_GLASSES.getMessage(), DefaultRemark.FRAME_GLASSES, true, false),
    YOUNG_CONTROL_DF_LENS(1002, "青少年控制型镜片--离焦镜片", TreatmentTypeEnum.OPTICAL_INTERVENTION, DefaultReviewRule.FRAME_GLASSES.getMessage(), DefaultRemark.FRAME_GLASSES, true, false),
    YOUNG_CONTROL_POINT_DIFFUSION_LENS(1003, "青少年控制型镜片--点扩散技术镜片", TreatmentTypeEnum.OPTICAL_INTERVENTION, DefaultReviewRule.FRAME_GLASSES.getMessage(), DefaultRemark.FRAME_GLASSES, true, false),
    YOUNG_CONTROL_DOUBLE_CONTROL_LENS(1004, "青少年控制型镜片--双控镜片", TreatmentTypeEnum.OPTICAL_INTERVENTION, DefaultReviewRule.FRAME_GLASSES.getMessage(), DefaultRemark.FRAME_GLASSES, true, false),
    MULTI_FOCAL_LENS(1005, "多焦点镜片", TreatmentTypeEnum.OPTICAL_INTERVENTION, DefaultReviewRule.FRAME_GLASSES.getMessage(),DefaultRemark.FRAME_GLASSES, true, false),

    OK_LENS(1051, "接触镜--OK镜", TreatmentTypeEnum.OPTICAL_INTERVENTION, DefaultReviewRule.OK_LENS.getMessage(), DefaultRemark.CORNEAL_CONTACT_LENS, true, true),
    DISFOCUS_RGP(1052, "接触镜--离焦rgp", TreatmentTypeEnum.OPTICAL_INTERVENTION, DefaultReviewRule.DISFOCUS_RGP.getMessage(), DefaultRemark.CORNEAL_CONTACT_LENS, true, true),
    DISFOCUS_SOFT_LENS(1053, "接触镜--离焦软镜", TreatmentTypeEnum.OPTICAL_INTERVENTION, DefaultReviewRule.DISFOCUS_SOFT_LENS.getMessage(), DefaultRemark.CORNEAL_CONTACT_LENS, true, true),
    CORNEAL_MOLD(1054, "接触镜--巩膜镜", TreatmentTypeEnum.OPTICAL_INTERVENTION, DefaultReviewRule.CORNEAL_MOLD.getMessage(), DefaultRemark.CORNEAL_CONTACT_LENS, true, true),
    SOFT_LENS(1055, "接触镜--软镜", TreatmentTypeEnum.OPTICAL_INTERVENTION, DefaultReviewRule.SOFT_LENS.getMessage(), DefaultRemark.CORNEAL_CONTACT_LENS, true, true),

    // 光学干预（无近视）
    FLAT_YOUNG_CONTROL_DF_LENS(1101, "平光青少年控制型镜片--离焦镜片", TreatmentTypeEnum.OPTICAL_INTERVENTION, DefaultReviewRule.FRAME_GLASSES.getMessage(), DefaultRemark.FRAME_GLASSES, false, false),
    FLAT_YOUNG_CONTROL_POINT_DIFFUSION_LENS(1102, "平光青少年控制型镜片--点扩散技术镜片", TreatmentTypeEnum.OPTICAL_INTERVENTION, DefaultReviewRule.FRAME_GLASSES.getMessage(), DefaultRemark.FRAME_GLASSES, false, false),
    FLAT_YOUNG_CONTROL_DOUBLE_CONTROL_LENS(1103, "平光青少年控制型镜片--双控镜片", TreatmentTypeEnum.OPTICAL_INTERVENTION, DefaultReviewRule.FRAME_GLASSES.getMessage(), DefaultRemark.FRAME_GLASSES, false, false),

    // 药物干预
    LOW_CONCENTRATION_ATROPINE_DROP_0_01(1201, "低浓度阿托品滴眼液0.01%", TreatmentTypeEnum.DRUG_INTERVENTION, DefaultReviewRule.NULL.getMessage(), DefaultRemark.LOW_CONCENTRATION_ATROPINE_DROP),
    LOW_CONCENTRATION_ATROPINE_DROP_0_02(1202, "低浓度阿托品滴眼液0.02%", TreatmentTypeEnum.DRUG_INTERVENTION, DefaultReviewRule.NULL.getMessage(), DefaultRemark.LOW_CONCENTRATION_ATROPINE_DROP),
    LOW_CONCENTRATION_ATROPINE_DROP_0_05(1203, "低浓度阿托品滴眼液0.05%", TreatmentTypeEnum.DRUG_INTERVENTION, DefaultReviewRule.NULL.getMessage(), DefaultRemark.LOW_CONCENTRATION_ATROPINE_DROP),
    DIBUTAMINE_MIST(1251, "地巴唑雾化", TreatmentTypeEnum.DRUG_INTERVENTION, DefaultReviewRule.NULL.getMessage(), DefaultRemark.DIBUTAMINE_MIST),

    // 视觉训练
    ACCOMMODATION_TRAINING(1301, "调节训练", TreatmentTypeEnum.VISUAL_TRAINING, DefaultReviewRule.NULL.getMessage(), DefaultRemark.VISUAL_TRAINING),
    SPREAD_TRAINING(1302, "散开训练", TreatmentTypeEnum.VISUAL_TRAINING, DefaultReviewRule.NULL.getMessage(), DefaultRemark.VISUAL_TRAINING),
    CONVERGENCE_TRAINING(1303, "集合训练", TreatmentTypeEnum.VISUAL_TRAINING, DefaultReviewRule.NULL.getMessage(), DefaultRemark.VISUAL_TRAINING),
    SCAN_TRAINING(1304, "扫视训练", TreatmentTypeEnum.VISUAL_TRAINING, DefaultReviewRule.NULL.getMessage(), DefaultRemark.VISUAL_TRAINING),
    STEREOPSIS_TRAINING(1305, "立体视训练", TreatmentTypeEnum.VISUAL_TRAINING, DefaultReviewRule.NULL.getMessage(), DefaultRemark.VISUAL_TRAINING),
    SUPPRESSION_TRAINING(1306, "脱抑制训练", TreatmentTypeEnum.VISUAL_TRAINING, DefaultReviewRule.NULL.getMessage(), DefaultRemark.VISUAL_TRAINING),
    FINE_MOTOR_TRAINING(1307, "精细目力训练", TreatmentTypeEnum.VISUAL_TRAINING, DefaultReviewRule.NULL.getMessage(), DefaultRemark.VISUAL_TRAINING),

    // 环境干预
    ENVIRONMENT_INTERVENTION_1(1401, "增加户外活动；调整用眼习惯，遵循“20-20-20”法则；保持正确读写姿势；减少电子产品使用时间；保证充足睡眠；均衡饮食，少吃甜食和油炸食品", TreatmentTypeEnum.ENVIRONMENTAL_INTERVENTION, DefaultReviewRule.NULL.getMessage(), DefaultRemark.DIBUTAMINE_MIST),
    ENVIRONMENT_INTERVENTION_2(1402, "避免不良动作：不要揉眼、眯眼或歪头视物", TreatmentTypeEnum.ENVIRONMENTAL_INTERVENTION, DefaultReviewRule.NULL.getMessage(), DefaultRemark.ENVIRONMENTAL_INTERVENTION);

    private final Integer code;
    // 方案名称
    private final String name;
    // 所属方案类型
    private final TreatmentTypeEnum treatmentTypeEnum;
    // 复查规则
    private final String reviewRule;
    // 默认注意事项（可医生补充）
    private final String defaultRemark;

    // 是否是近视眼镜
    private final Boolean isMyopiaGlasses;

    // 是否是接触镜
    private final Boolean isContactLens;

    TreatmentCodeEnum(Integer code, String name, TreatmentTypeEnum treatmentTypeEnum, String reviewRule, String defaultRemark, Boolean isMyopiaGlasses, Boolean isContactLens) {
        this.code = code;
        this.name = name;
        this.treatmentTypeEnum = treatmentTypeEnum;
        this.reviewRule = reviewRule;
        this.defaultRemark = defaultRemark;
        this.isMyopiaGlasses = isMyopiaGlasses;
        this.isContactLens = isContactLens;
    }

    TreatmentCodeEnum(Integer code, String name, TreatmentTypeEnum treatmentTypeEnum, String reviewRule, String defaultRemark) {
        this.code = code;
        this.name = name;
        this.treatmentTypeEnum = treatmentTypeEnum;
        this.reviewRule = reviewRule;
        this.defaultRemark = defaultRemark;
        this.isContactLens = null;
        this.isMyopiaGlasses = null;
    }

    public static String getNameByCode(Integer code) {
        for (TreatmentCodeEnum treatmentCodeEnum : TreatmentCodeEnum.values()) {
            if (treatmentCodeEnum.code.equals(code)) {
                return treatmentCodeEnum.name;
            }
        }
        return null;
    }
    public static String getNameByCode(String code) {
        return getNameByCode(Integer.parseInt(code));
    }


    public static TreatmentCodeEnum getEnumByCode(Integer code) {
        for (TreatmentCodeEnum treatmentCodeEnum : TreatmentCodeEnum.values()) {
            if (treatmentCodeEnum.code.equals(code)) {
                return treatmentCodeEnum;
            }
        }
        return null;
    }

    /**
     * 校验是否是同一类型的代码
     */
    public static boolean isSameType(List<Integer> list, TreatmentTypeEnum treatmentTypeEnum) {
        for (Integer i : list) {
            TreatmentCodeEnum codeEnum = getEnumByCode(i);
            if (codeEnum == null || codeEnum.getTreatmentTypeEnum() != treatmentTypeEnum) {
                return false;
            }
        }
        return true;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Node {
        private String name;
        private String treatmentType;
        private String reviewRule;
        private String defaultRemark;
    }

    /**
     * 默认注意事项
     */
    public static class DefaultRemark {
        // 镜框眼睛类
        public static final String FRAME_GLASSES = """
                双手取戴，使用清水冲洗眼镜，可加入适量洗洁精清洗，清洗后用镜布擦干眼镜。
                平时避免干擦镜片，避免高温潮湿，避免使用酒精擦洗镜片，以免镜片膜层受损、镜架变形或腐蚀。
                初戴新眼镜时，可能会出现头晕、视物变形等不适，一般需适应1-2周。若长时间不适，请及时联系工作人员复查调整。""";

        // 角膜接触类
        public static final String CORNEAL_CONTACT_LENS = """
                佩戴和摘取镜片前，务必用肥皂和流动水彻底洗手，并擦干；
                佩戴前仔细确认镜片左右，避免戴反；
                佩戴期间严格遵医嘱复查，以便及时发现眼部问题并调整控制方案;
                若出现眼红、眼痛、流泪、视物模糊、异物感等不适，应立即停戴，并及时联系工作人员就医，避免自行处理导致病情加重。""";

        // 低浓度阿托品滴眼液
        public static final String LOW_CONCENTRATION_ATROPINE_DROP = """
                （1）留意是否出现畏光、视近模糊、眼部刺痛、过敏等症状，轻微不适可暂时观察，严重或持续不适需及时就医。
                （2）用药后瞳孔扩大，外出时建议佩戴太阳镜，减少强光刺激。
                （3）必须在医生指导下使用，不可自行调整剂量或停药
                （4）遵医嘱复查，监测近视进展和药物效果，医生会根据情况调整方案。""";
        // 地巴唑雾化
        public static final String DIBUTAMINE_MIST = DefaultRemark.NULL;

        // 视觉训练
        public static final String VISUAL_TRAINING = """
                坚持训练频率；
                视功能训练不能替代良好的用眼习惯。训练期间仍需保证良好用眼习惯。
                坚持长期维护：即使症状缓解，也需按医嘱完成巩固训练，避免突然停止导致视功能反弹。""";

        // 环境干预
        public static final String ENVIRONMENTAL_INTERVENTION = DefaultRemark.NULL;
        public static final String NULL = "";
    }


    /**
     * 默认复查规则
     */
    @Getter
    public enum DefaultReviewRule {
        // 镜框眼镜类
        FRAME_GLASSES(1, "取镜后第一个月复查，后续2-3个月复查一次"),

        // OK镜
        OK_LENS(2, "戴镜的第一天，一周，二周，一个月，后续无异常2-3个月复查，有异常及时复诊"),

        // 离焦rgp
        DISFOCUS_RGP(3, "戴镜的第一周，一个月，后续无异常2-3个月复查，有异常及时复诊"),

        // 离焦软镜
        DISFOCUS_SOFT_LENS(4, "戴镜的第一周，一个月，后续无异常2-3个月复查，有异常及时复诊"),

        // 巩膜镜
        CORNEAL_MOLD(5, "戴镜的第一周，一个月，后续无异常2-3个月复查，有异常及时复诊"),

        // 软镜
        SOFT_LENS(6, "戴镜一个月，后续无异常2-3个月复查，有异常及时复诊"),

        // 1-2个月定期
        ONE_TO_TWO_MONTHS(7, "建议1-2个月定期复查"),

        // 2-3个月定期
        TWO_TO_THREE_MONTHS(8, "建议2-3个月定期复查"),

        // 3-6个月定期
        THREE_TO_SIX_MONTHS(9, "建议3-6个月定期复查"),

        NULL(10, "不复查");

        private final Integer code;
        private final String message;

        DefaultReviewRule(Integer code, String message) {
            this.code = code;
            this.message = message;
        }
        public static String getMessageByCode(Integer code) {
            for (DefaultReviewRule defaultReviewRule : DefaultReviewRule.values()) {
                if (defaultReviewRule.code.equals(code)) {
                    return defaultReviewRule.message;
                }
            }
            return null;
        }
    }
}

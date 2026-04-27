package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Schema(description = "结构化干预方案VO, 参考《头版文字》结构")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StructuredInterventionVO {

    @Schema(description = "方案条目列表")
    private List<PlanItemVO> planItems;

    @Schema(description = "诊断及建议")
    private DiagnosisSuggestionVO diagnosisSuggestion;

    @Schema(description = "复查时间")
    private String reviewTime;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PlanItemVO {
        @Schema(description = "序号")
        private Integer index;

        @Schema(description = "方案名称")
        private String name;

        @Schema(description = "使用说明/注意事项")
        private String remark;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DiagnosisSuggestionVO {
        @Schema(description = "诊断类型列表")
        private List<String> diagnosisTypes;

        @Schema(description = "光学干预")
        private OpticalInterventionVO opticalIntervention;

        @Schema(description = "药物干预")
        private DrugInterventionVO drugIntervention;

        @Schema(description = "视觉训练")
        private VisualTrainingVO visualTraining;

        @Schema(description = "环境干预")
        private EnvironmentalInterventionVO environmentalIntervention;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OpticalInterventionVO {
        @Schema(description = "是否启用")
        private Boolean enabled;

        @Schema(description = "框架眼镜列表")
        private List<String> frameGlasses;

        @Schema(description = "接触镜列表")
        private List<String> contactLenses;

        @Schema(description = "青少年控制型镜片列表")
        private List<String> controlLenses;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DrugInterventionVO {
        @Schema(description = "是否启用")
        private Boolean enabled;

        @Schema(description = "药物列表")
        private List<DrugItemVO> drugs;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DrugItemVO {
        @Schema(description = "药物名称")
        private String name;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VisualTrainingVO {
        @Schema(description = "是否启用")
        private Boolean enabled;

        @Schema(description = "训练项目列表")
        private List<String> trainingItems;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EnvironmentalInterventionVO {
        @Schema(description = "是否启用")
        private Boolean enabled;

        @Schema(description = "环境干预项目列表")
        private List<String> items;
    }
}
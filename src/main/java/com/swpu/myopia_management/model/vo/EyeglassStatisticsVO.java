package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 配镜统计VO
 */
@Data
@Schema(description = "配镜统计信息")
public class EyeglassStatisticsVO {

    @Schema(description = "患者ID")
    private String patientId;

    @Schema(description = "总配镜次数")
    private Integer totalRecords;

    @Schema(description = "最近一次配镜日期")
    private LocalDateTime lastPrescriptionDate;

    @Schema(description = "平均更换周期(月)")
    private BigDecimal averageReplacementCycle;

    @Schema(description = "最常使用的镜片类型")
    private String mostCommonLensType;

    @Schema(description = "累计花费")
    private BigDecimal totalSpent;

    @Schema(description = "右眼最新度数")
    private String latestRightPrescription;

    @Schema(description = "左眼最新度数")
    private String latestLeftPrescription;

    @Schema(description = "建议下次检查时间")
    private LocalDateTime suggestedNextCheck;
}
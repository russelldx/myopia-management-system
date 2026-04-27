package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * InterventionVO
 * 干预记录查询VO
 * @author russell
 * @date 2026/2/8
 */
@Schema(description = "干预记录查询 VO")
@Data
public class InterventionVO {
    @Schema(description = "主键 ID")
    private String id;

    @Schema(description = "医院名")
    private String institutionName;

    @Schema(description = "负责医生")
    private String doctorSignature;

    @Schema(description = "干预类型(初诊方案，复诊调整)")
    private String planType;

    @Schema(description = "诊断建议(纯文本)")
    private String diagnosis;

    @Schema(description = "结构化诊断建议(新版推荐)")
    private StructuredInterventionVO structuredDiagnosis;

    @Schema(description = "轴率比计算")
    private BigDecimal axisRatioCalculation;

    @Schema(description = "视功能诊断")
    private String visualFunctionDiagnosis;

    @Schema(description = "创建时间")
    private LocalDate planDate;

    @Schema(description = "下次复查时间")
    private LocalDate nextReviewDate;

    @Schema(description = "复查规则")
    private String reviewRule;
}

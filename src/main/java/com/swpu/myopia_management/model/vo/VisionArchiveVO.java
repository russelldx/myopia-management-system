package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 视光档案查询响应VO
 */
@Data
@Schema(description = "视光档案查询响应对象")
public class VisionArchiveVO {

    @Schema(description = "档案ID")
    private String id;

    @Schema(description = "学生ID")
    private String studentId;

    @Schema(description = "学生姓名")
    private String studentName;

    @Schema(description = "患者姓名")
    private String patientName;

    @Schema(description = "患者ID")
    private String patientId;

    @Schema(description = "检查日期")
    private LocalDate examinationDate;

    // 视力检查数据
    @Schema(description = "右眼裸眼远视力")
    private BigDecimal odUncorrectedDistant;

    @Schema(description = "左眼裸眼远视力")
    private BigDecimal osUncorrectedDistant;

    @Schema(description = "右眼裸眼近视力")
    private BigDecimal odUncorrectedNear;

    @Schema(description = "左眼裸眼近视力")
    private BigDecimal osUncorrectedNear;

    @Schema(description = "右眼戴镜视力")
    private BigDecimal odCorrectedVision;

    @Schema(description = "左眼戴镜视力")
    private BigDecimal osCorrectedVision;

    // 屈光检查数据
    @Schema(description = "右眼球镜度数")
    private BigDecimal odSphere;

    @Schema(description = "左眼球镜度数")
    private BigDecimal osSphere;

    @Schema(description = "右眼柱镜度数")
    private BigDecimal odCylinder;

    @Schema(description = "左眼柱镜度数")
    private BigDecimal osCylinder;

    @Schema(description = "右眼轴位")
    private Integer odAxis;

    @Schema(description = "左眼轴位")
    private Integer osAxis;

    // 眼轴长度数据
    @Schema(description = "右眼眼轴长度")
    private BigDecimal odAxialLength;

    @Schema(description = "左眼眼轴长度")
    private BigDecimal osAxialLength;

    // 角膜曲率数据
    @Schema(description = "右眼角膜K1值")
    private BigDecimal odK1;

    @Schema(description = "左眼角膜K1值")
    private BigDecimal osK1;

    @Schema(description = "右眼角膜K2值")
    private BigDecimal odK2;

    @Schema(description = "左眼角膜K2值")
    private BigDecimal osK2;

    // 其他检查数据
    @Schema(description = "眼压(mmHg)")
    private BigDecimal intraocularPressure;

    @Schema(description = "诊断结果")
    private String diagnosis;

    @Schema(description = "处理建议")
    private String recommendations;

    @Schema(description = "检查医生")
    private String examiner;

    @Schema(description = "备注")
    private String remarks;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
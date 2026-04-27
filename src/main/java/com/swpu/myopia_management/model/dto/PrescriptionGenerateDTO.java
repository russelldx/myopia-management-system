package com.swpu.myopia_management.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 生成配镜处方DTO
 * 用于根据检查结果生成配镜处方
 *
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionGenerateDTO {

    /**
     * 患者ID
     */
    private String patientId;

    /**
     * 右眼球镜
     */
    private BigDecimal rightSphere;

    /**
     * 右眼柱镜
     */
    private BigDecimal rightCylinder;

    /**
     * 右眼轴向
     */
    private Integer rightAxis;

    /**
     * 右眼矫正视力
     */
    private String rightVisualAcuity;

    /**
     * 右眼ADD
     */
    private BigDecimal rightAdd;

    /**
     * 左眼球镜
     */
    private BigDecimal leftSphere;

    /**
     * 左眼柱镜
     */
    private BigDecimal leftCylinder;

    /**
     * 左眼轴向
     */
    private Integer leftAxis;

    /**
     * 左眼矫正视力
     */
    private String leftVisualAcuity;

    /**
     * 左眼ADD
     */
    private BigDecimal leftAdd;
}
package com.swpu.myopia_management.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 干预治疗方案主表
 */
@Data
@TableName(value = "treatment_plan")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TreatmentPlan {
    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 患者ID，关联患者表
     */
    private String patientId;

    /**
     * 医疗机构ID
     */
    private String institutionId;

    /**
     * 预约记录ID
     */
    private String appointmentScheduleId;

    /**
     * 方案制定日期
     */
    private LocalDate planDate;

    /**
     * 方案类型(1:初诊方案,2:复诊调整)
     */
    private Integer planType;

    /**
     * 诊断类型：1-远视储备不足 2-近视 3-远视 4-散光 5-弱视
     */
    private String diagnosisTypes;

    /**
     * 结构化诊断建议(JSON格式)
     */
    private String structuredDiagnosis;


    /**
     * 诊断建议
     */
    private String diagnosis;

    /**
     * 轴率比计算结果
     */
    private BigDecimal axisRatioCalculation;

    /**
     * 视功能诊断
     */
    private String visualFunctionDiagnosis;

    /**
     * 负责医师/视光师
     */
    private String doctorSignature;

    /**
     * 下次复查日期(自动生成)
     */
    private LocalDate nextReviewDate;

    /**
     * 复查规则
     */
    private String reviewRule;

    /**
     * 创建时间
     */
    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
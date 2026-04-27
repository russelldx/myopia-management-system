package com.swpu.myopia_management.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 眼轴记录表
 */
@Data
@TableName(value = "growth_record")
public class GrowthRecord {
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
     * 记录日期
     */
    private LocalDate recordDate;

    /**
     * 身高(cm)
     */
    private BigDecimal height;

    /**
     * 头围(cm)
     */
    private BigDecimal headCircumference;

    /**
     * 右眼眼轴长度(mm)
     */
    private BigDecimal odAxialLength;

    /**
     * 左眼眼轴长度(mm)
     */
    private BigDecimal osAxialLength;

    /**
     * 详情：处方更换、联合防控方案、换片等
     */
    private String details;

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
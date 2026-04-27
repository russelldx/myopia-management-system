package com.swpu.myopia_management.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 学校医院关联表
 */
@Data
@TableName(value = "school_hospital_relation")
public class SchoolHospitalRelation {
    /**
     * 关联ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 学校机构ID
     */
    private String schoolId;

    /**
     * 医院机构ID
     */
    private String hospitalId;

    /**
     * 合作类型
     */
    private String cooperationType;

    /**
     * 合作状态
     */
    private String cooperationStatus;

    /**
     * 合作开始日期
     */
    private LocalDate startDate;

    /**
     * 合作结束日期
     */
    private LocalDate endDate;

    /**
     * 合作描述
     */
    private String description;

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
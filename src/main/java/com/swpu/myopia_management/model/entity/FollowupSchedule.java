package com.swpu.myopia_management.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 复查计划表
 */
@Data
@TableName(value = "followup_schedule")
public class FollowupSchedule {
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
     * 治疗类型
     */
    private String treatmentType;

    /**
     * 首次复查时间安排
     */
    private String initialFollowup;

    /**
     * 常规复查周期
     */
    private String routineFollowup;

    /**
     * 特殊情况处理建议
     */
    private String specialInstructions;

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
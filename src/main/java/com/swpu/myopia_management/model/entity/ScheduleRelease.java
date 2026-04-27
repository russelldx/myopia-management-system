package com.swpu.myopia_management.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 放号信息表
 */
@Data
@TableName(value = "schedule_release")
public class ScheduleRelease {
    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 医院ID，关联机构表
     */
    @TableField(value = "institution_id")
    private String institutionId;

    /**
     * 业务类型（1-常规检查，2-训练, 3-通用类型）
     */
    private Integer type = 3;

    /**
     * 放号日期
     */
    private LocalDate releaseDate;

    /**
     * 时间段
     */
    private Integer timeSlot;

    /**
     * 剩余号源数量
     */
    private Integer availableSlots;

    /**
     * 最大号源数量
     */
    private Integer maxSlots;

    /**
     * 是否有效
     */
    private Boolean isActive;

    /**
     * 创建时间
     */
    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT, value = "created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE, value = "updated_at")
    private LocalDateTime updatedAt;
}
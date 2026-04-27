package com.swpu.myopia_management.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预约挂号信息表
 */
@Data
@TableName(value = "appointment_schedule")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointmentSchedule {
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
     * 预约日期（冗余字段，便于查询）
     */
    private LocalDate scheduleDate;

    /**
     * 时间段（冗余字段，便于查询）
     */
    private Integer timeSlot;

    /**
     * 预约类型
     */
    private Integer appointmentType;

    /**
     * 是否初诊
     */
    private Boolean isFirstVisit;

    /**
     * 医疗机构id
     */
    private String institutionId;

    /**
     * 预约状态
     * 0-待就诊，1-就诊中，2-已就诊，-1-已取消
     */
    private Integer status;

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

    /**
     * 外键，关联放号信息表id
     */
    private String releaseId;
}
package com.swpu.myopia_management.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 医生表
 */
@Data
@TableName(value = "doctor")
public class Doctor {
    /**
     * 医生ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 所属院区/机构ID
     */
    private String institutionId;

    /**
     * 姓名
     */
    private String name;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 性别
     */
    private String gender;

    /**
     * 职称
     */
    private String title;

    /**
     * 专业方向
     */
    private String specialty;

    /**
     * 执业证书编号
     */
    private String licenseNumber;

    /**
     * 所属科室
     */
    private String department;

    /**
     * 工作年限
     */
    private Integer workYears;

    /**
     * 医生简介
     */
    private String introduction;

    /**
     * 状态
     */
    private String status;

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

    /**
     * 逻辑删除标志（0-未删除，1-已删除）
     */
    @TableField
    private Integer deleted;
}
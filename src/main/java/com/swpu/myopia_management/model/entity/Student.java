package com.swpu.myopia_management.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 学生基本信息表
 */
@Data
@TableName(value = "students")
public class Student {
    /**
     * 雪花ID字符串
     */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 省份
     */
    private String province;

    /**
     * 城市
     */
    private String city;

    /**
     * 学校 ID
     */
    private String schoolId;
    
    /**
     * 学校名称
     */
    private String schoolName;
    
    /**
     * 姓名
     */
    private String name;

    /**
     * 性别
     */
    private String gender;

    /**
     * 出生日期
     */
    private LocalDate birthDate;

    /**
     * 班级
     */
    private String className;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 家长姓名
     */
    private String parentName;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 取消预约次数
     */
    private Integer cancelCount;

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
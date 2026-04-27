package com.swpu.myopia_management.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 视力档案主表
 */
@Data
@TableName(value = "vision_archive")
public class VisionArchive {
    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 患者 ID，关联患者表
     */
    private String patientId;

    /**
     * 患者姓名（从 Patient 表或 Student 表获取）
     */
    @TableField(exist = false)
    private String patientName;

    /**
     * 性别（从 Patient 表或 Student 表获取）
     */
    @TableField(exist = false)
    private String gender;

    /**
     * 年龄（根据出生日期计算）
     */
    @TableField(exist = false)
    private Integer age;

    /**
     * 出生日期（从 Patient 表或 Student 表获取）
     */
    @TableField(exist = false)
    private LocalDate birthDate;

    /**
     * 家长电话（从 Parent 表获取）
     */
    @TableField(exist = false)
    private String parentPhone;

    /**
     * 学校名称（从 Institution 表获取）
     */
    @TableField(exist = false)
    private String schoolName;

    /**
     * 班级（从 Patient 表或 Student 表获取）
     */
    @TableField(exist = false)
    private String className;

    /**
     * 档案编号
     */
    private String archiveNumber;

    /**
     * 最后检查日期
     */
    private LocalDate lastCheckupDate;

    /**
     * 下次随访日期
     */
    private LocalDate nextFollowupDate;

    /**
     * 家族近视史 - 父亲是否近视
     */
    @TableField("father_myopia")
    private Boolean fatherMyopia;

    /**
     * 家族近视史 - 父亲屈光度数
     */
    @TableField("father_refraction")
    private String fatherRefraction;

    /**
     * 家族近视史 - 母亲是否近视
     */
    @TableField("mother_myopia")
    private Boolean motherMyopia;

    /**
     * 家族近视史 - 母亲屈光度数
     */
    @TableField("mother_refraction")
    private String motherRefraction;

    /**
     * 来诊原因
     */
    private String visitReason;

    /**
     * 来诊途径
     */
    @TableField("visit_source")
    private String visitSource;

    /**
     * 上次检查日期
     */
    private LocalDate previousCheckupDate;

    /**
     * 戴镜习惯：从未戴镜/需要时戴镜/全天佩戴
     */
    private String glassesWearingHabits;

    /**
     * 镜片类型：单焦点/多焦点/接触镜等
     */
    private String lensType;

    /**
     * 舒适度
     */
    private String comfortLevel;

    /**
     * 旧镜变形情况
     */
    private String oldGlassesDeformation;

    /**
     * 更换周期
     */
    private String replacementCycle;

    /**
     * 用眼习惯详情
     */
    private String eyeHabits;

    /**
     * 每日近距离用眼小时数
     */
    private BigDecimal dailyNearWorkHours;

    /**
     * 阅读写字小时数
     */
    private BigDecimal readingWritingHours;

    /**
     * 书本距离(cm)
     */
    private BigDecimal bookDistance;

    /**
     * 使用电脑/平板小时数
     */
    private BigDecimal screenTimeHours;

    /**
     * 屏幕距离(cm)
     */
    private BigDecimal screenDistance;

    /**
     * 屏幕高度
     */
    private String screenHeight;

    /**
     * 握笔姿势
     */
    private String penHoldingStyle;

    /**
     * 每日户外活动小时数
     */
    private BigDecimal dailyOutdoorHours;

    /**
     * 晚上睡眠小时数
     */
    private BigDecimal sleepHours;

    /**
     * 家族疾病史
     */
    private String familyHistory;

    /**
     * 母亲妊娠时是否生病
     */
    private Boolean maternalIllnessDuringPregnancy;

    /**
     * 既往病史
     */
    private String medicalHistory;

    /**
     * 眼部疾病史
     */
    private String eyeDiseaseHistory;

    /**
     * 是否早产
     */
    private Boolean isPrematureBirth;

    /**
     * 出生体重(克)
     */
    private Integer birthWeight;

    /**
     * 眼部手术史
     */
    private String eyeSurgeryHistory;

    /**
     * 屈光手术史
     */
    private String refractiveSurgeryHistory;

    /**
     * 过敏史
     */
    private String allergyHistory;

    /**
     * 备注
     */
    @TableField("remarks")
    private String remarks;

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
package com.swpu.myopia_management.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 患者表（儿童视力档案主体）
 */
@Data
@TableName(value = "patient")
@Schema(description = "患者信息实体类")
public class Patient {
    /**
     * 患者ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "患者唯一标识符")
    private String id;

    /**
     * 关联学生ID
     */
    private String studentId;

    /**
     * 关联家长ID
     */
    private String parentId;

    /**
     * 患者姓名
     */
    @Schema(description = "患者姓名")
    private String name;

    /**
     * 性别
     */
    @Schema(description = "性别（男/女）")
    private String gender;

    /**
     * 出生日期
     */
    @Schema(description = "出生日期")
    private LocalDate birthDate;

    /**
     * 身份证号（儿童可能没有）
     */
    @Schema(description = "身份证号码")
    private String idCard;

    /**
     * 与家长关系
     */
    private String relationshipWithParent;

    /**
     * 所在学校ID
     */
    private String schoolId;

    /**
     * 年级
     */
    private String grade;

    /**
     * 班级
     */
    private String className;
    

    // 左眼数据
    @Schema(description = "左眼裸眼视力")
    private BigDecimal leftBareVision;

    @Schema(description = "左眼裸眼视力符号标识 (0-无，1-正，2-负)")
    private Integer leftBareVisionSign;

    @Schema(description = "左眼球镜")
    private BigDecimal leftSphere;

    @Schema(description = "左眼柱镜")
    private BigDecimal leftCylinder;

    @Schema(description = "左眼轴位")
    private Integer leftAxis;

    // 右眼数据
    @Schema(description = "右眼裸眼视力")
    private BigDecimal rightBareVision;

    @Schema(description = "右眼裸眼视力符号标识 (0-无，1-正，2-负)")
    private Integer rightBareVisionSign;

    @Schema(description = "右眼球镜")
    private BigDecimal rightSphere;

    @Schema(description = "右眼柱镜")
    private BigDecimal rightCylinder;

    @Schema(description = "右眼轴位")
    private Integer rightAxis;
    
    /**
     * 状态
     */
    private String status;
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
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

    /**
     * 是否已预警（0-否，1-是）
     */
    private Integer isWarning = 0;

    /**
     * 是否需要预警（0-不需要，1-需要）
     * 裸眼视力 < 5.0 ,需要预警
     */
    private Integer needWarning = 0;

    /**
     * 是否配镜（0-未配镜，1-已配镜）
     */
    private Integer isGlasses = 0;
    
}
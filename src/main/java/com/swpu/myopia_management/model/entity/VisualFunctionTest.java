package com.swpu.myopia_management.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 视功能检查表
 */
@Data
@TableName(value = "visual_function_test")
public class VisualFunctionTest {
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
     * 检查日期
     */
    private LocalDate examDate;

    /**
     * Worth 4 点检查 - 远
     */
    @TableField("worth_4_dot_distant")
    private String worth4DotDistant;

    /**
     * Worth 4 点检查 - 近
     */
    @TableField("worth_4_dot_near")
    private String worth4DotNear;

    /**
     * 远立体视
     */
    @TableField("distant_stereo_vision")
    private String distantStereoVision;

    /**
     * 近立体视
     */
    @TableField("near_stereo_vision")
    private String nearStereoVision;

    /**
     * 遮盖实验
     */
    @TableField("cover_test")
    private String coverTest;

    /**
     * 远眼位
     */
    private String distancePhoria;

    /**
     * 近眼位
     */
    private String nearPhoria;

    /**
     * 集合近点 (cm)
     */
    private String npc;

    /**
     * 远距BI
     */
    private String distanceBi;

    /**
     * 远距BO
     */
    private String distanceBo;

    /**
     * 近距BI
     */
    private String nearBi;

    /**
     * 近距BO
     */
    private String nearBo;

    /**
     * 加+1.00结果
     */
    @TableField("add_plus_100")
    private String addPlus100;

    /**
     * 加-1.00结果
     */
    @TableField("add_minus_100")
    private String addMinus100;

    /**
     * AC/A值
     */
    private BigDecimal acaRatio;

    /**
     * NRA值
     */
    private BigDecimal nra;

    /**
     * BCC值
     */
    private BigDecimal bcc;

    /**
     * PRA值
     */
    private BigDecimal pra;

    /**
     * 右眼调节幅度
     */
    private BigDecimal odAccommodationAmplitude;

    /**
     * 左眼调节幅度
     */
    private BigDecimal osAccommodationAmplitude;

    /**
     * 双眼调节幅度
     */
    private BigDecimal ouAccommodationAmplitude;

    /**
     * 右眼调节灵敏度
     */
    private BigDecimal odAccommodationFacility;

    /**
     * 左眼调节灵敏度
     */
    private BigDecimal osAccommodationFacility;

    /**
     * 双眼调节灵敏度
     */
    private BigDecimal ouAccommodationFacility;

    /**
     * 视功能诊断结果
     */
    private String visualFunctionDiagnosis;

    /**
     * 诊断医生
     */
    @TableField("diagnosing_doctor")
    private String diagnosingDoctor;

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
}
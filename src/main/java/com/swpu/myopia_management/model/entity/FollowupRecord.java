package com.swpu.myopia_management.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 复诊记录表
 */
@Data
@TableName(value = "followup_records")
public class FollowupRecord {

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
     * 复诊日期
     */
    private LocalDate recordDate;

    /**
     * 患者主诉
     */
    private String patientComplaints;

    /**
     * 左眼是否主视眼
     */
    private Boolean osDominantEye;

    // ==================== 左眼数据字段 ====================
    /**
     * 左眼裸眼远视力
     */
    @TableField("left_uncorrected_distant")
  private BigDecimal leftUncorrectedDistant;
    
    /**
     * 左眼裸眼远视力符号标识 (0-无，1-正，2-负)
     */
    @TableField("left_uncorrected_distant_sign")
  private Integer leftUncorrectedDistantSign;
    
    /**
     * 左眼裸眼近视力
     */
    @TableField("left_uncorrected_near")
  private BigDecimal leftUncorrectedNear;
    
    /**
     * 左眼裸眼近视力符号标识 (0-无，1-正，2-负)
     */
    @TableField("left_uncorrected_near_sign")
  private Integer leftUncorrectedNearSign;
    
    /**
     * 左眼戴镜视力
     */
    @TableField("left_corrected_vision")
  private BigDecimal leftCorrectedVision;
    
    /**
     * 左眼戴镜视力符号标识 (0-无，1-正，2-负)
     */
    @TableField("left_corrected_vision_sign")
  private Integer leftCorrectedVisionSign;
    
    /**
     * 左眼旧镜度数 - 球镜 (S)
     */
    @TableField("left_previous_prescription_s")
  private String leftPreviousPrescriptionS;
    
    /**
     * 左眼旧镜度数 - 柱镜 (C)
     */
    @TableField("left_previous_prescription_c")
  private String leftPreviousPrescriptionC;
    
    /**
     * 左眼旧镜度数 - 轴向 (A)
     */
    @TableField("left_previous_prescription_a")
  private String leftPreviousPrescriptionA;
    
    /**
     * 左眼眼压
     */
    @TableField("left_eye_pressure")
  private BigDecimal leftEyePressure;
    
    /**
     * 左眼眼轴长度
     */
    @TableField("left_axial_length")
  private BigDecimal leftAxialLength;
    
    /**
     * 左眼电脑验光 - 球镜 (S)
     */
    @TableField("left_auto_refraction_s")
  private String leftAutoRefractionS;
    
    /**
     * 左眼电脑验光 - 柱镜 (C)
     */
    @TableField("left_auto_refraction_c")
  private String leftAutoRefractionC;
    
    /**
     * 左眼电脑验光 - 轴向 (A)
     */
    @TableField("left_auto_refraction_a")
  private String leftAutoRefractionA;
    
    /**
     * 左眼主觉验光 - 球镜 (S)
     */
    @TableField("left_subjective_refraction_s")
  private String leftSubjectiveRefractionS;
    
    /**
     * 左眼主觉验光 - 柱镜 (C)
     */
    @TableField("left_subjective_refraction_c")
  private String leftSubjectiveRefractionC;
    
    /**
     * 左眼主觉验光 - 轴向 (A)
     */
    @TableField("left_subjective_refraction_a")
  private String leftSubjectiveRefractionA;
    
    /**
     * 左眼散瞳电脑验光 - 球镜 (S)
     */
    @TableField("left_dilated_auto_refraction_s")
  private String leftDilatedAutoRefractionS;
    
    /**
     * 左眼散瞳电脑验光 - 柱镜 (C)
     */
    @TableField("left_dilated_auto_refraction_c")
  private String leftDilatedAutoRefractionC;
    
    /**
     * 左眼散瞳电脑验光 - 轴向 (A)
     */
    @TableField("left_dilated_auto_refraction_a")
  private String leftDilatedAutoRefractionA;
    
    /**
     * 左眼散瞳主觉验光 - 球镜 (S)
     */
    @TableField("left_dilated_subjective_refraction_s")
  private String leftDilatedSubjectiveRefractionS;
    
    /**
     * 左眼散瞳主觉验光 - 柱镜 (C)
     */
    @TableField("left_dilated_subjective_refraction_c")
  private String leftDilatedSubjectiveRefractionC;
    
    /**
     * 左眼散瞳主觉验光 - 轴向 (A)
     */
    @TableField("left_dilated_subjective_refraction_a")
  private String leftDilatedSubjectiveRefractionA;
    
    /**
     * 左眼眼底检查
     */
    @TableField("left_fundus_exam")
  private String leftFundusExam;
    
    /**
     * 左眼裂隙灯检查
     */
    @TableField("left_slit_lamp_exam")
  private String leftSlitLampExam;
    
    /**
     * 左眼角膜曲率 (格式：平 K@陡 K@角膜散光)
     */
    @TableField("left_keratometry")
  private String leftKeratometry;
    
    // ==================== 右眼数据字段 ====================
    /**
     * 右眼裸眼远视力
     */
    @TableField("right_uncorrected_distant")
  private BigDecimal rightUncorrectedDistant;
    
    /**
     * 右眼裸眼远视力符号标识 (0-无，1-正，2-负)
     */
    @TableField("right_uncorrected_distant_sign")
  private Integer rightUncorrectedDistantSign;
    
    /**
     * 右眼裸眼近视力
     */
    @TableField("right_uncorrected_near")
  private BigDecimal rightUncorrectedNear;
    
    /**
     * 右眼裸眼近视力符号标识 (0-无，1-正，2-负)
     */
    @TableField("right_uncorrected_near_sign")
  private Integer rightUncorrectedNearSign;
    
    /**
     * 右眼戴镜视力
     */
    @TableField("right_corrected_vision")
  private BigDecimal rightCorrectedVision;
    
    /**
     * 右眼戴镜视力符号标识 (0-无，1-正，2-负)
     */
    @TableField("right_corrected_vision_sign")
  private Integer rightCorrectedVisionSign;
    
    /**
     * 右眼旧镜度数 - 球镜 (S)
     */
    @TableField("right_previous_prescription_s")
  private String rightPreviousPrescriptionS;
    
    /**
     * 右眼旧镜度数 - 柱镜 (C)
     */
    @TableField("right_previous_prescription_c")
  private String rightPreviousPrescriptionC;
    
    /**
     * 右眼旧镜度数 - 轴向 (A)
     */
    @TableField("right_previous_prescription_a")
  private String rightPreviousPrescriptionA;
    
    /**
     * 右眼眼压
     */
    @TableField("right_eye_pressure")
  private BigDecimal rightEyePressure;
    
    /**
     * 右眼眼轴长度
     */
    @TableField("right_axial_length")
  private BigDecimal rightAxialLength;
    
    /**
     * 右眼电脑验光 - 球镜 (S)
     */
    @TableField("right_auto_refraction_s")
  private String rightAutoRefractionS;
    
    /**
     * 右眼电脑验光 - 柱镜 (C)
     */
    @TableField("right_auto_refraction_c")
  private String rightAutoRefractionC;
    
    /**
     * 右眼电脑验光 - 轴向 (A)
     */
    @TableField("right_auto_refraction_a")
  private String rightAutoRefractionA;
    
    /**
     * 右眼主觉验光 - 球镜 (S)
     */
    @TableField("right_subjective_refraction_s")
  private String rightSubjectiveRefractionS;
    
    /**
     * 右眼主觉验光 - 柱镜 (C)
     */
    @TableField("right_subjective_refraction_c")
  private String rightSubjectiveRefractionC;
    
    /**
     * 右眼主觉验光 - 轴向 (A)
     */
    @TableField("right_subjective_refraction_a")
  private String rightSubjectiveRefractionA;
    
    /**
     * 右眼散瞳电脑验光 - 球镜 (S)
     */
    @TableField("right_dilated_auto_refraction_s")
  private String rightDilatedAutoRefractionS;
    
    /**
     * 右眼散瞳电脑验光 - 柱镜 (C)
     */
    @TableField("right_dilated_auto_refraction_c")
  private String rightDilatedAutoRefractionC;
    
    /**
     * 右眼散瞳电脑验光 - 轴向 (A)
     */
    @TableField("right_dilated_auto_refraction_a")
  private String rightDilatedAutoRefractionA;
    
    /**
     * 右眼散瞳主觉验光 - 球镜 (S)
     */
    @TableField("right_dilated_subjective_refraction_s")
  private String rightDilatedSubjectiveRefractionS;
    
    /**
     * 右眼散瞳主觉验光 - 柱镜 (C)
     */
    @TableField("right_dilated_subjective_refraction_c")
  private String rightDilatedSubjectiveRefractionC;
    
    /**
     * 右眼散瞳主觉验光 - 轴向 (A)
     */
    @TableField("right_dilated_subjective_refraction_a")
  private String rightDilatedSubjectiveRefractionA;
    
    /**
     * 右眼眼底检查
     */
    @TableField("right_fundus_exam")
  private String rightFundusExam;
    
    /**
     * 右眼裂隙灯检查
     */
    @TableField("right_slit_lamp_exam")
  private String rightSlitLampExam;
    
    /**
     * 右眼角膜曲率 (格式：平 K@陡 K@角膜散光)
     */
    @TableField("right_keratometry")
  private String rightKeratometry;
    
    /**
     * 右眼是否主视眼
     */
    private Boolean odDominantEye;

    /**
     * 框架及镜片检查结果
     */
    private String frameLensInspection;

    /**
     * 视功能检查结果
     */
    private String visualFunction;

    /**
     * 旧镜品牌
     */
    private String oldGlassesBrand;

    /**
     * 镜片类型
     */
    private String lensType;

    /**
     * Worth 4点
     */
    @TableField("worth_4_dot")
    private String worth4Dot;

    /**
     * 眼位检查
     */
    private String eyePosition;

    /**
     * 集合近点
     */
    private String npc;

    /**
     * 左眼近视纠正度数
     */
    @TableField("left_myopia_correct_degree")
    private BigDecimal leftCorrectDegreeD;

    /**
     * 左眼远视纠正度数
     */
    @TableField("left_hyperopia_correct_degree")
    private BigDecimal leftCorrectDegreeN;

    /**
     * 右眼近视纠正度数
     */
    @TableField("right_myopia_correct_degree")
    private BigDecimal rightCorrectDegreeD;

    /**
     * 右眼远视纠正度数
     */
    @TableField("right_hyperopia_correct_degree")
    private BigDecimal rightCorrectDegreeN;

    /**
     * 其他视功能检查
     */
    private String otherVisualTests;

    /**
     * 诊断建议
     */
    @TableField("diagnosis_suggestions")
    private String diagnosisSuggestions;

    /**
     * 诊断医生
     */
    @TableField("doctor_signature")
    private String diagnosingDoctor;
    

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
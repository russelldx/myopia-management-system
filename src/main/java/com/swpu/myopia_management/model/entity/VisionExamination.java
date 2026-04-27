package com.swpu.myopia_management.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 视力检查记录表
 */
@Data
@TableName(value = "vision_examination")
public class VisionExamination {
    /**
     * 主键 ID
     */
    @TableId(type = IdType.ASSIGN_ID)
   private String id;


    /**
     * 患者 ID，关联患者表
     */
   private String patientId;

    /**
     * 检查日期
     */
   private LocalDate examinationDate;

    /**
     * 检查类型
     */
   private String examType;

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
     * 左眼瞳距
     */
    @TableField("left_pd")
   private BigDecimal leftPd;
    
    /**
     * 左眼眼压
     */
    @TableField("left_eye_pressure")
   private BigDecimal leftEyePressure;
    
    /**
     * 左眼眼轴长度 (mm)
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
     * 左眼小瞳主觉验光 - 球镜 (S)
     */
    @TableField("left_subjective_refraction_s")
   private String leftSubjectiveRefractionS;
    
    /**
     * 左眼小瞳主觉验光 - 柱镜 (C)
     */
    @TableField("left_subjective_refraction_c")
   private String leftSubjectiveRefractionC;
    
    /**
     * 左眼小瞳主觉验光 - 轴向 (A)
     */
    @TableField("left_subjective_refraction_a")
   private String leftSubjectiveRefractionA;
    
    /**
     * 左眼小瞳主觉验光 - 矫正视力 (VA)
     */
    @TableField("left_subjective_refraction_va")
   private String leftSubjectiveRefractionVa;
    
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
     * 左眼散瞳主觉验光 - 矫正视力 (VA)
     */
    @TableField("left_dilated_subjective_refraction_va")
   private String leftDilatedSubjectiveRefractionVa;
    
    /**
     * 左眼裂隙灯检查结果
     */
    @TableField("left_slit_lamp_exam")
   private String leftSlitLampExam;
    
    /**
     * 左眼眼底检查结果
     */
    @TableField("left_fundus_exam")
  private String leftFundusExam;
    
    /**
     * 左眼角膜曲率 - 平 K(格式：数字@数字)
     */
    @TableField("left_keratometry_flat_k")
  private String leftKeratometryFlatK;
    
    /**
     * 左眼角膜曲率 - 陡 K(格式：数字@数字)
     */
    @TableField("left_keratometry_steep_k")
  private String leftKeratometrySteepK;
    
    /**
     * 左眼角膜曲率 - 角膜散光 (格式：数字@数字)
     */
    @TableField("left_keratometry_corneal_astigmatism")
  private String leftKeratometryCornealAstigmatism;
    
    /**
     * 左眼屈光度 - 球镜 (S)
     */
    @TableField("left_prescription_s")
   private String leftPrescriptionS;
    
    /**
     * 左眼屈光度 - 柱镜 (C)
     */
    @TableField("left_prescription_c")
   private String leftPrescriptionC;
    
    /**
     * 左眼屈光度 - 轴向 (A)
     */
    @TableField("left_prescription_a")
   private String leftPrescriptionA;
    
    /**
     * 左眼瞳高
     */
    @TableField("left_pupil_height")
   private String leftPupilHeight;
    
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
     * 右眼瞳距
     */
    @TableField("right_pd")
   private BigDecimal rightPd;
    
    /**
     * 右眼眼压
     */
    @TableField("right_eye_pressure")
   private BigDecimal rightEyePressure;
    
    /**
     * 右眼眼轴长度 (mm)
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
     * 右眼小瞳主觉验光 - 球镜 (S)
     */
    @TableField("right_subjective_refraction_s")
   private String rightSubjectiveRefractionS;
    
    /**
     * 右眼小瞳主觉验光 - 柱镜 (C)
     */
    @TableField("right_subjective_refraction_c")
   private String rightSubjectiveRefractionC;
    
    /**
     * 右眼小瞳主觉验光 - 轴向 (A)
     */
    @TableField("right_subjective_refraction_a")
   private String rightSubjectiveRefractionA;
    
    /**
     * 右眼小瞳主觉验光 - 矫正视力 (VA)
     */
    @TableField("right_subjective_refraction_va")
   private String rightSubjectiveRefractionVa;
    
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
     * 右眼散瞳主觉验光 - 矫正视力 (VA)
     */
    @TableField("right_dilated_subjective_refraction_va")
   private String rightDilatedSubjectiveRefractionVa;
    
    /**
     * 右眼裂隙灯检查结果
     */
    @TableField("right_slit_lamp_exam")
   private String rightSlitLampExam;
    
    /**
     * 右眼眼底检查结果
     */
    @TableField("right_fundus_exam")
  private String rightFundusExam;
    
    /**
     * 右眼角膜曲率 - 平 K(格式：数字@数字)
     */
    @TableField("right_keratometry_flat_k")
  private String rightKeratometryFlatK;
    
    /**
     * 右眼角膜曲率 - 陡 K(格式：数字@数字)
     */
    @TableField("right_keratometry_steep_k")
  private String rightKeratometrySteepK;
    
    /**
     * 右眼角膜曲率 - 角膜散光 (格式：数字@数字)
     */
    @TableField("right_keratometry_corneal_astigmatism")
  private String rightKeratometryCornealAstigmatism;
    
    /**
     * 右眼屈光度 - 球镜 (S)
     */
    @TableField("right_prescription_s")
   private String rightPrescriptionS;
    
    /**
     * 右眼屈光度 - 柱镜 (C)
     */
    @TableField("right_prescription_c")
   private String rightPrescriptionC;
    
    /**
     * 右眼屈光度 - 轴向 (A)
     */
    @TableField("right_prescription_a")
   private String rightPrescriptionA;
    
    /**
     * 右眼瞳高
     */
    @TableField("right_pupil_height")
   private String rightPupilHeight;
    
    // ==================== 通用检查数据字段 ====================
    /**
     * 诊断结果
     */
    @TableField("diagnosis")
   private String diagnosis;
    
    /**
     * 处理建议
     */
    @TableField("recommendations")
   private String recommendations;
    
    /**
     * 检查医生
     */
    @TableField("examiner")
   private String examiner;
    
    /**
     * 诊断建议
     */
    @TableField("diagnosis_suggestions")
   private String diagnosisSuggestions;
    
    /**
     * 备注
     */
    @TableField("remarks")
   private String remarks;
    
    /**
     * 轴率比计算结果
     */
    @TableField("axis_ratio_calculation")
   private BigDecimal axisRatioCalculation;
    
    /**
     * Worth 4 点检查
     */
    @TableField("worth_4_dot")
   private String worth4Dot;
    
    /**
     * 立体视
     */
    @TableField("stereopsis")
   private String stereopsis;
    
    /**
     * 远眼位
     */
    @TableField("distance_phoria")
   private String distancePhoria;
    
    /**
     * 近眼位
     */
    @TableField("near_phoria")
   private String nearPhoria;
    
    /**
     * 集合近点 (cm)
     */
    @TableField("npc")
   private String npc;
    
    /**
     * 其它视功能检查
     */
    @TableField("other_visual_function")
   private String otherVisualFunction;
    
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

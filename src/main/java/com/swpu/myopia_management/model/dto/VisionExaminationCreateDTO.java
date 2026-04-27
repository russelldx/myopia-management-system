package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 视力检查创建 DTO
 */
@Data
@Schema(description = "视力检查创建请求")
public class VisionExaminationCreateDTO {

    @Schema(description = "患者 ID")
  private String patientId;

    @Schema(description = "检查日期")
  private LocalDate examinationDate;

    @Schema(description = "检查类型")
  private String examType;

    @Schema(description = "诊断结果")
  private String diagnosis;

    @Schema(description = "处理建议")
  private String recommendations;

    @Schema(description = "检查医生")
  private String examiner;

    @Schema(description = "诊断建议")
  private String diagnosisSuggestions;

    @Schema(description = "备注")
  private String remarks;

    @Schema(description = "轴率比计算结果")
  private BigDecimal axisRatioCalculation;

    @Schema(description = "Worth 4 点检查")
  private String worth4Dot;

    @Schema(description = "立体视")
  private String stereopsis;

    @Schema(description = "远眼位")
  private String distancePhoria;

    @Schema(description = "近眼位")
  private String nearPhoria;

    @Schema(description = "集合近点 (cm)")
  private String npc;

    @Schema(description = "其它视功能检查")
  private String otherVisualFunction;

    @Schema(description = "左眼数据")
  private LeftEyeData leftEye;

    @Schema(description = "右眼数据")
  private RightEyeData rightEye;

    /**
     * 左眼数据
     */
    @Data
    @Schema(description = "左眼数据")
    public static class LeftEyeData {
        @Schema(description = "左眼裸眼远视力")
    private BigDecimal uncorrectedDistant;

        @Schema(description = "左眼裸眼远视力符号标识 (0-无，1-正，2-负)")
    private Integer uncorrectedDistantSign;

        @Schema(description = "左眼裸眼近视力")
    private BigDecimal uncorrectedNear;

        @Schema(description = "左眼裸眼近视力符号标识 (0-无，1-正，2-负)")
    private Integer uncorrectedNearSign;

        @Schema(description = "左眼戴镜视力")
    private BigDecimal correctedVision;

        @Schema(description = "左眼戴镜视力符号标识 (0-无，1-正，2-负)")
    private Integer correctedVisionSign;

        @Schema(description = "左眼旧镜度数 - 球镜 (S)")
    private String previousPrescriptionS;

        @Schema(description = "左眼旧镜度数 - 柱镜 (C)")
    private String previousPrescriptionC;

        @Schema(description = "左眼旧镜度数 - 轴向 (A)")
    private String previousPrescriptionA;

        @Schema(description = "左眼瞳距")
    private BigDecimal pd;

        @Schema(description = "左眼眼压")
    private BigDecimal eyePressure;

        @Schema(description = "左眼眼轴长度 (mm)")
    private BigDecimal axialLength;

        @Schema(description = "左眼电脑验光 - 球镜 (S)")
    private String autoRefractionS;

        @Schema(description = "左眼电脑验光 - 柱镜 (C)")
    private String autoRefractionC;

        @Schema(description = "左眼电脑验光 - 轴向 (A)")
    private String autoRefractionA;

        @Schema(description = "左眼小瞳主觉验光 - 球镜 (S)")
    private String subjectiveRefractionS;

        @Schema(description = "左眼小瞳主觉验光 - 柱镜 (C)")
    private String subjectiveRefractionC;

        @Schema(description = "左眼小瞳主觉验光 - 轴向 (A)")
    private String subjectiveRefractionA;

        @Schema(description = "左眼小瞳主觉验光 - 矫正视力 (VA)")
    private String subjectiveRefractionVa;

        @Schema(description = "左眼散瞳电脑验光 - 球镜 (S)")
    private String dilatedAutoRefractionS;

        @Schema(description = "左眼散瞳电脑验光 - 柱镜 (C)")
    private String dilatedAutoRefractionC;

        @Schema(description = "左眼散瞳电脑验光 - 轴向 (A)")
    private String dilatedAutoRefractionA;

        @Schema(description = "左眼散瞳主觉验光 - 球镜 (S)")
    private String dilatedSubjectiveRefractionS;

        @Schema(description = "左眼散瞳主觉验光 - 柱镜 (C)")
    private String dilatedSubjectiveRefractionC;

        @Schema(description = "左眼散瞳主觉验光 - 轴向 (A)")
    private String dilatedSubjectiveRefractionA;

        @Schema(description = "左眼散瞳主觉验光 - 矫正视力 (VA)")
    private String dilatedSubjectiveRefractionVa;

        @Schema(description = "左眼裂隙灯检查结果")
    private String slitLampExam;

        @Schema(description = "左眼眼底检查结果")
   private String fundusExam;

        @Schema(description = "左眼角膜曲率 - 平 K(格式：数字@数字)")
   private String keratometryFlatK;

        @Schema(description = "左眼角膜曲率 - 陡 K(格式：数字@数字)")
   private String keratometrySteepK;

        @Schema(description = "左眼角膜曲率 - 角膜散光 (格式：数字@数字)")
   private String keratometryCornealAstigmatism;

        @Schema(description = "左眼屈光度 - 球镜 (S)")
    private String prescriptionS;

        @Schema(description = "左眼屈光度 - 柱镜 (C)")
    private String prescriptionC;

        @Schema(description = "左眼屈光度 - 轴向 (A)")
    private String prescriptionA;

        @Schema(description = "左眼瞳高")
    private String pupilHeight;
    }

    /**
     * 右眼数据
     */
    @Data
    @Schema(description = "右眼数据")
    public static class RightEyeData {
        @Schema(description = "右眼裸眼远视力")
    private BigDecimal uncorrectedDistant;

        @Schema(description = "右眼裸眼远视力符号标识 (0-无，1-正，2-负)")
    private Integer uncorrectedDistantSign;

        @Schema(description = "右眼裸眼近视力")
    private BigDecimal uncorrectedNear;

        @Schema(description = "右眼裸眼近视力符号标识 (0-无，1-正，2-负)")
    private Integer uncorrectedNearSign;

        @Schema(description = "右眼戴镜视力")
    private BigDecimal correctedVision;

        @Schema(description = "右眼戴镜视力符号标识 (0-无，1-正，2-负)")
    private Integer correctedVisionSign;

        @Schema(description = "右眼旧镜度数 - 球镜 (S)")
    private String previousPrescriptionS;

        @Schema(description = "右眼旧镜度数 - 柱镜 (C)")
    private String previousPrescriptionC;

        @Schema(description = "右眼旧镜度数 - 轴向 (A)")
    private String previousPrescriptionA;

        @Schema(description = "右眼瞳距")
    private BigDecimal pd;

        @Schema(description = "右眼眼压")
    private BigDecimal eyePressure;

        @Schema(description = "右眼眼轴长度 (mm)")
    private BigDecimal axialLength;

        @Schema(description = "右眼电脑验光 - 球镜 (S)")
    private String autoRefractionS;

        @Schema(description = "右眼电脑验光 - 柱镜 (C)")
    private String autoRefractionC;

        @Schema(description = "右眼电脑验光 - 轴向 (A)")
    private String autoRefractionA;

        @Schema(description = "右眼小瞳主觉验光 - 球镜 (S)")
    private String subjectiveRefractionS;

        @Schema(description = "右眼小瞳主觉验光 - 柱镜 (C)")
    private String subjectiveRefractionC;

        @Schema(description = "右眼小瞳主觉验光 - 轴向 (A)")
    private String subjectiveRefractionA;

        @Schema(description = "右眼小瞳主觉验光 - 矫正视力 (VA)")
    private String subjectiveRefractionVa;

        @Schema(description = "右眼散瞳电脑验光 - 球镜 (S)")
    private String dilatedAutoRefractionS;

        @Schema(description = "右眼散瞳电脑验光 - 柱镜 (C)")
    private String dilatedAutoRefractionC;

        @Schema(description = "右眼散瞳电脑验光 - 轴向 (A)")
    private String dilatedAutoRefractionA;

        @Schema(description = "右眼散瞳主觉验光 - 球镜 (S)")
    private String dilatedSubjectiveRefractionS;

        @Schema(description = "右眼散瞳主觉验光 - 柱镜 (C)")
    private String dilatedSubjectiveRefractionC;

        @Schema(description = "右眼散瞳主觉验光 - 轴向 (A)")
    private String dilatedSubjectiveRefractionA;

        @Schema(description = "右眼散瞳主觉验光 - 矫正视力 (VA)")
    private String dilatedSubjectiveRefractionVa;

        @Schema(description = "右眼裂隙灯检查结果")
    private String slitLampExam;

        @Schema(description = "右眼眼底检查结果")
   private String fundusExam;

        @Schema(description = "右眼角膜曲率 - 平 K(格式：数字@数字)")
   private String keratometryFlatK;

        @Schema(description = "右眼角膜曲率 - 陡 K(格式：数字@数字)")
   private String keratometrySteepK;

        @Schema(description = "右眼角膜曲率 - 角膜散光 (格式：数字@数字)")
   private String keratometryCornealAstigmatism;

        @Schema(description = "右眼屈光度 - 球镜 (S)")
    private String prescriptionS;

        @Schema(description = "右眼屈光度 - 柱镜 (C)")
    private String prescriptionC;

        @Schema(description = "右眼屈光度 - 轴向 (A)")
    private String prescriptionA;

        @Schema(description = "右眼瞳高")
    private String pupilHeight;
    }
}

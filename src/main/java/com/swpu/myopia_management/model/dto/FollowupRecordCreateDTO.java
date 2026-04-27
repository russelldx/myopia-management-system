package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 复诊记录创建 DTO
 */
@Data
@Schema(description = "复诊记录创建请求")
public class FollowupRecordCreateDTO {

    @Schema(description = "患者 ID")
   private String patientId;

    @Schema(description = "复诊日期")
   private LocalDate recordDate;

    @Schema(description = "患者主诉")
   private String patientComplaints;

    @Schema(description = "左眼是否主视眼")
   private Boolean osDominantEye;

    @Schema(description = "右眼是否主视眼")
   private Boolean odDominantEye;

    @Schema(description = "框架及镜片检查结果")
   private String frameLensInspection;

    @Schema(description = "视功能检查结果")
   private String visualFunction;

    @Schema(description = "旧镜品牌")
   private String oldGlassesBrand;

    @Schema(description = "镜片类型")
   private String lensType;

    @Schema(description = "Worth 4 点")
   private String worth4Dot;

    @Schema(description = "眼位检查")
   private String eyePosition;

    @Schema(description = "集合近点")
   private String npc;

    @Schema(description = "其他视功能检查")
   private String otherVisualTests;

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

        @Schema(description = "左眼眼压")
       private BigDecimal eyePressure;

        @Schema(description = "左眼眼轴长度")
       private BigDecimal axialLength;

        @Schema(description = "左眼电脑验光 - 球镜 (S)")
       private String autoRefractionS;

        @Schema(description = "左眼电脑验光 - 柱镜 (C)")
       private String autoRefractionC;

        @Schema(description = "左眼电脑验光 - 轴向 (A)")
       private String autoRefractionA;

        @Schema(description = "左眼主觉验光 - 球镜 (S)")
       private String subjectiveRefractionS;

        @Schema(description = "左眼主觉验光 - 柱镜 (C)")
       private String subjectiveRefractionC;

        @Schema(description = "左眼主觉验光 - 轴向 (A)")
       private String subjectiveRefractionA;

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

        @Schema(description = "左眼眼底检查")
       private String fundusExam;

        @Schema(description = "左眼裂隙灯检查")
       private String slitLampExam;

        @Schema(description = "左眼角膜曲率 (格式：平 K@陡 K@角膜散光)")
       private String keratometry;

        @Schema(description = "远立体视")
       private String distantStereoVision;

        @Schema(description = "近立体视")
       private String nearStereoVision;

        @Schema(description = "遮盖实验")
       private String coverTest;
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

        @Schema(description = "右眼眼压")
       private BigDecimal eyePressure;

        @Schema(description = "右眼眼轴长度")
       private BigDecimal axialLength;

        @Schema(description = "右眼电脑验光 - 球镜 (S)")
       private String autoRefractionS;

        @Schema(description = "右眼电脑验光 - 柱镜 (C)")
       private String autoRefractionC;

        @Schema(description = "右眼电脑验光 - 轴向 (A)")
       private String autoRefractionA;

        @Schema(description = "右眼主觉验光 - 球镜 (S)")
       private String subjectiveRefractionS;

        @Schema(description = "右眼主觉验光 - 柱镜 (C)")
       private String subjectiveRefractionC;

        @Schema(description = "右眼主觉验光 - 轴向 (A)")
       private String subjectiveRefractionA;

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

        @Schema(description = "右眼眼底检查")
       private String fundusExam;

        @Schema(description = "右眼裂隙灯检查")
       private String slitLampExam;

        @Schema(description = "右眼角膜曲率 (格式：平 K@陡 K@角膜散光)")
       private String keratometry;

        @Schema(description = "远立体视")
       private String distantStereoVision;

        @Schema(description = "近立体视")
       private String nearStereoVision;

        @Schema(description = "遮盖实验")
       private String coverTest;
    }
}

package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 视光档案详情VO
 */
@Data
@Schema(description = "视光档案详情")
public class OpticalArchiveDetailVO {

    @Schema(description = "档案ID")
    private String id;

    @Schema(description = "患者 ID")
  private String patientId;

    @Schema(description = "患者姓名")
  private String patientName;

    @Schema(description = "性别")
  private String gender;

    @Schema(description = "年龄")
  private Integer age;

    @Schema(description = "出生日期")
  private LocalDate birthDate;

    @Schema(description = "家长电话")
  private String parentPhone;

    @Schema(description = "学校名称")
  private String schoolName;

    @Schema(description = "班级")
  private String className;

    @Schema(description = "档案编号")
    private String archiveNumber;

    @Schema(description = "最后检查日期")
    private LocalDate lastCheckupDate;

    @Schema(description = "下次随访日期")
    private LocalDate nextFollowupDate;

    @Schema(description = "家族近视史 - 父亲是否近视")
  private Boolean fatherMyopia;

    @Schema(description = "家族近视史 - 父亲屈光度数")
  private String fatherRefraction;

    @Schema(description = "家族近视史 - 母亲是否近视")
  private Boolean motherMyopia;

    @Schema(description = "家族近视史 - 母亲屈光度数")
  private String motherRefraction;

    @Schema(description = "来诊原因")
  private String visitReason;

    @Schema(description = "来诊途径")
  private String visitSource;

    @Schema(description = "上次检查日期")
    private LocalDate previousCheckupDate;

    @Schema(description = "戴镜习惯")
    private String glassesWearingHabits;

    @Schema(description = "镜片类型")
    private String lensType;

    @Schema(description = "舒适度")
    private String comfortLevel;

    @Schema(description = "旧镜变形情况")
    private String oldGlassesDeformation;

    @Schema(description = "更换周期")
    private String replacementCycle;

    @Schema(description = "用眼习惯详情")
    private String eyeHabits;

    @Schema(description = "每日近距离用眼小时数")
    private BigDecimal dailyNearWorkHours;

    @Schema(description = "阅读写字小时数")
    private BigDecimal readingWritingHours;

    @Schema(description = "书本距离(cm)")
    private BigDecimal bookDistance;

    @Schema(description = "使用电脑/平板小时数")
    private BigDecimal screenTimeHours;

    @Schema(description = "屏幕距离(cm)")
    private BigDecimal screenDistance;

    @Schema(description = "屏幕高度")
    private String screenHeight;

    @Schema(description = "握笔姿势")
    private String penHoldingStyle;

    @Schema(description = "每日户外活动小时数")
    private BigDecimal dailyOutdoorHours;

    @Schema(description = "晚上睡眠小时数")
    private BigDecimal sleepHours;

    @Schema(description = "家族疾病史")
    private String familyHistory;

    @Schema(description = "母亲妊娠时是否生病")
    private Boolean maternalIllnessDuringPregnancy;

    @Schema(description = "既往病史")
    private String medicalHistory;

    @Schema(description = "眼部疾病史")
    private String eyeDiseaseHistory;

    @Schema(description = "是否早产")
    private Boolean isPrematureBirth;

    @Schema(description = "出生体重(克)")
    private Integer birthWeight;

    @Schema(description = "眼部手术史")
    private String eyeSurgeryHistory;

    @Schema(description = "屈光手术史")
    private String refractiveSurgeryHistory;

    @Schema(description = "过敏史")
    private String allergyHistory;

    @Schema(description = "创建时间")
    private String createdAt;

    @Schema(description = "更新时间")
    private String updatedAt;

    // 关联的检查记录
    @Schema(description = "初诊检查表")
    private VisionExaminationVO visionExaminations;

    @Schema(description = "视功能检查记录列表")
    private List<VisualFunctionTestVO> visualFunctionTests;

    @Schema(description = "复诊记录列表")
    private List<FollowupRecordVO> followupRecords;

    /**
     * 视力检查VO
     */
    @Data
    @Schema(description = "初诊检查表")
    public static class VisionExaminationVO {
        @Schema(description = "检查ID")
        private String id;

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
        private EyeDataVO leftEye;

        @Schema(description = "右眼数据")
        private EyeDataVO rightEye;

        @Schema(description = "创建时间")
        private String createdAt;
    }

    /**
     * 视功能检查VO
     */
    @Data
    @Schema(description = "视功能检查记录")
    public static class VisualFunctionTestVO {
        @Schema(description = "检查ID")
        private String id;

        @Schema(description = "检查日期")
        private LocalDate examDate;

        @Schema(description = "Worth 4 点检查 - 远")
        private String worth4DotDistant;
        
        @Schema(description = "Worth 4 点检查 - 近")
        private String worth4DotNear;
        
        @Schema(description = "远立体视")
        private String distantStereoVision;
        
        @Schema(description = "近立体视")
        private String nearStereoVision;
        
        @Schema(description = "遮盖实验")
        private String coverTest;
        
        @Schema(description = "远眼位")
        private String distancePhoria;

        @Schema(description = "近眼位")
        private String nearPhoria;

        @Schema(description = "集合近点 (cm)")
        private String npc;

        @Schema(description = "远距BI")
        private String distanceBi;

        @Schema(description = "远距BO")
        private String distanceBo;

        @Schema(description = "近距BI")
        private String nearBi;

        @Schema(description = "近距BO")
        private String nearBo;

        @Schema(description = "加+1.00结果")
        private String addPlus100;

        @Schema(description = "加-1.00结果")
        private String addMinus100;

        @Schema(description = "AC/A值")
        private BigDecimal acaRatio;

        @Schema(description = "NRA值")
        private BigDecimal nra;

        @Schema(description = "BCC值")
        private BigDecimal bcc;

        @Schema(description = "PRA值")
        private BigDecimal pra;

        @Schema(description = "右眼调节幅度")
        private BigDecimal odAccommodationAmplitude;

        @Schema(description = "左眼调节幅度")
        private BigDecimal osAccommodationAmplitude;

        @Schema(description = "双眼调节幅度")
        private BigDecimal ouAccommodationAmplitude;

        @Schema(description = "右眼调节灵敏度")
        private BigDecimal odAccommodationFacility;

        @Schema(description = "左眼调节灵敏度")
        private BigDecimal osAccommodationFacility;

        @Schema(description = "双眼调节灵敏度")
        private BigDecimal ouAccommodationFacility;

        @Schema(description = "视功能诊断结果")
        private String visualFunctionDiagnosis;

        @Schema(description = "诊断医生")
        private String diagnosingDoctor;

        @Schema(description = "创建时间")
        private String createdAt;
    }

    /**
     * 复诊记录VO
     */
    @Data
    @Schema(description = "复诊记录")
    public static class FollowupRecordVO {
        @Schema(description = "记录ID")
        private String id;

        @Schema(description = "复诊日期")
        private LocalDate recordDate;

        @Schema(description = "患者主诉")
        private String patientComplaints;

        @Schema(description = "右眼是否主视眼")
        private Boolean odDominantEye;

        @Schema(description = "左眼是否主视眼")
        private Boolean osDominantEye;

        @Schema(description = "旧镜品牌")
        private String oldGlassesBrand;
        @Schema(description = "框架及镜片检查结果")
        private String frameLensInspection;

        @Schema(description = "视功能检查结果")
        private String visualFunction;

        @Schema(description = "Worth 4点")
        private String worth4Dot;

        @Schema(description = "眼位检查")
        private String eyePosition;

        @Schema(description = "集合近点")
        private String npc;

        @Schema(description = "其他视功能检查")
        private String otherVisualTests;

        @Schema(description = "诊断及建议")
        private String diagnosisSuggestions;

        @Schema(description = "负责医师/视光师")
        private String doctorSignature;

        @Schema(description = "左眼数据")
        private FollowupEyeDataVO leftEye;

        @Schema(description = "右眼数据")
        private FollowupEyeDataVO rightEye;

        @Schema(description = "创建时间")
        private String createdAt;
    }

    /**
     * 眼部数据 VO
     */
    @Data
    @Schema(description = "眼部检查数据")
    public static class EyeDataVO {
        @Schema(description = "裸眼远视力")
     private BigDecimal uncorrectedDistant;

        @Schema(description = "裸眼远视力符号标识 (0-无，1-正，2-负)")
     private Integer uncorrectedDistantSign;

        @Schema(description = "裸眼近视力")
     private BigDecimal uncorrectedNear;

        @Schema(description = "裸眼近视力符号标识 (0-无，1-正，2-负)")
     private Integer uncorrectedNearSign;

        @Schema(description = "戴镜视力")
     private BigDecimal correctedVision;

        @Schema(description = "戴镜视力符号标识 (0-无，1-正，2-负)")
     private Integer correctedVisionSign;

        @Schema(description = "旧镜度数 - 球镜 (S)")
     private String previousPrescriptionS;

        @Schema(description = "旧镜度数 - 柱镜 (C)")
     private String previousPrescriptionC;

        @Schema(description = "旧镜度数 - 轴向 (A)")
     private String previousPrescriptionA;

        @Schema(description = "瞳距")
     private BigDecimal pd;

        @Schema(description = "眼压")
     private BigDecimal eyePressure;

        @Schema(description = "眼轴长度 (mm)")
     private BigDecimal axialLength;

        @Schema(description = "电脑验光 - 球镜 (S)")
     private String autoRefractionS;

        @Schema(description = "电脑验光 - 柱镜 (C)")
     private String autoRefractionC;

        @Schema(description = "电脑验光 - 轴向 (A)")
     private String autoRefractionA;

        @Schema(description = "小瞳主觉验光 - 球镜 (S)")
     private String subjectiveRefractionS;

        @Schema(description = "小瞳主觉验光 - 柱镜 (C)")
     private String subjectiveRefractionC;

        @Schema(description = "小瞳主觉验光 - 轴向 (A)")
     private String subjectiveRefractionA;

        @Schema(description = "小瞳主觉验光 - 矫正视力 (VA)")
     private String subjectiveRefractionVa;

        @Schema(description = "散瞳电脑验光 - 球镜 (S)")
     private String dilatedAutoRefractionS;

        @Schema(description = "散瞳电脑验光 - 柱镜 (C)")
     private String dilatedAutoRefractionC;

        @Schema(description = "散瞳电脑验光 - 轴向 (A)")
     private String dilatedAutoRefractionA;

        @Schema(description = "散瞳主觉验光 - 球镜 (S)")
     private String dilatedSubjectiveRefractionS;

        @Schema(description = "散瞳主觉验光 - 柱镜 (C)")
     private String dilatedSubjectiveRefractionC;

        @Schema(description = "散瞳主觉验光 - 轴向 (A)")
     private String dilatedSubjectiveRefractionA;

        @Schema(description = "散瞳主觉验光 - 矫正视力 (VA)")
     private String dilatedSubjectiveRefractionVa;

        @Schema(description = "裂隙灯检查结果")
     private String slitLampExam;

        @Schema(description = "眼底检查结果")
    private String fundusExam;
    
        @Schema(description = "平 k")
        private String keratometryFlatK;
    
        @Schema(description = "陡 k")
        private String keratometrySteepK;
    
        @Schema(description = "角膜散光")
        private String keratometryCornealAstigmatism;

        @Schema(description = "屈光度 - 球镜 (S)")
     private String prescriptionS;

        @Schema(description = "屈光度 - 柱镜 (C)")
     private String prescriptionC;

        @Schema(description = "屈光度 - 轴向 (A)")
     private String prescriptionA;

        @Schema(description = "瞳高")
     private String pupilHeight;
    }

    /**
     * 复诊眼部数据 VO
     */
    @Data
    @Schema(description = "复诊眼部数据")
    public static class FollowupEyeDataVO {
        @Schema(description = "裸眼远视力")
  private BigDecimal uncorrectedDistant;

        @Schema(description = "裸眼远视力符号标识 (0-无，1-正，2-负)")
  private Integer uncorrectedDistantSign;

        @Schema(description = "裸眼近视力")
  private BigDecimal uncorrectedNear;

        @Schema(description = "裸眼近视力符号标识 (0-无，1-正，2-负)")
  private Integer uncorrectedNearSign;

        @Schema(description = "戴镜视力")
  private BigDecimal correctedVision;

        @Schema(description = "戴镜视力符号标识 (0-无，1-正，2-负)")
  private Integer correctedVisionSign;

        @Schema(description = "旧镜度数 - 球镜 (S)")
  private String previousPrescriptionS;

        @Schema(description = "旧镜度数 - 柱镜 (C)")
  private String previousPrescriptionC;

        @Schema(description = "旧镜度数 - 轴向 (A)")
  private String previousPrescriptionA;

        @Schema(description = "眼压")
  private BigDecimal eyePressure;

        @Schema(description = "眼轴长度")
  private BigDecimal axialLength;

        @Schema(description = "电脑验光 - 球镜 (S)")
  private String autoRefractionS;

        @Schema(description = "电脑验光 - 柱镜 (C)")
  private String autoRefractionC;

        @Schema(description = "电脑验光 - 轴向 (A)")
  private String autoRefractionA;

        @Schema(description = "主觉验光 - 球镜 (S)")
  private String subjectiveRefractionS;

        @Schema(description = "主觉验光 - 柱镜 (C)")
  private String subjectiveRefractionC;

        @Schema(description = "主觉验光 - 轴向 (A)")
  private String subjectiveRefractionA;

        @Schema(description = "散瞳电脑验光 - 球镜 (S)")
  private String dilatedAutoRefractionS;

        @Schema(description = "散瞳电脑验光 - 柱镜 (C)")
  private String dilatedAutoRefractionC;

        @Schema(description = "散瞳电脑验光 - 轴向 (A)")
  private String dilatedAutoRefractionA;

        @Schema(description = "散瞳主觉验光 - 球镜 (S)")
  private String dilatedSubjectiveRefractionS;

        @Schema(description = "散瞳主觉验光 - 柱镜 (C)")
  private String dilatedSubjectiveRefractionC;

        @Schema(description = "散瞳主觉验光 - 轴向 (A)")
  private String dilatedSubjectiveRefractionA;

        @Schema(description = "眼底检查")
  private String fundusExam;

        @Schema(description = "裂隙灯检查")
  private String slitLampExam;

        @Schema(description = "角膜曲率")
  private String keratometry;

        @Schema(description = "近视纠正度数")
  private BigDecimal correctDegreeD;

        @Schema(description = "远视纠正度数")
  private BigDecimal correctDegreeN;
    }
}

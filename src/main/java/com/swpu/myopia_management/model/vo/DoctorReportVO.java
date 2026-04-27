package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 医生端综合报告VO
 * 包含医生诊疗所需的专业字段
 */
@Data
@Schema(description = "医生端综合报告VO")
public class DoctorReportVO {

    @Schema(description = "患者ID")
    private String patientId;

    @Schema(description = "患者姓名")
    private String patientName;

    @Schema(description = "性别")
    private String gender;

    @Schema(description = "年龄")
    private Integer age;

    @Schema(description = "出生日期")
    private LocalDateTime birthDate;

    @Schema(description = "检查日期")
    private LocalDateTime checkDate;

    @Schema(description = "下次复查时间")
    private LocalDateTime nextReviewDate;

    @Schema(description = "主治医生")
    private String attendingDoctor;

    @Schema(description = "报告生成时间")
    private LocalDateTime reportTime;

    /**
     * 基础检查信息
     */
    @Schema(description = "基础检查信息")
    private BasicExaminationInfo basicExamination;

    /**
     * 详细视力检查
     */
    @Schema(description = "详细视力检查")
    private DetailedVisionInfo detailedVision;

    /**
     * 电脑验光检查
     */
    @Schema(description = "电脑验光检查")
    private AutoRefractionInfo autoRefraction;

    /**
     * 主觉验光检查
     */
    @Schema(description = "主觉验光检查")
    private SubjectiveRefractionInfo subjectiveRefraction;

    /**
     * 眼生物测量
     */
    @Schema(description = "眼生物测量")
    private BiometryInfo biometry;

    /**
     * 眼压检查
     */
    @Schema(description = "眼压检查")
    private IntraocularPressureInfo intraocularPressure;

    /**
     * 裂隙灯检查
     */
    @Schema(description = "裂隙灯检查")
    private SlitLampInfo slitLamp;

    /**
     * 眼底检查
     */
    @Schema(description = "眼底检查")
    private FundusInfo fundus;

    /**
     * 视功能检查
     */
    @Schema(description = "视功能检查")
    private VisualFunctionInfo visualFunction;

    /**
     * 诊断信息
     */
    @Schema(description = "诊断信息")
    private DiagnosisInfo diagnosis;

    /**
     * 处方信息
     */
    @Schema(description = "处方信息")
    private PrescriptionInfo prescription;

    /**
     * 随访建议
     */
    @Schema(description = "随访建议")
    private FollowUpInfo followUp;

    /**
     * 基础检查信息
     */
    @Data
    @Schema(description = "基础检查信息")
    public static class BasicExaminationInfo {
        @Schema(description = "身高(cm)")
        private BigDecimal height;

        @Schema(description = "体重(kg)")
        private BigDecimal weight;

        @Schema(description = "BMI指数")
        private BigDecimal bmi;

        @Schema(description = "血压(mmHg)")
        private String bloodPressure;

        @Schema(description = "心率(次/分)")
        private Integer heartRate;
    }

    /**
     * 详细视力检查
     */
    @Data
    @Schema(description = "详细视力检查")
    public static class DetailedVisionInfo {
        @Schema(description = "左眼裸眼远视力")
        private String leftUncorrectedDistant;

        @Schema(description = "右眼裸眼远视力")
        private String rightUncorrectedDistant;

        @Schema(description = "左眼戴镜远视力")
        private String leftCorrectedDistant;

        @Schema(description = "右眼戴镜远视力")
        private String rightCorrectedDistant;

        @Schema(description = "左眼裸眼近视力")
        private String leftUncorrectedNear;

        @Schema(description = "右眼裸眼近视力")
        private String rightUncorrectedNear;

        @Schema(description = "左眼戴镜近视力")
        private String leftCorrectedNear;

        @Schema(description = "右眼戴镜近视力")
        private String rightCorrectedNear;

        @Schema(description = "立体视觉(秒弧)")
        private Integer stereoVision;

        @Schema(description = "色觉检查结果")
        private String colorVision;
    }

    /**
     * 电脑验光检查
     */
    @Data
    @Schema(description = "电脑验光检查")
    public static class AutoRefractionInfo {
        @Schema(description = "左眼球镜度数(S)")
        private BigDecimal leftSphere;

        @Schema(description = "右眼球镜度数(S)")
        private BigDecimal rightSphere;

        @Schema(description = "左眼柱镜度数(C)")
        private BigDecimal leftCylinder;

        @Schema(description = "右眼柱镜度数(C)")
        private BigDecimal rightCylinder;

        @Schema(description = "左眼轴位(A)")
        private Integer leftAxis;

        @Schema(description = "右眼轴位(A)")
        private Integer rightAxis;

        @Schema(description = "左眼角膜曲率K1(mm)")
        private BigDecimal leftK1;

        @Schema(description = "右眼角膜曲率K1(mm)")
        private BigDecimal rightK1;

        @Schema(description = "左眼角膜曲率K2(mm)")
        private BigDecimal leftK2;

        @Schema(description = "右眼角膜曲率K2(mm)")
        private BigDecimal rightK2;

        @Schema(description = "左眼瞳距(mm)")
        private BigDecimal leftPd;

        @Schema(description = "右眼瞳距(mm)")
        private BigDecimal rightPd;
    }

    /**
     * 主觉验光检查
     */
    @Data
    @Schema(description = "主觉验光检查")
    public static class SubjectiveRefractionInfo {
        @Schema(description = "左眼球镜度数(S)")
        private BigDecimal leftSphere;

        @Schema(description = "右眼球镜度数(S)")
        private BigDecimal rightSphere;

        @Schema(description = "左眼柱镜度数(C)")
        private BigDecimal leftCylinder;

        @Schema(description = "右眼柱镜度数(C)")
        private BigDecimal rightCylinder;

        @Schema(description = "左眼轴位(A)")
        private Integer leftAxis;

        @Schema(description = "右眼轴位(A)")
        private Integer rightAxis;

        @Schema(description = "左眼瞳距(mm)")
        private BigDecimal leftPd;

        @Schema(description = "右眼瞳距(mm)")
        private BigDecimal rightPd;

        @Schema(description = "左眼矫正视力")
        private String leftCorrectedVision;

        @Schema(description = "右眼矫正视力")
        private String rightCorrectedVision;

        @Schema(description = "左眼最佳视力")
        private String leftBestVision;

        @Schema(description = "右眼最佳视力")
        private String rightBestVision;

        @Schema(description = "双眼平衡状态")
        private String binocularBalance;

        @Schema(description = "主导眼")
        private String dominantEye;
    }

    /**
     * 眼生物测量
     */
    @Data
    @Schema(description = "眼生物测量")
    public static class BiometryInfo {
        @Schema(description = "左眼眼轴长度(mm)")
        private BigDecimal leftAxialLength;

        @Schema(description = "右眼眼轴长度(mm)")
        private BigDecimal rightAxialLength;

        @Schema(description = "左眼眼轴增长率(mm/年)")
        private BigDecimal leftGrowthRate;

        @Schema(description = "右眼眼轴增长率(mm/年)")
        private BigDecimal rightGrowthRate;

        @Schema(description = "左眼角膜厚度(μm)")
        private Integer leftCornealThickness;

        @Schema(description = "右眼角膜厚度(μm)")
        private Integer rightCornealThickness;

        @Schema(description = "左眼前房深度(mm)")
        private BigDecimal leftAnteriorChamberDepth;

        @Schema(description = "右眼前房深度(mm)")
        private BigDecimal rightAnteriorChamberDepth;

        @Schema(description = "左眼晶状体厚度(mm)")
        private BigDecimal leftLensThickness;

        @Schema(description = "右眼晶状体厚度(mm)")
        private BigDecimal rightLensThickness;
    }

    /**
     * 眼压检查
     */
    @Data
    @Schema(description = "眼压检查")
    public static class IntraocularPressureInfo {
        @Schema(description = "左眼眼压(mmHg)")
        private BigDecimal leftIop;

        @Schema(description = "右眼眼压(mmHg)")
        private BigDecimal rightIop;

        @Schema(description = "测量方法")
        private String measurementMethod;

        @Schema(description = "眼压状态评估")
        private String iopAssessment;
    }

    /**
     * 裂隙灯检查
     */
    @Data
    @Schema(description = "裂隙灯检查")
    public static class SlitLampInfo {
        @Schema(description = "左眼角膜情况")
        private String leftCornea;

        @Schema(description = "右眼角膜情况")
        private String rightCornea;

        @Schema(description = "左眼前房情况")
        private String leftAnteriorChamber;

        @Schema(description = "右眼前房情况")
        private String rightAnteriorChamber;

        @Schema(description = "左眼晶状体情况")
        private String leftLens;

        @Schema(description = "右眼晶状体情况")
        private String rightLens;

        @Schema(description = "左眼泪膜情况")
        private String leftTearFilm;

        @Schema(description = "右眼泪膜情况")
        private String rightTearFilm;

        @Schema(description = "异常发现")
        private String abnormalities;
    }

    /**
     * 眼底检查
     */
    @Data
    @Schema(description = "眼底检查")
    public static class FundusInfo {
        @Schema(description = "左眼眼底情况")
        private String leftFundus;

        @Schema(description = "右眼眼底情况")
        private String rightFundus;

        @Schema(description = "视盘情况")
        private String opticDisc;

        @Schema(description = "黄斑区情况")
        private String macula;

        @Schema(description = "视网膜血管情况")
        private String retinalVessels;

        @Schema(description = "眼底照相结果")
        private String fundusPhotoResult;

        @Schema(description = "OCT检查结果")
        private String octResult;
    }

    /**
     * 视功能检查
     */
    @Data
    @Schema(description = "视功能检查")
    public static class VisualFunctionInfo {
        @Schema(description = "调节幅度(左眼D)")
        private BigDecimal leftAccommodationAmplitude;

        @Schema(description = "调节幅度(右眼D)")
        private BigDecimal rightAccommodationAmplitude;

        @Schema(description = "集合近点 (cm)")
        private String nearPointConvergence;

        @Schema(description = "正相对调节(+D)")
        private BigDecimal positiveRelativeAccommodation;

        @Schema(description = "负相对调节(-D)")
        private BigDecimal negativeRelativeAccommodation;

        @Schema(description = "AC/A比率(△/D)")
        private BigDecimal acARatio;

        @Schema(description = "隐斜视检查结果")
        private String phoriaTest;

        @Schema(description = "融合范围(△)")
        private String fusionRange;

        @Schema(description = "立体视觉 (秒弧)")
        private Integer stereoVision;
    
        @Schema(description = "Worth 4 点 - 远")
        private String worth4DotDistant;
    
        @Schema(description = "Worth 4 点 - 近")
        private String worth4DotNear;
    }

    /**
     * 诊断信息
     */
    @Data
    @Schema(description = "诊断信息")
    public static class DiagnosisInfo {
        @Schema(description = "主要诊断")
        private String primaryDiagnosis;

        @Schema(description = "次要诊断")
        private List<String> secondaryDiagnoses;

        @Schema(description = "近视程度分类")
        private String myopiaSeverity;

        @Schema(description = "近视进展风险评估")
        private String progressionRisk;

        @Schema(description = "并发症风险")
        private String complicationRisk;

        @Schema(description = "治疗效果评估")
        private String treatmentEffectiveness;
    }

    /**
     * 处方信息
     */
    @Data
    @Schema(description = "处方信息")
    public static class PrescriptionInfo {
        @Schema(description = "眼镜处方类型")
        private String glassesType;

        @Schema(description = "左眼球镜度数(S)")
        private BigDecimal leftSphere;

        @Schema(description = "右眼球镜度数(S)")
        private BigDecimal rightSphere;

        @Schema(description = "左眼柱镜度数(C)")
        private BigDecimal leftCylinder;

        @Schema(description = "右眼柱镜度数(C)")
        private BigDecimal rightCylinder;

        @Schema(description = "左眼轴位(A)")
        private Integer leftAxis;

        @Schema(description = "右眼轴位(A)")
        private Integer rightAxis;

        @Schema(description = "左眼瞳距(mm)")
        private BigDecimal leftPd;

        @Schema(description = "右眼瞳距(mm)")
        private BigDecimal rightPd;

        @Schema(description = "镜片材质")
        private String lensMaterial;

        @Schema(description = "镜片功能")
        private String lensFunction;

        @Schema(description = "镜架类型")
        private String frameType;

        @Schema(description = "特殊说明")
        private String specialInstructions;
    }

    /**
     * 随访建议
     */
    @Data
    @Schema(description = "随访建议")
    public static class FollowUpInfo {
        @Schema(description = "下次复查时间")
        private LocalDateTime nextReviewDate;

        @Schema(description = "复查项目建议")
        private List<String> reviewItems;

        @Schema(description = "生活指导建议")
        private List<String> lifestyleGuidance;

        @Schema(description = "用药指导")
        private List<String> medicationGuidance;

        @Schema(description = "紧急联系指征")
        private List<String> emergencyContactIndications;

        @Schema(description = "注意事项")
        private String precautions;

        @Schema(description = "医生签名")
        private String doctorSignature;

        @Schema(description = "医院名称")
        private String hospitalName;
    }
}
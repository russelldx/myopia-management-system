package com.swpu.myopia_management.model.vo;

import com.swpu.myopia_management.model.entity.GrowthRecord;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "学生信息VO")
public class StudentVO {
    
    @Schema(description = "学生ID")
    private String id;
    
    @Schema(description = "姓名")
    private String name;
    
    @Schema(description = "性别")
    private String gender;
    
    @Schema(description = "出生日期")
    private LocalDate birthDate;
    
    @Schema(description = "身份证号")
    private String idCard;
    
    @Schema(description = "班级")
    private String className;

    @Schema(description = "学校ID")
    private String schoolId;
    
    @Schema(description = "省份")
    private String province;
    
    @Schema(description = "城市")
    private String city;
    
    @Schema(description = "家长姓名")
    private String parentName;
    
    @Schema(description = "手机号")
    private String phone;
    
    @Schema(description = "取消预约次数")
    private Integer cancelCount;

    @Schema(description = "患者id")
    private String patientId;

    @Schema(description = "学校名字")
    private String schoolName;
    
    // 视光档案相关信息（暂留逻辑，后续完善）
    @Schema(description = "最近检查日期")
    private LocalDate lastCheckupDate;
    
    @Schema(description = "下次随访日期")
    private LocalDate nextFollowupDate;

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

    @Schema(description = "左眼预警风险")
    private String leftWarningRisk;

    @Schema(description = "右眼预警风险")
    private String rightWarningRisk;

    @Schema(description = "研究分组名称列表")
    private List<String> researchGroupNames;

}

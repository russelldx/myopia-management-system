package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 管理员手动修改学生信息 DTO
 * 与 Excel导入的字段保持一致
 */
@Data
@Schema(description = "管理员手动修改学生信息 DTO")
public class StudentAdminUpdateDTO {
    
    @Schema(description = "学生 ID")
    private String id;
    
    @Schema(description = "省份")
    private String province;
    
    @Schema(description = "城市")
    private String city;
    
    @Schema(description = "学校 ID")
    private String schoolId;
    
    @Schema(description = "校区")
    private String campus;
    
    @Schema(description = "姓名")
    private String name;
    
    @Schema(description = "性别")
    private String gender;
    
    @Schema(description = "年龄")
    private Integer age;
    
    @Schema(description = "班级")
    private String className;
    
    @Schema(description = "身份证号")
    private String idCard;
    
    @Schema(description = "出生日期")
    private String birthDate;
    
    @Schema(description = "家长姓名")
    private String parentName;
    
    @Schema(description = "手机号")
    private String phone;
    
    // ==================== 初筛视力数据字段 ====================
    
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
}

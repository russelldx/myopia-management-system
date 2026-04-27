package com.swpu.myopia_management.model.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.swpu.myopia_management.util.SafeIntegerConverter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "学生信息Excel导入DTO（支持普通导入和初筛数据导入）")
public class StudentExcelImportDTO {
    
    // ==================== 基本学生信息字段 ====================
    
    @Schema(description = "省份")
    @ExcelProperty("省份")
    private String province;
    
    @Schema(description = "城市")
    @ExcelProperty("城市")
    private String city;
    
    @Schema(description = "学校")
    @ExcelProperty("学校")
    private String school;
    
    @Schema(description = "校区")
    @ExcelProperty("校区")
    private String campus;
    
    @Schema(description = "姓名")
    @ExcelProperty("姓名")
    private String name;
    
    @Schema(description = "性别")
    @ExcelProperty("性别")
    private String gender;
    
    @Schema(description = "年龄")
    @ExcelProperty(value = "年龄", converter = SafeIntegerConverter.class)
    private Integer age;
    
    @Schema(description = "班级")
    @ExcelProperty("班级")
    private String className;
    
    @Schema(description = "身份证")
    @ExcelProperty("身份证")
    private String idCard;
    
    @Schema(description = "出生日期")
    @ExcelProperty("出生日期")
    private String birthDate;
    
    @Schema(description = "家长姓名")
    @ExcelProperty("家长姓名")
    private String parentName;
    
    @Schema(description = "手机号")
    @ExcelProperty("手机号")
    private String phone;
    
    // ==================== 初筛视力数据字段 ====================
    
    // 左眼数据
    @Schema(description = "左眼裸眼视力")
    @ExcelProperty("左眼裸眼视力")
    private String leftBareVision;
    
    @Schema(description = "左眼裸眼视力符号标识 (0-无，1-正，2-负)")
    @ExcelProperty(value = "左眼裸眼视力符号标识", converter = SafeIntegerConverter.class)
    private Integer leftBareVisionSign;
    
    @Schema(description = "左眼球镜")
    @ExcelProperty("左眼球镜")
    private String leftSphere;
    
    @Schema(description = "左眼柱镜")
    @ExcelProperty("左眼柱镜")
    private String leftCylinder;
    
    @Schema(description = "左眼轴位")
    @ExcelProperty(value = "左眼轴位", converter = SafeIntegerConverter.class)
    private Integer leftAxis;
    
    // 右眼数据
    @Schema(description = "右眼裸眼视力")
    @ExcelProperty("右眼裸眼视力")
    private String rightBareVision;
    
    @Schema(description = "右眼裸眼视力符号标识 (0-无，1-正，2-负)")
    @ExcelProperty(value = "右眼裸眼视力符号标识", converter = SafeIntegerConverter.class)
    private Integer rightBareVisionSign;
    
    @Schema(description = "右眼球镜")
    @ExcelProperty("右眼球镜")
    private String rightSphere;
    
    @Schema(description = "右眼柱镜")
    @ExcelProperty("右眼柱镜")
    private String rightCylinder;
    
    @Schema(description = "右眼轴位")
    @ExcelProperty(value = "右眼轴位", converter = SafeIntegerConverter.class)
    private Integer rightAxis;


}
package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "学生信息查询条件DTO")
public class StudentQueryDTO {
    
    @Schema(description = "学生姓名")
    private String name;
    
    @Schema(description = "性别")
    private String gender;
    
    @Schema(description = "身份证号")
    private String idCard;
    
    @Schema(description = "班级")
    private String className;
    
    @Schema(description = "学校ID")
    private String schoolId;
    
    @Schema(description = "家长姓名")
    private String parentName;
    
    @Schema(description = "家长手机号")
    private String parentPhone;
    
    @Schema(description = "省份")
    private String province;
    
    @Schema(description = "城市")
    private String city;
    
    @Schema(description = "创建时间开始")
    private String createTimeStart;
    
    @Schema(description = "创建时间结束")
    private String createTimeEnd;
    
    @Schema(description = "页码，默认1")
    private Integer pageNum = 1;
    
    @Schema(description = "每页大小，默认 10")
    private Integer pageSize = 10;
    
    @Schema(description = "区域代码（6 位行政区划代码，超级管理员可选填，区域管理员自动填充）")
    private String areaCode;
}
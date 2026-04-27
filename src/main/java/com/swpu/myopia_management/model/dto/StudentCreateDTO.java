package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "学生信息创建DTO")
public class StudentCreateDTO {
    
    @Schema(description = "姓名")
    @NotBlank(message = "姓名不能为空")
    private String name;
    
    @Schema(description = "性别")
    private String gender;
    
    @Schema(description = "出生日期")
    private String birthDate;
    
    @Schema(description = "身份证号")

    private String idCard;
    
    @Schema(description = "班级")
    private String className;
    
    @Schema(description = "学校ID")
    @NotBlank(message = "请选择学校")
    private String schoolId;
    
    @Schema(description = "省份")
    private String province;
    
    @Schema(description = "城市")
    private String city;
    
    @Schema(description = "家长姓名")
    private String parentName;
}
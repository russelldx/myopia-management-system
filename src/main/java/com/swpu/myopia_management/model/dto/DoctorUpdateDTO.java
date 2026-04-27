package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "医生信息更新DTO")
public class DoctorUpdateDTO {
    
    @Schema(description = "医生ID")
    @NotBlank(message = "医生ID不能为空")
    private String id;
    
    @Schema(description = "所属机构ID")
    private String institutionId;
    
    @Schema(description = "姓名")
    private String name;
    
    @Schema(description = "身份证号")
    private String idCard;
    
    @Schema(description = "性别")
    private String gender;
    
    @Schema(description = "职称")
    private String title;
    
    @Schema(description = "专业方向")
    private String specialty;
    
    @Schema(description = "执业证书编号")
    private String licenseNumber;
    
    @Schema(description = "所属科室")
    private String department;
    
    @Schema(description = "工作年限")
    private Integer workYears;
    
    @Schema(description = "医生简介")
    private String introduction;
    
    @Schema(description = "状态")
    private String status;
}
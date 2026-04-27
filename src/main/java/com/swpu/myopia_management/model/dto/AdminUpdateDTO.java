package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "管理员信息更新DTO")
public class AdminUpdateDTO {
    
    @Schema(description = "管理员ID")
    @NotBlank(message = "管理员ID不能为空")
    private String id;
    
    @Schema(description = "所属机构ID")
    private String institutionId;
    
    @Schema(description = "姓名")
    private String name;
    
    @Schema(description = "身份证号")
    private String idCard;
    
    @Schema(description = "性别")
    private String gender;
    
    @Schema(description = "管理员角色")
    private String role;
    
    @Schema(description = "管理区域代码（超级管理员为空，区域管理员填写区域编码）")
    private String areaCode;
    
    @Schema(description = "权限列表（JSON格式）")
    private String permissions;
    
    @Schema(description = "所属部门")
    private String department;
    
    @Schema(description = "状态")
    private String status;
}
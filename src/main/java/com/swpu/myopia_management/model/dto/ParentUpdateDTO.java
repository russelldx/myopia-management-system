package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "家长信息更新DTO")
public class ParentUpdateDTO {
    
    @Schema(description = "家长ID")
    @NotBlank(message = "家长ID不能为空")
    private String id;
    
    @Schema(description = "姓名")
    private String name;
    
    @Schema(description = "身份证号")
    private String idCard;
    
    @Schema(description = "性别")
    private String gender;
    
    @Schema(description = "出生日期")
    private String birthDate;
    
    @Schema(description = "邮箱")
    private String email;
    
    @Schema(description = "紧急联系人")
    private String emergencyContact;
    
    @Schema(description = "紧急联系电话")
    private String emergencyPhone;
    
    @Schema(description = "家庭地址")
    private String address;
    
    @Schema(description = "状态")
    private String status;
}
package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "用户信息更新DTO")
public class UserInfoUpdateDTO {
    
    @Schema(description = "用户ID")
    @NotBlank(message = "用户ID不能为空")
    private String id;
    
    @Schema(description = "手机号")
    private String phone;
    
    @Schema(description = "密码")
    private String password;
    
    @Schema(description = "状态")
    private String status;
}
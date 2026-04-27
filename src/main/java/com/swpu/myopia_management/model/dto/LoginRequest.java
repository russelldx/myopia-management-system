package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "登录请求")
public class LoginRequest {
    @Schema(description = "手机号")
    @NotNull(message = "手机号不能为空")
    private String phone;

    @Schema(description = "密码")
    private String password;

    @Schema(description = "验证码")
    private String verificationCode;
    
    @Schema(description = "登录端口(1-家长端,2-医院端,3-管理员端)")
    @NotNull(message = "登录端口不能为空")
    private Integer port;
}

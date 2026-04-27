package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "忘记密码请求")
public class ForgotPasswordRequest {
    @Schema(description = "手机号")
    @NotNull
    private String phone;

    @Schema(description = "验证码")
    @NotNull
    private String verificationCode;

    @Schema(description = "新密码")
    @NotNull
    private String newPassword;
}

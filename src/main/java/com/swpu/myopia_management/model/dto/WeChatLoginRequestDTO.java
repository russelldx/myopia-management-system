package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 微信登录请求DTO
 */
@Data
@Schema(description = "微信登录请求")
public class WeChatLoginRequestDTO {

    @Schema(description = "微信授权码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "微信授权码不能为空")
    private String code;
    
    @Schema(description = "获取手机号的 code（可选）", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String phoneCode;

    @Schema(description = "登录端口类型：1-家长端", requiredMode = Schema.RequiredMode.REQUIRED, defaultValue = "1")
    private Integer port = 1;
}
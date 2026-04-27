package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "登录响应")
public class LoginResponse implements Serializable {
    @Schema(description = "token")
    private String token;

    @Schema(description = "提示信息")
    private String message;
}

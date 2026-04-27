package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "手机验证码请求参数")
public class CodeRequest {
    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "类型(1为登录，2为重置密码，3为绑定学生信息)")
    private Integer type;
}

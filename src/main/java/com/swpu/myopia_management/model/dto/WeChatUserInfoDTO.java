package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 微信用户信息DTO
 */
@Data
@Schema(description = "微信用户信息")
public class WeChatUserInfoDTO {

    @Schema(description = "微信 OpenID")
    private String openId;

    @Schema(description = "微信 UnionID")
    private String unionId;

    @Schema(description = "性别：0-未知，1-男性，2-女性")
    private Integer gender;
    
    @Schema(description = "微信手机号")
    private String phone;
}
package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "微信登录响应")
public class WeChatLoginResponse extends LoginResponse {

    @Schema(description = "是否需要绑定手机号")
    private Boolean needBindPhone;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户昵称")
    private String nickname;

    @Schema(description = "用户头像")
    private String avatar;

    @Schema(description = "登录端口类型")
    private Integer port;

    public static WeChatLoginResponse success(String token, String message) {
        WeChatLoginResponse response = new WeChatLoginResponse();
        response.setToken(token);
        response.setMessage(message);
        response.setNeedBindPhone(false);
        return response;
    }

    public static WeChatLoginResponse needBindPhone(Long userId, Integer port) {
        WeChatLoginResponse response = new WeChatLoginResponse();
        response.setUserId(userId);
        response.setPort(port);
        response.setMessage("请绑定手机号");
        response.setNeedBindPhone(true);
        return response;
    }
}
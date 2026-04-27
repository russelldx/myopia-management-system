package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * SendChatDTO
 *
 * @author russell
 * @date 2026/3/25
 */
@Data
@Schema(description = "发送聊天信息DTO")
@AllArgsConstructor
@NoArgsConstructor
public class SendChatDTO {
    @Schema(description = "接收者手机号, 仅管理员向家长发送时指定该字段")
    private String receiverPhone;

    @Schema(description = "消息类型（1-文本，2-图片）")
    @NotNull
    private Integer recordType;

    @Schema(description = "消息内容")
    @NotBlank
    private String content;
}

package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 根据手机号列表发送微信消息请求DTO
 */
@Data
@Schema(description = "根据手机号列表发送微信消息请求")
@AllArgsConstructor
@NoArgsConstructor
public class WeChatSendByPhonesDTO {
    
    @NotEmpty(message = "手机号列表不能为空")
    @Schema(description = "目标用户手机号列表", required = true, example = "[\"13800138000\", \"13900139000\"]")
    private List<String> phoneList;
    
    @NotBlank(message = "消息标题不能为空")
    @Schema(description = "消息标题", required = true, example = "系统通知")
    private String title;
    
    @NotBlank(message = "消息内容不能为空")
    @Schema(description = "消息内容", required = true, example = "这是一条测试消息")
    private String content;
}

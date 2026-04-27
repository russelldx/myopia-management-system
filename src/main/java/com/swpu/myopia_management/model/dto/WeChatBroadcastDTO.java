package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 管理员群发消息请求DTO
 */
@Data
@Schema(description = "管理员群发消息请求")
@AllArgsConstructor
@NoArgsConstructor
public class WeChatBroadcastDTO {
    
    @NotBlank(message = "消息标题不能为空")
    @Schema(description = "消息标题", required = true, example = "系统通知")
    private String title;
    
    @NotBlank(message = "消息内容不能为空")
    @Schema(description = "消息内容", required = true, example = "系统将于今晚22:00-23:00进行维护")
    private String content;
    
    @Schema(description = "目标区域代码（为空则发送给所有区域）", example = "510100")
    private String targetAreaCode;
    
    @Schema(description = "目标用户类型（PARENT-家长，ALL-所有用户）", example = "PARENT")
    private String userType = "PARENT";
}

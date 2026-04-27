package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * ChatRecordVO
 * 聊天记录VO
 * @author russell
 * @date 2026/3/26
 */
@Schema(description = "聊天记录VO")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatRecordVO {
    @Schema(description = "聊天记录ID")
    private String id;

    @Schema(description = "是否是自己发送的消息")
    private Boolean isSelf;

    @Schema(description = "发送者手机号")
    private String senderPhone;

    @Schema(description = "消息类型（1-文本，2-图片）")
    private Integer recordType;

    @Schema(description = "消息内容")
    private String content;

    @Schema(description = "是否已读：0-未读 1-已读")
    private Integer isRead;

    @Schema(description = "阅读者手机号")
    private String readerPhone;

    @Schema(description = "已读时间")
    private LocalDateTime readTime;

    @Schema(description = "发送时间")
    private LocalDateTime createdAt;
}

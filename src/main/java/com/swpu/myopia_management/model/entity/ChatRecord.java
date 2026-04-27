package com.swpu.myopia_management.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 聊天记录实体
 */
@Data
@TableName("chat_record")
@AllArgsConstructor
@Builder
@NoArgsConstructor
public class ChatRecord {

    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 发送者手机号
     */
    private String senderPhone;

    /**
     * 发送者身份
     */
    private String senderType;

    /**
     * 接收者手机号
     */
    private String receiverPhone;

    /**
     * 接收者身份
     */
    private String receiverType;

    /**
     * 聊天记录类型（1-文本，2-图片）
     */
    private Integer recordType;

    /**
     * 聊天内容
     */
    private String content;

    /**
     * 是否已读：0-未读 1-已读
     */
    private Integer isRead;

    /**
     * 阅读者手机号
     */
    private String readerPhone;

    /**
     * 阅读时间
     */
    private LocalDateTime readTime;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}

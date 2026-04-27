package com.swpu.myopia_management.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 消息实体
 */
@Data
@TableName("message")
@AllArgsConstructor
@Builder
@NoArgsConstructor
public class Message {

    /**
     * 消息ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 发送者手机号（系统消息为NULL）
     */
    private String senderId;

    /**
     * 接收者手机号(多个手机号以逗号分隔)
     */
    private String receiverId;

    /**
     * 消息标题
     */
    private String title;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 消息图片URL（多个URL以逗号分隔，最多10张）
     */
    private String images;

    /**
     * 消息类型：1-配镜提醒 2-叫号通知 3-报告生成 4-复查提醒 5-视力预警 6-系统通知 7-意见反馈
     */
    private Integer type;

    /**
     * 是否已读：0-未读 1-已读
     */
    private Integer isRead;

    /**
     * 阅读时间
     */
    private LocalDateTime readTime;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}

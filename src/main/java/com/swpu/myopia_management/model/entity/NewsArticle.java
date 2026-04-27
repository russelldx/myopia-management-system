package com.swpu.myopia_management.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 新闻文章实体类
 */
@Data
@TableName(value = "news_article")
public class NewsArticle {
    /**
     * 文章ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 文章标题
     */
    private String title;

    /**
     * 文章来源
     */
    private String source;

    /**
     * 文章链接
     */
    private String link;

    /**
     * 封面图片URL
     */
    private String coverImage;

    /**
     * 文章概述/摘要
     */
    private String summary;

    /**
     * 类型标签列表（逗号分隔的字符串）
     */
    private String tags;

    /**
     * 浏览次数
     */
    private Integer viewCount;

    /**
     * 状态（0-草稿，1-发布，2-下架）
     */
    private Integer status;

    /**
     * 发布时间
     */
    private LocalDateTime publishTime;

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

    /**
     * 创建者 ID（管理员 ID）
     */
    private String creatorId;


}
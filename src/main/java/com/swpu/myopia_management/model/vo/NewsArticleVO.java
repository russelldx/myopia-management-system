package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 新闻文章响应VO
 */
@Data
@Schema(description = "新闻文章响应")
public class NewsArticleVO {

    @Schema(description = "文章ID")
    private String id;

    @Schema(description = "文章标题")
    private String title;

    @Schema(description = "文章来源")
    private String source;

    @Schema(description = "文章链接")
    private String link;

    @Schema(description = "封面图片URL")
    private String coverImage;

    @Schema(description = "文章概述/摘要")
    private String summary;

    @Schema(description = "类型标签列表")
    private List<String> tags;

    @Schema(description = "浏览次数")
    private Integer viewCount;

    @Schema(description = "文章状态（0-草稿，1-发布，2-下架）")
    private Integer status;

    @Schema(description = "状态描述")
    private String statusDesc;

    @Schema(description = "发布时间")
    private LocalDateTime publishTime;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

    @Schema(description = "创建者 ID")
    private String creatorId;

    @Schema(description = "创建者姓名")
    private String creatorName;
}
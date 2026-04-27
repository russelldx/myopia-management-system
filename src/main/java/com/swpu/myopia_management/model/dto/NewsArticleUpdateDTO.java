package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;


import java.util.List;

/**
 * 新闻文章更新请求DTO
 */
@Data
@Schema(description = "新闻文章更新请求")
public class NewsArticleUpdateDTO {

    @Schema(description = "文章ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "文章ID不能为空")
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

    @Schema(description = "类型标签ID列表")
    private List<String> tagIds;

    @Schema(description = "文章状态（0-草稿，1-发布，2-下架）")
    private Integer status;

    @Schema(description = "发布时间")
    private String publishTime;
}
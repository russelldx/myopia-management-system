package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 新闻文章查询请求 DTO
 */
@Data
@Schema(description = "新闻文章查询请求")
public class NewsArticleQueryDTO {

    @Schema(description = "当前页码，从 1 开始")
    private Integer current = 1;

    @Schema(description = "每页大小")
    private Integer size = 10;

    @Schema(description = "文章标题（模糊查询）")
    private String title;

    @Schema(description = "文章来源（模糊查询）")
    private String source;

    @Schema(description = "标签 ID（精确查询）")
    private String tagId;

    @Schema(description = "文章状态（0-草稿，1-发布，2-下架）")
    private Integer status;

    @Schema(description = "创建者姓名（模糊查询）")
    private String creatorName;

    @Schema(description = "创建者 ID（区域管理员专用，自动设置为当前用户手机号）")
    private String creatorId;

    @Schema(description = "不用填")
    private String orderBy = "publish_time";

    @Schema(description = "不用填")
    private String orderDirection = "desc";
}

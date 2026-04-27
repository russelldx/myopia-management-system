package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 专家风采分页查询请求 DTO
 */
@Data
@Schema(description = "专家风采分页查询请求")
public class ExpertQueryDTO {

    @Schema(description = "当前页码，从 1 开始")
    private Integer current = 1;

    @Schema(description = "每页大小")
    private Integer size = 10;

    @Schema(description = "姓名（模糊查询）")
    private String name;

    @Schema(description = "身份/职称（模糊查询）")
    private String title;

    @Schema(description = "所属区域代码（6 位行政区划代码，精确查询）")
    private String areaCode;

    @Schema(description = "状态（0-隐藏，1-显示）")
    private Integer status;

    @Schema(description = "排序字段（sort_order 或 created_at）")
    private String orderBy = "sort_order";

    @Schema(description = "排序方向（asc 或 desc）")
    private String orderDirection = "desc";
}

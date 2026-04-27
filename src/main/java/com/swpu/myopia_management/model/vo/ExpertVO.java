package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 专家风采响应 VO
 */
@Data
@Schema(description = "专家风采响应")
public class ExpertVO {

    @Schema(description = "专家 ID")
    private String id;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "身份/职称")
    private String title;

    @Schema(description = "简介")
    private String introduction;

    @Schema(description = "图片 URL")
    private String imageUrl;

    @Schema(description = "所属区域代码")
    private String areaCode;

    @Schema(description = "省份名称（如：四川省）")
    private String provinceName;
    
    @Schema(description = "城市名称（如：成都市；若区域代码为省级则此字段为空）")
    private String cityName;

    @Schema(description = "所属区域名称（已废弃，请使用 provinceName 和 cityName）")
    @Deprecated
    private String areaName;

    @Schema(description = "排序权重")
    private Integer sortOrder;

    @Schema(description = "状态（0-隐藏，1-显示）")
    private Integer status;

    @Schema(description = "状态描述")
    private String statusDesc;
}

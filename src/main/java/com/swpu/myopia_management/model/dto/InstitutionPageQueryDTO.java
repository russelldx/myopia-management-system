package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 机构分页查询DTO
 *
 */
@Data
@Schema(description = "机构分页查询DTO")
public class InstitutionPageQueryDTO {

    @Schema(description = "页码", example = "1")
    private Integer pageNum = 1;

    @Schema(description = "每页大小", example = "10")
    private Integer pageSize = 10;

    @Schema(description = "机构名称")
    private String name;

    @Schema(description = "机构类型：学校, 医院, 其他")
    private String type;

    @Schema(description = "省份")
    private String province;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "状态：正常，停用")
    private String status;
    
    @Schema(description = "区域代码（6 位行政区划代码，超级管理员可选填，区域管理员自动填充）")
    private String areaCode;
}
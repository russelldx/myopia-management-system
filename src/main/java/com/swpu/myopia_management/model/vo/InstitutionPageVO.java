package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 机构分页查询VO
 *
 */
@Data
@Schema(description = "机构分页查询VO")
public class InstitutionPageVO {

    @Schema(description = "机构ID")
    private String id;

    @Schema(description = "机构名称")
    private String name;

    @Schema(description = "机构类型")
    private String type;

    @Schema(description = "详细地址")
    private String address;

    @Schema(description = "省份")
    private String province;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "区县")
    private String district;

    @Schema(description = "机构资质等级")
    private String qualificationLevel;

    @Schema(description = "机构营业时间")
    private String businessHours;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "机构logo地址")
    private String logo;

    @Schema(description = "机构简介")
    private String introduction;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
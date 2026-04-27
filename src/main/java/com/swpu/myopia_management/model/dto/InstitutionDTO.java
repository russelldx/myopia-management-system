package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 机构添加/更新DTO
 *
 */
@Data
@Schema(description = "机构添加/更新DTO")
public class InstitutionDTO {

    @Schema(description = "机构ID（更新时需要）")
    private String id;

    @Schema(description = "机构名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "机构名称不能为空")
    private String name;

    @Schema(description = "机构类型：学校, 医院, 其他", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "机构类型不能为空")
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

    @Schema(description = "机构简介")
    private String introduction;

    @Schema(description = "状态：正常, 停用")
    private String status = "正常";
}
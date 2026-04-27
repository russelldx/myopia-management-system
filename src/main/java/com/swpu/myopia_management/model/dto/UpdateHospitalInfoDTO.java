package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * UpdateHospitalInfoDTO
 * 更新医院信息DTO
 * @author russell
 * @date 2026/2/10
 */
@Schema(description = "更新医院信息DTO")
@Data
public class UpdateHospitalInfoDTO {
    @Schema(description = "医院ID")
    @NotNull
    private String id;

    @Schema(description = "医院名称")
    @NotBlank
    private String name;

    @Schema(description = "详细地址")
    private String address;

    @Schema(description = "省份")
    private String province;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "区县")
    private String district;

    @Schema(description = "资质等级(如 三甲医院)")
    private String qualificationLevel;

    @Schema(description = "咨询电话")
    private String contactPhone;

    @Schema(description = "营业时间(如08:00 - 18:00)")
    private String businessHours;

    @Schema(description = "机构简介,500字以内")
    private String introduction;

    @Schema(description = "医院logo图片地址")
    private String logo;
}

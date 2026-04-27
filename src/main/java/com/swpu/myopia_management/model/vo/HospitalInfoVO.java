package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * HospitalInfoVO
 * 医院信息VO
 * @author russell
 * @date 2026/2/10
 */
@Schema(description = "医院信息VO")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class HospitalInfoVO {
    @Schema(description = "医院ID")
    private String id;

    @Schema(description = "医院名称")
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

    @Schema(description = "机构简介")
    private String introduction;

    @Schema(description = "医院logo图片地址")
    private String logo;

}

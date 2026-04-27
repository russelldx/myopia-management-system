package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AddServiceTypeDTO
 * 添加服务类型DTO
 * @author russell
 * @date 2026/4/11
 */
@Schema(description = "添加服务类型DTO，（一种服务就是一种礼包）")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddServiceTypeDTO {
    @Schema(description = "分组ID")
    @NotBlank(message = "分组ID不能为空")
    private String giftGroupId;

    @Schema(description = "礼包名称, 如 配镜专项减免，视功能训练体验，专家绿色通道等")
    @NotBlank(message = "礼包名称不能为空")
    private String giftName;

    @Schema(description = "具体内容，如：凭处方在指定眼镜店配镜，镜架五折优惠，镜片（单光/周边离焦）立减200元")
    @NotBlank(message = "具体内容不能为空")
    private String content;

    @Schema(description = "适用人群")
    private String targetAudience;

    @Schema(description = "价值, 如¥400-600")
    private String value;
}

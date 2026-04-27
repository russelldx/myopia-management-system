package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * SendCouponRequestDTO
 * 发放优惠券DTO
 * @author russell
 * @date 2026/2/3
 * @deprecated 优惠券功能已废弃
 */
@Schema(description = "优惠券发放")
@Deprecated
@AllArgsConstructor
@Data
public class SendCouponRequestDTO {
    @Schema(description = "机构ID(当前仅支持管理员机构发放)")
    @NotBlank
    private String institutionId;

    @Schema(description = "机构名称")
    private String institutionName;

    @Schema(description = "优惠券名称")
    private String name;

    @Schema(description = "优惠券类型(1:检查券, 2:配镜券, 3:训练券, 4:综合券")
    @NotNull
    @Max(4)
    @Min(1)
    private Integer type;

    @Schema(description = "优惠券描述")
    private String description;

    @Schema(description = "用户最大领取优惠券数量", defaultValue = "1")
    @Min(1)
    @NotNull
    private Integer maxCouponCount;

    @Schema(description = "使用规则")
    private String usageRules;

}

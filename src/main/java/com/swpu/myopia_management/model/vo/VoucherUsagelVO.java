package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * VoucherUsagelVO
 * 用于医院端查看预约时使用的优惠券
 * @author russell
 * @date 2026/3/24
 * @deprecated 优惠券功能已废弃
 */
@Schema(description = "用于医院端查看预约时使用的优惠券")
@Deprecated
@Data
@AllArgsConstructor
@NoArgsConstructor
public class VoucherUsagelVO {
    @Schema(description = "发放机构名称")
    private String institutionName;

    @Schema(description = "公益券名称")
    private String name;

    @Schema(description = "券类型(1:检查券,2:配镜券,3:训练券,4:综合券)")
    private Integer type;

    @Schema(description = "券描述")
    private String description;

    @Schema(description = "使用规则")
    private String usageRules;
}

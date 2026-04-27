package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * VoucherVO
 *
 * @author russell
 * @date 2026/2/3
 * @deprecated 优惠券功能已废弃
 */

@Schema(description = "机构已发放优惠券类型信息")
@Deprecated
@Data
@AllArgsConstructor
@NoArgsConstructor
public class VoucherVO {
    @Schema(description = "公益券ID")
    private String id;

    @Schema(description = "发放机构ID")
    private String institutionId;

    @Schema(description = "发放机构名称")
    private String institutionName;

    @Schema(description = "公益券名称")
    private String name;

    @Schema(description = "券类型(1:检查券,2:配镜券,3:训练券,4:综合券)")
    private Integer type;

    @Schema(description = "券描述")
    private String description;

    @Schema(description = "用户最大领取数量")
    private Integer maxCouponCount;

    @Schema(description = "有效期开始")
    private LocalDate validStartDate;

    @Schema(description = "有效期结束")
    private LocalDate validEndDate;

    @Schema(description = "使用规则")
    private String usageRules;

    @Schema(description = "状态(1:可领取, 2:已过期, 3:已下架, 4:已领取)")
    private Integer status;
}

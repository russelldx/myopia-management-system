package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * VoucherUsageCountVO
 * 优惠券使用统计VO
 * @author russell
 * @date 2026/4/1
 * @deprecated 优惠券功能已废弃
 */
@Schema(description = "医生端查看优惠券使用统计VO")
@Deprecated
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VoucherUsageCountVO {
    @Schema(description = "检查券使用次数")
    private Integer checkVoucherUsageCount;

    @Schema(description = "训练券使用次数")
    private Integer trainVoucherUsageCount;
}

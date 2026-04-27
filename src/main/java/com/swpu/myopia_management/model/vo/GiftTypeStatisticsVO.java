package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 公益礼包按礼包类型统计VO
 */
@Schema(description = "公益礼包按礼包类型统计")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GiftTypeStatisticsVO {

    @Schema(description = "礼包ID")
    private Long giftId;

    @Schema(description = "礼包类型（服务名称）")
    private String serviceName;

    @Schema(description = "礼包名称")
    private String giftName;

    @Schema(description = "领取数量（已领取+已核销）")
    private Long claimCount;

    @Schema(description = "核销数量")
    private Long verifyCount;
}

package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 公益礼包统计VO（管理员端）
 */
@Schema(description = "公益礼包统计VO")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GiftStatisticsVO {

    @Schema(description = "领取数量（已领取+已核销）")
    private Long claimCount;

    @Schema(description = "核销数量")
    private Long verifyCount;

    @Schema(description = "按分组统计列表")
    private List<GiftGroupStatisticsVO> groupStats;

    @Schema(description = "按礼包类型统计列表")
    private List<GiftTypeStatisticsVO> giftTypeStats;
}

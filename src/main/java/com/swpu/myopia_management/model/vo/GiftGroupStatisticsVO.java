package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 公益礼包按分组统计VO
 */
@Schema(description = "公益礼包按分组统计")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GiftGroupStatisticsVO {

    @Schema(description = "分组ID")
    private String groupId;

    @Schema(description = "分组名称")
    private String groupName;

    @Schema(description = "领取数量（已领取+已核销）,医院端查询时该字段返回null")
    private Long claimCount;

    @Schema(description = "核销数量")
    private Long verifyCount;
}

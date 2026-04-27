package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 公益礼包领取记录VO
 */
@Schema(description = "公益礼包领取记录VO")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GiftClaimRecordVO {

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "分组ID")
    private String groupId;

    @Schema(description = "礼包类型（服务名称）")
    private String serviceName;

    @Schema(description = "礼包名称")
    private String giftName;

    @Schema(description = "患者姓名")
    private String patientName;

    @Schema(description = "家长电话")
    private String parentPhone;

    @Schema(description = "券码")
    private String voucherCode;

    @Schema(description = "领取时间")
    private LocalDateTime claimTime;

    @Schema(description = "状态：2-已领取 3-已核销")
    private Integer status;
}

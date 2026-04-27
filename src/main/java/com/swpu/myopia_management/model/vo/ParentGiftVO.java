package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 家长礼包VO
 * 用于返回家长端礼包信息，包含礼包详情和领取状态
 */
@Schema(description = "家长礼包VO")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ParentGiftVO {
    @Schema(description = "家长礼包关联记录ID")
    private Long id;

    @Schema(description = "礼包类型")
    private String serviceName;

    @Schema(description = "礼包名称")
    private String giftName;

    @Schema(description = "礼包内容")
    private String content;

    @Schema(description = "适用人群")
    private String targetAudience;

    @Schema(description = "价值")
    private String value;

    @Schema(description = "患者ID")
    private String patientId;

    @Schema(description = "患者姓名")
    private String patientName;

    @Schema(description = "券码")
    private String voucherCode;

    @Schema(description = "条形码Base64图片（已领取/已使用状态时返回）")
    private String barcodeBase64;

    @Schema(description = "状态（1-未领取，2-已领取，3-已使用，4-已失效）")
    private Integer status;

    @Schema(description = "领取时间")
    private LocalDateTime claimTime;

    @Schema(description = "核销地点")
    private String verifyLocation;

    @Schema(description = "核销时间")
    private LocalDateTime verifyTime;

    @Schema(description = "核销人")
    private String verifier;

    @Schema(description = "创建时间（发放时间）")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

}

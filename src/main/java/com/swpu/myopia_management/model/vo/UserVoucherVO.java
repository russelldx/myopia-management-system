package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * UserVoucherVO
 *
 * @author russell
 * @date 2026/1/30
 * @deprecated 优惠券功能已废弃
 */
@Data
@Schema(description = "用户已领取优惠券")
@Deprecated
@AllArgsConstructor
@NoArgsConstructor
public class UserVoucherVO {

    @Schema(description = "用户持有记录id")
    private String id;

    @Schema(description = "优惠券ID")
    private String voucherId;

    @Schema(description = "优惠券码")
    private String voucherCode;

    @Schema(description = "使用状态 (1:未使用, 2:已使用, 3:已过期)")
    private Integer status;

    @Schema(description = "优惠券类型")
    private Integer type;

    @Schema(description = "领取时间")
    private LocalDateTime receiveTime;

    @Schema(description = "使用时间")
    private LocalDateTime usedTime;

    @Schema(description = "过期时间")
    private LocalDate expireDate;

    @Schema(description = "发放机构ID")
    private String institutionId;

    @Schema(description = "使用机构ID")
    private String usedInstitutionId;

    @Schema(description = "使用机构名称")
    private String usedInstitutionName;

    @Schema(description = "使用规则")
    private String usageRules;

    @Schema(description = "关联预约记录号")
    private String orderNumber;

    @Schema(description = "备注")
    private String note;

}
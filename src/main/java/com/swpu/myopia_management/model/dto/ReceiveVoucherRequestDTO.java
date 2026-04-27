package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * ReceiveVoucherRequestDTO
 * 领取优惠券请求
 * @author russell
 * @date 2026/2/3
 * @deprecated 优惠券功能已废弃
 */
@Schema(description = "领取优惠券请求体")
@Deprecated
@AllArgsConstructor
@Data
public class ReceiveVoucherRequestDTO {
    @Schema(description = "优惠券ID")
    @NotBlank
    private String voucherId;

    @Schema(description = "优惠券所属机构ID(机构和优惠券必须关联上，否则领取失败)")
    @NotBlank
    private String institutionId;
}

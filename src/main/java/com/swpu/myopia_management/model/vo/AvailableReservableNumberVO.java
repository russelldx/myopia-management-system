package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AvailableReservableNumberVO
 * 可预约号源VO
 * @author russell
 * @date 2026/3/11
 */
@Schema(description = "可预约号源VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AvailableReservableNumberVO {
    @Schema(description = "时间段")
    private Integer timeSlot;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "可预约人数")
    private Integer availableNumber;
}

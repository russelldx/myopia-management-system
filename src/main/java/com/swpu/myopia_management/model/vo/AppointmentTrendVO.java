package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * AppointmentTrendVO
 * 挂号趋势
 * @author russell
 * @date 2026/2/11
 */
@Schema(description = "挂号趋势")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppointmentTrendVO {

    @Schema(description = "日期(格式: yyyy-MM-dd)")
    private LocalDate date;
    @Schema(description = "挂号数量")
    private Long count;
}

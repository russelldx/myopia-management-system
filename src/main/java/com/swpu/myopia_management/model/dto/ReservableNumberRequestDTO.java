package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * ReservableNumberRequestDTO
 * 可预约数量请求DTO
 * @author russell
 * @date 2026/1/28
 */
@Schema(description = "查询可预约数量请求")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReservableNumberRequestDTO {
    @Schema(description = "机构ID")
    @NotBlank
    private String institutionId;

    @Schema(description = "日期")
    @NotNull
    private LocalDate date;

    @Schema(description = "号源类型：1-常规检查/2-视功能训练 (两种类型查询结果相同)")
    @NotNull
    @Min(1)
    @Max(2)
    private Integer type;

    @Schema(description = "如果查询所有时间段，则不设置该字段<br>时间段</br>0: 07:30 - 08:00</br>1: 08:00 - 08:30</br> 2: 08:30 - 09:00</br> 3: 09:00 - 09:30</br>4: 09:30 - 10:00</br>5: 10:00 - 10:30</br>6: 10:30 - 11:00</br>7: 11:00 - 11:30</br>8: 11:30 - 12:00</br>9: 14:00 - 14:30</br>10: 14:30 - 15:00</br>11: 15:00 - 15:30</br>12: 15:30 - 16:00</br>13: 16:00 - 16:30</br>14: 16:30 - 17:00</br>15: 17:00 - 17:30</br>16: 17:30 - 18:00</br>17: 18:00 - 18:30</br>18: 18:30 - 19:00")
    @Min(0)
    @Max(18)
    private Integer timeSlot;
}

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
 * NumberSourceAddRequestDTO
 * 医院号源添加请求DTO
 * @author russell
 * @date 2026/1/28
 */
@Data
@Schema(description = "医院号源添加请求")
@AllArgsConstructor
@NoArgsConstructor
public class NumberSourceAddRequestDTO {
    @Schema(description = "医疗机构id")
    @NotBlank
    private String institutionId;

    @Schema(description = "放号日期", example = "2026-01-28")
    @NotNull
    private LocalDate releaseDate;

    @Schema(description = "时间段</br>0: 07:30 - 08:00</br>1: 08:00 - 08:30</br> 2: 08:30 - 09:00</br> 3: 09:00 - 09:30</br>4: 09:30 - 10:00</br>5: 10:00 - 10:30</br>6: 10:30 - 11:00</br>7: 11:00 - 11:30</br>8: 11:30 - 12:00</br>9: 14:00 - 14:30</br>10: 14:30 - 15:00</br>11: 15:00 - 15:30</br>12: 15:30 - 16:00</br>13: 16:00 - 16:30</br>14: 16:30 - 17:00</br>15: 17:00 - 17:30</br>16: 17:30 - 18:00</br>17: 18:00 - 18:30</br>18: 18:30 - 19:00")
    @NotNull
    @Min(0)
    @Max(18)
    private Integer timeSlot;

    @Schema(description = "号源数量, 默认为3", example = "3")
    @NotNull
    @Min(1)
    private Integer maxSlots = 3;
}

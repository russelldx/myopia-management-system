package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;


/**
 * NumberSourceVO
 *
 * @author russell
 * @date 2026/1/28
 */
@Data
@Schema(description = "号源返回实体")
public class NumberSourceVO implements Serializable {
    @Schema(description = "主键ID")
    private String id;

    @Schema(description = "号源日期")
    private LocalDate releaseDate;

    @Schema(description = " 时间段</br>0: 07:30 - 08:00</br>1: 08:00 - 08:30</br> 2: 08:30 - 09:00</br> 3: 09:00 - 09:30</br>4: 09:30 - 10:00</br>5: 10:00 - 10:30</br>6: 10:30 - 11:00</br>7: 11:00 - 11:30</br>8: 11:30 - 12:00</br>9: 14:00 - 14:30</br>10: 14:30 - 15:00</br>11: 15:00 - 15:30</br>12: 15:30 - 16:00</br>13: 16:00 - 16:30</br>14: 16:30 - 17:00</br>15: 17:00 - 17:30</br>16: 17:30 - 18:00</br>17: 18:00 - 18:30</br>18: 18:30 - 19:00")
    private Integer timeSlot;

    @Schema(description = "最大号源数")
    private Integer maxSlots;

    @Schema(description = "可用号源数")
    private Integer availableSlots;
}

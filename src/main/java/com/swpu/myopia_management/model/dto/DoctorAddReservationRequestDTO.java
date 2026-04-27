package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * 医生加号请求DTO
 */
@Data
@Schema(description = "医生加号请求")
public class DoctorAddReservationRequestDTO {

    @Schema(description = "患者身份证号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "患者身份证号不能为空")
    private String patientIdCard;

    @Schema(description = "患者姓名", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "患者姓名不能为空")
    private String patientName;

    @Schema(description = "医疗机构id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "医疗机构id不能为空")
    private String institutionId;

    @Schema(description = "预约类型：1-常规检查/2-视功能训练", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "预约类型不能为空")
    private Integer appointmentType;

    @Schema(description = "预约日期", example = "2026-03-01", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "预约日期不能为空")
    private LocalDate scheduleDate;

    @Schema(description = "时间段</br>0: 07:30 - 08:00</br>1: 08:00 - 08:30</br> 2: 08:30 - 09:00</br> 3: 09:00 - 09:30</br>4: 09:30 - 10:00</br>5: 10:00 - 10:30</br>6: 10:30 - 11:00</br>7: 11:00 - 11:30</br>8: 11:30 - 12:00</br>9: 14:00 - 14:30</br>10: 14:30 - 15:00</br>11: 15:00 - 15:30</br>12: 15:30 - 16:00</br>13: 16:00 - 16:30</br>14: 16:30 - 17:00</br>15: 17:00 - 17:30</br>16: 17:30 - 18:00</br>17: 18:00 - 18:30</br>18: 18:30 - 19:00",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "时间段不能为空")
    private Integer timeSlot;
}
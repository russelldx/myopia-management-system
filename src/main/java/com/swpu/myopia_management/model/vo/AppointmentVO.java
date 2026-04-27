package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * AppointmentVO
 * 预约详情VO
 * @author russell
 * @date 2026/1/28
 */

@Schema(description = "预约详情")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppointmentVO implements Serializable {
    @Schema(description = "主键ID")
    private String id;

    @Schema(description = "患者ID")
    private String patientId;

    @Schema(description = "患者名称")
    private String patientName;

    @Schema(description = "预约日期")
    private LocalDate scheduleDate;

    @Schema(description = "时间段</br>0: 07:30 - 08:00</br>1: 08:00 - 08:30</br> 2: 08:30 - 09:00</br> 3: 09:00 - 09:30</br>4: 09:30 - 10:00</br>5: 10:00 - 10:30</br>6: 10:30 - 11:00</br>7: 11:00 - 11:30</br>8: 11:30 - 12:00</br>9: 14:00 - 14:30</br>10: 14:30 - 15:00</br>11: 15:00 - 15:30</br>12: 15:30 - 16:00</br>13: 16:00 - 16:30</br>14: 16:30 - 17:00</br>15: 17:00 - 17:30</br>16: 17:30 - 18:00</br>17: 18:00 - 18:30</br>18: 18:30 - 19:00")
    private Integer timeSlot;

    @Schema(description = "时间段描述")
    private String timeSlotDesc;

    @Schema(description = "预约类型：1-常规检查/2-视功能训练")
    private Integer appointmentType;

    @Schema(description = "预约类型描述：常规检查/视功能训练")
    private String appointmentTypeDesc;

    @Schema(description = "是否初诊")
    private Boolean isFirstVisit;

    @Schema(description = "医疗机构名称")
    private String institutionName;

    @Schema(description = "医疗机构ID")
    private String institutionId;

    @Schema(description = "预约状态：0-待就诊，1-就诊中，2-已就诊，3-已过期，-1-已取消")
    private Integer status;


    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

}

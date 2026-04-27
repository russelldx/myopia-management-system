package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 已接诊患者列表查询DTO

 */
@Data
@Schema(description = "已接诊患者列表查询DTO")
public class PatientListQueryDTO {

    @Schema(description = "当前页码，从1开始")
    private Integer current = 1;

    @Schema(description = "每页大小")
    private Integer size = 10;

    @Schema(description = "患者姓名（模糊查询）")
    private String patientName;

    @Schema(description = "手机号（模糊查询）")
    private String phone;

    @Schema(description = "就诊时间范围开始日期")
    private java.time.LocalDate startDate;

    @Schema(description = "就诊时间范围结束日期")
    private java.time.LocalDate endDate;
}
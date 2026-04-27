package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * PatientQueryCommonDTO
 * 患者查询通用DTO
 * @author russell
 * @date 2026/2/13
 */
@Schema(description = "患者查询通用DTO")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PatientQueryCommonDTO {
    @Schema(description = "医院ID")
    @NotBlank
    private String hospitalId;

    @Schema(description = "当前页码，从1开始")
    @Min(value = 1, message = "当前页码必须大于等于1")
    private Integer current = 1;

    @Schema(description = "每页大小")
    @Min(value = 1, message = "每页大小必须大于等于1")
    private Integer size = 10;

    @Schema(description = "患者姓名（模糊查询）")
    private String patientName;

    @Schema(description = "手机号（模糊查询）")
    private String phone;

    @Schema(description = "身份证号（模糊查询）")
    private String idCard;

    @Schema(description = "学校ID")
    private String schoolId;

    @Schema(description = "就诊状态(0:查询所有, 1:待就诊, 2:就诊中, 3:已就诊), 注意与响应参数里的 状态数字 区别")
    private Integer visitStatus;

    @Schema(description = "就诊类型(0:查询所有, 1:初诊, 2:复诊, 3:训练), 注意与响应参数里的 类型数字 区别")
    private Integer visitType;

    @Schema(description = "就诊时间范围开始日期")
    private java.time.LocalDate startDate;

    @Schema(description = "就诊时间范围结束日期")
    private java.time.LocalDate endDate;

    @Schema(description = "研究分组ID列表（多选过滤）")
    private List<String> researchGroupIds;
}

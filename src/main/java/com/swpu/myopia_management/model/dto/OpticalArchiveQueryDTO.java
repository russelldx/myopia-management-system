package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 视光档案查询DTO
 */
@Data
@Schema(description = "视光档案查询请求")
public class OpticalArchiveQueryDTO {

    @Schema(description = "患者ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "患者ID不能为空")
    private String patientId;

    @Schema(description = "是否包含视力检查记录", defaultValue = "true")
    private Boolean includeVisionExamination = true;

    @Schema(description = "是否包含视功能检查记录", defaultValue = "true")
    private Boolean includeVisualFunctionTest = true;

    @Schema(description = "是否包含复诊记录", defaultValue = "true")
    private Boolean includeFollowupRecord = true;

    @Schema(description = "查询的视力检查记录数量", defaultValue = "10")
    private Integer visionExamLimit = 10;

    @Schema(description = "查询的视功能检查记录数量", defaultValue = "10")
    private Integer visualFuncLimit = 10;

    @Schema(description = "查询的复诊记录数量", defaultValue = "10")
    private Integer followupLimit = 10;
}
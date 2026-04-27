package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

/**
 * 患者研究分组修改 DTO
 */
@Data
@Schema(description = "患者研究分组修改请求")
public class PatientResearchGroupDTO {
    
    @NotBlank(message = "患者ID不能为空")
    @Schema(description = "患者ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String patientId;
    
    @Schema(description = "研究分组ID列表（传空列表表示清空所有分组）")
    private List<String> researchGroupIds;
}

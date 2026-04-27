package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 患者研究分组 VO
 */
@Data
@Schema(description = "患者研究分组信息")
@AllArgsConstructor
@NoArgsConstructor
public class PatientResearchGroupsVO {
    
    @Schema(description = "患者ID")
    private String patientId;
    
    @Schema(description = "研究分组ID列表")
    private List<String> researchGroupIds;
    
    @Schema(description = "研究分组名称列表")
    private List<String> researchGroupNames;
}

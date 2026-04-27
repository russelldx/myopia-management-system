package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 视光档案更新请求 DTO
 * 用于根据各表 ID 更新历史记录
 */
@Data
@Schema(description = "视光档案更新请求")
public class OpticalArchiveUpdateDTO {
    
    @Schema(description = "视光档案主表 ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String archiveId;
    
    @Schema(description = "视力检查记录 ID")
    private String visionExaminationId;
    
    @Schema(description = "视功能检查记录 ID")
    private String visualFunctionTestId;
    
    @Schema(description = "复诊记录 ID")
    private String followupRecordId;
    
    @Schema(description = "视力检查数据")
    private OpticalArchiveCreateDTO.VisionExaminationDTO visionExamination;
    
    @Schema(description = "视功能检查数据")
    private OpticalArchiveCreateDTO.VisualFunctionTestDTO visualFunctionTest;
    
    @Schema(description = "复诊记录数据")
    private OpticalArchiveCreateDTO.FollowupRecordDTO followupRecord;
}

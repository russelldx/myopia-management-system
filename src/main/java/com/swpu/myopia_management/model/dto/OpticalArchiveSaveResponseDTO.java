package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 视光档案保存响应 DTO
 * 用于返回各子表的 ID 供前端回显
 */
@Data
@Schema(description = "视光档案保存响应")
public class OpticalArchiveSaveResponseDTO {
    
    @Schema(description = "视光档案主表 ID")
    private String archiveId;
    
    @Schema(description = "视力检查记录 ID")
    private String visionExaminationId;
    
    @Schema(description = "视功能检查记录 ID（如果存在）")
    private String visualFunctionTestId;
    
    @Schema(description = "复诊记录 ID（如果存在）")
    private String followupRecordId;
    
    @Schema(description = "操作类型：CREATE-新建，UPDATE-更新")
    private String operationType;
}

package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 视光档案查询DTO
 */
@Data
@Schema(description = "视光档案查询参数")
public class VisionArchiveQueryDTO {

    @Schema(description = "页码", example = "1")
    private Long page = 1L;

    @Schema(description = "每页大小", example = "10")
    private Long size = 10L;

    @Schema(description = "学生姓名")
    private String studentName;

    @Schema(description = "开始日期(yyyy-MM-dd)")
    private String startDate;

    @Schema(description = "结束日期(yyyy-MM-dd)")
    private String endDate;

    @Schema(description = "学生ID")
    private String studentId;

    @Schema(description = "诊断结果")
    private String diagnosis;

    @Schema(description = "检查医生")
    private String examiner;
}
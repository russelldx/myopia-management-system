package com.swpu.myopia_management.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 患者-研究分组关联表
 */
@Data
@TableName(value = "patient_research_group")
@Schema(description = "患者-研究分组关联实体")
public class PatientResearchGroup {
    
    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private String id;
    
    /**
     * 患者ID
     */
    @Schema(description = "患者ID")
    private String patientId;
    
    /**
     * 研究分组ID
     */
    @Schema(description = "研究分组ID")
    private String researchGroupId;
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}

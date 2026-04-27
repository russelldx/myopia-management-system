package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 研究分组创建/修改 DTO
 */
@Data
@Schema(description = "研究分组创建/修改请求")
public class ResearchGroupDTO {
    
    @Schema(description = "分组 ID（用于修改和删除）")
    private String id;
    
    @NotBlank(message = "分组名称不能为空")
    @Schema(description = "分组名称", required = true)
    private String name;
}

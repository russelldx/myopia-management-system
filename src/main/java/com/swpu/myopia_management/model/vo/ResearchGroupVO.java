package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 研究分组 VO
 */
@Data
@Schema(description = "研究分组信息")
@AllArgsConstructor
@NoArgsConstructor
public class ResearchGroupVO {
    
    @Schema(description = "分组 ID")
    private String id;
    
    @Schema(description = "分组名称")
    private String name;
}

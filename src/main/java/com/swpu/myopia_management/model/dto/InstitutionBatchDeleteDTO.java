package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 机构批量删除DTO
 */
@Data
@Schema(description = "机构批量删除请求")
@AllArgsConstructor
@NoArgsConstructor
public class InstitutionBatchDeleteDTO {
    
    @NotEmpty(message = "机构ID列表不能为空")
    @Schema(description = "机构ID列表", required = true, example = "[\"1\", \"2\", \"3\"]")
    private List<String> ids;
}

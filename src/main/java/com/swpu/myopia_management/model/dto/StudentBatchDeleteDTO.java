package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 学生批量删除DTO
 */
@Data
@Schema(description = "学生批量删除请求")
@AllArgsConstructor
@NoArgsConstructor
public class StudentBatchDeleteDTO {
    
    @NotEmpty(message = "学生ID列表不能为空")
    @Schema(description = "学生ID列表", required = true, example = "[\"1\", \"2\", \"3\"]")
    private List<String> ids;
}

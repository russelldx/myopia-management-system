package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * NumberSourceBatchDeleteDTO
 * 号源批量删除DTO
 *
 * @author russell
 * @date 2026/3/8
 */
@Schema(description = "号源批量删除DTO")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NumberSourceBatchDeleteDTO {

    @Schema(description = "号源ID列表")
    @NotEmpty(message = "号源ID列表不能为空")
    private List<String> ids;
}

package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * NumberSourceListRequestDTO
 * 查询号源列表DTO
 * @author russell
 * @date 2026/1/28
 */
@Schema(description = "查询号源列表请求")
@Data
public class NumberSourceListRequestDTO {
    @Schema(description = "机构ID")
    @NotBlank
    private String institutionId;

    @Schema(description = "日期")
    @NotNull
    private LocalDate date;
}

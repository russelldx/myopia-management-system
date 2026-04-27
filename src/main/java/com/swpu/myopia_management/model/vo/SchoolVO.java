package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * SchoolVO
 * 学校VO
 * @author russell
 * @date 2026/2/13
 */
@Schema(description = "学校列表VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SchoolVO {
    @Schema(description = "学校ID")
    private String id;

    @Schema(description = "学校名称")
    private String name;
}

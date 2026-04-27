package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DictionaryVO
 * 字典VO
 * @author russell
 * @date 2026/2/5
 */
@Schema(description = "字典")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DictionaryVO {
    @Schema(description = "字典项代码")
    private Integer code;

    @Schema(description = "字典项值")
    private Object value;
}

package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * InterventionDetailDTO
 * 干预子方案详情DTO
 * @author russell
 * @date 2026/2/5
 */
@Schema(description = "干预子方案详情DTO")
@AllArgsConstructor
@Data
public class InterventionDetailDTO {

    @Schema(description = "干预子方案类型(1-光学干预 2-药物干预 3-视觉训练 4-环境干预)")
    @NotNull
    private Integer type;

    @Schema(description = "干预子方案同种类型代码集合(部分类型方案可设置多个,但只能放同种类型,如环境干预的两个代码1401,1402)")
    @NotBlank
    private List<Integer> typeCode;

    @Schema(description = "医生手动输入时，将替换默认的信息（为空则使用代码中的信息）")
    private String remark;

}

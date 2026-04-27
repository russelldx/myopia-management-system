package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

/**
 * 专家风采创建请求 DTO
 */
@Data
@Schema(description = "专家风采创建请求")
public class ExpertCreateDTO {

    @Schema(description = "姓名", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "专家姓名不能为空")
    private String name;

    @Schema(description = "身份/职称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "专家身份不能为空")
    private String title;

    @Schema(description = "简介")
    private String introduction;

    @Schema(description = "所属区域代码（6 位行政区划代码）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "所属区域代码不能为空")
    private String areaCode;

    @Schema(description = "排序权重（数值越大越靠前）")
    private Integer sortOrder = 0;

    @Schema(description = "状态（0-隐藏，1-显示）")
    @NotNull(message = "状态不能为空")
    private Integer status = 1;
}

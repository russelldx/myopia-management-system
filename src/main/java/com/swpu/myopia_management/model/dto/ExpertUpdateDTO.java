package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

/**
 * 专家风采更新请求 DTO
 */
@Data
@Schema(description = "专家风采更新请求")
public class ExpertUpdateDTO {

    @Schema(description = "专家 ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "专家 ID 不能为空")
    private String id;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "身份/职称")
    private String title;

    @Schema(description = "简介")
    private String introduction;


    @Schema(description = "所属区域代码（6 位行政区划代码）")
    private String areaCode;

    @Schema(description = "排序权重（数值越大越靠前）")
    private Integer sortOrder;

    @Schema(description = "状态（0-隐藏，1-显示）")
    private Integer status;
}

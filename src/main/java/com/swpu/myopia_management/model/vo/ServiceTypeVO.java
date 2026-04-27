package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

/**
 * ServiceTypeVO
 * 服务类型视图对象
 */
@Schema(description = "服务类型(礼包)VO")
@Data
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class ServiceTypeVO {
    @Schema(description = "服务(礼包)类型ID")
    private Long id;

    @Schema(description = "分组ID")
    private String groupId;

    @Schema(description = "分组名称")
    private String serviceName;

    @Schema(description = "礼包名称")
    private String giftName;

    @Schema(description = "具体内容")
    private String content;

    @Schema(description = "适用人群")
    private String targetAudience;

    @Schema(description = "价值")
    private String value;

    @Schema(description = "状态（0-停用，1-启用）")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}

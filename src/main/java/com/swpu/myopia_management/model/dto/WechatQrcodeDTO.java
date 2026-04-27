package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 咨询企微二维码创建/修改 DTO
 */
@Data
@Schema(description = "咨询企微二维码创建/修改请求")
public class WechatQrcodeDTO {
    
    @Schema(description = "主键 ID（用于修改和删除）")
    private String id;
    
    @NotBlank(message = "二维码 URL 不能为空")
    @Schema(description = "二维码 URL（OSS 地址）", required = true)
    private String qrcodeUrl;
    
    @NotEmpty(message = "区域代码不能为空")
    @Schema(description = "区域代码列表", required = true, example = "[\"110000\", \"310000\", \"440100\"]")
    private List<String> areaCodes;

}

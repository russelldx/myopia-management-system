package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 咨询企微二维码 VO
 */
@Data
@Schema(description = "咨询企微二维码信息")
@AllArgsConstructor
@NoArgsConstructor
public class WechatQrcodeVO {
    
    @Schema(description = "主键 ID")
    private String id;
    
    @Schema(description = "二维码 URL（OSS 地址）")
    private String qrcodeUrl;
    
    @Schema(description = "区域代码列表")
    private List<String> areaCodes;
    
    @Schema(description = "区域名称列表")
    private List<String> areaNames;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
    
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}

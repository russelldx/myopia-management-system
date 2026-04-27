package com.swpu.myopia_management.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 区域信息 DTO
 * 用于返回省份/城市的基础信息（代码 + 名称）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegionDTO {
    
    /**
     * 区域代码（6 位行政区划代码）
     */
    private String code;
    
    /**
     * 区域名称
     */
    private String name;
}

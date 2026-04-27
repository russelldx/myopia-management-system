package com.swpu.myopia_management.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 区域层级 DTO
 * 用于返回省市联动数据（省份包含城市列表）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegionHierarchyDTO {
    
    /**
     * 区域代码（6 位行政区划代码）
     */
    private String code;
    
    /**
     * 区域名称
     */
    private String name;
    
    /**
     * 子级区域列表（城市）
     */
    private List<RegionDTO> children;
}

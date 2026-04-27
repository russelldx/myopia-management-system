package com.swpu.myopia_management.controller;

import cn.hutool.core.util.StrUtil;
import com.swpu.myopia_management.common.Result;
import com.swpu.myopia_management.model.dto.RegionDTO;
import com.swpu.myopia_management.model.dto.RegionHierarchyDTO;
import com.swpu.myopia_management.util.RegionUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 区域管理 Controller
 * 提供省市区查询接口，支持前端选择框联动
 */
@Slf4j
@RestController
@RequestMapping("/api/region")
@Tag(name = "区域管理", description = "提供全国省市两级联动数据查询")
public class RegionController {

    /**
     * 条件查询所有城市
     * 支持按省份代码过滤和名字模糊匹配
     * 
     * @param provinceCode 省份代码（可选）
     * @param keyword 城市名称关键词（可选）
     * @return 城市列表
     */
    @GetMapping("/cities")
    @Operation(summary = "查询城市列表", description = "条件查询所有城市，支持按省份过滤和名字模糊匹配")
    public Result<List<RegionDTO>> queryCities(
            @Parameter(description = "省份代码（6 位），用于过滤该省的城市")
            @RequestParam(required = false) String provinceCode,
            @Parameter(description = "城市名称关键词，支持模糊匹配")
            @RequestParam(required = false) String keyword) {
        
        log.info("查询城市列表：provinceCode={}, keyword={}", provinceCode, keyword);
        
        List<RegionUtil.RegionInfo> cities;
        
        if (StrUtil.isNotBlank(provinceCode)) {
            // 按省份过滤
            cities = RegionUtil.getCitiesByProvince(provinceCode);
        } else {
            // 获取所有城市
            cities = RegionUtil.getAllProvinces().stream()
                    .flatMap(province -> RegionUtil.getCitiesByProvince(province.getCode()).stream())
                    .collect(Collectors.toList());
        }
        
        // 如果有关键词，进行模糊匹配
        if (StrUtil.isNotBlank(keyword)) {
            String lowerKeyword = keyword.toLowerCase();
            cities = cities.stream()
                    .filter(city -> city.getName().toLowerCase().contains(lowerKeyword))
                    .collect(Collectors.toList());
        }
        
        // 转换为 DTO
        List<RegionDTO> result = cities.stream()
                .map(city -> new RegionDTO(city.getCode(), city.getName()))
                .collect(Collectors.toList());
        
        log.info("查询到 {} 个城市", result.size());
        return Result.success(result);
    }

    /**
     * 条件查询省份
     * 支持名字模糊查询
     * 
     * @param keyword 省份名称关键词（可选）
     * @return 省份列表
     */
    @GetMapping("/provinces")
    @Operation(summary = "查询省份列表", description = "条件查询省份，支持名字模糊查询")
    public Result<List<RegionDTO>> queryProvinces(
            @Parameter(description = "省份名称关键词，支持模糊匹配")
            @RequestParam(required = false) String keyword) {
        
        log.info("查询省份列表：keyword={}", keyword);
        
        List<RegionUtil.RegionInfo> provinces = RegionUtil.getAllProvinces();
        
        // 如果有关键词，进行模糊匹配
        if (StrUtil.isNotBlank(keyword)) {
            String lowerKeyword = keyword.toLowerCase();
            provinces = provinces.stream()
                    .filter(province -> 
                        province.getName().toLowerCase().contains(lowerKeyword) ||
                        (province.getShortName() != null && 
                         province.getShortName().toLowerCase().contains(lowerKeyword)))
                    .collect(Collectors.toList());
        }
        
        // 转换为 DTO
        List<RegionDTO> result = provinces.stream()
                .map(province -> new RegionDTO(province.getCode(), province.getName()))
                .collect(Collectors.toList());
        
        log.info("查询到 {} 个省份", result.size());
        return Result.success(result);
    }

    /**
     * 获取完整的省市联动数据
     * 返回所有省份及其下属城市的层级结构
     * 
     * @return 省市联动数据
     */
    @GetMapping("/hierarchy")
    @Operation(summary = "获取完整省市联动数据", description = "返回所有省份及其下属城市的层级结构，用于前端级联选择器")
    public Result<List<RegionHierarchyDTO>> getHierarchy() {
        log.info("获取完整省市联动数据");
        
        List<RegionHierarchyDTO> result = RegionUtil.getAllProvinces().stream()
                .map(province -> {
                    RegionHierarchyDTO provinceDTO = new RegionHierarchyDTO();
                    provinceDTO.setCode(province.getCode());
                    provinceDTO.setName(province.getName());
                    
                    List<RegionDTO> cities = RegionUtil.getCitiesByProvince(province.getCode())
                            .stream()
                            .map(city -> new RegionDTO(city.getCode(), city.getName()))
                            .collect(Collectors.toList());
                    
                    provinceDTO.setChildren(cities);
                    return provinceDTO;
                })
                .collect(Collectors.toList());
        
        log.info("获取到 {} 个省份的联动数据", result.size());
        return Result.success(result);
    }

    /**
     * 根据代码查询区域信息
     * 
     * @param code 区域代码（6 位）
     * @return 区域信息
     */
    @GetMapping("/info")
    @Operation(summary = "查询区域信息", description = "根据区域代码查询详细信息")
    public Result<RegionDTO> getRegionInfo(
            @Parameter(description = "区域代码（6 位）", required = true)
            @RequestParam String code) {
        
        log.info("查询区域信息：code={}", code);
        
        RegionUtil.RegionInfo region = RegionUtil.getByCode(code);
        if (region == null) {
            return Result.error("区域代码不存在");
        }
        
        RegionDTO result = new RegionDTO(region.getCode(), region.getName());
        return Result.success(result);
    }
}

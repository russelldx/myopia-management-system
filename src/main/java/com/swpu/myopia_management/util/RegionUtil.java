package com.swpu.myopia_management.util;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 中国行政区划工具类（JSON 数据驱动）
 * 提供全国省市两级联动数据查询
 * 
 * 数据来源：国家统计局最新行政区划代码（GB/T 2260）
 * 数据文件：classpath:data/china-region.json
 * 更新时间：2026-03-25
 * 
 * @author swpu
 * @date 2026-03-25
 */
@Slf4j
public class RegionUtil {

    /**
     * 省级行政区数据
     */
    private static final Map<String, RegionInfo> PROVINCE_MAP = new ConcurrentHashMap<>();
    
    /**
     * 市级行政区数据
     */
    private static final Map<String, RegionInfo> CITY_MAP = new ConcurrentHashMap<>();

    static {
        loadFromJson();
    }

    /**
     * 从 JSON 文件加载行政区划数据
     */
    private static void loadFromJson() {
        try {
            // 从 classpath 读取 JSON 文件
            InputStream inputStream = RegionUtil.class.getClassLoader()
                    .getResourceAsStream("data/china-region.json");
            
            if (inputStream == null) {
                log.error("无法找到 region 数据文件：data/china-region.json");
                return;
            }
            
            // 读取 InputStream 为字符串
            byte[] bytes = inputStream.readAllBytes();
            String jsonContent = new String(bytes, StandardCharsets.UTF_8);
            JSONObject jsonData = JSONUtil.parseObj(jsonContent);
            JSONArray provinces = jsonData.getJSONArray("provinces");
            
            if (provinces == null) {
                log.warn("JSON 文件中未找到 provinces 字段");
                return;
            }
            
            // 解析省份数据
            for (int i = 0; i < provinces.size(); i++) {
                JSONObject provinceJson = provinces.getJSONObject(i);
                String provinceCode = provinceJson.getStr("code");
                String provinceName = provinceJson.getStr("name");
                String shortName = provinceJson.getStr("shortName");
                
                // 添加省份
                RegionInfo province = new RegionInfo(provinceCode, shortName, provinceName, null);
                PROVINCE_MAP.put(provinceCode, province);
                
                // 解析该省的城市
                JSONArray cities = provinceJson.getJSONArray("cities");
                if (cities != null) {
                    for (int j = 0; j < cities.size(); j++) {
                        JSONObject cityJson = cities.getJSONObject(j);
                        String cityCode = cityJson.getStr("code");
                        String cityName = cityJson.getStr("name");
                        
                        // 添加城市
                        RegionInfo city = new RegionInfo(cityCode, null, cityName, provinceCode);
                        CITY_MAP.put(cityCode, city);
                    }
                }
            }
            
            log.info("成功加载 {} 个省份，{} 个城市", PROVINCE_MAP.size(), CITY_MAP.size());
            
        } catch (Exception e) {
            log.error("加载行政区划数据失败", e);
        }
    }

    /**
     * 获取所有省份
     * 
     * @return 省份列表
     */
    public static List<RegionInfo> getAllProvinces() {
        return new ArrayList<>(PROVINCE_MAP.values());
    }

    /**
     * 根据省份代码获取省份信息
     * 
     * @param code 省份代码（6 位）
     * @return 省份信息，找不到返回 null
     */
    public static RegionInfo getProvince(String code) {
        if (StrUtil.isBlank(code)) {
            return null;
        }
        return PROVINCE_MAP.get(code);
    }

    /**
     * 根据省份代码获取该省所有城市
     * 
     * @param provinceCode 省份代码（6 位）
     * @return 城市列表
     */
    public static List<RegionInfo> getCitiesByProvince(String provinceCode) {
        if (StrUtil.isBlank(provinceCode)) {
            return Collections.emptyList();
        }
        
        return CITY_MAP.values().stream()
                .filter(city -> provinceCode.equals(city.getParentCode()))
                .collect(Collectors.toList());
    }

    /**
     * 根据城市代码获取城市信息
     * 
     * @param cityCode 城市代码（6 位）
     * @return 城市信息，找不到返回 null
     */
    public static RegionInfo getCity(String cityCode) {
        if (StrUtil.isBlank(cityCode)) {
            return null;
        }
        return CITY_MAP.get(cityCode);
    }

    /**
     * 根据完整区域代码获取区域信息（支持省/市级）
     * 
     * @param code 区域代码（6 位）
     * @return 区域信息，找不到返回 null
     */
    public static RegionInfo getByCode(String code) {
        if (StrUtil.isBlank(code)) {
            return null;
        }
        
        // 尝试作为城市代码查询
        RegionInfo city = getCity(code);
        if (city != null) {
            return city;
        }
        
        // 尝试作为省份代码查询
        return getProvince(code);
    }

    /**
     * 搜索区域（支持模糊匹配）
     * 
     * @param keyword 关键词
     * @return 匹配的区域列表
     */
    public static List<RegionInfo> search(String keyword) {
        if (StrUtil.isBlank(keyword)) {
            return Collections.emptyList();
        }
        
        List<RegionInfo> results = new ArrayList<>();
        String lowerKeyword = keyword.toLowerCase();
        
        // 搜索省份
        for (RegionInfo province : PROVINCE_MAP.values()) {
            if (province.getName().toLowerCase().contains(lowerKeyword) ||
                (province.getShortName() != null && 
                 province.getShortName().toLowerCase().contains(lowerKeyword))) {
                results.add(province);
            }
        }
        
        // 搜索城市
        for (RegionInfo city : CITY_MAP.values()) {
            if (city.getName().toLowerCase().contains(lowerKeyword)) {
                results.add(city);
            }
        }
        
        return results;
    }

    /**
     * 获取完整的省市两级联动数据（JSON 格式）
     * 
     * @return JSON 字符串
     */
    public static String getFullHierarchyJson() {
        StringBuilder json = new StringBuilder("[");
        boolean firstProvince = true;
        
        for (RegionInfo province : PROVINCE_MAP.values()) {
            if (!firstProvince) {
                json.append(",");
            }
            firstProvince = false;
            
            json.append("{");
            json.append("\"code\":\"").append(province.getCode()).append("\",");
            json.append("\"name\":\"").append(province.getName()).append("\",");
            json.append("\"children\":[");
            
            List<RegionInfo> cities = getCitiesByProvince(province.getCode());
            boolean firstCity = true;
            
            for (RegionInfo city : cities) {
                if (!firstCity) {
                    json.append(",");
                }
                firstCity = false;
                
                json.append("{");
                json.append("\"code\":\"").append(city.getCode()).append("\",");
                json.append("\"name\":\"").append(city.getName()).append("\"");
                json.append("}");
            }
            
            json.append("]");
            json.append("}");
        }
        
        json.append("]");
        return json.toString();
    }

    /**
     * 验证区域代码格式是否正确
     * 
     * @param code 区域代码
     * @return true 如果格式正确且存在
     */
    public static boolean isValidCode(String code) {
        if (StrUtil.isBlank(code)) {
            return false;
        }
        
        // 必须是 6 位数字
        if (!code.matches("^\\d{6}$")) {
            return false;
        }
        
        // 检查是否存在
        return getByCode(code) != null;
    }

    /**
     * 根据区域代码获取完整的区域名称（支持省市级联）
     * 规则：
     * - 若区域代码为市代码，则返回 "省名 + 市名"（如：四川省成都市）
     * - 若区域代码为省代码，则只返回省名（如：四川省），市名为空
     * 
     * @param areaCode 区域代码（6 位）
     * @return 区域名称
     */
    public static String getRegionName(String areaCode) {
        if (areaCode == null || areaCode.isEmpty()) {
            return null;
        }
        
        //检查是省份还是城市，通过后缀
        if (areaCode.endsWith("0000")) {
            //省份代码，直接返回省名
            RegionInfo province = getProvince(areaCode);
            return province != null ? province.getName() : "未知省份";
        } else {
            //城市代码，返回 "省名 + 市名"
            RegionInfo city = getCity(areaCode);
            if (city == null) {
                return "未知城市";
            }
            
            // 获取所属省份
            if (city.getParentCode() != null) {
                RegionInfo province = getProvince(city.getParentCode());
                if (province != null) {
                    return province.getName() + city.getName();
                }
            }
            
            return city.getName();
        }
    }

    /**
     * 根据区域代码分别获取省名和市名
     * 规则：
     * - 若区域代码为市代码，则省名通过市的所属省获取，市名为城市名
     * - 若区域代码为省代码，则省名为省份名，市名为 null
     * 
     * @param areaCode 区域代码（6 位）
     * @return 包含省名和市名的数组，[0]=省名，[1]=市名
     */
    public static String[] getProvinceAndCityNames(String areaCode) {
        if (areaCode == null || areaCode.isEmpty()) {
            return new String[]{null, null};
        }
        
        //检查是省份还是城市
        if (areaCode.endsWith("0000")) {
            //省份代码
            RegionInfo province = getProvince(areaCode);
            String provinceName = province != null ? province.getName() : "未知省份";
            return new String[]{provinceName, null};
        } else {
            //城市代码
            RegionInfo city = getCity(areaCode);
            if (city == null) {
                return new String[]{"未知省份", "未知城市"};
            }
            
            // 获取所属省份
            String provinceName = null;
            if (city.getParentCode() != null) {
                RegionInfo province = getProvince(city.getParentCode());
                provinceName = province != null ? province.getName() : "未知省份";
            }
            
            return new String[]{provinceName, city.getName()};
        }
    }

    /**
     * 区域信息类
     */
    public static class RegionInfo {
        private final String code;          // 6 位行政区划代码
        private final String shortName;     // 简称（仅省级有）
        private final String name;          // 名称
        private final String parentCode;    // 上级代码
        
        public RegionInfo(String code, String shortName, String name, String parentCode) {
            this.code = code;
            this.shortName = shortName;
            this.name = name;
            this.parentCode = parentCode;
        }
        
        public String getCode() {
            return code;
        }
        
        public String getShortName() {
            return shortName;
        }
        
        public String getName() {
            return name;
        }
        
        public String getParentCode() {
            return parentCode;
        }
        
        /**
         * 获取完整名称（包含上级）
         */
        public String getFullName() {
            if (parentCode == null) {
                return name;
            }
            
            RegionInfo province = PROVINCE_MAP.get(parentCode);
            if (province != null) {
                return province.getName() + name;
            }
            
            return name;
        }
        
        @Override
        public String toString() {
            if (shortName != null) {
                return "[" + code + "] " + shortName + " - " + name;
            }
            return "[" + code + "] " + name;
        }
    }
}

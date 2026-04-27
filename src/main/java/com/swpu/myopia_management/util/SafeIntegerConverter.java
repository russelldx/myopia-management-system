package com.swpu.myopia_management.util;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import lombok.extern.slf4j.Slf4j;

/**
 * 安全的Integer转换器
 * 处理Excel中可能为空或非数字的情况
 */
@Slf4j
public class SafeIntegerConverter implements Converter<Integer> {

    @Override
    public Class<?> supportJavaTypeKey() {
        return Integer.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    /**
     * 读取Excel时转换
     */
    @Override
    public Integer convertToJavaData(ReadCellData<?> cellData, ExcelContentProperty contentProperty,
                                     GlobalConfiguration globalConfiguration) {
        try {
            if (cellData == null) {
                return null;
            }
            
            String stringValue = cellData.getStringValue();
            if (stringValue == null || stringValue.trim().isEmpty()) {
                return null;
            }
            
            // 清理字符串
            stringValue = stringValue.trim();
            
            // 处理视力符号标识: + -> 1, - -> 0, ± -> null
            if ("+".equals(stringValue)) {
                log.debug("检测到视力符号标识 '+', 转换为 1");
                return 1;
            }
            if ("-".equals(stringValue)) {
                log.debug("检测到视力符号标识 '-', 转换为 0");
                return 0;
            }
            if ("±".equals(stringValue)) {
                log.debug("检测到视力符号标识 '±', 返回null");
                return null;
            }
            
            // 尝试转换为整数
            // 处理小数情况，如 "1.0" -> 1
            if (stringValue.contains(".")) {
                return (int) Double.parseDouble(stringValue);
            }
            return Integer.parseInt(stringValue);
        } catch (Exception e) {
            log.warn("Excel单元格数据转换为Integer失败，原始值: {}, 错误: {}", 
                    cellData != null ? cellData.getStringValue() : "null", e.getMessage());
            return null;
        }
    }

    /**
     * 写入Excel时转换
     */
    @Override
    public WriteCellData<?> convertToExcelData(Integer value, ExcelContentProperty contentProperty,
                                               GlobalConfiguration globalConfiguration) {
        if (value == null) {
            return new WriteCellData<>("");
        }
        return new WriteCellData<>(String.valueOf(value));
    }
}

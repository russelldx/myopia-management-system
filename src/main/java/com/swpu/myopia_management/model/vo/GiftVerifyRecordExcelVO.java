package com.swpu.myopia_management.model.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.enums.poi.HorizontalAlignmentEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * GiftVerifyRecordExcelVO
 *
 * @author russell
 * @date 2026/4/22
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class GiftVerifyRecordExcelVO {
    @ExcelProperty(value = "序号", order = 0)
    @ColumnWidth(8)
    @ContentStyle(horizontalAlignment = HorizontalAlignmentEnum.CENTER)
    private Integer serialNo;

    @ExcelProperty(value = "核销时间", order = 1)
    @ColumnWidth(20)
    @ContentStyle(horizontalAlignment = HorizontalAlignmentEnum.CENTER)
    private String verifyTime;

    @ExcelProperty(value = "核销地点", order = 2)
    @ColumnWidth(36)
    @ContentStyle(horizontalAlignment = HorizontalAlignmentEnum.CENTER)
    private String verifyLocation;

    @ExcelProperty(value = "服务名称", order = 3)
    @ColumnWidth(14)
    @ContentStyle(horizontalAlignment = HorizontalAlignmentEnum.CENTER)
    private String serviceType;

    @ExcelProperty(value = "核销礼包名称", order = 4)
    @ColumnWidth(20)
    @ContentStyle(horizontalAlignment = HorizontalAlignmentEnum.CENTER)
    private String giftName;

    @ExcelProperty(value = "核销礼包内容", order = 5)
    @ColumnWidth(40)
    private String content;

    @ExcelProperty(value = "礼包涉及金额", order = 6)
    @ColumnWidth(26)
    @ContentStyle(horizontalAlignment = HorizontalAlignmentEnum.CENTER)
    private String value;

    @ExcelProperty(value = "相应学生姓名", order = 7)
    @ColumnWidth(20)
    @ContentStyle(horizontalAlignment = HorizontalAlignmentEnum.CENTER)
    private String patientName;

    @ExcelProperty(value = "核销人账号", order = 8)
    @ColumnWidth(18)
    @ContentStyle(horizontalAlignment = HorizontalAlignmentEnum.CENTER)
    private String verifier;
}

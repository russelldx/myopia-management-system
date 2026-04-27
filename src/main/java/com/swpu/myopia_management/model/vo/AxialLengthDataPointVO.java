package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 眼轴记录 VO（用于折线图展示）
 */
@Data
@Schema(description = "眼轴记录数据点")
public class AxialLengthDataPointVO {
    
    @Schema(description = "记录 ID")
   private String id;
    
    @Schema(description = "记录日期")
   private LocalDate recordDate;

    @Schema(description = "右眼眼轴长度 (mm)")
   private BigDecimal odAxialLength;
    
    @Schema(description = "左眼眼轴长度 (mm)")
   private BigDecimal osAxialLength;
    
    @Schema(description = "右眼眼轴变化量 (mm) - 相对于上次记录")
   private BigDecimal odAxialChange;
    
    @Schema(description = "左眼眼轴变化量 (mm) - 相对于上次记录")
   private BigDecimal osAxialChange;
    
    @Schema(description = "详情描述")
   private String details;
}

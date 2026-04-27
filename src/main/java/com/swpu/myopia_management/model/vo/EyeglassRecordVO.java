package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 配镜记录VO
 */
@Data
@Schema(description = "配镜记录信息")
public class EyeglassRecordVO {

    @Schema(description = "配镜记录ID")
    private String id;

    @Schema(description = "患者ID")
    private String patientId;

    @Schema(description = "医疗机构ID")
    private String institutionId;

    @Schema(description = "配镜日期")
    private LocalDateTime prescriptionDate;

    @Schema(description = "配镜产品名称")
    private String productName;

    @Schema(description = "镜架型号")
    private String frameModel;

    @Schema(description = "镜片型号")
    private String lensModel;

    @Schema(description = "镜片类型")
    private String lensType;

    @Schema(description = "数量")
    private Integer quantity;

    @Schema(description = "总价格")
    private BigDecimal totalPrice;

    @Schema(description = "备注")
    private String remarks;

    @Schema(description = "右眼球镜度数")
    private BigDecimal rightSphere;

    @Schema(description = "右眼柱镜度数")
    private BigDecimal rightCylinder;

    @Schema(description = "右眼轴向")
    private Integer rightAxis;

    @Schema(description = "右眼矫正视力")
    private String rightVisualAcuity;

    @Schema(description = "右眼ADD")
    private BigDecimal rightAdd;

    @Schema(description = "左眼球镜度数")
    private BigDecimal leftSphere;

    @Schema(description = "左眼柱镜度数")
    private BigDecimal leftCylinder;

    @Schema(description = "左眼轴向")
    private Integer leftAxis;

    @Schema(description = "左眼矫正视力")
    private String leftVisualAcuity;

    @Schema(description = "左眼ADD")
    private BigDecimal leftAdd;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
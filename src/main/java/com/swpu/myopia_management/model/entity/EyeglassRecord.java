package com.swpu.myopia_management.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 配镜记录实体类
 * 存储患者的配镜记录信息，包括产品信息和配镜时间等
 */
@Data
@TableName(value = "eyeglass_record")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EyeglassRecord {

    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 患者ID
     */
    private String patientId;

    /**
     * 医疗机构ID
     */
    private String institutionId;

    /**
     * 配镜日期
     */
    private LocalDateTime prescriptionDate;

    /**
     * 配镜产品名称
     */
    private String productName;

    /**
     * 镜架型号
     */
    private String frameModel;

    /**
     * 镜片型号
     */
    private String lensModel;

    /**
     * 镜片类型（单光、双光、渐进多焦点等）
     */
    private String lensType;

    /**
     * 数量（镜片数量）
     */
    private Integer quantity;

    /**
     * 总价格
     */
    private BigDecimal totalPrice;

    /**
     * 备注
     */
    private String remarks;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

}
package com.swpu.myopia_management.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 配镜处方实体类
 * 存储患者的配镜度数信息（左右眼分别存储）
 */
@Data
@TableName(value = "eyeglass_prescription")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EyeglassPrescription {

    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 患者ID，关联患者表
     */
    private String patientId;

    /**
     * 配镜记录ID，关联配镜记录表
     */
    private String eyeglassRecordId;

    /**
     * 眼别：R-右眼，L-左眼
     */
    private String eyeSide;

    /**
     * 球镜度数（Spherical）
     */
    private BigDecimal sphere;

    /**
     * 柱镜度数（Cylindrical）
     */
    private BigDecimal cylinder;

    /**
     * 轴向（Axis）
     */
    private Integer axis;

    /**
     * 矫正视力（Visual Acuity）
     */
    private String visualAcuity;

    /**
     * ADD（Addition，老花附加度数）
     */
    @TableField("addition")
    private BigDecimal addition;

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
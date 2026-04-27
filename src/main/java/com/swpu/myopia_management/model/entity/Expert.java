package com.swpu.myopia_management.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 专家风采表
 */
@Data
@TableName(value = "expert")
public class Expert {
    /**
     * 专家 ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 姓名
     */
    private String name;

    /**
     * 身份/职称
     */
    private String title;

    /**
     * 简介
     */
    private String introduction;

    /**
     * 图片 URL
     */
    private String imageUrl;

    /**
     * 所属区域代码（6 位行政区划代码）
     */
    private String areaCode;

    /**
     * 排序权重（数值越大越靠前）
     */
    private Integer sortOrder;

    /**
     * 状态（0-隐藏，1-显示）
     */
    private Integer status;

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

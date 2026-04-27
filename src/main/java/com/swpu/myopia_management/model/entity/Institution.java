package com.swpu.myopia_management.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 机构表（学校和医院）
 */
@Data
@TableName(value = "institution")
public class Institution {
    /**
     * 机构ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 机构名称
     */
    private String name;

    /**
     * 机构类型
     */
    private String type;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 省份
     */
    private String province;

    /**
     * 城市
     */
    private String city;

    /**
     * 区县
     */
    private String district;

    /**
     * 机构资质等级
     */
    private String qualificationLevel;

    /**
     * 机构营业时间
     */
    private String businessHours;

    /**
     * 机构logo地址
     */
    private String logo;

    /**
     * 机构简介
     */
    private String introduction;


    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 状态
     */
    private String status;

    /**
     * 创建时间
     */
    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
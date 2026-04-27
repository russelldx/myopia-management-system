package com.swpu.myopia_management.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户表（统一认证）
 */
@Data
@TableName(value = "user")
public class User {
    /**
     * 用户 ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 手机号（登录账号）
     */
    private String phone;

    /**
     * 密码（加密存储）
     */
    private String password;

    /**
     * 用户角色
     */
    private String role;

    /**
     * 用户详情 ID（对应角色表的 ID）
     */
    private String userDetailId;

    /**
     * 用户详情类型
     */
    private String userDetailType;

    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;

    /**
     * 登录次数
     */
    private Integer loginCount;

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

    /**
     * 逻辑删除标志（0-未删除，1-已删除）
     */
    @TableField
    private Integer deleted;

    /**
     * 微信 OpenID
     */
    private String wechatOpenId;

    /**
     * 微信 UnionID
     */
    private String wechatUnionId;

    /**
     * 微信用户性别（1-男性，2-女性，0-未知）
     */
    private Integer wechatGender;

    /**
     * 区域代码（6 位行政区划代码，管理员为空）
     */
    private String areaCode;

    /**
     * 是否新用户（1-是，0-否）
     */
    private Integer newUser;
}

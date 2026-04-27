package com.swpu.myopia_management.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户优惠券关联表
 * @deprecated 优惠券功能已废弃
 */
@Deprecated
@Data
@TableName(value = "user_voucher")
@Builder
public class UserVoucher {
    /**
     * 关联ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 优惠券
     */
    private String voucherId;

    /**
     * 券码（唯一标识）
     */
    private String voucherCode;

    /**
     * 使用状态(1:未使用, 2:已使用, 3:已过期)
     */
    private Integer status;

    /**
     * 领取时间
     */
    private LocalDateTime receiveTime;

    /**
     * 使用时间
     */
    private LocalDateTime usedTime;

    /**
     * 过期时间
     */
    private LocalDate expireDate;

    /**
     * 使用机构ID
     */
    private String usedInstitutionId;


    /**
     * 关联订单号
     */
    private String orderNumber;

    /**
     * 备注
     */
    private String notes;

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
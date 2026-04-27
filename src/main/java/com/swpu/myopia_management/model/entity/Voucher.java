package com.swpu.myopia_management.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 公益券表
 * @deprecated 优惠券功能已废弃
 */
@Deprecated
@Data
@TableName(value = "voucher")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Voucher {
    /**
     * 公益券ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 发放机构ID
     */
    private String institutionId;

    /**
     * 发放机构名称
     */
    private String institutionName;

    /**
     * 公益券名称
     */
    private String name;

    /**
     * 券类型(1:检查券,2:训练券,3:配镜券,4:综合券)
     */
    private Integer type;

    /**
     * 券描述
     */
    private String description;


    /**
     * 用户最大领取数量
     */
    private Integer maxCouponCount;

    /**
     * 有效期开始
     */
    private LocalDate validStartDate;

    /**
     * 有效期结束
     */
    private LocalDate validEndDate;

    /**
     * 使用规则
     */
    private String usageRules;

    /**
     * 状态(1:可领取, 2:已过期, 3:已下架)
     */
    private Integer status;

    /**
     * 创建人ID（管理员ID）
     */
    private String createdBy;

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
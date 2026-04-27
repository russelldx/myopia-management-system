package com.swpu.myopia_management.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 家长礼包关联表
 */
@Data
@TableName(value = "parent_gift")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ParentGift {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 家长ID
     */
    private String parentId;

    /**
     * 家长电话（冗余字段）
     */
    private String parentPhone;

    /**
     * 患者ID
     */
    private String patientId;

    /**
     * 患者姓名
     */
    private String patientName;

    /**
     * 礼包ID
     */
    private Long giftId;

    /**
     * 券码
     */
    private String voucherCode;

    /**
     * 状态（1-未领取，2-已领取，3-已使用，4-已失效）
     */
    private Integer status;

    /**
     * 领取时间
     */
    private LocalDateTime claimTime;

    /**
     * 核销地点
     */
    private String verifyLocation;

    /**
     * 核销时间
     */
    private LocalDateTime verifyTime;

    /**
     * 核销人
     */
    private String verifier;

    /**
     * 核销医院ID
     */
    private String verifyInstitutionId;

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

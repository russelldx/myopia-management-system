package com.swpu.myopia_management.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 公益礼包表
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName(value = "gift")
public class Gift {
    /**
     * 礼包ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 礼包分组ID（对应预防组、控制组、干预组、治疗组）
     */
    @TableField(value = "gift_group_id")
    private String groupId;

    /**
     * 礼包名称
     */
    private String giftName;

    /**
     * 礼包类型
     */
    private String serviceName;

    /**
     * 具体内容
     */
    private String content;

    /**
     * 使用人群
     */
    private String targetAudience;

    /**
     * 价值
     */
    private String value;

    /**
     * 状态（0-停用，1-启用）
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

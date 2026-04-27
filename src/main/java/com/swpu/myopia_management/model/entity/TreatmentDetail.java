package com.swpu.myopia_management.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 治疗方案详情表
 */
@Data
@TableName(value = "treatment_details")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TreatmentDetail {
    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 方案ID，关联治疗方案主表
     */
    private String planId;

    /**
     * 治疗类型1-光学干预 2-药物干预 3-视觉训练 4-环境干预
     */
    private Integer treatmentType;

    /**
     * 治疗方案编码（枚举）
     */
    private String treatmentCode;

    /**
     * 具体详情
     */
    private String specificDetails;

    /**
     * 注意事项
     */
    private String remarks;

    /**
     * 复查规则
     */
    private String reviewRule;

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
-- 患者研究分组改造：从单值改为多值关联
-- 执行时间：2026-04-13
-- 说明：将患者的研究分组从patient表的单个字段改为通过关联表存储多个分组

-- 1. 创建患者-研究分组关联表
CREATE TABLE IF NOT EXISTS `patient_research_group` (
    `id` VARCHAR(20) NOT NULL COMMENT '主键ID',
    `patient_id` VARCHAR(20) NOT NULL COMMENT '患者ID',
    `research_group_id` VARCHAR(20) NOT NULL COMMENT '研究分组ID',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_patient_id` (`patient_id`),
    KEY `idx_research_group_id` (`research_group_id`),
    UNIQUE KEY `uk_patient_group` (`patient_id`, `research_group_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='患者-研究分组关联表';

-- 2. 插入数据
INSERT INTO `patient_research_group` (`id`, `patient_id`, `research_group_id`) VALUES
    ('1', '1', '2039660769313837056');




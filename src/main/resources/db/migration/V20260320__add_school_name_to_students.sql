-- 为 students 表添加 school_name 字段
ALTER TABLE `students` ADD COLUMN `school_name` VARCHAR(200) NULL DEFAULT NULL COMMENT '学校名称' AFTER `school_id`;

-- 可选：根据已有的 school_id 更新 school_name 数据（如果有需要）
-- UPDATE students s
-- INNER JOIN institution i ON s.school_id = i.id
-- SET s.school_name = i.name
-- WHERE s.school_id IS NOT NULL;

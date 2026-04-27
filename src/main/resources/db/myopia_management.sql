use myopia_management;
-- 禁用外键约束检查
SET FOREIGN_KEY_CHECKS = 0;

-- 删除视图
DROP VIEW IF EXISTS `v_user_detail`;
DROP VIEW IF EXISTS `v_voucher_detail`;

-- 删除有外键依赖的表（按依赖关系逆序）
DROP TABLE IF EXISTS `visual_function_test`;
DROP TABLE IF EXISTS `vision_examination`;
DROP TABLE IF EXISTS `vision_archive`;
DROP TABLE IF EXISTS `user_voucher`;
DROP TABLE IF EXISTS `treatment_details`;
DROP TABLE IF EXISTS `followup_schedule`;
DROP TABLE IF EXISTS `growth_record`;
DROP TABLE IF EXISTS `followup_records`;
DROP TABLE IF EXISTS `appointment_schedule`;
DROP TABLE IF EXISTS `treatment_plan`;
DROP TABLE IF EXISTS `school_hospital_relation`;
DROP TABLE IF EXISTS `user_voucher`;
DROP TABLE IF EXISTS `voucher`;
DROP TABLE IF EXISTS `schedule_release`;
DROP TABLE IF EXISTS `appointment_schedule`;
DROP TABLE IF EXISTS `patient`;
DROP TABLE IF EXISTS `students`;
DROP TABLE IF EXISTS `doctor`;
DROP TABLE IF EXISTS `admin`;
DROP TABLE IF EXISTS `user`;
DROP TABLE IF EXISTS `parent`;
DROP TABLE IF EXISTS `institution`;
DROP TABLE IF EXISTS `message`;
DROP TABLE IF EXISTS `news_article`;
DROP TABLE IF EXISTS `expert`;
DROP TABLE IF EXISTS `eyeglass_prescription`;
DROP TABLE IF EXISTS `eyeglass_record`;
DROP TABLE IF EXISTS `chat_record`;
DROP TABLE IF EXISTS `wechat_qrcode`;
DROP TABLE IF EXISTS `parent_gift`;
DROP TABLE IF EXISTS `gift`;

-- 重新启用外键约束检查
SET FOREIGN_KEY_CHECKS = 1;

-- 然后开始创建表（按依赖顺序）
-- 首先创建没有外键依赖的基础表

-- 机构表
CREATE TABLE `institution` (
                               `id` VARCHAR(20) NOT NULL COMMENT '机构ID',
                               `name` VARCHAR(200) NOT NULL COMMENT '机构名称',
                               `type` ENUM('学校','医院','其他') NOT NULL COMMENT '机构类型',
                               `address` VARCHAR(500) NULL DEFAULT NULL COMMENT '详细地址',
                               `province` VARCHAR(50) NULL DEFAULT NULL COMMENT '省份',
                               `city` VARCHAR(50) NULL DEFAULT NULL COMMENT '城市',
                               `district` VARCHAR(50) NULL DEFAULT NULL COMMENT '区县',
                               `qualification_level` VARCHAR(15) NULL COMMENT '资质等级',
                               `business_hours` VARCHAR(50) NULL COMMENT '营业时间',
                               `introduction` VARCHAR(500) NULL COMMENT '机构简介',
                               `logo` VARCHAR(255) NULL COMMENT 'logo图片地址',
                               `contact_phone` VARCHAR(20) NULL DEFAULT NULL COMMENT '联系电话',
                               `status` ENUM('正常','停用') NULL DEFAULT '正常' COMMENT '状态',
                               `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                               `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                               PRIMARY KEY (`id`),
                               INDEX `idx_institution_type`(`type`),
                               INDEX `idx_institution_location`(`province`, `city`),
                               INDEX `idx_institution_name`(`name`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '机构表（学校和医院）';

-- 学生基本信息表
CREATE TABLE `students` (
                            `id` VARCHAR(20) NOT NULL COMMENT '雪花 ID 字符串',
                            `province` VARCHAR(50) NULL DEFAULT NULL COMMENT '省份',
                            `city` VARCHAR(50) NULL DEFAULT NULL COMMENT '城市',
                            `school_id` VARCHAR(20) NOT NULL COMMENT '学校 ID',
                            `school_name` VARCHAR(200) NULL DEFAULT NULL COMMENT '学校名称',
                            `name` VARCHAR(100) NOT NULL COMMENT '姓名',
                            `gender` ENUM('男','女') NULL DEFAULT NULL COMMENT '性别',
                            `birth_date` DATE NULL DEFAULT NULL COMMENT '出生日期',
                            `class_name` VARCHAR(100) NULL DEFAULT NULL COMMENT '班级',
                            `id_card` VARCHAR(18) NULL DEFAULT NULL COMMENT '身份证号',
                            `parent_name` VARCHAR(100) NULL DEFAULT NULL COMMENT '家长姓名',
                            `phone` VARCHAR(20) NULL DEFAULT NULL COMMENT '手机号',
                            `cancel_count` INT NULL DEFAULT 0 COMMENT '取消预约次数',
                            `created_at` DATETIME NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                            `updated_at` DATETIME NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
                            `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标志（0-未删除，1-已删除）',
                            PRIMARY KEY (`id`),
                            UNIQUE INDEX `id_card`(`id_card`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '学生基本信息表';

-- 家长表
CREATE TABLE `parent` (
                          `id` VARCHAR(20) NOT NULL COMMENT '家长ID',
                          `name` VARCHAR(100) NOT NULL COMMENT '姓名',
                          `phone` VARCHAR(20) NOT NULL COMMENT '手机号',
                          `id_card` VARCHAR(18) NULL DEFAULT NULL COMMENT '身份证号',
                          `gender` ENUM('男','女') NULL DEFAULT NULL COMMENT '性别',
                          `birth_date` DATE NULL DEFAULT NULL COMMENT '出生日期',
                          `email` VARCHAR(100) NULL DEFAULT NULL COMMENT '邮箱',
                          `emergency_contact` VARCHAR(100) NULL DEFAULT NULL COMMENT '紧急联系人',
                          `emergency_phone` VARCHAR(20) NULL DEFAULT NULL COMMENT '紧急联系电话',
                          `avatar_url`VARCHAR(255) NULL COMMENT '头像图片地址',
                          `address` VARCHAR(500) NULL DEFAULT NULL COMMENT '家庭地址',
                          `current_student_id` VARCHAR(20) NULL COMMENT '当前绑定学生ID',
                          `status` ENUM('正常','停用') NULL DEFAULT '正常' COMMENT '状态',
                          `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                          `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                          `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标志（0-未删除，1-已删除）',
                          `remaining_cancel_count` TINYINT NOT NULL DEFAULT 8 COMMENT '剩余取消预约次数',
                          PRIMARY KEY (`id`),
                          UNIQUE INDEX `phone`(`phone`),
                          INDEX `idx_parent_phone`(`phone`),
                          INDEX `idx_parent_id_card`(`id_card`),
                          INDEX `idx_parent_name`(`name`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '家长表';

-- 管理员表
CREATE TABLE `admin` (
                         `id` VARCHAR(20) NOT NULL COMMENT '管理员 ID',
                         `institution_id` VARCHAR(20) NULL DEFAULT NULL COMMENT '所属机构 ID（可为空，表示系统管理员）',
                         `name` VARCHAR(100) NOT NULL COMMENT '姓名',
                         `phone` VARCHAR(20) NOT NULL COMMENT '手机号',
                         `id_card` VARCHAR(18) NULL DEFAULT NULL COMMENT '身份证号',
                         `gender` ENUM('男','女') NULL DEFAULT NULL COMMENT '性别',
                         `role` ENUM('admin','area_admin') NULL COMMENT '管理员角色',
                         `area_code` VARCHAR(50) NULL DEFAULT NULL COMMENT '管理区域代码（超级管理员为空，区域管理员填写区域编码）',
                         `permissions` TEXT NULL COMMENT '权限列表（JSON 格式）',
                         `department` VARCHAR(100) NULL DEFAULT NULL COMMENT '所属部门',
                         `status` ENUM('正常','停用') NULL DEFAULT '正常' COMMENT '状态',
                         `last_login_time` TIMESTAMP NULL DEFAULT NULL COMMENT '最后登录时间',
                         `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                         `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                         `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标志（0-未删除，1-已删除）',
                         PRIMARY KEY (`id`),
                         UNIQUE INDEX `phone`(`phone`),
                         INDEX `institution_id`(`institution_id`),
                         INDEX `idx_admin_phone`(`phone`),
                         INDEX `idx_admin_role`(`role`),
                         INDEX `idx_admin_area_code`(`area_code`),
                         INDEX `idx_admin_name`(`name`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '管理员表';

-- 医生表
CREATE TABLE `doctor` (
                          `id` VARCHAR(20) NOT NULL COMMENT '医生ID',
                          `institution_id` VARCHAR(20) NOT NULL COMMENT '所属院区/机构ID',
                          `name` VARCHAR(100) NOT NULL COMMENT '姓名',
                          `phone` VARCHAR(20) NOT NULL COMMENT '手机号',
                          `id_card` VARCHAR(18) NULL DEFAULT NULL COMMENT '身份证号',
                          `gender` ENUM('男','女') NULL DEFAULT NULL COMMENT '性别',
                          `title` VARCHAR(100) NULL DEFAULT NULL COMMENT '职称',
                          `specialty` VARCHAR(200) NULL DEFAULT NULL COMMENT '专业方向',
                          `license_number` VARCHAR(100) NULL DEFAULT NULL COMMENT '执业证书编号',
                          `department` VARCHAR(100) NULL DEFAULT NULL COMMENT '所属科室',
                          `work_years` INT NULL DEFAULT NULL COMMENT '工作年限',
                          `introduction` TEXT NULL COMMENT '医生简介',
                          `status` ENUM('正常','停用') NULL DEFAULT '正常' COMMENT '状态',
                          `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                          `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                          `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标志（0-未删除，1-已删除）',
                          PRIMARY KEY (`id`),
                          UNIQUE INDEX `phone`(`phone`),
                          INDEX `idx_doctor_phone`(`phone`),
                          INDEX `idx_doctor_institution`(`institution_id`),
                          INDEX `idx_doctor_title`(`title`),
                          INDEX `idx_doctor_name`(`name`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '医生表';

-- 然后创建引用基础表的表

-- 用户表
CREATE TABLE `user` (
                        `id` VARCHAR(20) NOT NULL COMMENT '用户ID',
                        `phone` VARCHAR(20) NOT NULL COMMENT '手机号（登录账号）',
                        `password` VARCHAR(255) NOT NULL COMMENT '密码（加密存储）',
                        `role` ENUM('parent','doctor','admin') NOT NULL COMMENT '用户角色',
                        `user_detail_id` VARCHAR(20) NOT NULL COMMENT '用户详情ID（对应角色表的ID）',
                        `user_detail_type` ENUM('parent','doctor','admin') NOT NULL COMMENT '用户详情类型',
                        `last_login_time` TIMESTAMP NULL DEFAULT NULL COMMENT '最后登录时间',
                        `login_count` INT NULL DEFAULT 0 COMMENT '登录次数',
                        `status` ENUM('正常','禁用') NULL DEFAULT '正常' COMMENT '状态',
                        `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                        `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                        `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标志（0-未删除，1-已删除）',
                        `wechat_open_id` VARCHAR(255) NULL COMMENT '微信OpenID，用于微信登录标识',
                        `wechat_union_id` VARCHAR(255) NULL COMMENT '微信UnionID，用于跨应用用户识别',
                        `wechat_gender` INT NULL COMMENT '微信用户性别（1-男性，2-女性，0-未知）',
                        `area_code` VARCHAR(6) NULL DEFAULT NULL COMMENT '区域代码（6 位行政区划代码，管理员为空）',
                        `new_user` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否新用户（1-是，0-否）',
                        PRIMARY KEY (`id`),
                        UNIQUE INDEX `phone`(`phone`),
                        INDEX `idx_user_phone`(`phone`),
                        INDEX `idx_user_role`(`role`),
                        INDEX `idx_user_detail`(`user_detail_type`, `user_detail_id`),
                        INDEX `idx_user_status`(`status`),
                        UNIQUE INDEX `uk_user_wechat_open_id`(`wechat_open_id`),
                        INDEX `idx_user_wechat_union_id`(`wechat_union_id`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户表（统一认证）';

-- 患者表
CREATE TABLE `patient` (
                           `id` VARCHAR(20) NOT NULL COMMENT '患者ID',
                           `student_id` VARCHAR(20) NULL COMMENT '关联学生ID',
                           `parent_id` VARCHAR(20) NULL DEFAULT NULL COMMENT '关联家长ID',
                           `name` VARCHAR(100) NOT NULL COMMENT '患者姓名',
                           `gender` ENUM('男','女') NULL DEFAULT NULL COMMENT '性别',
                           `birth_date` DATE NOT NULL COMMENT '出生日期',
                           `id_card` VARCHAR(18) NULL DEFAULT NULL COMMENT '身份证号（儿童可能没有）',
                           `relationship_with_parent` ENUM('子女','其他') NULL DEFAULT '子女' COMMENT '与家长关系',
                           `school_id` VARCHAR(20) NULL DEFAULT NULL COMMENT '所在学校ID',
                           `grade` VARCHAR(50) NULL DEFAULT NULL COMMENT '年级',
                           `class_name` VARCHAR(50) NULL DEFAULT NULL COMMENT '班级',

    -- 左眼数据
                           `left_bare_vision` VARCHAR(20) NULL DEFAULT NULL COMMENT '左眼裸眼视力',
                           `left_bare_vision_sign` TINYINT NULL DEFAULT NULL COMMENT '左眼裸眼视力符号标识 (0-无，1-正，2-负)',
                           `left_sphere` VARCHAR(20) NULL DEFAULT NULL COMMENT '左眼球镜',
                           `left_cylinder` VARCHAR(20) NULL DEFAULT NULL COMMENT '左眼柱镜',
                           `left_axis` INT NULL DEFAULT NULL COMMENT '左眼轴位',

    -- 右眼数据
                           `right_bare_vision` VARCHAR(20) NULL DEFAULT NULL COMMENT '右眼裸眼视力',
                           `right_bare_vision_sign` TINYINT NULL DEFAULT NULL COMMENT '右眼裸眼视力符号标识 (0-无，1-正，2-负)',
                           `right_sphere` VARCHAR(20) NULL DEFAULT NULL COMMENT '右眼球镜',
                           `right_cylinder` VARCHAR(20) NULL DEFAULT NULL COMMENT '右眼柱镜',
                           `right_axis` INT NULL DEFAULT NULL COMMENT '右眼轴位',

                           `medical_history` TEXT NULL COMMENT '病史',
                           `allergy_history` TEXT NULL COMMENT '过敏史',
                           `status` ENUM('正常','归档') NULL DEFAULT '正常' COMMENT '状态',
                           `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                           `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                           `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标志（0-未删除，1-已删除）',

                           `is_warning` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否已预警（0-否，1-是）',
                           `need_warning` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否需要预警（0-否，1-是）',
                           `is_glasses` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否配镜（0-未配镜，1-已配镜）',
                           `research_group` VARCHAR(100) DEFAULT NULL COMMENT '研究分组',
                           PRIMARY KEY (`id`),
                           INDEX `idx_patient_student`(`student_id`),
                           INDEX `idx_patient_parent`(`parent_id`),
                           INDEX `idx_patient_birthdate`(`birth_date`),
                           INDEX `idx_patient_school`(`school_id`),
                           INDEX `idx_patient_name`(`name`),
                           INDEX `idx_patient_warning`(`need_warning`, `is_warning`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '患者表（儿童视力档案主体）';

-- 放号信息表
CREATE TABLE `schedule_release` (
                                    `id` VARCHAR(20) NOT NULL COMMENT '主键ID',
                                    `institution_id` VARCHAR(20) NOT NULL COMMENT '医院ID，关联机构表',
                                    `type` TINYINT DEFAULT 3 NOT NULL COMMENT '业务类型（1-常规检查，2-训练，3-常规类型）',
                                    `release_date` DATE NOT NULL COMMENT '放号日期',
                                    `time_slot` TINYINT NOT NULL COMMENT '时间段（0: 07:30 - 08:00，1: 08:00 - 08:30，2: 08:30 - 09:00，3: 09:00 - 09:30，4: 09:30 - 10:00，5: 10:00 - 10:30，6: 10:30 - 11:00，7: 11:00 - 11:30，8: 11:30 - 12:00，9: 14:00 - 14:30，10: 14:30 - 15:00，11: 15:00 - 15:30，12: 15:30 - 16:00，13: 16:00 - 16:30，14: 16:30 - 17:00，15: 17:00 - 17:30，16: 17:30 - 18:00，17: 18:00 - 18:30，18: 18:30 - 19:00）',
                                    `available_slots` INT NOT NULL DEFAULT 0 COMMENT '剩余号源数量',
                                    `max_slots` INT NOT NULL COMMENT '最大号源数量',
                                    `is_active` TINYINT(1) NULL DEFAULT 1 COMMENT '是否有效',
                                    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                    PRIMARY KEY (`id`),
                                    INDEX `idx_schedule_release_institution`(`institution_id`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '放号信息表';

-- 公益券表
CREATE TABLE `voucher` (
                           `id` VARCHAR(20) NOT NULL COMMENT '公益券ID',
                           `institution_id` VARCHAR(20) NOT NULL COMMENT '发放机构ID',
                           `institution_name` VARCHAR(200) NOT NULL COMMENT '发放机构名称',
                           `name` VARCHAR(200) NOT NULL COMMENT '公益券名称',
                           `type` TINYINT NOT NULL COMMENT '券类型(1:检查券,2:训练券,3:配镜券,4:综合券)',
                           `description` TEXT NULL COMMENT '券描述',
                           `max_coupon_count` INT NULL COMMENT '用户最大领取数量',
                           `valid_start_date` DATE NULL DEFAULT NULL COMMENT '有效期开始',
                           `valid_end_date` DATE NULL DEFAULT NULL COMMENT '有效期结束',
                           `usage_rules` TEXT NULL COMMENT '使用规则',
                           `status` TINYINT NULL DEFAULT 1 COMMENT '状态(1:可领取, 2:已过期, 3:已下架)',
                           `created_by` VARCHAR(20) NULL DEFAULT NULL COMMENT '创建人ID（管理员ID）',
                           `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                           `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                           PRIMARY KEY (`id`),
                           INDEX `institution_id`(`institution_id`),
                           INDEX `created_by`(`created_by`),
                           INDEX `idx_voucher_type`(`type`),
                           INDEX `idx_voucher_status`(`status`),
                           INDEX `idx_voucher_validity`(`valid_start_date`, `valid_end_date`),
                           INDEX `idx_voucher_name`(`name`),
                           INDEX `idx_voucher_valid_range`(`valid_start_date`, `valid_end_date`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '公益券表';

-- 然后创建其他表

-- 干预治疗方案主表
CREATE TABLE `treatment_plan` (
                                  `id` VARCHAR(20) NOT NULL COMMENT '主键ID',
                                  `patient_id` VARCHAR(20) NOT NULL COMMENT '患者ID，关联患者表',
                                  `institution_id` VARCHAR(20) null comment '医疗机构id',
                                  `appointment_schedule_id` VARCHAR(20) NOT NULL COMMENT '关联预约记录ID',
                                  `plan_date` DATE NOT NULL COMMENT '方案制定日期',
                                  `plan_type` TINYINT NOT NULL COMMENT '干预类型(1:初诊方案,2:复诊调整)',
                                  `diagnosis_types` VARCHAR(20) not null comment '诊断类型：1-远视储备不足 2-近视 3-远视 4-散光 5-弱视',
                                  `diagnosis` TEXT NULL COMMENT '诊断建议(文本格式)',
                                  `structured_diagnosis` JSON NULL COMMENT '结构化诊断建议(JSON格式)',
                                  `axis_ratio_calculation` DECIMAL(5, 3) NULL DEFAULT NULL COMMENT '轴率比计算结果',
                                  `visual_function_diagnosis` VARCHAR(255) NULL COMMENT '视功能诊断',
                                  `doctor_signature` VARCHAR(100) NULL DEFAULT NULL COMMENT '负责医师/视光师',
                                  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                  `next_review_date` DATE COMMENT '下次复查日期（自动计算）',
                                  `review_rule` VARCHAR(255) NOT NULL COMMENT '复查规则',
                                  `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                  PRIMARY KEY (`id`),
                                  INDEX `idx_next_review_date`(`next_review_date`),
                                  INDEX `idx_patient_id`(`patient_id`),
                                  INDEX `idx_institution_id`(`institution_id`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '干预治疗方案主表';

-- 治疗方案详情表
CREATE TABLE `treatment_details` (
                                     `id` VARCHAR(20) NOT NULL COMMENT '主键ID',
                                     `plan_id` VARCHAR(20) NOT NULL COMMENT '方案ID，关联治疗方案主表',
                                     `treatment_type` TINYINT NOT NULL COMMENT '治疗类型1-光学干预 2-药物干预 3-视觉训练 4-环境干预',
                                     `treatment_code` VARCHAR(255) NOT NULL COMMENT '治疗方案编码集合(以","分割)',
                                     `specific_details` VARCHAR(1000) NULL COMMENT '具体详情',
                                     `remarks` VARCHAR(1000) COMMENT '注意事项（文档中对应方案的使用说明，可医生补充）',
                                     `review_rule` VARCHAR(255) NOT NULL COMMENT '复查建议',
                                     `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                     `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                     PRIMARY KEY (`id`),
                                     INDEX `plan_id`(`plan_id`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '治疗方案详情表';

-- 预约挂号信息表
CREATE TABLE `appointment_schedule` (
                                        `id` VARCHAR(20) NOT NULL COMMENT '主键ID',
                                        `patient_id` VARCHAR(20) NOT NULL COMMENT '患者ID，关联患者表',
                                        `schedule_date` DATE NULL COMMENT '预约日期（冗余字段，便于查询）',
                                        `time_slot` TINYINT NOT NULL COMMENT '时间段（0: 07:30 - 08:00，1: 08:00 - 08:30，2: 08:30 - 09:00，3: 09:00 - 09:30，4: 09:30 - 10:00，5: 10:00 - 10:30，6: 10:30 - 11:00，7: 11:00 - 11:30，8: 11:30 - 12:00，9: 14:00 - 14:30，10: 14:30 - 15:00，11: 15:00 - 15:30，12: 15:30 - 16:00，13: 16:00 - 16:30，14: 16:30 - 17:00，15: 17:00 - 17:30，16: 17:30 - 18:00，17: 18:00 - 18:30，18: 18:30 - 19:00）',
                                        `appointment_type` TINYINT NOT NULL COMMENT '预约类型(1-常规检查，2-训练)',
                                        `is_first_visit` TINYINT(1) default 1 not null comment '是否初诊',
                                        `institution_id` VARCHAR(20) NOT NULL COMMENT '医院ID，关联机构表',
                                        `status` TINYINT DEFAULT 0 NULL COMMENT '预约状态(待就诊0, 就诊中1, 已就诊2, 已过期3, 已取消-1)',
                                        `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                        `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                        `release_id` VARCHAR(20) NOT NULL COMMENT '外键，关联放号信息表id',
                                        PRIMARY KEY (`id`),
                                        INDEX `idx_appointment_release_id`(`release_id`),
                                        INDEX `idx_appointment_institution_id`(`institution_id`),
                                        INDEX `idx_appointment_status`(`status`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '预约挂号信息表';

-- 复诊记录表
CREATE TABLE `followup_records` (
                                    `id` VARCHAR(20) NOT NULL COMMENT '主键 ID',
                                    `patient_id` VARCHAR(20) NOT NULL COMMENT '患者 ID，关联患者表',
                                    `record_date` DATE NOT NULL COMMENT '复诊日期',
                                    `patient_complaints` TEXT NULL COMMENT '患者主诉',
                                    `os_dominant_eye` TINYINT NULL DEFAULT NULL COMMENT '左眼是否主视眼',

    -- 左眼数据字段
                                    `left_uncorrected_distant` DECIMAL(4, 2) NULL DEFAULT NULL COMMENT '左眼裸眼远视力',
                                    `left_uncorrected_distant_sign` TINYINT NULL DEFAULT NULL COMMENT '左眼裸眼远视力符号标识 (0-无，1-正，2-负)',
                                    `left_uncorrected_near` DECIMAL(4, 2) NULL DEFAULT NULL COMMENT '左眼裸眼近视力',
                                    `left_uncorrected_near_sign` TINYINT NULL DEFAULT NULL COMMENT '左眼裸眼近视力符号标识 (0-无，1-正，2-负)',
                                    `left_corrected_vision` DECIMAL(4, 2) NULL DEFAULT NULL COMMENT '左眼戴镜视力',
                                    `left_corrected_vision_sign` TINYINT NULL DEFAULT NULL COMMENT '左眼戴镜视力符号标识 (0-无，1-正，2-负)',
                                    `left_previous_prescription_s` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼旧镜度数 - 球镜 (S)',
                                    `left_previous_prescription_c` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼旧镜度数 - 柱镜 (C)',
                                    `left_previous_prescription_a` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼旧镜度数 - 轴向 (A)',
                                    `left_eye_pressure` DECIMAL(4, 1) NULL DEFAULT NULL COMMENT '左眼眼压',
                                    `left_axial_length` DECIMAL(6, 2) NULL DEFAULT NULL COMMENT '左眼眼轴长度 (mm)',
                                    `left_auto_refraction_s` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼电脑验光 - 球镜 (S)',
                                    `left_auto_refraction_c` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼电脑验光 - 柱镜 (C)',
                                    `left_auto_refraction_a` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼电脑验光 - 轴向 (A)',
                                    `left_subjective_refraction_s` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼主觉验光 - 球镜 (S)',
                                    `left_subjective_refraction_c` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼主觉验光 - 柱镜 (C)',
                                    `left_subjective_refraction_a` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼主觉验光 - 轴向 (A)',
                                    `left_dilated_auto_refraction_s` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼散瞳电脑验光 - 球镜 (S)',
                                    `left_dilated_auto_refraction_c` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼散瞳电脑验光 - 柱镜 (C)',
                                    `left_dilated_auto_refraction_a` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼散瞳电脑验光 - 轴向 (A)',
                                    `left_dilated_subjective_refraction_s` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼散瞳主觉验光 - 球镜 (S)',
                                    `left_dilated_subjective_refraction_c` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼散瞳主觉验光 - 柱镜 (C)',
                                    `left_dilated_subjective_refraction_a` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼散瞳主觉验光 - 轴向 (A)',
                                    `left_fundus_exam` TEXT NULL COMMENT '左眼眼底检查',
                                    `left_slit_lamp_exam` TEXT NULL COMMENT '左眼裂隙灯检查',
                                    `left_keratometry` VARCHAR(100) NULL DEFAULT NULL COMMENT '左眼角膜曲率 (格式：平 K@陡 K@角膜散光)',
                                    `left_myopia_correct_degree` DECIMAL(5, 2) NULL DEFAULT NULL COMMENT '左眼近视纠正度数',
                                    `left_hyperopia_correct_degree` DECIMAL(5, 2) NULL DEFAULT NULL COMMENT '左眼远视纠正度数',

    -- 右眼数据字段
                                    `right_uncorrected_distant` DECIMAL(4, 2) NULL DEFAULT NULL COMMENT '右眼裸眼远视力',
                                    `right_uncorrected_distant_sign` TINYINT NULL DEFAULT NULL COMMENT '右眼裸眼远视力符号标识 (0-无，1-正，2-负)',
                                    `right_uncorrected_near` DECIMAL(4, 2) NULL DEFAULT NULL COMMENT '右眼裸眼近视力',
                                    `right_uncorrected_near_sign` TINYINT NULL DEFAULT NULL COMMENT '右眼裸眼近视力符号标识 (0-无，1-正，2-负)',
                                    `right_corrected_vision` DECIMAL(4, 2) NULL DEFAULT NULL COMMENT '右眼戴镜视力',
                                    `right_corrected_vision_sign` TINYINT NULL DEFAULT NULL COMMENT '右眼戴镜视力符号标识 (0-无，1-正，2-负)',
                                    `right_previous_prescription_s` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼旧镜度数 - 球镜 (S)',
                                    `right_previous_prescription_c` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼旧镜度数 - 柱镜 (C)',
                                    `right_previous_prescription_a` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼旧镜度数 - 轴向 (A)',
                                    `right_eye_pressure` DECIMAL(4, 1) NULL DEFAULT NULL COMMENT '右眼眼压',
                                    `right_axial_length` DECIMAL(6, 2) NULL DEFAULT NULL COMMENT '右眼眼轴长度 (mm)',
                                    `right_auto_refraction_s` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼电脑验光 - 球镜 (S)',
                                    `right_auto_refraction_c` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼电脑验光 - 柱镜 (C)',
                                    `right_auto_refraction_a` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼电脑验光 - 轴向 (A)',
                                    `right_subjective_refraction_s` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼主觉验光 - 球镜 (S)',
                                    `right_subjective_refraction_c` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼主觉验光 - 柱镜 (C)',
                                    `right_subjective_refraction_a` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼主觉验光 - 轴向 (A)',
                                    `right_dilated_auto_refraction_s` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼散瞳电脑验光 - 球镜 (S)',
                                    `right_dilated_auto_refraction_c` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼散瞳电脑验光 - 柱镜 (C)',
                                    `right_dilated_auto_refraction_a` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼散瞳电脑验光 - 轴向 (A)',
                                    `right_dilated_subjective_refraction_s` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼散瞳主觉验光 - 球镜 (S)',
                                    `right_dilated_subjective_refraction_c` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼散瞳主觉验光 - 柱镜 (C)',
                                    `right_dilated_subjective_refraction_a` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼散瞳主觉验光 - 轴向 (A)',
                                    `right_fundus_exam` TEXT NULL COMMENT '右眼眼底检查',
                                    `right_slit_lamp_exam` TEXT NULL COMMENT '右眼裂隙灯检查',
                                    `right_keratometry` VARCHAR(100) NULL DEFAULT NULL COMMENT '右眼角膜曲率 (格式：平 K@陡 K@角膜散光)',
                                    `right_myopia_correct_degree` DECIMAL(5, 2) NULL DEFAULT NULL COMMENT '右眼近视纠正度数',
                                    `right_hyperopia_correct_degree` DECIMAL(5, 2) NULL DEFAULT NULL COMMENT '右眼远视纠正度数',
                                    `od_dominant_eye` TINYINT NULL DEFAULT NULL COMMENT '右眼是否主视眼',
                                    `frame_lens_inspection` TEXT NULL COMMENT '框架及镜片检查结果',
                                    `visual_function` TEXT NULL COMMENT '视功能检查结果',
                                    `old_glasses_brand` VARCHAR(100) NULL DEFAULT NULL COMMENT '旧镜品牌',
                                    `lens_type` VARCHAR(100) NULL DEFAULT NULL COMMENT '镜片类型',
                                    `worth_4_dot` VARCHAR(50) NULL DEFAULT NULL COMMENT 'Worth 4 点',
                                    `eye_position` VARCHAR(100) NULL DEFAULT NULL COMMENT '眼位检查',
                                    `npc` VARCHAR(50) NULL DEFAULT NULL COMMENT '集合近点 (cm)',
                                    `other_visual_tests` TEXT NULL COMMENT '其他视功能检查',
                                    `diagnosis_suggestions` TEXT NULL COMMENT '诊断建议',
                                    `doctor_signature` VARCHAR(100) NULL DEFAULT NULL COMMENT '负责医师/视光师',
                                    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                    PRIMARY KEY (`id`),
                                    INDEX `idx_followup_patient`(`patient_id`),
                                    INDEX `idx_followup_date`(`record_date`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '复诊记录表';

-- 复查计划表
CREATE TABLE `followup_schedule` (
                                     `id` VARCHAR(20) NOT NULL COMMENT '主键ID',
                                     `patient_id` VARCHAR(20) NOT NULL COMMENT '患者ID，关联患者表',
                                     `treatment_type` VARCHAR(100) NOT NULL COMMENT '治疗类型',
                                     `initial_followup` VARCHAR(100) NULL DEFAULT NULL COMMENT '首次复查时间安排',
                                     `routine_followup` VARCHAR(100) NULL DEFAULT NULL COMMENT '常规复查周期',
                                     `special_instructions` TEXT NULL COMMENT '特殊情况处理建议',
                                     `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                     `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                     PRIMARY KEY (`id`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '复查计划表';

-- 眼轴记录表
CREATE TABLE `growth_record` (
                                 `id` VARCHAR(20) NOT NULL COMMENT '主键ID',
                                 `patient_id` VARCHAR(20) NOT NULL COMMENT '患者ID，关联患者表',
                                 `record_date` DATE NOT NULL COMMENT '记录日期',
                                 `height` DECIMAL(5, 2) NULL DEFAULT NULL COMMENT '身高(cm)',
                                 `head_circumference` DECIMAL(4, 1) NULL DEFAULT NULL COMMENT '头围(cm)',
                                 `od_axial_length` DECIMAL(6, 2) NULL DEFAULT NULL COMMENT '右眼眼轴长度(mm)',
                                 `os_axial_length` DECIMAL(6, 2) NULL DEFAULT NULL COMMENT '左眼眼轴长度(mm)',
                                 `details` TEXT NULL COMMENT '详情：处方更换、联合防控方案、换片等',
                                 `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                 `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                 PRIMARY KEY (`id`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '眼轴记录表';

-- 学校医院关联表
CREATE TABLE `school_hospital_relation` (
                                            `id` VARCHAR(20) NOT NULL COMMENT '关联ID',
                                            `school_id` VARCHAR(20) NOT NULL COMMENT '学校机构ID',
                                            `hospital_id` VARCHAR(20) NOT NULL COMMENT '医院机构ID',
                                            `cooperation_type` VARCHAR(100) NULL DEFAULT NULL COMMENT '合作类型',
                                            `cooperation_status` ENUM('合作中','已结束','待审核') NULL DEFAULT '合作中' COMMENT '合作状态',
                                            `start_date` DATE NULL DEFAULT NULL COMMENT '合作开始日期',
                                            `end_date` DATE NULL DEFAULT NULL COMMENT '合作结束日期',
                                            `description` TEXT NULL COMMENT '合作描述',
                                            `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                            `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                            PRIMARY KEY (`id`),
                                            UNIQUE INDEX `uk_school_hospital`(`school_id`, `hospital_id`),
                                            INDEX `hospital_id`(`hospital_id`),
                                            INDEX `idx_cooperation_status`(`cooperation_status`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '学校医院关联表';

-- 用户优惠券关联表
CREATE TABLE `user_voucher` (
                                `id` VARCHAR(20) NOT NULL COMMENT '关联ID',
                                `user_id` VARCHAR(20) NOT NULL COMMENT '用户ID',
                                `voucher_id` VARCHAR(20) NOT NULL COMMENT '优惠券ID',
                                `voucher_code` VARCHAR(50) NULL DEFAULT NULL COMMENT '券码（唯一标识）',
                                `status` TINYINT NULL DEFAULT 1 COMMENT '使用状态(1:未使用, 2:已使用, 3:已失效)',
                                `receive_time` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
                                `used_time` TIMESTAMP NULL DEFAULT NULL COMMENT '使用时间',
                                `expire_date` DATE NULL DEFAULT NULL COMMENT '过期时间',
                                `used_institution_id` VARCHAR(20) NULL DEFAULT NULL COMMENT '使用机构ID',
                                `order_number` VARCHAR(20) NULL DEFAULT NULL COMMENT '关联预约记录号',
                                `notes` TEXT NULL COMMENT '备注',
                                `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                PRIMARY KEY (`id`),
                                UNIQUE INDEX `voucher_code`(`voucher_code`),
                                INDEX `voucher_id`(`voucher_id`),
                                INDEX `used_institution_id`(`used_institution_id`),
                                INDEX `idx_user_voucher_user`(`user_id`),
                                INDEX `idx_user_voucher_status`(`status`),
                                INDEX `idx_user_voucher_code`(`voucher_code`),
                                INDEX `idx_user_voucher_expire`(`expire_date`),
                                INDEX `idx_user_voucher_time`(`receive_time`, `used_time`),
                                INDEX `idx_user_voucher_order`(`order_number`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户优惠券关联表';

-- 视力档案主表
CREATE TABLE `vision_archive` (
                                  `id` VARCHAR(20) NOT NULL COMMENT '主键ID',
                                  `patient_id` VARCHAR(20) NOT NULL COMMENT '患者ID，关联患者表',
                                  `archive_number` VARCHAR(50) NULL DEFAULT NULL COMMENT '档案编号',
                                  `last_checkup_date` DATE NULL DEFAULT NULL COMMENT '最后检查日期',
                                  `next_followup_date` DATE NULL DEFAULT NULL COMMENT '下次随访日期',
                                  `family_myopia_history` TEXT NULL COMMENT '家族近视史',
                                  `visit_reason` TEXT NULL COMMENT '来诊原因',
                                  `visit_source` VARCHAR(100) NULL DEFAULT NULL COMMENT '来诊途径',
                                  `father_myopia` TINYINT NULL DEFAULT NULL COMMENT '父亲是否近视',
                                  `father_refraction` VARCHAR(50) NULL DEFAULT NULL COMMENT '父亲屈光度数',
                                  `mother_myopia` TINYINT NULL DEFAULT NULL COMMENT '母亲是否近视',
                                  `mother_refraction` VARCHAR(50) NULL DEFAULT NULL COMMENT '母亲屈光度数',
                                  `remarks` TEXT NULL COMMENT '备注',
                                  `previous_checkup_date` DATE NULL DEFAULT NULL COMMENT '上次检查日期',
                                  `glasses_wearing_habits` TEXT NULL COMMENT '戴镜习惯：从未戴镜/需要时戴镜/全天佩戴',
                                  `lens_type` VARCHAR(100) NULL DEFAULT NULL COMMENT '镜片类型：单焦点/多焦点/接触镜等',
                                  `comfort_level` ENUM('优','良','差') NULL DEFAULT NULL COMMENT '舒适度',
                                  `old_glasses_deformation` ENUM('无','一般','严重') NULL DEFAULT NULL COMMENT '旧镜变形情况',
                                  `replacement_cycle` VARCHAR(50) NULL DEFAULT NULL COMMENT '更换周期',
                                  `eye_habits` TEXT NULL COMMENT '用眼习惯详情',
                                  `daily_near_work_hours` DECIMAL(4, 1) NULL DEFAULT NULL COMMENT '每日近距离用眼小时数',
                                  `reading_writing_hours` DECIMAL(4, 1) NULL DEFAULT NULL COMMENT '阅读写字小时数',
                                  `book_distance` DECIMAL(4, 1) NULL DEFAULT NULL COMMENT '书本距离(cm)',
                                  `screen_time_hours` DECIMAL(4, 1) NULL DEFAULT NULL COMMENT '使用电脑/平板小时数',
                                  `screen_distance` DECIMAL(4, 1) NULL DEFAULT NULL COMMENT '屏幕距离(cm)',
                                  `screen_height` ENUM('比眼高','与眼平行','比眼低') NULL DEFAULT NULL COMMENT '屏幕高度',
                                  `pen_holding_style` ENUM('拇指与食指不相碰','拇指与食指相碰','拇指与食指交叉') NULL DEFAULT NULL COMMENT '握笔姿势',
                                  `daily_outdoor_hours` DECIMAL(4, 1) NULL DEFAULT NULL COMMENT '每日户外活动小时数',
                                  `sleep_hours` DECIMAL(4, 1) NULL DEFAULT NULL COMMENT '晚上睡眠小时数',
                                  `family_history` TEXT NULL COMMENT '家族疾病史',
                                  `maternal_illness_during_pregnancy` TINYINT NULL DEFAULT NULL COMMENT '母亲妊娠时是否生病',
                                  `medical_history` TEXT NULL COMMENT '既往病史',
                                  `eye_disease_history` TEXT NULL COMMENT '眼部疾病史',
                                  `is_premature_birth` TINYINT NULL DEFAULT NULL COMMENT '是否早产',
                                  `birth_weight` INT NULL DEFAULT NULL COMMENT '出生体重(克)',
                                  `eye_surgery_history` TEXT NULL COMMENT '眼部手术史',
                                  `refractive_surgery_history` TEXT NULL COMMENT '屈光手术史',
                                  `allergy_history` TEXT NULL COMMENT '过敏史',
                                  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                  `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
                                  PRIMARY KEY (`id`),
                                  UNIQUE INDEX `archive_number`(`archive_number`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '视力档案主表';

-- 视力检查记录表
CREATE TABLE `vision_examination` (
                                      `id` VARCHAR(20) NOT NULL COMMENT '主键 ID',
                                      `patient_id` VARCHAR(20) NOT NULL COMMENT '患者 ID，关联患者表',

    -- 左眼数据字段
                                      `left_uncorrected_distant` DECIMAL(4, 2) NULL DEFAULT NULL COMMENT '左眼裸眼远视力',
                                      `left_uncorrected_distant_sign` TINYINT NULL DEFAULT NULL COMMENT '左眼裸眼远视力符号标识 (0-无，1-正，2-负)',
                                      `left_uncorrected_near` DECIMAL(4, 2) NULL DEFAULT NULL COMMENT '左眼裸眼近视力',
                                      `left_uncorrected_near_sign` TINYINT NULL DEFAULT NULL COMMENT '左眼裸眼近视力符号标识 (0-无，1-正，2-负)',
                                      `left_corrected_vision` DECIMAL(4, 2) NULL DEFAULT NULL COMMENT '左眼戴镜视力',
                                      `left_corrected_vision_sign` TINYINT NULL DEFAULT NULL COMMENT '左眼戴镜视力符号标识 (0-无，1-正，2-负)',
                                      `left_previous_prescription_s` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼旧镜度数 - 球镜 (S)',
                                      `left_previous_prescription_c` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼旧镜度数 - 柱镜 (C)',
                                      `left_previous_prescription_a` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼旧镜度数 - 轴向 (A)',
                                      `left_pd` DECIMAL(4, 1) NULL DEFAULT NULL COMMENT '左眼瞳距',
                                      `left_eye_pressure` DECIMAL(4, 1) NULL DEFAULT NULL COMMENT '左眼眼压',
                                      `left_axial_length` DECIMAL(6, 2) NULL DEFAULT NULL COMMENT '左眼眼轴长度 (mm)',
                                      `left_auto_refraction_s` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼电脑验光 - 球镜 (S)',
                                      `left_auto_refraction_c` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼电脑验光 - 柱镜 (C)',
                                      `left_auto_refraction_a` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼电脑验光 - 轴向 (A)',
                                      `left_subjective_refraction_s` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼小瞳主觉验光 - 球镜 (S)',
                                      `left_subjective_refraction_c` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼小瞳主觉验光 - 柱镜 (C)',
                                      `left_subjective_refraction_a` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼小瞳主觉验光 - 轴向 (A)',
                                      `left_subjective_refraction_va` VARCHAR(20) NULL DEFAULT NULL COMMENT '左眼小瞳主觉验光 - 矫正视力 (VA)',
                                      `left_dilated_auto_refraction_s` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼散瞳电脑验光 - 球镜 (S)',
                                      `left_dilated_auto_refraction_c` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼散瞳电脑验光 - 柱镜 (C)',
                                      `left_dilated_auto_refraction_a` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼散瞳电脑验光 - 轴向 (A)',
                                      `left_dilated_subjective_refraction_s` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼散瞳主觉验光 - 球镜 (S)',
                                      `left_dilated_subjective_refraction_c` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼散瞳主觉验光 - 柱镜 (C)',
                                      `left_dilated_subjective_refraction_a` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼散瞳主觉验光 - 轴向 (A)',
                                      `left_dilated_subjective_refraction_va` VARCHAR(20) NULL DEFAULT NULL COMMENT '左眼散瞳主觉验光 - 矫正视力 (VA)',
                                      `left_slit_lamp_exam` TEXT NULL COMMENT '左眼裂隙灯检查结果',
                                      `left_fundus_exam` TEXT NULL COMMENT '左眼眼底检查结果',
                                      `left_keratometry_flat_k` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼角膜曲率 - 平 K(格式：数字@数字)',
                                      `left_keratometry_steep_k` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼角膜曲率 - 陡 K(格式：数字@数字)',
                                      `left_keratometry_corneal_astigmatism` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼角膜曲率 - 角膜散光 (格式：数字@数字)',
                                      `left_prescription_s` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼屈光度 - 球镜 (S)',
                                      `left_prescription_c` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼屈光度 - 柱镜 (C)',
                                      `left_prescription_a` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼屈光度 - 轴向 (A)',
                                      `left_pupil_height` VARCHAR(50) NULL DEFAULT NULL COMMENT '左眼瞳高',

    -- 右眼数据字段
                                      `right_uncorrected_distant` DECIMAL(4, 2) NULL DEFAULT NULL COMMENT '右眼裸眼远视力',
                                      `right_uncorrected_distant_sign` TINYINT NULL DEFAULT NULL COMMENT '右眼裸眼远视力符号标识 (0-无，1-正，2-负)',
                                      `right_uncorrected_near` DECIMAL(4, 2) NULL DEFAULT NULL COMMENT '右眼裸眼近视力',
                                      `right_uncorrected_near_sign` TINYINT NULL DEFAULT NULL COMMENT '右眼裸眼近视力符号标识 (0-无，1-正，2-负)',
                                      `right_corrected_vision` DECIMAL(4, 2) NULL DEFAULT NULL COMMENT '右眼戴镜视力',
                                      `right_corrected_vision_sign` TINYINT NULL DEFAULT NULL COMMENT '右眼戴镜视力符号标识 (0-无，1-正，2-负)',
                                      `right_previous_prescription_s` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼旧镜度数 - 球镜 (S)',
                                      `right_previous_prescription_c` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼旧镜度数 - 柱镜 (C)',
                                      `right_previous_prescription_a` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼旧镜度数 - 轴向 (A)',
                                      `right_pd` DECIMAL(4, 1) NULL DEFAULT NULL COMMENT '右眼瞳距',
                                      `right_eye_pressure` DECIMAL(4, 1) NULL DEFAULT NULL COMMENT '右眼眼压',
                                      `right_axial_length` DECIMAL(6, 2) NULL DEFAULT NULL COMMENT '右眼眼轴长度 (mm)',
                                      `right_auto_refraction_s` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼电脑验光 - 球镜 (S)',
                                      `right_auto_refraction_c` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼电脑验光 - 柱镜 (C)',
                                      `right_auto_refraction_a` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼电脑验光 - 轴向 (A)',
                                      `right_subjective_refraction_s` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼小瞳主觉验光 - 球镜 (S)',
                                      `right_subjective_refraction_c` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼小瞳主觉验光 - 柱镜 (C)',
                                      `right_subjective_refraction_a` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼小瞳主觉验光 - 轴向 (A)',
                                      `right_subjective_refraction_va` VARCHAR(20) NULL DEFAULT NULL COMMENT '右眼小瞳主觉验光 - 矫正视力 (VA)',
                                      `right_dilated_auto_refraction_s` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼散瞳电脑验光 - 球镜 (S)',
                                      `right_dilated_auto_refraction_c` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼散瞳电脑验光 - 柱镜 (C)',
                                      `right_dilated_auto_refraction_a` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼散瞳电脑验光 - 轴向 (A)',
                                      `right_dilated_subjective_refraction_s` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼散瞳主觉验光 - 球镜 (S)',
                                      `right_dilated_subjective_refraction_c` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼散瞳主觉验光 - 柱镜 (C)',
                                      `right_dilated_subjective_refraction_a` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼散瞳主觉验光 - 轴向 (A)',
                                      `right_dilated_subjective_refraction_va` VARCHAR(20) NULL DEFAULT NULL COMMENT '右眼散瞳主觉验光 - 矫正视力 (VA)',
                                      `right_slit_lamp_exam` TEXT NULL COMMENT '右眼裂隙灯检查结果',
                                      `right_fundus_exam` TEXT NULL COMMENT '右眼眼底检查结果',
                                      `right_keratometry_flat_k` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼角膜曲率 - 平 K(格式：数字@数字)',
                                      `right_keratometry_steep_k` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼角膜曲率 - 陡 K(格式：数字@数字)',
                                      `right_keratometry_corneal_astigmatism` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼角膜曲率 - 角膜散光 (格式：数字@数字)',
                                      `right_prescription_s` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼屈光度 - 球镜 (S)',
                                      `right_prescription_c` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼屈光度 - 柱镜 (C)',
                                      `right_prescription_a` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼屈光度 - 轴向 (A)',
                                      `right_pupil_height` VARCHAR(50) NULL DEFAULT NULL COMMENT '右眼瞳高',

    -- 通用检查数据字段
                                      `examination_date` DATE NULL DEFAULT NULL COMMENT '检查日期',
                                      `exam_type` VARCHAR(20) NULL DEFAULT NULL COMMENT '检查类型',
                                      `diagnosis` TEXT NULL COMMENT '诊断结果',
                                      `recommendations` TEXT NULL COMMENT '处理建议',
                                      `examiner` VARCHAR(100) NULL DEFAULT NULL COMMENT '检查医生',
                                      `diagnosis_suggestions` TEXT NULL COMMENT '诊断建议',
                                      `remarks` TEXT NULL COMMENT '备注',
                                      `axis_ratio_calculation` DECIMAL(5, 3) NULL DEFAULT NULL COMMENT '轴率比计算结果',
                                      `worth_4_dot` VARCHAR(50) NULL DEFAULT NULL COMMENT 'Worth 4 点检查',
                                      `distant_stereo_vision` VARCHAR(50) NULL DEFAULT NULL COMMENT '远立体视',
                                      `near_stereo_vision` VARCHAR(50) NULL DEFAULT NULL COMMENT '近立体视',
                                      `stereopsis` VARCHAR(50) NULL DEFAULT NULL COMMENT '立体视',
                                      `distance_phoria` VARCHAR(50) NULL DEFAULT NULL COMMENT '远眼位',
                                      `near_phoria` VARCHAR(50) NULL DEFAULT NULL COMMENT '近眼位',
                                      `npc` VARCHAR(50) NULL DEFAULT NULL COMMENT '集合近点 (cm)',
                                      `other_visual_function` TEXT NULL COMMENT '其它视功能检查',
                                      `research_group` VARCHAR(100) DEFAULT NULL COMMENT '研究分组',

                                      `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                      `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                      PRIMARY KEY (`id`),
                                      INDEX `idx_vision_exam_patient`(`patient_id`),
                                      INDEX `idx_vision_exam_date`(`examination_date`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '视力检查记录表';

-- 视功能检查表
CREATE TABLE `visual_function_test` (
                                        `id` VARCHAR(20) NOT NULL COMMENT '主键ID',
                                        `patient_id` VARCHAR(20) NOT NULL COMMENT '患者ID，关联患者表',
                                        `exam_date` DATE NOT NULL COMMENT '检查日期',
                                        `worth_4_dot_distant` VARCHAR(50) NULL DEFAULT NULL COMMENT 'Worth 4 点检查 - 远',
                                        `worth_4_dot_near` VARCHAR(50) NULL DEFAULT NULL COMMENT 'Worth 4 点检查 - 近',
                                        `distant_stereo_vision` VARCHAR(50) NULL DEFAULT NULL COMMENT '远立体视',
                                        `near_stereo_vision` VARCHAR(50) NULL DEFAULT NULL COMMENT '近立体视',
                                        `cover_test` VARCHAR(50) NULL DEFAULT NULL COMMENT '遮盖实验',
                                        `distance_phoria` VARCHAR(50) NULL DEFAULT NULL COMMENT '远眼位',
                                        `near_phoria` VARCHAR(50) NULL DEFAULT NULL COMMENT '近眼位',
                                        `npc` VARCHAR(50) NULL DEFAULT NULL COMMENT '集合近点 (cm)',
                                        `distance_bi` VARCHAR(50) NULL DEFAULT NULL COMMENT '远距BI',
                                        `distance_bo` VARCHAR(50) NULL DEFAULT NULL COMMENT '远距BO',
                                        `near_bi` VARCHAR(50) NULL DEFAULT NULL COMMENT '近距BI',
                                        `near_bo` VARCHAR(50) NULL DEFAULT NULL COMMENT '近距BO',
                                        `add_plus_100` VARCHAR(50) NULL DEFAULT NULL COMMENT '加+1.00结果',
                                        `add_minus_100` VARCHAR(50) NULL DEFAULT NULL COMMENT '加-1.00结果',
                                        `aca_ratio` DECIMAL(4, 2) NULL DEFAULT NULL COMMENT 'AC/A值',
                                        `nra` DECIMAL(4, 2) NULL DEFAULT NULL COMMENT 'NRA值',
                                        `bcc` DECIMAL(4, 2) NULL DEFAULT NULL COMMENT 'BCC值',
                                        `pra` DECIMAL(4, 2) NULL DEFAULT NULL COMMENT 'PRA值',
                                        `od_accommodation_amplitude` DECIMAL(4, 2) NULL DEFAULT NULL COMMENT '右眼调节幅度',
                                        `os_accommodation_amplitude` DECIMAL(4, 2) NULL DEFAULT NULL COMMENT '左眼调节幅度',
                                        `ou_accommodation_amplitude` DECIMAL(4, 2) NULL DEFAULT NULL COMMENT '双眼调节幅度',
                                        `od_accommodation_facility` DECIMAL(4, 2) NULL DEFAULT NULL COMMENT '右眼调节灵敏度',
                                        `os_accommodation_facility` DECIMAL(4, 2) NULL DEFAULT NULL COMMENT '左眼调节灵敏度',
                                        `ou_accommodation_facility` DECIMAL(4, 2) NULL DEFAULT NULL COMMENT '双眼调节灵敏度',
                                        `visual_function_diagnosis` TEXT NULL COMMENT '视功能诊断结果',
                                        `diagnosing_doctor` VARCHAR(100) NULL DEFAULT NULL COMMENT '诊断医生',
                                        `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                        `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
                                        PRIMARY KEY (`id`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '视功能检查表';

-- 消息表
CREATE TABLE `message` (
                           `id` VARCHAR(20) NOT NULL COMMENT '消息ID',
                           `sender_id` VARCHAR(20) COMMENT '发送者手机号（系统消息为NULL）',
                           `receiver_id` VARCHAR(255) COMMENT '接收者手机号, 多个手机号以逗号分隔(为NULL时，表示所有人接收)',
                           `title` VARCHAR(100) NOT NULL COMMENT '消息标题',
                           `content` TEXT COMMENT '消息内容',
                           `images` VARCHAR(1500) COMMENT '图片URL列表，逗号分隔，最多支持10张',
                           `type` TINYINT NOT NULL COMMENT '消息类型：1-配镜提醒 2-叫号通知 3-报告生成 4-复查提醒 5-视力预警 6-系统通知 7-意见反馈',
                           `is_read` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已读：0-未读 1-已读',
                           `read_time` TIMESTAMP NULL DEFAULT NULL COMMENT '阅读时间',
                           `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                           `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                           PRIMARY KEY (`id`),
                           INDEX `idx_receiver_read` (`receiver_id`, `is_read`, `created_at`),
                           INDEX `idx_type` (`type`, `created_at`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '消息（反馈）表';

-- 新闻文章表
CREATE TABLE `news_article` (
                                `id` VARCHAR(20) NOT NULL COMMENT '文章 ID',
                                `title` VARCHAR(255) NOT NULL COMMENT '文章标题',
                                `source` VARCHAR(100) NULL DEFAULT NULL COMMENT '文章来源',
                                `link` VARCHAR(500) NULL DEFAULT NULL COMMENT '文章链接',
                                `cover_image` VARCHAR(500) NULL DEFAULT NULL COMMENT '封面图片 URL',
                                `summary` TEXT NULL COMMENT '文章概述/摘要',
                                `tags` VARCHAR(500) NULL COMMENT '类型标签列表（逗号分隔）',
                                `view_count` INT NULL DEFAULT 0 COMMENT '浏览次数',
                                `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态（0-草稿，1-发布，2-下架）',
                                `publish_time` TIMESTAMP NULL DEFAULT NULL COMMENT '发布时间',
                                `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                `creator_id` VARCHAR(20) NULL COMMENT '创建者 ID（管理员 ID）',
                                PRIMARY KEY (`id`),
                                INDEX `idx_news_article_title`(`title`),
                                INDEX `idx_news_article_source`(`source`),
                                INDEX `idx_news_article_status`(`status`),
                                INDEX `idx_news_article_publish_time`(`publish_time`),
                                INDEX `idx_news_article_creator`(`creator_id`),
                                FULLTEXT INDEX `ft_news_article_title_summary`(`title`, `summary`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '新闻文章表';

-- 专家风采表
CREATE TABLE `expert` (
    `id` VARCHAR(20) NOT NULL COMMENT '专家 ID',
    `name` VARCHAR(100) NOT NULL COMMENT '姓名',
    `title` VARCHAR(100) NOT NULL COMMENT '身份/职称',
    `introduction` TEXT NULL COMMENT '简介',
    `image_url` VARCHAR(500) NULL DEFAULT NULL COMMENT '图片 URL',
    `area_code` VARCHAR(20) NOT NULL COMMENT '所属区域代码（6 位行政区划代码）',
    `sort_order` INT NULL DEFAULT 0 COMMENT '排序权重（数值越大越靠前）',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态（0-隐藏，1-显示）',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_expert_name`(`name`),
    INDEX `idx_expert_title`(`title`),
    INDEX `idx_expert_area_code`(`area_code`),
    INDEX `idx_expert_status`(`status`),
    INDEX `idx_expert_sort_order`(`sort_order`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '专家风采表';

-- 配镜记录表
CREATE TABLE `eyeglass_record` (
                                  `id` VARCHAR(20) NOT NULL COMMENT '主键 ID',
                                  `patient_id` VARCHAR(20) NOT NULL COMMENT '患者 ID',
                                  `institution_id` VARCHAR(20) NOT NULL COMMENT '医疗机构 ID',
                                  `prescription_date` DATETIME NULL DEFAULT NULL COMMENT '配镜日期',
                                  `productName` VARCHAR(200) NULL DEFAULT NULL COMMENT '配镜产品名称',
                                  `frame_model` VARCHAR(100) NULL DEFAULT NULL COMMENT '镜架型号',
                                  `lens_model` VARCHAR(100) NULL DEFAULT NULL COMMENT '镜片型号',
                                  `lens_type` VARCHAR(100) NULL DEFAULT NULL COMMENT '镜片类型（单光、双光、渐进多焦点等）',
                                  `quantity` INT NULL DEFAULT NULL COMMENT '数量（镜片数量）',
                                  `total_price` DECIMAL(10, 2) NULL DEFAULT NULL COMMENT '总价格',
                                  `remarks` TEXT NULL COMMENT '备注',
                                  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                  `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                  PRIMARY KEY (`id`),
                                  INDEX `idx_eyeglass_record_patient`(`patient_id`),
                                  INDEX `idx_eyeglass_record_institution`(`institution_id`),
                                  INDEX `idx_eyeglass_record_date`(`prescription_date`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '配镜记录表';

-- 配镜处方表
CREATE TABLE `eyeglass_prescription` (
                                        `id` VARCHAR(20) NOT NULL COMMENT '主键 ID',
                                        `patient_id` VARCHAR(20) NOT NULL COMMENT '患者 ID，关联患者表',
                                        `eyeglass_record_id` VARCHAR(20) NOT NULL COMMENT '配镜记录 ID，关联配镜记录表',
                                        `eye_side` ENUM('R','L') NOT NULL COMMENT '眼别：R-右眼，L-左眼',
                                        `sphere` DECIMAL(6, 2) NULL DEFAULT NULL COMMENT '球镜度数（Spherical）',
                                        `cylinder` DECIMAL(6, 2) NULL DEFAULT NULL COMMENT '柱镜度数（Cylindrical）',
                                        `axis` INT NULL DEFAULT NULL COMMENT '轴向（Axis）',
                                        `visual_acuity` VARCHAR(20) NULL DEFAULT NULL COMMENT '矫正视力（Visual Acuity）',
                                        `addition` DECIMAL(6, 2) NULL DEFAULT NULL COMMENT 'ADD（Addition，老花附加度数）',
                                        `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                        `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                        PRIMARY KEY (`id`),
                                        INDEX `idx_eyeglass_prescription_patient`(`patient_id`),
                                        INDEX `idx_eyeglass_prescription_record`(`eyeglass_record_id`),
                                        INDEX `idx_eyeglass_prescription_eye_side`(`eye_side`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '配镜处方表';

CREATE TABLE `chat_record` (
    `id` VARCHAR(20) NOT NULL COMMENT '主键ID',
    `sender_phone` VARCHAR(20) NOT NULL COMMENT '发送者手机号',
    `sender_type` VARCHAR(6) NOT NULL COMMENT '发送者身份',
    `receiver_phone` VARCHAR(20) NULL COMMENT '接收者手机号',
    `receiver_type` VARCHAR(6) NOT NULL COMMENT '发送者身份',
    `record_type` TINYINT NOT NULL COMMENT '聊天记录类型（1-文本，2-图片）',
    `content` VARCHAR(4096) NOT NULL COMMENT '聊天内容',
    `is_read` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否已读',
    `reader_phone` VARCHAR(20) NULL COMMENT '阅读者手机号',
    `read_time` DATETIME NULL COMMENT '阅读时间',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_chat_record_sender`(`sender_phone`),
    INDEX `idx_chat_record_receiver`(`receiver_phone`),
    INDEX `idx_chat_is_read_receiver_phone`(`is_read`, `receiver_phone`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '聊天记录表';

-- 咨询企微二维码表
CREATE TABLE `wechat_qrcode` (
                                 `id` VARCHAR(20) NOT NULL COMMENT '主键 ID',
                                 `qrcode_url` VARCHAR(500) NOT NULL COMMENT '二维码 URL（OSS 地址）',
                                 `area_codes` VARCHAR(1000) NOT NULL COMMENT '区域代码列表（逗号分隔的 6 位行政区划代码）',
                                 `area_names` VARCHAR(2000) DEFAULT NULL COMMENT '区域名称列表（逗号分隔）',
                                 `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                 `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                 PRIMARY KEY (`id`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '咨询企微二维码表';
-- 添加外键约束
ALTER TABLE `admin` ADD CONSTRAINT `admin_ibfk_1` FOREIGN KEY (`institution_id`) REFERENCES `institution` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT;
ALTER TABLE `doctor` ADD CONSTRAINT `doctor_ibfk_1` FOREIGN KEY (`institution_id`) REFERENCES `institution` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `parent` ADD CONSTRAINT `parent_ibfk_1` FOREIGN KEY (`current_student_id`) REFERENCES `students` (`id`) ON DELETE SET NULL ON UPDATE CASCADE;
ALTER TABLE `patient` ADD CONSTRAINT `patient_ibfk_2` FOREIGN KEY (`school_id`) REFERENCES `institution` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT;
ALTER TABLE `schedule_release` ADD CONSTRAINT `schedule_release_ibfk_1` FOREIGN KEY (`institution_id`) REFERENCES `institution` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `appointment_schedule` ADD CONSTRAINT `fk_appointment_schedule_release` FOREIGN KEY (`release_id`) REFERENCES `schedule_release` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE;
ALTER TABLE `appointment_schedule` ADD CONSTRAINT `fk_appointment_schedule_institution` FOREIGN KEY (`institution_id`) REFERENCES `institution` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `school_hospital_relation` ADD CONSTRAINT `school_hospital_relation_ibfk_1` FOREIGN KEY (`school_id`) REFERENCES `institution` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `school_hospital_relation` ADD CONSTRAINT `school_hospital_relation_ibfk_2` FOREIGN KEY (`hospital_id`) REFERENCES `institution` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `treatment_details` ADD CONSTRAINT `treatment_details_ibfk_1` FOREIGN KEY (`plan_id`) REFERENCES `treatment_plan` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION;
ALTER TABLE `treatment_plan` ADD CONSTRAINT `treatment_plan_ibfk_1` FOREIGN KEY (`institution_id`) REFERENCES `institution` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT;
ALTER TABLE `treatment_plan` ADD CONSTRAINT `treatment_plan_ibfk_2` FOREIGN KEY (`appointment_schedule_id`) REFERENCES `appointment_schedule` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `treatment_plan` ADD CONSTRAINT `treatment_plan_ibfk_3` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `user_voucher` ADD CONSTRAINT `user_voucher_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT;
ALTER TABLE `user_voucher` ADD CONSTRAINT `user_voucher_ibfk_2` FOREIGN KEY (`voucher_id`) REFERENCES `voucher` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `user_voucher` ADD CONSTRAINT `user_voucher_ibfk_3` FOREIGN KEY (`used_institution_id`) REFERENCES `institution` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT;
ALTER TABLE `voucher` ADD CONSTRAINT `voucher_ibfk_1` FOREIGN KEY (`institution_id`) REFERENCES `institution` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `voucher` ADD CONSTRAINT `voucher_ibfk_2` FOREIGN KEY (`created_by`) REFERENCES `admin` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT;

-- 插入初始数据
-- 插入系统管理员机构
INSERT INTO `institution` (`id`, `name`, `type`, `province`, `city`, `status`) VALUES
    ('1', '系统管理机构', '其他', '四川省', '成都市', '正常');

-- 插入测试学校
INSERT INTO `institution` (`id`, `name`, `type`, `province`, `city`, `status`) VALUES
                                                                                   ('2', '电子科技大学附小', '学校', '四川省', '成都市', '正常'),
                                                                                   ('3', '华西医院眼科中心', '医院', '四川省', '成都市', '正常');

-- 插入系统管理员
INSERT INTO `admin` (`id`, `institution_id`, `name`, `phone`, `role`, `status`) VALUES
    ('1', '1', '系统管理员', '13800138003', 'admin', '正常');

-- 插入测试医生
INSERT INTO `doctor` (`id`, `institution_id`, `name`, `phone`, `title`, `department`, `status`) VALUES
    ('1', '3', '张医生', '13800138001', '主治医师', '眼科', '正常');

-- 插入测试家长
INSERT INTO `parent` (`id`, `name`, `phone`, `id_card`, `status`) VALUES
                                                                      ('1', '李家长', '13800138002', '510101198001011234', '正常'),
                                                                      ('2', '王家长', '13800138004', '510101198001015678', '正常');

-- 插入测试学生
INSERT INTO `students` (`id`, `school_id`, `name`, `gender`, `birth_date`, `class_name`, `parent_name`, `phone`) VALUES
                                                                                                                     ('1', '2', '李小明', '男', '2015-03-15', '三年级二班', '李家长', '13800138002'),
                                                                                                                     ('2', '2', '王小红', '女', '2016-07-22', '二年级一班', '王家长', '13800138004');

-- 插入测试用户（密码为admin123，已BCrypt加密）
INSERT INTO `user` (`id`, `phone`, `password`, `role`, `user_detail_id`, `user_detail_type`, `status`) VALUES
                                                                                                           ('1', '13800138003', '$2a$10$skkZdUJ0xAYBy48WXvNpq.Em0emxJVdZq2BaEbEg6gk54VOKI72YG', 'admin', '1', 'admin', '正常'),
                                                                                                           ('2', '13800138001', '$2a$10$skkZdUJ0xAYBy48WXvNpq.Em0emxJVdZq2BaEbEg6gk54VOKI72YG', 'doctor', '1', 'doctor', '正常'),
                                                                                                           ('3', '13800138002', '$2a$10$3jEYPKl1k3w9NQE/clUukeOvGXJ6M3ZTy6DlUPkPFSPC0.w1R0c82', 'parent', '1', 'parent', '正常'),
                                                                                                           ('4', '13800138004', '$2a$10$skkZdUJ0xAYBy48WXvNpq.Em0emxJVdZq2BaEbEg6gk54VOKI72YG', 'parent', '2', 'parent', '正常');

-- 插入测试患者
INSERT INTO `patient` (`id`, `student_id`, `parent_id`, `name`, `gender`, `birth_date`, `school_id`, `grade`, `class_name`, `status`,
                       `left_bare_vision`, `left_sphere`, `left_cylinder`, `left_axis`,
                       `right_bare_vision`, `right_sphere`, `right_cylinder`, `right_axis`) VALUES
                                                                                                ('1', '1', '1', '李小明', '男', '2015-03-15', '2', '三年级', '二班', '正常',
                                                                                                 0.8, -2.50, -0.75, 180,
                                                                                                 0.7, -2.25, -1.00, 175),
                                                                                                ('2', '2', '2', '王小红', '女', '2016-07-22', '2', '二年级', '一班', '正常',
                                                                                                 0.6, -1.75, -0.50, 90,
                                                                                                 0.5, -2.00, -0.75, 85);

-- 插入测试学校医院关联
INSERT INTO `school_hospital_relation` (`id`, `school_id`, `hospital_id`, `cooperation_type`, `cooperation_status`) VALUES
    ('1', '2', '3', '视力筛查合作', '合作中');

-- 插入放号信息（用于预约测试）
INSERT INTO `schedule_release` (`id`, `institution_id`, `type`, `release_date`, `time_slot`, `available_slots`, `max_slots`, `is_active`, `created_at`, `updated_at`) VALUES
                                                                                                                                                                          ('SR001', '3', 1, '2026-03-01', 0, 15, 20, 1, NOW(), NOW()),
                                                                                                                                                                          ('SR002', '3', 1, '2026-03-01', 1, 12, 20, 1, NOW(), NOW()),
                                                                                                                                                                          ('SR003', '3', 2, '2026-03-02', 2, 8, 15, 1, NOW(), NOW()),
                                                                                                                                                                          ('SR004', '3', 1, '2026-03-03', 3, 18, 20, 1, NOW(), NOW()),
                                                                                                                                                                          ('SR005', '3', 1, '2026-03-04', 4, 10, 20, 1, NOW(), NOW());

-- 插入测试预约记录
INSERT INTO `appointment_schedule` (`id`, `patient_id`, `schedule_date`, `time_slot`, `appointment_type`, `is_first_visit`, `institution_id`, `status`, `release_id`, `created_at`, `updated_at`) VALUES
                                                                                                                                                                                                      -- 李小明的预约记录
                                                                                                                                                                                                      ('AP001', '1', '2026-03-01', 0, 1, 1, '3', 2, 'SR001', '2026-02-20 10:00:00', NOW()), -- 已就诊
                                                                                                                                                                                                      ('AP002', '1', '2026-02-15', 1, 1, 0, '3', 2, 'SR002', '2026-02-10 14:30:00', NOW()), -- 已就诊
                                                                                                                                                                                                      ('AP003', '1', '2026-03-05', 2, 2, 0, '3', 1, 'SR003', '2026-02-25 09:00:00', NOW()), -- 待就诊

                                                                                                                                                                                                      -- 王小红的预约记录
                                                                                                                                                                                                      ('AP004', '2', '2026-03-02', 2, 1, 1, '3', 1, 'SR003', '2026-02-22 16:00:00', NOW()), -- 就诊中
                                                                                                                                                                                                      ('AP005', '2', '2026-02-10', 0, 1, 0, '3', 2, 'SR001', '2026-02-05 11:00:00', NOW()), -- 已就诊
                                                                                                                                                                                                      ('AP006', '2', '2026-03-06', 3, 1, 0, '3', 1, 'SR004', '2026-02-28 13:00:00', NOW()), -- 待就诊

                                                                                                                                                                                                      -- 李小明的额外预约记录（测试多记录场景）
                                                                                                                                                                                                      ('AP007', '1', '2026-03-08', 4, 2, 1, '3', 1, 'SR005', '2026-02-26 15:00:00', NOW()); -- 已取消

-- 创建视图
CREATE VIEW `v_user_detail` AS
SELECT
    `u`.`id` AS `user_id`,
    `u`.`phone` AS `phone`,
    `u`.`role` AS `role`,
    `u`.`status` AS `user_status`,
    `u`.`last_login_time` AS `last_login_time`,
    (CASE
         WHEN `u`.`user_detail_type` = 'parent' THEN `p`.`name`
         WHEN `u`.`user_detail_type` = 'doctor' THEN `d`.`name`
         WHEN `u`.`user_detail_type` = 'admin' THEN `a`.`name`
        END) AS `real_name`,
    (CASE
         WHEN `u`.`user_detail_type` = 'parent' THEN `p`.`id_card`
         WHEN `u`.`user_detail_type` = 'doctor' THEN `d`.`id_card`
         WHEN `u`.`user_detail_type` = 'admin' THEN `a`.`id_card`
        END) AS `id_card`,
    `u`.`created_at` AS `created_at`
FROM (
         (
             (`user` `u` LEFT JOIN `parent` `p` ON ((`u`.`user_detail_type` = 'parent' AND `u`.`user_detail_id` = `p`.`id`)))
                 LEFT JOIN `doctor` `d` ON ((`u`.`user_detail_type` = 'doctor' AND `u`.`user_detail_id` = `d`.`id`)))
             LEFT JOIN `admin` `a` ON ((`u`.`user_detail_type` = 'admin' AND `u`.`user_detail_id` = `a`.`id`))
         );

CREATE VIEW `v_voucher_detail` AS
SELECT
    `v`.`id` AS `id`,
    `v`.`institution_id` AS `institution_id`,
    `v`.`name` AS `name`,
    `v`.`type` AS `type`,
    `v`.`description` AS `description`,
    `v`.`valid_start_date` AS `valid_start_date`,
    `v`.`valid_end_date` AS `valid_end_date`,
    `v`.`usage_rules` AS `usage_rules`,
    `v`.`status` AS `status`,
    `v`.`created_by` AS `created_by`,
    `v`.`created_at` AS `created_at`,
    `v`.`updated_at` AS `updated_at`,
    `i`.`name` AS `institution_name`,
    `i`.`type` AS `institution_type`,
    `a`.`name` AS `creator_name`,
    COUNT(`uv`.`id`) AS `distributed_count`
FROM (
         (
             (`voucher` `v` LEFT JOIN `institution` `i` ON (`v`.`institution_id` = `i`.`id`))
                 LEFT JOIN `admin` `a` ON (`v`.`created_by` = `a`.`id`))
             LEFT JOIN `user_voucher` `uv` ON (`v`.`id` = `uv`.`voucher_id`)
         )
GROUP BY `v`.`id`;



-- 插入示例新闻文章数据
INSERT INTO `news_article` VALUES
    ('NEWS001', '传染病疫情居家隔离期间儿童青少年近视防控指南', '国家卫健委', 'https://www.nhc.gov.cn/wjw/pqt/202008/2f106ec0d6c145f48d8d0b9f6913e119.shtml', 'https://zs.kaipuyun.cn/obssearch/logo/pngf557b272c5a94c599c9abb66a4c59c13?=7897573992&amp;&amp;=XOrgjQr4jyo6D1%2BA1wpIFEcBfB8%3D', '儿童青少年近视防控是当前公共卫生的重点工作之一，需要家庭、学校、医疗机构共同努力...', '科普知识,政策法规', 156, 1, '2026-03-01 10:00:00', NOW(), NOW(), 0);

-- 插入通用优惠券（系统自动发放给新用户）
CREATE TABLE `gift` (
                        `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '礼包ID',
                        `gift_group_id` VARCHAR(20) NOT NULL COMMENT '礼包分组ID（对应预防组、控制组、干预组、治疗组）',
                        `service_name` VARCHAR(100) NULL DEFAULT NULL COMMENT '礼包类型',
                        `gift_name` VARCHAR(100) NULL DEFAULT NULL COMMENT '礼包名称',
                        `content` VARCHAR(500) NULL DEFAULT NULL COMMENT '具体内容',
                        `target_audience` VARCHAR(500) NULL DEFAULT NULL COMMENT '使用人群',
                        `value` VARCHAR(50) NULL DEFAULT NULL COMMENT '价值',
                        `status` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '状态（0-停用，1-启用）',
                        `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '生成时间',
                        `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                        PRIMARY KEY (`id`),
                        INDEX `idx_gift_group_id`(`gift_group_id`),
                        INDEX `idx_gift_status`(`status`)
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '公益礼包表';


-- 家长礼包关联表
CREATE TABLE `parent_gift` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `parent_id` VARCHAR(20) NOT NULL COMMENT '家长ID',
    `parent_phone` VARCHAR(20) NULL DEFAULT NULL COMMENT '家长电话（冗余字段）',
    `patient_id` VARCHAR(20) NULL DEFAULT NULL COMMENT '患者ID',
    `patient_name` VARCHAR(50) NULL DEFAULT NULL COMMENT '患者姓名',
    `gift_id` BIGINT NOT NULL COMMENT '礼包ID',
    `voucher_code` VARCHAR(20) NULL DEFAULT NULL COMMENT '券码',
    `status` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '状态（1-未领取，2-已领取，3-已使用，4-已失效）',
    `claim_time` DATETIME NULL DEFAULT NULL COMMENT '领取时间',
    `verify_location` VARCHAR(200) NULL DEFAULT NULL COMMENT '核销地点',
    `verify_time` DATETIME NULL DEFAULT NULL COMMENT '核销时间',
    `verifier` VARCHAR(100) NULL DEFAULT NULL COMMENT '核销人',
    `verify_institution_id` VARCHAR(20) NULL DEFAULT NULL COMMENT '核销医院ID',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_parent_gift_parent_id`(`parent_id`),
    INDEX `idx_parent_gift_patient_id`(`patient_id`),
    INDEX `idx_parent_gift_gift_id`(`gift_id`),
    INDEX `idx_parent_gift_voucher_code`(`voucher_code`),
    INDEX `idx_parent_gift_status`(`status`)
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci COMMENT = '家长礼包关联表';

-- 插入公益礼包数据
INSERT INTO `gift` (`gift_group_id`, `service_name`, `gift_name`, `content`, `target_audience`, `value`, `status`, `created_at`, `updated_at`) VALUES
-- 预防礼包
('2039660769313837056', '预防礼包', '配镜专项减免', '凭处方在指定眼镜店配镜，镜架五折优惠，镜片八折优惠', '学龄儿童（6-12岁）、初次发现假性近视或低度近视（-0.50D以内）的患者', '¥400-600', 1, NOW(), NOW()),
('2039660769313837056', '预防礼包', '视功能训练体验', '免费体验5次视功能康复训练（如翻转拍训练、聚散球、多媒体视觉训练系统），由视光师一对一指导', '学龄儿童（6-12岁）、初次发现假性近视或低度近视（-0.50D以内）的患者', '¥500', 1, NOW(), NOW()),
-- 干预礼包
('2039661068598398976', '干预礼包', '专家绿色通道', '预约指定三甲医院眼科专家号（免挂号费或特需挂号费减免），享受15分钟深度问诊', '近视度数增长过快（每年>75度）、中高度近视（-3.00D至-6.00D）或家庭经济困难的学生', '¥100-500', 1, NOW(), NOW()),
('2039661068598398976', '干预礼包', '功能性眼镜全额资助', '针对符合条件的贫困生，全额资助一副多点离焦/周边离焦功能性眼镜（限指定品牌型号）', '近视度数增长过快（每年>75度）、中高度近视（-3.00D至-6.00D）或家庭经济困难的学生', '¥1200-1800', 1, NOW(), NOW()),
('2039661068598398976', '干预礼包', '角膜塑形镜补贴', '若医生建议验配OK镜，基金会提供专项补贴3000元（需患者自付剩余部分及护理液费用）', '近视度数增长过快（每年>75度）、中高度近视（-3.00D至-6.00D）或家庭经济困难的学生', '¥3000', 1, NOW(), NOW()),
('2039661068598398976', '干预礼包', '3个月视训课程', '免费赠送3个月（每周1-2次）的双眼视功能训练课程，重点改善调节滞后和眼位异常', '近视度数增长过快（每年>75度）、中高度近视（-3.00D至-6.00D）或家庭经济困难的学生', '¥2400', 1, NOW(), NOW()),
-- 治疗礼包
('2039661138949459968', '治疗礼包', '术前20项精密检查', '全套屈光手术术前检查（角膜地形图、波前像差、眼压、角膜厚度等）全额免费', '年满18周岁、屈光度稳定、有参军/考公/升学需求，或因高度近视引发病理性改变需后巩膜加固术的患者', '¥800', 1, NOW(), NOW()),
('2039661138949459968', '治疗礼包', '指定专家手术费减免', '指定国内知名屈光手术专家主刀，手术费减免20%-30%（适用于全飞秒、半飞秒、ICL晶体植入）', '年满18周岁、屈光度稳定、有参军/考公/升学需求，或因高度近视引发病理性改变需后巩膜加固术的患者', '¥3000-6000', 1, NOW(), NOW()),
('2039661138949459968', '治疗礼包', '术后康复大礼包', '包含术后专用防护镜、人工泪液（3个月用量）、抗炎滴眼液及术后一周营养餐补', '年满18周岁、屈光度稳定、有参军/考公/升学需求，或因高度近视引发病理性改变需后巩膜加固术的患者', '¥500', 1, NOW(), NOW());

-- 插入家长礼包
INSERT INTO `parent_gift` (`parent_id`, `parent_phone`, `patient_id`, `patient_name` ,`gift_id`, `voucher_code`, `created_at`, `updated_at`) VALUES
('1', '13800138002', '1', '李小明', 1, '8fd52f77dde82d4ddb50', NOW(), NOW());

-- 修改用户表角色枚举，添加'area_admin'角色
ALTER TABLE user MODIFY role ENUM ('parent', 'doctor', 'admin', 'area_admin') NOT NULL COMMENT '用户角色';


-- 3. 删除 patient 表的 research_group 字段
ALTER TABLE `patient` DROP COLUMN `research_group`;

-- 4. 删除 vision_examination 表的 research_group 字段（解耦档案与研究分组）
ALTER TABLE `vision_examination` DROP COLUMN IF EXISTS `research_group`;
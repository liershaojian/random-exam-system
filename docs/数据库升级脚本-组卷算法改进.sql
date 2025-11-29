-- =====================================================
-- 组卷算法改进 - 数据库升级脚本
-- 版本：v2.0
-- 日期：2025-11-12
-- 说明：为题目和考试题库添加难度分层和智能组卷支持
-- =====================================================

-- 1. 为题目表添加难度和统计字段
ALTER TABLE `el_qu` 
ADD COLUMN `difficulty` INT DEFAULT 3 COMMENT '难度等级：1-简单 2-较易 3-中等 4-较难 5-困难' AFTER `level`,
ADD COLUMN `use_count` INT DEFAULT 0 COMMENT '使用次数统计' AFTER `difficulty`,
ADD COLUMN `correct_rate` DECIMAL(5,2) DEFAULT 0.00 COMMENT '正确率(0-100)' AFTER `use_count`;

-- 2. 为考试题库配置表添加组卷策略字段
ALTER TABLE `el_exam_repo`
ADD COLUMN `generation_strategy` INT DEFAULT 1 COMMENT '组卷策略：1-完全随机 2-难度均衡 3-智能组卷 4-低频优先' AFTER `judge_score`,
ADD COLUMN `difficulty_easy_rate` INT DEFAULT 30 COMMENT '简单题比例(0-100)' AFTER `generation_strategy`,
ADD COLUMN `difficulty_medium_rate` INT DEFAULT 50 COMMENT '中等题比例(0-100)' AFTER `difficulty_easy_rate`,
ADD COLUMN `difficulty_hard_rate` INT DEFAULT 20 COMMENT '困难题比例(0-100)' AFTER `difficulty_medium_rate`;

-- 3. 为现有题目初始化难度值（根据原有level字段）
UPDATE `el_qu` SET `difficulty` = 2 WHERE `level` = 1; -- 普通题 -> 较易
UPDATE `el_qu` SET `difficulty` = 4 WHERE `level` = 2; -- 较难题 -> 较难
UPDATE `el_qu` SET `difficulty` = 3 WHERE `level` IS NULL OR `level` = 0; -- 未设置 -> 中等

-- 4. 创建知识点表（可选，用于后续扩展）
CREATE TABLE IF NOT EXISTS `el_knowledge_point` (
  `id` VARCHAR(19) NOT NULL COMMENT '知识点ID',
  `name` VARCHAR(100) NOT NULL COMMENT '知识点名称',
  `parent_id` VARCHAR(19) DEFAULT NULL COMMENT '父知识点ID',
  `repo_id` VARCHAR(19) NOT NULL COMMENT '所属题库ID',
  `level` INT DEFAULT 1 COMMENT '层级：1-一级 2-二级 3-三级',
  `weight` INT DEFAULT 1 COMMENT '权重(1-5)',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '知识点描述',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_repo_id` (`repo_id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识点表';

-- 5. 创建题目-知识点关联表（可选，用于后续扩展）
CREATE TABLE IF NOT EXISTS `el_question_knowledge` (
  `id` VARCHAR(19) NOT NULL COMMENT '主键ID',
  `qu_id` VARCHAR(19) NOT NULL COMMENT '题目ID',
  `knowledge_id` VARCHAR(19) NOT NULL COMMENT '知识点ID',
  `weight` DECIMAL(3,2) DEFAULT 1.00 COMMENT '权重(0.01-1.00)',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_qu_knowledge` (`qu_id`, `knowledge_id`),
  KEY `idx_qu_id` (`qu_id`),
  KEY `idx_knowledge_id` (`knowledge_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题目知识点关联表';

-- 6. 创建组卷历史记录表（可选，用于分析组卷效果）
CREATE TABLE IF NOT EXISTS `el_paper_generation_log` (
  `id` VARCHAR(19) NOT NULL COMMENT '主键ID',
  `exam_id` VARCHAR(19) NOT NULL COMMENT '考试ID',
  `paper_id` VARCHAR(19) NOT NULL COMMENT '试卷ID',
  `strategy` INT DEFAULT 1 COMMENT '使用的组卷策略',
  `question_count` INT DEFAULT 0 COMMENT '题目总数',
  `difficulty_distribution` VARCHAR(200) DEFAULT NULL COMMENT '难度分布JSON',
  `generation_time` BIGINT DEFAULT 0 COMMENT '生成耗时(毫秒)',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_exam_id` (`exam_id`),
  KEY `idx_paper_id` (`paper_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='组卷历史记录表';

-- 7. 添加索引优化查询性能
ALTER TABLE `el_qu` ADD INDEX `idx_difficulty` (`difficulty`);
ALTER TABLE `el_qu` ADD INDEX `idx_use_count` (`use_count`);
ALTER TABLE `el_qu` ADD INDEX `idx_qu_type_difficulty` (`qu_type`, `difficulty`);

-- =====================================================
-- 升级完成
-- =====================================================
-- 新增功能：
-- 1. 题目难度分层（1-5级）
-- 2. 题目使用统计
-- 3. 四种组卷策略：随机、难度均衡、智能组卷、低频优先
-- 4. 灵活配置难度分布比例
-- 5. 知识点管理（预留扩展）
-- 6. 组卷效果分析（预留扩展）
-- =====================================================

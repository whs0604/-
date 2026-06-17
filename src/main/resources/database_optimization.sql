-- ================================================
-- 图书馆管理系统 - 数据库优化脚本
-- 更新内容：
-- 1. 图书表新增字段（分类、浏览次数、借阅次数、评分、AI摘要）
-- 2. 新增推荐记录表（记录推荐效果）
-- ================================================

-- ================================================
-- 1. 修改图书表，添加新字段
-- ================================================
ALTER TABLE `book` 
ADD COLUMN `category` VARCHAR(50) DEFAULT NULL COMMENT '图书分类' AFTER `status`,
ADD COLUMN `view_count` INT DEFAULT 0 COMMENT '浏览次数' AFTER `category`,
ADD COLUMN `borrow_count` INT DEFAULT 0 COMMENT '借阅次数' AFTER `view_count`,
ADD COLUMN `rating` DECIMAL(3,2) DEFAULT 0.00 COMMENT '平均评分' AFTER `borrow_count`,
ADD COLUMN `summary` TEXT COMMENT 'AI生成内容摘要' AFTER `rating`;

-- ================================================
-- 2. 创建推荐记录表
-- ================================================
DROP TABLE IF EXISTS `recommendation_log`;
CREATE TABLE `recommendation_log` (
    `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `reader_id` INT NOT NULL COMMENT '读者ID',
    `book_id` INT NOT NULL COMMENT '图书ID',
    `recommend_type` ENUM('history', 'hot', 'new', 'scenario', 'similar') NOT NULL COMMENT '推荐类型',
    `score` DECIMAL(3,2) DEFAULT 0.00 COMMENT '推荐匹配度评分(0-1)',
    `reason` VARCHAR(500) DEFAULT NULL COMMENT 'AI生成的推荐理由',
    `click_count` INT DEFAULT 0 COMMENT '点击次数',
    `borrow_count` INT DEFAULT 0 COMMENT '通过推荐借阅次数',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '推荐时间',
    `update_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_reader_id` (`reader_id`),
    INDEX `idx_book_id` (`book_id`),
    INDEX `idx_recommend_type` (`recommend_type`),
    INDEX `idx_create_time` (`create_time`),
    FOREIGN KEY (`reader_id`) REFERENCES `reader`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`book_id`) REFERENCES `book`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='推荐记录表';

-- ================================================
-- 3. 更新图书分类数据
-- ================================================
UPDATE `book` SET `category` = '编程语言' WHERE `title` LIKE '%Java%' OR `title` LIKE '%Python%' OR `title` LIKE '%C语言%';
UPDATE `book` SET `category` = '数据库' WHERE `title` LIKE '%数据库%' OR `title` LIKE '%SQL%' OR `title` LIKE '%MySQL%';
UPDATE `book` SET `category` = '算法' WHERE `title` LIKE '%算法%' OR `title` LIKE '%数据结构%';
UPDATE `book` SET `category` = 'Web开发' WHERE `title` LIKE '%HTML%' OR `title` LIKE '%CSS%' OR `title` LIKE '%JavaScript%' OR `title` LIKE '%Servlet%';
UPDATE `book` SET `category` = '人工智能' WHERE `title` LIKE '%机器学习%' OR `title` LIKE '%深度学习%' OR `title` LIKE '%AI%';
UPDATE `book` SET `category` = '计算机基础' WHERE `category` IS NULL;

-- ================================================
-- 4. 初始化热门图书数据（根据初始借阅记录）
-- ================================================
UPDATE `book` b 
SET `borrow_count` = (
    SELECT COUNT(*) FROM `borrow_record` br 
    WHERE br.`book_id` = b.`id` AND br.`status` = 'returned'
)
WHERE EXISTS (
    SELECT 1 FROM `borrow_record` br2 
    WHERE br2.`book_id` = b.`id`
);

-- ================================================
-- 5. 创建热门图书视图
-- ================================================
DROP VIEW IF EXISTS `v_hot_books`;
CREATE VIEW `v_hot_books` AS
SELECT b.*, 
       COALESCE(b.`borrow_count`, 0) + COALESCE(b.`view_count`, 0) AS `popularity_score`
FROM `book` b
WHERE b.`status` = 'available'
ORDER BY `popularity_score` DESC, b.`create_time` DESC;

-- ================================================
-- 6. 创建新书推荐视图（最近30天）
-- ================================================
DROP VIEW IF EXISTS `v_new_books`;
CREATE VIEW `v_new_books` AS
SELECT b.*
FROM `book` b
WHERE b.`status` = 'available'
  AND b.`create_time` >= DATE_SUB(NOW(), INTERVAL 30 DAY)
ORDER BY b.`create_time` DESC;

-- ================================================
-- 7. 创建读者兴趣分析视图
-- ================================================
DROP VIEW IF EXISTS `v_reader_interests`;
CREATE VIEW `v_reader_interests` AS
SELECT 
    r.`id` AS `reader_id`,
    b.`category`,
    COUNT(*) AS `borrow_count`,
    ROW_NUMBER() OVER (PARTITION BY r.`id` ORDER BY COUNT(*) DESC) AS `rank`
FROM `reader` r
JOIN `borrow_record` br ON r.`id` = br.`reader_id`
JOIN `book` b ON br.`book_id` = b.`id`
WHERE br.`status` = 'returned'
GROUP BY r.`id`, b.`category`;

-- ================================================
-- 8. 初始化推荐记录（基于历史借阅）
-- ================================================
INSERT INTO `recommendation_log` (`reader_id`, `book_id`, `recommend_type`, `score`, `reason`)
SELECT 
    br.`reader_id`,
    b.`id`,
    'history',
    0.80,
    '基于您历史借阅记录推荐'
FROM `borrow_record` br
JOIN `book` b ON br.`book_id` = b.`id`
WHERE br.`status` = 'returned'
LIMIT 100;

-- ================================================
-- 9. 创建索引优化查询性能
-- ================================================
ALTER TABLE `book` ADD INDEX `idx_category` (`category`);
ALTER TABLE `book` ADD INDEX `idx_borrow_count` (`borrow_count`);
ALTER TABLE `book` ADD INDEX `idx_create_time` (`create_time`);

-- ================================================
-- 10. 验证更新
-- ================================================
SELECT '图书表新增字段验证' AS '检查项';
DESC `book`;

SELECT '推荐记录表创建验证' AS '检查项';
DESC `recommendation_log`;

SELECT '图书分类更新验证' AS '检查项';
SELECT `category`, COUNT(*) AS `count` FROM `book` GROUP BY `category`;

SELECT '热门图书TOP10' AS '检查项';
SELECT `id`, `title`, `author`, `category`, `borrow_count`, `view_count` 
FROM `book` 
ORDER BY `borrow_count` DESC, `view_count` DESC 
LIMIT 10;

-- ================================================
-- 完成提示
-- ================================================
SELECT '数据库优化脚本执行完成！' AS '提示';

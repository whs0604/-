-- ================================================
-- 图书馆管理系统 - 读者端功能增强数据库脚本
-- 更新内容：
-- 1. 修改借阅记录表（添加预期归还时间、续借次数）
-- 2. 新增图书评论表
-- 3. 新增消息通知表
-- 4. 新增图书预约表
-- 5. 新增图书收藏表
-- 6. 新增图书浏览记录表（用于推荐分析）
-- ================================================

-- ================================================
-- 1. 修改借阅记录表，新增预期归还时间和续借次数字段
-- ================================================
ALTER TABLE `borrow_record` 
ADD COLUMN `expected_return_time` TIMESTAMP NULL COMMENT '预期归还时间' AFTER `borrow_time`,
ADD COLUMN `renew_count` INT DEFAULT 0 COMMENT '续借次数' AFTER `status`;

-- 为现有借阅记录设置预期归还时间（借阅后30天）
UPDATE `borrow_record` 
SET `expected_return_time` = DATE_ADD(`borrow_time`, INTERVAL 30 DAY) 
WHERE `expected_return_time` IS NULL;

-- ================================================
-- 2. 新增图书评论表
-- ================================================
DROP TABLE IF EXISTS `book_review`;
CREATE TABLE `book_review` (
    `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `reader_id` INT NOT NULL COMMENT '读者ID',
    `book_id` INT NOT NULL COMMENT '图书ID',
    `rating` INT NOT NULL DEFAULT 5 COMMENT '评分(1-5)',
    `comment` VARCHAR(1000) DEFAULT NULL COMMENT '评论内容',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_reader_id` (`reader_id`),
    INDEX `idx_book_id` (`book_id`),
    INDEX `idx_create_time` (`create_time`),
    FOREIGN KEY (`reader_id`) REFERENCES `reader`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`book_id`) REFERENCES `book`(`id`) ON DELETE CASCADE,
    UNIQUE KEY `uk_reader_book` (`reader_id`, `book_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='图书评论表';

-- ================================================
-- 3. 新增消息通知表
-- ================================================
DROP TABLE IF EXISTS `notification`;
CREATE TABLE `notification` (
    `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `reader_id` INT NOT NULL COMMENT '读者ID',
    `type` ENUM('borrow_success', 'return_success', 'overdue_warning', 'overdue', 'reservation_ready', 'system') NOT NULL COMMENT '通知类型',
    `title` VARCHAR(200) NOT NULL COMMENT '通知标题',
    `content` VARCHAR(1000) DEFAULT NULL COMMENT '通知内容',
    `book_id` INT DEFAULT NULL COMMENT '关联图书ID',
    `is_read` TINYINT(1) DEFAULT 0 COMMENT '是否已读(0未读,1已读)',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_reader_id` (`reader_id`),
    INDEX `idx_reader_read` (`reader_id`, `is_read`),
    INDEX `idx_create_time` (`create_time`),
    FOREIGN KEY (`reader_id`) REFERENCES `reader`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`book_id`) REFERENCES `book`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='消息通知表';

-- ================================================
-- 4. 新增图书预约表
-- ================================================
DROP TABLE IF EXISTS `reservation`;
CREATE TABLE `reservation` (
    `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `reader_id` INT NOT NULL COMMENT '读者ID',
    `book_id` INT NOT NULL COMMENT '图书ID',
    `status` ENUM('waiting', 'ready', 'completed', 'cancelled') DEFAULT 'waiting' COMMENT '预约状态(waiting等待中,ready可借阅,completed已完成,cancelled已取消)',
    `request_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '预约时间',
    `ready_time` TIMESTAMP NULL COMMENT '可借阅时间',
    `complete_time` TIMESTAMP NULL COMMENT '完成时间',
    INDEX `idx_reader_id` (`reader_id`),
    INDEX `idx_book_id` (`book_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_request_time` (`request_time`),
    FOREIGN KEY (`reader_id`) REFERENCES `reader`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`book_id`) REFERENCES `book`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='图书预约表';

-- ================================================
-- 5. 新增图书收藏表
-- ================================================
DROP TABLE IF EXISTS `favorite`;
CREATE TABLE `favorite` (
    `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `reader_id` INT NOT NULL COMMENT '读者ID',
    `book_id` INT NOT NULL COMMENT '图书ID',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    INDEX `idx_reader_id` (`reader_id`),
    INDEX `idx_book_id` (`book_id`),
    INDEX `idx_create_time` (`create_time`),
    FOREIGN KEY (`reader_id`) REFERENCES `reader`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`book_id`) REFERENCES `book`(`id`) ON DELETE CASCADE,
    UNIQUE KEY `uk_reader_book` (`reader_id`, `book_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='图书收藏表';

-- ================================================
-- 6. 新增图书浏览记录表
-- ================================================
DROP TABLE IF EXISTS `book_view_log`;
CREATE TABLE `book_view_log` (
    `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `reader_id` INT DEFAULT NULL COMMENT '读者ID(未登录可为空)',
    `book_id` INT NOT NULL COMMENT '图书ID',
    `view_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '浏览时间',
    INDEX `idx_reader_id` (`reader_id`),
    INDEX `idx_book_id` (`book_id`),
    INDEX `idx_view_time` (`view_time`),
    FOREIGN KEY (`reader_id`) REFERENCES `reader`(`id`) ON DELETE SET NULL,
    FOREIGN KEY (`book_id`) REFERENCES `book`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='图书浏览记录表';

-- ================================================
-- 7. 添加索引优化查询性能
-- ================================================
ALTER TABLE `borrow_record` ADD INDEX `idx_expected_return_time` (`expected_return_time`);

-- ================================================
-- 8. 验证表结构
-- ================================================
SELECT '借阅记录表验证' AS '检查项';
DESC `borrow_record`;

SELECT '图书评论表验证' AS '检查项';
DESC `book_review`;

SELECT '消息通知表验证' AS '检查项';
DESC `notification`;

SELECT '图书预约表验证' AS '检查项';
DESC `reservation`;

SELECT '图书收藏表验证' AS '检查项';
DESC `favorite`;

SELECT '图书浏览记录表验证' AS '检查项';
DESC `book_view_log`;

-- ================================================
-- 完成提示
-- ================================================
SELECT '读者端功能增强数据库脚本执行完成！' AS '提示';

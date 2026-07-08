-- RabbitMQ + Spring AI assistant database additions for MySQL.
-- Run this against the existing sky_take_out database.

CREATE TABLE IF NOT EXISTS SPRING_AI_CHAT_MEMORY (
    conversation_id VARCHAR(128) NOT NULL COMMENT 'Spring AI conversation id',
    content TEXT NOT NULL COMMENT 'Message content',
    type ENUM('USER', 'ASSISTANT', 'SYSTEM', 'TOOL') NOT NULL COMMENT 'Message type',
    `timestamp` TIMESTAMP NOT NULL COMMENT 'Message time',
    INDEX SPRING_AI_CHAT_MEMORY_CONVERSATION_ID_TIMESTAMP_IDX (conversation_id, `timestamp`)
) COMMENT='Spring AI JDBC chat memory';

CREATE TABLE IF NOT EXISTS ai_chat_log (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    user_id BIGINT NULL COMMENT 'User id from JWT',
    conversation_id VARCHAR(64) NOT NULL COMMENT 'AI conversation id',
    question TEXT NOT NULL COMMENT 'User question',
    answer MEDIUMTEXT NULL COMMENT 'Assistant answer',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1 success, 0 failed',
    error_message VARCHAR(500) NULL COMMENT 'Failure reason',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    PRIMARY KEY (id),
    INDEX idx_ai_chat_log_user_time (user_id, create_time),
    INDEX idx_ai_chat_log_conversation (conversation_id)
) COMMENT='AI assistant chat log';

CREATE TABLE IF NOT EXISTS ai_knowledge_document (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    title VARCHAR(100) NOT NULL COMMENT 'Knowledge title',
    category VARCHAR(64) NULL COMMENT 'Knowledge category',
    question VARCHAR(500) NULL COMMENT 'Common user questions for retrieval',
    content MEDIUMTEXT NOT NULL COMMENT 'Knowledge body',
    source_type VARCHAR(32) NOT NULL DEFAULT 'manual' COMMENT 'manual, file, seed',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '0 disabled, 1 enabled',
    vector_status TINYINT NOT NULL DEFAULT 0 COMMENT '0 not synced, 1 synced, 2 failed',
    remark VARCHAR(500) NULL COMMENT 'Sync remark or failure reason',
    create_user BIGINT NULL COMMENT 'Create user',
    update_user BIGINT NULL COMMENT 'Update user',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    PRIMARY KEY (id),
    UNIQUE KEY uk_ai_knowledge_document_title (title),
    INDEX idx_ai_knowledge_document_status_category (status, category),
    INDEX idx_ai_knowledge_document_update_time (update_time)
) COMMENT='AI knowledge documents persisted in MySQL';

INSERT IGNORE INTO ai_knowledge_document
(title, category, question, content, source_type, status, vector_status)
VALUES
('欢迎与身份话术', '客服话术', '你好；您好；有人吗；在吗；你是谁',
 '您好呀，我是平台的智能客服小助手，可以帮您推荐菜品、查询点餐规则、说明配送和订单问题。您可以告诉我人数、口味和预算，我来帮您搭配。', 'seed', 1, 0),
('不知道吃什么引导', '点餐推荐', '不知道吃什么；随便推荐；今天吃什么；帮我搭配一下；有什么推荐',
 '先询问用户用餐人数、预算和口味偏好，再结合菜单工具查询真实在售菜品或套餐，最后给出搭配建议。', 'seed', 1, 0),
('预算推荐话术', '点餐推荐', '预算五十；50元以内；便宜一点；性价比高；不要太贵',
 '优先按用户预算推荐高性价比菜品或套餐，但不要承诺不存在的优惠。最终价格和在售状态以工具查询结果为准。', 'seed', 1, 0),
('配送说明话术', '配送', '多久送到；配送时间；什么时候到；配送费；能不能快点送',
 '配送时间会受门店出餐、骑手距离和高峰期影响。用户下单后可在订单页查看状态；如等待较久，可使用催单功能提醒商家。', 'seed', 1, 0),
('取消退款话术', '售后', '取消订单；退款；不想要了；能退吗；下错单了',
 '如果订单还未制作或未配送，通常可以尝试取消；如果商家已接单或已出餐，可能需要商家确认。具体以订单页可操作状态为准。', 'seed', 1, 0);

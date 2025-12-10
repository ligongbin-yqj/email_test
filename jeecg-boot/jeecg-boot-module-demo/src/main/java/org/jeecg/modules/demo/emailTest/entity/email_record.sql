-- 邮件记录表
CREATE TABLE IF NOT EXISTS `email_record` (
  `id` VARCHAR(36) NOT NULL COMMENT '主键ID',
  `message_id` VARCHAR(255) NOT NULL COMMENT '邮件Message-ID',
  `parent_message_id` VARCHAR(255) DEFAULT NULL COMMENT '父邮件Message-ID（回复邮件的原始邮件ID）',
  `email_type` TINYINT NOT NULL DEFAULT 1 COMMENT '邮件类型：1-发送的邮件，2-接收的回复',
  `from_address` VARCHAR(255) NOT NULL COMMENT '发件人地址',
  `to_address` VARCHAR(255) NOT NULL COMMENT '收件人地址',
  `subject` VARCHAR(500) DEFAULT NULL COMMENT '邮件主题',
  `content` TEXT COMMENT '邮件内容',
  `sent_time` DATETIME DEFAULT NULL COMMENT '发送时间',
  `received_time` DATETIME DEFAULT NULL COMMENT '接收时间',
  `in_reply_to` VARCHAR(255) DEFAULT NULL COMMENT 'In-Reply-To头',
  `references` TEXT DEFAULT NULL COMMENT 'References头（邮件链）',
  `has_reply` TINYINT DEFAULT 0 COMMENT '是否有回复：0-无，1-有',
  `email_config_id` VARCHAR(255) DEFAULT NULL COMMENT '邮件配置标识（用于区分不同邮箱账号）',
  `create_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` VARCHAR(50) DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_message_id` (`message_id`),
  KEY `idx_parent_message_id` (`parent_message_id`),
  KEY `idx_email_type` (`email_type`),
  KEY `idx_sent_time` (`sent_time`),
  KEY `idx_received_time` (`received_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='邮件记录表';


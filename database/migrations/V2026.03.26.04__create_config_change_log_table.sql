-- 配置变更日志表
CREATE TABLE IF NOT EXISTS sys_config_change_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    module VARCHAR(64) NOT NULL COMMENT '模块类型（dictionary/guideline/chronic-disease等）',
    entity_type VARCHAR(64) NOT NULL COMMENT '实体类型',
    entity_id VARCHAR(128) COMMENT '实体ID或编码',
    action VARCHAR(32) NOT NULL COMMENT '操作类型（CREATE/UPDATE/DELETE/PUBLISH/IMPORT/EXPORT）',
    old_value TEXT COMMENT '变更前值（JSON）',
    new_value TEXT COMMENT '变更后值（JSON）',
    change_summary VARCHAR(512) COMMENT '变更摘要',
    operator_id BIGINT COMMENT '操作人ID',
    operator_name VARCHAR(64) COMMENT '操作人名称',
    ip_address VARCHAR(64) COMMENT 'IP地址',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_log_module (module),
    INDEX idx_log_entity (entity_type, entity_id),
    INDEX idx_log_operator (operator_id),
    INDEX idx_log_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配置变更日志表';

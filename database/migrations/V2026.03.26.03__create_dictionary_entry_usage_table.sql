-- 字典条目使用记录表
CREATE TABLE IF NOT EXISTS sys_dictionary_entry_usage (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dictionary_code VARCHAR(64) NOT NULL COMMENT '字典编码',
    entry_code VARCHAR(64) NOT NULL COMMENT '条目编码',
    reference_type VARCHAR(64) NOT NULL COMMENT '引用类型',
    reference_id BIGINT NOT NULL COMMENT '引用ID',
    reference_name VARCHAR(256) COMMENT '引用名称',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_usage_entry_code (entry_code),
    INDEX idx_usage_dictionary_code (dictionary_code),
    INDEX idx_usage_ref (reference_type, reference_id),
    INDEX idx_usage_dict_entry (dictionary_code, entry_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典条目使用记录表';

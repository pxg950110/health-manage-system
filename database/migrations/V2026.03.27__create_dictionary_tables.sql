-- =====================================================
-- 统一配置中心 - 数据字典管理表
-- Version: 2026.03.27
-- Description: 创建字典主表、字典条目表、字典版本表
-- =====================================================

-- 字典主表
CREATE TABLE IF NOT EXISTS sys_dictionary (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    code VARCHAR(64) NOT NULL COMMENT '字典代码',
    name VARCHAR(128) NOT NULL COMMENT '字典名称',
    type VARCHAR(32) NOT NULL COMMENT '类型：STANDARD/BUSINESS/DISEASE/CUSTOM',
    description TEXT COMMENT '描述',
    parent_code VARCHAR(64) COMMENT '父字典代码（继承用）',
    tenant_id BIGINT COMMENT '租户ID',
    status VARCHAR(16) DEFAULT 'DRAFT' COMMENT '状态：DRAFT/PUBLISHED/DEPRECATED',
    current_version VARCHAR(32) COMMENT '当前版本',
    settings JSON COMMENT '配置项',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by VARCHAR(64) COMMENT '创建人',
    updated_by VARCHAR(64) COMMENT '更新人',
    UNIQUE KEY uk_dict_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='数据字典主表';

-- 字典条目表
CREATE TABLE IF NOT EXISTS sys_dictionary_entry (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    dictionary_code VARCHAR(64) NOT NULL COMMENT '所属字典代码',
    code VARCHAR(128) NOT NULL COMMENT '条目代码',
    name VARCHAR(256) NOT NULL COMMENT '条目名称',
    parent_code VARCHAR(128) COMMENT '父条目代码（树形结构）',
    sort_order INT DEFAULT 0 COMMENT '排序',
    is_enabled BOOLEAN DEFAULT TRUE COMMENT '是否启用',
    is_standard BOOLEAN DEFAULT FALSE COMMENT '是否标准条目（不可修改）',
    attributes JSON COMMENT '扩展属性',
    version VARCHAR(32) NOT NULL COMMENT '所属版本',
    tenant_id BIGINT COMMENT '租户ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_dict_code_version (dictionary_code, code, version),
    INDEX idx_dictionary_code (dictionary_code),
    INDEX idx_version (version),
    INDEX idx_parent_code (parent_code),
    INDEX idx_tenant_id (tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='字典条目表';

-- 字典版本表
CREATE TABLE IF NOT EXISTS sys_dictionary_version (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    dictionary_code VARCHAR(64) NOT NULL COMMENT '字典代码',
    version VARCHAR(32) NOT NULL COMMENT '版本号',
    status VARCHAR(16) DEFAULT 'DRAFT' COMMENT '状态：DRAFT/PUBLISHED/DEPRECATED',
    change_log TEXT COMMENT '变更说明',
    snapshot_url VARCHAR(512) COMMENT '快照文件路径',
    checksum VARCHAR(64) COMMENT '数据校验',
    entry_count INT COMMENT '条目数量',
    published_at TIMESTAMP NULL COMMENT '发布时间',
    published_by VARCHAR(64) COMMENT '发布人',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_dict_version (dictionary_code, version),
    INDEX idx_dictionary_code (dictionary_code),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='字典版本表';

-- 创建索引以优化查询性能
CREATE INDEX idx_dict_type ON sys_dictionary(type);
CREATE INDEX idx_dict_status ON sys_dictionary(status);
CREATE INDEX idx_dict_tenant ON sys_dictionary(tenant_id);
CREATE INDEX idx_entry_enabled ON sys_dictionary_entry(is_enabled);

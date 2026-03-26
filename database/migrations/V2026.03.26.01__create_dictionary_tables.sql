-- ============================================================
-- 数据字典管理系统 - 数据库迁移脚本
-- 版本: V2026.03.26.01
-- 描述: 创建数据字典相关的核心表结构
-- 作者: System
-- 创建时间: 2026-03-26
-- ============================================================

-- ------------------------------------------------------------
-- 1. 字典主表
-- 用途: 存储字典的基本信息，支持多租户、版本管理、继承机制
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS sys_dictionary (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    code VARCHAR(64) NOT NULL COMMENT '字典代码，全局唯一标识',
    name VARCHAR(128) NOT NULL COMMENT '字典名称，用于显示',
    type VARCHAR(32) NOT NULL COMMENT '字典类型：STANDARD-标准字典/BUSINESS-业务字典/DISEASE-疾病字典/CUSTOM-自定义字典',
    description TEXT COMMENT '字典详细描述',
    parent_code VARCHAR(64) COMMENT '父字典代码，用于字典继承',
    tenant_id BIGINT COMMENT '租户ID，为空表示系统级字典',
    status VARCHAR(16) DEFAULT 'DRAFT' COMMENT '状态：DRAFT-草稿/PUBLISHED-已发布/DEPRECATED-已废弃',
    current_version VARCHAR(32) COMMENT '当前生效版本号',
    settings JSON COMMENT '配置项，存储字典级别的自定义配置',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by VARCHAR(64) COMMENT '创建人',
    updated_by VARCHAR(64) COMMENT '更新人',
    UNIQUE KEY uk_code_tenant (code, tenant_id),
    INDEX idx_type (type),
    INDEX idx_status (status),
    INDEX idx_tenant_id (tenant_id),
    INDEX idx_parent_code (parent_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='字典主表';

-- ------------------------------------------------------------
-- 2. 字典条目表
-- 用途: 存储字典的具体条目，支持树形结构、版本控制
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS sys_dictionary_entry (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    dictionary_code VARCHAR(64) NOT NULL COMMENT '所属字典代码',
    code VARCHAR(128) NOT NULL COMMENT '条目代码，字典内唯一',
    name VARCHAR(256) NOT NULL COMMENT '条目名称，用于显示',
    parent_code VARCHAR(128) COMMENT '父条目代码，用于构建树形结构',
    sort_order INT DEFAULT 0 COMMENT '排序序号，数值越小越靠前',
    is_enabled BOOLEAN DEFAULT TRUE COMMENT '是否启用',
    is_standard BOOLEAN DEFAULT FALSE COMMENT '是否标准条目，标准条目不可修改',
    attributes JSON COMMENT '扩展属性，存储条目级别的自定义属性',
    version VARCHAR(32) NOT NULL COMMENT '所属版本号',
    tenant_id BIGINT COMMENT '租户ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_dict_version (dictionary_code, version),
    INDEX idx_parent_code (parent_code),
    INDEX idx_code (code),
    INDEX idx_enabled (is_enabled),
    INDEX idx_tenant_id (tenant_id),
    UNIQUE KEY uk_dict_code_version (dictionary_code, code, version, tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='字典条目表';

-- ------------------------------------------------------------
-- 3. 字典版本表
-- 用途: 管理字典的版本历史，支持版本回溯和审计
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS sys_dictionary_version (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    dictionary_code VARCHAR(64) NOT NULL COMMENT '字典代码',
    version VARCHAR(32) NOT NULL COMMENT '版本号，遵循语义化版本规范',
    status VARCHAR(16) DEFAULT 'DRAFT' COMMENT '状态：DRAFT-草稿/PUBLISHED-已发布/DEPRECATED-已废弃',
    change_log TEXT COMMENT '变更说明，记录本次版本的主要变更内容',
    snapshot_url VARCHAR(512) COMMENT '快照文件路径，存储版本快照的文件地址',
    checksum VARCHAR(64) COMMENT '数据校验值，用于数据完整性验证',
    entry_count INT COMMENT '条目数量，记录该版本包含的条目总数',
    published_at TIMESTAMP NULL COMMENT '发布时间',
    published_by VARCHAR(64) COMMENT '发布人',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_dict_version (dictionary_code, version),
    INDEX idx_status (status),
    INDEX idx_published_at (published_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='字典版本表';

-- ------------------------------------------------------------
-- 4. 字典变更历史表
-- 用途: 记录字典的所有变更操作，用于审计和追溯
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS sys_dictionary_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    dictionary_code VARCHAR(64) NOT NULL COMMENT '字典代码',
    version VARCHAR(32) COMMENT '涉及的版本号',
    action VARCHAR(32) NOT NULL COMMENT '操作类型：CREATE/UPDATE/PUBLISH/DEPRECATE/DELETE',
    entry_code VARCHAR(128) COMMENT '涉及的条目代码',
    old_value JSON COMMENT '变更前的值',
    new_value JSON COMMENT '变更后的值',
    operator VARCHAR(64) COMMENT '操作人',
    operated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    tenant_id BIGINT COMMENT '租户ID',
    INDEX idx_dict_code (dictionary_code),
    INDEX idx_version (version),
    INDEX idx_action (action),
    INDEX idx_operated_at (operated_at),
    INDEX idx_tenant_id (tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='字典变更历史表';

-- ------------------------------------------------------------
-- 5. 字典引用关系表
-- 用途: 记录字典之间的引用关系，用于依赖分析
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS sys_dictionary_reference (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    source_dict_code VARCHAR(64) NOT NULL COMMENT '源字典代码',
    source_entry_code VARCHAR(128) COMMENT '源条目代码',
    target_dict_code VARCHAR(64) NOT NULL COMMENT '目标字典代码',
    target_entry_code VARCHAR(128) NOT NULL COMMENT '目标条目代码',
    reference_type VARCHAR(32) NOT NULL COMMENT '引用类型：PARENT-继承/MAP-映射/EXTEND-扩展',
    tenant_id BIGINT COMMENT '租户ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_reference (source_dict_code, source_entry_code, target_dict_code, target_entry_code),
    INDEX idx_source_dict (source_dict_code),
    INDEX idx_target_dict (target_dict_code),
    INDEX idx_tenant_id (tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='字典引用关系表';

-- ------------------------------------------------------------
-- 初始化数据：插入系统级字典类型
-- ------------------------------------------------------------
-- 注意：以下为示例数据，实际使用时根据业务需求调整

-- 插入标准字典示例（性别字典）
-- INSERT INTO sys_dictionary (code, name, type, description, status, current_version, created_by)
-- VALUES ('GENDER', '性别字典', 'STANDARD', '国际标准性别代码', 'PUBLISHED', '1.0.0', 'system');

-- 插入业务字典示例（婚姻状况字典）
-- INSERT INTO sys_dictionary (code, name, type, description, status, current_version, created_by)
-- VALUES ('MARITAL_STATUS', '婚姻状况', 'BUSINESS', '婚姻状况分类', 'PUBLISHED', '1.0.0', 'system');

-- ============================================================
-- 迁移脚本结束
-- ============================================================

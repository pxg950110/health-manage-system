-- =====================================================
-- 统一配置中心 - 数据字典管理表 (PostgreSQL简化版本)
-- Version: 2026.03.29.02
-- Description: 创建字典主表、字典条目表、字典版本表
-- =====================================================

-- 1. 字典主表
DROP TABLE IF EXISTS sys_dictionary CASCADE;
CREATE TABLE sys_dictionary (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(64) NOT NULL UNIQUE,
    name VARCHAR(128) NOT NULL,
    type VARCHAR(32) NOT NULL,
    description TEXT,
    parent_code VARCHAR(64),
    tenant_id BIGINT,
    status VARCHAR(16) DEFAULT 'DRAFT',
    current_version VARCHAR(32),
    settings JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(64),
    updated_by VARCHAR(64)
);

CREATE INDEX idx_dict_type ON sys_dictionary(type);
CREATE INDEX idx_dict_status ON sys_dictionary(status);
CREATE INDEX idx_dict_tenant ON sys_dictionary(tenant_id);

COMMENT ON TABLE sys_dictionary IS '数据字典主表';
COMMENT ON COLUMN sys_dictionary.code IS '字典代码';

-- 2. 字典条目表
DROP TABLE IF EXISTS sys_dictionary_entry CASCADE;
CREATE TABLE sys_dictionary_entry (
    id BIGSERIAL PRIMARY KEY,
    dictionary_code VARCHAR(64) NOT NULL,
    code VARCHAR(128) NOT NULL,
    name VARCHAR(256) NOT NULL,
    parent_code VARCHAR(128),
    sort_order INT DEFAULT 0,
    is_enabled BOOLEAN DEFAULT TRUE,
    is_standard BOOLEAN DEFAULT FALSE,
    attributes JSONB,
    version VARCHAR(32) NOT NULL,
    tenant_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (dictionary_code, code, version)
);

CREATE INDEX idx_entry_dict_version ON sys_dictionary_entry(dictionary_code, version);
CREATE INDEX idx_entry_parent ON sys_dictionary_entry(parent_code);
CREATE INDEX idx_entry_code ON sys_dictionary_entry(code);

COMMENT ON TABLE sys_dictionary_entry IS '字典条目表';

-- 3. 字典版本表
DROP TABLE IF EXISTS sys_dictionary_version CASCADE;
CREATE TABLE sys_dictionary_version (
    id BIGSERIAL PRIMARY KEY,
    dictionary_code VARCHAR(64) NOT NULL,
    version VARCHAR(32) NOT NULL,
    status VARCHAR(16) DEFAULT 'DRAFT',
    change_log TEXT,
    snapshot_url VARCHAR(512),
    checksum VARCHAR(64),
    entry_count INT,
    published_at TIMESTAMP,
    published_by VARCHAR(64),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (dictionary_code, version)
);

CREATE INDEX idx_version_dict ON sys_dictionary_version(dictionary_code);
CREATE INDEX idx_version_status ON sys_dictionary_version(status);

COMMENT ON TABLE sys_dictionary_version IS '字典版本表';

-- 4. 创建更新时间触发器函数
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- 5. 添加触发器
DROP TRIGGER IF EXISTS update_sys_dictionary_updated_at ON sys_dictionary;
CREATE TRIGGER update_sys_dictionary_updated_at
    BEFORE UPDATE ON sys_dictionary
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

DROP TRIGGER IF EXISTS update_sys_dictionary_entry_updated_at ON sys_dictionary_entry;
CREATE TRIGGER update_sys_dictionary_entry_updated_at
    BEFORE UPDATE ON sys_dictionary_entry
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- 6. 插入初始字典数据
INSERT INTO sys_dictionary (code, name, type, description, status, current_version, created_by) VALUES
('ICD10', 'ICD-10疾病诊断编码', 'STANDARD', '国际疾病分类第十次修订本', 'PUBLISHED', '1.0.0', 'system'),
('ICD9_CM_3', 'ICD-9-CM-3手术操作编码', 'STANDARD', '国际疾病分类第九次修订临床修订本第三卷', 'PUBLISHED', '1.0.0', 'system'),
('DRUG', '药品字典', 'STANDARD', '国家基本药物目录', 'DRAFT', '1.0.0', 'system'),
('EXAM_ITEMS', '检查项目字典', 'STANDARD', '医疗服务项目', 'DRAFT', '1.0.0', 'system'),
('LAB_ITEMS', '检验项目字典', 'STANDARD', '临床检验项目', 'DRAFT', '1.0.0', 'system'),
('DEPARTMENT', '科室字典', 'BUSINESS', '医院科室分类', 'PUBLISHED', '1.0.0', 'system'),
('GENDER', '性别字典', 'STANDARD', '性别代码', 'PUBLISHED', '1.0.0', 'system'),
('MARITAL_STATUS', '婚姻状况字典', 'BUSINESS', '婚姻状况分类', 'PUBLISHED', '1.0.0', 'system');

-- 7. 插入初始版本记录
INSERT INTO sys_dictionary_version (dictionary_code, version, status, change_log, published_at, published_by) VALUES
('ICD10', '1.0.0', 'PUBLISHED', '初始版本', CURRENT_TIMESTAMP, 'system'),
('ICD9_CM_3', '1.0.0', 'PUBLISHED', '初始版本', CURRENT_TIMESTAMP, 'system'),
('DEPARTMENT', '1.0.0', 'PUBLISHED', '初始版本', CURRENT_TIMESTAMP, 'system'),
('GENDER', '1.0.0', 'PUBLISHED', '初始版本', CURRENT_TIMESTAMP, 'system'),
('MARITAL_STATUS', '1.0.0', 'PUBLISHED', '初始版本', CURRENT_TIMESTAMP, 'system');

-- 8. 插入性别字典条目
INSERT INTO sys_dictionary_entry (dictionary_code, code, name, sort_order, is_enabled, is_standard, version) VALUES
('GENDER', '1', '男', 1, TRUE, TRUE, '1.0.0'),
('GENDER', '2', '女', 2, TRUE, TRUE, '1.0.0'),
('GENDER', '9', '未知', 3, TRUE, TRUE, '1.0.0');

-- 9. 插入婚姻状况字典条目
INSERT INTO sys_dictionary_entry (dictionary_code, code, name, sort_order, is_enabled, is_standard, version) VALUES
('MARITAL_STATUS', '10', '未婚', 1, TRUE, TRUE, '1.0.0'),
('MARITAL_STATUS', '20', '已婚', 2, TRUE, TRUE, '1.0.0'),
('MARITAL_STATUS', '30', '丧偶', 3, TRUE, TRUE, '1.0.0'),
('MARITAL_STATUS', '40', '离婚', 4, TRUE, TRUE, '1.0.0'),
('MARITAL_STATUS', '90', '未知', 5, TRUE, TRUE, '1.0.0');

-- 完成
SELECT 'Dictionary tables created successfully!' AS result;

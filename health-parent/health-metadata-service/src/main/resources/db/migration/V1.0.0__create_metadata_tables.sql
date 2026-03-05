-- =============================================
-- 元数据管理服务 - 表结构定义
-- 数据库: PostgreSQL
-- 创建日期：2026-03-05
-- 版本：V1.0.0
-- =============================================

-- =============================================
-- 1. 元数据表管理
-- =============================================

-- 1.1 元数据表定义
CREATE TABLE IF NOT EXISTS sys_metadata_table (
    id BIGSERIAL PRIMARY KEY,
    table_name VARCHAR(100) NOT NULL,
    table_code VARCHAR(100) NOT NULL UNIQUE,
    table_comment VARCHAR(200),
    module_code VARCHAR(50),
    db_table_name VARCHAR(100),
    status VARCHAR(20) DEFAULT 'draft',
    version VARCHAR(20) DEFAULT '1.0.0',
    is_logical BOOLEAN DEFAULT true,
    parent_table_id BIGINT,
    extends_config JSONB,
    display_config JSONB,
    permission_config JSONB,
    created_by VARCHAR(50),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by VARCHAR(50),
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    published_by VARCHAR(50),
    published_at TIMESTAMP,
    is_deleted BOOLEAN DEFAULT false
);

-- Create indexes
CREATE INDEX idx_metadata_table_module ON sys_metadata_table(module_code);
CREATE INDEX idx_metadata_table_status ON sys_metadata_table(status);
CREATE INDEX idx_metadata_table_deleted ON sys_metadata_table(is_deleted);
CREATE INDEX idx_metadata_table_db_name ON sys_metadata_table(db_table_name);

-- 1.2 元数据字段定义
CREATE TABLE IF NOT EXISTS sys_metadata_field (
    id BIGSERIAL PRIMARY KEY,
    table_id BIGINT NOT NULL,
    field_name VARCHAR(100) NOT NULL,
    field_code VARCHAR(100) NOT NULL,
    field_type VARCHAR(50) NOT NULL,
    db_type VARCHAR(50),
    db_length INTEGER,
    decimal_scale INTEGER,
    is_nullable BOOLEAN DEFAULT true,
    is_primary_key BOOLEAN DEFAULT false,
    is_unique BOOLEAN DEFAULT false,
    default_value VARCHAR(500),
    validation_rule JSONB,
    display_config JSONB,
    input_type VARCHAR(50),
    dict_type VARCHAR(100),
    sort_order INTEGER DEFAULT 0,
    is_system BOOLEAN DEFAULT false,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (table_id) REFERENCES sys_metadata_table(id) ON DELETE CASCADE
);

-- Create indexes
CREATE INDEX idx_metadata_field_table ON sys_metadata_field(table_id);
CREATE INDEX idx_metadata_field_code ON sys_metadata_field(field_code);
CREATE UNIQUE INDEX uk_metadata_table_field ON sys_metadata_field(table_id, field_code);

-- 1.3 元数据关系定义
CREATE TABLE IF NOT EXISTS sys_metadata_relation (
    id BIGSERIAL PRIMARY KEY,
    relation_name VARCHAR(100) NOT NULL,
    relation_code VARCHAR(100) NOT NULL UNIQUE,
    relation_type VARCHAR(50) NOT NULL,
    source_table_id BIGINT NOT NULL,
    source_field_id BIGINT,
    target_table_id BIGINT NOT NULL,
    target_field_id BIGINT,
    join_table_id BIGINT,
    cascade_type VARCHAR(50) DEFAULT 'none',
    fetch_type VARCHAR(50) DEFAULT 'lazy',
    is_bidirectional BOOLEAN DEFAULT false,
    mapped_by_field VARCHAR(100),
    description TEXT,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (source_table_id) REFERENCES sys_metadata_table(id) ON DELETE CASCADE,
    FOREIGN KEY (target_table_id) REFERENCES sys_metadata_table(id) ON DELETE CASCADE,
    FOREIGN KEY (source_field_id) REFERENCES sys_metadata_field(id) ON DELETE SET NULL,
    FOREIGN KEY (target_field_id) REFERENCES sys_metadata_field(id) ON DELETE SET NULL
);

-- Create indexes
CREATE INDEX idx_metadata_relation_source ON sys_metadata_relation(source_table_id);
CREATE INDEX idx_metadata_relation_target ON sys_metadata_relation(target_table_id);
CREATE INDEX idx_metadata_relation_active ON sys_metadata_relation(is_active);

-- =============================================
-- 2. Comments
-- =============================================

COMMENT ON TABLE sys_metadata_table IS '元数据表定义';
COMMENT ON TABLE sys_metadata_field IS '元数据字段定义';
COMMENT ON TABLE sys_metadata_relation IS '元数据关系定义';

-- =============================================
-- 3. Trigger for updated_at
-- =============================================

CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_metadata_table_updated_at BEFORE UPDATE ON sys_metadata_table
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_metadata_field_updated_at BEFORE UPDATE ON sys_metadata_field
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_metadata_relation_updated_at BEFORE UPDATE ON sys_metadata_relation
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- =============================================
-- 完成
-- =============================================

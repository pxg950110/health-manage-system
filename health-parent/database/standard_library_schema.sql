-- =====================================================
-- 医疗标准库数据发布平台 - 数据库表结构
-- =====================================================
-- 创建时间: 2026-03-29
-- 说明: 用于管理医疗标准数据的发布、版本控制和访问统计
-- =====================================================

-- 1. 标准库版本管理表
CREATE TABLE IF NOT EXISTS standard_library_version (
    id BIGSERIAL PRIMARY KEY,
    version_code VARCHAR(50) NOT NULL UNIQUE COMMENT '版本编码',
    version_name VARCHAR(200) COMMENT '版本名称',
    release_date DATE NOT NULL COMMENT '发布日期',
    description TEXT COMMENT '版本说明',
    data_count INTEGER DEFAULT 0 COMMENT '数据总条数',
    status VARCHAR(20) DEFAULT 'DRAFT' COMMENT '状态: DRAFT/PUBLISHED/DEPRECATED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    created_by VARCHAR(100) COMMENT '创建人',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    CONSTRAINT chk_version_status CHECK (status IN ('DRAFT', 'PUBLISHED', 'DEPRECATED'))
);

-- 2. 数据发布记录表
CREATE TABLE IF NOT EXISTS data_release_log (
    id BIGSERIAL PRIMARY KEY,
    version_id BIGINT COMMENT '关联版本ID',
    release_type VARCHAR(50) NOT NULL COMMENT '发布类型: FULL/INCREMENTAL',
    table_name VARCHAR(100) NOT NULL COMMENT '数据表名',
    record_count INTEGER DEFAULT 0 COMMENT '记录数量',
    file_path VARCHAR(500) COMMENT '文件路径',
    file_size BIGINT COMMENT '文件大小(字节)',
    file_format VARCHAR(20) COMMENT '文件格式: CSV/JSON/SQL',
    checksum VARCHAR(64) COMMENT '文件校验和(SHA256)',
    released_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    released_by VARCHAR(100) COMMENT '发布人',
    CONSTRAINT fk_release_version FOREIGN KEY (version_id) REFERENCES standard_library_version(id) ON DELETE SET NULL,
    CONSTRAINT chk_release_type CHECK (release_type IN ('FULL', 'INCREMENTAL')),
    CONSTRAINT chk_file_format CHECK (file_format IN ('CSV', 'JSON', 'SQL'))
);

-- 3. 数据访问统计表
CREATE TABLE IF NOT EXISTS data_access_statistics (
    id BIGSERIAL PRIMARY KEY,
    table_name VARCHAR(100) NOT NULL COMMENT '数据表名',
    access_type VARCHAR(20) NOT NULL COMMENT '访问类型: QUERY/DOWNLOAD/API',
    access_count INTEGER DEFAULT 0 COMMENT '访问次数',
    last_access_at TIMESTAMP COMMENT '最后访问时间',
    access_date DATE DEFAULT CURRENT_DATE COMMENT '访问日期',
    CONSTRAINT chk_access_type CHECK (access_type IN ('QUERY', 'DOWNLOAD', 'API')),
    UNIQUE (table_name, access_type, access_date)
);

-- 创建索引
CREATE INDEX idx_standard_version_status ON standard_library_version(status);
CREATE INDEX idx_standard_version_date ON standard_library_version(release_date DESC);
CREATE INDEX idx_release_log_version ON data_release_log(version_id);
CREATE INDEX idx_release_log_table ON data_release_log(table_name);
CREATE INDEX idx_release_log_date ON data_release_log(released_at DESC);
CREATE INDEX idx_access_stats_table ON data_access_statistics(table_name);
CREATE INDEX idx_access_stats_date ON data_access_statistics(access_date DESC);

-- 创建复合索引
CREATE INDEX idx_access_stats_table_date ON data_access_statistics(table_name, access_date DESC);

-- 添加注释
COMMENT ON TABLE standard_library_version IS '标准库版本管理表';
COMMENT ON TABLE data_release_log IS '数据发布记录表';
COMMENT ON TABLE data_access_statistics IS '数据访问统计表';

COMMENT ON COLUMN standard_library_version.version_code IS '唯一版本标识，如 v1.0.0';
COMMENT ON COLUMN standard_library_version.data_count IS '该版本包含的所有标准数据的总条数';
COMMENT ON COLUMN data_release_log.checksum IS '使用SHA256算法生成的文件校验和，用于验证文件完整性';
COMMENT ON COLUMN data_access_statistics.access_count IS '当天的访问次数统计';

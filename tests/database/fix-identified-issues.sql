-- ============================================================================
-- 数据库初始化脚本问题修复脚本
-- ============================================================================
-- 版本: v1.0.0
-- 日期: 2026-03-04
-- 说明: 修复初始化脚本验证报告中发现的问题
-- ============================================================================

\echo '========================================'
\echo '开始修复数据库问题'
\echo '========================================'

-- ============================================================================
-- 修复 DB-002: MySQL 语法转换为 PostgreSQL
-- ============================================================================

\echo ''
\echo '--- 修复 DB-002: MySQL 语法问题 ---'

-- 咨询对话表 (已存在的表不需要重新创建)
-- 如果需要重新创建，使用以下语法：

/*
CREATE TABLE IF NOT EXISTS health_consultation_conversations (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    session_id VARCHAR(255) NOT NULL,
    title VARCHAR(255),
    status VARCHAR(50) NOT NULL DEFAULT 'active',
    main_topic VARCHAR(100),
    health_record_id BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    closed_at TIMESTAMP NULL
);

CREATE TABLE IF NOT EXISTS health_consultation_messages (
    id BIGSERIAL PRIMARY KEY,
    conversation_id BIGINT NOT NULL,
    sender VARCHAR(50) NOT NULL,
    content TEXT NOT NULL,
    message_type VARCHAR(50) NOT NULL DEFAULT 'text',
    context_data JSONB,
    ai_model VARCHAR(100),
    tokens_used INTEGER,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    has_feedback BOOLEAN DEFAULT FALSE,
    feedback_rating INTEGER,
    feedback_comment TEXT,
    FOREIGN KEY (conversation_id) REFERENCES health_consultation_conversations(id) ON DELETE CASCADE
);
*/

-- ============================================================================
-- 修复 DB-003: 外键引用错误
-- ============================================================================

\echo ''
\echo '--- 修复 DB-003: 外键引用错误 ---'

-- 检查并修复 chronic_disease_records 表的外键
DO $$
BEGIN
    -- 如果表存在但外键有问题，先删除旧外键
    IF EXISTS (
        SELECT 1 FROM information_schema.table_constraints
        WHERE table_name = 'chronic_disease_records'
        AND constraint_name LIKE '%patient%'
    ) THEN
        -- 需要先找到约束名并删除
        EXECUTE 'ALTER TABLE chronic_disease_records DROP CONSTRAINT IF EXISTS chronic_disease_records_patient_id_fkey';
    END IF;
END $$;

-- 重新创建正确的外键（如果表结构来自 06-create-missing-core-tables.sql）
-- ALTER TABLE chronic_disease_records
-- ADD CONSTRAINT chronic_disease_records_patient_id_fkey
-- FOREIGN KEY (patient_id) REFERENCES patients(id);

\echo '外键引用修复需要根据实际情况执行'

-- ============================================================================
-- 修复 DB-004: 表名统一
-- ============================================================================

\echo ''
\echo '--- 修复 DB-004: 表名统一建议 ---'

-- 显示当前可能冲突的表名
SELECT
    'outpatient_' || substring(typ from 1 for 1) as 模式,
    CASE
        WHEN EXISTS (SELECT 1 FROM pg_tables WHERE tablename = 'outpatient_visits')
        THEN '存在 outpatient_visits'
        ELSE '不存在 outpatient_visits'
    END as 状态
FROM (VALUES ('visit'), ('diagnosis')) AS t(typ);

\echo '建议：实体类使用与数据库一致的表名（复数形式）'

-- ============================================================================
-- 修复 DB-005: ai_tag_models 表混乱
-- ============================================================================

\echo ''
\echo '--- 修复 DB-005: ai_tag_models 表混乱 ---'

-- 显示当前存在的 AI 标签模型相关表
SELECT
    tablename as 表名,
    CASE
        WHEN tablename = 'ai_tag_model' THEN '旧版本'
        WHEN tablename = 'ai_tag_models_new' THEN '新版本（未激活）'
        WHEN tablename = 'ai_tag_models' THEN '标准版本'
        ELSE '未知'
    END as 类型
FROM pg_tables
WHERE tablename LIKE 'ai_tag_model%'
ORDER BY tablename;

-- 建议的清理步骤（需要根据实际情况谨慎执行）
\echo '建议清理步骤：'
\echo '1. 备份 ai_tag_model 和 ai_tag_models_new 数据'
\echo '2. 将数据迁移到统一的 ai_tag_models 表'
\echo '3. 删除旧表'

-- ============================================================================
-- 修复 DB-006: COMMENT 语法统一
-- ============================================================================

\echo ''
\echo '--- 修复 DB-006: COMMENT 语法 ---'

-- PostgreSQL 使用 COMMENT ON 语法
-- 示例：COMMENT ON TABLE sys_role IS '角色表';

-- 检查哪些表缺少注释
SELECT
    t.tablename as 表名,
    CASE
        WHEN pd.description IS NULL THEN '缺少注释'
        ELSE '已有注释'
    END as 状态
FROM pg_tables t
LEFT JOIN pg_description pd ON pd.objoid = (
    SELECT oid FROM pg_class WHERE relname = t.tablename
)
WHERE t.schemaname = 'public'
AND t.tablename LIKE 'sys_%'
ORDER BY t.tablename
LIMIT 10;

-- ============================================================================
-- 添加缺失的约束
-- ============================================================================

\echo ''
\echo '--- 添加缺失的 CHECK 约束 ---'

-- 为状态字段添加枚举值约束
DO $$
BEGIN
    -- users.role 约束
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'users_role_check'
    ) THEN
        EXECUTE 'ALTER TABLE users ADD CONSTRAINT users_role_check
                 CHECK (role IN (''admin'', ''doctor'', ''nurse'', ''patient'', ''user''))';
    END IF;

    -- chronic_disease_records.status 约束
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'chronic_disease_status_check'
    ) THEN
        EXECUTE 'ALTER TABLE chronic_disease_records ADD CONSTRAINT chronic_disease_status_check
                 CHECK (status IN (''active'', ''inactive'', ''resolved'', ''controlled''))';
    END IF;

    -- follow_up_records.status 约束
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'follow_up_status_check'
    ) THEN
        EXECUTE 'ALTER TABLE follow_up_records ADD CONSTRAINT follow_up_status_check
                 CHECK (status IN (''pending'', ''completed'', ''skipped'', ''cancelled''))';
    END IF;
END $$;

\echo 'CHECK 约束添加完成'

-- ============================================================================
-- 添加缺失的索引
-- ============================================================================

\echo ''
\echo '--- 添加缺失的索引 ---'

-- 为常用查询字段创建索引
CREATE INDEX IF NOT EXISTS idx_users_is_active ON users(is_active);
CREATE INDEX IF NOT EXISTS idx_users_role ON users(role);

CREATE INDEX IF NOT EXISTS idx_patients_status ON patients(status);
CREATE INDEX IF NOT EXISTS idx_patients_risk_level ON patients(risk_level);

CREATE INDEX IF NOT EXISTS idx_chronic_status ON chronic_disease_records(status);
CREATE INDEX IF NOT EXISTS idx_chronic_severity ON chronic_disease_records(severity);

CREATE INDEX IF NOT EXISTS idx_followup_status ON follow_up_records(status);

\echo '索引添加完成'

-- ============================================================================
-- 添加触发器自动更新 updated_at
-- ============================================================================

\echo ''
\echo '--- 添加 updated_at 自动更新触发器 ---'

-- 创建触发器函数（如果不存在）
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- 为需要的表添加触发器
DO $$
DECLARE
    table_rec RECORD;
BEGIN
    FOR table_rec IN
        SELECT tablename
        FROM pg_tables
        WHERE schemaname = 'public'
        AND tablename IN (
            'users', 'patients', 'chronic_disease_records',
            'follow_up_records', 'sys_role', 'sys_permission',
            'sys_department', 'sys_staff', 'disease_types'
        )
        AND EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name = table_rec.tablename
            AND column_name = 'updated_at'
        )
    LOOP
        EXECUTE format('DROP TRIGGER IF EXISTS update_%s_updated_at ON %I',
                      table_rec.tablename, table_rec.tablename);
        EXECUTE format('CREATE TRIGGER update_%s_updated_at BEFORE UPDATE ON %I
                       FOR EACH ROW EXECUTE FUNCTION update_updated_at_column()',
                      table_rec.tablename, table_rec.tablename);
        RAISE NOTICE '已为表 % 添加触发器', table_rec.tablename;
    END LOOP;
END $$;

\echo '触发器添加完成'

-- ============================================================================
-- 验证修复结果
-- ============================================================================

\echo ''
\echo '========================================'
\echo '修复结果验证'
\echo '========================================'

-- 验证 CHECK 约束
SELECT
    'CHECK 约束' as 类型,
    conname as 约束名,
    relname::text as 表名
FROM pg_constraint c
JOIN pg_class r ON r.oid = c.conrelid
WHERE c.contype = 'c'
AND relname IN ('users', 'chronic_disease_records', 'follow_up_records')
ORDER BY relname, conname;

-- 验证新增索引
SELECT
    '新增索引' as 类型,
    indexname as 索引名,
    tablename as 表名
FROM pg_indexes
WHERE schemaname = 'public'
AND indexname LIKE 'idx_%_status'
OR indexname LIKE 'idx_%_role'
OR indexname LIKE 'idx_%_risk_level'
ORDER BY tablename, indexname;

-- 验证触发器
SELECT
    '触发器' as 类型,
    tgname as 触发器名,
    relname::text as 表名
FROM pg_trigger t
JOIN pg_class r ON r.oid = t.tgrelid
WHERE t.tgname LIKE 'update_%_updated_at'
AND NOT t.tgisinternal
ORDER BY relname;

\echo ''
\echo '========================================'
\echo '问题修复完成'
\echo '========================================'
\echo '注意：部分修复需要根据实际情况手动执行'
\echo '请查看修复建议并根据实际情况调整'

-- ============================================================================
-- 健康管理系统 - 数据库约束验证脚本
-- ============================================================================
-- 版本: v2.4.0
-- 日期: 2026-03-04
-- 用途: 验证数据库表的主键、外键、唯一、非空约束
-- ============================================================================

\echo '================================================================='
\echo '数据库约束验证开始'
\echo '================================================================='
\echo ''

-- 设置输出格式
\timing on
\x off

-- ============================================================================
-- 1. 主键约束验证
-- ============================================================================

\echo '================================================================='
\echo '1. 主键约束验证'
\echo '================================================================='

-- 查询所有表的主键约束
SELECT
    tc.table_schema,
    tc.table_name,
    kcu.column_name,
    tc.constraint_name
FROM information_schema.table_constraints tc
JOIN information_schema.key_column_usage kcu
    ON tc.constraint_name = kcu.constraint_name
    AND tc.table_schema = kcu.table_schema
WHERE tc.constraint_type = 'PRIMARY KEY'
    AND tc.table_schema = 'public'
ORDER BY tc.table_name, kcu.ordinal_position;

-- 验证是否有表没有主键
\echo ''
\echo '检查没有主键的表:'
SELECT
    table_name
FROM information_schema.tables
WHERE table_schema = 'public'
    AND table_type = 'BASE TABLE'
    AND table_name NOT IN (
        SELECT DISTINCT table_name
        FROM information_schema.table_constraints
        WHERE constraint_type = 'PRIMARY KEY'
            AND table_schema = 'public'
    )
ORDER BY table_name;

-- ============================================================================
-- 2. 外键约束验证
-- ============================================================================

\echo ''
\echo '================================================================='
\echo '2. 外键约束验证'
\echo '================================================================='

-- 查询所有外键约束
SELECT
    tc.table_name as child_table,
    kcu.column_name,
    ccu.table_name AS parent_table,
    ccu.column_name AS parent_column,
    tc.constraint_name,
    rc.update_rule,
    rc.delete_rule
FROM information_schema.table_constraints tc
JOIN information_schema.key_column_usage kcu
    ON tc.constraint_name = kcu.constraint_name
    AND tc.table_schema = kcu.table_schema
JOIN information_schema.constraint_column_usage ccu
    ON ccu.constraint_name = tc.constraint_name
    AND ccu.table_schema = tc.table_schema
JOIN information_schema.referential_constraints rc
    ON tc.constraint_name = rc.constraint_name
    AND tc.table_schema = rc.constraint_schema
WHERE tc.constraint_type = 'FOREIGN KEY'
    AND tc.table_schema = 'public'
ORDER BY tc.table_name, kcu.column_name;

-- 验证外键关系完整性 - 检查孤立记录
\echo ''
\echo '检查患者表外键关系:'
-- 检查patients表中的user_id是否都存在
SELECT 'patients.user_id孤立记录' as check_type, COUNT(*) as orphan_count
FROM patients p
LEFT JOIN users u ON p.user_id = u.id
WHERE p.user_id IS NOT NULL AND u.id IS NULL;

-- 检查patients表中的department_id是否都存在
SELECT 'patients.department_id孤立记录' as check_type, COUNT(*) as orphan_count
FROM patients p
LEFT JOIN departments d ON p.department_id = d.id
WHERE p.department_id IS NOT NULL AND d.id IS NULL;

\echo ''
\echo '检查慢病档案外键关系:'
-- 检查chronic_disease_records表
SELECT 'chronic_disease_records.patient_id孤立记录' as check_type, COUNT(*) as orphan_count
FROM chronic_disease_records cdr
LEFT JOIN patients p ON cdr.patient_id = p.id
WHERE p.id IS NULL;

SELECT 'chronic_disease_records.primary_doctor_id孤立记录' as check_type, COUNT(*) as orphan_count
FROM chronic_disease_records cdr
LEFT JOIN users u ON cdr.primary_doctor_id = u.id
WHERE cdr.primary_doctor_id IS NOT NULL AND u.id IS NULL;

\echo ''
\echo '检查随访记录外键关系:'
-- 检查follow_up_records表
SELECT 'follow_up_records.patient_id孤立记录' as check_type, COUNT(*) as orphan_count
FROM follow_up_records fur
LEFT JOIN patients p ON fur.patient_id = p.id
WHERE p.id IS NULL;

SELECT 'follow_up_records.chronic_disease_id孤立记录' as check_type, COUNT(*) as orphan_count
FROM follow_up_records fur
LEFT JOIN chronic_disease_records cdr ON fur.chronic_disease_id = cdr.id
WHERE fur.chronic_disease_id IS NOT NULL AND cdr.id IS NULL;

\echo ''
\echo '检查预警表外键关系:'
-- 检查alerts表
SELECT 'alerts.patient_id孤立记录' as check_type, COUNT(*) as orphan_count
FROM alerts a
LEFT JOIN patients p ON a.patient_id = p.id
WHERE p.id IS NULL;

\echo ''
\echo '检查CDR表外键关系:'
-- 检查cdr_lab_result表
SELECT 'cdr_lab_result.report_id孤立记录' as check_type, COUNT(*) as orphan_count
FROM cdr_lab_result clr
LEFT JOIN cdr_lab_report clrpr ON clr.report_id = clrpr.id
WHERE clrpr.id IS NULL;

-- ============================================================================
-- 3. 唯一约束验证
-- ============================================================================

\echo ''
\echo '================================================================='
\echo '3. 唯一约束验证'
\echo '================================================================='

-- 查询所有唯一约束
SELECT
    tc.table_name,
    kcu.column_name,
    tc.constraint_name
FROM information_schema.table_constraints tc
JOIN information_schema.key_column_usage kcu
    ON tc.constraint_name = kcu.constraint_name
    AND tc.table_schema = kcu.table_schema
WHERE tc.constraint_type = 'UNIQUE'
    AND tc.table_schema = 'public'
ORDER BY tc.table_name, kcu.column_name;

-- 检查唯一约束是否存在重复数据
\echo ''
\echo '检查唯一约束是否有重复数据:'

-- 检查patient_no唯一性
\echo '检查patients.patient_no重复:'
SELECT patient_no, COUNT(*) as cnt
FROM patients
GROUP BY patient_no
HAVING COUNT(*) > 1;

-- 检查username唯一性
\echo '检查users.username重复:'
SELECT username, COUNT(*) as cnt
FROM users
GROUP BY username
HAVING COUNT(*) > 1;

-- 检查email唯一性
\echo '检查users.email重复:'
SELECT email, COUNT(*) as cnt
FROM users
GROUP BY email
HAVING COUNT(*) > 1;

-- 检查empi_id唯一性
\echo '检查empi_master.empi_id重复:'
SELECT empi_id, COUNT(*) as cnt
FROM empi_master
GROUP BY empi_id
HAVING COUNT(*) > 1;

-- 检查exam_no唯一性
\echo '检查health_exam.exam_no重复:'
SELECT exam_no, COUNT(*) as cnt
FROM health_exam
GROUP BY exam_no
HAVING COUNT(*) > 1;

-- 检查rule_code唯一性
\echo '检查alert_rules.rule_code重复:'
SELECT rule_code, COUNT(*) as cnt
FROM alert_rules
GROUP BY rule_code
HAVING COUNT(*) > 1;

-- ============================================================================
-- 4. 非空约束验证
-- ============================================================================

\echo ''
\echo '================================================================='
\echo '4. 非空约束验证'
\echo '================================================================='

-- 查询所有非空约束
SELECT
    table_name,
    column_name,
    data_type,
    is_nullable,
    column_default
FROM information_schema.columns
WHERE table_schema = 'public'
    AND is_nullable = 'NO'
    AND table_name IN (
        'users', 'patients', 'empi_master', 'empi_cross_reference',
        'chronic_disease_records', 'follow_up_records', 'health_exam',
        'alerts', 'alert_rules', 'alert_handlings'
    )
ORDER BY table_name, ordinal_position;

-- 检查非空字段是否存在NULL值
\echo ''
\echo '检查非空字段是否有NULL值:'

-- 检查users表
SELECT 'users.username' as column_name, COUNT(*) as null_count
FROM users WHERE username IS NULL;

SELECT 'users.email' as column_name, COUNT(*) as null_count
FROM users WHERE email IS NULL;

SELECT 'users.hashed_password' as column_name, COUNT(*) as null_count
FROM users WHERE hashed_password IS NULL;

-- 检查patients表
SELECT 'patients.patient_no' as column_name, COUNT(*) as null_count
FROM patients WHERE patient_no IS NULL;

SELECT 'patients.name' as column_name, COUNT(*) as null_count
FROM patients WHERE name IS NULL;

-- 检查empi_master表
SELECT 'empi_master.empi_id' as column_name, COUNT(*) as null_count
FROM empi_master WHERE empi_id IS NULL;

SELECT 'empi_master.name' as column_name, COUNT(*) as null_count
FROM empi_master WHERE name IS NULL;

-- 检查alerts表
SELECT 'alerts.patient_id' as column_name, COUNT(*) as null_count
FROM alerts WHERE patient_id IS NULL;

SELECT 'alerts.alert_type' as column_name, COUNT(*) as null_count
FROM alerts WHERE alert_type IS NULL;

SELECT 'alerts.severity' as column_name, COUNT(*) as null_count
FROM alerts WHERE severity IS NULL;

-- ============================================================================
-- 5. 检查约束验证
-- ============================================================================

\echo ''
\echo '================================================================='
\echo '5. 检查约束验证'
\echo '================================================================='

-- 查询所有CHECK约束
SELECT
    tc.table_name,
    tc.constraint_name,
    cc.check_clause
FROM information_schema.table_constraints tc
JOIN information_schema.check_constraints cc
    ON tc.constraint_name = cc.constraint_name
WHERE tc.constraint_type = 'CHECK'
    AND tc.table_schema = 'public'
ORDER BY tc.table_name, tc.constraint_name;

-- ============================================================================
-- 6. 索引验证
-- ============================================================================

\echo ''
\echo '================================================================='
\echo '6. 索引验证'
\echo '================================================================='

-- 查询所有索引
SELECT
    schemaname,
    tablename,
    indexname,
    indexdef
FROM pg_indexes
WHERE schemaname = 'public'
ORDER BY tablename, indexname;

-- 检查唯一索引
\echo ''
\echo '唯一索引列表:'
SELECT
    n.nspname as schema_name,
    t.relname as table_name,
    i.relname as index_name,
    a.attname as column_name,
    ix.indisunique as is_unique,
    ix.indisprimary as is_primary
FROM pg_class t
JOIN pg_index ix ON t.oid = ix.indrelid
JOIN pg_class i ON i.oid = ix.indexrelid
JOIN pg_namespace n ON n.oid = t.relnamespace
JOIN pg_attribute a ON a.attrelid = t.oid AND a.attnum = ANY(ix.indkey)
WHERE n.nspname = 'public'
    AND ix.indisunique = true
ORDER BY t.relname, i.relname;

-- ============================================================================
-- 7. 数据完整性检查
-- ============================================================================

\echo ''
\echo '================================================================='
\echo '7. 数据完整性检查'
\echo '================================================================='

-- 检查循环外键依赖
\echo '检查循环外键依赖:'
WITH RECURSIVE foreign_keys AS (
    SELECT
        tc.table_name as child_table,
        ccu.table_name as parent_table,
        tc.constraint_name
    FROM information_schema.table_constraints tc
    JOIN information_schema.constraint_column_usage ccu
        ON ccu.constraint_name = tc.constraint_name
        AND ccu.table_schema = tc.table_schema
    WHERE tc.constraint_type = 'FOREIGN KEY'
        AND tc.table_schema = 'public'
),
cycles AS (
    SELECT
        child_table,
        parent_table,
        1 as level,
        ARRAY[child_table] as path,
        constraint_name
    FROM foreign_keys
    UNION ALL
    SELECT
        f.child_table,
        f.parent_table,
        c.level + 1,
        c.path || f.child_table,
        f.constraint_name
    FROM foreign_keys f
    JOIN cycles c ON f.parent_table = c.child_table
    WHERE NOT f.child_table = ANY(c.path)
)
SELECT * FROM cycles WHERE level > 1 AND child_table = path[1];

-- ============================================================================
-- 8. 约束命名规范检查
-- ============================================================================

\echo ''
\echo '================================================================='
\echo '8. 约束命名规范检查'
\echo '================================================================='

-- 检查不符合命名规范的约束
\echo '检查主键命名规范(应以pk_开头或包含primary):'
SELECT
    table_name,
    constraint_name
FROM information_schema.table_constraints
WHERE constraint_type = 'PRIMARY KEY'
    AND table_schema = 'public'
    AND constraint_name NOT LIKE '%pk%'
    AND constraint_name NOT LIKE '%primary%'
ORDER BY table_name;

\echo '检查外键命名规范(应以fk_开头或包含foreign):'
SELECT
    table_name,
    constraint_name
FROM information_schema.table_constraints
WHERE constraint_type = 'FOREIGN KEY'
    AND table_schema = 'public'
    AND constraint_name NOT LIKE '%fk%'
    AND constraint_name NOT LIKE '%foreign%'
ORDER BY table_name;

\echo '检查唯一约束命名规范(应以uk_开头或包含unique):'
SELECT
    table_name,
    constraint_name
FROM information_schema.table_constraints
WHERE constraint_type = 'UNIQUE'
    AND table_schema = 'public'
    AND constraint_name NOT LIKE '%uk%'
    AND constraint_name NOT LIKE '%unique%'
ORDER BY table_name;

-- ============================================================================
-- 9. 约束性能统计
-- ============================================================================

\echo ''
\echo '================================================================='
\echo '9. 约束触发统计'
\echo '================================================================='

-- 查询约束触发次数
SELECT
    schemaname,
    tablename,
    constraint_name,
    calls,
    total_time,
    mean_time
FROM (
    SELECT
        n.nspname as schemaname,
        c.relname as tablename,
        con.conname as constraint_name,
        pg_stat_get_tuples_returned(c.oid) as calls,
        pg_stat_get_tuples_fetched(c.oid) as total_time,
        0 as mean_time
    FROM pg_constraint con
    JOIN pg_class c ON con.conrelid = c.oid
    JOIN pg_namespace n ON c.relnamespace = n.oid
    WHERE n.nspname = 'public'
) sub
ORDER BY calls DESC;

-- ============================================================================
-- 验证完成
-- ============================================================================

\echo ''
\echo '================================================================='
\echo '数据库约束验证完成'
\echo '================================================================='
\timing off

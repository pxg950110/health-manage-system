-- ============================================================================
-- 健康管理系统数据库初始化执行脚本
-- ============================================================================
-- 版本: v1.0.0
-- 日期: 2026-03-04
-- 说明: 按正确顺序执行所有初始化脚本，包含检查和验证
-- ============================================================================

-- 设置脚本执行参数
\set ON_ERROR_STOP on
\set VERBOSITY verbose
\echo '========================================'
\echo '健康管理系统数据库初始化开始'
\echo '========================================'

-- ============================================================================
-- 第一部分：环境检查
-- ============================================================================

\echo ''
\echo '--- 环境检查 ---'

-- 检查 PostgreSQL 版本
SELECT 'PostgreSQL 版本:' as check_item, version() as result;

-- 检查客户端编码
SHOW client_encoding;

-- 检查当前数据库
SELECT current_database();

-- 检查是否在正确的数据库中
DO $$
BEGIN
    IF current_database() NOT IN ('health_db', 'postgres', 'health_dev') THEN
        RAISE EXCEPTION '当前数据库 % 不是健康管理系统数据库', current_database();
    END IF;
END $$;

-- 检查必要的扩展
SELECT
    extname as 扩展名称,
    CASE WHEN extname IS NOT NULL THEN '已安装' ELSE '未安装' END as 状态
FROM pg_extension
WHERE extname IN ('uuid-ossp', 'pg_trgm')
ORDER BY extname;

\echo '环境检查完成'

-- ============================================================================
-- 第二部分：备份现有数据（可选）
-- ============================================================================

\echo ''
\echo '--- 数据备份提示 ---'

-- 显示现有表数量
SELECT
    count(*) as 现有表数量,
    (SELECT count(*) FROM pg_tables WHERE schemaname = 'public') as public表数量;

-- 提示备份
\echo '建议在生产环境执行前备份数据库！'
\echo '备份命令: pg_dump -U postgres -h localhost -p 5432 health_db > backup_$(date +%Y%m%d_%H%M%S).sql'

-- ============================================================================
-- 第三部分：执行初始化脚本
-- ============================================================================

\echo ''
\echo '========================================'
\echo '开始执行初始化脚本'
\echo '========================================'

-- 脚本1：数据库和扩展初始化
\echo ''
\echo '--- 执行脚本 01-init-database.sql ---'
\ir ../database/init/01-init-database.sql

-- 验证脚本1执行结果
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM pg_database WHERE datname = 'nacos') THEN
        RAISE NOTICE '数据库 nacos 创建成功';
    ELSE
        RAISE WARNING '数据库 nacos 可能未创建';
    END IF;
END $$;

-- 脚本2：核心表创建
\echo ''
\echo '--- 执行脚本 02-create-tables.sql ---'
\ir ../database/init/02-create-tables.sql

-- 验证脚本2执行结果
SELECT '核心表数量' as 验证项, count(*) as 数量
FROM pg_tables
WHERE schemaname = 'public'
AND tablename IN ('patients', 'users', 'empi_master', 'chronic_disease_records', 'follow_up_records');

-- 脚本3：补充表创建
\echo ''
\echo '--- 执行脚本 04-create-missing-tables.sql ---'
\ir ../database/init/04-create-missing-tables.sql

-- 脚本4：表结构修改
\echo ''
\echo '--- 执行脚本 05-alter-existing-tables.sql ---'
\ir ../database/init/05-alter-existing-tables.sql

-- 脚本5：核心表补充
\echo ''
\echo '--- 执行脚本 06-create-missing-core-tables.sql ---'
\ir ../database/init/06-create-missing-core-tables.sql

-- 脚本6：剩余表创建
\echo ''
\echo '--- 执行脚本 07-create-remaining-tables.sql ---'
\ir ../database/init/07-create-remaining-tables.sql

-- 脚本7：CDR病案手术表
\echo ''
\echo '--- 执行脚本 08-cdr-medical-surgery-tables.sql ---'
\ir ../database/init/08-cdr-medical-surgery-tables.sql

-- 脚本8：管理员用户创建
\echo ''
\echo '--- 执行脚本 09-create-admin-user.sql ---'
\ir ../database/init/09-create-admin-user.sql

-- 验证管理员用户创建
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM users WHERE username = 'admin') THEN
        RAISE NOTICE '管理员用户创建成功';
    ELSE
        RAISE WARNING '管理员用户可能未创建';
    END IF;
END $$;

-- ============================================================================
-- 第四部分：数据初始化
-- ============================================================================

\echo ''
\echo '========================================'
\echo '开始执行数据初始化脚本'
\echo '========================================'

-- 数据脚本1：RBAC权限初始化
\echo ''
\echo '--- 执行脚本 rbac-init.sql ---'
\ir ../health-parent/database/data/rbac-init.sql

-- 验证RBAC数据
SELECT '角色数量' as 验证项, count(*) as 数量 FROM sys_role;

-- 数据脚本2：疾病类型扩展数据
\echo ''
\echo '--- 执行脚本 disease-types-extended-data.sql ---'
\ir ../health-parent/database/data/disease-types-extended-data.sql

-- 验证疾病数据
SELECT '疾病类型数量' as 验证项, count(*) as 数量 FROM disease_types;

-- 数据脚本3：科室员工初始化
\echo ''
\echo '--- 执行脚本 department-staff-init.sql ---'
\ir ../health-parent/database/data/department-staff-init.sql

-- 验证科室员工数据
SELECT '科室数量' as 验证项, count(*) as 数量 FROM sys_department;

-- ============================================================================
-- 第五部分：执行结果验证
-- ============================================================================

\echo ''
\echo '========================================'
\echo '执行结果验证'
\echo '========================================'

-- 验证1：表结构统计
\echo ''
\echo '--- 表结构统计 ---'

SELECT
    '总表数' as 统计项,
    count(*) as 数量
FROM pg_tables
WHERE schemaname = 'public'

UNION ALL

SELECT
    '字典表数',
    count(*)
FROM pg_tables
WHERE schemaname = 'public'
AND tablename LIKE 'dict_%'

UNION ALL

SELECT
    'CDR表数',
    count(*)
FROM pg_tables
WHERE schemaname = 'public'
AND tablename LIKE 'cdr_%'

UNION ALL

SELECT
    '系统表数',
    count(*)
FROM pg_tables
WHERE schemaname = 'public'
AND tablename LIKE 'sys_%';

-- 验证2：索引统计
\echo ''
\echo '--- 索引统计 ---'

SELECT
    '总索引数' as 统计项,
    count(*) as 数量
FROM pg_indexes
WHERE schemaname = 'public';

-- 验证3：外键约束统计
\echo ''
\echo '--- 外键约束统计 ---'

SELECT
    count(*) as 外键约束数量
FROM information_schema.table_constraints
WHERE constraint_schema = 'public'
AND constraint_type = 'FOREIGN KEY';

-- 验证4：检查关键表是否存在
\echo ''
\echo '--- 关键表检查 ---'

SELECT
    tablename as 表名,
    CASE
        WHEN tablename IN (
            'users', 'patients', 'empi_master', 'chronic_disease_records',
            'follow_up_records', 'questionnaire_templates', 'health_exam',
            'cdr_diagnosis', 'cdr_lab_report', 'cdr_prescription',
            'sys_role', 'sys_permission', 'sys_department'
        ) THEN '必须存在'
        ELSE '可选'
    END as 重要性
FROM pg_tables
WHERE schemaname = 'public'
AND tablename IN (
    'users', 'patients', 'empi_master', 'chronic_disease_records',
    'follow_up_records', 'questionnaire_templates', 'health_exam',
    'cdr_diagnosis', 'cdr_lab_report', 'cdr_prescription',
    'sys_role', 'sys_permission', 'sys_department'
)
ORDER BY 重要性 DESC, 表名;

-- 验证5：数据完整性检查
\echo ''
\echo '--- 数据完整性检查 ---'

-- 检查管理员用户
SELECT
    '管理员用户' as 检查项,
    CASE WHEN EXISTS (SELECT 1 FROM users WHERE username = 'admin')
         THEN '存在'
         ELSE '缺失' END as 状态;

-- 检查疾病数据
SELECT
    '疾病类型数据' as 检查项,
    CASE WHEN (SELECT count(*) FROM disease_types) > 0
         THEN '已初始化 (' || count(*) || ' 条)'
         ELSE '未初始化' END as 状态
FROM disease_types;

-- 检查科室数据
SELECT
    '科室数据' as 检查项,
    CASE WHEN (SELECT count(*) FROM sys_department) > 0
         THEN '已初始化 (' || count(*) || ' 条)'
         ELSE '未初始化' END as 状态
FROM sys_department;

-- ============================================================================
-- 第六部分：问题诊断
-- ============================================================================

\echo ''
\echo '========================================'
\echo '问题诊断'
\echo '========================================'

-- 检查可能的表名冲突
\echo ''
\echo '--- 检查表名冲突 ---'

SELECT
    table_name,
    COUNT(*) as 数量
FROM (
    SELECT tablename as table_name FROM pg_tables WHERE schemaname = 'public'
    UNION ALL
    SELECT entity_name FROM (
        -- 这里需要从实体类中获取，暂时使用模拟数据
        VALUES ('outpatient_visit'), ('outpatient_visits'),
               ('outpatient_diagnosis'), ('outpatient_diagnoses')
    ) AS entities(entity_name)
) AS all_names
GROUP BY table_name
HAVING COUNT(*) > 1;

-- 检查孤立的外键
\echo ''
\echo '--- 检查孤立的外键 ---'

SELECT
    tc.table_name,
    kcu.column_name,
    ccu.table_name AS foreign_table_name,
    ccu.column_name AS foreign_column_name,
    CASE
        WHEN NOT EXISTS (
            SELECT 1 FROM information_schema.tables t
            WHERE t.table_name = ccu.table_name
            AND t.table_schema = 'public'
        ) THEN '警告：引用表不存在'
        ELSE '正常'
    END as 状态
FROM information_schema.table_constraints AS tc
JOIN information_schema.key_column_usage AS kcu
    ON tc.constraint_name = kcu.constraint_name
JOIN information_schema.constraint_column_usage AS ccu
    ON ccu.constraint_name = tc.constraint_name
WHERE tc.constraint_type = 'FOREIGN KEY'
AND tc.constraint_schema = 'public'
ORDER BY 状态 DESC, tc.table_name;

-- 检查未使用的表（没有外键引用且没有数据）
\echo ''
\echo '--- 检查未使用的表 ---'

SELECT
    t.tablename as 表名,
    COALESCE(pg_size_pretty(pg_total_relation_size(schemaname||'.'||tablename)), '0') as 大小,
    COALESCE((SELECT n_tup_ins FROM pg_stat_user_tables WHERE schemaname = t.schemaname AND relname = t.tablename), 0) as 插入行数
FROM pg_tables t
WHERE t.schemaname = 'public'
AND NOT EXISTS (
    SELECT 1 FROM information_schema.table_constraints tc
    WHERE tc.table_schema = 'public'
    AND tc.constraint_type = 'FOREIGN KEY'
    AND tc.table_name = t.tablename
)
ORDER BY pg_total_relation_size(schemaname||'.'||tablename) DESC;

-- ============================================================================
-- 第七部分：完成报告
-- ============================================================================

\echo ''
\echo '========================================'
\echo '数据库初始化完成'
\echo '========================================'

-- 生成总结报告
SELECT
    '数据库' as 项目,
    current_database() as 值

UNION ALL

SELECT
    '表总数',
    count(*)::text
FROM pg_tables
WHERE schemaname = 'public'

UNION ALL

SELECT
    '索引总数',
    count(*)::text
FROM pg_indexes
WHERE schemaname = 'public'

UNION ALL

SELECT
    '扩展',
    string_agg(extname, ', ')
FROM pg_extension
WHERE extname IN ('uuid-ossp', 'pg_trgm', 'plpgsql');

\echo ''
\echo '初始化完成时间:' || current_timestamp
\echo ''
\echo '注意事项：'
\echo '1. 请检查上述问题诊断部分的内容'
\echo '2. 生产环境请修改管理员用户密码'
\echo '3. 建议定期备份数据库'
\echo '4. 建议配置数据库监控'
\echo ''
\echo '========================================'

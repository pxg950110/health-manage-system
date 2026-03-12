-- 性能优化SQL脚本
-- 执行时间: 2026-03-12
-- 目的: 数据库性能优化

-- 1. 更新统计信息
ANALYZE;

-- 2. 检查慢查询（需要pg_stat_statements扩展）
-- 如果没有安装扩展，先安装
CREATE EXTENSION IF NOT EXISTS pg_stat_statements;

-- 3. 查看最慢的10个查询
SELECT 
    query,
    calls,
    round(total_time::numeric, 2) as total_time_ms,
    round(mean_time::numeric, 2) as mean_time_ms,
    round((100 * total_time / sum(total_time) over())::numeric, 2) as percentage,
    rows
FROM pg_stat_statements
ORDER BY mean_time DESC
LIMIT 10;

-- 4. 查看缺失的索引
SELECT 
    schemaname,
    tablename,
    attname,
    n_distinct,
    correlation
FROM pg_stats
WHERE schemaname = 'public'
    AND n_distinct > 100
ORDER BY tablename, attname;

-- 5. 查看表大小和索引大小
SELECT 
    schemaname,
    tablename,
    pg_size_pretty(pg_total_relation_size(schemaname||'.'||tablename)) as total_size,
    pg_size_pretty(pg_relation_size(schemaname||'.'||tablename)) as table_size,
    pg_size_pretty(pg_indexes_size(schemaname||'.'||tablename)) as index_size
FROM pg_tables
WHERE schemaname = 'public'
ORDER BY pg_total_relation_size(schemaname||'.'||tablename) DESC
LIMIT 20;

-- 6. 添加性能优化索引（根据实际查询模式）
-- 健康记录查询优化
CREATE INDEX IF NOT EXISTS idx_health_records_patient_date 
ON health_records(patient_id, record_date DESC);

CREATE INDEX IF NOT EXISTS idx_health_records_type_date 
ON health_records(record_type, record_date DESC);

-- 患者疾病查询优化
CREATE INDEX IF NOT EXISTS idx_patient_diseases_patient_disease 
ON patient_diseases(patient_id, disease_id);

-- 用户问卷查询优化
CREATE INDEX IF NOT EXISTS idx_user_questionnaires_user_status 
ON user_questionnaires(user_id, status, created_at DESC);

-- 诊断记录查询优化
CREATE INDEX IF NOT EXISTS idx_cdr_diagnosis_patient_date 
ON cdr_diagnosis(patient_id, diagnosis_date DESC);

-- 处方查询优化
CREATE INDEX IF NOT EXISTS idx_cdr_prescription_patient_date 
ON cdr_prescription(patient_id, prescription_date DESC);

-- 检验结果查询优化
CREATE INDEX IF NOT EXISTS idx_cdr_lab_result_patient_date 
ON cdr_lab_result(patient_id, result_date DESC);

-- 7. 更新表统计信息（针对大表）
ANALYZE health_records;
ANALYZE patients;
ANALYZE cdr_diagnosis;
ANALYZE cdr_prescription;
ANALYZE cdr_lab_result;

-- 8. 检查索引使用情况
SELECT 
    schemaname,
    tablename,
    indexname,
    idx_scan,
    idx_tup_read,
    idx_tup_fetch,
    pg_size_pretty(pg_relation_size(indexrelid)) as index_size
FROM pg_stat_user_indexes
WHERE schemaname = 'public'
ORDER BY idx_scan ASC
LIMIT 20;

-- 9. 查找未使用的索引
SELECT 
    schemaname || '.' || tablename as table,
    indexname as index,
    pg_size_pretty(pg_relation_size(indexrelid)) as index_size,
    idx_scan as index_scans
FROM pg_stat_user_indexes
JOIN pg_index USING (indexrelid)
WHERE NOT indisunique 
    AND idx_scan < 50 
    AND pg_relation_size(indexrelid) > 1024 * 1024
ORDER BY pg_relation_size(indexrelid) DESC;

-- 10. 查看数据库缓存命中率
SELECT 
    datname,
    round((blks_hit::numeric / (blks_hit + blks_read) * 100)::numeric, 2) as cache_hit_ratio
FROM pg_stat_database
WHERE datname = 'health_manager';

-- 11. 查看活跃连接
SELECT 
    pid,
    usename,
    application_name,
    client_addr,
    state,
    query,
    query_start
FROM pg_stat_activity
WHERE datname = 'health_manager'
ORDER BY query_start;

-- 12. 查看表膨胀率（vacuum建议）
SELECT 
    schemaname,
    tablename,
    n_live_tup,
    n_dead_tup,
    round((n_dead_tup::numeric / nullif(n_live_tup + n_dead_tup, 0) * 100)::numeric, 2) as dead_ratio
FROM pg_stat_user_tables
WHERE schemaname = 'public'
ORDER BY n_dead_tup DESC
LIMIT 10;

-- 13. 性能优化建议
-- 如果dead_ratio > 20%，建议执行VACUUM ANALYZE
-- 如果cache_hit_ratio < 95%，建议增加shared_buffers
-- 如果有慢查询，建议添加索引或优化SQL

-- 完成提示
SELECT '数据库性能优化脚本执行完成' as status;

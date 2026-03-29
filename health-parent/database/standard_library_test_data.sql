-- =====================================================
-- 医疗标准库数据发布平台 - 测试数据初始化脚本
-- =====================================================
-- 创建时间: 2026-03-29
-- 说明: 用于初始化测试数据，方便开发测试
-- =====================================================

-- 清空现有测试数据
DELETE FROM standard_library_version WHERE version_code LIKE 'v%';
DELETE FROM data_release_log WHERE version_id IN (SELECT id FROM standard_library_version WHERE version_code LIKE 'v%');
DELETE FROM data_access_statistics WHERE access_date >= '2026-03-01';

-- 插入测试版本数据
INSERT INTO standard_library_version (version_code, version_name, release_date, description, data_count, status, created_by)
VALUES
('v1.0.0', '初始版本', '2026-03-01', '首次发布医疗标准库数据，包含ICD-10、ICD-9、RxNorm和临床指南', 203320, 'PUBLISHED', 'admin'),
('v1.0.1', '更新版本', '2026-03-15', '更新部分ICD-10数据，修复编码错误', 203325, 'PUBLISHED', 'admin'),
('v1.1.0', '版本1.1.0', '2026-03-29', '新增检验项目数据，优化数据结构', 203350, 'DRAFT', 'system');

-- 插入测试发布记录数据
INSERT INTO data_release_log (version_id, release_type, table_name, record_count, file_path, file_size, file_format, checksum, released_by)
VALUES
(1, 'FULL', 'dict_diagnosis_icd10', 29984, '/exports/v1.0.0/diagnosis_20260301.csv', 5242880, 'CSV', 'a1b2c3d4e5f6', 'admin'),
(1, 'FULL', 'dict_operation_icd9', 69366, '/exports/v1.0.0/operations_20260301.csv', 10485760, 'CSV', 'b2c3d4e5f6a1', 'admin'),
(1, 'FULL', 'dict_drug', 103920, '/exports/v1.0.0/drugs_20260301.csv', 15728640, 'CSV', 'c3d4e5f6a1b2', 'admin'),
(1, 'FULL', 'clinical_guidelines', 50, '/exports/v1.0.0/guidelines_20260301.csv', 102400, 'CSV', 'd4e5f6a1b2c3', 'admin'),
(2, 'INCREMENTAL', 'dict_diagnosis_icd10', 5, '/exports/v1.0.1/diagnosis_update_20260315.csv', 1024, 'CSV', 'e5f6a1b2c3d4', 'admin');

-- 插入测试访问统计数据
INSERT INTO data_access_statistics (table_name, access_type, access_count, last_access_at, access_date)
VALUES
('dict_diagnosis_icd10', 'QUERY', 500, '2026-03-29 10:30:00', '2026-03-29'),
('dict_diagnosis_icd10', 'DOWNLOAD', 50, '2026-03-29 11:00:00', '2026-03-29'),
('dict_diagnosis_icd10', 'API', 300, '2026-03-29 12:00:00', '2026-03-29'),
('dict_operation_icd9', 'QUERY', 300, '2026-03-29 09:00:00', '2026-03-29'),
('dict_operation_icd9', 'DOWNLOAD', 30, '2026-03-29 10:00:00', '2026-03-29'),
('dict_operation_icd9', 'API', 200, '2026-03-29 11:00:00', '2026-03-29'),
('dict_drug', 'QUERY', 800, '2026-03-29 08:00:00', '2026-03-29'),
('dict_drug', 'DOWNLOAD', 100, '2026-03-29 09:00:00', '2026-03-29'),
('dict_drug', 'API', 500, '2026-03-29 10:00:00', '2026-03-29'),
('clinical_guidelines', 'QUERY', 20, '2026-03-29 07:00:00', '2026-03-29'),
('clinical_guidelines', 'DOWNLOAD', 5, '2026-03-29 08:00:00', '2026-03-29'),
('clinical_guidelines', 'API', 15, '2026-03-29 09:00:00', '2026-03-29');

-- 插入一些历史访问数据
INSERT INTO data_access_statistics (table_name, access_type, access_count, last_access_at, access_date)
VALUES
('dict_diagnosis_icd10', 'QUERY', 200, '2026-03-28 15:00:00', '2026-03-28'),
('dict_diagnosis_icd10', 'DOWNLOAD', 20, '2026-03-28 16:00:00', '2026-03-28'),
('dict_drug', 'QUERY', 400, '2026-03-28 14:00:00', '2026-03-28'),
('dict_drug', 'DOWNLOAD', 50, '2026-03-28 15:00:00', '2026-03-28'),
('dict_operation_icd9', 'QUERY', 150, '2026-03-28 13:00:00', '2026-03-28');

-- 验证插入结果
SELECT '版本数据统计:' as info;
SELECT status, COUNT(*) as count FROM standard_library_version GROUP BY status;

SELECT '发布记录统计:' as info;
SELECT table_name, COUNT(*) as count FROM data_release_log GROUP BY table_name;

SELECT '访问统计总计:' as info;
SELECT table_name, SUM(access_count) as total_access FROM data_access_statistics GROUP BY table_name ORDER BY total_access DESC;

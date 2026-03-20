-- ============================================================================
-- 专病Mock数据验证脚本
-- 用于验证mock-data-chronic-diseases.sql生成的数据
-- ============================================================================

-- 设置编码和时区
SET client_encoding = 'UTF8';
SET timezone = 'Asia/Shanghai';

-- ============================================================================
-- 1. 验证表是否存在
-- ============================================================================

SELECT '=== 1. 表结构验证 ===' AS section;

SELECT
    tablename AS 表名,
    CASE
        WHEN schemaname = 'public' THEN '存在'
        ELSE '不存在'
    END AS 状态
FROM pg_tables
WHERE tablename IN (
    'specialized_disease_configs',
    'clinical_guidelines',
    'disease_assessment_scales',
    'component_registry',
    'patient_disease_records',
    'chronic_disease_records'
)
ORDER BY tablename;

-- ============================================================================
-- 2. 验证专病配置数据
-- ============================================================================

SELECT '' AS section;
SELECT '=== 2. 专病配置数据 ===' AS section;

SELECT
    disease_code AS 疾病代码,
    disease_name AS 疾病名称,
    category AS 分类,
    follow_up_frequency AS 随访频率
FROM specialized_disease_configs
ORDER BY disease_code;

-- 统计
SELECT
    COUNT(*) AS 总记录数,
    COUNT(DISTINCT category) AS 分类数量
FROM specialized_disease_configs;

-- ============================================================================
-- 3. 验证临床指南数据
-- ============================================================================

SELECT '' AS section;
SELECT '=== 3. 临床指南数据 ===' AS section;

SELECT
    guideline_name AS 指南名称,
    disease_category AS 疾病分类,
    version AS 版本,
    publish_date AS 发布日期
FROM clinical_guidelines
ORDER BY publish_date DESC
LIMIT 5;

-- 统计
SELECT
    COUNT(*) AS 总记录数
FROM clinical_guidelines;

-- ============================================================================
-- 4. 验证评估量表数据
-- ============================================================================

SELECT '' AS section;
SELECT '=== 4. 评估量表数据 ===' AS section;

SELECT
    scale_code AS 量表代码,
    scale_name AS 量表名称,
    array_length(applicable_diseases, 1) AS 适用疾病数
FROM disease_assessment_scales
ORDER BY scale_code;

-- 统计
SELECT
    COUNT(*) AS 总记录数
FROM disease_assessment_scales;

-- ============================================================================
-- 5. 验证组件注册数据
-- ============================================================================

SELECT '' AS section;
SELECT '=== 5. 组件注册数据 ===' AS section;

SELECT
    component_code AS 组件代码,
    component_name AS 组件名称,
    component_type AS 组件类型,
    version AS 版本
FROM component_registry
ORDER BY component_code;

-- 统计
SELECT
    COUNT(*) AS 总记录数,
    COUNT(DISTINCT component_type) AS 组件类型数
FROM component_registry;

-- ============================================================================
-- 6. 验证患者专病记录数据
-- ============================================================================

SELECT '' AS section;
SELECT '=== 6. 患者专病记录数据 ===' AS section;

-- 按疾病类型统计
SELECT
    disease_code AS 疾病代码,
    disease_name AS 疾病名称,
    COUNT(*) AS 患者数量,
    AVG((clinical_data->>'age')::INT) AS 平均年龄,
    COUNT(CASE WHEN (clinical_data->>'gender') = '男' THEN 1 END) AS 男性数量,
    COUNT(CASE WHEN (clinical_data->>'gender') = '女' THEN 1 END) AS 女性数量
FROM patient_disease_records
GROUP BY disease_code, disease_name
ORDER BY disease_code;

-- 总计
SELECT '' AS separator;
SELECT
    COUNT(*) AS 总患者记录数
FROM patient_disease_records;

-- ============================================================================
-- 7. 验证慢性病记录数据
-- ============================================================================

SELECT '' AS section;
SELECT '=== 7. 慢性病记录数据 ===' AS section;

-- 按疾病类型统计
SELECT
    disease_name AS 疾病名称,
    COUNT(*) AS 患者数量,
    AVG(age) AS 平均年龄
FROM chronic_disease_records
GROUP BY disease_name
ORDER BY disease_name;

-- 总计
SELECT '' AS separator;
SELECT
    COUNT(*) AS 总患者记录数,
    COUNT(DISTINCT patient_id) AS 唯一患者数
FROM chronic_disease_records;

-- ============================================================================
-- 8. 数据质量检查
-- ============================================================================

SELECT '' AS section;
SELECT '=== 8. 数据质量检查 ===' AS section;

-- 检查必填字段
SELECT 'patient_disease_records表必填字段检查' AS 检查项;
SELECT
    COUNT(*) AS 总记录数,
    COUNT(patient_id) AS patient_id数,
    COUNT(patient_no) AS patient_no数,
    COUNT(disease_code) AS disease_code数,
    COUNT(disease_name) AS disease_name数
FROM patient_disease_records;

-- 检查年龄范围
SELECT '' AS separator;
SELECT '患者年龄范围检查' AS 检查项;
SELECT
    MIN((clinical_data->>'age')::INT) AS 最小年龄,
    MAX((clinical_data->>'age')::INT) AS 最大年龄,
    ROUND(AVG((clinical_data->>'age')::INT), 1) AS 平均年龄
FROM patient_disease_records;

-- 检查性别分布
SELECT '' AS separator;
SELECT '患者性别分布' AS 检查项;
SELECT
    (clinical_data->>'gender') AS 性别,
    COUNT(*) AS 数量,
    ROUND(COUNT(*) * 100.0 / SUM(COUNT(*)) OVER (), 1) AS 百分比
FROM patient_disease_records
GROUP BY (clinical_data->>'gender')
ORDER BY 数量 DESC;

-- 检查时间戳
SELECT '' AS separator;
SELECT '时间戳检查' AS 检查项;
SELECT
    MIN(created_at) AS 最早创建时间,
    MAX(created_at) AS 最晚创建时间,
    MIN(updated_at) AS 最早更新时间,
    MAX(updated_at) AS 最晚更新时间
FROM patient_disease_records;

-- ============================================================================
-- 9. 专病特定数据验证（示例）
-- ============================================================================

SELECT '' AS section;
SELECT '=== 9. 专病特定数据验证 ===' AS section;

-- 脑卒中数据验证
SELECT '脑卒中 - NIHSS评分分布' AS 验证项;
SELECT
    (clinical_data->>'strokeType') AS 卒中类型,
    COUNT(*) AS 患者数量,
    ROUND(AVG((clinical_data->>'nihssScore')::INT), 1) AS 平均NIHSS,
    MIN((clinical_data->>'nihssScore')::INT) AS 最低NIHSS,
    MAX((clinical_data->>'nihssScore')::INT) AS 最高NIHSS
FROM patient_disease_records
WHERE disease_code = 'STROKE'
GROUP BY (clinical_data->>'strokeType');

-- 慢阻肺数据验证
SELECT '' AS separator;
SELECT '慢阻肺 - GOLD分级分布' AS 验证项;
SELECT
    (clinical_data->>'goldGrade') AS GOLD分级,
    COUNT(*) AS 患者数量,
    ROUND(AVG((clinical_data->>'catScore')::INT), 1) AS 平均CAT评分
FROM patient_disease_records
WHERE disease_code = 'COPD'
GROUP BY (clinical_data->>'goldGrade')
ORDER BY (clinical_data->>'goldGrade');

-- ============================================================================
-- 10. 数据完整性总结
-- ============================================================================

SELECT '' AS section;
SELECT '=== 10. 数据完整性总结 ===' AS section;

SELECT '专病配置' AS 数据类型,
       COUNT(*) AS 记录数,
       '13' AS 预期数,
       CASE WHEN COUNT(*) = 13 THEN '通过' ELSE '异常' END AS 状态
FROM specialized_disease_configs

UNION ALL

SELECT '临床指南' AS 数据类型,
       COUNT(*) AS 记录数,
       '13' AS 预期数,
       CASE WHEN COUNT(*) = 13 THEN '通过' ELSE '异常' END AS 状态
FROM clinical_guidelines

UNION ALL

SELECT '评估量表' AS 数据类型,
       COUNT(*) AS 记录数,
       '4' AS 预期数,
       CASE WHEN COUNT(*) >= 4 THEN '通过' ELSE '异常' END AS 状态
FROM disease_assessment_scales

UNION ALL

SELECT '组件注册' AS 数据类型,
       COUNT(*) AS 记录数,
       '12' AS 预期数,
       CASE WHEN COUNT(*) = 12 THEN '通过' ELSE '异常' END AS 状态
FROM component_registry

UNION ALL

SELECT '患者专病记录' AS 数据类型,
       COUNT(*) AS 记录数,
       '195' AS 预期数,
       CASE WHEN COUNT(*) >= 195 THEN '通过' ELSE '异常' END AS 状态
FROM patient_disease_records

UNION ALL

SELECT '慢性病记录' AS 数据类型,
       COUNT(*) AS 记录数,
       '195' AS 预期数,
       CASE WHEN COUNT(*) >= 195 THEN '通过' ELSE '异常' END AS 状态
FROM chronic_disease_records;

-- ============================================================================
-- 验证完成
-- ============================================================================

SELECT '' AS section;
SELECT '========================================' AS 分隔线;
SELECT '数据验证完成' AS 状态;
SELECT '如所有状态均为"通过"，则数据导入成功' AS 说明;
SELECT '========================================' AS 分隔线;

-- ============================================================================
-- 慢病管理演示数据（修正版）
-- 生成时间：2026-03-16 10:20
-- 关联患者：P20260001-P20260100（ID: 1307-1406）
-- ============================================================================

-- 为100位患者生成慢病记录
-- 老年患者：2-3种慢病
-- 中年患者：1-2种慢病
-- 青年患者：0-1种慢病

INSERT INTO chronic_disease_records
(patient_id, patient_no, patient_name, disease_name, disease_category, icd_code, diagnosis_date, diagnosis_hospital, severity, stage, status, risk_score, follow_up_frequency, management_plan, created_at, updated_at)
SELECT
    p.id,
    p.patient_no,
    p.name,
    (ARRAY['高血压', '2型糖尿病', '冠心病', '脑卒中后遗症', '慢性阻塞性肺疾病', '高脂血症', '支气管哮喘', '骨质疏松', '甲状腺功能减退', '慢性肾脏病'])[floor(random() * 10 + 1)],
    (ARRAY['心血管类', '内分泌类', '心血管类', '神经系统类', '呼吸系统类', '代谢类', '呼吸系统类', '骨骼系统类', '内分泌类', '泌尿系统类'])[floor(random() * 10 + 1)],
    (ARRAY['I10-I15', 'E11-E14', 'I20-I25', 'I60-I69', 'J40-J44', 'E78-E78', 'J45-J46', 'M80-M82', 'E00-E07', 'N18-N19'])[floor(random() * 10 + 1)],
    CURRENT_DATE - (random() * 365 * 5)::integer,
    (ARRAY['北京协和医院', '北京阜外心血管病医院', '北京大学人民医院', '中日友好医院', '北京朝阳医院', '北京天坛医院', '北京宣武医院', '北京安贞医院'])[floor(random() * 8 + 1)],
    (ARRAY['mild', 'moderate', 'severe'])[floor(random() * 3 + 1)],
    (ARRAY['I期', 'II期', 'III期', '早期', '中期', '晚期', '稳定型', '不稳定型'])[floor(random() * 8 + 1)],
    (ARRAY['active', 'stable', 'controlled', 'worsening'])[floor(random() * 4 + 1)],
    (random() * 40 + 10)::integer,
    (ARRAY[30, 45, 60, 90])[floor(random() * 4 + 1)],
    (ARRAY['规律服药，定期复查', '控制饮食，适量运动', '戒烟戒酒，健康生活', '规律作息，按时服药', '定期监测，及时就医'])[floor(random() * 5 + 1)],
    NOW(),
    NOW()
FROM patients p
WHERE p.patient_no LIKE 'P2026%'
-- 根据年龄分配慢病数量
AND (
    -- 老年患者（65+）：80%有慢病，随机2-3条
    (p.birth_date <= '1961-01-01' AND random() < 0.8 AND (
        SELECT COUNT(*) FROM generate_series(1, floor(random() * 2 + 2)::integer) WHERE random() < 0.5
    ) > 0)
    OR
    -- 中年患者（40-65）：60%有慢病，随机1-2条
    (p.birth_date > '1961-01-01' AND p.birth_date <= '1986-01-01' AND random() < 0.6 AND (
        SELECT COUNT(*) FROM generate_series(1, floor(random() * 2 + 1)::integer) WHERE random() < 0.5
    ) > 0)
    OR
    -- 青年患者（<40）：30%有慢病，随机0-1条
    (p.birth_date > '1986-01-01' AND random() < 0.3)
)
ORDER BY random();

-- 验证结果
SELECT
    '总记录数' as metric,
    COUNT(*) as value
FROM chronic_disease_records
UNION ALL
SELECT
    '唯一患者数' as metric,
    COUNT(DISTINCT patient_id) as value
FROM chronic_disease_records
UNION ALL
SELECT
    '平均每人慢病数' as metric,
    ROUND(COUNT(*)::numeric / COUNT(DISTINCT patient_id), 2) as value
FROM chronic_disease_records;

-- ============================================
-- 就诊记录测试数据
-- ============================================

-- 插入测试就诊记录
INSERT INTO visits (
    patient_id,
    visit_no,
    visit_type,
    visit_date,
    discharge_date,
    department_id,
    department_name,
    doctor_id,
    doctor_name,
    nurse_id,
    nurse_name,
    status,
    risk_level,
    diagnosis,
    chief_complaint,
    notes
) VALUES
-- 门诊就诊记录
(
    1,  -- 患者ID（假设存在）
    'V202603150001',
    'outpatient',
    '2026-03-15',
    NULL,
    1,
    '内科',
    1,
    '张医生',
    1,
    '李护士',
    'active',
    'low',
    '偏头痛',
    '头痛，恶心三天',
    '患者无明显诱因出现头痛，建议规律作息'
),
(
    1,  -- 患者ID
    'V202603120002',
    'outpatient',
    '2026-03-12',
    NULL,
    1,
    '内科',
    2,
    '王医生',
    2,
    '赵护士',
    'discharged',
    'low',
    '上呼吸道感染',
    '发热、咽痛两天',
    '给予抗病毒治疗，建议多饮水'
),
-- 住院就诊记录
(
    2,  -- 患者ID
    'V202603100003',
    'inpatient',
    '2026-03-10',
    '2026-03-15',
    2,
    '外科',
    3,
    '刘医生',
    3,
    '孙护士',
    'discharged',
    'medium',
    '急性阑尾炎',
    '腹痛、发热两天',
    '行阑尾切除术，术后恢复良好'
),
(
    3,  -- 患者ID
    'V202603080004',
    'inpatient',
    '2026-03-08',
    NULL,
    3,
    '心血管内科',
    4,
    '陈医生',
    4,
    '周护士',
    'hospitalized',
    'high',
    '急性心肌梗死',
    '胸痛伴呼吸困难2小时',
    '急诊PCI术后，目前病情稳定'
),
-- 高风险就诊记录
(
    4,  -- 患者ID
    'V202603070005',
    'outpatient',
    '2026-03-07',
    NULL,
    4,
    '急诊科',
    5,
    '吴医生',
    5,
    '郑护士',
    'active',
    'critical',
    '多器官功能障碍综合征',
    '呼吸困难、意识模糊',
    '密切监护，生命体征支持治疗'
),
-- 随访就诊记录
(
    2,  -- 患者ID
    'V202603020006',
    'outpatient',
    '2026-03-02',
    NULL,
    1,
    '内科',
    1,
    '张医生',
    1,
    '李护士',
    'discharged',
    'low',
    '高血压病',
    '头晕、头痛一周',
    '调整降压药剂量，建议监测血压'
),
(
    1,  -- 患者ID
    'V202602280007',
    'outpatient',
    '2026-02-28',
    NULL,
    1,
    '内科',
    2,
    '王医生',
    2,
    '赵护士',
    'archived',
    'low',
    '消化不良',
    '胃胀、食欲不振',
    '给予消化酶治疗'
),
(
    5,  -- 患者ID
    'V202602250008',
    'inpatient',
    '2026-02-25',
    '2026-03-01',
    5,
    '神经内科',
    6,
    '冯医生',
    6,
    '卫护士',
    'discharged',
    'medium',
    '脑梗死',
    '右侧肢体无力、言语不清',
    '溶栓治疗后症状改善'
);

-- 更新序列值
SELECT setval('visits_id_seq', (SELECT MAX(id) FROM visits));

-- 查询测试数据
SELECT
    v.id,
    v.visit_no,
    p.name AS patient_name,
    v.visit_type,
    v.visit_date,
    v.department_name,
    v.doctor_name,
    v.status,
    v.risk_level,
    v.diagnosis
FROM visits v
LEFT JOIN patients p ON v.patient_id = p.id
ORDER BY v.visit_date DESC;

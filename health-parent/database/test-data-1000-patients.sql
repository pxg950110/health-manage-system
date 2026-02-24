-- =============================================
-- 疾病健康管理系统 - 1000个测试患者数据（完整版）
-- 版本: v1.1
-- 日期: 2026-02-22
-- 说明: 批量生成1000个测试患者数据
-- =============================================

-- =============================================
-- 0. 准备基础数据
-- =============================================

-- 插入用户数据
INSERT INTO users (id, username, email, hashed_password, full_name, role, is_active) VALUES
(1, 'admin', 'admin@health.com', '$2b$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.qVh.N9NJ.KQXCK', '系统管理员', 'admin', true),
(2, 'doctor001', 'doctor001@health.com', '$2b$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.qVh.N9NJ.KQXCK', '张医生', 'doctor', true),
(3, 'doctor002', 'doctor002@health.com', '$2b$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.qVh.N9NJ.KQXCK', '李医生', 'doctor', true),
(4, 'nurse001', 'nurse001@health.com', '$2b$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.qVh.N9NJ.KQXCK', '王护士', 'nurse', true),
(5, 'nurse002', 'nurse002@health.com', '$2b$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.qVh.N9NJ.KQXCK', '赵护士', 'nurse', true)
ON CONFLICT (id) DO NOTHING;

SELECT setval('users_id_seq', 5);

-- 插入科室数据
INSERT INTO departments (id, name, code, description) VALUES
(1, '内科', 'DEPT001', '内科门诊'),
(2, '心内科', 'DEPT002', '心血管内科'),
(3, '内分泌科', 'DEPT003', '内分泌代谢科'),
(4, '神经内科', 'DEPT004', '神经内科'),
(5, '体检中心', 'DEPT005', '健康体检中心')
ON CONFLICT (id) DO NOTHING;

SELECT setval('departments_id_seq', 5);

-- 插入疾病类型数据
INSERT INTO disease_types (id, code, name, category, description, symptoms, risk_factors, prevention) VALUES
(1, 'D001', '高血压', '心血管疾病', '以体循环动脉血压持续升高为主要特征', '头痛、头晕、心悸、耳鸣', '肥胖、高盐饮食、饮酒、精神紧张', '低盐饮食、适量运动、控制体重'),
(2, 'D002', '糖尿病', '代谢性疾病', '以血糖水平持续升高为特征的代谢性疾病', '多饮、多食、多尿、体重下降', '肥胖、遗传、不良饮食习惯', '控制饮食、适量运动、定期体检'),
(3, 'D003', '冠心病', '心血管疾病', '冠状动脉粥样硬化性心脏病', '胸痛、胸闷、心悸、气短', '高血压、高血脂、吸烟、糖尿病', '戒烟、控制血压血脂、适量运动'),
(4, 'D004', '脑卒中', '脑血管疾病', '急性脑血管疾病', '偏瘫、失语、意识障碍', '高血压、心脏病、糖尿病、吸烟', '控制血压、戒烟、健康饮食'),
(5, 'D005', '慢性肾病', '泌尿系统疾病', '慢性肾脏功能损害', '乏力、食欲下降、水肿、贫血', '高血压、糖尿病、肾毒性药物', '控制血压血糖、避免肾毒性药物')
ON CONFLICT (id) DO NOTHING;

SELECT setval('disease_types_id_seq', 5);

-- 插入标签分类数据
INSERT INTO dict_tag_category (id, category_code, category_name, category_type, sort_order, is_active) VALUES
(1, 'BASIC', '基础信息', 'basic', 1, true),
(2, 'DISEASE', '疾病相关', 'clinical', 2, true),
(3, 'RISK', '风险评估', 'clinical', 3, true)
ON CONFLICT (id) DO NOTHING;

SELECT setval('dict_tag_category_id_seq', 3);

-- 插入标签数据
INSERT INTO dict_tag (id, tag_code, tag_name, category_id, tag_type, value_type, data_source, is_dynamic, is_system, sort_order, is_active) VALUES
(1, 'TAG001', '年龄段', 1, 'enum', 'single', 'manual', false, true, 1, true),
(2, 'TAG002', '疾病类型', 2, 'enum', 'multi', 'rule', true, true, 2, true),
(3, 'TAG003', '风险等级', 3, 'enum', 'single', 'rule', true, true, 3, true)
ON CONFLICT (id) DO NOTHING;

SELECT setval('dict_tag_id_seq', 3);

-- 插入标签值数据
INSERT INTO dict_tag_value (id, tag_id, value_code, value_name, value_order, color, is_default, is_active) VALUES
(1, 1, 'YOUNG', '青年(18-35岁)', 1, '#4CAF50', false, true),
(2, 1, 'MIDDLE', '中年(36-55岁)', 2, '#2196F3', false, true),
(3, 1, 'ELDER', '老年(56岁以上)', 3, '#FF9800', false, true),
(4, 2, 'HYPERTENSION', '高血压', 1, '#F44336', false, true),
(5, 2, 'DIABETES', '糖尿病', 2, '#9C27B0', false, true),
(6, 2, 'CHD', '冠心病', 3, '#E91E63', false, true),
(7, 3, 'LOW', '低风险', 1, '#4CAF50', false, true),
(8, 3, 'MEDIUM', '中风险', 2, '#FF9800', false, true),
(9, 3, 'HIGH', '高风险', 3, '#F44336', false, true)
ON CONFLICT DO NOTHING;

SELECT setval('dict_tag_value_id_seq', 9);

-- =============================================
-- 1. 清空现有患者相关数据
-- =============================================

DELETE FROM patient_tag;
DELETE FROM empi_cross_reference;
DELETE FROM empi_master;
DELETE FROM chronic_disease_records;
DELETE FROM follow_up_records;
DELETE FROM patients;

-- 重置序列
SELECT setval('patients_id_seq', 1000);
SELECT setval('empi_master_id_seq', 1000);

-- =============================================
-- 2. 生成1000个患者基础数据
-- =============================================

INSERT INTO patients (id, patient_no, name, id_card, gender, birth_date, phone, emergency_contact, emergency_phone, province, city, district, address, blood_type, status, risk_level, department_id, primary_doctor_id, primary_nurse_id, allergies, medical_history, family_history, tags)
SELECT 
    i,
    'P' || LPAD(i::text, 8, '0'),
    CASE (i % 100)
        WHEN 0 THEN '张伟'
        WHEN 1 THEN '王芳'
        WHEN 2 THEN '李娜'
        WHEN 3 THEN '刘洋'
        WHEN 4 THEN '陈静'
        WHEN 5 THEN '杨强'
        WHEN 6 THEN '赵敏'
        WHEN 7 THEN '黄磊'
        WHEN 8 THEN '周杰'
        WHEN 9 THEN '吴婷'
        WHEN 10 THEN '郑浩'
        WHEN 11 THEN '孙丽'
        WHEN 12 THEN '马超'
        WHEN 13 THEN '朱红'
        WHEN 14 THEN '胡明'
        WHEN 15 THEN '郭燕'
        WHEN 16 THEN '林峰'
        WHEN 17 THEN '何雪'
        WHEN 18 THEN '高飞'
        WHEN 19 THEN '罗琳'
        WHEN 20 THEN '梁军'
        WHEN 21 THEN '宋涛'
        WHEN 22 THEN '唐英'
        WHEN 23 THEN '许刚'
        WHEN 24 THEN '韩冰'
        WHEN 25 THEN '冯娟'
        WHEN 26 THEN '邓超'
        WHEN 27 THEN '曹芳'
        WHEN 28 THEN '彭勇'
        WHEN 29 THEN '蒋洁'
        WHEN 30 THEN '蔡明'
        WHEN 31 THEN '贾玲'
        WHEN 32 THEN '丁伟'
        WHEN 33 THEN '魏芳'
        WHEN 34 THEN '薛峰'
        WHEN 35 THEN '叶婷'
        WHEN 36 THEN '阎刚'
        WHEN 37 THEN '余静'
        WHEN 38 THEN '潘超'
        WHEN 39 THEN '杜娟'
        WHEN 40 THEN '戴军'
        WHEN 41 THEN '夏琳'
        WHEN 42 THEN '钟伟'
        WHEN 43 THEN '汪芳'
        WHEN 44 THEN '田野'
        WHEN 45 THEN '任杰'
        WHEN 46 THEN '姜雪'
        WHEN 47 THEN '范明'
        WHEN 48 THEN '方婷'
        WHEN 49 THEN '石刚'
        WHEN 50 THEN '姚静'
        WHEN 51 THEN '谭超'
        WHEN 52 THEN '廖娟'
        WHEN 53 THEN '邹军'
        WHEN 54 THEN '熊琳'
        WHEN 55 THEN '金伟'
        WHEN 56 THEN '陆芳'
        WHEN 57 THEN '郝峰'
        WHEN 58 THEN '孔婷'
        WHEN 59 THEN '白刚'
        WHEN 60 THEN '崔静'
        WHEN 61 THEN '康超'
        WHEN 62 THEN '毛娟'
        WHEN 63 THEN '邱军'
        WHEN 64 THEN '秦琳'
        WHEN 65 THEN '江伟'
        WHEN 66 THEN '史芳'
        WHEN 67 THEN '顾峰'
        WHEN 68 THEN '侯婷'
        WHEN 69 THEN '邵刚'
        WHEN 70 THEN '孟静'
        WHEN 71 THEN '龙超'
        WHEN 72 THEN '万娟'
        WHEN 73 THEN '段军'
        WHEN 74 THEN '雷琳'
        WHEN 75 THEN '钱伟'
        WHEN 76 THEN '汤芳'
        WHEN 77 THEN '尹峰'
        WHEN 78 THEN '黎婷'
        WHEN 79 THEN '易刚'
        WHEN 80 THEN '常静'
        WHEN 81 THEN '武超'
        WHEN 82 THEN '乔娟'
        WHEN 83 THEN '贺军'
        WHEN 84 THEN '赖琳'
        WHEN 85 THEN '龚伟'
        WHEN 86 THEN '文芳'
        WHEN 87 THEN '庞峰'
        WHEN 88 THEN '樊婷'
        WHEN 89 THEN '兰刚'
        WHEN 90 THEN '殷静'
        WHEN 91 THEN '施超'
        WHEN 92 THEN '陶娟'
        WHEN 93 THEN '洪军'
        WHEN 94 THEN '温琳'
        WHEN 95 THEN '莫伟'
        WHEN 96 THEN '向芳'
        WHEN 97 THEN '程峰'
        WHEN 98 THEN '焦婷'
        WHEN 99 THEN '鲁刚'
    END || 
    CASE WHEN i < 10 THEN '0' || i::text ELSE i::text END,
    '110101' || 
    LPAD(((i % 60) + 1940)::text, 4, '0') ||
    LPAD(((i % 12) + 1)::text, 2, '0') ||
    LPAD(((i % 28) + 1)::text, 2, '0') ||
    LPAD((i % 1000)::text, 4, '0'),
    CASE WHEN i % 2 = 0 THEN '男' ELSE '女' END,
    (DATE '1940-01-01' + ((i % 60) * 365 + (i % 365))::integer)::date,
    '138' || LPAD((10000000 + (i % 90000000))::text, 8, '0'),
    CASE WHEN i % 2 = 0 THEN '张父' ELSE '李母' END,
    '139' || LPAD((10000000 + ((i + 100) % 90000000))::text, 8, '0'),
    CASE (i % 5)
        WHEN 0 THEN '北京市'
        WHEN 1 THEN '上海市'
        WHEN 2 THEN '广州市'
        WHEN 3 THEN '深圳市'
        WHEN 4 THEN '杭州市'
    END,
    CASE (i % 5)
        WHEN 0 THEN '北京市'
        WHEN 1 THEN '上海市'
        WHEN 2 THEN '广州市'
        WHEN 3 THEN '深圳市'
        WHEN 4 THEN '杭州市'
    END,
    CASE (i % 10)
        WHEN 0 THEN '东城区'
        WHEN 1 THEN '西城区'
        WHEN 2 THEN '朝阳区'
        WHEN 3 THEN '海淀区'
        WHEN 4 THEN '丰台区'
        WHEN 5 THEN '浦东新区'
        WHEN 6 THEN '黄浦区'
        WHEN 7 THEN '天河区'
        WHEN 8 THEN '南山区'
        WHEN 9 THEN '西湖区'
    END,
    CASE (i % 5)
        WHEN 0 THEN '北京市东城区某某街道' || (i % 100) || '号'
        WHEN 1 THEN '上海市浦东新区某某路' || (i % 100) || '号'
        WHEN 2 THEN '广州市天河区某某大道' || (i % 100) || '号'
        WHEN 3 THEN '深圳市南山区某某街' || (i % 100) || '号'
        WHEN 4 THEN '杭州市西湖区某某巷' || (i % 100) || '号'
    END,
    CASE (i % 4)
        WHEN 0 THEN 'A'
        WHEN 1 THEN 'B'
        WHEN 2 THEN 'AB'
        WHEN 3 THEN 'O'
    END,
    CASE (i % 4)
        WHEN 0 THEN 'active'
        WHEN 1 THEN 'active'
        WHEN 2 THEN 'hospitalized'
        WHEN 3 THEN 'discharged'
    END,
    CASE (i % 5)
        WHEN 0 THEN 'low'
        WHEN 1 THEN 'low'
        WHEN 2 THEN 'medium'
        WHEN 3 THEN 'medium'
        WHEN 4 THEN 'high'
    END,
    CASE (i % 5)
        WHEN 0 THEN 1
        WHEN 1 THEN 2
        WHEN 2 THEN 2
        WHEN 3 THEN 3
        WHEN 4 THEN 3
    END,
    CASE (i % 5)
        WHEN 0 THEN 1
        WHEN 1 THEN 1
        WHEN 2 THEN 2
        WHEN 3 THEN 2
        WHEN 4 THEN 1
    END,
    CASE (i % 3)
        WHEN 0 THEN 3
        WHEN 1 THEN 4
        WHEN 2 THEN 5
    END,
    CASE 
        WHEN i % 10 = 0 THEN '["青霉素过敏"]'::jsonb
        WHEN i % 15 = 0 THEN '["磺胺类药物过敏"]'::jsonb
        WHEN i % 20 = 0 THEN '["海鲜过敏"]'::jsonb
        ELSE '[]'::jsonb
    END,
    CASE 
        WHEN i % 8 = 0 THEN '["高血压"]'::jsonb
        WHEN i % 10 = 0 THEN '["糖尿病"]'::jsonb
        WHEN i % 12 = 0 THEN '["冠心病"]'::jsonb
        WHEN i % 15 = 0 THEN '["高血压", "糖尿病"]'::jsonb
        ELSE '[]'::jsonb
    END,
    CASE 
        WHEN i % 6 = 0 THEN '["高血压家族史"]'::jsonb
        WHEN i % 8 = 0 THEN '["糖尿病家族史"]'::jsonb
        WHEN i % 10 = 0 THEN '["心脏病家族史"]'::jsonb
        ELSE '[]'::jsonb
    END,
    CASE (i % 4)
        WHEN 0 THEN '["新患者"]'::jsonb
        WHEN 1 THEN '["随访中"]'::jsonb
        WHEN 2 THEN '["慢病患者"]'::jsonb
        WHEN 3 THEN '["重点关注"]'::jsonb
    END
FROM generate_series(1, 1000) AS i;

-- =============================================
-- 3. 生成EMPI主索引数据
-- =============================================

INSERT INTO empi_master (id, empi_id, name, gender, birth_date, id_card, id_card_hash, phone, phone_hash, match_status, match_confidence, merge_status, source_count, is_active)
SELECT 
    i,
    'EMPI' || LPAD(i::text, 10, '0'),
    CASE (i % 100)
        WHEN 0 THEN '张伟'
        WHEN 1 THEN '王芳'
        WHEN 2 THEN '李娜'
        WHEN 3 THEN '刘洋'
        WHEN 4 THEN '陈静'
        WHEN 5 THEN '杨强'
        WHEN 6 THEN '赵敏'
        WHEN 7 THEN '黄磊'
        WHEN 8 THEN '周杰'
        WHEN 9 THEN '吴婷'
        WHEN 10 THEN '郑浩'
        WHEN 11 THEN '孙丽'
        WHEN 12 THEN '马超'
        WHEN 13 THEN '朱红'
        WHEN 14 THEN '胡明'
        WHEN 15 THEN '郭燕'
        WHEN 16 THEN '林峰'
        WHEN 17 THEN '何雪'
        WHEN 18 THEN '高飞'
        WHEN 19 THEN '罗琳'
        WHEN 20 THEN '梁军'
        WHEN 21 THEN '宋涛'
        WHEN 22 THEN '唐英'
        WHEN 23 THEN '许刚'
        WHEN 24 THEN '韩冰'
        WHEN 25 THEN '冯娟'
        WHEN 26 THEN '邓超'
        WHEN 27 THEN '曹芳'
        WHEN 28 THEN '彭勇'
        WHEN 29 THEN '蒋洁'
        WHEN 30 THEN '蔡明'
        WHEN 31 THEN '贾玲'
        WHEN 32 THEN '丁伟'
        WHEN 33 THEN '魏芳'
        WHEN 34 THEN '薛峰'
        WHEN 35 THEN '叶婷'
        WHEN 36 THEN '阎刚'
        WHEN 37 THEN '余静'
        WHEN 38 THEN '潘超'
        WHEN 39 THEN '杜娟'
        WHEN 40 THEN '戴军'
        WHEN 41 THEN '夏琳'
        WHEN 42 THEN '钟伟'
        WHEN 43 THEN '汪芳'
        WHEN 44 THEN '田野'
        WHEN 45 THEN '任杰'
        WHEN 46 THEN '姜雪'
        WHEN 47 THEN '范明'
        WHEN 48 THEN '方婷'
        WHEN 49 THEN '石刚'
        WHEN 50 THEN '姚静'
        WHEN 51 THEN '谭超'
        WHEN 52 THEN '廖娟'
        WHEN 53 THEN '邹军'
        WHEN 54 THEN '熊琳'
        WHEN 55 THEN '金伟'
        WHEN 56 THEN '陆芳'
        WHEN 57 THEN '郝峰'
        WHEN 58 THEN '孔婷'
        WHEN 59 THEN '白刚'
        WHEN 60 THEN '崔静'
        WHEN 61 THEN '康超'
        WHEN 62 THEN '毛娟'
        WHEN 63 THEN '邱军'
        WHEN 64 THEN '秦琳'
        WHEN 65 THEN '江伟'
        WHEN 66 THEN '史芳'
        WHEN 67 THEN '顾峰'
        WHEN 68 THEN '侯婷'
        WHEN 69 THEN '邵刚'
        WHEN 70 THEN '孟静'
        WHEN 71 THEN '龙超'
        WHEN 72 THEN '万娟'
        WHEN 73 THEN '段军'
        WHEN 74 THEN '雷琳'
        WHEN 75 THEN '钱伟'
        WHEN 76 THEN '汤芳'
        WHEN 77 THEN '尹峰'
        WHEN 78 THEN '黎婷'
        WHEN 79 THEN '易刚'
        WHEN 80 THEN '常静'
        WHEN 81 THEN '武超'
        WHEN 82 THEN '乔娟'
        WHEN 83 THEN '贺军'
        WHEN 84 THEN '赖琳'
        WHEN 85 THEN '龚伟'
        WHEN 86 THEN '文芳'
        WHEN 87 THEN '庞峰'
        WHEN 88 THEN '樊婷'
        WHEN 89 THEN '兰刚'
        WHEN 90 THEN '殷静'
        WHEN 91 THEN '施超'
        WHEN 92 THEN '陶娟'
        WHEN 93 THEN '洪军'
        WHEN 94 THEN '温琳'
        WHEN 95 THEN '莫伟'
        WHEN 96 THEN '向芳'
        WHEN 97 THEN '程峰'
        WHEN 98 THEN '焦婷'
        WHEN 99 THEN '鲁刚'
    END || 
    CASE WHEN i < 10 THEN '0' || i::text ELSE i::text END,
    CASE WHEN i % 2 = 0 THEN '男' ELSE '女' END,
    (DATE '1940-01-01' + ((i % 60) * 365 + (i % 365))::integer)::date,
    '110101' || 
    LPAD(((i % 60) + 1940)::text, 4, '0') ||
    LPAD(((i % 12) + 1)::text, 2, '0') ||
    LPAD(((i % 28) + 1)::text, 2, '0') ||
    LPAD((i % 1000)::text, 4, '0'),
    md5('110101' || LPAD(((i % 60) + 1940)::text, 4, '0') || LPAD(((i % 12) + 1)::text, 2, '0') || LPAD(((i % 28) + 1)::text, 2, '0') || LPAD((i % 1000)::text, 4, '0')),
    '138' || LPAD((10000000 + (i % 90000000))::text, 8, '0'),
    md5('138' || LPAD((10000000 + (i % 90000000))::text, 8, '0')),
    'confirmed',
    100.00,
    'master',
    CASE (i % 3)
        WHEN 0 THEN 1
        WHEN 1 THEN 2
        WHEN 2 THEN 3
    END,
    true
FROM generate_series(1, 1000) AS i;

-- =============================================
-- 4. 生成EMPI交叉索引数据
-- =============================================

INSERT INTO empi_cross_reference (empi_id, source_system, source_org, source_patient_id, source_patient_no, match_type, match_confidence, match_time, is_active)
SELECT 
    i,
    CASE (i % 3)
        WHEN 0 THEN 'HEALTH_EXAM'
        WHEN 1 THEN 'HIS_OUTPATIENT'
        WHEN 2 THEN 'HIS_INPATIENT'
    END,
    CASE (i % 3)
        WHEN 0 THEN '健康体检中心'
        WHEN 1 THEN '门诊系统'
        WHEN 2 THEN '住院系统'
    END,
    'SRC' || LPAD(i::text, 8, '0'),
    'SRC' || LPAD(i::text, 8, '0'),
    'exact',
    100.00,
    NOW() - (i % 365) * INTERVAL '1 day',
    true
FROM generate_series(1, 1000) AS i;

-- 部分患者有多个交叉索引
INSERT INTO empi_cross_reference (empi_id, source_system, source_org, source_patient_id, source_patient_no, match_type, match_confidence, match_time, is_active)
SELECT 
    i,
    CASE (i % 2)
        WHEN 0 THEN 'HEALTH_EXAM'
        WHEN 1 THEN 'HIS_OUTPATIENT'
    END,
    CASE (i % 2)
        WHEN 0 THEN '健康体检中心'
        WHEN 1 THEN '门诊系统'
    END,
    'SRC' || LPAD((i + 1000)::text, 8, '0'),
    'SRC' || LPAD((i + 1000)::text, 8, '0'),
    'exact',
    100.00,
    NOW() - (i % 365) * INTERVAL '1 day',
    true
FROM generate_series(1, 500) AS i;

-- =============================================
-- 5. 生成慢病档案数据
-- =============================================

INSERT INTO chronic_disease_records (patient_id, disease_type_id, disease_name, diagnosis_date, diagnosis_hospital, status, severity, treatment_plan, primary_doctor_id, primary_nurse_id, next_follow_up_date, follow_up_frequency, notes)
SELECT 
    i,
    CASE (i % 5)
        WHEN 0 THEN 1
        WHEN 1 THEN 2
        WHEN 2 THEN 3
        WHEN 3 THEN 4
        WHEN 4 THEN 5
    END,
    CASE (i % 5)
        WHEN 0 THEN '高血压'
        WHEN 1 THEN '2型糖尿病'
        WHEN 2 THEN '冠心病'
        WHEN 3 THEN '脑卒中'
        WHEN 4 THEN '慢性肾病'
    END,
    (DATE '2015-01-01' + ((i % 3650))::integer)::date,
    CASE (i % 5)
        WHEN 0 THEN '北京协和医院'
        WHEN 1 THEN '北京同仁医院'
        WHEN 2 THEN '北京阜外医院'
        WHEN 3 THEN '北京天坛医院'
        WHEN 4 THEN '北京朝阳医院'
    END,
    'active',
    CASE (i % 3)
        WHEN 0 THEN 'mild'
        WHEN 1 THEN 'moderate'
        WHEN 2 THEN 'severe'
    END,
    CASE (i % 5)
        WHEN 0 THEN '降压药物治疗，低盐饮食，定期监测血压'
        WHEN 1 THEN '口服降糖药，控制饮食，适量运动'
        WHEN 2 THEN '抗血小板治疗，调脂治疗，定期复查'
        WHEN 3 THEN '康复治疗，控制血压血糖，定期复查'
        WHEN 4 THEN '控制血压血糖，避免肾毒性药物'
    END,
    CASE (i % 5)
        WHEN 0 THEN 1
        WHEN 1 THEN 1
        WHEN 2 THEN 2
        WHEN 3 THEN 2
        WHEN 4 THEN 1
    END,
    CASE (i % 3)
        WHEN 0 THEN 3
        WHEN 1 THEN 4
        WHEN 2 THEN 5
    END,
    (DATE '2026-03-01' + ((i % 90))::integer)::date,
    CASE (i % 3)
        WHEN 0 THEN 'monthly'
        WHEN 1 THEN 'quarterly'
        WHEN 2 THEN 'biweekly'
    END,
    CASE (i % 3)
        WHEN 0 THEN '病情稳定，继续当前治疗方案'
        WHEN 1 THEN '需加强随访观察'
        WHEN 2 THEN '近期病情有变化，需调整治疗方案'
    END
FROM generate_series(1, 400) AS i;

-- =============================================
-- 6. 生成随访记录数据
-- =============================================

INSERT INTO follow_up_records (patient_id, chronic_disease_id, follow_up_date, follow_up_type, follow_up_method, status, content, health_status, medication_compliance, lifestyle_advice, next_follow_up_date, follow_up_by)
SELECT 
    i,
    i,
    (DATE '2026-01-01' + ((i % 60))::integer)::date,
    CASE (i % 3)
        WHEN 0 THEN '常规随访'
        WHEN 1 THEN '重点随访'
        WHEN 2 THEN '电话随访'
    END,
    CASE (i % 3)
        WHEN 0 THEN '门诊'
        WHEN 1 THEN '电话'
        WHEN 2 THEN '上门'
    END,
    'completed',
    CASE (i % 3)
        WHEN 0 THEN '病情稳定，继续当前治疗方案'
        WHEN 1 THEN '血压/血糖控制良好，无不适症状'
        WHEN 2 THEN '症状有所改善，建议继续观察'
    END,
    CASE (i % 3)
        WHEN 0 THEN 'good'
        WHEN 1 THEN 'fair'
        WHEN 2 THEN 'good'
    END,
    CASE (i % 3)
        WHEN 0 THEN 'good'
        WHEN 1 THEN 'fair'
        WHEN 2 THEN 'good'
    END,
    CASE (i % 3)
        WHEN 0 THEN '继续保持健康生活方式，定期复查'
        WHEN 1 THEN '注意饮食控制，适量运动'
        WHEN 2 THEN '规律服药，定期监测相关指标'
    END,
    (DATE '2026-03-01' + ((i % 90))::integer)::date,
    CASE (i % 3)
        WHEN 0 THEN 3
        WHEN 1 THEN 4
        WHEN 2 THEN 5
    END
FROM generate_series(1, 400) AS i;

-- =============================================
-- 7. 生成患者标签数据
-- =============================================

-- 为患者打上风险等级标签
INSERT INTO patient_tag (empi_id, tag_id, tag_value_id, tag_value, tag_source, is_current, is_manual, created_at)
SELECT 
    i,
    3,
    CASE 
        WHEN i % 5 = 0 THEN 9
        WHEN i % 5 = 1 THEN 7
        WHEN i % 5 = 2 THEN 7
        WHEN i % 5 = 3 THEN 8
        WHEN i % 5 = 4 THEN 9
    END,
    CASE 
        WHEN i % 5 = 0 THEN '高风险'
        WHEN i % 5 = 1 THEN '低风险'
        WHEN i % 5 = 2 THEN '低风险'
        WHEN i % 5 = 3 THEN '中风险'
        WHEN i % 5 = 4 THEN '高风险'
    END,
    'rule',
    true,
    false,
    NOW()
FROM generate_series(1, 1000) AS i;

-- 为患者打上年龄段标签
INSERT INTO patient_tag (empi_id, tag_id, tag_value_id, tag_value, tag_source, is_current, is_manual, created_at)
SELECT 
    i,
    1,
    CASE 
        WHEN (i % 60) + 1940 >= 2000 THEN 1
        WHEN (i % 60) + 1940 >= 1970 THEN 2
        ELSE 3
    END,
    CASE 
        WHEN (i % 60) + 1940 >= 2000 THEN '青年(18-35岁)'
        WHEN (i % 60) + 1940 >= 1970 THEN '中年(36-55岁)'
        ELSE '老年(56岁以上)'
    END,
    'rule',
    true,
    false,
    NOW()
FROM generate_series(1, 1000) AS i;

-- 为慢病患者打上疾病类型标签
INSERT INTO patient_tag (empi_id, tag_id, tag_value_id, tag_value, tag_source, is_current, is_manual, created_at)
SELECT 
    i,
    2,
    CASE (i % 5)
        WHEN 0 THEN 4
        WHEN 1 THEN 5
        WHEN 2 THEN 6
        WHEN 3 THEN 4
        WHEN 4 THEN 5
    END,
    CASE (i % 5)
        WHEN 0 THEN '高血压'
        WHEN 1 THEN '糖尿病'
        WHEN 2 THEN '冠心病'
        WHEN 3 THEN '高血压'
        WHEN 4 THEN '糖尿病'
    END,
    'rule',
    true,
    false,
    NOW()
FROM generate_series(1, 400) AS i;

-- =============================================
-- 统计信息
-- =============================================

SELECT 'patients' as table_name, COUNT(*) as count FROM patients
UNION ALL SELECT 'empi_master', COUNT(*) FROM empi_master
UNION ALL SELECT 'empi_cross_reference', COUNT(*) FROM empi_cross_reference
UNION ALL SELECT 'chronic_disease_records', COUNT(*) FROM chronic_disease_records
UNION ALL SELECT 'follow_up_records', COUNT(*) FROM follow_up_records
UNION ALL SELECT 'patient_tag', COUNT(*) FROM patient_tag;

-- =============================================
-- 完成
-- =============================================

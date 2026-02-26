-- =============================================
-- 健康管理系统 - 大规模测试数据生成脚本
-- 生成时间: 2026-02-26
-- 数据库: PostgreSQL 16
-- 数据量: 2500+ 患者及其关联数据
-- =============================================

-- 设置工作内存和超时
SET work_mem = '256MB';
SET statement_timeout = '300s';

-- =============================================
-- 清理现有测试数据（保留基础数据）
-- =============================================
TRUNCATE TABLE patient_tags CASCADE;
TRUNCATE TABLE follow_up_records CASCADE;
TRUNCATE TABLE chronic_disease_records CASCADE;
TRUNCATE TABLE health_exam_exam_results CASCADE;
TRUNCATE TABLE health_exam_lab_results CASCADE;
TRUNCATE TABLE health_exam CASCADE;
TRUNCATE TABLE health_records CASCADE;
TRUNCATE TABLE health_results CASCADE;
TRUNCATE TABLE inpatient_admissions CASCADE;
TRUNCATE TABLE outpatient_visits CASCADE;
TRUNCATE TABLE outpatient_diagnoses CASCADE;
TRUNCATE TABLE outpatient_prescription CASCADE;
TRUNCATE TABLE patient_contacts CASCADE;
TRUNCATE TABLE patient_diseases CASCADE;
TRUNCATE TABLE patient_insurance CASCADE;
TRUNCATE TABLE patient_profiles CASCADE;
TRUNCATE TABLE empi_cross_reference CASCADE;
TRUNCATE TABLE empi_master CASCADE;
TRUNCATE TABLE encounters CASCADE;
TRUNCATE TABLE patients CASCADE;

-- =============================================
-- 1. 科室数据 (30个科室)
-- =============================================
INSERT INTO departments (dept_name, dept_code, location, phone, description) VALUES
('心血管内科', 'D001', '门诊楼3楼', '010-68010001', '心血管疾病诊疗'),
('心血管外科', 'D002', '住院楼5楼', '010-68010002', '心脏外科手术'),
('神经内科', 'D003', '门诊楼4楼', '010-68010003', '神经系统疾病诊疗'),
('神经外科', 'D004', '住院楼6楼', '010-68010004', '神经外科手术'),
('内分泌科', 'D005', '门诊楼2楼', '010-68010005', '内分泌代谢疾病'),
('消化内科', 'D006', '门诊楼3楼', '010-68010006', '消化系统疾病'),
('消化外科', 'D007', '住院楼4楼', '010-68010007', '腹部外科手术'),
('呼吸内科', 'D008', '门诊楼4楼', '010-68010008', '呼吸系统疾病'),
('胸外科', 'D009', '住院楼5楼', '010-68010009', '胸部外科手术'),
('肾内科', 'D010', '门诊楼3楼', '010-68010010', '肾脏疾病诊疗'),
('泌尿外科', 'D011', '住院楼4楼', '010-68010011', '泌尿外科手术'),
('血液内科', 'D012', '门诊楼3楼', '010-68010012', '血液系统疾病'),
('肿瘤内科', 'D013', '门诊楼5楼', '010-68010013', '肿瘤内科治疗'),
('肿瘤外科', 'D014', '住院楼6楼', '010-68010014', '肿瘤外科手术'),
('骨科', 'D015', '门诊楼2楼', '010-68010015', '骨科疾病诊疗'),
('关节外科', 'D016', '住院楼3楼', '010-68010016', '关节置换手术'),
('脊柱外科', 'D017', '住院楼3楼', '010-68010017', '脊柱手术'),
('创伤外科', 'D018', '急诊楼1楼', '010-68010018', '创伤急诊'),
('妇产科', 'D019', '门诊楼6楼', '010-68010019', '妇产科疾病'),
('产科', 'D020', '住院楼7楼', '010-68010020', '分娩及产科手术'),
('儿科', 'D021', '门诊楼5楼', '010-68010021', '儿童疾病诊疗'),
('新生儿科', 'D022', '住院楼8楼', '010-68010022', '新生儿重症监护'),
('眼科', 'D023', '门诊楼4楼', '010-68010023', '眼部疾病'),
('耳鼻喉科', 'D024', '门诊楼4楼', '010-68010024', '耳鼻喉疾病'),
('口腔科', 'D025', '门诊楼3楼', '010-68010025', '口腔疾病'),
('皮肤性病科', 'D026', '门诊楼2楼', '010-68010026', '皮肤病诊疗'),
('精神心理科', 'D027', '门诊楼6楼', '010-68010027', '精神心理疾病'),
('感染科', 'D028', '住院楼2楼', '010-68010028', '感染性疾病'),
('康复医学科', 'D029', '康复楼1楼', '010-68010029', '康复治疗'),
('老年医学科', 'D030', '门诊楼5楼', '010-68010030', '老年综合疾病');

-- =============================================
-- 2. 员工数据 (200名医护人员)
-- =============================================
INSERT INTO dict_staff (staff_code, staff_name, gender, dept_code, title, phone, email)
SELECT
    'S' || LPAD(i::TEXT, 4, '0'),
    (ARRAY['张', '李', '王', '刘', '陈', '杨', '黄', '赵', '周', '吴',
             '郑', '孙', '马', '朱', '胡', '林', '郭', '何', '高', '罗'])[FLOOR(RANDOM() * 20)] ||
    (ARRAY['伟', '芳', '娜', '敏', '静', '丽', '强', '磊', '洋', '勇',
             '华', '明', '红', '军', '平', '建', '文', '飞', '云', '鹏'])[FLOOR(RANDOM() * 20)] ||
    CASE WHEN RANDOM() > 0.7 THEN (ARRAY['华', '明', '红', '军', '平', '建', '文', '飞'])[FLOOR(RANDOM() * 8)] ELSE '' END,
    (ARRAY['男', '女'])[FLOOR(RANDOM() * 2)],
    'D' || LPAD((i % 30 + 1)::TEXT, 3, '0'),
    (ARRAY['主任医师', '副主任医师', '主治医师', '医师', '住院医师',
             '主任护师', '副主任护师', '主管护师', '护师', '护士'])[FLOOR(RANDOM() * 10)],
    '138' || LPAD((10000000 + FLOOR(RANDOM() * 90000000))::TEXT, 8, '0'),
    'staff' || i || '@hospital.com'
FROM generate_series(1, 200) AS i;

-- =============================================
-- 3. 用户数据 (100个系统用户)
-- =============================================
INSERT INTO users (username, email, hashed_password, full_name, role, is_active)
SELECT
    'user' || i,
    'user' || i || '@health.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3NvP5C.Y6yEGkuHFpLYi',
    (SELECT staff_name FROM dict_staff WHERE staff_code = 'S' || LPAD(i::TEXT, 4, '0')),
    (ARRAY['ROLE_DOCTOR', 'ROLE_NURSE', 'ROLE_ADMIN', 'ROLE_OPERATOR'])[FLOOR(RANDOM() * 4)],
    true
FROM generate_series(1, 100) AS i;

-- =============================================
-- 4. 疾病类型数据 (50种疾病)
-- =============================================
INSERT INTO disease_types (name, category, icd_code, description, follow_up_template) VALUES
-- 心血管疾病
('原发性高血压', '心血管', 'I10', '原发性高血压病', '每2周随访一次，监测血压'),
('冠心病', '心血管', 'I25.1', '冠状动脉粥样硬化性心脏病', '每月随访，定期复查心电图'),
('急性心肌梗死', '心血管', 'I21.9', '急性心肌梗死', '每周随访，密切监测'),
('心力衰竭', '心血管', 'I50.9', '充血性心力衰竭', '每2周随访，监测心功能'),
('心律失常', '心血管', 'I49.9', '心律失常', '每月随访，动态心电图'),
('风湿性心脏病', '心血管', 'I09.9', '风湿性心脏病', '每月随访，监测心功能'),
('肺源性心脏病', '心血管', 'I27.9', '肺源性心脏病', '每月随访，监测心肺功能'),
('先天性心脏病', '心血管', 'Q24.9', '先天性心脏病', '每3月随访，评估手术时机'),
('感染性心内膜炎', '心血管', 'I33.0', '感染性心内膜炎', '每周随访，抗感染治疗'),
('主动脉夹层', '心血管', 'I71.0', '主动脉夹层', '每周随访，密切监测'),
-- 内分泌疾病
('2型糖尿病', '内分泌', 'E11.9', '非胰岛素依赖型糖尿病', '每周监测血糖，每月随访'),
('1型糖尿病', '内分泌', 'E10.9', '胰岛素依赖型糖尿病', '每日监测血糖，每周随访'),
('妊娠期糖尿病', '内分泌', 'O24', '妊娠期糖尿病', '每周监测血糖，产科随访'),
('甲状腺功能亢进', '内分泌', 'E05.9', 'Graves病', '每月随访，监测甲功'),
('甲状腺功能减退', '内分泌', 'E03.9', '甲减', '每月随访，监测甲功'),
('甲状腺炎', '内分泌', 'E06.9', '甲状腺炎', '每月随访，监测甲功'),
('库欣综合征', '内分泌', 'E24.9', '皮质醇增多症', '每月随访，激素检测'),
('嗜铬细胞瘤', '内分泌', 'D35.0', '嗜铬细胞瘤', '每2周随访，监测血压'),
('甲状旁腺功能亢进', '内分泌', 'E21.0', '甲旁亢', '每月随访，监测钙磷代谢'),
('骨质疏松症', '内分泌', 'M81.9', '骨质疏松症', '每3月随访，监测骨密度'),
-- 神经系统疾病
('脑梗死', '神经系统', 'I63.9', '脑梗死', '每2周随访，监测神经功能'),
('脑出血', '神经系统', 'I61.9', '脑出血', '每周随访，监测病情变化'),
('短暂性脑缺血发作', '神经系统', 'G45.9', 'TIA', '每2周随访，预防卒中'),
('帕金森病', '神经系统', 'G20', '帕金森病', '每月随访，调整用药'),
('阿尔茨海默病', '神经系统', 'G30.9', '老年痴呆症', '每月随访，认知评估'),
('癫痫', '神经系统', 'G40.9', '癫痫', '每月随访，监测脑电图'),
('偏头痛', '神经系统', 'G43.9', '偏头痛', '每2月随访，调整预防用药'),
('面神经炎', '神经系统', 'G51.0', '面神经麻痹', '每2周随访，神经功能评估'),
('重症肌无力', '神经系统', 'G70.0', '重症肌无力', '每2周随访，调整免疫治疗'),
('运动神经元病', '神经系统', 'G12.2', '肌萎缩侧索硬化', '每月随访，支持治疗'),
-- 呼吸系统疾病
('慢性阻塞性肺疾病', '呼吸系统', 'J44.9', 'COPD', '每月随访，监测肺功能'),
('支气管哮喘', '呼吸系统', 'J45.9', '支气管哮喘', '每月随访，峰流速监测'),
('支气管扩张', '呼吸系统', 'J47', '支气管扩张症', '每2月随访，预防感染'),
('肺源性心脏病', '呼吸系统', 'J43.8', '肺心病', '每月随访，监测心肺功能'),
('肺结核', '呼吸系统', 'A15', '肺结核', '每2周随访，监测痰菌'),
('肺炎', '呼吸系统', 'J18.9', '肺炎', '每周随访，抗感染治疗'),
('肺栓塞', '呼吸系统', 'I26.9', '肺栓塞', '每周随访，抗凝监测'),
('间质性肺病', '呼吸系统', 'J84.9', '间质性肺病', '每月随访，HRCT复查'),
('睡眠呼吸暂停', '呼吸系统', 'G47.3', '睡眠呼吸暂停综合征', '每2月随访，PSG监测'),
('肺癌', '呼吸系统', 'C34.9', '支气管肺癌', '每月随访，抗肿瘤治疗'),
-- 消化系统疾病
('慢性胃炎', '消化系统', 'K29.5', '慢性胃炎', '每2月随访，注意饮食'),
('消化性溃疡', '消化系统', 'K27.9', '胃十二指肠溃疡', '每2月随访，胃镜复查'),
('肝硬化', '消化系统', 'K74.6', '肝硬化', '每月随访，监测肝功能'),
('脂肪肝', '消化系统', 'K76.0', '脂肪肝', '每3月随访，肝功能及B超'),
('急性胰腺炎', '消化系统', 'K85.9', '急性胰腺炎', '每周随访，监测淀粉酶'),
('慢性胰腺炎', '消化系统', 'K86.1', '慢性胰腺炎', '每2月随访，监测胰功能'),
('炎症性肠病', '消化系统', 'K50.9', '克罗恩病', '每月随访，内镜监测'),
('肠易激综合征', '消化系统', 'K58.9', 'IBS', '每2月随访，症状评估'),
('胃癌', '消化系统', 'C16.9', '胃癌', '每月随访，抗肿瘤治疗'),
('结直肠癌', '消化系统', 'C18.9', '结直肠癌', '每月随访，抗肿瘤治疗'),
-- 泌尿系统疾病
('慢性肾脏病', '泌尿系统', 'N18.9', '慢性肾功能不全', '每月随访，监测肾功能'),
('慢性肾小球肾炎', '泌尿系统', 'N03.9', '慢性肾炎', '每月随访，尿蛋白监测'),
('肾病综合征', '泌尿系统', 'N04.9', '肾病综合征', '每2周随访，水肿监测'),
('尿路感染', '泌尿系统', 'N39.0', '尿路感染', '每周随访，尿常规复查'),
('前列腺增生', '泌尿系统', 'N40', '前列腺肥大', '每3月随访，监测PSA'),
('膀胱癌', '泌尿系统', 'C67.9', '膀胱癌', '每月随访，膀胱镜复查'),
('肾结石', '泌尿系统', 'N20.0', '肾结石', '每2月随访，影像学检查'),
('慢性前列腺炎', '泌尿系统', 'N41.1', '慢性前列腺炎', '每2月随访，症状评估');

-- =============================================
-- 5. 患者数据 (2500人)
-- =============================================
WITH
surnames AS (
    SELECT unnest(ARRAY['王', '李', '张', '刘', '陈', '杨', '赵', '黄', '周', '吴',
                         '徐', '孙', '胡', '朱', '高', '林', '何', '郭', '马', '罗',
                         '梁', '宋', '郑', '谢', '韩', '唐', '冯', '于', '董', '萧',
                         '程', '曹', '袁', '邓', '许', '傅', '沈', '曾', '彭', '吕',
                         '苏', '卢', '蒋', '蔡', '贾', '丁', '魏', '薛', '叶', '阎']) AS name
),
given_names_1 AS (
    SELECT unnest(ARRAY['伟', '芳', '娜', '敏', '静', '丽', '强', '磊', '洋', '勇',
                         '华', '明', '红', '军', '平', '建', '文', '飞', '云', '鹏',
                         '婷', '雪', '燕', '婷', '霞', '娟', '琴', '兰', '萍', '慧',
                         '斌', '静', '超', '勇', '军', '杰', '浩', '宇', '轩', '然']) AS name
),
given_names_2 AS (
    SELECT unnest(ARRAY['华', '明', '红', '军', '平', '建', '文', '飞', '云', '鹏',
                         '国', '志', '海', '波', '涛', '林', '光', '春', '生', '德',
                         '成', '东', '荣', '茂', '修', '洪', '天', '长', '山', '仁',
                         '福', '贵', '祥', '瑞', '英', '俊', '良', '才', '信', '义']) AS name
),
provinces AS (
    SELECT unnest(ARRAY['北京市', '上海市', '广东省广州市', '广东省深圳市', '浙江省杭州市',
                         '江苏省南京市', '四川省成都市', '湖北省武汉市', '陕西省西安市', '河南省郑州市',
                         '山东省济南市', '辽宁省沈阳市', '黑龙江省哈尔滨市', '吉林省长春市', '山西省太原市',
                         '河北省石家庄市', '湖南省长沙市', '安徽省合肥市', '福建省福州市', '江西省南昌市',
                         '云南省昆明市', '贵州省贵阳市', '广西壮族自治区南宁市', '海南省海口市', '重庆市']) AS name
)
INSERT INTO patients (
    user_id, patient_number, first_name, last_name, full_name,
    id_number, id_type, gender_code, gender_name,
    date_of_birth, age,
    nationality, ethnicity,
    phone_number, email,
    emergency_contact_name, emergency_contact_phone, relationship_to_patient,
    province, city, district, address, postal_code,
    blood_type, rh_factor,
    allergies, chronic_diseases, family_history,
    smoking_status, alcohol_consumption, height, weight, bmi,
    patient_status, registration_date,
    primary_doctor_id, primary_nurse_id, department_id,
    risk_level, tags,
    created_at, updated_at
)
SELECT
    CASE WHEN RANDOM() > 0.7 THEN (FLOOR(RANDOM() * 100) + 1)::INTEGER ELSE NULL END,
    'P' || LPAD(i::TEXT, 7, '0'),
    (SELECT name FROM given_names_1 ORDER BY RANDOM() LIMIT 1),
    (SELECT name FROM surnames ORDER BY RANDOM() LIMIT 1),
    (SELECT name FROM surnames ORDER BY RANDOM() LIMIT 1) ||
    (SELECT name FROM given_names_1 ORDER BY RANDOM() LIMIT 1) ||
    CASE WHEN RANDOM() > 0.6 THEN (SELECT name FROM given_names_2 ORDER BY RANDOM() LIMIT 1) ELSE '' END,
    -- 身份证号 (18位)
    LPAD((FLOOR(RANDOM() * 900000000000000000) + 100000000000000000)::BIGINT::TEXT, 18, '0'),
    'ID_CARD',
    CASE WHEN RANDOM() > 0.5 THEN '1' ELSE '2' END,
    CASE WHEN RANDOM() > 0.5 THEN '男' ELSE '女' END,
    -- 出生日期 (18-85岁)
    (CURRENT_DATE - INTERVAL '18 years' - (RANDOM() * 67 * INTERVAL '1 year'))::DATE,
    FLOOR(18 + RANDOM() * 67)::INTEGER,
    '中国',
    (ARRAY['汉族', '壮族', '回族', '满族', '维吾尔族', '苗族', '彝族', '土家族',
             '藏族', '蒙古族', '侗族', '布依族', '瑶族', '白族', '朝鲜族'])[FLOOR(RANDOM() * 15)],
    -- 手机号
    '1' || (ARRAY['3', '5', '7', '8', '9'])[FLOOR(RANDOM() * 5)] ||
    LPAD((FLOOR(RANDOM() * 1000000000))::TEXT, 9, '0'),
    CASE WHEN RANDOM() > 0.6 THEN 'patient' || i || '@email.com' ELSE NULL END,
    -- 紧急联系人
    (SELECT name FROM surnames ORDER BY RANDOM() LIMIT 1) ||
    (SELECT name FROM given_names_1 ORDER BY RANDOM() LIMIT 1),
    '1' || (ARRAY['3', '5', '7', '8', '9'])[FLOOR(RANDOM() * 5)] ||
    LPAD((FLOOR(RANDOM() * 1000000000))::TEXT, 9, '0'),
    (ARRAY['配偶', '父母', '子女', '兄弟姐妹', '其他'])[FLOOR(RANDOM() * 5)],
    -- 地址
    (SELECT name FROM provinces ORDER BY RANDOM() LIMIT 1),
    (ARRAY['朝阳区', '海淀区', '西城区', '东城区', '丰台区', '浦东新区', '徐汇区',
             '静安区', '天河区', '福田区', '西湖区', '鼓楼区', '武侯区', '洪山区',
             '雁塔区', '金水区', '和平区', '河西区', '南开区', '江岸区'])[FLOOR(RANDOM() * 20)],
    (SELECT name FROM given_names_2 ORDER BY RANDOM() LIMIT 1) || '街道',
    FLOOR(RANDOM() * 999 + 1)::TEXT || '号',
    CASE WHEN RANDOM() > 0.5 THEN LPAD((FLOOR(RANDOM() * 900000) + 100000)::TEXT, 6, '0') ELSE NULL END,
    -- 血型
    (ARRAY['A型', 'B型', 'AB型', 'O型'])[FLOOR(RANDOM() * 4)],
    (ARRAY['阳性', '阴性'])[FLOOR(RANDOM() * 2)],
    -- 过敏史、疾病史、家族史
    CASE WHEN RANDOM() > 0.85 THEN '["青霉素"]'
         WHEN RANDOM() > 0.85 THEN '["磺胺类药物"]'
         WHEN RANDOM() > 0.85 THEN '["头孢菌素"]'
         WHEN RANDOM() > 0.95 THEN '["阿司匹林", "碘造影剂"]'
         ELSE NULL END,
    CASE WHEN RANDOM() > 0.7 THEN '["高血压"]'
         WHEN RANDOM() > 0.8 THEN '["糖尿病"]'
         WHEN RANDOM() > 0.85 THEN '["冠心病"]'
         WHEN RANDOM() > 0.9 THEN '["慢性胃炎"]'
         ELSE NULL END,
    CASE WHEN RANDOM() > 0.6 THEN '["高血压"]'
         WHEN RANDOM() > 0.75 THEN '["糖尿病"]'
         WHEN RANDOM() > 0.85 THEN '["冠心病"]'
         ELSE NULL END,
    -- 生活习惯
    (ARRAY['从不吸烟', '已戒烟', '偶尔吸烟', '经常吸烟'])[FLOOR(RANDOM() * 4)],
    (ARRAY['从不饮酒', '偶尔饮酒', '经常饮酒', '已戒酒'])[FLOOR(RANDOM() * 4)],
    ROUND((150 + RANDOM() * 40)::NUMERIC, 1), -- 身高 cm
    ROUND((45 + RANDOM() * 60)::NUMERIC, 1), -- 体重 kg
    NULL, -- BMI 将在之后计算
    -- 状态
    (ARRAY['ACTIVE', 'ACTIVE', 'ACTIVE', 'ACTIVE', 'INACTIVE'])[FLOOR(RANDOM() * 5)],
    CURRENT_DATE - (RANDOM() * 365 * 10 * INTERVAL '1 day'),
    -- 医生护士
    (FLOOR(RANDOM() * 200) + 1)::INTEGER,
    (FLOOR(RANDOM() * 200) + 1)::INTEGER,
    (FLOOR(RANDOM() * 30) + 1)::INTEGER,
    -- 风险等级
    CASE
        WHEN RANDOM() > 0.9 THEN 'critical'
        WHEN RANDOM() > 0.75 THEN 'high'
        WHEN RANDOM() > 0.5 THEN 'medium'
        ELSE 'low'
    END,
    CASE
        WHEN RANDOM() > 0.7 THEN '["VIP"]'
        WHEN RANDOM() > 0.8 THEN '["慢性病管理"]'
        WHEN RANDOM() > 0.9 THEN '["高危监护"]'
        ELSE NULL
    END,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM generate_series(1, 2500) AS i;

-- 更新BMI
UPDATE patients SET bmi = ROUND((weight / ((height/100) * (height/100)))::NUMERIC, 2)
WHERE height IS NOT NULL AND weight IS NOT NULL;

-- =============================================
-- 6. EMPI 主索引数据
-- =============================================
INSERT INTO empi_master (
    empi_id, full_name, gender_code, gender_name,
    date_of_birth, id_number, phone_number,
    address, source_system, created_at, updated_at
)
SELECT
    'EMPI' || LPAD(patient_id::TEXT, 8, '0'),
    full_name,
    gender_code,
    gender_name,
    date_of_birth,
    id_number,
    phone_number,
    province || city || district || address,
    'HEALTH_SYSTEM',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM patients;

-- 创建患者与EMPI的交叉引用
INSERT INTO empi_cross_reference (
    empi_id, patient_id, source_system,
    source_patient_id, match_score, created_at
)
SELECT
    'EMPI' || LPAD(p.patient_id::TEXT, 8, '0'),
    p.patient_id,
    'HEALTH_SYSTEM',
    p.patient_number::TEXT,
    100.0,
    CURRENT_TIMESTAMP
FROM patients p;

-- =============================================
-- 7. 慢病档案数据 (3500条)
-- =============================================
INSERT INTO chronic_disease_records (
    patient_id, patient_name, patient_no,
    disease_type_id, disease_name, disease_category,
    diagnosis_date, diagnosis_hospital, diagnosis_doctor, icd_code,
    severity, stage,
    management_plan, follow_up_frequency, next_follow_up,
    status, last_follow_up_date, follow_up_count, risk_score,
    notes, created_at, updated_at
)
SELECT
    p.patient_id,
    p.full_name,
    p.patient_number,
    dt.id,
    dt.name,
    dt.category,
    (CURRENT_DATE - (RANDOM() * 365 * 8 * INTERVAL '1 day'))::DATE,
    (ARRAY['北京协和医院', '北京301医院', '北京大学第一医院', '北京朝阳医院',
           '上海瑞金医院', '上海华山医院', '广州中山医院', '华西医院',
           '武汉同济医院', '西安交大一附院', '中日友好医院', '广东省人民医院'])[FLOOR(RANDOM() * 12)],
    (SELECT staff_name FROM dict_staff WHERE staff_code = 'S' || LPAD((FLOOR(RANDOM() * 200) + 1)::TEXT, 4, '0')),
    dt.icd_code,
    (ARRAY['mild', 'moderate', 'severe', 'critical'])[FLOOR(RANDOM() * 4)],
    (ARRAY['早期', '中期', '晚期', '终末期', NULL])[FLOOR(RANDOM() * 5)],
    dt.follow_up_template,
    CASE
        WHEN dt.category = '心血管' THEN (FLOOR(RANDOM() * 3) + 1) * 7
        WHEN dt.category = '内分泌' THEN (FLOOR(RANDOM() * 2) + 1) * 7
        WHEN dt.category = '神经系统' THEN 14
        WHEN dt.category = '呼吸系统' THEN 21
        ELSE 30
    END,
    CURRENT_DATE + (RANDOM() * 60 * INTERVAL '1 day'),
    (ARRAY['active', 'stable', 'controlled', 'worsening', 'remission'])[FLOOR(RANDOM() * 5)],
    CURRENT_DATE - (RANDOM() * 90 * INTERVAL '1 day'),
    (FLOOR(RANDOM() * 20) + 1)::INTEGER,
    (FLOOR(RANDOM() * 100) + 1)::INTEGER,
    '患者定期随访中，病情' || (ARRAY['稳定', '好转', '需密切关注'])[FLOOR(RANDOM() * 3)],
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM patients p
CROSS JOIN disease_types dt
WHERE RANDOM() > 0.3  -- 约70%的患者有慢病
ORDER BY p.patient_id, RANDOM()
LIMIT 3500;

-- =============================================
-- 8. 随访记录数据 (6000条)
-- =============================================
INSERT INTO follow_up_records (
    chronic_record_id, patient_id, patient_name, patient_no,
    follow_up_type, follow_up_date,
    symptoms, vital_signs,
    medication_compliance, lifestyle,
    condition_assessment, intervention, next_plan,
    follow_up_staff, notes, created_at, updated_at
)
SELECT
    cdr.id,
    cdr.patient_id,
    cdr.patient_name,
    cdr.patient_no,
    (ARRAY['outpatient', 'phone', 'home', 'wechat', 'video', 'emergency'])[FLOOR(RANDOM() * 6)],
    (CURRENT_DATE - (RANDOM() * 365 * INTERVAL '1 day'))::DATE,
    (ARRAY['无明显不适', '轻微头晕', '乏力', '食欲下降', '睡眠欠佳', '腰酸背痛',
             '咳嗽咳痰', '胸闷气短', '心悸', '多尿多饮', '视物模糊',
             '肢体麻木', '头痛', '恶心呕吐', '关节疼痛', '皮疹'])[FLOOR(RANDOM() * 17)],
    jsonb_build_object(
        'bloodPressure', jsonb_build_array(
            ROUND((90 + RANDOM() * 70)::NUMERIC, 1),
            ROUND((60 + RANDOM() * 40)::NUMERIC, 1)
        ),
        'heartRate', ROUND((60 + RANDOM() * 50)::NUMERIC, 1),
        'bloodSugar', ROUND((4 + RANDOM() * 12)::NUMERIC, 2),
        'weight', ROUND((45 + RANDOM() * 60)::NUMERIC, 1),
        'temperature', ROUND((36 + RANDOM() * 1.5)::NUMERIC, 2)
    ),
    (ARRAY['good', 'fair', 'poor', 'none'])[FLOOR(RANDOM() * 4)],
    jsonb_build_object(
        'diet', (ARRAY['正常饮食', '清淡饮食', '低盐低脂饮食', '糖尿病饮食',
                       '低蛋白饮食', '控制饮食', '无特殊'])[FLOOR(RANDOM() * 7)],
        'exercise', (ARRAY['规律运动', '偶尔运动', '很少运动', '卧床休息'])[FLOOR(RANDOM() * 4)],
        'smoking', RANDOM() > 0.7,
        'drinking', RANDOM() > 0.8
    ),
    (ARRAY['improved', 'stable', 'worsened', 'relapsed', 'recovered'])[FLOOR(RANDOM() * 5)],
    (ARRAY['继续当前方案', '调整用药剂量', '增加药物种类', '减少药物种类',
             '增加复查频次', '建议专科就诊', '加强健康教育', '调整生活方式',
             '预约下次检查', '办理住院'])[FLOOR(RANDOM() * 10)],
    (ARRAY['1周后复查', '2周后复查', '1月后随访', '3月后复查',
             '病情变化随时就诊', '继续观察', '预约专科门诊'])[FLOOR(RANDOM() * 7)],
    (SELECT staff_code FROM dict_staff ORDER BY RANDOM() LIMIT 1),
    '随访完成，患者病情' || (ARRAY['稳定', '好转', '需进一步观察'])[FLOOR(RANDOM() * 3)],
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM chronic_disease_records cdr
CROSS JOIN generate_series(1, FLOOR(RANDOM() * 3 + 1)) AS g
WHERE cdr.id <= 3500
LIMIT 6000;

-- =============================================
-- 9. 体检记录数据 (2500条)
-- =============================================
INSERT INTO health_exam (
    patient_id, patient_name, patient_no,
    exam_no, exam_date, exam_type, exam_org,
    conclusion, suggestion,
    doctor_id, created_at, updated_at
)
SELECT
    p.patient_id,
    p.full_name,
    p.patient_number,
    'EXAM' || LPAD(ROW_NUMBER() OVER (ORDER BY p.patient_id)::TEXT, 8, '0'),
    (CURRENT_DATE - (RANDOM() * 365 * 2 * INTERVAL '1 day'))::DATE,
    (ARRAY['年度体检', '入职体检', '离退休体检', '专项体检',
             '健康体检', '预防性体检', '职业健康体检'])[FLOOR(RANDOM() * 7)],
    (ARRAY['健康管理中心', '体检中心', '医院体检科', '社区卫生服务中心'])[FLOOR(RANDOM() * 4)],
    (ARRAY['体检结果基本正常', '血压偏高，建议复查', '血糖偏高，建议内分泌科就诊',
             '血脂偏高，建议控制饮食', '肝功能轻度异常', '肾功能轻度异常',
             '心电图ST-T改变', '胸部CT未见明显异常', '腹部B超轻度脂肪肝',
             '甲状腺结节，建议复查', '肺部小结节，建议定期随访',
             '前列腺增生', '子宫肌瘤', '胆囊结石', '肝囊肿', '肾囊肿'])[FLOOR(RANDOM() * 16)],
    (ARRAY['建议定期复查', '建议低盐低脂饮食', '建议适量运动', '建议戒烟限酒',
             '建议控制体重', '建议规律作息', '建议3个月后复查', '建议专科进一步诊治',
             '建议定期监测血压', '建议定期监测血糖'])[FLOOR(RANDOM() * 10)],
    (FLOOR(RANDOM() * 200) + 1)::INTEGER,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM patients p
WHERE RANDOM() > 0.3
LIMIT 2500;

-- =============================================
-- 10. 体检化验结果数据 (5000条)
-- =============================================
-- 血常规结果
INSERT INTO health_exam_lab_results (
    exam_id, test_name, test_code, result, unit,
    reference_range, abnormal_flag, created_at
)
SELECT
    he.id,
    (ARRAY['白细胞计数', '红细胞计数', '血红蛋白', '血小板计数',
             '中性粒细胞百分比', '淋巴细胞百分比', '单核细胞百分比',
             '红细胞压积', '平均红细胞体积', '平均血红蛋白含量'])[FLOOR(RANDOM() * 10)],
    (ARRAY['WBC', 'RBC', 'HGB', 'PLT', 'NEUT%', 'LYM%', 'MONO%',
             'HCT', 'MCV', 'MCH'])[FLOOR(RANDOM() * 10)],
    ROUND((3 + RANDOM() * 10)::NUMERIC, 2),
    (ARRAY['10^9/L', '10^12/L', 'g/L', '10^9/L', '%', '%', '%', '%', 'fL', 'pg'])[FLOOR(RANDOM() * 10)],
    CASE
        WHEN FLOOR(RANDOM() * 10) = 0 THEN '3.5-9.5'
        WHEN FLOOR(RANDOM() * 10) = 1 THEN '4.0-5.5'
        WHEN FLOOR(RANDOM() * 10) = 2 THEN '120-160'
        WHEN FLOOR(RANDOM() * 10) = 3 THEN '100-300'
        WHEN FLOOR(RANDOM() * 10) = 4 THEN '40-75'
        WHEN FLOOR(RANDOM() * 10) = 5 THEN '20-50'
        WHEN FLOOR(RANDOM() * 10) = 6 THEN '3-12'
        WHEN FLOOR(RANDOM() * 10) = 7 THEN '35-50'
        WHEN FLOOR(RANDOM() * 10) = 8 THEN '80-100'
        ELSE '27-34'
    END,
    RANDOM() > 0.85,
    CURRENT_TIMESTAMP
FROM health_exam he
CROSS JOIN generate_series(1, FLOOR(RANDOM() * 2 + 1)) AS g
WHERE he.id <= 2500
LIMIT 3000;

-- 生化结果
INSERT INTO health_exam_lab_results (
    exam_id, test_name, test_code, result, unit,
    reference_range, abnormal_flag, created_at
)
SELECT
    he.id,
    (ARRAY['空腹血糖', '餐后2小时血糖', '糖化血红蛋白', '总胆固醇',
             '甘油三酯', '高密度脂蛋白', '低密度脂蛋白', '肌酐',
             '尿素氮', '尿酸', '丙氨酸转氨酶', '天冬氨酸转氨酶'])[FLOOR(RANDOM() * 12)],
    (ARRAY['FPG', '2hPG', 'HbA1c', 'TC', 'TG', 'HDL-C', 'LDL-C',
             'Cr', 'BUN', 'UA', 'ALT', 'AST'])[FLOOR(RANDOM() * 12)],
    ROUND((3 + RANDOM() * 10)::NUMERIC, 2),
    (ARRAY['mmol/L', 'mmol/L', '%', 'mmol/L', 'mmol/L', 'mmol/L', 'mmol/L',
             'μmol/L', 'mmol/L', 'μmol/L', 'U/L', 'U/L'])[FLOOR(RANDOM() * 12)],
    CASE
        WHEN FLOOR(RANDOM() * 12) = 0 THEN '3.9-6.1'
        WHEN FLOOR(RANDOM() * 12) = 1 THEN '<7.8'
        WHEN FLOOR(RANDOM() * 12) = 2 THEN '4-6'
        WHEN FLOOR(RANDOM() * 12) = 3 THEN '<5.2'
        WHEN FLOOR(RANDOM() * 12) = 4 THEN '<1.7'
        WHEN FLOOR(RANDOM() * 12) = 5 THEN '>1.0'
        WHEN FLOOR(RANDOM() * 12) = 6 THEN '<3.4'
        WHEN FLOOR(RANDOM() * 12) = 7 THEN '44-133'
        WHEN FLOOR(RANDOM() * 12) = 8 THEN '2.9-8.2'
        WHEN FLOOR(RANDOM() * 12) = 9 THEN '150-420'
        WHEN FLOOR(RANDOM() * 12) = 10 THEN '0-40'
        ELSE '0-40'
    END,
    RANDOM() > 0.8,
    CURRENT_TIMESTAMP
FROM health_exam he
CROSS JOIN generate_series(1, FLOOR(RANDOM() * 1 + 1)) AS g
WHERE he.id > 1500 AND he.id <= 2500
LIMIT 2000;

-- =============================================
-- 11. 体检检查结果数据 (3000条)
-- =============================================
INSERT INTO health_exam_exam_results (
    exam_id, exam_item, exam_code, result, finding,
    abnormal_flag, doctor_id, created_at
)
SELECT
    he.id,
    (ARRAY['胸部CT', '心电图', '腹部B超', '甲状腺B超', '心脏彩超',
             '颈动脉彩超', '肝胆胰脾B超', '泌尿系B超', '妇科B超', '乳腺B超',
             '骨密度检查', '肺功能检查', '眼底检查', '听力测试'])[FLOOR(RANDOM() * 14)],
    (ARRAY['CT', 'ECG', 'US', 'US', 'ECHO', 'US', 'US', 'US', 'US', 'US',
             'DEXA', 'PFT', 'FUNDUS', 'AUDIO'])[FLOOR(RANDOM() * 14)],
    (ARRAY['未见明显异常', '轻度异常', '边界不清', '形态规则', '密度增高',
             '回声增强', '钙化灶', '小结节', '囊性变', '纹理增粗'])[FLOOR(RANDOM() * 10)],
    CASE
        WHEN RANDOM() > 0.8 THEN
            (ARRAY['双肺纹理增多', '窦性心律', '脂肪肝', '甲状腺结节',
                     '左室舒张功能减低', '颈动脉内膜增厚', '肝囊肿',
                     '肾结石', '子宫肌瘤', '乳腺增生'])[FLOOR(RANDOM() * 10)]
        WHEN RANDOM() > 0.9 THEN
            (ARRAY['肺小结节', 'ST-T改变', '胆囊结石', '甲状腺结节(TI-RADS 3类)',
                     '二尖瓣轻度反流', '颈动脉斑块', '肝血管瘤',
                     '肾囊肿', '卵巢囊肿', '乳腺结节'])[FLOOR(RANDOM() * 10)]
        ELSE '未见异常'
    END,
    RANDOM() > 0.75,
    (FLOOR(RANDOM() * 200) + 1)::INTEGER,
    CURRENT_TIMESTAMP
FROM health_exam he
CROSS JOIN generate_series(1, FLOOR(RANDOM() * 2 + 1)) AS g
WHERE he.id <= 2500
LIMIT 3000;

-- =============================================
-- 12. 健康档案数据 (3000条)
-- =============================================
INSERT INTO health_records (
    patient_id, patient_name, patient_no,
    record_date, record_type, chief_complaint,
    present_illness, past_history, personal_history, family_history,
    physical_exam, diagnosis, treatment, prognosis,
    doctor_id, created_at, updated_at
)
SELECT
    p.patient_id,
    p.full_name,
    p.patient_number,
    (CURRENT_DATE - (RANDOM() * 365 * 3 * INTERVAL '1 day'))::DATE,
    (ARRAY['outpatient', 'emergency', 'consultation', 'follow_up', 'health_check'])[FLOOR(RANDOM() * 5)],
    (ARRAY['头痛', '发热', '咳嗽', '腹痛', '胸痛', '头晕', '乏力', '恶心呕吐',
             '关节痛', '皮疹', '心悸', '失眠', '食欲不振', '体重下降', '水肿'])[FLOOR(RANDOM() * 15)],
    '患者' || (ARRAY['1天前', '3天前', '1周前', '半月前', '1月前'])[FLOOR(RANDOM() * 5)] ||
    '无明显诱因出现' || (ARRAY['头痛', '发热', '咳嗽', '腹痛'])[FLOOR(RANDOM() * 4)] ||
    '，伴有' || (ARRAY['轻微', '中度', '严重'])[FLOOR(RANDOM() * 3)] || '不适',
    COALESCE(p.medical_history, '既往体健'),
    '否认药物过敏史',
    COALESCE(p.family_history, '否认家族遗传病史'),
    jsonb_build_object(
        'temperature', ROUND((36 + RANDOM() * 2)::NUMERIC, 1),
        'pulse', ROUND((70 + RANDOM() * 30)::NUMERIC, 1),
        'respiration', ROUND((16 + RANDOM() * 8)::NUMERIC, 1),
        'bloodPressure', jsonb_build_array(
            ROUND((100 + RANDOM() * 50)::NUMERIC, 1),
            ROUND((60 + RANDOM() * 30)::NUMERIC, 1)
        )
    ),
    (ARRAY['上呼吸道感染', '急性支气管炎', '急性胃肠炎', '高血压病', '2型糖尿病',
             '冠心病', '偏头痛', '功能性消化不良', '焦虑状态', '待查'])[FLOOR(RANDOM() * 10)],
    (ARRAY['对症支持治疗', '抗感染治疗', '降压治疗', '降糖治疗', '止痛治疗',
             '药物治疗', '物理治疗', '建议休息', '建议进一步检查', '转上级医院'])[FLOOR(RANDOM() * 10)],
    (ARRAY['良好', '稳定', '需观察', '待进一步评估'])[FLOOR(RANDOM() * 4)],
    (FLOOR(RANDOM() * 200) + 1)::INTEGER,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM patients p
WHERE RANDOM() > 0.4
LIMIT 3000;

-- =============================================
-- 13. 健康指标结果数据 (4000条)
-- =============================================
INSERT INTO health_results (
    health_record_id, patient_id,
    indicator_name, indicator_code, value, unit,
    reference_range, abnormal_flag, measure_time, created_at
)
SELECT
    hr.id,
    hr.patient_id,
    (ARRAY['收缩压', '舒张压', '心率', '呼吸', '体温', '血氧饱和度',
             '空腹血糖', '体重', 'BMI', '腰围'])[FLOOR(RANDOM() * 10)],
    (ARRAY['SBP', 'DBP', 'HR', 'RR', 'T', 'SpO2', 'FPG', 'WT', 'BMI', 'WC'])[FLOOR(RANDOM() * 10)],
    ROUND((CASE FLOOR(RANDOM() * 10)
        WHEN 0 THEN 90 + RANDOM() * 70  -- SBP
        WHEN 1 THEN 60 + RANDOM() * 40  -- DBP
        WHEN 2 THEN 60 + RANDOM() * 40  -- HR
        WHEN 3 THEN 12 + RANDOM() * 8   -- RR
        WHEN 4 THEN 36 + RANDOM() * 1.5 -- T
        WHEN 5 THEN 95 + RANDOM() * 5   -- SpO2
        WHEN 6 THEN 4 + RANDOM() * 8    -- FPG
        WHEN 7 THEN 45 + RANDOM() * 60  -- WT
        WHEN 8 THEN 18 + RANDOM() * 20  -- BMI
        ELSE 60 + RANDOM() * 40         -- WC
    END)::NUMERIC, 2),
    (ARRAY['mmHg', 'mmHg', '次/分', '次/分', '℃', '%', 'mmol/L', 'kg',
             'kg/m²', 'cm'])[FLOOR(RANDOM() * 10)],
    CASE
        WHEN FLOOR(RANDOM() * 10) = 0 THEN '90-140'
        WHEN FLOOR(RANDOM() * 10) = 1 THEN '60-90'
        WHEN FLOOR(RANDOM() * 10) = 2 THEN '60-100'
        WHEN FLOOR(RANDOM() * 10) = 3 THEN '12-20'
        WHEN FLOOR(RANDOM() * 10) = 4 THEN '36-37.5'
        WHEN FLOOR(RANDOM() * 10) = 5 THEN '95-100'
        WHEN FLOOR(RANDOM() * 10) = 6 THEN '3.9-6.1'
        WHEN FLOOR(RANDOM() * 10) = 7 THEN '45-80'
        WHEN FLOOR(RANDOM() * 10) = 8 THEN '18.5-25'
        ELSE '男<90 女<85'
    END,
    RANDOM() > 0.8,
    CURRENT_TIMESTAMP - (RANDOM() * 365 * INTERVAL '1 day'),
    CURRENT_TIMESTAMP
FROM health_records hr
CROSS JOIN generate_series(1, FLOOR(RANDOM() * 2 + 1)) AS g
WHERE hr.id <= 3000
LIMIT 4000;

-- =============================================
-- 14. 门诊就诊数据 (3500条)
-- =============================================
INSERT INTO outpatient_visits (
    patient_id, patient_name, patient_no,
    visit_no, visit_date, visit_type, department_id,
    chief_complaint, diagnosis, treatment,
    doctor_id, status, created_at, updated_at
)
SELECT
    p.patient_id,
    p.full_name,
    p.patient_number,
    'OV' || LPAD(ROW_NUMBER() OVER (ORDER BY p.patient_id)::TEXT, 10, '0'),
    (CURRENT_DATE - (RANDOM() * 365 * 2 * INTERVAL '1 day'))::DATE,
    (ARRAY['initial', 'follow_up', 'consultation', 'emergency'])[FLOOR(RANDOM() * 4)],
    (FLOOR(RANDOM() * 30) + 1)::INTEGER,
    (ARRAY['头痛', '发热', '咳嗽咳痰', '腹痛腹泻', '胸闷气短', '关节痛',
             '皮疹瘙痒', '恶心呕吐', '头晕', '乏力'])[FLOOR(RANDOM() * 10)],
    (ARRAY['上呼吸道感染', '急性胃炎', '高血压病', '2型糖尿病', '冠心病',
             '偏头痛', '关节炎', '皮炎', '待查', '健康体检'])[FLOOR(RANDOM() * 10)],
    (ARRAY['药物治疗', '物理治疗', '建议住院', '进一步检查', '观察随访'])[FLOOR(RANDOM() * 5)],
    (FLOOR(RANDOM() * 200) + 1)::INTEGER,
    (ARRAY['completed', 'pending', 'cancelled'])[FLOOR(RANDOM() * 3)],
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM patients p
WHERE RANDOM() > 0.4
LIMIT 3500;

-- =============================================
-- 15. 住院数据 (500条)
-- =============================================
INSERT INTO inpatient_admissions (
    patient_id, patient_name, patient_no,
    admission_no, admission_date, discharge_date, department_id,
    admission_type, diagnosis, primary_diagnosis_code,
    condition_on_admission, condition_on_discharge,
    treating_doctor, status, created_at, updated_at
)
SELECT
    p.patient_id,
    p.full_name,
    p.patient_number,
    'IP' || LPAD(ROW_NUMBER() OVER (ORDER BY p.patient_id)::TEXT, 8, '0'),
    (CURRENT_DATE - (RANDOM() * 365 * INTERVAL '1 day'))::DATE,
    CASE WHEN RANDOM() > 0.7 THEN (CURRENT_DATE - (RANDOM() * 30 * INTERVAL '1 day'))::DATE ELSE NULL END,
    (FLOOR(RANDOM() * 30) + 1)::INTEGER,
    (ARRAY['emergency', 'elective', 'transfer'])[FLOOR(RANDOM() * 3)],
    (ARRAY['肺炎', '急性心肌梗死', '脑梗死', '急性阑尾炎', '胆结石',
             '骨折', '糖尿病酮症酸中毒', '慢性阻塞性肺病急性加重',
             '高血压急症', '急性心力衰竭'])[FLOOR(RANDOM() * 10)],
    (ARRAY['J18.9', 'I21.9', 'I63.9', 'K35.8', 'K80.2',
             'S72.0', 'E10.1', 'J44.1', 'I16', 'I50.9'])[FLOOR(RANDOM() * 10)],
    (ARRAY['critical', 'severe', 'moderate', 'mild'])[FLOOR(RANDOM() * 4)],
    CASE
        WHEN RANDOM() > 0.8 THEN 'recovered'
        WHEN RANDOM() > 0.6 THEN 'improved'
        WHEN RANDOM() > 0.4 THEN 'stable'
        WHEN RANDOM() > 0.2 THEN 'worsened'
        ELSE 'died'
    END,
    (SELECT staff_code FROM dict_staff WHERE staff_code = 'S' || LPAD((FLOOR(RANDOM() * 200) + 1)::TEXT, 4, '0')),
    CASE WHEN RANDOM() > 0.7 THEN 'discharged' ELSE 'admitted' END,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM patients p
WHERE RANDOM() > 0.8
LIMIT 500;

-- =============================================
-- 16. 门诊诊断数据 (4000条)
-- =============================================
INSERT INTO outpatient_diagnoses (
    visit_id, patient_id, diagnosis_type, diagnosis_code, diagnosis_name,
    is_primary, diagnosis_date, doctor_id, created_at
)
SELECT
    ov.id,
    ov.patient_id,
    (ARRAY['ICD10', 'ICD9', 'TCM'])[FLOOR(RANDOM() * 3)],
    (ARRAY['J06.9', 'I10', 'E11.9', 'I25.1', 'J44.9', 'M54.5', 'K29.5',
             'G43.9', 'H40.9', 'N40'])[FLOOR(RANDOM() * 10)],
    (ARRAY['上呼吸道感染', '高血压', '2型糖尿病', '冠心病', '慢性阻塞性肺病',
             '腰痛', '慢性胃炎', '偏头痛', '青光眼', '前列腺增生'])[FLOOR(RANDOM() * 10)],
    RANDOM() > 0.7,
    ov.visit_date,
    ov.doctor_id,
    CURRENT_TIMESTAMP
FROM outpatient_visits ov
CROSS JOIN generate_series(1, FLOOR(RANDOM() * 2 + 1)) AS g
WHERE ov.id <= 3500
LIMIT 4000;

-- =============================================
-- 17. 门诊处方数据 (3000条)
-- =============================================
INSERT INTO outpatient_prescription (
    visit_id, patient_id, prescription_no, prescribe_date,
    drug_name, dosage, frequency, duration, quantity,
    doctor_id, status, created_at, updated_at
)
SELECT
    ov.id,
    ov.patient_id,
    'RX' || LPAD(ROW_NUMBER() OVER (ORDER BY ov.id)::TEXT, 10, '0'),
    ov.visit_date,
    (ARRAY['阿司匹林肠溶片', '阿托伐他汀钙片', '氨氯地平片', '二甲双胍片',
             '头孢呋辛酯片', '布洛芬缓释胶囊', '奥美拉唑肠溶胶囊',
             '氯沙坦钾片', '美托洛尔片', '辛伐他汀片'])[FLOOR(RANDOM() * 10)],
    (ARRAY['100mg', '20mg', '5mg', '0.5g', '0.25g', '0.3g', '20mg',
             '50mg', '25mg', '10mg'])[FLOOR(RANDOM() * 10)],
    (ARRAY['每日1次', '每日2次', '每日3次', '每日1次睡前', '必要时服用'])[FLOOR(RANDOM() * 5)],
    (FLOOR(RANDOM() * 28) + 1)::INTEGER || '天',
    (FLOOR(RANDOM() * 3) + 1)::INTEGER || '盒',
    ov.doctor_id,
    (ARRAY['dispensed', 'pending', 'cancelled'])[FLOOR(RANDOM() * 3)],
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM outpatient_visits ov
WHERE ov.id <= 3000 AND RANDOM() > 0.2
LIMIT 3000;

-- =============================================
-- 18. 患者联系人数据 (2000条)
-- =============================================
INSERT INTO patient_contacts (
    patient_id, contact_type, contact_name, relationship,
    phone_number, address, is_primary, is_emergency, created_at, updated_at
)
SELECT
    p.patient_id,
    (ARRAY['spouse', 'parent', 'child', 'sibling', 'friend', 'other'])[FLOOR(RANDOM() * 6)],
    (SELECT name FROM (
        SELECT unnest(ARRAY['王', '李', '张', '刘', '陈', '杨', '黄', '赵', '周', '吴']) AS name
    ) AS n ORDER BY RANDOM() LIMIT 1) ||
    (SELECT name FROM (
        SELECT unnest(ARRAY['伟', '芳', '娜', '敏', '静', '丽', '强', '磊', '洋', '勇']) AS name
    ) AS n ORDER BY RANDOM() LIMIT 1),
    (ARRAY['配偶', '父亲', '母亲', '儿子', '女儿', '兄弟', '姐妹', '朋友', '其他'])[FLOOR(RANDOM() * 9)],
    '1' || (ARRAY['3', '5', '7', '8', '9'])[FLOOR(RANDOM() * 5)] ||
    LPAD((FLOOR(RANDOM() * 1000000000))::TEXT, 9, '0'),
    CASE WHEN RANDOM() > 0.5 THEN p.province || p.city ELSE NULL END,
    RANDOM() > 0.7,
    RANDOM() > 0.5,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM patients p
WHERE RANDOM() > 0.2
LIMIT 2000;

-- =============================================
-- 19. 患者疾病数据 (2500条)
-- =============================================
INSERT INTO patient_diseases (
    patient_id, disease_name, disease_code, disease_type,
    diagnosis_date, diagnosis_hospital, status, notes, created_at, updated_at
)
SELECT
    p.patient_id,
    dt.name,
    dt.icd_code,
    dt.category,
    (CURRENT_DATE - (RANDOM() * 365 * 10 * INTERVAL '1 day'))::DATE,
    (ARRAY['北京协和医院', '301医院', '北京大学第一医院', '北京朝阳医院',
           '上海瑞金医院', '华西医院'])[FLOOR(RANDOM() * 6)],
    (ARRAY['active', 'controlled', 'cured', 'chronic'])[FLOOR(RANDOM() * 4)],
    '患者定期随访中',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM patients p
CROSS JOIN disease_types dt
WHERE RANDOM() > 0.85
LIMIT 2500;

-- =============================================
-- 20. 患者保险数据 (1800条)
-- =============================================
INSERT INTO patient_insurance (
    patient_id, insurance_type, insurance_number, insurance_company,
    effective_date, expiry_date, status, created_at, updated_at
)
SELECT
    p.patient_id,
    (ARRAY['basic_medical', 'commercial', 'supplementary', 'rural_cooperative'])[FLOOR(RANDOM() * 4)],
    'INS' || LPAD(p.patient_id::TEXT || FLOOR(RANDOM() * 100)::TEXT, 12, '0'),
    (ARRAY['中国平安', '中国人寿', '中国太保', '新华保险',
             '人保健康', '泰康人寿'])[FLOOR(RANDOM() * 6)],
    CURRENT_DATE - (RANDOM() * 365 * 5 * INTERVAL '1 day'),
    CURRENT_DATE + (RANDOM() * 365 * 5 * INTERVAL '1 day'),
    (ARRAY['active', 'active', 'suspended', 'expired'])[FLOOR(RANDOM() * 4)],
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM patients p
WHERE RANDOM() > 0.3
LIMIT 1800;

-- =============================================
-- 21. 患者档案数据 (2000条)
-- =============================================
INSERT INTO patient_profiles (
    patient_id, education_level, occupation, marital_status,
    housing_condition, economic_status, social_support,
    notes, created_at, updated_at
)
SELECT
    p.patient_id,
    (ARRAY['小学', '初中', '高中', '大专', '本科', '硕士', '博士'])[FLOOR(RANDOM() * 7)],
    (ARRAY['工人', '农民', '公务员', '教师', '医生', '工程师', '商人',
             '学生', '退休', '待业', '其他'])[FLOOR(RANDOM() * 11)],
    (ARRAY['未婚', '已婚', '离异', '丧偶'])[FLOOR(RANDOM() * 4)],
    (ARRAY['自购', '租赁', '单位宿舍', '与父母同住', '其他'])[FLOOR(RANDOM() * 5)],
    (ARRAY['良好', '中等', '较差'])[FLOOR(RANDOM() * 3)],
    (ARRAY['良好', '一般', '缺乏'])[FLOOR(RANDOM() * 3)],
    '患者社会支持系统' || (ARRAY['完善', '一般', '需加强'])[FLOOR(RANDOM() * 3)],
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM patients p
WHERE RANDOM() > 0.2
LIMIT 2000;

-- =============================================
-- 22. 就诊记录数据 (3000条)
-- =============================================
INSERT INTO encounters (
    patient_id, encounter_type, encounter_date, encounter_no,
    department_id, doctor_id, reason, disposition, created_at, updated_at
)
SELECT
    p.patient_id,
    (ARRAY['outpatient', 'emergency', 'inpatient', 'consultation', 'follow_up'])[FLOOR(RANDOM() * 5)],
    (CURRENT_DATE - (RANDOM() * 365 * 2 * INTERVAL '1 day'))::DATE,
    'ENC' || LPAD(ROW_NUMBER() OVER (ORDER BY p.patient_id)::TEXT, 10, '0'),
    (FLOOR(RANDOM() * 30) + 1)::INTEGER,
    (FLOOR(RANDOM() * 200) + 1)::INTEGER,
    (ARRAY['常规复查', '急性发病', '体检', '慢性病管理', '咨询'])[FLOOR(RANDOM() * 5)],
    (ARRAY['discharged', 'admitted', 'transferred', 'referred', 'left-against-advice'])[FLOOR(RANDOM() * 5)],
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM patients p
WHERE RANDOM() > 0.3
LIMIT 3000;

-- =============================================
-- 23. 患者标签数据 (4000条)
-- =============================================
-- 首先创建标签分类
INSERT INTO dict_tag_category (category_code, category_name, description, sort_order) VALUES
('RISK', '风险等级', '患者风险评估标签', 1),
('CHRONIC', '慢病类型', '慢性疾病分类标签', 2),
('CARE', '照护级别', '护理照护级别标签', 3),
('LIFESTYLE', '生活方式', '生活习惯标签', 4),
('SPECIAL', '特殊管理', '特殊管理人群标签', 5)
ON CONFLICT (category_code) DO NOTHING;

-- 创建标签
INSERT INTO dict_tag (tag_code, tag_name, category_id, color, icon, description) VALUES
-- 风险等级
('RISK_CRITICAL', '危急', 1, '#F56C6C', 'critical', '危急风险患者'),
('RISK_HIGH', '高危', 1, '#E6A23C', 'warning', '高风险患者'),
('RISK_MEDIUM', '中危', 1, '#409EFF', 'info', '中风险患者'),
('RISK_LOW', '低危', 1, '#67C23A', 'success', '低风险患者'),
-- 慢病类型
('CHRONIC_HTN', '高血压', 2, '#409EFF', 'heart', '高血压患者'),
('CHRONIC_DM', '糖尿病', 2, '#409EFF', 'sugar', '糖尿病患者'),
('CHRONIC_CHD', '冠心病', 2, '#409EFF', 'heart', '冠心病患者'),
('CHRONIC_STROKE', '脑卒中', 2, '#409EFF', 'brain', '脑卒中患者'),
('CHRONIC_COPD', '慢阻肺', 2, '#409EFF', 'lung', '慢阻肺患者'),
-- 照护级别
('CARE_LEVEL1', '一级照护', 3, '#F56C6C', 'star', '需要一级照护'),
('CARE_LEVEL2', '二级照护', 3, '#E6A23C', 'star', '需要二级照护'),
('CARE_LEVEL3', '三级照护', 3, '#909399', 'star', '需要三级照护'),
-- 生活方式
('LIFE_SMOKING', '吸烟', 4, '#909399', 'smoking', '吸烟者'),
('LIFE_DRINKING', '饮酒', 4, '#909399', 'drink', '饮酒者'),
('LIFE_EXERCISE', '运动', 4, '#67C23A', 'run', '规律运动'),
-- 特殊管理
('SPECIAL_VIP', 'VIP', 5, '#E6A23C', 'crown', 'VIP患者'),
('SPECIAL_ELDERLY', '高龄', 5, '#409EFF', 'old', '80岁以上高龄患者'),
('SPECIAL_DISABLED', '残疾', 5, '#909399', 'disabled', '残疾人士')
ON CONFLICT (tag_code) DO NOTHING;

-- 为患者分配标签
INSERT INTO patient_tags (patient_id, tag_id)
SELECT
    p.patient_id,
    CASE
        WHEN p.risk_level = 'critical' THEN (SELECT id FROM dict_tag WHERE tag_code = 'RISK_CRITICAL')
        WHEN p.risk_level = 'high' THEN (SELECT id FROM dict_tag WHERE tag_code = 'RISK_HIGH')
        WHEN p.risk_level = 'medium' THEN (SELECT id FROM dict_tag WHERE tag_code = 'RISK_MEDIUM')
        ELSE (SELECT id FROM dict_tag WHERE tag_code = 'RISK_LOW')
    END
FROM patients p
UNION ALL
SELECT
    p.patient_id,
    (SELECT id FROM dict_tag WHERE tag_code =
        (ARRAY['CHRONIC_HTN', 'CHRONIC_DM', 'CHRONIC_CHD', 'CHRONIC_STROKE'])[FLOOR(RANDOM() * 4)])
FROM patients p
WHERE p.chronic_diseases IS NOT NULL AND RANDOM() > 0.3
UNION ALL
SELECT
    p.patient_id,
    (SELECT id FROM dict_tag WHERE tag_code = 'LIFE_SMOKING')
FROM patients p
WHERE p.smoking_status IN ('偶尔吸烟', '经常吸烟') AND RANDOM() > 0.5
LIMIT 4000;

-- =============================================
-- 统计生成的数据量
-- =============================================
SELECT
    'patients' AS table_name, COUNT(*) AS record_count FROM patients
UNION ALL SELECT 'chronic_disease_records', COUNT(*) FROM chronic_disease_records
UNION ALL SELECT 'follow_up_records', COUNT(*) FROM follow_up_records
UNION ALL SELECT 'health_exam', COUNT(*) FROM health_exam
UNION ALL SELECT 'health_records', COUNT(*) FROM health_records
UNION ALL SELECT 'outpatient_visits', COUNT(*) FROM outpatient_visits
UNION ALL SELECT 'inpatient_admissions', COUNT(*) FROM inpatient_admissions
UNION ALL SELECT 'patient_tags', COUNT(*) FROM patient_tags
UNION ALL SELECT 'empi_master', COUNT(*) FROM empi_master
ORDER BY table_name;

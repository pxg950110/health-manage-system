-- ============================================================
-- CDR 费用相关表
-- CDR Cost Tables
-- ============================================================

-- 1. 门诊费用表
CREATE TABLE IF NOT EXISTS cdr_outpatient_cost (
    id BIGSERIAL PRIMARY KEY,
    visit_id VARCHAR(50) NOT NULL,
    empi VARCHAR(50) NOT NULL,
    patient_name VARCHAR(100),
    visit_date DATE NOT NULL,
    dept_code VARCHAR(50),
    dept_name VARCHAR(200),
    doctor_name VARCHAR(100),
    
    -- 费用明细
    registration_fee DECIMAL(10,2) DEFAULT 0,
    examination_fee DECIMAL(10,2) DEFAULT 0,
    lab_fee DECIMAL(10,2) DEFAULT 0,
    medicine_fee DECIMAL(10,2) DEFAULT 0,
    treatment_fee DECIMAL(10,2) DEFAULT 0,
    material_fee DECIMAL(10,2) DEFAULT 0,
    other_fee DECIMAL(10,2) DEFAULT 0,
    total_fee DECIMAL(12,2) DEFAULT 0,
    
    -- 支付信息
    pay_type VARCHAR(50),
    insurance_pay DECIMAL(12,2) DEFAULT 0,
    self_pay DECIMAL(12,2) DEFAULT 0,
    
    -- 机构信息
    org_code VARCHAR(50),
    org_name VARCHAR(200),
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE cdr_outpatient_cost IS '门诊费用表';
COMMENT ON COLUMN cdr_outpatient_cost.registration_fee IS '挂号费';
COMMENT ON COLUMN cdr_outpatient_cost.examination_fee IS '检查费';
COMMENT ON COLUMN cdr_outpatient_cost.lab_fee IS '检验费';
COMMENT ON COLUMN cdr_outpatient_cost.medicine_fee IS '药品费';
COMMENT ON COLUMN cdr_outpatient_cost.treatment_fee IS '治疗费';
COMMENT ON COLUMN cdr_outpatient_cost.total_fee IS '总费用';
COMMENT ON COLUMN cdr_outpatient_cost.insurance_pay IS '医保支付';
COMMENT ON COLUMN cdr_outpatient_cost.self_pay IS '自费金额';

-- 2. 住院费用表
CREATE TABLE IF NOT EXISTS cdr_inpatient_cost (
    id BIGSERIAL PRIMARY KEY,
    admission_id VARCHAR(50) NOT NULL,
    empi VARCHAR(50) NOT NULL,
    patient_name VARCHAR(100),
    admission_date DATE,
    discharge_date DATE,
    dept_code VARCHAR(50),
    dept_name VARCHAR(200),
    
    -- 费用明细
    bed_fee DECIMAL(10,2) DEFAULT 0,
    nursing_fee DECIMAL(10,2) DEFAULT 0,
    examination_fee DECIMAL(10,2) DEFAULT 0,
    lab_fee DECIMAL(10,2) DEFAULT 0,
    surgery_fee DECIMAL(10,2) DEFAULT 0,
    medicine_fee DECIMAL(10,2) DEFAULT 0,
    treatment_fee DECIMAL(10,2) DEFAULT 0,
    material_fee DECIMAL(10,2) DEFAULT 0,
    anesthesia_fee DECIMAL(10,2) DEFAULT 0,
    other_fee DECIMAL(10,2) DEFAULT 0,
    total_fee DECIMAL(12,2) DEFAULT 0,
    
    -- 住院天数
    hospital_days INTEGER DEFAULT 0,
    
    -- 支付信息
    pay_type VARCHAR(50),
    insurance_pay DECIMAL(12,2) DEFAULT 0,
    self_pay DECIMAL(12,2) DEFAULT 0,
    
    -- 机构信息
    org_code VARCHAR(50),
    org_name VARCHAR(200),
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE cdr_inpatient_cost IS '住院费用表';
COMMENT ON COLUMN cdr_inpatient_cost.bed_fee IS '床位费';
COMMENT ON COLUMN cdr_inpatient_cost.nursing_fee IS '护理费';
COMMENT ON COLUMN cdr_inpatient_cost.surgery_fee IS '手术费';
COMMENT ON COLUMN cdr_inpatient_cost.anesthesia_fee IS '麻醉费';

-- 3. 药品费用明细表
CREATE TABLE IF NOT EXISTS cdr_medicine_cost (
    id BIGSERIAL PRIMARY KEY,
    cost_id BIGINT NOT NULL,
    cost_type VARCHAR(20) NOT NULL,
    empi VARCHAR(50),
    
    -- 药品信息
    medicine_code VARCHAR(50),
    medicine_name VARCHAR(200),
    medicine_spec VARCHAR(100),
    medicine_unit VARCHAR(20),
    quantity DECIMAL(10,2) DEFAULT 1,
    unit_price DECIMAL(10,2) DEFAULT 0,
    total_price DECIMAL(12,2) DEFAULT 0,
    
    -- 医保信息
    is_insurance BOOLEAN DEFAULT FALSE,
    insurance_ratio DECIMAL(5,2),
    
    -- 处方信息
    prescription_no VARCHAR(50),
    prescribe_date DATE,
    prescribe_doctor VARCHAR(100),
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE cdr_medicine_cost IS '药品费用明细表';
COMMENT ON COLUMN cdr_medicine_cost.cost_type IS '费用类型: outpatient/inpatient';

-- 4. 检查检验费用明细表
CREATE TABLE IF NOT EXISTS cdr_exam_lab_cost (
    id BIGSERIAL PRIMARY KEY,
    cost_id BIGINT NOT NULL,
    cost_type VARCHAR(20) NOT NULL,
    empi VARCHAR(50),
    
    -- 项目信息
    item_code VARCHAR(50),
    item_name VARCHAR(200),
    item_category VARCHAR(100),
    item_class VARCHAR(50),
    
    -- 费用信息
    quantity DECIMAL(10,2) DEFAULT 1,
    unit_price DECIMAL(10,2) DEFAULT 0,
    total_price DECIMAL(12,2) DEFAULT 0,
    
    -- 医保信息
    is_insurance BOOLEAN DEFAULT FALSE,
    insurance_ratio DECIMAL(5,2),
    
    -- 执行信息
    execute_date DATE,
    execute_dept VARCHAR(200),
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE cdr_exam_lab_cost IS '检查检验费用明细表';
COMMENT ON COLUMN cdr_exam_lab_cost.item_class IS '项目分类: exam/lab';

-- 5. 费用汇总表 (按月统计)
CREATE TABLE IF NOT EXISTS cdr_cost_summary (
    id BIGSERIAL PRIMARY KEY,
    empi VARCHAR(50) NOT NULL,
    patient_name VARCHAR(100),
    summary_month VARCHAR(7) NOT NULL,
    
    -- 门诊费用
    outpatient_count INTEGER DEFAULT 0,
    outpatient_total DECIMAL(12,2) DEFAULT 0,
    outpatient_insurance DECIMAL(12,2) DEFAULT 0,
    outpatient_self DECIMAL(12,2) DEFAULT 0,
    
    -- 住院费用
    inpatient_count INTEGER DEFAULT 0,
    inpatient_days INTEGER DEFAULT 0,
    inpatient_total DECIMAL(12,2) DEFAULT 0,
    inpatient_insurance DECIMAL(12,2) DEFAULT 0,
    inpatient_self DECIMAL(12,2) DEFAULT 0,
    
    -- 合计
    total_fee DECIMAL(12,2) DEFAULT 0,
    total_insurance DECIMAL(12,2) DEFAULT 0,
    total_self DECIMAL(12,2) DEFAULT 0,
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(empi, summary_month)
);

COMMENT ON TABLE cdr_cost_summary IS '费用月度汇总表';

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_outpatient_cost_empi ON cdr_outpatient_cost(empi);
CREATE INDEX IF NOT EXISTS idx_outpatient_cost_visit_date ON cdr_outpatient_cost(visit_date);
CREATE INDEX IF NOT EXISTS idx_inpatient_cost_empi ON cdr_inpatient_cost(empi);
CREATE INDEX IF NOT EXISTS idx_inpatient_cost_admission_date ON cdr_inpatient_cost(admission_date);
CREATE INDEX IF NOT EXISTS idx_medicine_cost_cost_id ON cdr_medicine_cost(cost_id);
CREATE INDEX IF NOT EXISTS idx_exam_lab_cost_cost_id ON cdr_exam_lab_cost(cost_id);
CREATE INDEX IF NOT EXISTS idx_cost_summary_empi ON cdr_cost_summary(empi);
CREATE INDEX IF NOT EXISTS idx_cost_summary_month ON cdr_cost_summary(summary_month);

-- ============================================================
-- 插入测试数据
-- ============================================================

-- 门诊费用数据
INSERT INTO cdr_outpatient_cost (visit_id, empi, patient_name, visit_date, dept_code, dept_name, doctor_name, 
    registration_fee, examination_fee, lab_fee, medicine_fee, treatment_fee, material_fee, other_fee, total_fee,
    pay_type, insurance_pay, self_pay, org_code, org_name) VALUES
('VIS2024010001', 'EMP2023010001', '张三', '2024-01-15', 'D001', '内分泌科', '李医生',
    50, 0, 280, 356.5, 0, 0, 0, 686.5,
    '医保', 549.2, 137.3, 'H001', '北京协和医院'),
('VIS2024010002', 'EMP2023010002', '李四', '2024-01-16', 'D002', '心血管内科', '王医生',
    100, 0, 450, 680, 0, 0, 0, 1230,
    '医保', 984, 246, 'H001', '北京协和医院'),
('VIS2024010003', 'EMP2023010001', '张三', '2024-01-25', 'D001', '内分泌科', '李医生',
    50, 0, 180, 256.8, 0, 0, 0, 486.8,
    '医保', 389.44, 97.36, 'H001', '北京协和医院'),
('VIS2024020001', 'EMP2023010003', '王五', '2024-02-10', 'D003', '消化内科', '赵医生',
    50, 320, 560, 420, 150, 0, 0, 1500,
    '医保', 1200, 300, 'H002', '北京同仁医院'),
('VIS2024020002', 'EMP2023010001', '张三', '2024-02-15', 'D001', '内分泌科', '李医生',
    50, 0, 280, 398.5, 0, 0, 0, 728.5,
    '医保', 582.8, 145.7, 'H001', '北京协和医院'),
('VIS2024030001', 'EMP2023010002', '李四', '2024-03-05', 'D002', '心血管内科', '王医生',
    100, 580, 0, 856, 0, 0, 0, 1536,
    '医保', 1228.8, 307.2, 'H001', '北京协和医院'),
('VIS2024030002', 'EMP2023010004', '赵六', '2024-03-12', 'D004', '呼吸内科', '孙医生',
    50, 0, 320, 280, 80, 0, 0, 730,
    '自费', 0, 730, 'H003', '北京朝阳医院');

-- 住院费用数据
INSERT INTO cdr_inpatient_cost (admission_id, empi, patient_name, admission_date, discharge_date, dept_code, dept_name,
    bed_fee, nursing_fee, examination_fee, lab_fee, surgery_fee, medicine_fee, treatment_fee, material_fee, anesthesia_fee, other_fee, total_fee,
    hospital_days, pay_type, insurance_pay, self_pay, org_code, org_name) VALUES
('ADM2024010001', 'EMP2023010002', '李四', '2024-01-20', '2024-01-28', 'D002', '心血管内科',
    720, 560, 1200, 850, 0, 2500, 380, 0, 0, 120, 6330,
    8, '医保', 5064, 1266, 'H001', '北京协和医院'),
('ADM2024020001', 'EMP2023010001', '张三', '2024-02-05', '2024-02-10', 'D001', '内分泌科',
    450, 300, 680, 520, 0, 1800, 200, 0, 0, 80, 4030,
    5, '医保', 3224, 806, 'H001', '北京协和医院'),
('ADM2024030001', 'EMP2023010003', '王五', '2024-03-01', '2024-03-15', 'D003', '消化内科',
    1260, 980, 2400, 1500, 12000, 5600, 800, 3200, 1800, 500, 30040,
    14, '医保', 24032, 6008, 'H002', '北京同仁医院');

-- 药品费用明细
INSERT INTO cdr_medicine_cost (cost_id, cost_type, empi, medicine_code, medicine_name, medicine_spec, medicine_unit, quantity, unit_price, total_price, is_insurance, prescription_no, prescribe_date, prescribe_doctor) VALUES
(1, 'outpatient', 'EMP2023010001', 'M001', '二甲双胍片', '0.5g*60片', '盒', 2, 35.5, 71, TRUE, 'RX2024010001', '2024-01-15', '李医生'),
(1, 'outpatient', 'EMP2023010001', 'M002', '格列美脲片', '2mg*30片', '盒', 1, 68, 68, TRUE, 'RX2024010001', '2024-01-15', '李医生'),
(1, 'outpatient', 'EMP2023010001', 'M003', '阿卡波糖片', '50mg*30片', '盒', 1, 85.5, 85.5, TRUE, 'RX2024010001', '2024-01-15', '李医生'),
(2, 'outpatient', 'EMP2023010002', 'M004', '氨氯地平片', '5mg*28片', '盒', 2, 45, 90, TRUE, 'RX2024010002', '2024-01-16', '王医生'),
(2, 'outpatient', 'EMP2023010002', 'M005', '缬沙坦胶囊', '80mg*7粒', '盒', 4, 58, 232, TRUE, 'RX2024010002', '2024-01-16', '王医生'),
(2, 'outpatient', 'EMP2023010002', 'M006', '阿托伐他汀钙片', '20mg*7片', '盒', 4, 89.5, 358, TRUE, 'RX2024010002', '2024-01-16', '王医生');

-- 检查检验费用明细
INSERT INTO cdr_exam_lab_cost (cost_id, cost_type, empi, item_code, item_name, item_category, item_class, quantity, unit_price, total_price, is_insurance, execute_date, execute_dept) VALUES
(1, 'outpatient', 'EMP2023010001', 'L001', '空腹血糖', '生化检查', 'lab', 1, 15, 15, TRUE, '2024-01-15', '检验科'),
(1, 'outpatient', 'EMP2023010001', 'L002', '糖化血红蛋白', '生化检查', 'lab', 1, 65, 65, TRUE, '2024-01-15', '检验科'),
(1, 'outpatient', 'EMP2023010001', 'L003', '肝功能全套', '生化检查', 'lab', 1, 120, 120, TRUE, '2024-01-15', '检验科'),
(1, 'outpatient', 'EMP2023010001', 'L004', '肾功能三项', '生化检查', 'lab', 1, 40, 40, TRUE, '2024-01-15', '检验科'),
(2, 'outpatient', 'EMP2023010002', 'L005', '心电图', '心电检查', 'exam', 1, 40, 40, TRUE, '2024-01-16', '心电室'),
(2, 'outpatient', 'EMP2023010002', 'L006', '心脏彩超', '超声检查', 'exam', 1, 280, 280, TRUE, '2024-01-16', '超声科'),
(2, 'outpatient', 'EMP2023010002', 'L007', '血脂四项', '生化检查', 'lab', 1, 80, 80, TRUE, '2024-01-16', '检验科'),
(4, 'outpatient', 'EMP2023010003', 'E001', '胃镜检查', '内镜检查', 'exam', 1, 320, 320, TRUE, '2024-02-10', '内镜中心');

-- 费用月度汇总
INSERT INTO cdr_cost_summary (empi, patient_name, summary_month, 
    outpatient_count, outpatient_total, outpatient_insurance, outpatient_self,
    inpatient_count, inpatient_days, inpatient_total, inpatient_insurance, inpatient_self,
    total_fee, total_insurance, total_self) VALUES
('EMP2023010001', '张三', '2024-01', 2, 1173.3, 938.64, 234.66, 0, 0, 0, 0, 0, 1173.3, 938.64, 234.66),
('EMP2023010001', '张三', '2024-02', 1, 728.5, 582.8, 145.7, 1, 5, 4030, 3224, 806, 4758.5, 3806.8, 951.7),
('EMP2023010002', '李四', '2024-01', 1, 1230, 984, 246, 1, 8, 6330, 5064, 1266, 7560, 6048, 1512),
('EMP2023010002', '李四', '2024-03', 1, 1536, 1228.8, 307.2, 0, 0, 0, 0, 0, 1536, 1228.8, 307.2),
('EMP2023010003', '王五', '2024-02', 1, 1500, 1200, 300, 0, 0, 0, 0, 0, 1500, 1200, 300),
('EMP2023010003', '王五', '2024-03', 0, 0, 0, 0, 1, 14, 30040, 24032, 6008, 30040, 24032, 6008);

-- 查询统计
SELECT '门诊费用' as table_name, COUNT(*) as count FROM cdr_outpatient_cost
UNION ALL
SELECT '住院费用', COUNT(*) FROM cdr_inpatient_cost
UNION ALL
SELECT '药品明细', COUNT(*) FROM cdr_medicine_cost
UNION ALL
SELECT '检查检验明细', COUNT(*) FROM cdr_exam_lab_cost
UNION ALL
SELECT '月度汇总', COUNT(*) FROM cdr_cost_summary;

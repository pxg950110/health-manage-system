-- ============================================================
-- 体检数据初始化脚本
-- Health Examination Data Initialization
-- ============================================================

-- 1. 体检主表 (如果不存在则创建)
CREATE TABLE IF NOT EXISTS health_exams (
    id BIGSERIAL PRIMARY KEY,
    exam_no VARCHAR(50) NOT NULL UNIQUE,
    patient_id BIGINT NOT NULL,
    empi VARCHAR(50),
    exam_type VARCHAR(50),
    exam_date DATE NOT NULL,
    exam_org VARCHAR(200),
    exam_org_code VARCHAR(50),
    examiner VARCHAR(100),
    status VARCHAR(20) DEFAULT 'completed',
    total_score DECIMAL(5,2),
    health_assessment TEXT,
    suggestions TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE health_exams IS '体检主表';
COMMENT ON COLUMN health_exams.exam_no IS '体检编号';
COMMENT ON COLUMN health_exams.patient_id IS '患者ID';
COMMENT ON COLUMN health_exams.empi IS 'EMPI';
COMMENT ON COLUMN health_exams.exam_type IS '体检类型';
COMMENT ON COLUMN health_exams.exam_date IS '体检日期';
COMMENT ON COLUMN health_exams.exam_org IS '体检机构';
COMMENT ON COLUMN health_exams.total_score IS '综合评分';

-- 2. 体检检查结果表
CREATE TABLE IF NOT EXISTS health_exam_exam_results (
    id BIGSERIAL PRIMARY KEY,
    exam_id BIGINT NOT NULL REFERENCES health_exams(id),
    exam_category VARCHAR(100),
    exam_item_name VARCHAR(200) NOT NULL,
    exam_item_code VARCHAR(50),
    result_value TEXT,
    result_unit VARCHAR(50),
    reference_range VARCHAR(200),
    is_abnormal BOOLEAN DEFAULT FALSE,
    abnormal_flag VARCHAR(10),
    examiner_comment TEXT,
    sort_order INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE health_exam_exam_results IS '体检检查结果表(超声、影像等)';
COMMENT ON COLUMN health_exam_exam_results.exam_category IS '检查分类';
COMMENT ON COLUMN health_exam_exam_results.exam_item_name IS '检查项目名称';
COMMENT ON COLUMN health_exam_exam_results.result_value IS '结果描述';

-- 3. 体检检验结果表
CREATE TABLE IF NOT EXISTS health_exam_lab_results (
    id BIGSERIAL PRIMARY KEY,
    exam_id BIGINT NOT NULL REFERENCES health_exams(id),
    lab_category VARCHAR(100),
    lab_item_name VARCHAR(200) NOT NULL,
    lab_item_code VARCHAR(50),
    result_value DECIMAL(10,4),
    result_unit VARCHAR(50),
    reference_min DECIMAL(10,4),
    reference_max DECIMAL(10,4),
    is_abnormal BOOLEAN DEFAULT FALSE,
    abnormal_flag VARCHAR(10),
    sort_order INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE health_exam_lab_results IS '体检检验结果表(血液、尿液等)';
COMMENT ON COLUMN health_exam_lab_results.lab_category IS '检验分类';
COMMENT ON COLUMN health_exam_lab_results.lab_item_name IS '检验项目名称';
COMMENT ON COLUMN health_exam_lab_results.result_value IS '结果数值';

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_health_exams_patient_id ON health_exams(patient_id);
CREATE INDEX IF NOT EXISTS idx_health_exams_exam_date ON health_exams(exam_date);
CREATE INDEX IF NOT EXISTS idx_health_exams_empi ON health_exams(empi);
CREATE INDEX IF NOT EXISTS idx_exam_lab_results_exam_id ON health_exam_lab_results(exam_id);
CREATE INDEX IF NOT EXISTS idx_exam_exam_results_exam_id ON health_exam_exam_results(exam_id);

-- ============================================================
-- 插入体检测试数据
-- ============================================================

-- 插入体检主记录
INSERT INTO health_exams (exam_no, patient_id, empi, exam_type, exam_date, exam_org, examiner, status, total_score, health_assessment, suggestions) VALUES
('EXAM2024010001', 1, 'EMP2023010001', '常规体检', '2024-01-15', '北京协和医院体检中心', '张医生', 'completed', 85.5, 
 '整体健康状况良好，部分指标需关注', 
 '建议适当控制饮食，增加运动量'),
('EXAM2024010002', 2, 'EMP2023010002', '常规体检', '2024-01-16', '北京协和医院体检中心', '李医生', 'completed', 78.0,
 '血糖偏高，建议进一步检查',
 '建议复查空腹血糖，注意饮食控制'),
('EXAM2024010003', 3, 'EMP2023010003', '入职体检', '2024-01-17', '北京同仁医院体检中心', '王医生', 'completed', 92.0,
 '各项指标正常',
 '保持良好生活习惯'),
('EXAM2024020001', 1, 'EMP2023010001', '年度体检', '2024-02-20', '北京协和医院体检中心', '张医生', 'completed', 83.0,
 '血压略有升高，需关注',
 '建议低盐饮食，定期监测血压'),
('EXAM2024020002', 4, 'EMP2023010004', '常规体检', '2024-02-22', '北京朝阳医院体检中心', '赵医生', 'completed', 88.5,
 '整体健康状况良好',
 '继续保持'),
('EXAM2024030001', 5, 'EMP2023010005', '年度体检', '2024-03-10', '北京友谊医院体检中心', '孙医生', 'completed', 76.0,
 '血脂偏高，建议调整饮食',
 '建议低脂饮食，增加运动'),
('EXAM2024030002', 6, 'EMP2023010006', '常规体检', '2024-03-15', '北京协和医院体检中心', '周医生', 'completed', 90.5,
 '各项指标基本正常',
 '注意休息，保持规律作息'),
('EXAM2024030003', 7, 'EMP2023010007', '入职体检', '2024-03-18', '北京同仁医院体检中心', '吴医生', 'completed', 94.0,
 '健康状况优秀',
 '继续保持良好习惯'),
('EXAM2024040001', 8, 'EMP2023010008', '年度体检', '2024-04-05', '北京朝阳医院体检中心', '郑医生', 'completed', 82.0,
 '肝功能轻度异常',
 '建议戒酒，定期复查肝功能'),
('EXAM2024040002', 9, 'EMP2023010009', '常规体检', '2024-04-12', '北京友谊医院体检中心', '钱医生', 'completed', 79.5,
 '尿酸偏高',
 '建议低嘌呤饮食，多喝水');

-- 插入检验结果数据 (血液检验)
INSERT INTO health_exam_lab_results (exam_id, lab_category, lab_item_name, lab_item_code, result_value, result_unit, reference_min, reference_max, is_abnormal, abnormal_flag, sort_order) VALUES
-- 体检1的血常规
(1, '血常规', '白细胞计数', 'WBC', 6.8, '10^9/L', 4.0, 10.0, FALSE, 'N', 1),
(1, '血常规', '红细胞计数', 'RBC', 4.5, '10^12/L', 4.0, 5.5, FALSE, 'N', 2),
(1, '血常规', '血红蛋白', 'HGB', 145, 'g/L', 120, 160, FALSE, 'N', 3),
(1, '血常规', '血小板计数', 'PLT', 220, '10^9/L', 100, 300, FALSE, 'N', 4),
(1, '生化', '空腹血糖', 'GLU', 5.8, 'mmol/L', 3.9, 6.1, FALSE, 'N', 5),
(1, '生化', '总胆固醇', 'TC', 5.2, 'mmol/L', 3.1, 5.7, FALSE, 'N', 6),
(1, '生化', '甘油三酯', 'TG', 1.5, 'mmol/L', 0.4, 1.8, FALSE, 'N', 7),
(1, '生化', '肌酐', 'CR', 78, 'umol/L', 44, 133, FALSE, 'N', 8),
(1, '肝功能', '谷丙转氨酶', 'ALT', 25, 'U/L', 0, 40, FALSE, 'N', 9),
(1, '肝功能', '谷草转氨酶', 'AST', 22, 'U/L', 0, 40, FALSE, 'N', 10),

-- 体检2的血常规 (血糖偏高)
(2, '血常规', '白细胞计数', 'WBC', 7.2, '10^9/L', 4.0, 10.0, FALSE, 'N', 1),
(2, '血常规', '红细胞计数', 'RBC', 4.8, '10^12/L', 4.0, 5.5, FALSE, 'N', 2),
(2, '血常规', '血红蛋白', 'HGB', 138, 'g/L', 120, 160, FALSE, 'N', 3),
(2, '生化', '空腹血糖', 'GLU', 7.2, 'mmol/L', 3.9, 6.1, TRUE, 'H', 4),
(2, '生化', '糖化血红蛋白', 'HBA1C', 6.5, '%', 4.0, 6.0, TRUE, 'H', 5),
(2, '生化', '总胆固醇', 'TC', 5.8, 'mmol/L', 3.1, 5.7, TRUE, 'H', 6),
(2, '生化', '甘油三酯', 'TG', 2.1, 'mmol/L', 0.4, 1.8, TRUE, 'H', 7),

-- 体检3 (正常)
(3, '血常规', '白细胞计数', 'WBC', 5.5, '10^9/L', 4.0, 10.0, FALSE, 'N', 1),
(3, '血常规', '红细胞计数', 'RBC', 4.2, '10^12/L', 4.0, 5.5, FALSE, 'N', 2),
(3, '血常规', '血红蛋白', 'HGB', 135, 'g/L', 120, 160, FALSE, 'N', 3),
(3, '生化', '空腹血糖', 'GLU', 5.0, 'mmol/L', 3.9, 6.1, FALSE, 'N', 4),
(3, '生化', '总胆固醇', 'TC', 4.5, 'mmol/L', 3.1, 5.7, FALSE, 'N', 5),
(3, '生化', '甘油三酯', 'TG', 1.2, 'mmol/L', 0.4, 1.8, FALSE, 'N', 6),

-- 体检4 (血压略高)
(4, '血常规', '白细胞计数', 'WBC', 6.2, '10^9/L', 4.0, 10.0, FALSE, 'N', 1),
(4, '血常规', '血红蛋白', 'HGB', 142, 'g/L', 120, 160, FALSE, 'N', 2),
(4, '生化', '空腹血糖', 'GLU', 5.5, 'mmol/L', 3.9, 6.1, FALSE, 'N', 3),
(4, '生化', '总胆固醇', 'TC', 5.5, 'mmol/L', 3.1, 5.7, FALSE, 'N', 4),
(4, '生化', '尿酸', 'UA', 380, 'umol/L', 150, 420, FALSE, 'N', 5),

-- 体检5 (血脂偏高)
(5, '血常规', '白细胞计数', 'WBC', 6.5, '10^9/L', 4.0, 10.0, FALSE, 'N', 1),
(5, '血常规', '血红蛋白', 'HGB', 148, 'g/L', 120, 160, FALSE, 'N', 2),
(5, '生化', '空腹血糖', 'GLU', 5.2, 'mmol/L', 3.9, 6.1, FALSE, 'N', 3),
(5, '生化', '总胆固醇', 'TC', 6.2, 'mmol/L', 3.1, 5.7, TRUE, 'H', 4),
(5, '生化', '甘油三酯', 'TG', 2.5, 'mmol/L', 0.4, 1.8, TRUE, 'H', 5),
(5, '生化', '低密度脂蛋白', 'LDL', 4.2, 'mmol/L', 0, 3.4, TRUE, 'H', 6),

-- 体检6 (基本正常)
(6, '血常规', '白细胞计数', 'WBC', 5.8, '10^9/L', 4.0, 10.0, FALSE, 'N', 1),
(6, '血常规', '血红蛋白', 'HGB', 140, 'g/L', 120, 160, FALSE, 'N', 2),
(6, '生化', '空腹血糖', 'GLU', 5.1, 'mmol/L', 3.9, 6.1, FALSE, 'N', 3),
(6, '生化', '总胆固醇', 'TC', 4.8, 'mmol/L', 3.1, 5.7, FALSE, 'N', 4),

-- 体检7 (优秀)
(7, '血常规', '白细胞计数', 'WBC', 5.2, '10^9/L', 4.0, 10.0, FALSE, 'N', 1),
(7, '血常规', '红细胞计数', 'RBC', 4.3, '10^12/L', 4.0, 5.5, FALSE, 'N', 2),
(7, '血常规', '血红蛋白', 'HGB', 138, 'g/L', 120, 160, FALSE, 'N', 3),
(7, '血常规', '血小板计数', 'PLT', 210, '10^9/L', 100, 300, FALSE, 'N', 4),
(7, '生化', '空腹血糖', 'GLU', 4.8, 'mmol/L', 3.9, 6.1, FALSE, 'N', 5),
(7, '生化', '总胆固醇', 'TC', 4.2, 'mmol/L', 3.1, 5.7, FALSE, 'N', 6),
(7, '生化', '甘油三酯', 'TG', 0.9, 'mmol/L', 0.4, 1.8, FALSE, 'N', 7),

-- 体检8 (肝功能异常)
(8, '血常规', '白细胞计数', 'WBC', 6.0, '10^9/L', 4.0, 10.0, FALSE, 'N', 1),
(8, '血常规', '血红蛋白', 'HGB', 145, 'g/L', 120, 160, FALSE, 'N', 2),
(8, '肝功能', '谷丙转氨酶', 'ALT', 65, 'U/L', 0, 40, TRUE, 'H', 3),
(8, '肝功能', '谷草转氨酶', 'AST', 55, 'U/L', 0, 40, TRUE, 'H', 4),
(8, '肝功能', '总胆红素', 'TBIL', 22, 'umol/L', 5, 21, TRUE, 'H', 5),

-- 体检9 (尿酸偏高)
(9, '血常规', '白细胞计数', 'WBC', 5.5, '10^9/L', 4.0, 10.0, FALSE, 'N', 1),
(9, '血常规', '血红蛋白', 'HGB', 136, 'g/L', 120, 160, FALSE, 'N', 2),
(9, '生化', '空腹血糖', 'GLU', 5.3, 'mmol/L', 3.9, 6.1, FALSE, 'N', 3),
(9, '生化', '尿酸', 'UA', 480, 'umol/L', 150, 420, TRUE, 'H', 4),
(9, '生化', '总胆固醇', 'TC', 5.0, 'mmol/L', 3.1, 5.7, FALSE, 'N', 5);

-- 插入检查结果数据 (超声、影像等)
INSERT INTO health_exam_exam_results (exam_id, exam_category, exam_item_name, exam_item_code, result_value, is_abnormal, examiner_comment, sort_order) VALUES
-- 体检1的检查结果
(1, '腹部超声', '肝脏', 'LIVER', '肝脏形态大小正常，实质回声均匀', FALSE, '未见明显异常', 1),
(1, '腹部超声', '胆囊', 'GALLBLADDER', '胆囊大小形态正常，壁光滑', FALSE, '未见明显异常', 2),
(1, '腹部超声', '脾脏', 'SPLEEN', '脾脏大小形态正常', FALSE, '未见明显异常', 3),
(1, '泌尿系超声', '双肾', 'KIDNEY', '双肾大小形态正常，未见结石及积水', FALSE, '未见明显异常', 4),
(1, '心电图', '常规心电图', 'ECG', '窦性心律，心率72次/分，心电图正常', FALSE, '正常心电图', 5),
(1, '胸部X光', '胸部正位片', 'CXR', '双肺纹理清晰，心影大小形态正常', FALSE, '未见明显异常', 6),

-- 体检2的检查结果
(2, '腹部超声', '肝脏', 'LIVER', '肝脏形态大小正常，实质回声稍增强', FALSE, '轻度脂肪肝可能', 1),
(2, '腹部超声', '胆囊', 'GALLBLADDER', '胆囊大小形态正常', FALSE, '未见明显异常', 2),
(2, '心电图', '常规心电图', 'ECG', '窦性心律，心电图正常', FALSE, '正常心电图', 3),

-- 体检3的检查结果
(3, '腹部超声', '肝脏', 'LIVER', '肝脏形态大小正常', FALSE, '未见异常', 1),
(3, '腹部超声', '胆囊', 'GALLBLADDER', '胆囊大小形态正常', FALSE, '未见异常', 2),
(3, '心电图', '常规心电图', 'ECG', '窦性心律，心率68次/分', FALSE, '正常心电图', 3),
(3, '胸部X光', '胸部正位片', 'CXR', '心肺未见明显异常', FALSE, '未见异常', 4),

-- 体检4的检查结果
(4, '腹部超声', '肝脏', 'LIVER', '肝脏大小形态正常', FALSE, '未见异常', 1),
(4, '心电图', '常规心电图', 'ECG', '窦性心律，心率78次/分', FALSE, '正常范围', 2),

-- 体检5的检查结果
(5, '腹部超声', '肝脏', 'LIVER', '肝脏形态饱满，实质回声增强', TRUE, '中度脂肪肝', 1),
(5, '腹部超声', '胆囊', 'GALLBLADDER', '胆囊壁稍毛糙', FALSE, '建议随访', 2),
(5, '心电图', '常规心电图', 'ECG', '窦性心律', FALSE, '正常心电图', 3),

-- 体检6的检查结果
(6, '腹部超声', '肝脏', 'LIVER', '肝脏形态大小正常', FALSE, '未见异常', 1),
(6, '心电图', '常规心电图', 'ECG', '窦性心律，心率70次/分', FALSE, '正常', 2),

-- 体检7的检查结果
(7, '腹部超声', '肝脏', 'LIVER', '肝脏形态大小正常，实质回声均匀', FALSE, '未见异常', 1),
(7, '腹部超声', '胆囊', 'GALLBLADDER', '胆囊大小形态正常', FALSE, '未见异常', 2),
(7, '腹部超声', '脾脏', 'SPLEEN', '脾脏大小形态正常', FALSE, '未见异常', 3),
(7, '泌尿系超声', '双肾', 'KIDNEY', '双肾大小形态正常', FALSE, '未见异常', 4),
(7, '心电图', '常规心电图', 'ECG', '窦性心律，心率65次/分', FALSE, '正常心电图', 5),
(7, '胸部X光', '胸部正位片', 'CXR', '心肺未见异常', FALSE, '未见异常', 6),

-- 体检8的检查结果
(8, '腹部超声', '肝脏', 'LIVER', '肝脏回声稍增强', TRUE, '建议进一步检查', 1),
(8, '心电图', '常规心电图', 'ECG', '窦性心律', FALSE, '正常', 2),

-- 体检9的检查结果
(9, '腹部超声', '肝脏', 'LIVER', '肝脏形态大小正常', FALSE, '未见异常', 1),
(9, '泌尿系超声', '双肾', 'KIDNEY', '双肾大小形态正常', FALSE, '未见异常', 2),
(9, '心电图', '常规心电图', 'ECG', '窦性心律，心率72次/分', FALSE, '正常心电图', 3);

-- 查询统计
SELECT '体检主记录' as table_name, COUNT(*) as count FROM health_exams
UNION ALL
SELECT '检验结果', COUNT(*) FROM health_exam_lab_results
UNION ALL
SELECT '检查结果', COUNT(*) FROM health_exam_exam_results;

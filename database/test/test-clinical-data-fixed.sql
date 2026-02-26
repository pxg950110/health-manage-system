-- =============================================
-- 健康管理系统 - 临床业务测试数据生成脚本 (修正版)
-- 生成就诊、诊断、检查、检验、处方等详细数据
-- 注意: 此脚本不会删除现有数据
-- =============================================

SET work_mem = '256MB';

-- =============================================
-- 1. 门诊诊断数据 (10000条) - cdr_diagnosis
-- =============================================
INSERT INTO cdr_diagnosis (
    empi, visit_id, visit_type, visit_date,
    dept_code, dept_name, doctor_id, doctor_name,
    diagnosis_type, diagnosis_code, diagnosis_name, diagnosis_date,
    diagnosis_id, patient_id, doctor_code,
    created_at, updated_at
)
SELECT
    p.patient_number::TEXT,
    'VISIT' || LPAD(ROW_NUMBER() OVER (PARTITION BY p.patient_id ORDER BY e.encounter_date)::TEXT, 6, '0'),
    CASE FLOOR(RANDOM() * 4)
        WHEN 0 THEN 'outpatient'
        WHEN 1 THEN 'emergency'
        WHEN 2 THEN 'specialist'
        ELSE 'followup'
    END,
    e.encounter_date,
    CASE FLOOR(RANDOM() * 20)
        WHEN 0 THEN 'DEPT001'
        WHEN 1 THEN 'DEPT002'
        WHEN 2 THEN 'DEPT003'
        WHEN 3 THEN 'DEPT004'
        WHEN 4 THEN 'DEPT005'
        WHEN 5 THEN 'DEPT006'
        WHEN 6 THEN 'DEPT007'
        WHEN 7 THEN 'DEPT008'
        WHEN 8 THEN 'DEPT009'
        WHEN 9 THEN 'DEPT010'
        WHEN 10 THEN 'DEPT011'
        WHEN 11 THEN 'DEPT012'
        WHEN 12 THEN 'DEPT013'
        WHEN 13 THEN 'DEPT014'
        WHEN 14 THEN 'DEPT015'
        WHEN 15 THEN 'DEPT016'
        WHEN 16 THEN 'DEPT017'
        WHEN 17 THEN 'DEPT018'
        WHEN 18 THEN 'DEPT019'
        ELSE 'DEPT020'
    END,
    CASE FLOOR(RANDOM() * 20)
        WHEN 0 THEN '内科'
        WHEN 1 THEN '外科'
        WHEN 2 THEN '儿科'
        WHEN 3 THEN '妇产科'
        WHEN 4 THEN '骨科'
        WHEN 5 THEN '心血管科'
        WHEN 6 THEN '呼吸科'
        WHEN 7 THEN '消化科'
        WHEN 8 THEN '神经科'
        WHEN 9 THEN '内分泌科'
        WHEN 10 THEN '肾内科'
        WHEN 11 THEN '血液科'
        WHEN 12 THEN '风湿免疫科'
        WHEN 13 THEN '感染科'
        WHEN 14 THEN '肿瘤科'
        WHEN 15 THEN '急诊科'
        WHEN 16 THEN '眼科'
        WHEN 17 THEN '耳鼻喉科'
        WHEN 18 THEN '皮肤科'
        WHEN 19 THEN '中医科'
        ELSE '康复科'
    END,
    'DOC' || LPAD((FLOOR(RANDOM() * 50) + 1)::TEXT, 4, '0'),
    CASE FLOOR(RANDOM() * 20)
        WHEN 0 THEN '王医生'
        WHEN 1 THEN '李医生'
        WHEN 2 THEN '张医生'
        WHEN 3 THEN '刘医生'
        WHEN 4 THEN '陈医生'
        WHEN 5 THEN '杨医生'
        WHEN 6 THEN '赵医生'
        WHEN 7 THEN '黄医生'
        WHEN 8 THEN '周医生'
        WHEN 9 THEN '吴医生'
        WHEN 10 THEN '徐医生'
        WHEN 11 THEN '孙医生'
        WHEN 12 THEN '马医生'
        WHEN 13 THEN '朱医生'
        WHEN 14 THEN '高医生'
        WHEN 15 THEN '林医生'
        WHEN 16 THEN '何医生'
        WHEN 17 THEN '郭医生'
        WHEN 18 THEN '罗医生'
        WHEN 19 THEN '梁医生'
        ELSE '郑医生'
    END,
    CASE FLOOR(RANDOM() * 3)
        WHEN 0 THEN 'primary'
        WHEN 1 THEN 'secondary'
        ELSE 'admission'
    END,
    CASE FLOOR(RANDOM() * 30)
        WHEN 0 THEN 'I10'
        WHEN 1 THEN 'I10.0'
        WHEN 2 THEN 'E11.9'
        WHEN 3 THEN 'I25.1'
        WHEN 4 THEN 'I63.9'
        WHEN 5 THEN 'J44.9'
        WHEN 6 THEN 'N18.9'
        WHEN 7 THEN 'M06.9'
        WHEN 8 THEN 'M81.9'
        WHEN 9 THEN 'E05.9'
        WHEN 10 THEN 'M10.9'
        WHEN 11 THEN 'G20'
        WHEN 12 THEN 'G30.9'
        WHEN 13 THEN 'F32.9'
        WHEN 14 THEN 'J45.9'
        WHEN 15 THEN 'K29.5'
        WHEN 16 THEN 'K76.0'
        WHEN 17 THEN 'E78.5'
        WHEN 18 THEN 'M47.9'
        WHEN 19 THEN 'M51.1'
        WHEN 20 THEN 'I50'
        WHEN 21 THEN 'I21.0'
        WHEN 22 THEN 'J18.0'
        WHEN 23 THEN 'K35.8'
        WHEN 24 THEN 'K42.9'
        WHEN 25 THEN 'N17.9'
        WHEN 26 THEN 'I48.0'
        WHEN 27 THEN 'E11.5'
        WHEN 28 THEN 'J15'
        WHEN 29 THEN 'I21.9'
        ELSE 'K59.9'
    END,
    CASE FLOOR(RANDOM() * 30)
        WHEN 0 THEN 'I10'
        WHEN 1 THEN 'I10.0'
        WHEN 2 THEN 'E11.9'
        WHEN 3 THEN 'I25.1'
        WHEN 4 THEN 'I63.9'
        WHEN 5 THEN 'J44.9'
        WHEN 6 THEN 'N18.9'
        WHEN 7 THEN 'M06.9'
        WHEN 8 THEN 'M81.9'
        WHEN 9 THEN 'E05.9'
        WHEN 10 THEN 'M10.9'
        WHEN 11 THEN 'G20'
        WHEN 12 THEN 'G30.9'
        WHEN 13 THEN 'F32.9'
        WHEN 14 THEN 'J45.9'
        WHEN 15 THEN 'K29.5'
        WHEN 16 THEN 'K76.0'
        WHEN 17 THEN 'E78.5'
        WHEN 18 THEN 'M47.9'
        WHEN 19 THEN 'M51.1'
        WHEN 20 THEN 'I50'
        WHEN 21 THEN 'I21.0'
        WHEN 22 THEN 'J18.0'
        WHEN 23 THEN 'K35.8'
        WHEN 24 THEN 'K42.9'
        WHEN 25 THEN 'N17.9'
        WHEN 26 THEN 'I48.0'
        WHEN 27 THEN 'E11.5'
        WHEN 28 THEN 'J15'
        WHEN 29 THEN 'I21.9'
        ELSE 'K59.9'
    END,
    CASE FLOOR(RANDOM() * 30)
        WHEN 0 THEN '原发性高血压'
        WHEN 1 THEN '2型糖尿病'
        WHEN 2 THEN '冠心病'
        WHEN 3 THEN '脑梗死'
        WHEN 4 THEN '慢性阻塞性肺疾病'
        WHEN 5 THEN '慢性肾脏病'
        WHEN 6 THEN '类风湿关节炎'
        WHEN 7 THEN '骨质疏松'
        WHEN 8 THEN '甲状腺功能亢进'
        WHEN 9 THEN '痛风'
        WHEN 10 THEN '帕金森病'
        WHEN 11 THEN '阿尔茨海默病'
        WHEN 12 THEN '抑郁症'
        WHEN 13 THEN '支气管哮喘'
        WHEN 14 THEN '慢性胃炎'
        WHEN 15 THEN '脂肪肝'
        WHEN 16 THEN '高脂血症'
        WHEN 17 THEN '颈椎病'
        WHEN 18 THEN '腰椎间盘突出'
        WHEN 19 THEN '慢性心力衰竭'
        WHEN 20 THEN '急性心肌梗死'
        WHEN 21 THEN '肺炎'
        WHEN 22 THEN '急性阑尾炎'
        WHEN 23 THEN '胆石症'
        WHEN 24 THEN '急性肾衰竭'
        WHEN 25 THEN '心房颤动'
        WHEN 26 THEN '2型糖尿病伴并发症'
        WHEN 27 THEN '病毒性肺炎'
        WHEN 28 THEN '急性冠脉综合征'
        WHEN 29 THEN '肠易激综合征'
        ELSE '上呼吸道感染'
    END,
    e.encounter_date,
    'DX' || LPAD(ROW_NUMBER() OVER (ORDER BY e.encounter_date, p.patient_id)::TEXT, 10, '0'),
    p.patient_id::TEXT,
    'DOC' || LPAD((FLOOR(RANDOM() * 50) + 1)::TEXT, 4, '0'),
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM patients p
JOIN encounters e ON p.patient_id = e.patient_id
CROSS JOIN generate_series(1, CASE WHEN RANDOM() > 0.3 THEN 2 ELSE 1 END) AS g
LIMIT 10000;

SELECT 'cdr_diagnosis inserted:', COUNT(*) FROM cdr_diagnosis;

-- =============================================
-- 2. 检查申请数据 (5000条) - cdr_exam_order
-- =============================================
INSERT INTO cdr_exam_order (
    empi, order_id, order_no, order_date,
    exam_type, exam_part, dept_code, doctor_name,
    status, patient_id, visit_id, doctor_code, exam_items,
    created_at, updated_at
)
SELECT
    p.patient_number::TEXT,
    'EXAM_ORDER' || LPAD(ROW_NUMBER() OVER (ORDER BY e.encounter_date)::TEXT, 10, '0'),
    'EO' || LPAD(ROW_NUMBER() OVER (ORDER BY e.encounter_date)::TEXT, 10, '0'),
    e.encounter_date + (RANDOM() * INTERVAL '1 hour'),
    CASE FLOOR(RANDOM() * 10)
        WHEN 0 THEN 'CT'
        WHEN 1 THEN 'MRI'
        WHEN 2 THEN 'X光'
        WHEN 3 THEN '超声'
        WHEN 4 THEN '心电图'
        WHEN 5 THEN '彩超'
        WHEN 6 THEN '骨密度'
        WHEN 7 THEN '肺功能'
        WHEN 8 THEN '内镜'
        ELSE '造影'
    END,
    CASE FLOOR(RANDOM() * 10)
        WHEN 0 THEN '胸部'
        WHEN 1 THEN '头部'
        WHEN 2 THEN '腹部'
        WHEN 3 THEN '心脏'
        WHEN 4 THEN '四肢关节'
        WHEN 5 THEN '脊柱'
        WHEN 6 THEN '颈部'
        WHEN 7 THEN '泌尿系'
        WHEN 8 THEN '消化系'
        ELSE '全身'
    END,
    CASE FLOOR(RANDOM() * 10)
        WHEN 0 THEN 'DEPT001'
        WHEN 1 THEN 'DEPT002'
        WHEN 2 THEN 'DEPT003'
        WHEN 3 THEN 'DEPT004'
        WHEN 4 THEN 'DEPT005'
        WHEN 5 THEN 'DEPT006'
        WHEN 6 THEN 'DEPT007'
        WHEN 7 THEN 'DEPT008'
        WHEN 8 THEN 'DEPT009'
        ELSE 'DEPT010'
    END,
    CASE FLOOR(RANDOM() * 20)
        WHEN 0 THEN '王医生'
        WHEN 1 THEN '李医生'
        WHEN 2 THEN '张医生'
        WHEN 3 THEN '刘医生'
        WHEN 4 THEN '陈医生'
        WHEN 5 THEN '杨医生'
        WHEN 6 THEN '赵医生'
        WHEN 7 THEN '黄医生'
        WHEN 8 THEN '周医生'
        WHEN 9 THEN '吴医生'
        WHEN 10 THEN '徐医生'
        WHEN 11 THEN '孙医生'
        WHEN 12 THEN '马医生'
        WHEN 13 THEN '朱医生'
        WHEN 14 THEN '高医生'
        WHEN 15 THEN '林医生'
        WHEN 16 THEN '何医生'
        WHEN 17 THEN '郭医生'
        WHEN 18 THEN '罗医生'
        WHEN 19 THEN '梁医生'
        ELSE '郑医生'
    END,
    CASE FLOOR(RANDOM() * 3)
        WHEN 0 THEN 'pending'
        WHEN 1 THEN 'approved'
        ELSE 'completed'
    END,
    p.patient_id::TEXT,
    e.encounter_number,
    'DOC' || LPAD((FLOOR(RANDOM() * 50) + 1)::TEXT, 4, '0'),
    CASE FLOOR(RANDOM() * 5)
        WHEN 0 THEN '常规检查'
        WHEN 1 THEN '增强扫描'
        WHEN 2 THEN '平扫'
        WHEN 3 THEN '造影检查'
        ELSE '功能检查'
    END,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM patients p
JOIN encounters e ON p.patient_id = e.patient_id
WHERE RANDOM() > 0.3
LIMIT 5000;

SELECT 'cdr_exam_order inserted:', COUNT(*) FROM cdr_exam_order;

-- =============================================
-- 3. 检查报告数据 (5000条) - cdr_exam_report
-- =============================================
INSERT INTO cdr_exam_report (
    empi, order_id, order_no, exam_date,
    exam_type, exam_part, report_id, report_no,
    report_date, report_status, report_text, conclusion,
    reporter_id, reporter_name, reviewer_id, reviewer_name,
    image_urls, patient_id, clinical_info, impression,
    review_doctor, review_time,
    created_at, updated_at
)
SELECT
    o.empi,
    o.order_id,
    o.order_no,
    o.order_date + (RANDOM() * INTERVAL '4 hours'),
    o.exam_type,
    o.exam_part,
    'REPORT' || LPAD(ROW_NUMBER() OVER (ORDER BY o.order_date)::TEXT, 10, '0'),
    'RP' || LPAD(ROW_NUMBER() OVER (ORDER BY o.order_date)::TEXT, 10, '0'),
    o.order_date + (RANDOM() * INTERVAL '6 hours'),
    CASE FLOOR(RANDOM() * 3)
        WHEN 0 THEN 'verified'
        WHEN 1 THEN 'preliminary'
        ELSE 'final'
    END,
    CASE FLOOR(RANDOM() * 10)
        WHEN 0 THEN '检查所见：双肺纹理清晰，未见明显异常。心影大小、形态在正常范围。双侧膈肌光滑，肋膈角锐利。'
        WHEN 1 THEN '检查所见：肝脏大小、形态正常，表面光滑，实质回声均匀。胆囊大小正常，壁不厚，腔内未见异常回声。'
        WHEN 2 THEN '检查所见：心脏形态、大小正常，各瓣膜形态、结构未见异常。室壁运动正常，心功能正常。'
        WHEN 3 THEN '检查所见：脑实质内未见明显异常密度影。脑室系统大小、形态正常，中线结构居中。'
        WHEN 4 THEN '检查所见：所示骨质结构完整，未见明显骨折征象。关节间隙正常，软组织未见异常肿胀。'
        WHEN 5 THEN '检查所见：甲状腺大小、形态正常，实质回声均匀。未见明显结节或占位性病变。'
        WHEN 6 THEN '检查所见：双侧乳腺腺体结构清晰，未见明显异常密度影或肿块。皮肤及皮下组织未见异常。'
        WHEN 7 THEN '检查所见：腹部实质脏器形态、大小正常，实质回声均匀。腹腔内未见明显积液或肿块。'
        WHEN 8 THEN '检查所见：颈椎生理曲度存在，椎体边缘光滑，椎间隙高度正常。未见明显椎间盘突出或椎管狭窄。'
        WHEN 9 THEN '检查所见：所示血管走向自然，管壁光滑，未见明显狭窄或扩张。血流信号良好。'
        ELSE '检查所见：各组织结构显示清晰，未见明显异常密度影。所示范围内未见明显占位性病变。'
    END,
    CASE FLOOR(RANDOM() * 10)
        WHEN 0 THEN '未见明显异常，建议定期复查。'
        WHEN 1 THEN '符合慢性支气管炎表现，建议抗炎治疗后复查。'
        WHEN 2 THEN '心电图大致正常，建议结合临床。'
        WHEN 3 THEN '脑CT未见明显异常，建议结合临床症状综合分析。'
        WHEN 4 THEN '骨骼未见明显异常，建议适当休息，避免过度劳累。'
        WHEN 5 THEN '甲状腺未见明显异常，建议定期超声检查。'
        WHEN 6 THEN '乳腺BI-RADS分类：2类，建议定期复查。'
        WHEN 7 THEN '腹部超声未见明显异常，建议结合临床化验检查。'
        WHEN 8 THEN '颈椎退行性改变，建议注意颈部休息，避免长时间低头。'
        WHEN 9 THEN '血管检查未见明显异常，建议控制血压、血脂等危险因素。'
        ELSE '检查结果在正常范围内，建议健康生活方式。'
    END,
    'TECH' || LPAD((FLOOR(RANDOM() * 20) + 1)::TEXT, 4, '0'),
    CASE FLOOR(RANDOM() * 10)
        WHEN 0 THEN '王技师'
        WHEN 1 THEN '李技师'
        WHEN 2 THEN '张技师'
        WHEN 3 THEN '刘技师'
        WHEN 4 THEN '陈技师'
        WHEN 5 THEN '杨技师'
        WHEN 6 THEN '赵技师'
        WHEN 7 THEN '黄技师'
        WHEN 8 THEN '周技师'
        WHEN 9 THEN '吴技师'
        ELSE '徐技师'
    END,
    CASE FLOOR(RANDOM() * 10)
        WHEN 0 THEN '王主任'
        WHEN 1 THEN '李主任'
        WHEN 2 THEN '张主任'
        WHEN 3 THEN '刘主任'
        WHEN 4 THEN '陈主任'
        WHEN 5 THEN '杨主任'
        WHEN 6 THEN '赵主任'
        WHEN 7 THEN '黄主任'
        WHEN 8 THEN '周主任'
        WHEN 9 THEN '吴主任'
        ELSE '徐主任'
    END,
    ARRAY['https://storage.example.com/images/' || LPAD(ROW_NUMBER() OVER (ORDER BY o.order_date)::TEXT, 10, '0') || '.jpg']::TEXT[],
    o.patient_id,
    CASE FLOOR(RANDOM() * 5)
        WHEN 0 THEN '患者因' ||
             CASE FLOOR(RANDOM() * 5)
                WHEN 0 THEN '头痛'
                WHEN 1 THEN '胸痛'
                WHEN 2 THEN '腹痛'
                WHEN 3 THEN '发热'
                ELSE '咳嗽'
             END || '3天余，申请检查。'
        WHEN 1 THEN '患者既往有' ||
             CASE FLOOR(RANDOM() * 5)
                WHEN 0 THEN '高血压'
                WHEN 1 THEN '糖尿病'
                WHEN 2 THEN '冠心病'
                WHEN 3 THEN '哮喘'
                ELSE '肾病'
             END || '病史，申请常规检查。'
        WHEN 2 THEN '患者因' ||
             CASE FLOOR(RANDOM() * 5)
                WHEN 0 THEN '体检'
                WHEN 1 THEN '常规复查'
                WHEN 2 THEN '术前评估'
                WHEN 3 THEN '术后随访'
                ELSE '症状评估'
             END || '，行影像学检查。'
        WHEN 3 THEN '患者' ||
             CASE FLOOR(RANDOM() * 4)
                WHEN 0 THEN '无症状'
                WHEN 1 THEN '偶感不适'
                WHEN 2 THEN '持续疼痛'
                ELSE '功能受限'
             END || '，建议行相关检查明确诊断。'
        ELSE '患者申请' || o.exam_type || '检查，协助临床诊断。'
    END,
    CASE FLOOR(RANDOM() * 10)
        WHEN 0 THEN '1. 建议结合临床综合分析。2. 注意休息，避免劳累。3. 适当运动，增强体质。'
        WHEN 1 THEN '1. 建议定期复查，监测病情变化。2. 遵医嘱用药。3. 低盐低脂饮食。'
        WHEN 2 THEN '1. 建议进一步完善相关检查。2. 如有不适及时就诊。3. 保持良好生活习惯。'
        WHEN 3 THEN '1. 建议结合临床症状综合评估。2. 必要时请专科会诊。3. 定期随访观察。'
        WHEN 4 THEN '1. 检查结果基本正常。2. 建议健康体检。3. 如有异常变化请及时就医。'
        WHEN 5 THEN '1. 建议控制基础疾病。2. 定期监测相关指标。3. 避免诱发因素。'
        WHEN 6 THEN '1. 建议进一步检查明确诊断。2. 对症支持治疗。3. 密切观察病情变化。'
        WHEN 7 THEN '1. 建议遵医嘱治疗。2. 定期复查评估疗效。3. 注意药物不良反应。'
        WHEN 8 THEN '1. 建议完善相关化验检查。2. 综合评估病情。3. 制定个体化治疗方案。'
        WHEN 9 THEN '1. 建议专科门诊随访。2. 调整生活方式。3. 必要时住院治疗。'
        ELSE '1. 建议结合临床综合分析。2. 必要时请多学科会诊。3. 制定综合治疗方案。'
    END,
    'DOC' || LPAD((FLOOR(RANDOM() * 10) + 1)::TEXT, 4, '0'),
    o.order_date + (RANDOM() * INTERVAL '12 hours'),
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM cdr_exam_order o
LIMIT 5000;

SELECT 'cdr_exam_report inserted:', COUNT(*) FROM cdr_exam_report;

-- =============================================
-- 4. 检验申请数据 (8000条) - cdr_lab_order
-- =============================================
INSERT INTO cdr_lab_order (
    empi, order_id, order_no, order_date,
    exam_type, specimen_type, dept_code, doctor_name,
    status, patient_id, visit_id, doctor_code, test_items,
    created_at, updated_at
)
SELECT
    p.patient_number::TEXT,
    'LAB_ORDER' || LPAD(ROW_NUMBER() OVER (ORDER BY e.encounter_date)::TEXT, 10, '0'),
    'LO' || LPAD(ROW_NUMBER() OVER (ORDER BY e.encounter_date)::TEXT, 10, '0'),
    e.encounter_date + (RANDOM() * INTERVAL '30 minutes'),
    CASE FLOOR(RANDOM() * 8)
        WHEN 0 THEN '血常规'
        WHEN 1 THEN '生化全项'
        WHEN 2 THEN '肝功能'
        WHEN 3 THEN '肾功能'
        WHEN 4 THEN '血糖血脂'
        WHEN 5 THEN '甲状腺功能'
        WHEN 6 THEN '肿瘤标志物'
        WHEN 7 THEN '凝血功能'
        ELSE '免疫检查'
    END,
    CASE FLOOR(RANDOM() * 5)
        WHEN 0 THEN '静脉血'
        WHEN 1 THEN '指尖血'
        WHEN 2 THEN '尿液'
        WHEN 3 THEN '粪便'
        ELSE '咽拭子'
    END,
    CASE FLOOR(RANDOM() * 10)
        WHEN 0 THEN 'DEPT001'
        WHEN 1 THEN 'DEPT002'
        WHEN 2 THEN 'DEPT003'
        WHEN 3 THEN 'DEPT004'
        WHEN 4 THEN 'DEPT005'
        WHEN 5 THEN 'DEPT006'
        WHEN 6 THEN 'DEPT007'
        WHEN 7 THEN 'DEPT008'
        WHEN 8 THEN 'DEPT009'
        ELSE 'DEPT010'
    END,
    CASE FLOOR(RANDOM() * 20)
        WHEN 0 THEN '王医生'
        WHEN 1 THEN '李医生'
        WHEN 2 THEN '张医生'
        WHEN 3 THEN '刘医生'
        WHEN 4 THEN '陈医生'
        WHEN 5 THEN '杨医生'
        WHEN 6 THEN '赵医生'
        WHEN 7 THEN '黄医生'
        WHEN 8 THEN '周医生'
        WHEN 9 THEN '吴医生'
        WHEN 10 THEN '徐医生'
        WHEN 11 THEN '孙医生'
        WHEN 12 THEN '马医生'
        WHEN 13 THEN '朱医生'
        WHEN 14 THEN '高医生'
        WHEN 15 THEN '林医生'
        WHEN 16 THEN '何医生'
        WHEN 17 THEN '郭医生'
        WHEN 18 THEN '罗医生'
        WHEN 19 THEN '梁医生'
        ELSE '郑医生'
    END,
    CASE FLOOR(RANDOM() * 3)
        WHEN 0 THEN 'pending'
        WHEN 1 THEN 'processing'
        ELSE 'completed'
    END,
    p.patient_id::TEXT,
    e.encounter_number,
    'DOC' || LPAD((FLOOR(RANDOM() * 50) + 1)::TEXT, 4, '0'),
    CASE FLOOR(RANDOM() * 8)
        WHEN 0 THEN 'WBC,RBC,HGB,PLT'
        WHEN 1 THEN 'ALT,AST,TBIL,DBIL,ALB'
        WHEN 2 THEN 'BUN,CR,UA,GLU'
        WHEN 3 THEN 'GLU,HbA1c,TC,TG,LDL,HDL'
        WHEN 4 THEN 'TSH,FT3,FT4,TPO'
        WHEN 5 THEN 'CEA,AFP,CA19-9,CA125'
        WHEN 6 THEN 'PT,APTT,TT,FBG'
        ELSE 'IgG,IgA,IgM,C3,C4'
    END,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM patients p
JOIN encounters e ON p.patient_id = e.patient_id
CROSS JOIN generate_series(1, CASE WHEN RANDOM() > 0.2 THEN 3 ELSE 1 END) AS g
LIMIT 8000;

SELECT 'cdr_lab_order inserted:', COUNT(*) FROM cdr_lab_order;

-- =============================================
-- 5. 检验报告数据 (8000条) - cdr_lab_report
-- =============================================
INSERT INTO cdr_lab_report (
    empi, order_id, order_no, order_date,
    exam_type, specimen_type, report_id, report_no,
    report_date, report_status, reporter_id, reporter_name,
    reviewer_id, reviewer_name, review_time,
    patient_id, review_doctor,
    created_at, updated_at
)
SELECT
    o.empi,
    o.order_id,
    o.order_no,
    o.order_date,
    o.exam_type,
    o.specimen_type,
    'LAB_REPORT' || LPAD(ROW_NUMBER() OVER (ORDER BY o.order_date)::TEXT, 10, '0'),
    'LR' || LPAD(ROW_NUMBER() OVER (ORDER BY o.order_date)::TEXT, 10, '0'),
    o.order_date + (RANDOM() * INTERVAL '3 hours'),
    CASE FLOOR(RANDOM() * 3)
        WHEN 0 THEN 'verified'
        WHEN 1 THEN 'preliminary'
        ELSE 'final'
    END,
    'TECH' || LPAD((FLOOR(RANDOM() * 20) + 1)::TEXT, 4, '0'),
    CASE FLOOR(RANDOM() * 10)
        WHEN 0 THEN '王技师'
        WHEN 1 THEN '李技师'
        WHEN 2 THEN '张技师'
        WHEN 3 THEN '刘技师'
        WHEN 4 THEN '陈技师'
        WHEN 5 THEN '杨技师'
        WHEN 6 THEN '赵技师'
        WHEN 7 THEN '黄技师'
        WHEN 8 THEN '周技师'
        WHEN 9 THEN '吴技师'
        ELSE '徐技师'
    END,
    'DOC' || LPAD((FLOOR(RANDOM() * 10) + 1)::TEXT, 4, '0'),
    CASE FLOOR(RANDOM() * 10)
        WHEN 0 THEN '王主任'
        WHEN 1 THEN '李主任'
        WHEN 2 THEN '张主任'
        WHEN 3 THEN '刘主任'
        WHEN 4 THEN '陈主任'
        WHEN 5 THEN '杨主任'
        WHEN 6 THEN '赵主任'
        WHEN 7 THEN '黄主任'
        WHEN 8 THEN '周主任'
        WHEN 9 THEN '吴主任'
        ELSE '徐主任'
    END,
    o.order_date + (RANDOM() * INTERVAL '6 hours'),
    o.patient_id,
    'DOC' || LPAD((FLOOR(RANDOM() * 10) + 1)::TEXT, 4, '0'),
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM cdr_lab_order o
LIMIT 8000;

SELECT 'cdr_lab_report inserted:', COUNT(*) FROM cdr_lab_report;

-- =============================================
-- 6. 处方数据 (5000条) - cdr_prescription
-- =============================================
INSERT INTO cdr_prescription (
    empi, prescription_id, prescription_no, prescription_date,
    dept_code, dept_name, doctor_id, doctor_name,
    total_amount, status, patient_id, visit_id, doctor_code,
    prescription_type, drug_count, total_fee,
    created_at, updated_at
)
SELECT
    p.patient_number::TEXT,
    'RX' || LPAD(ROW_NUMBER() OVER (ORDER BY e.encounter_date)::TEXT, 12, '0'),
    'RX' || LPAD(ROW_NUMBER() OVER (ORDER BY e.encounter_date)::TEXT, 10, '0'),
    e.encounter_date + (RANDOM() * INTERVAL '30 minutes'),
    CASE FLOOR(RANDOM() * 10)
        WHEN 0 THEN 'DEPT001'
        WHEN 1 THEN 'DEPT002'
        WHEN 2 THEN 'DEPT003'
        WHEN 3 THEN 'DEPT004'
        WHEN 4 THEN 'DEPT005'
        WHEN 5 THEN 'DEPT006'
        WHEN 6 THEN 'DEPT007'
        WHEN 7 THEN 'DEPT008'
        WHEN 8 THEN 'DEPT009'
        ELSE 'DEPT010'
    END,
    CASE FLOOR(RANDOM() * 20)
        WHEN 0 THEN '内科'
        WHEN 1 THEN '外科'
        WHEN 2 THEN '儿科'
        WHEN 3 THEN '妇产科'
        WHEN 4 THEN '骨科'
        WHEN 5 THEN '心血管科'
        WHEN 6 THEN '呼吸科'
        WHEN 7 THEN '消化科'
        WHEN 8 THEN '神经科'
        WHEN 9 THEN '内分泌科'
        WHEN 10 THEN '肾内科'
        WHEN 11 THEN '血液科'
        WHEN 12 THEN '风湿免疫科'
        WHEN 13 THEN '感染科'
        WHEN 14 THEN '肿瘤科'
        WHEN 15 THEN '急诊科'
        WHEN 16 THEN '眼科'
        WHEN 17 THEN '耳鼻喉科'
        WHEN 18 THEN '皮肤科'
        WHEN 19 THEN '中医科'
        ELSE '康复科'
    END,
    'DOC' || LPAD((FLOOR(RANDOM() * 50) + 1)::TEXT, 4, '0'),
    CASE FLOOR(RANDOM() * 10)
        WHEN 0 THEN '王医生'
        WHEN 1 THEN '李医生'
        WHEN 2 THEN '张医生'
        WHEN 3 THEN '刘医生'
        WHEN 4 THEN '陈医生'
        WHEN 5 THEN '杨医生'
        WHEN 6 THEN '赵医生'
        WHEN 7 THEN '黄医生'
        WHEN 8 THEN '周医生'
        WHEN 9 THEN '吴医生'
        WHEN 10 THEN '徐医生'
        WHEN 11 THEN '孙医生'
        WHEN 12 THEN '马医生'
        WHEN 13 THEN '朱医生'
        WHEN 14 THEN '高医生'
        WHEN 15 THEN '林医生'
        WHEN 16 THEN '何医生'
        WHEN 17 THEN '郭医生'
        WHEN 18 THEN '罗医生'
        WHEN 19 THEN '梁医生'
        ELSE '郑医生'
    END,
    ROUND((50 + RANDOM() * 500)::NUMERIC, 2),
    CASE FLOOR(RANDOM() * 3)
        WHEN 0 THEN 'active'
        WHEN 1 THEN 'dispensed'
        ELSE 'completed'
    END,
    p.patient_id::TEXT,
    e.encounter_number,
    'DOC' || LPAD((FLOOR(RANDOM() * 50) + 1)::TEXT, 4, '0'),
    CASE FLOOR(RANDOM() * 3)
        WHEN 0 THEN 'western'
        WHEN 1 THEN 'chinese'
        ELSE 'combined'
    END,
    FLOOR(RANDOM() * 5) + 1,
    ROUND((50 + RANDOM() * 500)::NUMERIC, 2),
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM patients p
JOIN encounters e ON p.patient_id = e.patient_id
WHERE RANDOM() > 0.4
LIMIT 5000;

SELECT 'cdr_prescription inserted:', COUNT(*) FROM cdr_prescription;

-- =============================================
-- 7. 处方明细数据 (15000条) - cdr_prescription_item
-- =============================================
INSERT INTO cdr_prescription_item (
    empi, prescription_id, item_id, drug_name,
    drug_spec, drug_type, manufacturer,
    dosage, dosage_unit, quantity, unit, price,
    frequency, usage, total_amount,
    status, patient_id, created_at, updated_at
)
SELECT
    p.empi,
    p.prescription_id,
    'ITEM' || LPAD(ROW_NUMBER() OVER (PARTITION BY p.prescription_id ORDER BY RANDOM())::TEXT, 6, '0'),
    CASE FLOOR(RANDOM() * 50)
        WHEN 0 THEN '阿莫西林胶囊'
        WHEN 1 THEN '头孢拉定胶囊'
        WHEN 2 THEN '布洛芬缓释胶囊'
        WHEN 3 THEN '阿司匹林肠溶片'
        WHEN 4 THEN '硝苯地平控释片'
        WHEN 5 THEN '美托洛尔片'
        WHEN 6 THEN '辛伐他汀片'
        WHEN 7 THEN '二甲双胍片'
        WHEN 8 THEN '格列吡嗪片'
        WHEN 9 THEN '氯沙坦钾片'
        WHEN 10 THEN '厄贝沙坦片'
        WHEN 11 THEN '奥美拉唑肠溶胶囊'
        WHEN 12 THEN '兰索拉唑片'
        WHEN 13 THEN '雷贝拉唑钠肠溶片'
        WHEN 14 THEN '多潘立酮片'
        WHEN 15 THEN '莫沙必利片'
        WHEN 16 THEN '蒙脱石散'
        WHEN 17 THEN '枯草杆菌二联活菌胶囊'
        WHEN 18 THEN '双歧杆菌三联活菌胶囊'
        WHEN 19 THEN '复方甘草口服溶液'
        WHEN 20 THEN '急支糖浆'
        WHEN 21 THEN '川贝枇杷膏'
        WHEN 22 THEN '复方氨酚烷胺片'
        WHEN 23 THEN '连花清瘟胶囊'
        WHEN 24 THEN '板蓝根颗粒'
        WHEN 25 THEN '感冒灵颗粒'
        WHEN 26 THEN '维C银翘片'
        WHEN 27 THEN '复方甘草片'
        WHEN 28 THEN '氢氯噻嗪片'
        WHEN 29 THEN '呋塞米片'
        WHEN 30 THEN '螺内酯片'
        WHEN 31 THEN '苯磺酸氨氯地平片'
        WHEN 32 THEN '非洛地平缓释片'
        WHEN 33 THEN '瑞舒伐他汀钙片'
        WHEN 34 THEN '阿托伐他汀钙片'
        WHEN 35 THEN '匹伐他汀钙片'
        WHEN 36 THEN '格列美脲片'
        WHEN 37 THEN '瑞格列奈片'
        WHEN 38 THEN '那格列奈片'
        WHEN 39 THEN '西格列汀片'
        WHEN 40 THEN '利拉鲁肽注射液'
        WHEN 41 THEN '艾塞那肽注射液'
        WHEN 42 THEN '甘精胰岛素注射液'
        WHEN 43 THEN '门冬胰岛素注射液'
        WHEN 44 THEN '地特胰岛素注射液'
        WHEN 45 THEN '赖脯胰岛素注射液'
        WHEN 46 THEN '精蛋白生物合成人胰岛素注射液'
        WHEN 47 THEN '头孢克肟胶囊'
        WHEN 48 THEN '头孢呋辛酯片'
        WHEN 49 THEN '左氧氟沙星片'
        ELSE '阿莫西林克拉维酸钾片'
    END,
    CASE FLOOR(RANDOM() * 5)
        WHEN 0 THEN '0.25g*24粒'
        WHEN 1 THEN '0.5g*12片'
        WHEN 2 THEN '100mg*30片'
        WHEN 3 THEN '20mg*7片'
        ELSE '4mg*28片'
    END,
    CASE FLOOR(RANDOM() * 3)
        WHEN 0 THEN '西药'
        WHEN 1 THEN '中成药'
        ELSE '生物制品'
    END,
    CASE FLOOR(RANDOM() * 20)
        WHEN 0 THEN 'XX制药有限公司'
        WHEN 1 THEN 'YY药业集团'
        WHEN 2 THEN 'ZZ医药股份'
        WHEN 3 THEN 'AA生物技术公司'
        WHEN 4 THEN 'BB制药厂'
        WHEN 5 THEN 'CC医药有限公司'
        WHEN 6 THEN 'DD药业集团'
        WHEN 7 THEN 'EE生物制药'
        WHEN 8 THEN 'FF制药股份'
        WHEN 9 THEN 'GG医药有限公司'
        WHEN 10 THEN 'HH药业公司'
        WHEN 11 THEN 'II制药集团'
        WHEN 12 THEN 'JJ生物技术'
        WHEN 13 THEN 'KK制药厂'
        WHEN 14 THEN 'LL医药股份'
        WHEN 15 THEN 'MM制药有限公司'
        WHEN 16 THEN 'NN生物制药'
        WHEN 17 THEN 'OO药业集团'
        WHEN 18 THEN 'PP制药厂'
        WHEN 19 THEN 'QQ医药股份'
        ELSE 'RR生物技术公司'
    END,
    CASE FLOOR(RANDOM() * 10)
        WHEN 0 THEN '1日2次'
        WHEN 1 THEN '1日3次'
        WHEN 2 THEN '1日1次'
        WHEN 3 THEN '2日3次'
        WHEN 4 THEN '3日2次'
        WHEN 5 THEN '每日1次（睡前）'
        WHEN 6 THEN '每日2次（早晚各1次）'
        WHEN 7 THEN '每日3次（餐后服用）'
        WHEN 8 THEN '必要时服用'
        WHEN 9 THEN '遵医嘱服用'
        ELSE '按需服用'
    END,
    CASE FLOOR(RANDOM() * 4)
        WHEN 0 THEN '片'
        WHEN 1 THEN '粒'
        WHEN 2 THEN '袋'
        ELSE '支'
    END,
    (FLOOR(RANDOM() * 7) + 1) * CASE FLOOR(RANDOM() * 4)
        WHEN 0 THEN 1
        WHEN 1 THEN 2
        WHEN 2 THEN 3
        ELSE 4
    END,
    CASE FLOOR(RANDOM() * 4)
        WHEN 0 THEN '盒'
        WHEN 1 THEN '板'
        WHEN 2 THEN '袋'
        ELSE '支'
    END,
    ROUND((5 + RANDOM() * 100)::NUMERIC, 2),
    CASE FLOOR(RANDOM() * 10)
        WHEN 0 THEN '口服'
        WHEN 1 THEN '静脉注射'
        WHEN 2 THEN '肌肉注射'
        WHEN 3 THEN '外用'
        WHEN 4 THEN '吸入'
        WHEN 5 THEN '含服'
        WHEN 6 THEN '顿服'
        WHEN 7 THEN '遵医嘱'
        WHEN 8 THEN '必要时服用'
        WHEN 9 THEN '餐前服用'
        ELSE '餐后服用'
    END,
    '遵医嘱用药，注意药物不良反应。如有不适请及时就诊。',
    ((FLOOR(RANDOM() * 7) + 1) * CASE FLOOR(RANDOM() * 4)
        WHEN 0 THEN 1
        WHEN 1 THEN 2
        WHEN 2 THEN 3
        ELSE 4
    END) * ROUND((5 + RANDOM() * 100)::NUMERIC, 2),
    CASE FLOOR(RANDOM() * 3)
        WHEN 0 THEN 'pending'
        WHEN 1 THEN 'dispensed'
        ELSE 'completed'
    END,
    p.patient_id,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM cdr_prescription p
CROSS JOIN generate_series(1, FLOOR(RANDOM() * 3) + 1) AS g
LIMIT 15000;

SELECT 'cdr_prescription_item inserted:', COUNT(*) FROM cdr_prescription_item;

-- =============================================
-- 8. 统计生成的数据量
-- =============================================
SELECT
    'patients' AS table_name, COUNT(*) AS record_count FROM patients
UNION ALL SELECT 'encounters', COUNT(*) FROM encounters
UNION ALL SELECT 'cdr_diagnosis', COUNT(*) FROM cdr_diagnosis
UNION ALL SELECT 'cdr_exam_order', COUNT(*) FROM cdr_exam_order
UNION ALL SELECT 'cdr_exam_report', COUNT(*) FROM cdr_exam_report
UNION ALL SELECT 'cdr_lab_order', COUNT(*) FROM cdr_lab_order
UNION ALL SELECT 'cdr_lab_report', COUNT(*) FROM cdr_lab_report
UNION ALL SELECT 'cdr_prescription', COUNT(*) FROM cdr_prescription
UNION ALL SELECT 'cdr_prescription_item', COUNT(*) FROM cdr_prescription_item
ORDER BY table_name;

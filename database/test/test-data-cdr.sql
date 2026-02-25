-- =============================================
-- CDR 测试数据生成脚本
-- 生成时间: 2026-02-25
-- 说明: 基于已生成的1000个患者数据，生成CDR相关测试数据
-- =============================================

-- =============================================
-- 1. CDR 患者主索引数据 (与患者关联)
-- =============================================
INSERT INTO cdr_patient_master (empi, name, gender, birth_date, id_card, phone, address, source_system, created_at)
SELECT 
    p.empi_id,
    p.name,
    p.gender,
    p.birth_date,
    p.id_card,
    p.phone,
    p.address,
    'HIS',
    p.created_at
FROM patients p
WHERE p.id <= 1000;

-- =============================================
-- 2. CDR 诊断数据 (约2000条诊断记录)
-- =============================================
INSERT INTO cdr_diagnosis (empi, visit_id, visit_type, visit_date, dept_code, dept_name, doctor_id, doctor_name, diagnosis_type, diagnosis_code, diagnosis_name, diagnosis_date, created_at)
SELECT 
    p.empi_id,
    'V' || LPAD((100000 + FLOOR(RANDOM() * 900000))::TEXT, 6, '0'),
    (ARRAY['outpatient', 'inpatient'])[FLOOR(RANDOM() * 2)],
    (CURRENT_DATE - (RANDOM() * 730 * INTERVAL '1 day'))::DATE,
    dd.dept_code,
    dd.dept_name,
    ds.staff_code,
    ds.staff_name,
    CASE WHEN g.i = 1 THEN 'main' ELSE 'secondary' END,
    dt.icd_code,
    dt.name,
    (CURRENT_DATE - (RANDOM() * 730 * INTERVAL '1 day'))::DATE,
    CURRENT_TIMESTAMP - (RANDOM() * 365 * INTERVAL '1 day')
FROM patients p
CROSS JOIN (SELECT 1 AS i UNION SELECT 2) AS g
JOIN dict_department dd ON dd.id = FLOOR(RANDOM() * 20 + 1)
JOIN dict_staff ds ON ds.id = FLOOR(RANDOM() * 100 + 1)
CROSS JOIN disease_types dt
WHERE p.id <= 800 AND RANDOM() > 0.3
ORDER BY p.id, g.i
LIMIT 2000;

-- =============================================
-- 3. CDR 检验申请单数据 (约1500条)
-- =============================================
INSERT INTO cdr_lab_order (empi, order_id, order_no, order_date, exam_type, specimen_type, dept_code, doctor_name, status, created_at)
SELECT 
    p.empi_id,
    'LO' || LPAD(ROW_NUMBER() OVER ()::TEXT, 8, '0'),
    'LAB' || LPAD(ROW_NUMBER() OVER ()::TEXT, 10, '0'),
    CURRENT_TIMESTAMP - (RANDOM() * 365 * INTERVAL '1 day'),
    (ARRAY['血常规', '生化全项', '尿常规', '凝血功能', '甲状腺功能', '肿瘤标志物', '肝功能', '肾功能', '血脂四项', '糖化血红蛋白'])[FLOOR(RANDOM() * 10)],
    (ARRAY['静脉血', '动脉血', '尿液', '粪便', '脑脊液'])[FLOOR(RANDOM() * 5)],
    (SELECT dept_code FROM dict_department LIMIT 1 OFFSET FLOOR(RANDOM() * 20)),
    (SELECT staff_name FROM dict_staff LIMIT 1 OFFSET FLOOR(RANDOM() * 100)),
    'completed',
    CURRENT_TIMESTAMP - (RANDOM() * 365 * INTERVAL '1 day')
FROM patients p
WHERE p.id <= 700 AND RANDOM() > 0.4
LIMIT 1500;

-- =============================================
-- 4. CDR 检验报告数据 (约1500条)
-- =============================================
INSERT INTO cdr_lab_report (empi, order_id, order_no, order_date, exam_type, specimen_type, report_id, report_no, report_date, report_status, reporter_id, reporter_name, reviewer_id, reviewer_name, review_time, created_at)
SELECT 
    lo.empi,
    lo.order_id,
    lo.order_no,
    lo.order_date,
    lo.exam_type,
    lo.specimen_type,
    'LR' || LPAD(ROW_NUMBER() OVER ()::TEXT, 8, '0'),
    'RPT' || LPAD(ROW_NUMBER() OVER ()::TEXT, 10, '0'),
    lo.order_date + INTERVAL '4 hours',
    'final',
    (SELECT staff_code FROM dict_staff LIMIT 1 OFFSET FLOOR(RANDOM() * 100)),
    (SELECT staff_name FROM dict_staff LIMIT 1 OFFSET FLOOR(RANDOM() * 100)),
    (SELECT staff_code FROM dict_staff LIMIT 1 OFFSET FLOOR(RANDOM() * 100)),
    (SELECT staff_name FROM dict_staff LIMIT 1 OFFSET FLOOR(RANDOM() * 100)),
    lo.order_date + INTERVAL '6 hours',
    lo.created_at
FROM cdr_lab_order lo
LIMIT 1500;

-- =============================================
-- 5. CDR 检验结果明细数据 (约15000条)
-- =============================================
INSERT INTO cdr_lab_result (report_id, item_code, item_name, result_value, result_unit, reference_range, abnormal_flag, result_indicator, created_at)
SELECT 
    lr.id,
    item.item_code,
    item.item_name,
    CASE 
        WHEN item.data_type = 'numeric' THEN (item.min_val + RANDOM() * (item.max_val - item.min_val))::TEXT
        ELSE item.item_name
    END,
    item.unit,
    item.reference_range,
    CASE WHEN RANDOM() > 0.75 THEN (ARRAY['H', 'L', 'HH', 'LL'])[FLOOR(RANDOM() * 4)] ELSE 'N' END,
    CASE 
        WHEN RANDOM() > 0.75 THEN (ARRAY['↑', '↓', '↑↑', '↓↓'])[FLOOR(RANDOM() * 4)] 
        ELSE '' 
    END,
    lr.created_at
FROM cdr_lab_report lr
CROSS JOIN (
    SELECT * FROM (VALUES
        ('GLU', '空腹血糖', 'mmol/L', '3.9-6.1', 3.0, 15.0, 'numeric'),
        ('HBA1C', '糖化血红蛋白', '%', '4.0-6.0', 3.0, 12.0, 'numeric'),
        ('TC', '总胆固醇', 'mmol/L', '3.0-5.7', 2.0, 10.0, 'numeric'),
        ('TG', '甘油三酯', 'mmol/L', '0.5-1.7', 0.3, 5.0, 'numeric'),
        ('HDL-C', '高密度脂蛋白', 'mmol/L', '1.0-1.9', 0.5, 3.0, 'numeric'),
        ('LDL-C', '低密度脂蛋白', 'mmol/L', '0-3.4', 0.5, 6.0, 'numeric'),
        ('ALT', '谷丙转氨酶', 'U/L', '0-40', 5, 200, 'numeric'),
        ('AST', '谷草转氨酶', 'U/L', '0-40', 5, 200, 'numeric'),
        ('CREA', '肌酐', 'μmol/L', '44-133', 30, 500, 'numeric'),
        ('BUN', '尿素氮', 'mmol/L', '2.9-8.2', 1.0, 20.0, 'numeric'),
        ('K', '血钾', 'mmol/L', '3.5-5.5', 2.5, 7.0, 'numeric'),
        ('NA', '血钠', 'mmol/L', '135-145', 120, 160, 'numeric'),
        ('WBC', '白细胞', '×10⁹/L', '4-10', 2, 20, 'numeric'),
        ('RBC', '红细胞', '×10¹²/L', '4-5.5', 2, 8, 'numeric'),
        ('HGB', '血红蛋白', 'g/L', '120-160', 60, 200, 'numeric'),
        ('PLT', '血小板', '×10⁹/L', '100-300', 50, 500, 'numeric'),
        ('UA', '尿酸', 'μmol/L', '150-420', 100, 800, 'numeric'),
        ('TSH', '促甲状腺激素', 'mIU/L', '0.3-5.0', 0.1, 20.0, 'numeric'),
        ('FT3', '游离三碘甲状腺原氨酸', 'pmol/L', '3.5-6.5', 1.0, 15.0, 'numeric'),
        ('FT4', '游离甲状腺素', 'pmol/L', '10.0-22.0', 5.0, 50.0, 'numeric')
    ) AS t(item_code, item_name, unit, reference_range, min_val, max_val, data_type)
    WHERE RANDOM() > 0.3
) AS item
LIMIT 15000;

-- =============================================
-- 6. CDR 处方数据 (约2000条)
-- =============================================
INSERT INTO cdr_prescription (empi, prescription_id, prescription_no, prescription_date, dept_code, dept_name, doctor_id, doctor_name, total_amount, status, created_at)
SELECT 
    p.empi_id,
    'RX' || LPAD(ROW_NUMBER() OVER ()::TEXT, 8, '0'),
    'PRE' || LPAD(ROW_NUMBER() OVER ()::TEXT, 10, '0'),
    CURRENT_TIMESTAMP - (RANDOM() * 365 * INTERVAL '1 day'),
    dd.dept_code,
    dd.dept_name,
    ds.staff_code,
    ds.staff_name,
    ROUND((RANDOM() * 500 + 50)::NUMERIC, 2),
    'dispensed',
    CURRENT_TIMESTAMP - (RANDOM() * 365 * INTERVAL '1 day')
FROM patients p
JOIN dict_department dd ON dd.id = FLOOR(RANDOM() * 20 + 1)
JOIN dict_staff ds ON ds.id = FLOOR(RANDOM() * 100 + 1)
WHERE p.id <= 600 AND RANDOM() > 0.3
LIMIT 2000;

-- =============================================
-- 7. CDR 处方明细数据 (约6000条)
-- =============================================
INSERT INTO cdr_prescription_item (prescription_id, drug_code, drug_name, specification, dosage, unit, frequency, usage_method, days, quantity, price, amount, created_at)
SELECT 
    cp.id,
    drug.drug_code,
    drug.drug_name,
    drug.spec,
    drug.dosage,
    drug.unit,
    drug.frequency,
    drug.usage_method,
    drug.days,
    drug.days * drug.dosage,
    drug.price,
    drug.days * drug.dosage * drug.price,
    cp.created_at
FROM cdr_prescription cp
CROSS JOIN (
    SELECT * FROM (VALUES
        ('D001', '氨氯地平片', '5mg*28片', 1, '片', 'qd', '口服', 28, 2.5),
        ('D002', '缬沙坦胶囊', '80mg*7粒', 1, '粒', 'qd', '口服', 28, 3.8),
        ('D003', '二甲双胍片', '0.5g*60片', 1, '片', 'bid', '口服', 30, 0.3),
        ('D004', '格列美脲片', '2mg*30片', 1, '片', 'qd', '口服', 30, 1.2),
        ('D005', '阿托伐他汀钙片', '20mg*7片', 1, '片', 'qn', '口服', 28, 5.5),
        ('D006', '阿司匹林肠溶片', '100mg*30片', 1, '片', 'qd', '口服', 30, 0.5),
        ('D007', '氯吡格雷片', '75mg*7片', 1, '片', 'qd', '口服', 28, 8.0),
        ('D008', '美托洛尔缓释片', '47.5mg*7片', 1, '片', 'qd', '口服', 28, 4.2),
        ('D009', '硝苯地平控释片', '30mg*7片', 1, '片', 'qd', '口服', 28, 3.0),
        ('D010', '厄贝沙坦氢氯噻嗪片', '150mg*7片', 1, '片', 'qd', '口服', 28, 4.5),
        ('D011', '胰岛素注射液', '400IU*1支', 0.3, 'IU', 'bid', '皮下', 14, 45.0),
        ('D012', '左甲状腺素钠片', '50μg*100片', 1, '片', 'qd', '口服', 30, 2.0),
        ('D013', '奥美拉唑肠溶胶囊', '20mg*14粒', 1, '粒', 'qd', '口服', 14, 1.5),
        ('D014', '阿卡波糖片', '50mg*30片', 1, '片', 'tid', '口服', 30, 2.8),
        ('D015', '吡格列酮片', '15mg*30片', 1, '片', 'qd', '口服', 30, 3.5)
    ) AS t(drug_code, drug_name, spec, dosage, unit, frequency, usage_method, days, price)
    WHERE RANDOM() > 0.5
    LIMIT FLOOR(RANDOM() * 3 + 1)
) AS drug
LIMIT 6000;

-- =============================================
-- 8. CDR 检查申请单数据 (约800条)
-- =============================================
INSERT INTO cdr_exam_order (empi, order_id, order_no, order_date, exam_type, exam_part, dept_code, doctor_name, status, created_at)
SELECT 
    p.empi_id,
    'EO' || LPAD(ROW_NUMBER() OVER ()::TEXT, 8, '0'),
    'EXAM' || LPAD(ROW_NUMBER() OVER ()::TEXT, 10, '0'),
    CURRENT_TIMESTAMP - (RANDOM() * 365 * INTERVAL '1 day'),
    (ARRAY['CT', 'MRI', 'X光', '超声', '心电图', '内镜', '骨密度', '肺功能'])[FLOOR(RANDOM() * 8)],
    (ARRAY['头部', '胸部', '腹部', '心脏', '脊柱', '关节', '甲状腺', '肝胆'])[FLOOR(RANDOM() * 8)],
    (SELECT dept_code FROM dict_department LIMIT 1 OFFSET FLOOR(RANDOM() * 20)),
    (SELECT staff_name FROM dict_staff LIMIT 1 OFFSET FLOOR(RANDOM() * 100)),
    'completed',
    CURRENT_TIMESTAMP - (RANDOM() * 365 * INTERVAL '1 day')
FROM patients p
WHERE p.id <= 500 AND RANDOM() > 0.5
LIMIT 800;

-- =============================================
-- 9. CDR 检查报告数据 (约800条)
-- =============================================
INSERT INTO cdr_exam_report (empi, order_id, order_no, exam_date, exam_type, exam_part, report_id, report_no, report_date, report_status, report_text, conclusion, reporter_id, reporter_name, reviewer_id, reviewer_name, created_at)
SELECT 
    eo.empi,
    eo.order_id,
    eo.order_no,
    eo.order_date,
    eo.exam_type,
    eo.exam_part,
    'ER' || LPAD(ROW_NUMBER() OVER ()::TEXT, 8, '0'),
    'RPT' || LPAD(ROW_NUMBER() OVER ()::TEXT, 10, '0'),
    eo.order_date + INTERVAL '24 hours',
    'final',
    CASE eo.exam_type
        WHEN 'CT' THEN 'CT扫描检查，层厚5mm，图像清晰，未见明显伪影。'
        WHEN 'MRI' THEN 'MRI扫描检查，T1WI、T2WI及增强扫描，图像质量良好。'
        WHEN '超声' THEN '超声检查，探头频率3.5MHz，图像清晰。'
        WHEN '心电图' THEN '心电图检查，标准12导联，波形清晰。'
        ELSE '检查图像清晰，质量良好。'
    END,
    (ARRAY['未见明显异常', '轻度异常，建议随访', '异常，建议进一步检查', '较前次检查无明显变化', '较前次检查有所改善'])[FLOOR(RANDOM() * 5)],
    (SELECT staff_code FROM dict_staff LIMIT 1 OFFSET FLOOR(RANDOM() * 100)),
    (SELECT staff_name FROM dict_staff LIMIT 1 OFFSET FLOOR(RANDOM() * 100)),
    (SELECT staff_code FROM dict_staff LIMIT 1 OFFSET FLOOR(RANDOM() * 100)),
    (SELECT staff_name FROM dict_staff LIMIT 1 OFFSET FLOOR(RANDOM() * 100)),
    eo.created_at
FROM cdr_exam_order eo
LIMIT 800;

-- =============================================
-- 10. CDR 住院记录数据 (约300条)
-- =============================================
INSERT INTO cdr_inpatient_visit (empi, visit_id, admission_date, discharge_date, dept_code, dept_name, ward_name, bed_no, admission_diagnosis, discharge_diagnosis, discharge_type, total_cost, attending_doctor, created_at)
SELECT 
    p.empi_id,
    'IN' || LPAD(ROW_NUMBER() OVER ()::TEXT, 8, '0'),
    CURRENT_DATE - (RANDOM() * 365 * INTERVAL '1 day'),
    CURRENT_DATE - (RANDOM() * 360 * INTERVAL '1 day'),
    dd.dept_code,
    dd.dept_name,
    (ARRAY['一病区', '二病区', '三病区', 'ICU', 'CCU'])[FLOOR(RANDOM() * 5)],
    (FLOOR(RANDOM() * 50) + 1)::TEXT || '床',
    (SELECT name FROM disease_types ORDER BY RANDOM() LIMIT 1),
    (SELECT name FROM disease_types ORDER BY RANDOM() LIMIT 1),
    (ARRAY['cured', 'improved', 'unchanged', 'transfer', 'auto'])[FLOOR(RANDOM() * 5)],
    ROUND((RANDOM() * 50000 + 5000)::NUMERIC, 2),
    (SELECT staff_name FROM dict_staff ORDER BY RANDOM() LIMIT 1),
    CURRENT_TIMESTAMP - (RANDOM() * 365 * INTERVAL '1 day')
FROM patients p
JOIN dict_department dd ON dd.id = FLOOR(RANDOM() * 20 + 1)
WHERE p.id <= 300 AND RANDOM() > 0.6
LIMIT 300;

-- =============================================
-- 11. CDR 门诊就诊记录数据 (约2000条)
-- =============================================
INSERT INTO cdr_outpatient_visit (empi, visit_id, visit_date, dept_code, dept_name, doctor_name, chief_complaint, diagnosis, treatment_plan, total_cost, created_at)
SELECT 
    p.empi_id,
    'OUT' || LPAD(ROW_NUMBER() OVER ()::TEXT, 8, '0'),
    CURRENT_TIMESTAMP - (RANDOM() * 365 * INTERVAL '1 day'),
    dd.dept_code,
    dd.dept_name,
    ds.staff_name,
    (ARRAY['头晕3天', '胸闷1周', '血糖控制不佳', '血压偏高', '咳嗽咳痰1周', '腹痛2天', '腰痛半月', '乏力1月', '体检发现异常', '定期复查'])[FLOOR(RANDOM() * 10)],
    (SELECT name FROM disease_types ORDER BY RANDOM() LIMIT 1),
    (ARRAY['完善相关检查', '调整用药方案', '定期随访', '建议住院治疗', '专科就诊', '注意休息', '低盐低脂饮食', '规律服药', '适量运动', '戒烟限酒'])[FLOOR(RANDOM() * 10)],
    ROUND((RANDOM() * 1000 + 100)::NUMERIC, 2),
    CURRENT_TIMESTAMP - (RANDOM() * 365 * INTERVAL '1 day')
FROM patients p
JOIN dict_department dd ON dd.id = FLOOR(RANDOM() * 20 + 1)
JOIN dict_staff ds ON ds.id = FLOOR(RANDOM() * 100 + 1)
WHERE p.id <= 700 AND RANDOM() > 0.3
LIMIT 2000;

-- =============================================
-- 12. CDR 健康档案关联数据
-- =============================================
INSERT INTO cdr_health_profile_link (empi, health_profile_id, link_type, link_status, created_at)
SELECT 
    p.empi_id,
    p.id,
    'primary',
    'active',
    p.created_at
FROM patients p
WHERE p.id <= 1000;

-- =============================================
-- 统计信息
-- =============================================
SELECT 'CDR数据生成完成！' AS status;
SELECT 'CDR患者主索引' AS table_name, COUNT(*) AS count FROM cdr_patient_master
UNION ALL SELECT 'CDR诊断记录', COUNT(*) FROM cdr_diagnosis
UNION ALL SELECT 'CDR检验申请', COUNT(*) FROM cdr_lab_order
UNION ALL SELECT 'CDR检验报告', COUNT(*) FROM cdr_lab_report
UNION ALL SELECT 'CDR检验结果', COUNT(*) FROM cdr_lab_result
UNION ALL SELECT 'CDR处方', COUNT(*) FROM cdr_prescription
UNION ALL SELECT 'CDR处方明细', COUNT(*) FROM cdr_prescription_item
UNION ALL SELECT 'CDR检查申请', COUNT(*) FROM cdr_exam_order
UNION ALL SELECT 'CDR检查报告', COUNT(*) FROM cdr_exam_report
UNION ALL SELECT 'CDR住院记录', COUNT(*) FROM cdr_inpatient_visit
UNION ALL SELECT 'CDR门诊记录', COUNT(*) FROM cdr_outpatient_visit
UNION ALL SELECT 'CDR档案关联', COUNT(*) FROM cdr_health_profile_link;

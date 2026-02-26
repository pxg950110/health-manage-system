-- =============================================
-- 处方明细数据 (15000条) - cdr_prescription_item
-- =============================================

SET work_mem = '256MB';

INSERT INTO cdr_prescription_item (
    prescription_id, item_id, drug_name,
    specification, dosage, unit,
    frequency, usage_method, days,
    quantity, price, amount,
    patient_id,
    drug_code, generic_name, dosage_form, single_dose, dose_unit,
    usage, usage_instruction, frequency_code, daily_times, duration_days,
    quantity_unit, unit_price, drug_category,
    is_expensive, is_narcotic, is_psychotropic, is_antibiotic,
    atc_code,
    created_at, updated_at
)
SELECT
    rx.id,  -- 使用 bigint id
    'ITEM' || LPAD(ROW_NUMBER() OVER (ORDER BY rx.id, RANDOM())::TEXT, 8, '0'),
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
    ROUND((0.5 + RANDOM() * 5)::NUMERIC, 2),
    CASE FLOOR(RANDOM() * 4)
        WHEN 0 THEN '片'
        WHEN 1 THEN '粒'
        WHEN 2 THEN '袋'
        ELSE '支'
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
    FLOOR(RANDOM() * 14) + 1,
    ROUND((10 + RANDOM() * 100)::NUMERIC, 2),
    ROUND((5 + RANDOM() * 100)::NUMERIC, 2),
    ROUND((10 + RANDOM() * 100)::NUMERIC, 2),
    rx.patient_id,
    'DRUG' || LPAD((FLOOR(RANDOM() * 1000) + 1)::TEXT, 6, '0'),
    CASE FLOOR(RANDOM() * 50)
        WHEN 0 THEN 'Amoxicillin'
        WHEN 1 THEN 'Cefradine'
        WHEN 2 THEN 'Ibuprofen'
        WHEN 3 THEN 'Aspirin'
        WHEN 4 THEN 'Nifedipine'
        WHEN 5 THEN 'Metoprolol'
        WHEN 6 THEN 'Simvastatin'
        WHEN 7 THEN 'Metformin'
        WHEN 8 THEN 'Glipizide'
        WHEN 9 THEN 'Losartan'
        WHEN 10 THEN 'Irbesartan'
        WHEN 11 THEN 'Omeprazole'
        WHEN 12 THEN 'Lansoprazole'
        WHEN 13 THEN 'Rabeprazole'
        WHEN 14 THEN 'Domperidone'
        WHEN 15 THEN 'Mosapride'
        WHEN 16 THEN 'Montmorillonite'
        WHEN 17 THEN 'Live Combined Bifidobacterium'
        WHEN 18 THEN 'Bifid Triple Viable'
        WHEN 19 THEN 'Compound Licorice'
        WHEN 20 THEN 'Zhike Tangjiang'
        WHEN 21 THEN 'Chuanbei Pipa Gao'
        WHEN 22 THEN 'Paracetamol'
        WHEN 23 THEN 'Lianhua Qingwen'
        WHEN 24 THEN 'Banlangen'
        WHEN 25 THEN 'Ganmaoling'
        WHEN 26 THEN 'Vitamin C'
        WHEN 27 THEN 'Compound Glycyrrhiza'
        WHEN 28 THEN 'Hydrochlorothiazide'
        WHEN 29 THEN 'Furosemide'
        WHEN 30 THEN 'Spironolactone'
        WHEN 31 THEN 'Amlodipine'
        WHEN 32 THEN 'Felodipine'
        WHEN 33 THEN 'Rosuvastatin'
        WHEN 34 THEN 'Atorvastatin'
        WHEN 35 THEN 'Pitavastatin'
        WHEN 36 THEN 'Glimepiride'
        WHEN 37 THEN 'Repaglinide'
        WHEN 38 THEN 'Nateglinide'
        WHEN 39 THEN 'Sitagliptin'
        WHEN 40 THEN 'Liraglutide'
        WHEN 41 THEN 'Exenatide'
        WHEN 42 THEN 'Insulin Glargine'
        WHEN 43 THEN 'Insulin Aspart'
        WHEN 44 THEN 'Insulin Detemir'
        WHEN 45 THEN 'Insulin Lispro'
        WHEN 46 THEN 'Neutral Protamine Hagedorn'
        WHEN 47 THEN 'Cefixime'
        WHEN 48 THEN 'Cefuroxime'
        WHEN 49 THEN 'Levofloxacin'
        ELSE 'Amoxicillin Clavulanate'
    END,
    CASE FLOOR(RANDOM() * 5)
        WHEN 0 THEN '片剂'
        WHEN 1 THEN '胶囊'
        WHEN 2 THEN '颗粒'
        WHEN 3 THEN '注射液'
        ELSE '口服液'
    END,
    CASE FLOOR(RANDOM() * 10)
        WHEN 0 THEN '1片'
        WHEN 1 THEN '2片'
        WHEN 2 THEN '1粒'
        WHEN 3 THEN '2粒'
        WHEN 4 THEN '1袋'
        WHEN 5 THEN '5ml'
        WHEN 6 THEN '10ml'
        WHEN 7 THEN '0.5g'
        WHEN 8 THEN '0.25g'
        ELSE '1支'
    END,
    CASE FLOOR(RANDOM() * 4)
        WHEN 0 THEN 'mg'
        WHEN 1 THEN 'g'
        WHEN 2 THEN 'ml'
        ELSE '片'
    END,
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
    CASE FLOOR(RANDOM() * 10)
        WHEN 0 THEN 'BID'
        WHEN 1 THEN 'TID'
        WHEN 2 THEN 'QD'
        WHEN 3 THEN 'QN'
        WHEN 4 THEN 'PRN'
        WHEN 5 THEN 'STAT'
        WHEN 6 THEN 'AC'
        WHEN 7 THEN 'PC'
        WHEN 8 THEN 'HS'
        ELSE 'OD'
    END,
    CASE FLOOR(RANDOM() * 4)
        WHEN 0 THEN 1
        WHEN 1 THEN 2
        WHEN 2 THEN 3
        ELSE 4
    END,
    FLOOR(RANDOM() * 14) + 1,
    CASE FLOOR(RANDOM() * 4)
        WHEN 0 THEN '盒'
        WHEN 1 THEN '板'
        WHEN 2 THEN '袋'
        ELSE '支'
    END,
    ROUND((5 + RANDOM() * 100)::NUMERIC, 4),
    CASE FLOOR(RANDOM() * 5)
        WHEN 0 THEN '抗生素'
        WHEN 1 THEN '心血管'
        WHEN 2 THEN '消化系统'
        WHEN 3 THEN '内分泌'
        ELSE '解热镇痛'
    END,
    CASE WHEN RANDOM() > 0.9 THEN true ELSE false END,
    CASE WHEN RANDOM() > 0.95 THEN true ELSE false END,
    CASE WHEN RANDOM() > 0.95 THEN true ELSE false END,
    CASE WHEN RANDOM() > 0.7 THEN true ELSE false END,
    CASE FLOOR(RANDOM() * 10)
        WHEN 0 THEN 'J01CA01'
        WHEN 1 THEN 'J01DB01'
        WHEN 2 THEN 'M01AE01'
        WHEN 3 THEN 'N02BA01'
        WHEN 4 THEN 'C08CA05'
        WHEN 5 THEN 'C07AB02'
        WHEN 6 THEN 'C10AA01'
        WHEN 7 THEN 'A10BA02'
        WHEN 8 THEN 'A10BB09'
        WHEN 9 THEN 'C09CA01'
        ELSE 'A10BJ02'
    END,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM cdr_prescription rx
CROSS JOIN generate_series(1, CAST(FLOOR(RANDOM() * 3) + 1 AS INTEGER)) AS g
LIMIT 15000;

SELECT 'cdr_prescription_item inserted:', COUNT(*) FROM cdr_prescription_item;

-- 统计
SELECT
    'cdr_prescription' AS table_name, COUNT(*) AS record_count FROM cdr_prescription
UNION ALL SELECT 'cdr_prescription_item', COUNT(*) FROM cdr_prescription_item;

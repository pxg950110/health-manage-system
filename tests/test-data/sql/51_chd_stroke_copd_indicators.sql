-- ============================================================================
-- 冠心病、脑卒中、COPD 专病指标定义
-- ============================================================================

-- =============================================
-- 冠心病(CHD)指标定义
-- =============================================

-- 基础指标
INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, created_at, updated_at)
SELECT 'ECG', '心电图', 'basic', id, 'string', '', '检查', '心电图检查结果', NOW(), NOW() FROM disease_definition WHERE disease_code = 'CHD'
ON CONFLICT (indicator_code) DO UPDATE SET description = EXCLUDED.description;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, created_at, updated_at)
SELECT 'TnI', '肌钙蛋白I', 'basic', id, 'numeric', 'ng/mL', '心肌酶谱', '肌钙蛋白I(cTnI)测量值', NOW(), NOW() FROM disease_definition WHERE disease_code = 'CHD'
ON CONFLICT (indicator_code) DO UPDATE SET description = EXCLUDED.description;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, created_at, updated_at)
SELECT 'TnT', '肌钙蛋白T', 'basic', id, 'numeric', 'ng/mL', '心肌酶谱', '肌钙蛋白T(cTnT)测量值', NOW(), NOW() FROM disease_definition WHERE disease_code = 'CHD'
ON CONFLICT (indicator_code) DO UPDATE SET description = EXCLUDED.description;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, created_at, updated_at)
SELECT 'CKMB', '肌酸激酶同工酶', 'basic', id, 'numeric', 'U/L', '心肌酶谱', '肌酸激酶同工酶(CK-MB)测量值', NOW(), NOW() FROM disease_definition WHERE disease_code = 'CHD'
ON CONFLICT (indicator_code) DO UPDATE SET description = EXCLUDED.description;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, created_at, updated_at)
SELECT 'TC', '总胆固醇', 'basic', id, 'numeric', 'mmol/L', '血脂', '总胆固醇(TC)测量值', NOW(), NOW() FROM disease_definition WHERE disease_code = 'CHD'
ON CONFLICT (indicator_code) DO UPDATE SET description = EXCLUDED.description;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, created_at, updated_at)
SELECT 'LDLC', '低密度脂蛋白胆固醇', 'basic', id, 'numeric', 'mmol/L', '血脂', '低密度脂蛋白胆固醇(LDL-C)测量值', NOW(), NOW() FROM disease_definition WHERE disease_code = 'CHD'
ON CONFLICT (indicator_code) DO UPDATE SET description = EXCLUDED.description;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, created_at, updated_at)
SELECT 'HDLC', '高密度脂蛋白胆固醇', 'basic', id, 'numeric', 'mmol/L', '血脂', '高密度脂蛋白胆固醇(HDL-C)测量值', NOW(), NOW() FROM disease_definition WHERE disease_code = 'CHD'
ON CONFLICT (indicator_code) DO UPDATE SET description = EXCLUDED.description;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, created_at, updated_at)
SELECT 'LVEF', '左室射血分数', 'basic', id, 'numeric', '%', '心脏超声', '左室射血分数(LVEF)', NOW(), NOW() FROM disease_definition WHERE disease_code = 'CHD'
ON CONFLICT (indicator_code) DO UPDATE SET description = EXCLUDED.description;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, created_at, updated_at)
SELECT 'NYHA', 'NYHA心功能分级', 'basic', id, 'string', '', '功能评估', '纽约心脏病协会心功能分级(I-IV级)', NOW(), NOW() FROM disease_definition WHERE disease_code = 'CHD'
ON CONFLICT (indicator_code) DO UPDATE SET description = EXCLUDED.description;

-- =============================================
-- 脑卒中(STROKE)指标定义
-- =============================================

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, created_at, updated_at)
SELECT 'NIHSS', 'NIHSS卒中量表', 'basic', id, 'numeric', '分', '功能评估', '美国国立卫生研究院卒中量表评分', NOW(), NOW() FROM disease_definition WHERE disease_code = 'STROKE'
ON CONFLICT (indicator_code) DO UPDATE SET description = EXCLUDED.description;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, created_at, updated_at)
SELECT 'GCS', '格拉斯哥昏迷量表', 'basic', id, 'numeric', '分', '功能评估', '格拉斯哥昏迷量表评分', NOW(), NOW() FROM disease_definition WHERE disease_code = 'STROKE'
ON CONFLICT (indicator_code) DO UPDATE SET description = EXCLUDED.description;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, created_at, updated_at)
SELECT 'MRS', '改良Rankin量表', 'basic', id, 'numeric', '分', '功能评估', '改良Rankin量表评分', NOW(), NOW() FROM disease_definition WHERE disease_code = 'STROKE'
ON CONFLICT (indicator_code) DO UPDATE SET description = EXCLUDED.description;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, created_at, updated_at)
SELECT 'CT_HEAD', '头颅CT', 'basic', id, 'string', '', '影像检查', '头颅CT检查结果', NOW(), NOW() FROM disease_definition WHERE disease_code = 'STROKE'
ON CONFLICT (indicator_code) DO UPDATE SET description = EXCLUDED.description;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, created_at, updated_at)
SELECT 'MRI_HEAD', '头颅MRI', 'basic', id, 'string', '', '影像检查', '头颅MRI检查结果', NOW(), NOW() FROM disease_definition WHERE disease_code = 'STROKE'
ON CONFLICT (indicator_code) DO UPDATE SET description = EXCLUDED.description;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, created_at, updated_at)
SELECT 'CTA', 'CT血管造影', 'basic', id, 'string', '', '影像检查', 'CTA检查结果', NOW(), NOW() FROM disease_definition WHERE disease_code = 'STROKE'
ON CONFLICT (indicator_code) DO UPDATE SET description = EXCLUDED.description;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, created_at, updated_at)
SELECT 'BP_STROKE', '血压(卒中)', 'basic', id, 'numeric', 'mmHg', '生命体征', '血压测量值', NOW(), NOW() FROM disease_definition WHERE disease_code = 'STROKE'
ON CONFLICT (indicator_code) DO UPDATE SET description = EXCLUDED.description;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, created_at, updated_at)
SELECT 'INR', '国际标准化比值', 'basic', id, 'numeric', '', '凝血功能', 'INR值，评估抗凝效果', NOW(), NOW() FROM disease_definition WHERE disease_code = 'STROKE'
ON CONFLICT (indicator_code) DO UPDATE SET description = EXCLUDED.description;

-- =============================================
-- COPD指标定义
-- =============================================

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, created_at, updated_at)
SELECT 'FEV1', '第一秒用力呼气容积', 'basic', id, 'numeric', 'L', '肺功能', '第一秒用力呼气容积(FEV1)', NOW(), NOW() FROM disease_definition WHERE disease_code = 'COPD'
ON CONFLICT (indicator_code) DO UPDATE SET description = EXCLUDED.description;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, created_at, updated_at)
SELECT 'FVC', '用力肺活量', 'basic', id, 'numeric', 'L', '肺功能', '用力肺活量(FVC)', NOW(), NOW() FROM disease_definition WHERE disease_code = 'COPD'
ON CONFLICT (indicator_code) DO UPDATE SET description = EXCLUDED.description;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, created_at, updated_at)
SELECT 'FEV1_FVC', 'FEV1/FVC比值', 'derived', id, 'numeric', '%', '肺功能', 'FEV1/FVC比值', NOW(), NOW() FROM disease_definition WHERE disease_code = 'COPD'
ON CONFLICT (indicator_code) DO UPDATE SET description = EXCLUDED.description;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, created_at, updated_at)
SELECT 'PH', '血pH值', 'basic', id, 'numeric', '', '血气分析', '动脉血pH值', NOW(), NOW() FROM disease_definition WHERE disease_code = 'COPD'
ON CONFLICT (indicator_code) DO UPDATE SET description = EXCLUDED.description;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, created_at, updated_at)
SELECT 'PaO2', '动脉血氧分压', 'basic', id, 'numeric', 'mmHg', '血气分析', '动脉血氧分压(PaO2)', NOW(), NOW() FROM disease_definition WHERE disease_code = 'COPD'
ON CONFLICT (indicator_code) DO UPDATE SET description = EXCLUDED.description;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, created_at, updated_at)
SELECT 'PaCO2', '动脉血二氧化碳分压', 'basic', id, 'numeric', 'mmHg', '血气分析', '动脉血二氧化碳分压(PaCO2)', NOW(), NOW() FROM disease_definition WHERE disease_code = 'COPD'
ON CONFLICT (indicator_code) DO UPDATE SET description = EXCLUDED.description;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, created_at, updated_at)
SELECT 'SpO2', '血氧饱和度', 'basic', id, 'numeric', '%', '血气分析', '血氧饱和度(SpO2)', NOW(), NOW() FROM disease_definition WHERE disease_code = 'COPD'
ON CONFLICT (indicator_code) DO UPDATE SET description = EXCLUDED.description;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, created_at, updated_at)
SELECT 'CAT_SCORE', 'CAT评分', 'basic', id, 'numeric', '分', '功能评估', 'COPD评估测试评分', NOW(), NOW() FROM disease_definition WHERE disease_code = 'COPD'
ON CONFLICT (indicator_code) DO UPDATE SET description = EXCLUDED.description;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, created_at, updated_at)
SELECT 'MMRC', 'mMRC呼吸困难量表', 'basic', id, 'numeric', '分', '功能评估', '改良医学研究委员会呼吸困难量表', NOW(), NOW() FROM disease_definition WHERE disease_code = 'COPD'
ON CONFLICT (indicator_code) DO UPDATE SET description = EXCLUDED.description;

-- =============================================
-- 显示结果
-- =============================================

SELECT d.disease_name AS "专病", COUNT(i.id) AS "指标数量"
FROM disease_definition d
LEFT JOIN indicator_definition i ON i.disease_id = d.id
GROUP BY d.disease_name
ORDER BY d.disease_name;

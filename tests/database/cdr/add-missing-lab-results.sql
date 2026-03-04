-- 为缺失结果的检验报告生成检验结果
INSERT INTO cdr_lab_result (report_id, item_code, item_name, result_value, result_unit, reference_range, abnormal_flag, result_indicator, created_at)
SELECT
    lr.id AS report_id,
    item.item_code,
    item.item_name,
    ROUND((item.min_val + RANDOM() * (item.max_val - item.min_val))::NUMERIC, 2)::TEXT AS result_value,
    item.unit,
    item.reference_range,
    CASE WHEN RANDOM() > 0.75 THEN (ARRAY['H', 'L', 'HH', 'LL'])[FLOOR(RANDOM() * 4)] ELSE 'N' END AS abnormal_flag,
    CASE WHEN RANDOM() > 0.75 THEN (ARRAY['↑', '↓', '↑↑', '↓↓'])[FLOOR(RANDOM() * 4)] ELSE '' END AS result_indicator,
    lr.created_at
FROM cdr_lab_report lr
CROSS JOIN (
    VALUES
    ('WBC', '白细胞', '10^9/L', '3.5-9.5', 2.0, 20.0),
    ('RBC', '红细胞', '10^12/L', '4.0-5.5', 2.5, 7.0),
    ('HGB', '血红蛋白', 'g/L', '120-160', 60, 200),
    ('PLT', '血小板', '10^9/L', '100-300', 50, 500),
    ('GLU', '空腹血糖', 'mmol/L', '3.9-6.1', 2.0, 15.0),
    ('ALT', '谷丙转氨酶', 'U/L', '0-40', 5, 200)
) AS item(item_code, item_name, unit, reference_range, min_val, max_val)
WHERE NOT EXISTS (
    SELECT 1 FROM cdr_lab_result lres WHERE lres.report_id = lr.id
)
AND RANDOM() > 0.3
LIMIT 10000;

SELECT '新增检验结果: ' || COUNT(*) || ' 条' AS result FROM cdr_lab_result;

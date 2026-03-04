-- 更新处方金额
UPDATE cdr_prescription p
SET total_amount = (
    SELECT COALESCE(SUM(pi.amount), 0)
    FROM cdr_prescription_item pi
    WHERE pi.prescription_id = p.id
)
WHERE EXISTS (
    SELECT 1 FROM cdr_prescription_item pi WHERE pi.prescription_id = p.id
);

SELECT '处方金额已更新: ' || COUNT(*) || ' 条' AS result FROM cdr_prescription WHERE total_amount > 0;

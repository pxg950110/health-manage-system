INSERT INTO dict_tag (tag_code, tag_name, category_id, color, description, is_system, is_active, created_at)
VALUES
('TAG001', '高风险', 13, '#ff0000', '高风险患者', true, true, CURRENT_TIMESTAMP),
('TAG002', '中风险', 13, '#ff9900', '中风险患者', true, true, CURRENT_TIMESTAMP),
('TAG003', '低风险', 13, '#00ff00', '低风险患者', true, true, CURRENT_TIMESTAMP),
('TAG004', '糖尿病', 14, '#0066ff', '糖尿病患者', true, true, CURRENT_TIMESTAMP),
('TAG005', '高血压', 14, '#6600ff', '高血压患者', true, true, CURRENT_TIMESTAMP),
('TAG006', '冠心病', 14, '#ff00ff', '冠心病患者', true, true, CURRENT_TIMESTAMP);

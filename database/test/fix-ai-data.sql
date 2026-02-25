-- 修复AI分析数据
INSERT INTO ai_analyses (user_id, analysis_type, input_data, result, confidence_score, model_used, recommendations)
SELECT 
    u.id,
    analysis_type,
    jsonb_build_object('patientInfo', jsonb_build_object('age', FLOOR(30 + RANDOM() * 50))),
    jsonb_build_object('riskLevel', risk_level, 'score', FLOOR(RANDOM() * 100)),
    ROUND((0.5 + RANDOM() * 0.5)::NUMERIC, 4),
    'glm-4',
    jsonb_build_array('建议定期复查', '建议加强运动')
FROM users u
CROSS JOIN (VALUES ('风险评估'), ('用药建议'), ('生活方式'), ('随访提醒')) AS t(analysis_type)
CROSS JOIN (VALUES ('low'), ('medium'), ('high')) AS r(risk_level)
LIMIT 50;

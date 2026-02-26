-- AI使用日志表
CREATE TABLE IF NOT EXISTS ai_usage_log (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT,
    session_id VARCHAR(100),
    request_type VARCHAR(50),
    request_content TEXT,
    response_content TEXT,
    model_used VARCHAR(50),
    tokens_used INTEGER,
    cost DECIMAL(10,6),
    status VARCHAR(20),
    error_message TEXT,
    duration_ms BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE ai_usage_log IS 'AI服务使用日志表';
COMMENT ON COLUMN ai_usage_log.request_type IS '请求类型: parse_search, chat, analysis等';
COMMENT ON COLUMN ai_usage_log.status IS '状态: success, failed, timeout';

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_ai_usage_log_user_id ON ai_usage_log(user_id);
CREATE INDEX IF NOT EXISTS idx_ai_usage_log_session_id ON ai_usage_log(session_id);
CREATE INDEX IF NOT EXISTS idx_ai_usage_log_created_at ON ai_usage_log(created_at);
CREATE INDEX IF NOT EXISTS idx_ai_usage_log_request_type ON ai_usage_log(request_type);

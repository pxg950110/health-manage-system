-- =============================================
-- AI Health Consultation Tables
-- =============================================

-- Consultation Conversations Table
CREATE TABLE IF NOT EXISTS health_consultation_conversations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    session_id VARCHAR(255) NOT NULL,
    title VARCHAR(255),
    status VARCHAR(50) NOT NULL DEFAULT 'active',
    main_topic VARCHAR(100),
    health_record_id BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    closed_at TIMESTAMP NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_session_id (session_id),
    INDEX idx_status (status),
    INDEX idx_updated_at (updated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI Health Consultation Conversations';

-- Consultation Messages Table
CREATE TABLE IF NOT EXISTS health_consultation_messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    conversation_id BIGINT NOT NULL,
    sender VARCHAR(50) NOT NULL COMMENT 'user, ai, system',
    content TEXT NOT NULL,
    message_type VARCHAR(50) NOT NULL DEFAULT 'text' COMMENT 'text, image, file',
    context_data JSON COMMENT 'Health data context',
    ai_model VARCHAR(100),
    tokens_used INT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    has_feedback BOOLEAN DEFAULT FALSE,
    feedback_rating INT COMMENT '1-5 rating',
    feedback_comment TEXT,
    INDEX idx_conversation_id (conversation_id),
    INDEX idx_created_at (created_at),
    FOREIGN KEY (conversation_id) REFERENCES health_consultation_conversations(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Consultation Messages';

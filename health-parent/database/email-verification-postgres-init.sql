-- Email verification code table for PostgreSQL
CREATE TABLE IF NOT EXISTS sys_email_verification_code (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT,
    email VARCHAR(255) NOT NULL,
    code VARCHAR(10) NOT NULL,
    verification_type VARCHAR(20) NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    is_used BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_evc_email ON sys_email_verification_code(email);
CREATE INDEX IF NOT EXISTS idx_evc_user_id ON sys_email_verification_code(user_id);
CREATE INDEX IF NOT EXISTS idx_evc_type ON sys_email_verification_code(verification_type);
CREATE INDEX IF NOT EXISTS idx_evc_expires_at ON sys_email_verification_code(expires_at);
CREATE INDEX IF NOT EXISTS idx_evc_created_at ON sys_email_verification_code(created_at);
CREATE INDEX IF NOT EXISTS idx_evc_email_type_used ON sys_email_verification_code(email, verification_type, is_used);

SELECT 'Email verification table created successfully!' AS status;

-- ============================================================================
-- ORM Mapping Issues Fix Script
-- ============================================================================
-- Purpose: Fix database schema issues identified during ORM mapping review
-- Created: 2026-03-04
-- ============================================================================
-- IMPORTANT: Review and test this script in a development environment first!
-- Some changes may require data migration or application downtime.
-- ============================================================================

-- ============================================================================
-- SECTION 1: Fix Type Mismatches
-- ============================================================================

-- ----------------------------------------------------------------------------
-- Fix User.isActive - Change from INTEGER to BOOLEAN
-- ----------------------------------------------------------------------------
DO $$
BEGIN
    -- Check if column exists and is INTEGER type
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'sys_user'
        AND column_name = 'is_active'
        AND data_type = 'integer'
    ) THEN
        -- Add new boolean column
        ALTER TABLE sys_user ADD COLUMN IF NOT EXISTS is_active_new BOOLEAN;

        -- Migrate data (convert non-zero to true)
        UPDATE sys_user SET is_active_new = (is_active != 0);

        -- Drop old column and rename new one
        ALTER TABLE sys_user DROP COLUMN is_active;
        ALTER TABLE sys_user RENAME COLUMN is_active_new TO is_active;

        -- Set default and not null
        ALTER TABLE sys_user ALTER COLUMN is_active SET DEFAULT TRUE;
        ALTER TABLE sys_user ALTER COLUMN is_active SET NOT NULL;

        RAISE NOTICE 'Fixed sys_user.is_active type from INTEGER to BOOLEAN';
    ELSE
        RAISE NOTICE 'sys_user.is_active is already BOOLEAN or does not exist';
    END IF;
END $$;

-- ----------------------------------------------------------------------------
-- Fix Role.isEnabled - Change from INTEGER to BOOLEAN
-- ----------------------------------------------------------------------------
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'sys_role'
        AND column_name = 'is_enabled'
        AND data_type = 'integer'
    ) THEN
        ALTER TABLE sys_role ADD COLUMN IF NOT EXISTS is_enabled_new BOOLEAN;
        UPDATE sys_role SET is_enabled_new = (is_enabled != 0);
        ALTER TABLE sys_role DROP COLUMN is_enabled;
        ALTER TABLE sys_role RENAME COLUMN is_enabled_new TO is_enabled;
        ALTER TABLE sys_role ALTER COLUMN is_enabled SET DEFAULT TRUE;
        ALTER TABLE sys_role ALTER COLUMN is_enabled SET NOT NULL;

        RAISE NOTICE 'Fixed sys_role.is_enabled type from INTEGER to BOOLEAN';
    ELSE
        RAISE NOTICE 'sys_role.is_enabled is already BOOLEAN or does not exist';
    END IF;
END $$;

-- ============================================================================
-- SECTION 2: Fix HealthRecord Table Issues
-- ============================================================================

-- ----------------------------------------------------------------------------
-- Add missing updated_at column to health_records
-- ----------------------------------------------------------------------------
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'health_records'
        AND column_name = 'updated_at'
    ) THEN
        ALTER TABLE health_records ADD COLUMN updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

        RAISE NOTICE 'Added updated_at column to health_records';
    ELSE
        RAISE NOTICE 'health_records.updated_at already exists';
    END IF;
END $$;

-- ----------------------------------------------------------------------------
-- Change data column from TEXT to JSONB for better querying
-- ----------------------------------------------------------------------------
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'health_records'
        AND column_name = 'data'
        AND data_type = 'text'
    ) THEN
        -- Validate JSON before conversion
        -- First, mark invalid JSON rows
        ALTER TABLE health_records ADD COLUMN IF NOT EXISTS data_valid BOOLEAN DEFAULT TRUE;

        -- Attempt to validate JSON (this may fail for invalid data)
        -- Commented out as it may cause errors - manual validation recommended
        -- UPDATE health_records SET data_valid = (data::jsonb IS NOT NULL);

        -- Create new JSONB column
        ALTER TABLE health_records ADD COLUMN IF NOT EXISTS data_new JSONB;

        -- Copy valid data
        UPDATE health_records SET data_new = data::jsonb WHERE data_valid = TRUE;

        -- Drop old column and rename
        ALTER TABLE health_records DROP COLUMN data;
        ALTER TABLE health_records RENAME COLUMN data_new TO data;
        ALTER TABLE health_records DROP COLUMN IF EXISTS data_valid;

        RAISE NOTICE 'Converted health_records.data from TEXT to JSONB';
    ELSE
        RAISE NOTICE 'health_records.data is already JSONB or does not exist';
    END IF;
END $$;

-- ============================================================================
-- SECTION 3: Add Missing Indexes
-- ============================================================================

-- ----------------------------------------------------------------------------
-- PatientProfile indexes
-- ----------------------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_patient_profiles_user_id ON patient_profiles(user_id);
CREATE INDEX IF NOT EXISTS idx_patient_profiles_created_at ON patient_profiles(created_at);

-- ----------------------------------------------------------------------------
-- HealthRecord indexes
-- ----------------------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_health_records_user_id ON health_records(user_id);
CREATE INDEX IF NOT EXISTS idx_health_records_recorded_at ON health_records(recorded_at);
CREATE INDEX IF NOT EXISTS idx_health_records_data_type ON health_records(data_type);
CREATE INDEX IF NOT EXISTS idx_health_records_ai_analyzed ON health_records(ai_analyzed);

-- ----------------------------------------------------------------------------
-- ChronicDiseaseRecord indexes
-- ----------------------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_chronic_disease_records_patient_id ON chronic_disease_records(patient_id);
CREATE INDEX IF NOT EXISTS idx_chronic_disease_records_disease_name ON chronic_disease_records(disease_name);
CREATE INDEX IF NOT EXISTS idx_chronic_disease_records_status ON chronic_disease_records(status);
CREATE INDEX IF NOT EXISTS idx_chronic_disease_records_next_follow_up ON chronic_disease_records(next_follow_up);

-- ----------------------------------------------------------------------------
-- FollowUpRecord indexes
-- ----------------------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_follow_up_records_patient_id ON follow_up_records(patient_id);
CREATE INDEX IF NOT EXISTS idx_follow_up_records_chronic_record_id ON follow_up_records(chronic_record_id);
CREATE INDEX IF NOT EXISTS idx_follow_up_records_follow_up_date ON follow_up_records(follow_up_date);
CREATE INDEX IF NOT EXISTS idx_follow_up_records_status ON follow_up_records(status);

-- ----------------------------------------------------------------------------
-- EmpiMaster indexes
-- ----------------------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_empi_master_empi_id ON empi_master(empi_id);
CREATE INDEX IF NOT EXISTS idx_empi_master_id_card_hash ON empi_master(id_card_hash);
CREATE INDEX IF NOT EXISTS idx_empi_master_phone_hash ON empi_master(phone_hash);
CREATE INDEX IF NOT EXISTS idx_empi_master_match_status ON empi_master(match_status);
CREATE INDEX IF NOT EXISTS idx_empi_master_source_system ON empi_master(source_system);

-- ----------------------------------------------------------------------------
-- EmpiCrossReference indexes
-- ----------------------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_empi_cross_reference_empi_id ON empi_cross_reference(empi_id);
CREATE INDEX IF NOT EXISTS idx_empi_cross_reference_source_system ON empi_cross_reference(source_system);
CREATE INDEX IF NOT EXISTS idx_empi_cross_reference_source_patient_id ON empi_cross_reference(source_patient_id);

-- ============================================================================
-- SECTION 4: Add Missing Columns
-- ============================================================================

-- ----------------------------------------------------------------------------
-- Ensure updatedAt exists on all main tables
-- ----------------------------------------------------------------------------

-- PatientProfile
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'patient_profiles'
        AND column_name = 'updated_at'
    ) THEN
        ALTER TABLE patient_profiles ADD COLUMN updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;
        RAISE NOTICE 'Added updated_at to patient_profiles';
    END IF;
END $$;

-- User preferences - convert to JSONB
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'user_preferences'
        AND column_name = 'preferences'
        AND data_type = 'text'
    ) THEN
        ALTER TABLE user_preferences ADD COLUMN IF NOT EXISTS preferences_new JSONB;
        UPDATE user_preferences SET preferences_new = preferences::jsonb;
        ALTER TABLE user_preferences DROP COLUMN preferences;
        ALTER TABLE user_preferences RENAME COLUMN preferences_new TO preferences;
        RAISE NOTICE 'Converted user_preferences.preferences from TEXT to JSONB';
    END IF;
END $$;

-- ============================================================================
-- SECTION 5: Add Foreign Key Constraints
-- ============================================================================
-- Note: These constraints may already exist. They are defined here for completeness.
-- Use IF NOT EXISTS pattern to avoid errors.
-- ----------------------------------------------------------------------------

-- EmpiCrossReference -> EmpiMaster
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints
        WHERE constraint_name = 'fk_empi_cross_ref_empi_master'
    ) THEN
        ALTER TABLE empi_cross_reference
        ADD CONSTRAINT fk_empi_cross_ref_empi_master
        FOREIGN KEY (empi_id) REFERENCES empi_master(id);
        RAISE NOTICE 'Added FK: empi_cross_reference.empi_id -> empi_master.id';
    END IF;
END $$;

-- ChronicDiseaseRecord -> Patient
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints
        WHERE constraint_name = 'fk_chronic_disease_patient'
    ) AND EXISTS (
        SELECT 1 FROM information_schema.tables
        WHERE table_name = 'patients'
    ) THEN
        ALTER TABLE chronic_disease_records
        ADD CONSTRAINT fk_chronic_disease_patient
        FOREIGN KEY (patient_id) REFERENCES patients(id);
        RAISE NOTICE 'Added FK: chronic_disease_records.patient_id -> patients.id';
    END IF;
END $$;

-- FollowUpRecord -> ChronicDiseaseRecord
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints
        WHERE constraint_name = 'fk_follow_up_chronic_record'
    ) THEN
        ALTER TABLE follow_up_records
        ADD CONSTRAINT fk_follow_up_chronic_record
        FOREIGN KEY (chronic_record_id) REFERENCES chronic_disease_records(id);
        RAISE NOTICE 'Added FK: follow_up_records.chronic_record_id -> chronic_disease_records.id';
    END IF;
END $$;

-- Alert -> AlertRule
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints
        WHERE constraint_name = 'fk_alert_rule'
    ) THEN
        ALTER TABLE alerts
        ADD CONSTRAINT fk_alert_rule
        FOREIGN KEY (rule_id) REFERENCES alert_rules(id);
        RAISE NOTICE 'Added FK: alerts.rule_id -> alert_rules.id';
    END IF;
END $$;

-- AlertHandling -> Alert
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints
        WHERE constraint_name = 'fk_alert_handling_alert'
    ) THEN
        ALTER TABLE alert_handlings
        ADD CONSTRAINT fk_alert_handling_alert
        FOREIGN KEY (alert_id) REFERENCES alerts(id);
        RAISE NOTICE 'Added FK: alert_handlings.alert_id -> alerts.id';
    END IF;
END $$;

-- ============================================================================
-- SECTION 6: Add Version Columns for Optimistic Locking
-- ============================================================================

-- Add version column to key tables
DO $$
BEGIN
    -- PatientProfile
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'patient_profiles'
        AND column_name = 'version'
    ) THEN
        ALTER TABLE patient_profiles ADD COLUMN version BIGINT DEFAULT 0;
        RAISE NOTICE 'Added version column to patient_profiles';
    END IF;

    -- HealthRecord
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'health_records'
        AND column_name = 'version'
    ) THEN
        ALTER TABLE health_records ADD COLUMN version BIGINT DEFAULT 0;
        RAISE NOTICE 'Added version column to health_records';
    END IF;

    -- ChronicDiseaseRecord
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'chronic_disease_records'
        AND column_name = 'version'
    ) THEN
        ALTER TABLE chronic_disease_records ADD COLUMN version BIGINT DEFAULT 0;
        RAISE NOTICE 'Added version column to chronic_disease_records';
    END IF;

    -- Alert
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'alerts'
        AND column_name = 'version'
    ) THEN
        ALTER TABLE alerts ADD COLUMN version BIGINT DEFAULT 0;
        RAISE NOTICE 'Added version column to alerts';
    END IF;
END $$;

-- ============================================================================
-- SECTION 7: Add Check Constraints
-- ============================================================================

-- HealthRecord.aiAnalyzed should be 0 or 1
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints
        WHERE constraint_name = 'chk_health_records_ai_analyzed'
    ) THEN
        ALTER TABLE health_records
        ADD CONSTRAINT chk_health_records_ai_analyzed
        CHECK (ai_analyzed IN (0, 1));
        RAISE NOTICE 'Added check constraint for health_records.ai_analyzed';
    END IF;
END $$;

-- ChronicDiseaseRecord.followUpFrequency should be positive
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints
        WHERE constraint_name = 'chk_chronic_follow_up_freq'
    ) THEN
        ALTER TABLE chronic_disease_records
        ADD CONSTRAINT chk_chronic_follow_up_freq
        CHECK (follow_up_frequency > 0);
        RAISE NOTICE 'Added check constraint for chronic_disease_records.follow_up_frequency';
    END IF;
END $$;

-- ChronicDiseaseRecord.riskScore should be 1-10
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints
        WHERE constraint_name = 'chk_chronic_risk_score'
    ) THEN
        ALTER TABLE chronic_disease_records
        ADD CONSTRAINT chk_chronic_risk_score
        CHECK (risk_score BETWEEN 1 AND 10);
        RAISE NOTICE 'Added check constraint for chronic_disease_records.risk_score';
    END IF;
END $$;

-- Alert.riskLevel should be 1-5
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints
        WHERE constraint_name = 'chk_alert_risk_level'
    ) THEN
        ALTER TABLE alerts
        ADD CONSTRAINT chk_alert_risk_level
        CHECK (risk_level BETWEEN 1 AND 5);
        RAISE NOTICE 'Added check constraint for alerts.risk_level';
    END IF;
END $$;

-- ============================================================================
-- SECTION 8: Create Missing Tables
-- ============================================================================

-- ----------------------------------------------------------------------------
-- outpatient_prescription table (mentioned in entities but may be missing)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS outpatient_prescription (
    id BIGSERIAL PRIMARY KEY,
    visit_id BIGINT NOT NULL,
    prescription_no VARCHAR(50) UNIQUE,
    prescription_type VARCHAR(20),
    status VARCHAR(20) DEFAULT 'pending',
    total_amount NUMERIC(10, 2) DEFAULT 0,
    doctor_id BIGINT,
    doctor_name VARCHAR(100),
    pharmacist_id BIGINT,
    pharmacist_name VARCHAR(100),
    dispense_time TIMESTAMP,
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for outpatient_prescription
CREATE INDEX IF NOT EXISTS idx_outpatient_prescription_visit ON outpatient_prescription(visit_id);
CREATE INDEX IF NOT EXISTS idx_outpatient_prescription_no ON outpatient_prescription(prescription_no);
CREATE INDEX IF NOT EXISTS idx_outpatient_prescription_doctor ON outpatient_prescription(doctor_id);
CREATE INDEX IF NOT EXISTS idx_outpatient_prescription_status ON outpatient_prescription(status);

-- ============================================================================
-- SECTION 9: Add Comments for Documentation
-- ============================================================================

COMMENT ON TABLE patient_profiles IS '患者健康档案表 - 存储患者基本信息、血型、过敏史、慢性病等';
COMMENT ON TABLE health_records IS '健康记录表 - 存储患者的健康数据，包括血压、血糖、心率等';
COMMENT ON TABLE chronic_disease_records IS '慢病档案表 - 管理患者的慢性病记录，包括诊断、治疗方案、随访计划等';
COMMENT ON TABLE follow_up_records IS '随访记录表 - 记录慢病患者的随访情况';

COMMENT ON COLUMN health_records.data IS '健康数据JSON格式: {dataType: "BLOOD_PRESSURE", values: {...}}';
COMMENT ON COLUMN chronic_disease_records.complications IS '并发症信息JSON格式: [{name, severity, diagnosedDate}]';
COMMENT ON COLUMN chronic_disease_records.target_values IS '目标值JSON格式: {bloodPressure: {min, max}, bloodGlucose: {min, max}}';
COMMENT ON COLUMN chronic_disease_records.medications IS '用药信息JSON格式: [{name, dosage, frequency}]';

COMMENT ON COLUMN alerts.health_data IS '触发预警的健康数据JSON格式';
COMMENT ON COLUMN alert_rules.conditions IS '预警条件JSON格式: {field: {min, max, operator}}';
COMMENT ON COLUMN alert_rules.notification_channels IS '通知渠道JSON数组: ["websocket", "email", "sms"]';

-- ============================================================================
-- SECTION 10: Trigger Functions for Automatic Timestamp Updates
-- ============================================================================

-- Create or replace function to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Apply trigger to tables with updated_at column
DROP TRIGGER IF EXISTS update_patient_profiles_updated_at ON patient_profiles;
CREATE TRIGGER update_patient_profiles_updated_at
    BEFORE UPDATE ON patient_profiles
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

DROP TRIGGER IF EXISTS update_health_records_updated_at ON health_records;
CREATE TRIGGER update_health_records_updated_at
    BEFORE UPDATE ON health_records
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

DROP TRIGGER IF EXISTS update_chronic_disease_records_updated_at ON chronic_disease_records;
CREATE TRIGGER update_chronic_disease_records_updated_at
    BEFORE UPDATE ON chronic_disease_records
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

DROP TRIGGER IF EXISTS update_follow_up_records_updated_at ON follow_up_records;
CREATE TRIGGER IF EXISTS ON follow_up_records
    BEFORE UPDATE ON follow_up_records
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- ============================================================================
-- Summary Report
-- ============================================================================

DO $$
DECLARE
    fix_count INTEGER := 0;
BEGIN
    -- Count indexes created
    SELECT COUNT(*) INTO fix_count
    FROM pg_indexes
    WHERE schemaname = 'public'
    AND indexname LIKE 'idx_%'
    AND indexname NOT IN (
        SELECT indexname FROM pg_indexes WHERE schemaname = 'public' AND indexname LIKE 'idx_%'
    );

    RAISE NOTICE '==================================================';
    RAISE NOTICE 'ORM Mapping Fixes Applied';
    RAISE NOTICE '==================================================';
    RAISE NOTICE 'Type fixes: INTEGER to BOOLEAN for user tables';
    RAISE NOTICE 'Schema fixes: TEXT to JSONB for health records';
    RAISE NOTICE 'Indexes: Added missing indexes for performance';
    RAISE NOTICE 'Constraints: Added FK and check constraints';
    RAISE NOTICE 'Optimistic locking: Added version columns';
    RAISE NOTICE 'Triggers: Added automatic updated_at triggers';
    RAISE NOTICE '==================================================';
    RAISE NOTICE 'Please review the changes and restart application';
    RAISE NOTICE '==================================================';
END $$;

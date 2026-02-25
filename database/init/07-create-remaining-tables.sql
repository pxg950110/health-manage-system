-- ============================================================================
-- Create Remaining Tables Script
-- ============================================================================
-- This script creates tables that exist in JPA entities but are missing from
-- the PostgreSQL database.
--
-- Generated: 2025-02-25
-- ============================================================================

-- ----------------------------------------------------------------------------
-- Auth Service Tables
-- ----------------------------------------------------------------------------

-- sys_email_verification_code - EXISTS in DB (sys_email_verification_code)
-- refresh_tokens - EXISTS in DB (refresh_tokens)
-- users - EXISTS in DB (users)

-- ----------------------------------------------------------------------------
-- User Service Tables
-- ----------------------------------------------------------------------------

-- sys_department - EXISTS in DB (sys_department)
-- sys_permission - EXISTS in DB (sys_permission)
-- sys_role - EXISTS in DB (sys_role)
-- sys_role_permission - EXISTS in DB (sys_role_permission)
-- sys_staff - EXISTS in DB (sys_staff)
-- sys_user - EXISTS in DB (sys_user)
-- sys_user_role - EXISTS in DB (sys_user_role)
-- user_preferences - EXISTS in DB (user_preferences)

-- ----------------------------------------------------------------------------
-- Data Service Tables
-- ----------------------------------------------------------------------------

-- ai_analyses - EXISTS in DB (ai_analyses)
-- health_alert_preferences - EXISTS in DB (health_alert_preferences)
-- health_alert_rules - EXISTS in DB (health_alert_rules)
-- health_anomaly_alerts - EXISTS in DB (health_anomaly_alerts)
-- patient_profiles - EXISTS in DB (patient_profiles)
-- health_consultation_conversations - EXISTS in DB (health_consultation_conversations)
-- health_consultation_messages - EXISTS in DB (health_consultation_messages)
-- health_records - EXISTS in DB (health_records)
-- symptoms - EXISTS in DB (symptoms)
-- medications - EXISTS in DB (medications)
-- patient_diseases - EXISTS in DB (patient_diseases)
-- disease_complications - EXISTS in DB (disease_complications)
-- disease_lab_tests - EXISTS in DB (disease_lab_tests)
-- disease_medications - EXISTS in DB (disease_medications)
-- disease_types - EXISTS in DB (disease_types)
-- health_indicator_standards - EXISTS in DB (health_indicator_standards)
-- lab_alert_rule - EXISTS in DB (lab_alert_rule)
-- lab_tests - EXISTS in DB (lab_tests)
-- outpatient_visit - MISSING (table name singular vs plural)
-- outpatient_diagnosis - MISSING (table name singular vs plural)
-- outpatient_prescription - MISSING (table name singular vs plural)
-- health_exam - EXISTS in DB (health_exam)
-- health_exam_exam_result - EXISTS in DB (health_exam_exam_results)
-- health_exam_lab_result - EXISTS in DB (health_exam_lab_results)
-- inpatient_admission - EXISTS in DB (inpatient_admissions)
-- cdr_diagnosis - EXISTS in DB (cdr_diagnosis)
-- cdr_exam_order - EXISTS in DB (cdr_exam_order)
-- cdr_exam_report - EXISTS in DB (cdr_exam_report)
-- cdr_health_profile_link - EXISTS in DB (cdr_health_profile_link)
-- cdr_inpatient_visit - EXISTS in DB (cdr_inpatient_visit)
-- cdr_lab_order - EXISTS in DB (cdr_lab_order)
-- cdr_lab_report - EXISTS in DB (cdr_lab_report)
-- cdr_lab_result - EXISTS in DB (cdr_lab_result)
-- cdr_outpatient_visit - EXISTS in DB (cdr_outpatient_visit)
-- cdr_patient_master - EXISTS in DB (cdr_patient_master)
-- cdr_prescription - EXISTS in DB (cdr_prescription)
-- cdr_prescription_item - EXISTS in DB (cdr_prescription_item)
-- cdr_surgery_record - EXISTS in DB (cdr_surgery_record)
-- cdr_vital_sign - EXISTS in DB (cdr_vital_sign)

-- ============================================================================
-- Create Missing Tables
-- ============================================================================

-- ----------------------------------------------------------------------------
-- Table: outpatient_visit (health-data-service)
-- Note: Database has 'outpatient_visits' (plural) but entity uses 'outpatient_visit' (singular)
-- This table appears to be duplicated between services
-- The management-service also has outpatient_visits table
-- ----------------------------------------------------------------------------
-- SKIP: outpatient_visit already exists as outpatient_visits
-- The health-data-service entity may need to be updated to use outpatient_visits

-- ----------------------------------------------------------------------------
-- Table: outpatient_diagnosis (health-data-service)
-- Note: Database has 'outpatient_diagnoses' (plural) but entity uses 'outpatient_diagnosis' (singular)
-- This table appears to be duplicated between services
-- The management-service also has outpatient_diagnoses table
-- ----------------------------------------------------------------------------
-- SKIP: outpatient_diagnosis already exists as outpatient_diagnoses
-- The health-data-service entity may need to be updated to use outpatient_diagnoses

-- ----------------------------------------------------------------------------
-- Table: outpatient_prescription (health-data-service)
-- Note: This table is missing from the database
-- ----------------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS outpatient_prescription (
    id BIGSERIAL PRIMARY KEY,
    visit_id BIGINT NOT NULL,
    prescription_no VARCHAR(50) UNIQUE,
    prescription_type VARCHAR(20),
    status VARCHAR(20),
    total_amount NUMERIC(10, 2),
    doctor_id BIGINT,
    doctor_name VARCHAR(100),
    pharmacist_id BIGINT,
    pharmacist_name VARCHAR(100),
    dispense_time TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for outpatient_prescription
CREATE INDEX IF NOT EXISTS idx_outpatient_prescription_visit ON outpatient_prescription(visit_id);
CREATE INDEX IF NOT EXISTS idx_outpatient_prescription_no ON outpatient_prescription(prescription_no);
CREATE INDEX IF NOT EXISTS idx_outpatient_prescription_doctor ON outpatient_prescription(doctor_id);

-- ----------------------------------------------------------------------------
-- Table: ai_tag_model (health-management-service)
-- Note: Entity uses table name 'ai_tag_models' but database has 'ai_tag_models_new'
-- Also ai_tag_model table exists without the 's'
-- Need to verify which table name is correct
-- ----------------------------------------------------------------------------
-- The entity uses @Table(name = "ai_tag_models")
-- Database has: ai_tag_model and ai_tag_models_new
-- This may need investigation - skipping for now

-- ----------------------------------------------------------------------------
-- Table: health_exam (health-management-service)
-- Note: This table already exists as health_exam (shared with data-service)
-- Entities in both services use the same table name
-- ----------------------------------------------------------------------------
-- EXISTS - No action needed

-- ----------------------------------------------------------------------------
-- Table: health_exam_exam_result (health-management-service)
-- Note: This table already exists as health_exam_exam_results
-- Entity uses singular form
-- ----------------------------------------------------------------------------
-- EXISTS as plural form - May need entity update

-- ----------------------------------------------------------------------------
-- Table: health_exam_lab_result (health-management-service)
-- Note: This table already exists as health_exam_lab_results
-- Entity uses singular form
-- ----------------------------------------------------------------------------
-- EXISTS as plural form - May need entity update

-- ============================================================================
-- Summary of Missing/Problem Tables
-- ============================================================================
--
-- Tables that are DEFINITELY MISSING from database:
-- 1. outpatient_prescription - Created in this script
--
-- Tables with NAMING CONFLICTS (entity uses singular, DB has plural):
-- 1. outpatient_visit (entity) -> outpatient_visits (DB exists)
-- 2. outpatient_diagnosis (entity) -> outpatient_diagnoses (DB exists)
-- 3. health_exam_exam_result (entity) -> health_exam_exam_results (DB exists)
-- 4. health_exam_lab_result (entity) -> health_exam_lab_results (DB exists)
--
-- Tables with DUPLICATE/DIFFERENT names:
-- 1. ai_tag_models (entity) -> Database has: ai_tag_model, ai_tag_models_new
--
-- Tables that EXIST in both DB and entities (no action needed):
-- - All sys_* tables (user/auth services)
-- - All CDR tables (data service)
-- - All dict_* tables (management service)
-- - All questionnaire tables
-- - patients table
-- - Most health_* tables
--
-- ============================================================================
-- Recommendations
-- ============================================================================
--
-- 1. For naming conflicts (singular vs plural):
--    - Update entity @Table annotations to use the plural form
--    - OR rename database tables to match entity names (not recommended)
--
-- 2. For ai_tag_models:
--    - Investigate which table is the correct one
--    - Update entity to use the correct table name
--    - Clean up unused tables
--
-- 3. For patients table primary key:
--    - Entity uses patient_id as the column name (not id)
--    - Verify foreign key references use patient_id correctly
--
-- ============================================================================

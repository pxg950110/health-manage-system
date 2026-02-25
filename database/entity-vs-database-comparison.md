# JPA Entity vs Database Table Comparison Report

**Generated:** 2025-02-25
**Project:** Health Management System
**Database:** PostgreSQL (postgres-cdr)

---

## Summary

| Category | Count |
|----------|-------|
| Total Entity Tables | 96 |
| Total Database Tables | 94 |
| **Missing Tables** | 1 |
| **Naming Conflicts** | 4 |
| **Tables That Match** | 91 |

---

## 1. Missing Tables (Entity has but Database doesn't)

### 1.1 outpatient_prescription
- **Service:** health-data-service
- **Entity:** `OutpatientPrescription`
- **Table Name:** `outpatient_prescription`
- **Status:** **MISSING** - Created in `07-create-remaining-tables.sql`

---

## 2. Naming Conflicts (Entity uses singular, Database has plural)

### 2.1 outpatient_visit vs outpatient_visits
- **Service:** health-data-service
- **Entity:** `OutpatientVisit` -> `outpatient_visit`
- **Database:** `outpatient_visits` (exists)
- **Resolution:** Entity should use `outpatient_visits`

### 2.2 outpatient_diagnosis vs outpatient_diagnoses
- **Service:** health-data-service
- **Entity:** `OutpatientDiagnosis` -> `outpatient_diagnosis`
- **Database:** `outpatient_diagnoses` (exists)
- **Note:** There's also `outpatient_diagnosis` in DB (duplicate?)
- **Resolution:** Investigate duplicate tables, then use `outpatient_diagnoses`

### 2.3 health_exam_exam_result vs health_exam_exam_results
- **Service:** health-data-service & health-management-service
- **Entity:** `HealthExamExamResult` -> `health_exam_exam_result`
- **Database:** `health_exam_exam_results` (exists)
- **Resolution:** Entity should use `health_exam_exam_results`

### 2.4 health_exam_lab_result vs health_exam_lab_results
- **Service:** health-data-service & health-management-service
- **Entity:** `HealthExamLabResult` -> `health_exam_lab_result`
- **Database:** `health_exam_lab_results` (exists)
- **Resolution:** Entity should use `health_exam_lab_results`

---

## 3. Table Name Issues

### 3.1 ai_tag_models vs ai_tag_model vs ai_tag_models_new
- **Service:** health-management-service
- **Entity:** `AiTagModel` -> `ai_tag_models`
- **Database Has:**
  - `ai_tag_model` (singular)
  - `ai_tag_models_new` (with _new suffix)
- **Resolution:** Investigate which is correct. The entity expects `ai_tag_models` (plural) but neither exact match exists.

---

## 4. Patients Table Primary Key Issue

**IMPORTANT:** The `patients` table uses `patient_id` as the primary key, NOT `id`.

### Patient Entity (health-management-service)
```java
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;  // This maps to patient_id column

@Column(name = "patient_id")
private Long patientId;  // This is likely the actual PK column
```

**Entity-to-Database Mapping Issue:**
- Entity uses `@Id private Long id` which JPA maps to a column named `id`
- Database table has `patient_id` as the primary key column
- **Resolution Needed:** Either:
  1. Update entity: `@Id @Column(name = "patient_id") private Long patientId;`
  2. OR add database column `id` as primary key
  3. OR use `@Table(name = "patients")` with `@Id` annotation properly mapped

**All foreign key references to patients should use `patient_id`:**
- `patient_tags.patient_id`
- `chronic_disease_records.patient_id`
- `follow_up_records.patient_id`
- `outpatient_visits.patient_id`
- `inpatient_admissions.patient_id`
- `health_exam.patient_id`
- etc.

---

## 5. Complete Entity-to-Table Mapping by Service

### 5.1 Auth Service (health-auth-service)

| Entity | Table Name | DB Status |
|--------|------------|-----------|
| EmailVerificationCode | sys_email_verification_code | MATCH |
| RefreshToken | refresh_tokens | MATCH |
| User | users | MATCH |

### 5.2 User Service (health-user-service)

| Entity | Table Name | DB Status |
|--------|------------|-----------|
| Department | sys_department | MATCH |
| Permission | sys_permission | MATCH |
| Role | sys_role | MATCH |
| RolePermission | sys_role_permission | MATCH |
| Staff | sys_staff | MATCH |
| User | sys_user | MATCH |
| UserRole | sys_user_role | MATCH |
| UserPreference | user_preferences | MATCH |

### 5.3 Data Service (health-data-service)

| Entity | Table Name | DB Status |
|--------|------------|-----------|
| AIAnalysis | ai_analyses | MATCH |
| AlertPreference | health_alert_preferences | MATCH |
| AlertRule | health_alert_rules | MATCH |
| AnomalyAlert | health_anomaly_alerts | MATCH |
| PatientProfile | patient_profiles | MATCH |
| ConsultationConversation | health_consultation_conversations | MATCH |
| ConsultationMessage | health_consultation_messages | MATCH |
| HealthRecord | health_records | MATCH |
| Symptom | symptoms | MATCH |
| Medication | medications | MATCH |
| PatientDisease | patient_diseases | MATCH |
| DiseaseComplication | disease_complications | MATCH |
| DiseaseLabTest | disease_lab_tests | MATCH |
| DiseaseMedication | disease_medications | MATCH |
| DiseaseType | disease_types | MATCH |
| HealthIndicatorStandard | health_indicator_standards | MATCH |
| LabAlertRule | lab_alert_rule | MATCH |
| LabTest | lab_tests | MATCH |
| OutpatientVisit | outpatient_visit | CONFLICT (DB has outpatient_visits) |
| OutpatientDiagnosis | outpatient_diagnosis | CONFLICT (DB has outpatient_diagnoses) |
| OutpatientPrescription | outpatient_prescription | MISSING |
| HealthExam | health_exam | MATCH |
| HealthExamExamResult | health_exam_exam_result | CONFLICT (DB has health_exam_exam_results) |
| HealthExamLabResult | health_exam_lab_result | CONFLICT (DB has health_exam_lab_results) |
| InpatientAdmission | inpatient_admission | MATCH (as inpatient_admissions) |
| CdrDiagnosis | cdr_diagnosis | MATCH |
| CdrExamOrder | cdr_exam_order | MATCH |
| CdrExamReport | cdr_exam_report | MATCH |
| CdrHealthProfileLink | cdr_health_profile_link | MATCH |
| CdrInpatientVisit | cdr_inpatient_visit | MATCH |
| CdrLabOrder | cdr_lab_order | MATCH |
| CdrLabReport | cdr_lab_report | MATCH |
| CdrLabResult | cdr_lab_result | MATCH |
| CdrOutpatientVisit | cdr_outpatient_visit | MATCH |
| CdrPatientMaster | cdr_patient_master | MATCH |
| CdrPrescription | cdr_prescription | MATCH |
| CdrPrescriptionItem | cdr_prescription_item | MATCH |
| CdrSurgeryRecord | cdr_surgery_record | MATCH |
| CdrVitalSign | cdr_vital_sign | MATCH |

### 5.4 Management Service (health-management-service)

| Entity | Table Name | DB Status |
|--------|------------|-----------|
| Patient | patients | MATCH (PK: patient_id) |
| Tag | dict_tag | MATCH |
| PatientTag | patient_tags | MATCH |
| TagRule | tag_rules | MATCH |
| TagRuleCondition | tag_rule_conditions | MATCH |
| AiTagModel | ai_tag_models | ISSUE (DB has ai_tag_model, ai_tag_models_new) |
| AiTagTask | ai_tag_task | MATCH |
| AutoCreateLog | auto_create_logs | MATCH |
| ChronicDiseaseRecord | chronic_disease_records | MATCH |
| Department | departments | MATCH |
| DictDepartment | dict_department | MATCH |
| DictDiagnosisIcd10 | dict_diagnosis_icd10 | MATCH |
| DictDrug | dict_drug | MATCH |
| DictExamItem | dict_exam_items | MATCH |
| DictLabItem | dict_lab_items | MATCH |
| DictOperationIcd9 | dict_operation_icd9 | MATCH |
| DictStaff | dict_staff | MATCH |
| DictTagCategory | dict_tag_category | MATCH |
| DictTagValue | dict_tag_value | MATCH |
| DiseaseType | disease_types | MATCH |
| EmpiCrossReference | empi_cross_reference | MATCH |
| EmpiMaster | empi_master | MATCH |
| EmpiMatchRules | empi_match_rules | MATCH |
| EmpiMergeLog | empi_merge_log | MATCH |
| FollowUpRecord | follow_up_records | MATCH |
| HealthExam | health_exam | MATCH (shared with data-service) |
| HealthExamExamResult | health_exam_exam_result | CONFLICT (DB has health_exam_exam_results) |
| HealthExamLabResult | health_exam_lab_result | CONFLICT (DB has health_exam_lab_results) |
| HealthResult | health_results | MATCH |
| InpatientAdmission | inpatient_admissions | MATCH |
| OutpatientVisit | outpatient_visits | MATCH |
| OutpatientDiagnosis | outpatient_diagnoses | MATCH |
| Terminology | terminologies | MATCH |
| TerminologyCategory | terminology_categories | MATCH |

### 5.5 Questionnaire Service (health-questionnaire-service)

| Entity | Table Name | DB Status |
|--------|------------|-----------|
| QuestionnaireTemplate | questionnaire_templates | MATCH |
| QuestionnaireQuestion | questionnaire_questions | MATCH |
| UserQuestionnaire | user_questionnaires | MATCH |

---

## 6. Tables in Database Without Matching Entities

| Table Name | Likely Purpose |
|------------|----------------|
| code_domain | Terminology/Code system |
| code_set | Terminology/Code system |
| code_set_extend | Terminology/Code system |
| code_set_import_log | Terminology/Code system |
| code_system | Terminology/Code system |
| gender_codes | Reference data |
| patient_contacts | Patient contacts (may be unused) |
| patient_insurance | Patient insurance (may be unused) |
| cdr_visit_appointment | CDR appointments |
| cdr_visit_billing | CDR billing |
| departments | Department table (has matching entity) |
| encounters | FHIR-related (may be unused) |
| sys_department | System department table |

---

## 7. Recommendations

### 7.1 Immediate Actions

1. **Run the SQL script** `07-create-remaining-tables.sql` to create missing tables

2. **Fix entity table name conflicts** - Update the following entities to use plural table names:
   - `OutpatientVisit` -> use `outpatient_visits`
   - `OutpatientDiagnosis` -> use `outpatient_diagnoses`
   - `HealthExamExamResult` -> use `health_exam_exam_results`
   - `HealthExamLabResult` -> use `health_exam_lab_results`

3. **Fix ai_tag_models table name**:
   - Investigate which table is correct (`ai_tag_model` or `ai_tag_models_new`)
   - Update entity `AiTagModel` to use the correct table name
   - Consider renaming for consistency

4. **Fix patients table primary key mapping**:
   - Update `Patient` entity to properly map `patient_id` as primary key
   - Verify all foreign keys reference `patient_id` correctly

### 7.2 Code Changes Required

#### File: health-parent/health-data-service/src/main/java/com/health/health/entity/OutpatientVisit.java
```java
// Change from:
@Table(name = "outpatient_visit")
// To:
@Table(name = "outpatient_visits")
```

#### File: health-parent/health-data-service/src/main/java/com/health/health/entity/OutpatientDiagnosis.java
```java
// Change from:
@Table(name = "outpatient_diagnosis")
// To:
@Table(name = "outpatient_diagnoses")
```

#### File: health-parent/health-data-service/src/main/java/com/health/health/entity/HealthExamExamResult.java
```java
// Change from:
@Table(name = "health_exam_exam_result")
// To:
@Table(name = "health_exam_exam_results")
```

#### File: health-parent/health-data-service/src/main/java/com/health/health/entity/HealthExamLabResult.java
```java
// Change from:
@Table(name = "health_exam_lab_result")
// To:
@Table(name = "health_exam_lab_results")
```

#### File: health-parent/health-management-service/src/main/java/com/health/management/entity/Patient.java
```java
// Change the primary key mapping:
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
@Column(name = "patient_id")  // Add this
private Long id;

// OR rename the field to match:
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
@Column(name = "patient_id")
private Long patientId;  // Change field name
```

---

## 8. Database Tables Not Referenced by Entities

The following tables exist in the database but have no corresponding JPA entities:

| Table | Purpose | Recommendation |
|-------|---------|----------------|
| code_domain | Terminology system | Create entity if used |
| code_set | Terminology system | Create entity if used |
| code_set_extend | Terminology system | Create entity if used |
| code_set_import_log | Terminology system | Create entity if used |
| code_system | Terminology system | Create entity if used |
| gender_codes | Reference data | Keep as reference table |
| patient_contacts | Patient contacts | Consider adding entity |
| patient_insurance | Patient insurance | Consider adding entity |
| cdr_visit_appointment | CDR appointments | Consider adding entity |
| cdr_visit_billing | CDR billing | Consider adding entity |
| encounters | FHIR resource | Keep if FHIR used |

---

**End of Report**

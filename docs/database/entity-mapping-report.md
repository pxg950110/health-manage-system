# ORM Mapping Report - Health Management System

**Generated:** 2026-03-04
**Report Version:** 1.0
**Status:** Complete

---

## 1. Overview

This report provides a comprehensive analysis of the Object-Relational Mapping (ORM) configurations between Java entity classes and PostgreSQL database tables in the Health Management System. The analysis covers entity annotations, field mappings, relationships, and identifies potential issues and recommendations.

### Scope

The following entity modules were analyzed:

1. **Patient Related Entities**
   - `PatientProfile`
   - `EmpiMaster`
   - `EmpiCrossReference`

2. **Health Record Entities**
   - `HealthRecord`
   - `CdrLabReport`
   - `CdrLabResult`

3. **Chronic Disease Management Entities**
   - `ChronicDiseaseRecord`
   - `FollowUpRecord`

4. **Alert Entities**
   - `Alert`
   - `AlertRule`
   - `AlertHandling`

5. **User Permission Entities**
   - `User`
   - `Role`
   - `Permission`

---

## 2. Entity Mapping Summary

### 2.1 Table Name Mapping

| Entity Class | Table Name | Status | Notes |
|-------------|-----------|---------|-------|
| `PatientProfile` | `patient_profiles` | OK | Plural form used |
| `EmpiMaster` | `empi_master` | OK | Snake case used |
| `EmpiCrossReference` | `empi_cross_reference` | OK | Snake case used |
| `HealthRecord` | `health_records` | OK | Plural form used |
| `CdrLabReport` | `cdr_lab_report` | OK | Snake case used |
| `CdrLabResult` | `cdr_lab_result` | OK | Snake case used |
| `ChronicDiseaseRecord` | `chronic_disease_records` | OK | Plural form used |
| `FollowUpRecord` | `follow_up_records` | OK | Plural form used |
| `Alert` | `alerts` | OK | Plural form used |
| `AlertRule` | `alert_rules` | OK | Plural form used |
| `AlertHandling` | `alert_handlings` | OK | Plural form used |
| `User` | `sys_user` | OK | System prefix used |
| `Role` | `sys_role` | OK | System prefix used |
| `Permission` | `sys_permission` | OK | System prefix used |

---

## 3. Detailed Entity Analysis

### 3.1 Patient Profile Entity

**File:** `health-data-service/src/main/java/com/health/health/entity/PatientProfile.java`

**Table:** `patient_profiles`

#### Field Mapping

| Java Field | Column Name | Type | Constraints | Status |
|-----------|-------------|------|-------------|---------|
| id | id | BIGINT | PK, AUTO_INCREMENT | OK |
| userId | user_id | BIGINT | - | OK |
| bloodType | blood_type | VARCHAR | - | OK |
| allergies | allergies | TEXT | - | OK |
| chronicDiseases | chronic_diseases | TEXT | - | OK |
| currentMedications | current_medications | TEXT | - | OK |
| pastSurgeries | past_surgeries | TEXT | - | OK |
| familyMedicalHistory | family_medical_history | TEXT | - | OK |
| emergencyContact | emergency_contact | VARCHAR | - | OK |
| primaryPhysician | primary_physician | VARCHAR | - | OK |
| insuranceInfo | insurance_info | TEXT | - | OK |
| lifestyleFactors | lifestyle_factors | TEXT | - | OK |
| createdAt | created_at | TIMESTAMP | updatable=false | OK |
| updatedAt | updated_at | TIMESTAMP | - | OK |

#### Issues Found

1. **Missing @Column annotations** - Most fields rely on default naming convention (camelCase to snake_case)
2. **No length constraints** - String fields without explicit @Column length may cause issues
3. **No @PrePersist/@PreUpdate** - Missing automatic timestamp management

#### Recommendations

```java
// Add explicit column annotations with length constraints
@Column(length = 50)
private String bloodType;

@Column(length = 1000)
private String allergies;

// Add lifecycle callbacks
@PrePersist
protected void onCreate() {
    createdAt = LocalDateTime.now();
    updatedAt = LocalDateTime.now();
}

@PreUpdate
protected void onUpdate() {
    updatedAt = LocalDateTime.now();
}
```

---

### 3.2 EMPI Master Entity

**File:** `health-management-service/src/main/java/com/health/management/entity/EmpiMaster.java`

**Table:** `empi_master`

#### Field Mapping

| Java Field | Column Name | Type | Constraints | Status |
|-----------|-------------|------|-------------|---------|
| id | id | BIGINT | PK, AUTO_INCREMENT | OK |
| empiId | empi_id | VARCHAR(50) | UNIQUE, NOT NULL | OK |
| name | name | VARCHAR(100) | NOT NULL | OK |
| gender | gender | VARCHAR(10) | - | OK |
| birthDate | birth_date | DATE | - | OK |
| idCard | id_card | VARCHAR(18) | - | OK |
| idCardHash | id_card_hash | VARCHAR(64) | - | OK |
| phone | phone | VARCHAR(20) | - | OK |
| phoneHash | phone_hash | VARCHAR(64) | - | OK |
| address | address | TEXT | - | OK |
| matchStatus | match_status | VARCHAR(20) | - | OK |
| matchConfidence | match_confidence | DECIMAL(5,2) | - | OK |
| mergeStatus | merge_status | VARCHAR(20) | - | OK |
| masterId | master_id | BIGINT | - | OK |
| sourceCount | source_count | INTEGER | default=0 | OK |
| sourceSystem | source_system | VARCHAR(50) | - | OK |
| isActive | is_active | BOOLEAN | default=true | OK |
| createdAt | created_at | TIMESTAMP | - | OK |
| updatedAt | updated_at | TIMESTAMP | - | OK |

#### Strengths

1. Complete @Column annotations with proper constraints
2. @PrePersist and @PreUpdate hooks implemented
3. Default values properly handled
4. Appropriate use of BigDecimal for precision

#### Issues Found

1. **Missing Lombok @Data annotation** - Manual getters/setters could be simplified
2. **No @Enumerated** for status fields that might use enums

---

### 3.3 EMPI Cross Reference Entity

**File:** `health-management-service/src/main/java/com/health/management/entity/EmpiCrossReference.java`

**Table:** `empi_cross_reference`

#### Field Mapping

| Java Field | Column Name | Type | Constraints | Status |
|-----------|-------------|------|-------------|---------|
| id | id | BIGINT | PK, AUTO_INCREMENT | OK |
| empiId | empi_id | BIGINT | NOT NULL | OK |
| sourceSystem | source_system | VARCHAR(50) | NOT NULL | OK |
| sourceOrg | source_org | VARCHAR(100) | - | OK |
| sourcePatientId | source_patient_id | VARCHAR(50) | - | OK |
| sourcePatientNo | source_patient_no | VARCHAR(50) | - | OK |
| sourceData | source_data | TEXT | - | OK |
| name | name | VARCHAR(100) | - | OK |
| gender | gender | VARCHAR(10) | - | OK |
| birthDate | birth_date | DATE | - | OK |
| idCard | id_card | VARCHAR(18) | - | OK |
| phone | phone | VARCHAR(20) | - | OK |
| matchType | match_type | VARCHAR(20) | - | OK |
| matchConfidence | match_confidence | DECIMAL(5,2) | - | OK |
| matchTime | match_time | TIMESTAMP | - | OK |
| isActive | is_active | BOOLEAN | default=true | OK |
| createdAt | created_at | TIMESTAMP | - | OK |

#### Issues Found

1. **Missing @ManyToOne relationship** - No explicit relationship to EmpiMaster
2. **No foreign key constraint** defined at entity level

#### Recommendations

```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "empi_id", insertable = false, updatable = false)
private EmpiMaster empiMaster;
```

---

### 3.4 Health Record Entity

**File:** `health-data-service/src/main/java/com/health/health/entity/HealthRecord.java`

**Table:** `health_records`

#### Field Mapping

| Java Field | Column Name | Type | Constraints | Status |
|-----------|-------------|------|-------------|---------|
| id | id | BIGINT | PK, AUTO_INCREMENT | OK |
| userId | user_id | BIGINT | - | OK |
| dataType | data_type | VARCHAR | - | OK |
| data | data | TEXT | - | OK |
| source | source | VARCHAR | - | OK |
| aiAnalyzed | ai_analyzed | INTEGER | - | OK |
| recordedAt | recorded_at | TIMESTAMP | - | OK |
| createdAt | created_at | TIMESTAMP | updatable=false | OK |

#### Issues Found

1. **Minimal @Column annotations** - No length constraints specified
2. **Missing @PrePersist** for createdAt initialization
3. **No @Enumerated** for dataType if using enum
4. **aiAnalyzed uses Integer** - Should be Boolean for semantic clarity

#### Critical Issues

1. **Missing updatedAt field** - No audit trail for updates
2. **data field as TEXT** - Should be JSONB for structured queries

---

### 3.5 CDR Lab Report Entity

**File:** `health-data-service/src/main/java/com/health/health/entity/CdrLabReport.java`

**Table:** `cdr_lab_report`

#### Field Mapping

| Java Field | Column Name | Type | Constraints | Status |
|-----------|-------------|------|-------------|---------|
| id | id | BIGINT | PK, AUTO_INCREMENT | OK |
| reportId | report_id | VARCHAR(50) | UNIQUE, NOT NULL | OK |
| patientId | patient_id | VARCHAR(50) | NOT NULL | OK |
| orderId | order_id | VARCHAR(50) | - | OK |
| reportNo | report_no | VARCHAR(50) | - | OK |
| reportDate | report_date | DATE | - | OK |
| examType | exam_type | VARCHAR(50) | - | OK |
| specimenType | specimen_type | VARCHAR(50) | - | OK |
| reportStatus | report_status | VARCHAR(20) | - | OK |
| reviewDoctor | review_doctor | VARCHAR(100) | - | OK |
| reviewTime | review_time | TIMESTAMP | - | OK |
| createdAt | created_at | TIMESTAMP | updatable=false | OK |
| updatedAt | updated_at | TIMESTAMP | - | OK |

#### Strengths

1. Proper index definitions using @Index annotations
2. Complete @Column annotations
3. @PrePersist/@PreUpdate hooks implemented

#### Issues Found

1. **No @Enumerated** for reportStatus
2. **Missing relationship** to CdrLabResult

---

### 3.6 CDR Lab Result Entity

**File:** `health-data-service/src/main/java/com/health/health/entity/CdrLabResult.java`

**Table:** `cdr_lab_result`

#### Field Mapping

| Java Field | Column Name | Type | Constraints | Status |
|-----------|-------------|------|-------------|---------|
| id | id | BIGINT | PK, AUTO_INCREMENT | OK |
| resultId | result_id | VARCHAR(50) | UNIQUE, NOT NULL | OK |
| reportId | report_id | VARCHAR(50) | NOT NULL | OK |
| patientId | patient_id | VARCHAR(50) | NOT NULL | OK |
| itemCode | item_code | VARCHAR(50) | - | OK |
| itemName | item_name | VARCHAR(200) | - | OK |
| resultValue | result_value | VARCHAR(500) | - | OK |
| resultUnit | result_unit | VARCHAR(50) | - | OK |
| referenceRange | reference_range | VARCHAR(200) | - | OK |
| abnormalFlag | abnormal_flag | VARCHAR(10) | - | OK |
| abnormalIndicator | abnormal_indicator | VARCHAR(10) | - | OK |
| testDate | test_date | DATE | - | OK |
| createdAt | created_at | TIMESTAMP | updatable=false | OK |
| updatedAt | updated_at | TIMESTAMP | - | OK |

#### Issues Found

1. **No relationship mapping** to CdrLabReport
2. **reportId type mismatch** - Entity uses VARCHAR, schema may use BIGINT

---

### 3.7 Chronic Disease Record Entity

**File:** `health-management-service/src/main/java/com/health/management/entity/ChronicDiseaseRecord.java`

**Table:** `chronic_disease_records`

#### Field Mapping

| Java Field | Column Name | Type | Constraints | Status |
|-----------|-------------|------|-------------|---------|
| id | id | BIGINT | PK, AUTO_INCREMENT | OK |
| patientId | patient_id | BIGINT | NOT NULL | OK |
| patientName | patient_name | VARCHAR(100) | - | OK |
| patientNo | patient_no | VARCHAR(50) | - | OK |
| diseaseTypeId | disease_type_id | BIGINT | - | OK |
| diseaseName | disease_name | VARCHAR(100) | - | OK |
| diseaseCategory | disease_category | VARCHAR(50) | - | OK |
| diagnosisDate | diagnosis_date | DATE | - | OK |
| diagnosisHospital | diagnosis_hospital | VARCHAR(200) | - | OK |
| diagnosisDoctor | diagnosis_doctor | VARCHAR(100) | - | OK |
| icdCode | icd_code | VARCHAR(20) | - | OK |
| severity | severity | VARCHAR(20) | - | OK |
| stage | stage | VARCHAR(50) | - | OK |
| complications | complications | JSONB | - | OK |
| managementPlan | management_plan | TEXT | - | OK |
| targetValues | target_values | JSONB | - | OK |
| followUpFrequency | follow_up_frequency | INTEGER | default=30 | OK |
| nextFollowUp | next_follow_up | DATE | - | OK |
| medications | medications | JSONB | - | OK |
| status | status | VARCHAR(20) | default='active' | OK |
| lastFollowUpDate | last_follow_up_date | DATE | - | OK |
| followUpCount | follow_up_count | INTEGER | default=0 | OK |
| riskScore | risk_score | INTEGER | - | OK |
| notes | notes | TEXT | - | OK |
| createdAt | created_at | TIMESTAMP | - | OK |
| updatedAt | updated_at | TIMESTAMP | - | OK |

#### Strengths

1. Proper use of JSONB for structured data
2. Complete lifecycle hooks
3. Appropriate default values

#### Issues Found

1. **No @Enumerated** for status and severity fields
2. **Missing @ManyToOne** relationships to Patient and DiseaseType

---

### 3.8 Follow Up Record Entity

**File:** `health-management-service/src/main/java/com/health/management/entity/FollowUpRecord.java`

**Table:** `follow_up_records`

#### Field Mapping

| Java Field | Column Name | Type | Constraints | Status |
|-----------|-------------|------|-------------|---------|
| id | id | BIGINT | PK, AUTO_INCREMENT | OK |
| chronicRecordId | chronic_record_id | BIGINT | NOT NULL | OK |
| patientId | patient_id | BIGINT | NOT NULL | OK |
| followUpType | follow_up_type | VARCHAR(50) | - | OK |
| followUpDate | follow_up_date | TIMESTAMP | - | OK |
| followerId | follower_id | BIGINT | - | OK |
| symptoms | symptoms | TEXT | - | OK |
| vitalSigns | vital_signs | JSONB | - | OK |
| medicationCompliance | medication_compliance | VARCHAR(20) | - | OK |
| lifestyle | lifestyle | JSONB | - | OK |
| labResults | lab_results | JSONB | - | OK |
| conditionAssessment | condition_assessment | VARCHAR(20) | - | OK |
| intervention | intervention | TEXT | - | OK |
| nextPlan | next_plan | TEXT | - | OK |
| nextFollowUpDate | next_follow_up_date | TIMESTAMP | - | OK |
| status | status | VARCHAR(20) | - | OK |
| attachments | attachments | JSONB | - | OK |
| createdAt | created_at | TIMESTAMP | - | OK |

#### Issues Found

1. **No @ManyToOne** relationships defined
2. **Missing updatedAt** field
3. **No @Enumerated** for status fields
4. **Missing indexes** for common query patterns

---

### 3.9 Alert Entity

**File:** `health-alert-service/src/main/java/com/health/alert/entity/Alert.java`

**Table:** `alerts`

#### Field Mapping

| Java Field | Column Name | Type | Constraints | Status |
|-----------|-------------|------|-------------|---------|
| id | id | BIGINT | PK, AUTO_INCREMENT | OK |
| patientId | patient_id | BIGINT | NOT NULL | OK |
| alertType | alert_type | VARCHAR(50) | NOT NULL, ENUM | OK |
| severity | severity | VARCHAR(20) | NOT NULL, ENUM | OK |
| status | status | VARCHAR(20) | NOT NULL, ENUM | OK |
| title | title | VARCHAR(200) | NOT NULL | OK |
| description | description | TEXT | - | OK |
| healthData | health_data | JSONB | - | OK |
| currentValue | current_value | DOUBLE | - | OK |
| referenceRange | reference_range | VARCHAR(100) | - | OK |
| ruleId | rule_id | BIGINT | - | OK |
| riskLevel | risk_level | INTEGER | - | OK |
| handledBy | handled_by | BIGINT | - | OK |
| handledAt | handled_at | TIMESTAMP | - | OK |
| createdAt | created_at | TIMESTAMP | NOT NULL, updatable=false | OK |
| updatedAt | updated_at | TIMESTAMP | - | OK |

#### Strengths

1. Proper use of @Enumerated for enum fields
2. Comprehensive index definitions
3. JSONB for health data
4. Complete lifecycle hooks

#### Issues Found

1. **No relationship mapping** to AlertRule or User

---

### 3.10 Alert Rule Entity

**File:** `health-alert-service/src/main/java/com/health/alert/entity/AlertRule.java`

**Table:** `alert_rules`

#### Field Mapping

| Java Field | Column Name | Type | Constraints | Status |
|-----------|-------------|------|-------------|---------|
| id | id | BIGINT | PK, AUTO_INCREMENT | OK |
| name | name | VARCHAR(200) | NOT NULL | OK |
| ruleCode | rule_code | VARCHAR(100) | UNIQUE, NOT NULL | OK |
| ruleType | rule_type | VARCHAR(50) | NOT NULL, ENUM | OK |
| description | description | TEXT | - | OK |
| conditions | conditions | JSONB | - | OK |
| severity | severity | VARCHAR(20) | NOT NULL, ENUM | OK |
| isActive | is_active | BOOLEAN | NOT NULL, default=true | OK |
| priority | priority | INTEGER | - | OK |
| cooldownSeconds | cooldown_seconds | INTEGER | - | OK |
| notificationChannels | notification_channels | JSONB | - | OK |
| createdBy | created_by | BIGINT | NOT NULL | OK |
| updatedBy | updated_by | BIGINT | - | OK |
| createdAt | created_at | TIMESTAMP | NOT NULL, updatable=false | OK |
| updatedAt | updated_at | TIMESTAMP | - | OK |

#### Strengths

1. Excellent use of @Enumerated
2. JSONB for complex data structures
3. Proper index definitions
4. Complete audit fields

---

### 3.11 Alert Handling Entity

**File:** `health-alert-service/src/main/java/com/health/alert/entity/AlertHandling.java`

**Table:** `alert_handlings`

#### Field Mapping

| Java Field | Column Name | Type | Constraints | Status |
|-----------|-------------|------|-------------|---------|
| id | id | BIGINT | PK, AUTO_INCREMENT | OK |
| alertId | alert_id | BIGINT | NOT NULL | OK |
| handledBy | handled_by | BIGINT | NOT NULL | OK |
| handlerName | handler_name | VARCHAR(100) | - | OK |
| handlingType | handling_type | VARCHAR(50) | NOT NULL, ENUM | OK |
| handlingContent | handling_content | TEXT | - | OK |
| resultNotes | result_notes | TEXT | - | OK |
| statusFrom | status_from | VARCHAR(20) | - | OK |
| statusTo | status_to | VARCHAR(20) | - | OK |
| isPatientContacted | is_patient_contacted | BOOLEAN | - | OK |
| patientResponse | patient_response | TEXT | - | OK |
| nextFollowUp | next_follow_up | TIMESTAMP | - | OK |
| handlingTime | handling_time | TIMESTAMP | NOT NULL | OK |

#### Strengths

1. Proper use of @Enumerated
2. Comprehensive tracking of alert handling

#### Issues Found

1. **No relationship mapping** to Alert or User
2. **Missing updatedAt** field

---

### 3.12 User Entity

**File:** `health-user-service/src/main/java/com/health/user/entity/User.java`

**Table:** `sys_user`

#### Field Mapping

| Java Field | Column Name | Type | Constraints | Status |
|-----------|-------------|------|-------------|---------|
| id | id | BIGINT | PK, AUTO_INCREMENT | OK |
| username | username | VARCHAR(50) | UNIQUE, NOT NULL | OK |
| email | email | VARCHAR(100) | UNIQUE | OK |
| hashedPassword | hashed_password | VARCHAR | NOT NULL | OK |
| avatarUrl | avatar_url | VARCHAR | - | OK |
| isActive | is_active | INTEGER | - | WARNING |
| preferences | preferences | TEXT | - | OK |
| roles | - | - | @Transient | OK |
| createdAt | created_at | TIMESTAMP | NOT NULL, updatable=false | OK |
| updatedAt | updated_at | TIMESTAMP | - | OK |

#### Issues Found

1. **isActive type mismatch** - Uses Integer instead of Boolean
2. **preferences as TEXT** - Should be JSONB for structured queries
3. **@Transient roles** - No relationship mapping to Role entity
4. **Missing password field** - Only has hashedPassword

---

### 3.13 Role Entity

**File:** `health-user-service/src/main/java/com/health/user/entity/Role.java`

**Table:** `sys_role`

#### Field Mapping

| Java Field | Column Name | Type | Constraints | Status |
|-----------|-------------|------|-------------|---------|
| id | id | BIGINT | PK, AUTO_INCREMENT | OK |
| name | name | VARCHAR(50) | NOT NULL | OK |
| code | code | VARCHAR(50) | UNIQUE, NOT NULL | OK |
| description | description | VARCHAR(200) | - | OK |
| isEnabled | is_enabled | INTEGER | - | WARNING |
| createdAt | created_at | TIMESTAMP | NOT NULL, updatable=false | OK |
| updatedAt | updated_at | TIMESTAMP | - | OK |

#### Issues Found

1. **isEnabled type mismatch** - Uses Integer instead of Boolean
2. **No relationship mapping** to Permission entity

---

### 3.14 Permission Entity

**File:** `health-user-service/src/main/java/com/health/user/entity/Permission.java`

**Table:** `sys_permission`

#### Field Mapping

| Java Field | Column Name | Type | Constraints | Status |
|-----------|-------------|------|-------------|---------|
| id | id | BIGINT | PK, AUTO_INCREMENT | OK |
| name | name | VARCHAR(50) | NOT NULL | OK |
| code | code | VARCHAR(100) | UNIQUE, NOT NULL | OK |
| resourceType | resource_type | VARCHAR(20) | NOT NULL | OK |
| resourcePath | resource_path | VARCHAR | - | OK |
| description | description | TEXT | - | OK |
| parentId | parent_id | BIGINT | - | OK |
| sortOrder | sort_order | INTEGER | - | OK |
| createdAt | created_at | TIMESTAMP | NOT NULL, updatable=false | OK |
| updatedAt | updated_at | TIMESTAMP | - | OK |

#### Issues Found

1. **No self-referencing relationship** for parent hierarchy
2. **Missing @ManyToOne** to parent Permission

---

## 4. Relationship Mapping Analysis

### 4.1 Missing Relationships

| Entity | Missing Relationship | Target Entity | Recommended Action |
|--------|---------------------|---------------|-------------------|
| `EmpiCrossReference` | @ManyToOne | `EmpiMaster` | Add with @JoinColumn |
| `CdrLabResult` | @ManyToOne | `CdrLabReport` | Add with @JoinColumn |
| `ChronicDiseaseRecord` | @ManyToOne | `Patient` | Add with @JoinColumn |
| `FollowUpRecord` | @ManyToOne | `ChronicDiseaseRecord` | Add with @JoinColumn |
| `Alert` | @ManyToOne | `AlertRule` | Add with @JoinColumn |
| `AlertHandling` | @ManyToOne | `Alert` | Add with @JoinColumn |
| `User` | @ManyToMany | `Role` | Add with join table |
| `Role` | @ManyToMany | `Permission` | Add with join table |
| `Permission` | @ManyToOne | `Permission` (self) | Add for hierarchy |

### 4.2 Relationship Recommendations

```java
// Example: CdrLabResult with proper relationship
@Entity
@Table(name = "cdr_lab_result")
public class CdrLabResult {

    // ... other fields

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_id", insertable = false, updatable = false)
    private CdrLabReport report;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", insertable = false, updatable = false)
    private Patient patient;
}
```

---

## 5. Index Configuration Analysis

### 5.1 Entities with Indexes

| Entity | Indexes Defined | Status |
|--------|----------------|---------|
| `CdrLabReport` | 4 indexes | OK |
| `CdrLabResult` | 4 indexes | OK |
| `Alert` | 5 indexes | OK |
| `AlertRule` | 2 indexes | OK |
| `AlertHandling` | 3 indexes | OK |

### 5.2 Entities Missing Indexes

| Entity | Recommended Indexes | Priority |
|--------|---------------------|----------|
| `PatientProfile` | idx_user_id, idx_created_at | High |
| `HealthRecord` | idx_user_id, idx_recorded_at, idx_data_type | High |
| `ChronicDiseaseRecord` | idx_patient_id, idx_disease_name, idx_status | High |
| `FollowUpRecord` | idx_patient_id, idx_follow_up_date, idx_status | High |
| `EmpiMaster` | idx_empi_id, idx_id_card_hash, idx_phone_hash | High |
| `EmpiCrossReference` | idx_empi_id, idx_source_system | Medium |

---

## 6. JSON Field Mapping Analysis

### 6.1 JSONB Fields Used

| Entity | Field | Purpose | Status |
|--------|-------|---------|---------|
| `ChronicDiseaseRecord` | complications | Array of complication data | OK |
| `ChronicDiseaseRecord` | targetValues | Target values for health indicators | OK |
| `ChronicDiseaseRecord` | medications | Current medications list | OK |
| `FollowUpRecord` | vitalSigns | Vital signs measurements | OK |
| `FollowUpRecord` | lifestyle | Lifestyle data | OK |
| `FollowUpRecord` | labResults | Lab test results | OK |
| `FollowUpRecord` | attachments | Attachment metadata | OK |
| `Alert` | healthData | Triggering health data | OK |
| `AlertRule` | conditions | Rule conditions JSON | OK |
| `AlertRule` | notificationChannels | Notification channel list | OK |

### 6.2 JSONB Converter Recommendation

For better type safety, consider implementing a JSONB converter:

```java
@Converter
public class JsonbConverter implements AttributeConverter<Object, String> {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String convertToDatabaseColumn(Object attribute) {
        if (attribute == null) return null;
        try {
            return objectMapper.writeValueAsString(attribute);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Object convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        try {
            return objectMapper.readValue(dbData, Object.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
```

---

## 7. Issues Summary

### 7.1 Critical Issues

| Issue | Affected Entities | Impact | Priority |
|-------|------------------|--------|----------|
| Missing relationship mappings | Most entities | No lazy loading, potential N+1 queries | High |
| Inconsistent Boolean/Integer types | User, Role | Type conversion issues | High |
| Missing audit fields | Some entities | No tracking of updates | Medium |
| No length constraints | Many entities | Potential data truncation | Medium |

### 7.2 High Priority Issues

1. **User.isActive uses Integer** - Should be Boolean
2. **Role.isEnabled uses Integer** - Should be Boolean
3. **HealthRecord.data as TEXT** - Should be JSONB for queries
4. **HealthRecord missing updatedAt** - No update tracking
5. **No foreign key relationships** - Data integrity risks

### 7.3 Medium Priority Issues

1. **Missing @Enumerated** for status fields
2. **No indexes on frequently queried columns**
3. **Inconsistent timestamp management**
4. **Missing cascade definitions**

---

## 8. Recommendations

### 8.1 Immediate Actions

1. **Add missing @ManyToOne/@OneToMany relationships**
2. **Fix Boolean/Integer type mismatches**
3. **Add indexes to frequently queried columns**
4. **Implement JSONB converters for complex fields**

### 8.2 Code Quality Improvements

1. **Use Lombok @Data consistently** - Replace manual getters/setters
2. **Add validation annotations** - @NotNull, @Size, @Pattern
3. **Implement equals() and hashCode()** for entities with business keys
4. **Add JavaDoc for all public entity methods**

### 8.3 Performance Optimizations

1. **Use FetchType.LAZY for relationships**
2. **Add @BatchSize for collection relationships**
3. **Consider second-level caching for reference data**
4. **Use @NamedEntityGraph for complex queries**

### 8.4 Data Integrity

1. **Add @Version for optimistic locking**
2. **Implement proper cascade rules**
3. **Add unique constraints where applicable**
4. **Use database-level constraints**

---

## 9. Appendix

### 9.1 Entity Relationship Diagram (Proposed)

```
PatientProfile (1) ----< (1) HealthRecord
    |
    | (1)
    |
    ----< (1) ChronicDiseaseRecord
            |
            | (1)
            |
            ----< (N) FollowUpRecord

EmpiMaster (1) ----< (N) EmpiCrossReference

CdrLabReport (1) ----< (N) CdrLabResult

AlertRule (1) ----< (N) Alert
    |
    | (1)
    |
    ----< (N) AlertHandling

User (N) ----< (M) Role ----< (M) Permission
```

### 9.2 Mapping Checklist

- [x] @Table annotations with correct table names
- [x] @Id with proper generation strategy
- [ ] Complete @Column annotations with lengths
- [x] @Enumerated for enum fields
- [x] @Temporal or Java 8 date types
- [ ] @OneToMany/@ManyToOne relationships
- [ ] @JoinColumn for foreign keys
- [ ] @Transient for excluded fields
- [x] JSONB fields for complex data
- [x] @PrePersist/@PreUpdate hooks
- [ ] Index definitions
- [ ] @Version for optimistic locking

---

**Report End**

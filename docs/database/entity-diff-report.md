# 数据库表结构差异分析报告

生成时间: 2026-02-25
分析范围: health-parent 下所有服务的实体类

---

## 一、实体类表汇总

### 1. health-auth-service (3个实体)
| 实体类 | 表名 | 状态 |
|--------|------|------|
| EmailVerificationCode | sys_email_verification_code | 缺失 |
| RefreshToken | refresh_tokens | 缺失 |
| User | users | 已存在 |

### 2. health-user-service (7个实体)
| 实体类 | 表名 | 状态 |
|--------|------|------|
| User | sys_user | 缺失 |
| Department | sys_department | 缺失 |
| Role | sys_role | 缺失 |
| Permission | sys_permission | 缺失 |
| RolePermission | sys_role_permission | 缺失 |
| Staff | sys_staff | 缺失 |
| UserPreference | user_preferences | 缺失 |
| UserRole | sys_user_role | 缺失 |

### 3. health-management-service (36个实体)
| 实体类 | 表名 | 状态 |
|--------|------|------|
| Patient | patients | 已存在(有字段差异) |
| ChronicDiseaseRecord | chronic_disease_records | 已存在(有字段差异) |
| FollowUpRecord | follow_up_records | 已存在(有字段差异) |
| EmpiMaster | empi_master | 已存在(有字段差异) |
| EmpiCrossReference | empi_cross_reference | 已存在(有字段差异) |
| AiTagModel | ai_tag_models | 已存在(字段名差异) |
| AiTagTask | ai_tag_tasks | 已存在(有字段差异) |
| DictDepartment | dict_department | 已存在(有字段差异) |
| DictStaff | dict_staff | 已存在(有字段差异) |
| DictTagCategory | dict_tag_category | 已存在(有字段差异) |
| DictTag | dict_tag | 已存在(有字段差异) |
| PatientTag | patient_tags | 已存在(有字段差异) |
| HealthExam | health_exam | 已存在(有字段差异) |
| DiseaseType | disease_types | 已存在(有字段差异) |
| Department | departments | 缺失 |
| EmpiMatchRules | empi_match_rules | 缺失 |
| EmpiMergeLog | empi_merge_log | 缺失 |
| AutoCreateLog | auto_create_logs | 缺失 |
| DictDiagnosisIcd10 | dict_diagnosis_icd10 | 缺失 |
| DictDrug | dict_drug | 缺失 |
| DictExamItem | dict_exam_items | 缺失 |
| DictLabItem | dict_lab_items | 缺失 |
| DictOperationIcd9 | dict_operation_icd9 | 缺失 |
| DictTagValue | dict_tag_value | 缺失 |
| Tag | dict_tag | 与DictTag是不同表 |
| TagRule | tag_rules | 缺失 |
| TagRuleCondition | tag_rule_conditions | 缺失 |
| Terminology | terminologies | 缺失 |
| TerminologyCategory | terminology_categories | 缺失 |
| OutpatientVisit | outpatient_visits | 缺失 |
| OutpatientDiagnosis | outpatient_diagnoses | 缺失 |
| InpatientAdmission | inpatient_admissions | 缺失 |
| HealthExamExamResult | health_exam_exam_results | 缺失 |
| HealthExamLabResult | health_exam_lab_results | 缺失 |
| HealthResult | health_results | 缺失 |

### 4. health-data-service (39个实体)
| 实体类 | 表名 | 状态 |
|--------|------|------|
| AIAnalysis | ai_analyses | 已存在(有字段差异) |
| AlertRule | health_alert_rules | 缺失 |
| AlertPreference | health_alert_preferences | 缺失 |
| AnomalyAlert | health_anomaly_alerts | 缺失 |
| LabAlertRule | lab_alert_rule | 缺失 |
| PatientProfile | patient_profiles | 缺失 |
| HealthRecord | health_records | 缺失 |
| LabTest | lab_tests | 缺失 |
| Medication | medications | 缺失 |
| Symptom | symptoms | 缺失 |
| OutpatientVisit | outpatient_visit | 缺失 |
| OutpatientPrescription | outpatient_prescription | 缺失 |
| OutpatientDiagnosis | outpatient_diagnosis | 缺失 |
| PatientDisease | patient_diseases | 缺失 |
| DiseaseType | disease_types | 已存在(结构不同) |
| DiseaseMedication | disease_medications | 缺失 |
| DiseaseLabTest | disease_lab_tests | 缺失 |
| DiseaseComplication | disease_complications | 缺失 |
| HealthExam | health_exam | 与management-service同名表不同 |
| HealthIndicatorStandard | health_indicator_standards | 缺失 |
| InpatientAdmission | inpatient_admission | 与management-service同名表不同 |
| ConsultationConversation | health_consultation_conversations | 缺失 |
| ConsultationMessage | health_consultation_messages | 缺失 |
| HealthExamExamResult | health_exam_exam_result | 与management-service同名表不同 |
| HealthExamLabResult | health_exam_lab_result | 与management-service同名表不同 |
| CdrPatientMaster | cdr_patient_master | 已存在(有字段差异) |
| CdrDiagnosis | cdr_diagnosis | 已存在(有字段差异) |
| CdrLabOrder | cdr_lab_order | 已存在(有字段差异) |
| CdrLabReport | cdr_lab_report | 已存在(有字段差异) |
| CdrLabResult | cdr_lab_result | 已存在(有字段差异) |
| CdrPrescription | cdr_prescription | 已存在(有字段差异) |
| CdrPrescriptionItem | cdr_prescription_item | 已存在(有字段差异) |
| CdrExamOrder | cdr_exam_order | 已存在(有字段差异) |
| CdrExamReport | cdr_exam_report | 已存在(有字段差异) |
| CdrInpatientVisit | cdr_inpatient_visit | 已存在(有字段差异) |
| CdrOutpatientVisit | cdr_outpatient_visit | 已存在(有字段差异) |
| CdrSurgeryRecord | cdr_surgery_record | 缺失 |
| CdrVitalSign | cdr_vital_sign | 缺失 |
| CdrHealthProfileLink | cdr_health_profile_link | 已存在(有字段差异) |

### 5. health-questionnaire-service (3个实体)
| 实体类 | 表名 | 状态 |
|--------|------|------|
| QuestionnaireTemplate | questionnaire_templates | 已存在(有字段差异) |
| QuestionnaireQuestion | questionnaire_questions | 缺失 |
| UserQuestionnaire | user_questionnaires | 已存在(有字段差异) |

---

## 二、缺失的表（实体有但SQL没有）

### 2.1 认证相关 (3个)
- `sys_email_verification_code` - 邮箱验证码表
- `refresh_tokens` - 刷新令牌表
- `sys_user` - 系统用户表（health-user-service）

### 2.2 用户权限相关 (7个)
- `sys_department` - 系统部门表
- `sys_role` - 系统角色表
- `sys_permission` - 系统权限表
- `sys_role_permission` - 角色权限关联表
- `sys_staff` - 系统员工表
- `user_preferences` - 用户偏好设置表
- `sys_user_role` - 用户角色关联表

### 2.3 慢病管理相关 (7个)
- `departments` - 部门表
- `empi_match_rules` - EMPI匹配规则表
- `empi_merge_log` - EMPI合并日志表
- `auto_create_logs` - 自动建档日志表
- `outpatient_visits` - 门诊就诊记录表
- `outpatient_diagnoses` - 门诊诊断表
- `inpatient_admissions` - 住院 admissions 表

### 2.4 字典数据相关 (7个)
- `dict_diagnosis_icd10` - ICD-10诊断字典
- `dict_drug` - 药品字典
- `dict_exam_items` - 检查项目字典
- `dict_lab_items` - 检验项目字典
- `dict_operation_icd9` - ICD-9手术字典
- `dict_tag_value` - 标签值字典
- `terminology_categories` - 术语分类表
- `terminologies` - 术语表

### 2.5 标签规则相关 (2个)
- `tag_rules` - 标签规则表
- `tag_rule_conditions` - 标签规则条件表

### 2.6 体检数据相关 (3个)
- `health_exam_exam_results` - 体检检查结果表
- `health_exam_lab_results` - 体检检验结果表
- `health_results` - 健康结果表

### 2.7 健康数据相关 (12个)
- `health_alert_rules` - 健康预警规则表
- `health_alert_preferences` - 健康预警偏好表
- `health_anomaly_alerts` - 健康异常预警表
- `lab_alert_rule` - 检验预警规则表
- `patient_profiles` - 患者档案表
- `health_records` - 健康记录表
- `lab_tests` - 检验项目表
- `medications` - 药品表
- `symptoms` - 症状表
- `outpatient_visit` - 门诊就诊表
- `outpatient_prescription` - 门诊处方表
- `outpatient_diagnosis` - 门诊诊断表

### 2.8 疾病数据相关 (4个)
- `patient_diseases` - 患者疾病表
- `disease_medications` - 疾病用药表
- `disease_lab_tests` - 疾病检验表
- `disease_complications` - 疾病并发症表

### 2.9 健康指标相关 (1个)
- `health_indicator_standards` - 健康指标标准表

### 2.10 咨询相关 (2个)
- `health_consultation_conversations` - 健康咨询对话表
- `health_consultation_messages` - 健康咨询消息表

### 2.11 CDR相关 (2个)
- `cdr_surgery_record` - CDR手术记录表
- `cdr_vital_sign` - CDR生命体征表

### 2.12 问卷相关 (1个)
- `questionnaire_questions` - 问卷问题表

---

## 三、字段差异详解

### 3.1 patients 表差异
实体类新增字段:
- `user_id` BIGINT - 用户ID
- `emergency_contact` VARCHAR(100) - 紧急联系人
- `emergency_phone` VARCHAR(20) - 紧急联系电话
- `province` VARCHAR(50) - 省份
- `city` VARCHAR(50) - 城市
- `district` VARCHAR(50) - 区县
- `blood_type` VARCHAR(10) - 血型
- `allergies` JSONB - 过敏史
- `medical_history` JSONB - 病史
- `family_history` JSONB - 家族史
- `primary_doctor_id` BIGINT - 主治医生ID
- `primary_nurse_id` BIGINT - 责任护士ID
- `department_id` BIGINT - 科室ID
- `status` VARCHAR(20) - 状态
- `risk_level` VARCHAR(20) - 风险等级
- `tags` JSONB - 标签

### 3.2 chronic_disease_records 表差异
实体类新增字段:
- `diagnosis_doctor` VARCHAR(100) - 诊断医生
- `complications` JSONB - 并发症
- `target_values` JSONB - 目标值
- `medications` JSONB - 用药信息
- `notes` TEXT - 备注

### 3.3 empi_master 表差异
实体类新增字段:
- `id_card_hash` VARCHAR(64) - 身份证哈希
- `phone_hash` VARCHAR(64) - 电话哈希
- `match_status` VARCHAR(20) - 匹配状态
- `match_confidence` DECIMAL(5,2) - 匹配置信度
- `merge_status` VARCHAR(20) - 合并状态
- `master_id` BIGINT - 主记录ID
- `source_count` INTEGER - 来源数量
- `is_active` BOOLEAN - 是否激活

### 3.4 empi_cross_reference 表差异
实体类字段类型变更:
- `empi_id` 从 VARCHAR(50) 改为 BIGINT
- `source_patient_id` 从 VARCHAR(100) 改为 VARCHAR(50)

实体类新增字段:
- `source_org` VARCHAR(100) - 来源机构
- `source_patient_no` VARCHAR(50) - 来源患者编号
- `source_data` TEXT - 来源数据
- `name` VARCHAR(100) - 姓名
- `gender` VARCHAR(10) - 性别
- `birth_date` DATE - 出生日期
- `id_card` VARCHAR(18) - 身份证
- `phone` VARCHAR(20) - 电话
- `match_type` VARCHAR(20) - 匹配类型
- `match_confidence` DECIMAL(5,2) - 匹配置信度
- `match_time` TIMESTAMP - 匹配时间
- `is_active` BOOLEAN - 是否激活

### 3.5 ai_tag_models / ai_tag_model 表差异
注意: SQL中表名为 `ai_tag_model`，实体类表名为 `ai_tag_models`

实体类新增字段:
- `model_code` VARCHAR(50) - 模型编码
- `tag_id` BIGINT - 标签ID
- `algorithm` VARCHAR(100) - 算法
- `model_config` JSONB - 模型配置
- `feature_config` JSONB - 特征配置
- `training_config` JSONB - 训练配置
- `model_version` VARCHAR(20) - 模型版本
- `precision_rate` DECIMAL - 精确率
- `recall` DECIMAL - 召回率
- `f1_score` DECIMAL - F1分数
- `config` JSONB - 配置

### 3.6 follow_up_records 表差异
实体类字段差异:
- `chronic_record_id` 从可空改为非空
- `follow_up_date` 从 DATE 改为 TIMESTAMP

实体类新增字段:
- `follower_id` BIGINT - 随访人ID
- `lab_results` JSONB - 检验结果
- `attachments` JSONB - 附件

### 3.7 user_questionnaires 表差异
实体类新增字段:
- `ai_analysis` TEXT - AI分析结果

### 3.8 questionnaire_templates 表差异
实体类新增字段:
- `disease_type` VARCHAR - 疾病类型
- `version` VARCHAR(20) - 版本
- `created_by` BIGINT - 创建人ID

---

## 四、表名冲突说明

以下表名在不同服务中存在冲突:

### 4.1 disease_types
- `health-management-service`: 慢病类型字典表
- `health-data-service`: 疾病知识库表
- 两个字段结构完全不同，建议分别使用

### 4.2 health_exam
- `health-management-service`: 体检主表（简化版）
- `health-data-service`: 体检主表（完整版）
- 建议使用 health-data-service 版本

### 4.3 InpatientAdmission / inpatient_admission
- `health-management-service`: 住院登记表（基于patient_id）
- `health-data-service`: 住院登记表（基于empi_id）
- 字段结构有差异

### 4.4 health_exam_exam_result / health_exam_exam_results
- `health-management-service`: 复数形式表名
- `health-data-service`: 单数形式表名
- 结构略有不同

### 4.5 health_exam_lab_result / health_exam_lab_results
- `health-management-service`: 复数形式表名
- `health-data-service`: 单数形式表名
- 结构略有不同

### 4.6 OutpatientVisit / outpatient_visit vs outpatient_visits
- `health-management-service`: outpatient_visits（基于patient_id）
- `health-data-service`: outpatient_visit（基于empi_id）
- 结构不同

### 4.7 OutpatientDiagnosis / outpatient_diagnosis vs outpatient_diagnoses
- `health-management-service`: outpatient_diagnoses（基于patient_id, visit_id）
- `health-data-service`: outpatient_diagnosis（基于visit_id）
- 结构不同

---

## 五、建议

1. **表命名统一**: 建议统一使用单数或复数形式表名
2. **ID字段类型**: 建议统一使用 BIGINT 类型
3. **时间戳字段**: 建议统一使用 TIMESTAMP 类型
4. **JSON字段**: 统一使用 JSONB 类型（PostgreSQL）
5. **布尔字段**: 统一使用 BOOLEAN 类型
6. **外键约束**: 建议在应用层处理，数据库层不加外键约束
7. **索引创建**: 建议根据实际查询场景创建索引

---

## 六、后续步骤

1. 运行生成的 04-create-missing-tables.sql 脚本创建缺失表
2. 运行 05-alter-existing-tables.sql 脚本修改现有表结构
3. 根据实际业务需求调整索引
4. 验证实体类与数据库表结构一致性

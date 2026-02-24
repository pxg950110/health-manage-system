# 医疗管理模块功能列表

## 文档信息

| 项目 | 内容 |
|------|------|
| 文档版本 | v1.0 |
| 更新日期 | 2026-02-22 |
| 模块状态 | 已完成 |

---

## 一、模块概述

医疗管理模块是健康管理系统的核心模块，面向医生、护士和运营人员，提供患者管理、慢病管理、术语管理、标签管理、数据字典和健康数据管理等功能。

### 1.1 目标用户

| 角色 | 主要职责 |
|------|----------|
| 医生 | 患者诊疗、慢病管理、健康评估、诊断记录 |
| 护士 | 患者随访、健康监测、护理记录、生命体征采集 |
| 运营人员 | 数据统计、标签管理、系统配置、数据字典维护 |

### 1.2 模块架构

```
医疗管理模块
├── 患者管理子系统
│   ├── EMPI患者主索引
│   ├── 患者档案管理
│   └── 患者状态跟踪
├── 慢病管理子系统
│   ├── 慢病档案管理
│   ├── 随访计划管理
│   └── 随访记录管理
├── 数据字典子系统
│   ├── 科室字典
│   ├── 员工字典
│   ├── 诊断字典(ICD-10)
│   ├── 手术字典(ICD-9-CM-3)
│   ├── 检查项目字典
│   ├── 检验项目字典
│   └── 药品字典
├── 标签管理子系统
│   ├── 标签分类管理
│   ├── 标签定义管理
│   ├── 标签规则管理
│   └── 患者标签管理
├── 健康数据子系统
│   ├── 体检数据管理
│   ├── 门诊诊疗管理
│   └── 住院数据管理
└── 术语管理子系统
    ├── 术语分类管理
    └── 术语定义管理
```

---

## 二、功能列表

### 2.1 患者管理功能

#### 2.1.1 EMPI患者主索引

| 功能编号 | 功能名称 | 功能描述 | API路径 | 状态 |
|----------|----------|----------|---------|------|
| EMPI-001 | 创建EMPI | 根据患者身份信息创建EMPI主索引 | POST /api/empi | ✅ 已完成 |
| EMPI-002 | 查询EMPI | 根据EMPI ID查询患者主索引信息 | GET /api/empi/{empiId} | ✅ 已完成 |
| EMPI-003 | 身份证查询 | 根据身份证号查询EMPI | GET /api/empi/by-idcard | ✅ 已完成 |
| EMPI-004 | 手机号查询 | 根据手机号查询EMPI | GET /api/empi/by-phone | ✅ 已完成 |
| EMPI-005 | 匹配或创建 | 智能匹配已有EMPI或创建新EMPI | POST /api/empi/match | ✅ 已完成 |
| EMPI-006 | 查找潜在匹配 | 查找可能重复的患者记录 | POST /api/empi/find-matches | ✅ 已完成 |
| EMPI-007 | EMPI合并 | 合并重复的EMPI记录 | POST /api/empi/merge | ✅ 已完成 |
| EMPI-008 | 合并回滚 | 回滚EMPI合并操作 | POST /api/empi/rollback/{mergeLogId} | ✅ 已完成 |
| EMPI-009 | EMPI搜索 | 关键字搜索EMPI列表 | GET /api/empi/search | ✅ 已完成 |
| EMPI-010 | EMPI详情 | 获取EMPI完整详情信息 | GET /api/empi/detail/{empiId} | ✅ 已完成 |

#### 2.1.2 患者档案管理

| 功能编号 | 功能名称 | 功能描述 | API路径 | 状态 |
|----------|----------|----------|---------|------|
| PAT-001 | 创建患者 | 创建新的患者档案 | POST /management/patients | ✅ 已完成 |
| PAT-002 | 更新患者 | 更新患者档案信息 | PUT /management/patients/{id} | ✅ 已完成 |
| PAT-003 | 获取患者详情 | 根据ID获取患者详细信息 | GET /management/patients/{id} | ✅ 已完成 |
| PAT-004 | 按编号查询 | 根据患者编号获取患者信息 | GET /management/patients/no/{patientNo} | ✅ 已完成 |
| PAT-005 | 搜索患者 | 多条件搜索患者列表 | GET /management/patients/search | ✅ 已完成 |
| PAT-006 | 按状态查询 | 获取指定状态的患者列表 | GET /management/patients/status/{status} | ✅ 已完成 |
| PAT-007 | 按风险等级查询 | 获取指定风险等级的患者列表 | GET /management/patients/risk/{riskLevel} | ✅ 已完成 |
| PAT-008 | 更新状态 | 更新患者状态 | PATCH /management/patients/{id}/status | ✅ 已完成 |
| PAT-009 | 更新风险等级 | 更新患者风险等级 | PATCH /management/patients/{id}/risk-level | ✅ 已完成 |
| PAT-010 | 分配主治医生 | 为患者分配主治医生 | PATCH /management/patients/{patientId}/doctor/{doctorId} | ✅ 已完成 |
| PAT-011 | 分配责任护士 | 为患者分配责任护士 | PATCH /management/patients/{patientId}/nurse/{nurseId} | ✅ 已完成 |
| PAT-012 | 添加标签 | 为患者添加标签 | POST /management/patients/{patientId}/tags | ✅ 已完成 |
| PAT-013 | 移除标签 | 移除患者标签 | DELETE /management/patients/{patientId}/tags | ✅ 已完成 |
| PAT-014 | 删除患者 | 归档患者（软删除） | DELETE /management/patients/{id} | ✅ 已完成 |
| PAT-015 | 患者统计 | 获取患者统计数据 | GET /management/patients/statistics | ✅ 已完成 |
| PAT-016 | 生成患者编号 | 生成新的患者编号 | GET /management/patients/generate-no | ✅ 已完成 |

---

### 2.2 慢病管理功能

#### 2.2.1 慢病档案管理

| 功能编号 | 功能名称 | 功能描述 | API路径 | 状态 |
|----------|----------|----------|---------|------|
| CHR-001 | 创建慢病档案 | 为患者创建慢性疾病档案 | POST /management/chronic | ✅ 已完成 |
| CHR-002 | 获取慢病档案详情 | 根据ID获取慢病档案详情 | GET /management/chronic/{id} | ✅ 已完成 |
| CHR-003 | 获取患者慢病列表 | 获取指定患者的所有慢病档案 | GET /management/chronic/patient/{patientId} | ✅ 已完成 |
| CHR-004 | 更新慢病档案 | 更新慢病档案信息 | PUT /management/chronic/{id} | ✅ 已完成 |
| CHR-005 | 更新慢病状态 | 更新慢病档案状态 | PATCH /management/chronic/{id}/status | ✅ 已完成 |
| CHR-006 | 慢病统计 | 获取慢病管理统计数据 | GET /management/chronic/statistics | ✅ 已完成 |

#### 2.2.2 随访管理

| 功能编号 | 功能名称 | 功能描述 | API路径 | 状态 |
|----------|----------|----------|---------|------|
| FUP-001 | 获取待随访列表 | 获取需要随访的慢病患者列表 | GET /management/chronic/follow-up/pending | ✅ 已完成 |
| FUP-002 | 创建随访记录 | 创建慢病随访记录 | POST /management/chronic/{chronicId}/follow-ups | ✅ 已完成 |
| FUP-003 | 获取随访记录列表 | 获取慢病档案的随访记录 | GET /management/chronic/{chronicId}/follow-ups | ✅ 已完成 |
| FUP-004 | 获取患者随访记录 | 获取患者的所有随访记录 | GET /management/chronic/patient/{patientId}/follow-ups | ✅ 已完成 |

---

### 2.3 数据字典功能

#### 2.3.1 科室字典

| 功能编号 | 功能名称 | 功能描述 | API路径 | 状态 |
|----------|----------|----------|---------|------|
| DICT-DEPT-001 | 获取所有科室 | 获取所有科室列表 | GET /api/dict/departments | ✅ 已完成 |
| DICT-DEPT-002 | 获取科室树 | 获取科室树形结构 | GET /api/dict/departments/tree | ✅ 已完成 |
| DICT-DEPT-003 | 获取临床科室 | 获取临床科室列表 | GET /api/dict/departments/clinical | ✅ 已完成 |
| DICT-DEPT-004 | 创建科室 | 创建新科室 | POST /api/dict/departments | ✅ 已完成 |
| DICT-DEPT-005 | 更新科室 | 更新科室信息 | PUT /api/dict/departments/{id} | ✅ 已完成 |
| DICT-DEPT-006 | 删除科室 | 删除科室 | DELETE /api/dict/departments/{id} | ✅ 已完成 |

#### 2.3.2 员工字典

| 功能编号 | 功能名称 | 功能描述 | API路径 | 状态 |
|----------|----------|----------|---------|------|
| DICT-STAFF-001 | 获取所有员工 | 获取所有员工列表 | GET /api/dict/staff | ✅ 已完成 |
| DICT-STAFF-002 | 按科室查询员工 | 获取指定科室的员工列表 | GET /api/dict/staff/department/{departmentId} | ✅ 已完成 |
| DICT-STAFF-003 | 按类型查询员工 | 获取指定类型的员工列表 | GET /api/dict/staff/type/{staffType} | ✅ 已完成 |
| DICT-STAFF-004 | 创建员工 | 创建新员工 | POST /api/dict/staff | ✅ 已完成 |
| DICT-STAFF-005 | 更新员工 | 更新员工信息 | PUT /api/dict/staff/{id} | ✅ 已完成 |
| DICT-STAFF-006 | 删除员工 | 删除员工 | DELETE /api/dict/staff/{id} | ✅ 已完成 |

#### 2.3.3 诊断字典(ICD-10)

| 功能编号 | 功能名称 | 功能描述 | API路径 | 状态 |
|----------|----------|----------|---------|------|
| DICT-DX-001 | 搜索诊断 | 关键字搜索诊断 | GET /api/dict/diagnosis/search | ✅ 已完成 |
| DICT-DX-002 | 按章节查询 | 获取指定章节的诊断列表 | GET /api/dict/diagnosis/chapter/{chapter} | ✅ 已完成 |
| DICT-DX-003 | 获取慢病诊断 | 获取慢性病诊断列表 | GET /api/dict/diagnosis/chronic | ✅ 已完成 |
| DICT-DX-004 | 按编码查询 | 根据ICD编码获取诊断详情 | GET /api/dict/diagnosis/{icdCode} | ✅ 已完成 |

#### 2.3.4 手术字典(ICD-9-CM-3)

| 功能编号 | 功能名称 | 功能描述 | API路径 | 状态 |
|----------|----------|----------|---------|------|
| DICT-OP-001 | 搜索手术 | 关键字搜索手术 | GET /api/dict/operation/search | ✅ 已完成 |
| DICT-OP-002 | 按级别查询 | 获取指定级别的手术列表 | GET /api/dict/operation/level/{level} | ✅ 已完成 |
| DICT-OP-003 | 按编码查询 | 根据手术编码获取详情 | GET /api/dict/operation/{opCode} | ✅ 已完成 |

#### 2.3.5 检查项目字典

| 功能编号 | 功能名称 | 功能描述 | API路径 | 状态 |
|----------|----------|----------|---------|------|
| DICT-EXAM-001 | 获取所有检查项目 | 获取所有检查项目列表 | GET /api/dict/exam | ✅ 已完成 |
| DICT-EXAM-002 | 按分类查询 | 获取指定分类的检查项目 | GET /api/dict/exam/category/{category} | ✅ 已完成 |
| DICT-EXAM-003 | 搜索检查项目 | 关键字搜索检查项目 | GET /api/dict/exam/search | ✅ 已完成 |
| DICT-EXAM-004 | 获取检查分类 | 获取检查项目分类列表 | GET /api/dict/exam/categories | ✅ 已完成 |
| DICT-EXAM-005 | 创建检查项目 | 创建新检查项目 | POST /api/dict/exam | ✅ 已完成 |
| DICT-EXAM-006 | 更新检查项目 | 更新检查项目信息 | PUT /api/dict/exam/{id} | ✅ 已完成 |
| DICT-EXAM-007 | 删除检查项目 | 删除检查项目 | DELETE /api/dict/exam/{id} | ✅ 已完成 |
| DICT-EXAM-008 | 按编码查询 | 根据检查编码获取详情 | GET /api/dict/exam/code/{examCode} | ✅ 已完成 |

#### 2.3.6 检验项目字典

| 功能编号 | 功能名称 | 功能描述 | API路径 | 状态 |
|----------|----------|----------|---------|------|
| DICT-LAB-001 | 获取所有检验项目 | 获取所有检验项目列表 | GET /api/dict/lab | ✅ 已完成 |
| DICT-LAB-002 | 按分类查询 | 获取指定分类的检验项目 | GET /api/dict/lab/category/{category} | ✅ 已完成 |
| DICT-LAB-003 | 搜索检验项目 | 关键字搜索检验项目 | GET /api/dict/lab/search | ✅ 已完成 |
| DICT-LAB-004 | 获取检验分类 | 获取检验项目分类列表 | GET /api/dict/lab/categories | ✅ 已完成 |
| DICT-LAB-005 | 创建检验项目 | 创建新检验项目 | POST /api/dict/lab | ✅ 已完成 |
| DICT-LAB-006 | 更新检验项目 | 更新检验项目信息 | PUT /api/dict/lab/{id} | ✅ 已完成 |
| DICT-LAB-007 | 删除检验项目 | 删除检验项目 | DELETE /api/dict/lab/{id} | ✅ 已完成 |
| DICT-LAB-008 | 按编码查询 | 根据检验编码获取详情 | GET /api/dict/lab/code/{labCode} | ✅ 已完成 |
| DICT-LAB-009 | 按LOINC编码查询 | 根据LOINC编码获取详情 | GET /api/dict/lab/loinc/{loincCode} | ✅ 已完成 |

#### 2.3.7 药品字典

| 功能编号 | 功能名称 | 功能描述 | API路径 | 状态 |
|----------|----------|----------|---------|------|
| DICT-DRUG-001 | 获取所有药品 | 获取所有药品列表 | GET /api/dict/drug | ✅ 已完成 |
| DICT-DRUG-002 | 按分类查询 | 获取指定分类的药品 | GET /api/dict/drug/category/{category} | ✅ 已完成 |
| DICT-DRUG-003 | 搜索药品 | 关键字搜索药品 | GET /api/dict/drug/search | ✅ 已完成 |
| DICT-DRUG-004 | 获取药品分类 | 获取药品分类列表 | GET /api/dict/drug/categories | ✅ 已完成 |
| DICT-DRUG-005 | 获取OTC药品 | 获取非处方药列表 | GET /api/dict/drug/otc | ✅ 已完成 |
| DICT-DRUG-006 | 获取抗生素 | 获取抗生素列表 | GET /api/dict/drug/antibiotics | ✅ 已完成 |
| DICT-DRUG-007 | 创建药品 | 创建新药品 | POST /api/dict/drug | ✅ 已完成 |
| DICT-DRUG-008 | 更新药品 | 更新药品信息 | PUT /api/dict/drug/{id} | ✅ 已完成 |
| DICT-DRUG-009 | 删除药品 | 删除药品 | DELETE /api/dict/drug/{id} | ✅ 已完成 |
| DICT-DRUG-010 | 按编码查询 | 根据药品编码获取详情 | GET /api/dict/drug/code/{drugCode} | ✅ 已完成 |

---

### 2.4 标签管理功能

#### 2.4.1 标签分类管理

| 功能编号 | 功能名称 | 功能描述 | API路径 | 状态 |
|----------|----------|----------|---------|------|
| TAG-CAT-001 | 获取所有分类 | 获取所有标签分类列表 | GET /api/tags/categories | ✅ 已完成 |
| TAG-CAT-002 | 获取分类树 | 获取标签分类树形结构 | GET /api/tags/categories/tree | ✅ 已完成 |
| TAG-CAT-003 | 创建分类 | 创建新标签分类 | POST /api/tags/categories | ✅ 已完成 |

#### 2.4.2 标签定义管理

| 功能编号 | 功能名称 | 功能描述 | API路径 | 状态 |
|----------|----------|----------|---------|------|
| TAG-DEF-001 | 获取所有标签 | 获取所有标签列表 | GET /api/tags | ✅ 已完成 |
| TAG-DEF-002 | 按分类查询标签 | 获取指定分类的标签列表 | GET /api/tags/category/{categoryId} | ✅ 已完成 |
| TAG-DEF-003 | 创建标签 | 创建新标签 | POST /api/tags | ✅ 已完成 |
| TAG-DEF-004 | 获取标签值域 | 获取标签的可选值域 | GET /api/tags/{tagId}/values | ✅ 已完成 |
| TAG-DEF-005 | 创建标签值 | 创建标签值域项 | POST /api/tags/{tagId}/values | ✅ 已完成 |

#### 2.4.3 标签规则管理

| 功能编号 | 功能名称 | 功能描述 | API路径 | 状态 |
|----------|----------|----------|---------|------|
| TAG-RULE-001 | 获取所有规则 | 获取所有标签规则列表 | GET /api/tags/rules | ✅ 已完成 |
| TAG-RULE-002 | 获取自动执行规则 | 获取自动执行的标签规则 | GET /api/tags/rules/auto | ✅ 已完成 |
| TAG-RULE-003 | 创建规则 | 创建新标签规则 | POST /api/tags/rules | ✅ 已完成 |
| TAG-RULE-004 | 执行规则 | 执行指定的标签规则 | POST /api/tags/rules/{ruleId}/execute | ✅ 已完成 |
| TAG-RULE-005 | 执行所有自动规则 | 执行所有自动执行的标签规则 | POST /api/tags/rules/execute-all | ✅ 已完成 |

#### 2.4.4 患者标签管理

| 功能编号 | 功能名称 | 功能描述 | API路径 | 状态 |
|----------|----------|----------|---------|------|
| TAG-PT-001 | 添加患者标签 | 为患者添加标签 | POST /api/tags/patient/{empiId}/tags | ✅ 已完成 |
| TAG-PT-002 | 移除患者标签 | 移除患者的标签 | DELETE /api/tags/patient/{empiId}/tags/{tagId} | ✅ 已完成 |
| TAG-PT-003 | 获取患者标签 | 获取患者的所有标签 | GET /api/tags/patient/{empiId}/tags | ✅ 已完成 |
| TAG-PT-004 | 获取患者标签画像 | 获取患者的标签画像 | GET /api/tags/patient/{empiId}/profile | ✅ 已完成 |
| TAG-PT-005 | 统计标签患者数 | 统计指定标签的患者数量 | GET /api/tags/{tagId}/count | ✅ 已完成 |

---

### 2.5 健康数据功能

#### 2.5.1 体检数据管理

| 功能编号 | 功能名称 | 功能描述 | API路径 | 状态 |
|----------|----------|----------|---------|------|
| HD-EXAM-001 | 按EMPI查询体检 | 获取患者的体检记录列表 | GET /api/health-data/exams/empi/{empiId} | ✅ 已完成 |
| HD-EXAM-002 | 按日期范围查询体检 | 获取指定日期范围的体检记录 | GET /api/health-data/exams | ✅ 已完成 |
| HD-EXAM-003 | 获取体检详情 | 根据ID获取体检详情 | GET /api/health-data/exams/{id} | ✅ 已完成 |
| HD-EXAM-004 | 创建体检记录 | 创建新体检记录 | POST /api/health-data/exams | ✅ 已完成 |
| HD-EXAM-005 | 更新体检记录 | 更新体检记录信息 | PUT /api/health-data/exams/{id} | ✅ 已完成 |
| HD-EXAM-006 | 删除体检记录 | 删除体检记录 | DELETE /api/health-data/exams/{id} | ✅ 已完成 |
| HD-EXAM-007 | 获取检查结果 | 获取体检的检查结果列表 | GET /api/health-data/exams/{examId}/exam-results | ✅ 已完成 |
| HD-EXAM-008 | 获取检验结果 | 获取体检的检验结果列表 | GET /api/health-data/exams/{examId}/lab-results | ✅ 已完成 |
| HD-EXAM-009 | 添加检查结果 | 添加检查结果记录 | POST /api/health-data/exams/exam-results | ✅ 已完成 |
| HD-EXAM-010 | 添加检验结果 | 添加检验结果记录 | POST /api/health-data/exams/lab-results | ✅ 已完成 |

#### 2.5.2 门诊诊疗管理

| 功能编号 | 功能名称 | 功能描述 | API路径 | 状态 |
|----------|----------|----------|---------|------|
| HD-VISIT-001 | 按EMPI查询门诊 | 获取患者的门诊就诊列表 | GET /api/health-data/visits/empi/{empiId} | ✅ 已完成 |
| HD-VISIT-002 | 按日期范围查询门诊 | 获取指定日期范围的门诊记录 | GET /api/health-data/visits | ✅ 已完成 |
| HD-VISIT-003 | 获取门诊详情 | 根据ID获取门诊详情 | GET /api/health-data/visits/{id} | ✅ 已完成 |
| HD-VISIT-004 | 创建门诊记录 | 创建新门诊记录 | POST /api/health-data/visits | ✅ 已完成 |
| HD-VISIT-005 | 更新门诊记录 | 更新门诊记录信息 | PUT /api/health-data/visits/{id} | ✅ 已完成 |
| HD-VISIT-006 | 删除门诊记录 | 删除门诊记录 | DELETE /api/health-data/visits/{id} | ✅ 已完成 |
| HD-VISIT-007 | 获取诊断列表 | 获取门诊的诊断列表 | GET /api/health-data/visits/{visitId}/diagnoses | ✅ 已完成 |
| HD-VISIT-008 | 添加诊断 | 添加门诊诊断记录 | POST /api/health-data/visits/diagnoses | ✅ 已完成 |

#### 2.5.3 住院数据管理

| 功能编号 | 功能名称 | 功能描述 | API路径 | 状态 |
|----------|----------|----------|---------|------|
| HD-ADM-001 | 按EMPI查询住院 | 获取患者的住院记录列表 | GET /api/health-data/admissions/empi/{empiId} | ✅ 已完成 |
| HD-ADM-002 | 获取当前住院 | 获取患者当前住院记录 | GET /api/health-data/admissions/current/{empiId} | ✅ 已完成 |
| HD-ADM-003 | 获取住院详情 | 根据ID获取住院详情 | GET /api/health-data/admissions/{id} | ✅ 已完成 |
| HD-ADM-004 | 创建住院记录 | 创建新住院记录 | POST /api/health-data/admissions | ✅ 已完成 |
| HD-ADM-005 | 出院操作 | 患者出院处理 | POST /api/health-data/admissions/{id}/discharge | ✅ 已完成 |

#### 2.5.4 统计功能

| 功能编号 | 功能名称 | 功能描述 | API路径 | 状态 |
|----------|----------|----------|---------|------|
| HD-STAT-001 | 健康数据统计 | 获取体检、门诊、住院统计数据 | GET /api/health-data/statistics | ✅ 已完成 |

---

### 2.6 AI标签功能

#### 2.6.1 AI模型管理

| 功能编号 | 功能名称 | 功能描述 | API路径 | 状态 |
|----------|----------|----------|---------|------|
| AI-MODEL-001 | 获取所有AI模型 | 获取所有AI标签模型列表 | GET /api/dict/ai-model | ✅ 已完成 |
| AI-MODEL-002 | 按类型查询模型 | 获取指定类型的AI模型 | GET /api/dict/ai-model/type/{modelType} | ✅ 已完成 |
| AI-MODEL-003 | 创建AI模型 | 创建新AI标签模型 | POST /api/dict/ai-model | ✅ 已完成 |
| AI-MODEL-004 | 更新AI模型 | 更新AI模型信息 | PUT /api/dict/ai-model/{id} | ✅ 已完成 |
| AI-MODEL-005 | 删除AI模型 | 删除AI模型 | DELETE /api/dict/ai-model/{id} | ✅ 已完成 |
| AI-MODEL-006 | 按编码查询模型 | 根据模型编码获取详情 | GET /api/dict/ai-model/code/{modelCode} | ✅ 已完成 |

#### 2.6.2 AI任务管理

| 功能编号 | 功能名称 | 功能描述 | API路径 | 状态 |
|----------|----------|----------|---------|------|
| AI-TASK-001 | 按模型查询任务 | 获取指定模型的AI任务列表 | GET /api/dict/ai-task/model/{modelId} | ✅ 已完成 |
| AI-TASK-002 | 获取待处理任务 | 获取待处理的AI任务列表 | GET /api/dict/ai-task/pending | ✅ 已完成 |
| AI-TASK-003 | 创建AI任务 | 创建新AI标签任务 | POST /api/dict/ai-task | ✅ 已完成 |
| AI-TASK-004 | 更新任务状态 | 更新AI任务状态 | PUT /api/dict/ai-task/{id}/status | ✅ 已完成 |
| AI-TASK-005 | 取消AI任务 | 取消AI任务 | POST /api/dict/ai-task/{id}/cancel | ✅ 已完成 |

---

## 三、功能统计

### 3.1 按模块统计

| 模块 | 功能数量 | 完成数量 | 完成率 |
|------|----------|----------|--------|
| EMPI患者主索引 | 10 | 10 | 100% |
| 患者档案管理 | 16 | 16 | 100% |
| 慢病档案管理 | 6 | 6 | 100% |
| 随访管理 | 4 | 4 | 100% |
| 科室字典 | 6 | 6 | 100% |
| 员工字典 | 6 | 6 | 100% |
| 诊断字典 | 4 | 4 | 100% |
| 手术字典 | 3 | 3 | 100% |
| 检查项目字典 | 8 | 8 | 100% |
| 检验项目字典 | 9 | 9 | 100% |
| 药品字典 | 10 | 10 | 100% |
| 标签分类管理 | 3 | 3 | 100% |
| 标签定义管理 | 5 | 5 | 100% |
| 标签规则管理 | 5 | 5 | 100% |
| 患者标签管理 | 5 | 5 | 100% |
| 体检数据管理 | 10 | 10 | 100% |
| 门诊诊疗管理 | 8 | 8 | 100% |
| 住院数据管理 | 5 | 5 | 100% |
| 健康数据统计 | 1 | 1 | 100% |
| AI模型管理 | 6 | 6 | 100% |
| AI任务管理 | 5 | 5 | 100% |
| **总计** | **130** | **130** | **100%** |

### 3.2 按功能类型统计

| 功能类型 | 数量 | 占比 |
|----------|------|------|
| 查询类API | 52 | 40% |
| 创建类API | 30 | 23% |
| 更新类API | 26 | 20% |
| 删除类API | 12 | 9% |
| 操作类API | 10 | 8% |
| **总计** | **130** | **100%** |

---

## 四、API接口汇总

### 4.1 患者管理API

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/empi | 创建EMPI |
| GET | /api/empi/{empiId} | 查询EMPI |
| GET | /api/empi/by-idcard | 按身份证查询 |
| GET | /api/empi/by-phone | 按手机号查询 |
| POST | /api/empi/match | 匹配或创建EMPI |
| POST | /api/empi/find-matches | 查找潜在匹配 |
| POST | /api/empi/merge | 合并EMPI |
| POST | /api/empi/rollback/{mergeLogId} | 回滚合并 |
| GET | /api/empi/search | 搜索EMPI |
| GET | /api/empi/detail/{empiId} | EMPI详情 |
| POST | /management/patients | 创建患者 |
| PUT | /management/patients/{id} | 更新患者 |
| GET | /management/patients/{id} | 获取患者详情 |
| GET | /management/patients/no/{patientNo} | 按编号查询 |
| GET | /management/patients/search | 搜索患者 |
| GET | /management/patients/status/{status} | 按状态查询 |
| GET | /management/patients/risk/{riskLevel} | 按风险等级查询 |
| PATCH | /management/patients/{id}/status | 更新状态 |
| PATCH | /management/patients/{id}/risk-level | 更新风险等级 |
| PATCH | /management/patients/{patientId}/doctor/{doctorId} | 分配医生 |
| PATCH | /management/patients/{patientId}/nurse/{nurseId} | 分配护士 |
| POST | /management/patients/{patientId}/tags | 添加标签 |
| DELETE | /management/patients/{patientId}/tags | 移除标签 |
| DELETE | /management/patients/{id} | 删除患者 |
| GET | /management/patients/statistics | 患者统计 |
| GET | /management/patients/generate-no | 生成编号 |

### 4.2 慢病管理API

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /management/chronic | 创建慢病档案 |
| GET | /management/chronic/{id} | 获取慢病档案详情 |
| GET | /management/chronic/patient/{patientId} | 获取患者慢病列表 |
| PUT | /management/chronic/{id} | 更新慢病档案 |
| PATCH | /management/chronic/{id}/status | 更新慢病状态 |
| GET | /management/chronic/follow-up/pending | 待随访列表 |
| POST | /management/chronic/{chronicId}/follow-ups | 创建随访记录 |
| GET | /management/chronic/{chronicId}/follow-ups | 获取随访记录 |
| GET | /management/chronic/patient/{patientId}/follow-ups | 获取患者随访记录 |
| GET | /management/chronic/statistics | 慢病统计 |

### 4.3 数据字典API

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/dict/departments | 获取所有科室 |
| GET | /api/dict/departments/tree | 获取科室树 |
| GET | /api/dict/departments/clinical | 获取临床科室 |
| POST | /api/dict/departments | 创建科室 |
| PUT | /api/dict/departments/{id} | 更新科室 |
| DELETE | /api/dict/departments/{id} | 删除科室 |
| GET | /api/dict/staff | 获取所有员工 |
| GET | /api/dict/staff/department/{departmentId} | 按科室查询员工 |
| GET | /api/dict/staff/type/{staffType} | 按类型查询员工 |
| POST | /api/dict/staff | 创建员工 |
| PUT | /api/dict/staff/{id} | 更新员工 |
| DELETE | /api/dict/staff/{id} | 删除员工 |
| GET | /api/dict/diagnosis/search | 搜索诊断 |
| GET | /api/dict/diagnosis/chapter/{chapter} | 按章节查询诊断 |
| GET | /api/dict/diagnosis/chronic | 获取慢病诊断 |
| GET | /api/dict/diagnosis/{icdCode} | 按编码查询诊断 |
| GET | /api/dict/operation/search | 搜索手术 |
| GET | /api/dict/operation/level/{level} | 按级别查询手术 |
| GET | /api/dict/operation/{opCode} | 按编码查询手术 |
| GET | /api/dict/exam | 获取所有检查项目 |
| GET | /api/dict/exam/category/{category} | 按分类查询检查 |
| GET | /api/dict/exam/search | 搜索检查项目 |
| GET | /api/dict/exam/categories | 获取检查分类 |
| POST | /api/dict/exam | 创建检查项目 |
| PUT | /api/dict/exam/{id} | 更新检查项目 |
| DELETE | /api/dict/exam/{id} | 删除检查项目 |
| GET | /api/dict/exam/code/{examCode} | 按编码查询检查 |
| GET | /api/dict/lab | 获取所有检验项目 |
| GET | /api/dict/lab/category/{category} | 按分类查询检验 |
| GET | /api/dict/lab/search | 搜索检验项目 |
| GET | /api/dict/lab/categories | 获取检验分类 |
| POST | /api/dict/lab | 创建检验项目 |
| PUT | /api/dict/lab/{id} | 更新检验项目 |
| DELETE | /api/dict/lab/{id} | 删除检验项目 |
| GET | /api/dict/lab/code/{labCode} | 按编码查询检验 |
| GET | /api/dict/lab/loinc/{loincCode} | 按LOINC编码查询 |
| GET | /api/dict/drug | 获取所有药品 |
| GET | /api/dict/drug/category/{category} | 按分类查询药品 |
| GET | /api/dict/drug/search | 搜索药品 |
| GET | /api/dict/drug/categories | 获取药品分类 |
| GET | /api/dict/drug/otc | 获取OTC药品 |
| GET | /api/dict/drug/antibiotics | 获取抗生素 |
| POST | /api/dict/drug | 创建药品 |
| PUT | /api/dict/drug/{id} | 更新药品 |
| DELETE | /api/dict/drug/{id} | 删除药品 |
| GET | /api/dict/drug/code/{drugCode} | 按编码查询药品 |

### 4.4 标签管理API

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/tags/categories | 获取所有标签分类 |
| GET | /api/tags/categories/tree | 获取分类树 |
| POST | /api/tags/categories | 创建分类 |
| GET | /api/tags | 获取所有标签 |
| GET | /api/tags/category/{categoryId} | 按分类查询标签 |
| POST | /api/tags | 创建标签 |
| GET | /api/tags/{tagId}/values | 获取标签值域 |
| POST | /api/tags/{tagId}/values | 创建标签值 |
| GET | /api/tags/rules | 获取所有规则 |
| GET | /api/tags/rules/auto | 获取自动执行规则 |
| POST | /api/tags/rules | 创建规则 |
| POST | /api/tags/rules/{ruleId}/execute | 执行规则 |
| POST | /api/tags/rules/execute-all | 执行所有自动规则 |
| POST | /api/tags/patient/{empiId}/tags | 添加患者标签 |
| DELETE | /api/tags/patient/{empiId}/tags/{tagId} | 移除患者标签 |
| GET | /api/tags/patient/{empiId}/tags | 获取患者标签 |
| GET | /api/tags/patient/{empiId}/profile | 获取患者标签画像 |
| GET | /api/tags/{tagId}/count | 统计标签患者数 |

### 4.5 健康数据API

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/health-data/exams/empi/{empiId} | 按EMPI查询体检 |
| GET | /api/health-data/exams | 按日期范围查询体检 |
| GET | /api/health-data/exams/{id} | 获取体检详情 |
| POST | /api/health-data/exams | 创建体检记录 |
| PUT | /api/health-data/exams/{id} | 更新体检记录 |
| DELETE | /api/health-data/exams/{id} | 删除体检记录 |
| GET | /api/health-data/exams/{examId}/exam-results | 获取检查结果 |
| GET | /api/health-data/exams/{examId}/lab-results | 获取检验结果 |
| POST | /api/health-data/exams/exam-results | 添加检查结果 |
| POST | /api/health-data/exams/lab-results | 添加检验结果 |
| GET | /api/health-data/visits/empi/{empiId} | 按EMPI查询门诊 |
| GET | /api/health-data/visits | 按日期范围查询门诊 |
| GET | /api/health-data/visits/{id} | 获取门诊详情 |
| POST | /api/health-data/visits | 创建门诊记录 |
| PUT | /api/health-data/visits/{id} | 更新门诊记录 |
| DELETE | /api/health-data/visits/{id} | 删除门诊记录 |
| GET | /api/health-data/visits/{visitId}/diagnoses | 获取诊断列表 |
| POST | /api/health-data/visits/diagnoses | 添加诊断 |
| GET | /api/health-data/admissions/empi/{empiId} | 按EMPI查询住院 |
| GET | /api/health-data/admissions/current/{empiId} | 获取当前住院 |
| GET | /api/health-data/admissions/{id} | 获取住院详情 |
| POST | /api/health-data/admissions | 创建住院记录 |
| POST | /api/health-data/admissions/{id}/discharge | 出院操作 |
| GET | /api/health-data/statistics | 健康数据统计 |

### 4.6 AI标签API

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/dict/ai-model | 获取所有AI模型 |
| GET | /api/dict/ai-model/type/{modelType} | 按类型查询模型 |
| POST | /api/dict/ai-model | 创建AI模型 |
| PUT | /api/dict/ai-model/{id} | 更新AI模型 |
| DELETE | /api/dict/ai-model/{id} | 删除AI模型 |
| GET | /api/dict/ai-model/code/{modelCode} | 按编码查询模型 |
| GET | /api/dict/ai-task/model/{modelId} | 按模型查询任务 |
| GET | /api/dict/ai-task/pending | 获取待处理任务 |
| POST | /api/dict/ai-task | 创建AI任务 |
| PUT | /api/dict/ai-task/{id}/status | 更新任务状态 |
| POST | /api/dict/ai-task/{id}/cancel | 取消AI任务 |

---

## 五、前端页面

### 5.1 页面列表

| 页面名称 | 路由路径 | 文件路径 | 状态 |
|----------|----------|----------|------|
| 患者管理 | /patient-management | views/PatientManagement.vue | ✅ 已完成 |
| 慢病管理 | /chronic-management | views/ChronicManagement.vue | ✅ 已完成 |
| 术语管理 | /terminology | views/TerminologyManagement.vue | ✅ 已完成 |
| 标签管理 | /tag-management | views/TagManagement.vue | ✅ 已完成 |
| EMPI管理 | /empi-management | views/EmpiManagement.vue | ✅ 已完成 |
| 诊断字典 | /diagnosis-dictionary | views/DiagnosisDictionary.vue | ✅ 已完成 |
| 手术字典 | /operation-dictionary | views/OperationDictionary.vue | ✅ 已完成 |
| 体检数据 | /health-exam | views/HealthExamPage.vue | ✅ 已完成 |

### 5.2 业务组件

| 组件名称 | 文件路径 | 说明 |
|----------|----------|------|
| PatientInfoCard | components/business/PatientInfoCard.vue | 患者信息卡片组件 |
| ExamResultItem | components/business/ExamResultItem.vue | 检查检验结果项组件 |
| FollowUpTimeline | components/business/FollowUpTimeline.vue | 随访时间线组件 |
| ChronicDiseaseTag | components/business/ChronicDiseaseTag.vue | 慢病标签组件 |

---

## 六、数据库表

### 6.1 核心表列表

| 表名 | 说明 | 记录数 |
|------|------|--------|
| patients | 患者信息表 | - |
| patient_visits | 患者就诊记录表 | - |
| chronic_disease_records | 慢病档案表 | - |
| follow_up_records | 随访记录表 | - |
| chronic_monitoring_data | 慢病监测数据表 | - |
| terminology_categories | 术语分类表 | 6 |
| terminologies | 术语表 | - |
| tag_categories | 标签分类表 | 5 |
| tags | 标签表 | 11+ |
| entity_tags | 标签关联表 | - |
| departments | 科室表 | 8+ |
| medical_staff | 医护人员表 | - |
| empi_master | EMPI主索引表 | - |
| empi_cross_reference | EMPI交叉索引表 | - |
| empi_match_rules | EMPI匹配规则表 | - |
| empi_merge_log | EMPI合并日志表 | - |
| patient_tags | 患者标签关联表 | - |
| dict_department | 科室字典表 | - |
| dict_staff | 员工字典表 | - |
| dict_diagnosis_icd10 | ICD-10诊断字典表 | 20000+ |
| dict_operation_icd9 | ICD-9手术字典表 | - |
| dict_exam_item | 检查项目字典表 | - |
| dict_lab_item | 检验项目字典表 | - |
| dict_drug | 药品字典表 | - |
| dict_tag | 标签字典表 | - |
| dict_tag_category | 标签分类字典表 | - |
| dict_tag_value | 标签值字典表 | - |
| tag_rules | 标签规则表 | - |
| tag_rule_conditions | 标签规则条件表 | - |
| health_exam | 体检记录表 | - |
| health_exam_exam_result | 检查结果表 | - |
| health_exam_lab_result | 检验结果表 | - |
| outpatient_visit | 门诊就诊表 | - |
| outpatient_diagnosis | 门诊诊断表 | - |
| inpatient_admission | 住院记录表 | - |
| ai_tag_model | AI标签模型表 | - |
| ai_tag_task | AI标签任务表 | - |

---

## 七、版本记录

| 版本 | 日期 | 说明 |
|------|------|------|
| v1.0 | 2026-02-22 | 初始版本，完整功能列表 |

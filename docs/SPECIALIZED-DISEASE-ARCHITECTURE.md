# 专病管理组件化架构设计

**创建时间**: 2026-03-19 22:40  
**设计者**: 主指挥官  
**版本**: v1.0

---

## 一、背景分析

### 1.1 当前系统中的专病类型

根据数据库统计，系统当前管理以下11种慢性疾病：

| 疾病名称 | 英文代码 | 分类 | 临床指南来源 |
|---------|---------|------|------------|
| 高血压病 | HYPERTENSION | 心血管 | 中国高血压防治指南(2024) |
| 原发性高血压 | PRIMARY_HYPERTENSION | 心血管 | 中国高血压防治指南(2024) |
| 2型糖尿病 | TYPE2_DIABETES | 内分泌 | 中国2型糖尿病防治指南(2024) |
| 糖尿病 | DIABETES | 内分泌 | 中国糖尿病防治指南(2024) |
| 糖尿病合并高血压 | DIABETES_HYPERTENSION | 复合疾病 | 多指南综合 |
| 高血压合并冠心病 | HYPERTENSION_CHD | 复合疾病 | 多指南综合 |
| 高血压合并糖尿病 | HYPERTENSION_DIABETES | 复合疾病 | 多指南综合 |
| 冠心病 | CHD | 心血管 | 中国冠心病防治指南(2024) |
| 脑梗死 | CEREBRAL_INFARCTION | 脑血管 | 中国急性缺血性脑卒中诊治指南(2024) |
| 慢性阻塞性肺疾病 | COPD | 呼吸 | 中国慢阻肺诊治指南(2024) |
| 慢阻肺 | COPD_ABBR | 呼吸 | 中国慢阻肺诊治指南(2024) |

### 1.2 问题分析

**当前问题**:
1. ❌ 所有疾病使用统一的页面模板，无法体现专病特色
2. ❌ 缺乏临床指南的支撑，随访内容不专业
3. ❌ 不同疾病的评估指标、监测频率、随访内容不一致
4. ❌ 无法根据疾病特点提供个性化管理方案

**目标**:
1. ✅ 设计可扩展的组件化架构
2. ✅ 每种专病有独立的临床指南映射
3. ✅ 支持灵活的组件配置和扩展
4. ✅ 提供专业的疾病管理功能

---

## 二、架构设计

### 2.1 整体架构

```
┌─────────────────────────────────────────────────────────────┐
│                   专病管理系统架构                            │
├─────────────────────────────────────────────────────────────┤
│  展示层 (Presentation Layer)                                │
│  ├─ 专病列表页 (DiseaseList.vue)                            │
│  ├─ 专病详情页 (DiseaseDetail.vue)                          │
│  └─ 专病组件库 (SpecializedComponents/)                     │
│     ├─ 通用组件 (Common/)                                   │
│     │  ├─ 基础信息组件 (BasicInfoCard.vue)                  │
│     │  ├─ 随访记录组件 (FollowUpRecords.vue)                │
│     │  ├─ 用药记录组件 (MedicationRecords.vue)              │
│     │  └─ 检查检验组件 (LabResults.vue)                     │
│     ├─ 专病组件 (Specialized/)                              │
│     │  ├─ 高血压组件 (Hypertension/)                        │
│     │  │  ├─ 血压监测 (BloodPressureMonitor.vue)            │
│     │  │  ├─ 心血管风险评估 (CardiovascularRisk.vue)        │
│     │  │  └─ 降压方案调整 (AntihypertensivePlan.vue)        │
│     │  ├─ 糖尿病组件 (Diabetes/)                            │
│     │  │  ├─ 血糖监测 (BloodGlucoseMonitor.vue)             │
│     │  │  ├─ 并发症筛查 (ComplicationScreening.vue)         │
│     │  │  └─ 饮食运动方案 (DietExercisePlan.vue)            │
│     │  ├─ 冠心病组件 (CHD/)                                 │
│     │  │  ├─ 心电图监测 (ECGMonitor.vue)                    │
│     │  │  ├─ 心绞痛评估 (AnginaAssessment.vue)              │
│     │  │  └─ 冠脉介入记录 (PCIRecords.vue)                  │
│     │  ├─ 脑梗死组件 (Stroke/)                              │
│     │  │  ├─ 神经功能评估 (NeurologicalAssessment.vue)      │
│     │  │  ├─ 康复训练记录 (RehabilitationRecords.vue)       │
│     │  │  └─ 二级预防方案 (SecondaryPrevention.vue)         │
│     │  └─ 慢阻肺组件 (COPD/)                                │
│     │     ├─ 肺功能监测 (LungFunctionMonitor.vue)           │
│     │     ├─ 急性加重评估 (ExacerbationAssessment.vue)      │
│     │     └─ 呼吸康复方案 (RespiratoryRehab.vue)            │
│     └─ 复合疾病组件 (Composite/)                            │
│        ├─ 多病共存评估 (MultimorbidityAssessment.vue)       │
│        └─ 用药冲突检测 (DrugInteractionChecker.vue)         │
├─────────────────────────────────────────────────────────────┤
│  业务逻辑层 (Business Logic Layer)                          │
│  ├─ 专病服务接口 (SpecializedDiseaseService)                │
│  ├─ 临床指南引擎 (ClinicalGuidelineEngine)                  │
│  ├─ 评估计算引擎 (AssessmentCalculator)                     │
│  └─ 风险预警引擎 (RiskAlertEngine)                          │
├─────────────────────────────────────────────────────────────┤
│  数据层 (Data Layer)                                        │
│  ├─ 专病数据表 (specialized_disease_*)                      │
│  ├─ 临床指南库 (clinical_guidelines)                        │
│  ├─ 评估量表库 (assessment_scales)                          │
│  └─ 组件配置库 (component_configs)                          │
└─────────────────────────────────────────────────────────────┘
```

### 2.2 组件设计原则

**1. 可复用性 (Reusability)**
- 通用组件可在不同专病间复用
- 组件接口标准化，便于扩展

**2. 可配置性 (Configurability)**
- 通过配置文件定义专病组件组合
- 支持动态加载和卸载组件

**3. 可扩展性 (Extensibility)**
- 新增专病只需添加专用组件
- 不影响现有专病功能

**4. 临床指南驱动 (Guideline-Driven)**
- 组件功能基于临床指南设计
- 随访频率、评估指标遵循指南要求

---

## 三、核心组件设计

### 3.1 通用组件 (Common Components)

#### 3.1.1 基础信息组件 (BasicInfoCard.vue)

```typescript
interface BasicInfoProps {
  patientId: string
  diseaseType: string
  diagnosisDate: Date
  severity: 'mild' | 'moderate' | 'severe'
  status: 'active' | 'controlled' | 'remission'
  primaryDoctor: string
  primaryNurse: string
}
```

**功能**:
- 显示患者基本信息
- 疾病诊断信息
- 主治医生和护士
- 疾病状态标签

#### 3.1.2 随访记录组件 (FollowUpRecords.vue)

```typescript
interface FollowUpRecord {
  id: string
  date: Date
  type: 'outpatient' | 'phone' | 'wechat' | 'home_visit'
  content: string
  nextFollowUpDate: Date
  attachments: Attachment[]
}
```

**功能**:
- 随访记录列表
- 新增/编辑随访
- 随访提醒
- 随访统计

#### 3.1.3 用药记录组件 (MedicationRecords.vue)

```typescript
interface MedicationRecord {
  id: string
  drugName: string
  dosage: string
  frequency: string
  startDate: Date
  endDate?: Date
  prescribedBy: string
  status: 'active' | 'discontinued' | 'completed'
}
```

**功能**:
- 当前用药列表
- 用药历史记录
- 用药提醒
- 用药依从性分析

#### 3.1.4 检查检验组件 (LabResults.vue)

```typescript
interface LabResult {
  id: string
  testDate: Date
  testType: string
  results: TestResult[]
  abnormalItems: string[]
  report?: Attachment
}
```

**功能**:
- 检查检验记录
- 异常结果标记
- 趋势图表
- 报告附件

### 3.2 专病组件 (Specialized Components)

#### 3.2.1 高血压专病组件

**组件1: 血压监测 (BloodPressureMonitor.vue)**

```typescript
interface BloodPressureRecord {
  id: string
  measureTime: Date
  systolic: number // 收缩压
  diastolic: number // 舒张压
  heartRate?: number
  measurePosition: 'sitting' | 'supine' | 'standing'
  arm: 'left' | 'right'
  notes?: string
}
```

**功能**:
- 血压记录列表
- 血压趋势图（日/周/月）
- 血压达标率统计
- 血压变异性分析
- 24小时动态血压报告

**临床指南依据**:
- 家庭血压 ≥135/85 mmHg 为高血压
- 诊室血压 ≥140/90 mmHg 为高血压
- 控制目标：&lt;130/80 mmHg（一般患者）
- 控制目标：&lt;140/90 mmHg（老年人）

**组件2: 心血管风险评估 (CardiovascularRisk.vue)**

```typescript
interface CardiovascularRiskAssessment {
  id: string
  assessmentDate: Date
  age: number
  gender: 'male' | 'female'
  smoking: boolean
  diabetes: boolean
  totalCholesterol: number
  hdlCholesterol: number
  systolicBP: number
  riskScore: number // 10年心血管风险
  riskLevel: 'low' | 'moderate' | 'high' | 'very_high'
}
```

**功能**:
- 心血管风险计算（采用中国Chart模型）
- 风险分层展示
- 风险因素分析
- 干预建议生成

**临床指南依据**:
- 低危：10年风险 &lt;5%
- 中危：10年风险 5%-9%
- 高危：10年风险 ≥10%
- 很高危：10年风险 ≥20% 或已患CVD

**组件3: 降压方案调整 (AntihypertensivePlan.vue)**

```typescript
interface AntihypertensivePlan {
  id: string
  currentMedications: Medication[]
  targetBP: { systolic: number; diastolic: number }
  adjustmentHistory: PlanAdjustment[]
  sideEffects: string[]
  contraindications: string[]
  recommendations: string[]
}
```

**功能**:
- 当前降压方案展示
- 血压控制情况分析
- 方案调整建议（基于指南）
- 药物相互作用检查
- 不良反应记录

**临床指南依据**:
- A+C 或 A+D 联合用药推荐
- 特殊人群用药原则（老年、糖尿病、肾病）
- 药物调整时机和方案

#### 3.2.2 糖尿病专病组件

**组件1: 血糖监测 (BloodGlucoseMonitor.vue)**

```typescript
interface BloodGlucoseRecord {
  id: string
  measureTime: Date
  measureType: 'fasting' | 'postprandial' | 'random' | 'bedtime'
  glucoseValue: number
  unit: 'mmol/L' | 'mg/dL'
  mealInfo?: string
  exerciseInfo?: string
  notes?: string
}
```

**功能**:
- 血糖记录列表（空腹、餐后、睡前）
- 血糖趋势图
- 血糖达标率统计
- 低血糖事件记录
- HbA1c趋势图

**临床指南依据**:
- 空腹血糖控制目标：4.4-7.0 mmol/L
- 餐后2小时血糖：&lt;10.0 mmol/L
- HbA1c目标：&lt;7.0%（一般患者）
- HbA1c目标：&lt;8.0%（老年人）

**组件2: 并发症筛查 (ComplicationScreening.vue)**

```typescript
interface ComplicationScreening {
  id: string
  screeningDate: Date
  screeningType: 'retinopathy' | 'nephropathy' | 'neuropathy' | 'foot' | 'cardiovascular'
  result: 'normal' | 'abnormal' | 'suspected'
  details: string
  nextScreeningDate: Date
  recommendations: string[]
}
```

**功能**:
- 糖尿病视网膜病变筛查
- 糖尿病肾病筛查（尿微量白蛋白、eGFR）
- 糖尿病周围神经病变筛查
- 糖尿病足筛查
- 心血管并发症筛查
- 筛查提醒和计划

**临床指南依据**:
- 视网膜病变：每年眼底检查
- 肾病：每6-12个月检测尿微量白蛋白、血肌酐
- 神经病变：每年神经功能评估
- 糖尿病足：每年足部检查

**组件3: 饮食运动方案 (DietExercisePlan.vue)**

```typescript
interface DietExercisePlan {
  id: string
  dietPlan: {
    dailyCalories: number
    carbohydrateRatio: number
    proteinRatio: number
    fatRatio: number
    mealSchedule: MealSchedule[]
    foodRestrictions: string[]
  }
  exercisePlan: {
    exerciseType: string
    frequency: string
    duration: number
    intensity: 'low' | 'moderate' | 'high'
    precautions: string[]
  }
  adherence: number // 依从性评分
}
```

**功能**:
- 个性化饮食方案
- 碳水化合物计数
- 运动处方
- 血糖与饮食运动关联分析
- 依从性评估

**临床指南依据**:
- 每日总热量计算
- 碳水化合物占总热量50%-60%
- 每周至少150分钟中等强度有氧运动
- 避免久坐，每30分钟起身活动

#### 3.2.3 冠心病专病组件

**组件1: 心电图监测 (ECGMonitor.vue)**

```typescript
interface ECGRecord {
  id: string
  testDate: Date
  testType: 'resting' | 'dynamic' | 'holter'
  result: string
  abnormalities: string[]
  heartRate: number
  rhythm: string
  stChanges?: string
  report?: Attachment
}
```

**功能**:
- 心电图记录管理
- 心电图异常标记
- 动态心电图报告
- 心电图趋势对比
- ST段变化分析

**临床指南依据**:
- 静息心电图：每3-6个月复查
- 动态心电图：有症状时检查
- 运动心电图：评估心肌缺血

**组件2: 心绞痛评估 (AnginaAssessment.vue)**

```typescript
interface AnginaAssessment {
  id: string
  assessmentDate: Date
  ccssClass: 'I' | 'II' | 'III' | 'IV' // 加拿大心血管学会心绞痛分级
  frequency: number // 每周发作次数
  duration: number // 每次持续时间（分钟）
  triggers: string[]
  reliefMethods: string[]
  nitroglycerinUse: number // 硝酸甘油使用次数
  qualityOfLife: number // 生活质量评分
}
```

**功能**:
- 心绞痛发作记录
- CCSS分级评估
- 硝酸甘油使用统计
- 生活质量评估
- 风险分层

**临床指南依据**:
- CCSS I级：一般体力活动不引起心绞痛
- CCSS II级：日常体力活动稍受限
- CCSS III级：日常体力活动明显受限
- CCSS IV级：任何活动均可诱发，休息时也可发生

**组件3: 冠脉介入记录 (PCIRecords.vue)**

```typescript
interface PCIRecord {
  id: string
  procedureDate: Date
  hospital: string
  operator: string
  lesions: {
    vessel: 'LAD' | 'LCX' | 'RCA' | 'LM'
    location: string
    stenosis: number
    stentType: string
    stentSize: string
  }[]
  complications: string[]
  antiplateletTherapy: string[]
  followUpPlan: string
}
```

**功能**:
- PCI手术记录
- 支架信息管理
- 双联抗血小板治疗跟踪
- 术后随访提醒
- 复查计划

**临床指南依据**:
- 双联抗血小板治疗：阿司匹林+P2Y12抑制剂
- 药物支架：至少12个月DAPT
- 术后1、3、6、12个月复查

#### 3.2.4 脑梗死专病组件

**组件1: 神经功能评估 (NeurologicalAssessment.vue)**

```typescript
interface NeurologicalAssessment {
  id: string
  assessmentDate: Date
  nihssScore: number // NIH卒中量表评分
  glasgowComaScale: number // 格拉斯哥昏迷评分
  modifiedRankinScale: number // 改良Rankin量表
  barthelIndex: number // Barthel指数
  cognitiveFunction: 'normal' | 'mild' | 'moderate' | 'severe'
  neurologicalDeficits: string[]
}
```

**功能**:
- NIHSS评分记录
- 神经功能缺损评估
- 意识状态评估
- 日常生活能力评估
- 认知功能评估

**临床指南依据**:
- NIHSS：评估神经功能缺损严重程度
- mRS：评估功能结局
- BI：评估日常生活能力
- 定期评估：出院时、1月、3月、6月、12月

**组件2: 康复训练记录 (RehabilitationRecords.vue)**

```typescript
interface RehabilitationRecord {
  id: string
  recordDate: Date
  rehabilitationType: 'physical' | 'occupational' | 'speech' | 'cognitive'
  duration: number
  exercises: string[]
  progress: string
  therapist: string
  nextPlan: string
  videos?: Attachment[]
}
```

**功能**:
- 康复训练计划
- 训练记录和进度
- 康复视频上传
- 康复效果评估
- 家庭康复指导

**临床指南依据**:
- 早期康复：生命体征稳定后24-48小时开始
- 物理治疗：运动功能训练
- 作业治疗：日常生活能力训练
- 言语治疗：语言和吞咽功能训练

**组件3: 二级预防方案 (SecondaryPrevention.vue)**

```typescript
interface SecondaryPrevention {
  id: string
  antiplateletTherapy: {
    drug: string
    dosage: string
    duration: string
  }
  anticoagulation?: {
    drug: string
    dosage: string
    inr?: number
  }
  lipidManagement: {
    targetLDL: number
    currentLDL: number
    statin: string
  }
  bloodPressureControl: {
    targetBP: string
    currentBP: string
  }
  diabetesManagement?: {
    targetHbA1c: number
    currentHbA1c: number
  }
  lifestyleModifications: string[]
}
```

**功能**:
- 抗血小板治疗管理
- 抗凝治疗管理（房颤患者）
- 血脂管理
- 血压控制
- 血糖控制
- 生活方式干预

**临床指南依据**:
- 抗血小板：阿司匹林或氯吡格雷
- 抗凝：房颤患者CHA2DS2-VASc评分≥2分
- 降脂：LDL-C目标&lt;1.8 mmol/L
- 降压：&lt;140/90 mmHg
- 降糖：HbA1c&lt;7.0%

#### 3.2.5 慢阻肺专病组件

**组件1: 肺功能监测 (LungFunctionMonitor.vue)**

```typescript
interface LungFunctionTest {
  id: string
  testDate: Date
  fev1: number // 一秒用力呼气容积
  fvc: number // 用力肺活量
  fev1fvcRatio: number
  goldStage: 'I' | 'II' | 'III' | 'IV'
  symptoms: {
    mMRC: number // 改良英国医学研究学会呼吸困难量表
    catScore: number // COPD评估测试
  }
  exacerbations: number // 过去1年急性加重次数
}
```

**功能**:
- 肺功能检查记录
- GOLD分级评估
- 症状评估（mMRC、CAT）
- 急性加重风险评估
- 肺功能趋势图

**临床指南依据**:
- GOLD I级：FEV1 ≥80%预计值
- GOLD II级：50% ≤FEV1 &lt;80%预计值
- GOLD III级：30% ≤FEV1 &lt;50%预计值
- GOLD IV级：FEV1 &lt;30%预计值
- 高风险：过去1年≥2次急性加重或≥1次住院

**组件2: 急性加重评估 (ExacerbationAssessment.vue)**

```typescript
interface ExacerbationRecord {
  id: string
  onsetDate: Date
  severity: 'mild' | 'moderate' | 'severe'
  symptoms: string[]
  triggers: string[]
  treatment: {
    bronchodilators: boolean
    antibiotics: boolean
    systemicCorticosteroids: boolean
    oxygen: boolean
    hospitalization: boolean
    icu: boolean
  }
  duration: number
  recoveryDate?: Date
}
```

**功能**:
- 急性加重事件记录
- 严重程度评估
- 诱因分析
- 治疗方案记录
- 预防措施建议

**临床指南依据**:
- 轻度：仅需增加短效支气管扩张剂
- 中度：需要抗生素和/或口服激素
- 重度：需要住院或急诊治疗

**组件3: 呼吸康复方案 (RespiratoryRehab.vue)**

```typescript
interface RespiratoryRehabilitation {
  id: string
  startDate: Date
  exerciseTraining: {
    aerobic: { type: string; frequency: string; duration: number }
    resistance: { type: string; frequency: string; intensity: string }
  }
  breathingExercises: string[]
  nutritionalSupport: {
    currentBMI: number
    targetBMI: number
    dietaryRecommendations: string[]
  }
  smokingCessation: {
    smokingStatus: 'current' | 'former' | 'never'
    cessationDate?: Date
    cessationMethods: string[]
  }
  progress: {
    exerciseCapacity: number // 6分钟步行距离
    dyspneaImprovement: string
    qualityOfLife: number
  }
}
```

**功能**:
- 运动训练计划
- 呼吸训练指导
- 营养支持方案
- 戒烟干预
- 康复效果评估

**临床指南依据**:
- 运动训练：每周2-3次，每次20-30分钟
- 呼吸训练：缩唇呼吸、腹式呼吸
- 营养支持：BMI&lt;21需要营养干预
- 戒烟：最重要的干预措施

### 3.3 复合疾病组件 (Composite Components)

**组件: 多病共存评估 (MultimorbidityAssessment.vue)**

```typescript
interface MultimorbidityAssessment {
  id: string
  assessmentDate: Date
  diseases: {
    name: string
    severity: 'mild' | 'moderate' | 'severe'
    controlStatus: 'controlled' | 'uncontrolled'
  }[]
  diseaseInteractions: string[]
  medicationBurden: number // 用药负担评分
  polypharmacy: boolean // 多重用药（≥5种）
  carePriority: string[]
  integratedCarePlan: string
}
```

**功能**:
- 多病共存识别
- 疾病相互作用分析
- 用药负担评估
- 多重用药检测
- 整合型照护计划

**组件: 用药冲突检测 (DrugInteractionChecker.vue)**

```typescript
interface DrugInteraction {
  id: string
  checkDate: Date
  medications: Medication[]
  interactions: {
    severity: 'mild' | 'moderate' | 'severe' | 'contraindicated'
    drug1: string
    drug2: string
    interaction: string
    recommendation: string
  }[]
  duplicateTherapies: string[]
  doseAdjustments: string[]
}
```

**功能**:
- 药物相互作用检测
- 重复用药检测
- 剂量调整建议
- 不良反应预测
- 处方优化建议

---

## 四、数据库设计

### 4.1 专病配置表 (specialized_disease_configs)

```sql
CREATE TABLE specialized_disease_configs (
  id BIGSERIAL PRIMARY KEY,
  disease_code VARCHAR(50) NOT NULL UNIQUE,
  disease_name VARCHAR(200) NOT NULL,
  category VARCHAR(100),
  clinical_guideline VARCHAR(500),
  components JSONB, -- 组件配置
  follow_up_frequency VARCHAR(50),
  assessment_scales JSONB,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 4.2 组件注册表 (component_registry)

```sql
CREATE TABLE component_registry (
  id BIGSERIAL PRIMARY KEY,
  component_code VARCHAR(100) NOT NULL UNIQUE,
  component_name VARCHAR(200) NOT NULL,
  component_type VARCHAR(50), -- common, specialized, composite
  applicable_diseases TEXT[],
  props_schema JSONB,
  clinical_guideline_ref VARCHAR(500),
  version VARCHAR(20),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 4.3 临床指南库 (clinical_guidelines)

```sql
CREATE TABLE clinical_guidelines (
  id BIGSERIAL PRIMARY KEY,
  guideline_name VARCHAR(200) NOT NULL,
  disease_category VARCHAR(100),
  version VARCHAR(50),
  publish_date DATE,
  source VARCHAR(500),
  content JSONB,
  assessment_tools JSONB,
  medication_protocols JSONB,
  follow_up_protocols JSONB,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 4.4 专病评估量表 (disease_assessment_scales)

```sql
CREATE TABLE disease_assessment_scales (
  id BIGSERIAL PRIMARY KEY,
  scale_code VARCHAR(100) NOT NULL UNIQUE,
  scale_name VARCHAR(200) NOT NULL,
  applicable_diseases TEXT[],
  questions JSONB,
  scoring_rules JSONB,
  interpretation JSONB,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

---

## 五、技术实现方案

### 5.1 前端实现

#### 5.1.1 组件注册机制

```typescript
// src/components/specialized/register.ts
import type { Component } from 'vue'

interface ComponentConfig {
  code: string
  name: string
  component: Component
  props?: any
  diseases?: string[]
}

const componentRegistry = new Map<string, ComponentConfig>()

export function registerComponent(config: ComponentConfig) {
  componentRegistry.set(config.code, config)
}

export function getComponent(code: string) {
  return componentRegistry.get(code)
}

export function getDiseaseComponents(diseaseCode: string) {
  return Array.from(componentRegistry.values())
    .filter(config => 
      config.diseases?.includes(diseaseCode) || 
      config.diseases?.includes('*')
    )
}
```

#### 5.1.2 动态组件加载

```vue
<!-- src/views/management/DiseaseDetail.vue -->
<template>
  <div class="disease-detail">
    <el-tabs v-model="activeTab">
      <!-- 通用组件 -->
      <el-tab-pane 
        v-for="comp in commonComponents" 
        :key="comp.code"
        :label="comp.name"
        :name="comp.code"
      >
        <component 
          :is="comp.component" 
          v-bind="comp.props"
          :patient-id="patientId"
          :disease-id="diseaseId"
        />
      </el-tab-pane>
      
      <!-- 专病组件 -->
      <el-tab-pane 
        v-for="comp in specializedComponents" 
        :key="comp.code"
        :label="comp.name"
        :name="comp.code"
      >
        <component 
          :is="comp.component" 
          v-bind="comp.props"
          :patient-id="patientId"
          :disease-id="diseaseId"
        />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { getDiseaseComponents } from '@/components/specialized/register'

const props = defineProps<{
  patientId: string
  diseaseCode: string
  diseaseId: string
}>()

const activeTab = ref('basic-info')

const allComponents = computed(() => {
  return getDiseaseComponents(props.diseaseCode)
})

const commonComponents = computed(() => {
  return allComponents.value.filter(c => c.type === 'common')
})

const specializedComponents = computed(() => {
  return allComponents.value.filter(c => c.type === 'specialized')
})
</script>
```

### 5.2 后端实现

#### 5.2.1 专病服务接口

```java
// SpecializedDiseaseService.java
public interface SpecializedDiseaseService {
    // 获取专病配置
    DiseaseConfig getDiseaseConfig(String diseaseCode);
    
    // 获取组件列表
    List<ComponentConfig> getComponents(String diseaseCode);
    
    // 获取临床指南
    ClinicalGuideline getClinicalGuideline(String diseaseCode);
    
    // 执行评估计算
    AssessmentResult calculateAssessment(
        String diseaseCode, 
        String scaleCode, 
        Map<String, Object> params
    );
    
    // 生成随访计划
    FollowUpPlan generateFollowUpPlan(
        String diseaseCode, 
        String patientId,
        Date lastFollowUpDate
    );
    
    // 风险预警
    List<RiskAlert> checkRiskAlerts(String diseaseCode, String patientId);
}
```

#### 5.2.2 临床指南引擎

```java
// ClinicalGuidelineEngine.java
@Service
public class ClinicalGuidelineEngine {
    
    @Autowired
    private ClinicalGuidelineRepository guidelineRepository;
    
    /**
     * 根据临床指南生成随访计划
     */
    public FollowUpPlan generatePlan(String diseaseCode, Patient patient) {
        ClinicalGuideline guideline = guidelineRepository
            .findByDiseaseCode(diseaseCode);
        
        FollowUpPlan plan = new FollowUpPlan();
        
        // 根据指南设置随访频率
        plan.setFrequency(guideline.getFollowUpFrequency());
        
        // 根据指南设置检查项目
        plan.setRequiredTests(guideline.getRequiredTests());
        
        // 根据指南设置评估量表
        plan.setAssessmentScales(guideline.getAssessmentScales());
        
        return plan;
    }
    
    /**
     * 根据临床指南生成用药建议
     */
    public MedicationRecommendation recommendMedication(
        String diseaseCode, 
        Patient patient,
        AssessmentResult assessment
    ) {
        ClinicalGuideline guideline = guidelineRepository
            .findByDiseaseCode(diseaseCode);
        
        // 根据指南和评估结果生成用药建议
        return guideline.getMedicationProtocol()
            .generateRecommendation(patient, assessment);
    }
}
```

---

## 六、开发计划

### 6.1 第一阶段：架构搭建（2周）

**任务清单**:
1. 创建数据库表结构
2. 搭建组件注册机制
3. 实现动态组件加载
4. 开发通用组件（4个）
5. 编写临床指南引擎基础框架

### 6.2 第二阶段：核心专病组件开发（4周）

**任务清单**:
1. 高血压专病组件（3个）
2. 糖尿病专病组件（3个）
3. 冠心病专病组件（3个）
4. 脑梗死专病组件（3个）
5. 慢阻肺专病组件（3个）

### 6.3 第三阶段：复合疾病组件开发（2周）

**任务清单**:
1. 多病共存评估组件
2. 用药冲突检测组件
3. 整合型照护计划组件

### 6.4 第四阶段：集成测试和优化（2周）

**任务清单**:
1. 组件集成测试
2. 性能优化
3. 用户体验优化
4. 临床指南验证

---

## 七、验收标准

### 7.1 功能验收

1. ✅ 所有通用组件正常工作
2. ✅ 每种专病至少有3个专用组件
3. ✅ 组件可动态加载和配置
4. ✅ 临床指南正确映射到组件功能
5. ✅ 评估计算准确无误
6. ✅ 随访计划符合指南要求

### 7.2 性能验收

1. ✅ 页面加载时间 &lt;2秒
2. ✅ 组件切换流畅，无明显卡顿
3. ✅ 数据查询响应时间 &lt;500ms
4. ✅ 支持1000+并发用户

### 7.3 临床验收

1. ✅ 所有评估量表经过临床专家验证
2. ✅ 临床指南内容准确无误
3. ✅ 用药建议符合临床规范
4. ✅ 风险预警机制可靠有效

---

## 八、风险和应对

### 8.1 技术风险

**风险1**: 组件复杂度高，维护困难
**应对**: 
- 建立组件开发规范
- 使用TypeScript强类型约束
- 编写充分的单元测试

**风险2**: 临床指南更新频繁
**应对**:
- 设计灵活的配置机制
- 临床指南与代码分离
- 建立指南更新流程

### 8.2 临床风险

**风险1**: 临床指南理解偏差
**应对**:
- 邀请临床专家参与设计
- 建立临床审核机制
- 进行临床验证测试

**风险2**: 评估结果不准确
**应对**:
- 使用经过验证的评估量表
- 建立评估结果审核流程
- 提供人工修正机制

---

## 九、总结

本架构设计提供了专病管理组件化的完整方案，包括：

1. ✅ **可扩展的组件化架构** - 支持灵活的组件配置和扩展
2. ✅ **临床指南驱动** - 所有功能基于临床指南设计
3. ✅ **专业化的专病管理** - 每种疾病有独立的组件和功能
4. ✅ **标准化的开发流程** - 提供清晰的开发计划和验收标准

通过本架构的实施，系统将能够为不同专病患者提供专业、个性化的管理服务，提升医疗质量和患者体验。

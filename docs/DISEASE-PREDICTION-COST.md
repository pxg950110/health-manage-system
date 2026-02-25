# 慢病预测与医疗费用预估系统设计

## 文档信息

| 项目 | 内容 |
|------|------|
| 版本 | v1.0 |
| 日期 | 2026-02-26 |
| 分析师 | 需求分析师 |
| 模块 | 慢病预测 + 费用预估 |

---

## 一、功能概述

### 1.1 业务背景

| 背景 | 说明 |
|------|------|
| 慢病高发 | 慢性病已成为主要健康威胁 |
| 费用高昂 | 慢病治疗费用占医疗支出主要部分 |
| 预防为主 | 早期预测可降低发病率和费用 |
| 管理需求 | 需要科学预估费用，合理规划 |

### 1.2 功能目标

| 目标 | 说明 |
|------|------|
| 风险预测 | 预测未来患慢病的概率 |
| 费用预估 | 估算慢病管理的医疗费用 |
| 干预建议 | 提供降低风险的干预方案 |
| 费用对比 | 对比干预前后的费用差异 |

---

## 二、慢病风险预测

### 2.1 预测模型

#### 可预测的慢病类型

| 慢病 | 预测周期 | 主要风险因素 |
|------|----------|--------------|
| 2型糖尿病 | 5-10年 | 血糖、BMI、家族史、年龄 |
| 高血压 | 5-10年 | 血压、盐摄入、肥胖、压力 |
| 冠心病 | 10年 | 血脂、血压、吸烟、糖尿病 |
| 脑卒中 | 10年 | 高血压、房颤、糖尿病、年龄 |
| 慢阻肺 | 10年 | 吸烟、职业暴露、空气污染 |
| 肿瘤(部分) | 10年 | 家族史、生活习惯、环境 |

### 2.2 预测算法

#### 2型糖尿病风险预测

```typescript
interface DiabetesRiskInput {
  // 基本信息
  age: number
  gender: 'male' | 'female'
  
  // 体检指标
  fastingGlucose: number      // 空腹血糖 mmol/L
  bmi: number                 // 体重指数
  waistCircumference: number  // 腰围 cm
  systolicBP: number          // 收缩压 mmHg
  hdl: number                 // 高密度脂蛋白 mmol/L
  triglycerides: number       // 甘油三酯 mmol/L
  
  // 生活方式
  physicalActivity: 'low' | 'moderate' | 'high'
  dietQuality: 'poor' | 'average' | 'good'
  
  // 家族史
  familyHistory: boolean      // 一级亲属糖尿病史
  gestationalDiabetes: boolean // 妊娠糖尿病史(女性)
}

interface DiabetesRiskOutput {
  riskScore: number           // 风险评分 0-100
  riskLevel: 'low' | 'moderate' | 'high' | 'very_high'
  probability: number         // 10年发病概率 %
  contributingFactors: Factor[]
  recommendations: string[]
}

interface Factor {
  name: string
  value: any
  contribution: number        // 贡献度 0-100
  modifiable: boolean         // 是否可改变
}
```

#### 风险等级划分

| 等级 | 评分范围 | 10年概率 | 说明 |
|------|----------|----------|------|
| 低风险 | 0-20 | <5% | 保持健康生活方式 |
| 中低风险 | 21-40 | 5-10% | 定期监测 |
| 中高风险 | 41-60 | 10-20% | 加强干预 |
| 高风险 | 61-80 | 20-40% | 积极干预 |
| 极高风险 | 81-100 | >40% | 医疗干预 |

### 2.3 预测结果展示

```
┌─────────────────────────────────────────────────────────────┐
│  糖尿病风险预测报告                                         │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  风险评分                                                   │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  ████████████████████████░░░░░░░░░░░░░░░░░░░░░░░░░  │   │
│  │                    58分                              │   │
│  │  风险等级: 中高风险                                  │   │
│  │  10年发病概率: 15.2%                                 │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  主要风险因素                                               │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  BMI (28.5)          ████████████████░░░░  65%      │   │
│  │  家族史 (有)         █████████████░░░░░░░░  55%      │   │
│  │  空腹血糖 (6.2)      ████████████░░░░░░░░░  45%      │   │
│  │  运动量 (少)         ████████░░░░░░░░░░░░░  35%      │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  干预建议                                                   │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  ✅ 减重10%可降低风险25%                             │   │
│  │  ✅ 每周150分钟运动可降低风险30%                     │   │
│  │  ✅ 控制饮食可降低风险20%                            │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  [查看详细报告]  [制定干预计划]  [费用预估]                │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

---

## 三、医疗费用预估

### 3.1 费用模型

#### 费用构成

```
总医疗费用
├── 直接医疗费用
│   ├── 门诊费用
│   │   ├── 挂号费
│   │   ├── 检查费
│   │   ├── 检验费
│   │   └── 药品费
│   ├── 住院费用
│   │   ├── 床位费
│   │   ├── 护理费
│   │   ├── 手术费
│   │   └── 药品费
│   └── 药品费用
│       ├── 常规用药
│       └── 并发症用药
├── 间接费用
│   ├── 误工费用
│   ├── 护理费用
│   └── 交通费用
└── 并发症费用
    ├── 肾病透析
    ├── 视网膜病变
    ├── 心血管事件
    └── 足部溃疡
```

### 3.2 费用估算模型

```typescript
interface CostEstimation {
  // 基础信息
  diseaseType: string         // 疾病类型
  currentStage: string        // 当前分期
  patientAge: number
  lifeExpectancy: number      // 预期寿命
  
  // 年度费用
  annualCost: AnnualCost
  
  // 累计费用
  lifetimeCost: LifetimeCost
  
  // 费用对比
  costComparison: CostComparison
}

interface AnnualCost {
  // 直接医疗费用
  outpatient: number          // 门诊费用
  hospitalization: number     // 住院费用
  medication: number          // 药品费用
  examination: number         // 检查检验费用
  
  // 间接费用
  lostProductivity: number    // 误工费用
  caregiving: number          // 护理费用
  
  // 总计
  totalDirect: number
  totalIndirect: number
  total: number
}

interface LifetimeCost {
  // 无干预
  withoutIntervention: number
  // 有干预
  withIntervention: number
  // 节省费用
  savings: number
  // 节省比例
  savingsPercentage: number
}

interface CostComparison {
  // 不同风险等级的费用对比
  riskLevelCosts: {
    level: string
    annualCost: number
    lifetimeCost: number
  }[]
}
```

### 3.3 费用参考标准

#### 糖尿病年度费用参考

| 分期 | 年度费用(元) | 说明 |
|------|-------------|------|
| 前期/早期 | 3,000-8,000 | 门诊+基础药物 |
| 中期 | 8,000-20,000 | 门诊+药物+并发症筛查 |
| 晚期 | 20,000-100,000+ | 住院+透析+并发症治疗 |

#### 高血压年度费用参考

| 分级 | 年度费用(元) | 说明 |
|------|-------------|------|
| 1级 | 2,000-5,000 | 门诊+基础药物 |
| 2级 | 5,000-15,000 | 门诊+药物+定期检查 |
| 3级 | 15,000-50,000 | 住院+并发症治疗 |

### 3.4 费用预估页面

```
┌─────────────────────────────────────────────────────────────┐
│  医疗费用预估 - 糖尿病                                      │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  当前状态: 早期    预期管理年限: 30年                       │
│                                                             │
│  年度费用预估                                               │
│  ┌─────────────────────────────────────────────────────┐   │
│  │                                                     │   │
│  │  门诊费用      ████████████████████░░░░░  ¥4,500   │   │
│  │  药品费用      █████████████████████████░  ¥6,000  │   │
│  │  检查检验      ████████████░░░░░░░░░░░░░░  ¥2,000  │   │
│  │  住院费用      ████░░░░░░░░░░░░░░░░░░░░░░  ¥0      │   │
│  │                                                     │   │
│  │  年度总计: ¥12,500                                  │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  累计费用预估 (30年)                                        │
│  ┌─────────────────────────────────────────────────────┐   │
│  │                                                     │   │
│  │  无干预:      ¥850,000                              │   │
│  │  积极干预:    ¥420,000                              │   │
│  │  ─────────────────────────────                      │   │
│  │  可节省:      ¥430,000 (50.6%)                      │   │
│  │                                                     │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  费用构成饼图                                               │
│  ┌─────────────────────────────────────────────────────┐   │
│  │           ╭──────╮                                  │   │
│  │          /  药品  \     48%                         │   │
│  │         │  门诊   │    36%                          │   │
│  │          \  检查 /     16%                          │   │
│  │           ╰──────╯                                  │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  [详细费用明细]  [干预方案]  [导出报告]                    │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

---

## 四、干预方案与费用对比

### 4.1 干预方案设计

```typescript
interface InterventionPlan {
  id: string
  diseaseType: string
  targetRiskReduction: number  // 目标风险降低比例
  
  // 生活方式干预
  lifestyle: LifestyleIntervention
  
  // 医疗干预
  medical: MedicalIntervention
  
  // 费用影响
  costImpact: CostImpact
}

interface LifestyleIntervention {
  diet: {
    type: string
    description: string
    cost: number
    effectiveness: number      // 预期效果 0-100%
  }
  exercise: {
    type: string
    frequency: string
    cost: number
    effectiveness: number
  }
  weight: {
    targetLoss: number         // 目标减重 kg
    timeline: number           // 时间 月
    cost: number
    effectiveness: number
  }
}

interface MedicalIntervention {
  medications: {
    name: string
    dosage: string
    annualCost: number
    effectiveness: number
  }[]
  screenings: {
    type: string
    frequency: string
    annualCost: number
  }[]
}

interface CostImpact {
  interventionCost: number     // 干预成本
  savedMedicalCost: number     // 节省医疗费用
  netBenefit: number           // 净收益
  roi: number                  // 投资回报率
}
```

### 4.2 干预方案对比

```
┌─────────────────────────────────────────────────────────────┐
│  干预方案对比                                               │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  ┌─────────────┬─────────────┬─────────────┬─────────────┐ │
│  │   方案      │  最低成本   │  推荐方案   │  最佳效果   │ │
│  ├─────────────┼─────────────┼─────────────┼─────────────┤ │
│  │ 年度成本    │  ¥2,000    │  ¥5,000    │  ¥15,000   │ │
│  │ 风险降低    │  15%       │  35%       │  55%       │ │
│  │ 10年节省    │  ¥50,000   │  ¥120,000  │  ¥200,000  │ │
│  │ 投资回报    │  2.5倍     │  2.4倍     │  1.3倍     │ │
│  │             │            │            │            │ │
│  │ [选择]      │ [选择] ✓   │ [选择]     │            │ │
│  └─────────────┴─────────────┴─────────────┴─────────────┘ │
│                                                             │
│  推荐方案详情:                                              │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  1. 饮食调整: 低GI饮食，每日减少500卡路里           │   │
│  │  2. 运动计划: 每周150分钟中等强度运动                │   │
│  │  3. 体重管理: 目标减重10%                           │   │
│  │  4. 定期监测: 每3个月检测血糖                       │   │
│  │  5. 药物治疗: 二甲双胍(如需要)                      │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  [确认方案]  [自定义方案]                                   │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

---

## 五、API 接口设计

### 5.1 风险预测接口

```typescript
// 糖尿病风险预测
POST /api/ai/predict/diabetes
Request: {
  patientId: number
  useLatestExam: boolean       // 使用最新体检数据
  customInput?: DiabetesRiskInput
}
Response: {
  riskScore: number
  riskLevel: string
  probability: number
  factors: Factor[]
  recommendations: string[]
}

// 高血压风险预测
POST /api/ai/predict/hypertension

// 心血管风险预测
POST /api/ai/predict/cvd

// 综合风险预测
POST /api/ai/predict/comprehensive
Response: {
  predictions: {
    disease: string
    riskScore: number
    riskLevel: string
  }[]
  overallRisk: number
  primaryConcern: string
}
```

### 5.2 费用预估接口

```typescript
// 费用预估
POST /api/ai/cost/estimate
Request: {
  patientId: number
  diseaseType: string
  currentStage?: string
  projectionYears?: number
}
Response: CostEstimation

// 干预方案生成
POST /api/ai/intervention/generate
Request: {
  patientId: number
  diseaseType: string
  targetRiskReduction?: number
  budget?: number
}
Response: InterventionPlan[]

// 费用对比
POST /api/ai/cost/compare
Request: {
  patientId: number
  diseaseType: string
  scenarios: ('no_intervention' | 'minimal' | 'moderate' | 'aggressive')[]
}
Response: {
  scenarios: {
    name: string
    annualCost: number
    lifetimeCost: number
    riskReduction: number
  }[]
}
```

---

## 六、数据模型

### 6.1 预测记录

```sql
CREATE TABLE risk_predictions (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    prediction_type VARCHAR(50) NOT NULL,
    risk_score DECIMAL(5,2),
    risk_level VARCHAR(20),
    probability DECIMAL(5,2),
    input_data JSONB,
    result_data JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 6.2 费用预估记录

```sql
CREATE TABLE cost_estimations (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    disease_type VARCHAR(50) NOT NULL,
    current_stage VARCHAR(50),
    annual_cost DECIMAL(12,2),
    lifetime_cost DECIMAL(14,2),
    intervention_cost DECIMAL(12,2),
    savings DECIMAL(14,2),
    detail_data JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 6.3 干预方案

```sql
CREATE TABLE intervention_plans (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    disease_type VARCHAR(50) NOT NULL,
    plan_type VARCHAR(50),
    target_risk_reduction DECIMAL(5,2),
    lifestyle_plan JSONB,
    medical_plan JSONB,
    estimated_cost DECIMAL(12,2),
    estimated_savings DECIMAL(14,2),
    status VARCHAR(20) DEFAULT 'active',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

---

## 七、实现优先级

### 7.1 第一阶段 (MVP)

| 功能 | 工作量 | 说明 |
|------|--------|------|
| 糖尿病风险预测 | 3天 | 基础预测模型 |
| 费用基础预估 | 2天 | 年度费用计算 |
| 结果展示页面 | 2天 | 前端页面 |

### 7.2 第二阶段

| 功能 | 工作量 | 说明 |
|------|--------|------|
| 多病种预测 | 3天 | 高血压、心血管等 |
| 干预方案生成 | 3天 | AI 生成方案 |
| 费用对比 | 2天 | 多方案对比 |

### 7.3 第三阶段

| 功能 | 工作量 | 说明 |
|------|--------|------|
| 模型优化 | 5天 | 引入 ML 模型 |
| 报告导出 | 2天 | PDF 报告 |
| 历史追踪 | 2天 | 预测准确率跟踪 |

---

## 八、数据来源

### 8.1 费用参考数据

| 数据来源 | 说明 |
|----------|------|
| 医保数据 | 各地医保报销标准 |
| 医院收费 | 三甲医院收费标准 |
| 药品价格 | 集采后药品价格 |
| 文献研究 | 疾病经济负担研究 |

### 8.2 预测模型参考

| 模型 | 来源 |
|------|------|
| 糖尿病风险 | Finnish Diabetes Risk Score |
| 心血管风险 | Framingham Risk Score |
| 高血压风险 | 中国高血压防治指南 |

---

## 九、注意事项

### 9.1 免责声明

```
本系统提供的风险预测和费用预估仅供参考，不构成医疗建议。
预测结果基于统计模型，个体情况可能存在差异。
如有健康问题，请咨询专业医生。
费用预估基于历史数据，实际费用可能有所不同。
```

### 9.2 数据隐私

- 预测数据加密存储
- 用户可删除预测记录
- 不与第三方共享个人数据

---

*文档版本: v1.0*
*创建日期: 2026-02-26*

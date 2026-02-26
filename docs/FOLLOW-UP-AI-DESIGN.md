# 随访模块及GLM5自动生成设计

## 文档信息

| 项目 | 内容 |
|------|------|
| 版本 | v1.0 |
| 日期 | 2026-02-26 |
| 分析师 | 需求分析师 |

---

## 一、随访模块概述

### 1.1 功能模块

```
随访管理
├── 随访计划
│   ├── 计划创建
│   ├── 计划执行
│   └── 计划评估
│
├── 随访模板
│   ├── 模板管理
│   ├── AI生成模板
│   └── 模板分类
│
├── 随访执行
│   ├── 电话随访
│   ├── 短信随访
│   ├── 微信随访
│   └── 门诊随访
│
└── 随访统计
    ├── 完成率统计
    ├── 效果评估
    └── 数据分析
```

### 1.2 随访流程

```
┌─────────┐    ┌─────────┐    ┌─────────┐    ┌─────────┐    ┌─────────┐
│ 创建计划 │───>│ 生成模板 │───>│ 执行随访 │───>│ 记录结果 │───>│ 评估效果 │
└─────────┘    └─────────┘    └─────────┘    └─────────┘    └─────────┘
                    │
                    └──> GLM5 AI生成
```

---

## 二、GLM5 随访模板自动生成

### 2.1 功能描述

用户输入随访场景描述，GLM5 自动生成完整的随访模板，包括：
- 随访问题列表
- 问题类型（单选/多选/填空/评分）
- 选项内容
- 评分规则
- 随访建议

### 2.2 输入参数

```typescript
interface FollowUpTemplateInput {
  // 基本信息
  diseaseName: string          // 疾病名称
  diseaseCategory: string      // 疾病分类
  patientGroup: string         // 患者群体 (如: 老年/中年/儿童)
  
  // 随访目的
  followUpPurpose: string[]    // 随访目的
  // 如: ['病情监测', '用药指导', '生活方式干预']
  
  // 随访频率
  followUpFrequency: string    // 随访频率
  // 如: 每周/每月/每季度
  
  // 随访方式
  followUpMethod: string       // 随访方式
  // 如: 电话/微信/门诊
  
  // 特殊要求
  specialRequirements?: string // 特殊要求描述
}
```

### 2.3 输出结果

```typescript
interface FollowUpTemplateOutput {
  // 模板基本信息
  templateName: string
  templateDescription: string
  diseaseCategory: string
  estimatedDuration: number    // 预计时长(分钟)
  
  // 问题列表
  questions: FollowUpQuestion[]
  
  // 评分规则
  scoringRule: ScoringRule
  
  // 随访建议
  followUpAdvices: FollowUpAdvice[]
}

interface FollowUpQuestion {
  id: string
  category: string             // 问题分类
  questionText: string         // 问题内容
  questionType: 'single' | 'multiple' | 'text' | 'scale' | 'number'
  options?: QuestionOption[]   // 选项
  required: boolean
  score?: number               // 分值
  skipLogic?: SkipLogic        // 跳转逻辑
}

interface QuestionOption {
  value: string
  label: string
  score: number
  nextQuestionId?: string
}

interface ScoringRule {
  totalScore: number
  levels: ScoreLevel[]
}

interface ScoreLevel {
  name: string
  minScore: number
  maxScore: number
  description: string
  recommendation: string
}

interface FollowUpAdvice {
  condition: string            // 触发条件
  advice: string               // 建议内容
  urgency: 'low' | 'medium' | 'high'
}
```

### 2.4 GLM5 Prompt 设计

```
你是一个专业的医疗随访模板设计专家。请根据以下信息生成一份完整的随访模板。

## 疾病信息
- 疾病名称: {diseaseName}
- 疾病分类: {diseaseCategory}
- 患者群体: {patientGroup}

## 随访目的
{followUpPurpose}

## 随访设置
- 随访频率: {followUpFrequency}
- 随访方式: {followUpMethod}

## 特殊要求
{specialRequirements}

## 输出要求
请生成一份JSON格式的随访模板，包含以下内容：

1. 模板基本信息
   - templateName: 模板名称
   - templateDescription: 模板描述
   - estimatedDuration: 预计随访时长(分钟)

2. 问题列表 (questions)
   每个问题包含:
   - id: 问题ID (Q1, Q2, ...)
   - category: 问题分类 (如: 症状监测、用药情况、生活方式、心理状态)
   - questionText: 问题内容
   - questionType: 问题类型 (single-单选/multiple-多选/text-文本/scale-评分/number-数字)
   - options: 选项列表 (单选/多选时)
   - required: 是否必填
   - score: 分值

3. 评分规则 (scoringRule)
   - totalScore: 总分
   - levels: 评分等级列表
     - name: 等级名称
     - minScore: 最低分
     - maxScore: 最高分
     - description: 等级描述
     - recommendation: 随访建议

4. 随访建议 (followUpAdvices)
   根据不同情况给出的建议
   - condition: 触发条件
   - advice: 建议内容
   - urgency: 紧急程度

请确保:
- 问题设计专业、全面
- 选项设置合理
- 评分规则科学
- 建议具有可操作性

直接输出JSON格式，不要添加任何解释。
```

### 2.5 生成示例

**输入**:
```json
{
  "diseaseName": "2型糖尿病",
  "diseaseCategory": "内分泌代谢疾病",
  "patientGroup": "中老年",
  "followUpPurpose": ["血糖监测", "用药指导", "生活方式干预", "并发症筛查"],
  "followUpFrequency": "每月",
  "followUpMethod": "电话"
}
```

**输出**:
```json
{
  "templateName": "2型糖尿病月度随访模板",
  "templateDescription": "适用于中老年2型糖尿病患者的月度电话随访，涵盖血糖监测、用药情况、生活方式及并发症筛查",
  "diseaseCategory": "内分泌代谢疾病",
  "estimatedDuration": 15,
  "questions": [
    {
      "id": "Q1",
      "category": "血糖监测",
      "questionText": "您最近一周的空腹血糖平均值是多少？",
      "questionType": "number",
      "required": true,
      "score": 10,
      "unit": "mmol/L"
    },
    {
      "id": "Q2",
      "category": "血糖监测",
      "questionText": "您最近一周的餐后2小时血糖平均值是多少？",
      "questionType": "number",
      "required": true,
      "score": 10,
      "unit": "mmol/L"
    },
    {
      "id": "Q3",
      "category": "用药情况",
      "questionText": "您最近是否按时按量服用降糖药物？",
      "questionType": "single",
      "options": [
        {"value": "A", "label": "完全按时", "score": 10},
        {"value": "B", "label": "基本按时，偶尔漏服", "score": 6},
        {"value": "C", "label": "经常漏服", "score": 2},
        {"value": "D", "label": "基本不服药", "score": 0}
      ],
      "required": true,
      "score": 10
    },
    {
      "id": "Q4",
      "category": "用药情况",
      "questionText": "您是否出现了药物不良反应？",
      "questionType": "single",
      "options": [
        {"value": "A", "label": "无不良反应", "score": 10},
        {"value": "B", "label": "轻微不适", "score": 6},
        {"value": "C", "label": "明显不适", "score": 2}
      ],
      "required": true,
      "score": 10
    },
    {
      "id": "Q5",
      "category": "生活方式",
      "questionText": "您最近一周的饮食控制情况如何？",
      "questionType": "single",
      "options": [
        {"value": "A", "label": "严格控制，遵医嘱", "score": 10},
        {"value": "B", "label": "基本控制，偶尔超标", "score": 6},
        {"value": "C", "label": "控制较差", "score": 2},
        {"value": "D", "label": "未控制", "score": 0}
      ],
      "required": true,
      "score": 10
    },
    {
      "id": "Q6",
      "category": "生活方式",
      "questionText": "您最近一周的运动情况如何？",
      "questionType": "single",
      "options": [
        {"value": "A", "label": "每天运动30分钟以上", "score": 10},
        {"value": "B", "label": "每周运动3-5次", "score": 6},
        {"value": "C", "label": "偶尔运动", "score": 2},
        {"value": "D", "label": "基本不运动", "score": 0}
      ],
      "required": true,
      "score": 10
    },
    {
      "id": "Q7",
      "category": "症状监测",
      "questionText": "您最近是否出现以下症状？（可多选）",
      "questionType": "multiple",
      "options": [
        {"value": "A", "label": "无明显症状", "score": 10},
        {"value": "B", "label": "口渴多饮", "score": 2},
        {"value": "C", "label": "多尿", "score": 2},
        {"value": "D", "label": "视力模糊", "score": 0},
        {"value": "E", "label": "手脚麻木", "score": 0},
        {"value": "F", "label": "皮肤瘙痒", "score": 2}
      ],
      "required": true,
      "score": 10
    },
    {
      "id": "Q8",
      "category": "心理状态",
      "questionText": "您最近的情绪状态如何？",
      "questionType": "scale",
      "options": [
        {"value": "1", "label": "非常差", "score": 0},
        {"value": "2", "label": "较差", "score": 3},
        {"value": "3", "label": "一般", "score": 5},
        {"value": "4", "label": "较好", "score": 8},
        {"value": "5", "label": "很好", "score": 10}
      ],
      "required": true,
      "score": 10
    }
  ],
  "scoringRule": {
    "totalScore": 80,
    "levels": [
      {
        "name": "控制良好",
        "minScore": 70,
        "maxScore": 80,
        "description": "血糖控制良好，生活方式健康",
        "recommendation": "继续保持现有治疗方案和生活方式，按时复查"
      },
      {
        "name": "控制一般",
        "minScore": 50,
        "maxScore": 69,
        "description": "血糖控制一般，需要加强管理",
        "recommendation": "加强饮食和运动管理，必要时调整用药"
      },
      {
        "name": "控制较差",
        "minScore": 30,
        "maxScore": 49,
        "description": "血糖控制较差，需要重点关注",
        "recommendation": "建议近期门诊复诊，评估是否需要调整治疗方案"
      },
      {
        "name": "控制很差",
        "minScore": 0,
        "maxScore": 29,
        "description": "血糖控制很差，存在并发症风险",
        "recommendation": "立即预约门诊，进行全面评估"
      }
    ]
  },
  "followUpAdvices": [
    {
      "condition": "空腹血糖 > 7.0 mmol/L",
      "advice": "空腹血糖偏高，建议增加血糖监测频率，必要时调整用药",
      "urgency": "high"
    },
    {
      "condition": "出现视力模糊或手脚麻木",
      "advice": "可能存在并发症风险，建议尽快进行相关检查",
      "urgency": "high"
    },
    {
      "condition": "经常漏服药物",
      "advice": "用药依从性差，建议设置服药提醒，或与医生讨论简化用药方案",
      "urgency": "medium"
    },
    {
      "condition": "基本不运动",
      "advice": "缺乏运动不利于血糖控制，建议从每天散步15分钟开始",
      "urgency": "low"
    }
  ]
}
```

---

## 三、数据库设计

### 3.1 随访模板表

```sql
CREATE TABLE follow_up_templates (
    id BIGSERIAL PRIMARY KEY,
    template_name VARCHAR(200) NOT NULL,
    template_description TEXT,
    disease_category VARCHAR(100),
    patient_group VARCHAR(100),
    follow_up_purpose TEXT[],
    follow_up_frequency VARCHAR(50),
    follow_up_method VARCHAR(50),
    estimated_duration INTEGER,
    questions JSONB NOT NULL,
    scoring_rule JSONB,
    follow_up_advices JSONB,
    status VARCHAR(20) DEFAULT 'active',
    created_by VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 3.2 随访计划表

```sql
CREATE TABLE follow_up_plans (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    template_id BIGINT,
    plan_name VARCHAR(200),
    start_date DATE,
    end_date DATE,
    frequency VARCHAR(50),
    next_follow_up DATE,
    status VARCHAR(20) DEFAULT 'active',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 3.3 随访记录表

```sql
CREATE TABLE follow_up_records (
    id BIGSERIAL PRIMARY KEY,
    plan_id BIGINT NOT NULL,
    patient_id BIGINT NOT NULL,
    template_id BIGINT,
    follow_up_date TIMESTAMP,
    follow_up_method VARCHAR(50),
    follow_up_user VARCHAR(100),
    answers JSONB NOT NULL,
    total_score INTEGER,
    score_level VARCHAR(50),
    recommendations TEXT,
    status VARCHAR(20) DEFAULT 'completed',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

---

## 四、API 接口设计

### 4.1 随访模板生成

```typescript
// AI生成随访模板
POST /api/ai/follow-up/template/generate
Request: {
  diseaseName: string
  diseaseCategory: string
  patientGroup: string
  followUpPurpose: string[]
  followUpFrequency: string
  followUpMethod: string
  specialRequirements?: string
}
Response: FollowUpTemplateOutput

// 保存生成的模板
POST /api/management/follow-up/templates
Request: FollowUpTemplateOutput

// 获取模板列表
GET /api/management/follow-up/templates

// 获取模板详情
GET /api/management/follow-up/templates/{id}
```

### 4.2 随访计划

```typescript
// 创建随访计划
POST /api/management/follow-up/plans

// 获取随访计划列表
GET /api/management/follow-up/plans

// 获取随访计划详情
GET /api/management/follow-up/plans/{id}
```

### 4.3 随访执行

```typescript
// 执行随访
POST /api/management/follow-up/execute

// 获取随访记录列表
GET /api/management/follow-up/records

// 获取随访记录详情
GET /api/management/follow-up/records/{id}
```

---

## 五、前端页面设计

### 5.1 模板生成页面

```
┌─────────────────────────────────────────────────────────────┐
│ AI 生成随访模板                                             │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│ 疾病信息                                                    │
│ ┌─────────────────────────────────────────────────────────┐│
│ │ 疾病名称: [2型糖尿病          ]                          ││
│ │ 疾病分类: [内分泌代谢疾病 ▼   ]                          ││
│ │ 患者群体: [中老年              ]                          ││
│ └─────────────────────────────────────────────────────────┘│
│                                                             │
│ 随访目的                                                    │
│ ┌─────────────────────────────────────────────────────────┐│
│ │ ☑ 血糖监测                                              ││
│ │ ☑ 用药指导                                              ││
│ │ ☑ 生活方式干预                                          ││
│ │ ☑ 并发症筛查                                            ││
│ │ ☐ 心理支持                                              ││
│ └─────────────────────────────────────────────────────────┘│
│                                                             │
│ 随访设置                                                    │
│ ┌─────────────────────────────────────────────────────────┐│
│ │ 随访频率: [每月 ▼]        随访方式: [电话 ▼]            ││
│ └─────────────────────────────────────────────────────────┘│
│                                                             │
│ 特殊要求 (可选)                                             │
│ ┌─────────────────────────────────────────────────────────┐│
│ │ [                                                     ] ││
│ │ [                                                     ] ││
│ │ [                                                     ] ││
│ └─────────────────────────────────────────────────────────┘│
│                                                             │
│                              [预览] [生成模板]              │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

### 5.2 模板预览页面

```
┌─────────────────────────────────────────────────────────────┐
│ 模板预览 - 2型糖尿病月度随访模板                            │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│ 基本信息                                                    │
│ ┌─────────────────────────────────────────────────────────┐│
│ │ 模板名称: 2型糖尿病月度随访模板                         ││
│ │ 预计时长: 15分钟                                        ││
│ │ 问题数量: 8个                                           ││
│ └─────────────────────────────────────────────────────────┘│
│                                                             │
│ 问题列表                                                    │
│ ┌─────────────────────────────────────────────────────────┐│
│ │ Q1 [血糖监测] 您最近一周的空腹血糖平均值是多少？        ││
│ │    类型: 数字输入                                       ││
│ │                                                         ││
│ │ Q2 [血糖监测] 您最近一周的餐后2小时血糖平均值是多少？   ││
│ │    类型: 数字输入                                       ││
│ │                                                         ││
│ │ Q3 [用药情况] 您最近是否按时按量服用降糖药物？          ││
│ │    类型: 单选                                           ││
│ │    ○ 完全按时 (10分)                                    ││
│ │    ○ 基本按时，偶尔漏服 (6分)                           ││
│ │    ○ 经常漏服 (2分)                                     ││
│ │    ○ 基本不服药 (0分)                                   ││
│ └─────────────────────────────────────────────────────────┘│
│                                                             │
│ 评分规则                                                    │
│ ┌─────────────────────────────────────────────────────────┐│
│ │ 控制良好: 70-80分 - 继续保持现有治疗方案                ││
│ │ 控制一般: 50-69分 - 加强饮食和运动管理                  ││
│ │ 控制较差: 30-49分 - 建议近期门诊复诊                    ││
│ │ 控制很差: 0-29分 - 立即预约门诊                         ││
│ └─────────────────────────────────────────────────────────┘│
│                                                             │
│                              [编辑] [保存模板] [重新生成]  │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

---

## 六、实现优先级

### 6.1 第一阶段 (MVP)

| 功能 | 工作量 |
|------|--------|
| GLM5 模板生成 API | 2天 |
| 模板保存/查询 | 1天 |
| 模板生成页面 | 2天 |

### 6.2 第二阶段

| 功能 | 工作量 |
|------|--------|
| 随访计划管理 | 2天 |
| 随访执行页面 | 2天 |
| 随访记录管理 | 1天 |

### 6.3 第三阶段

| 功能 | 工作量 |
|------|--------|
| 随访统计分析 | 2天 |
| 随访提醒通知 | 1天 |

---

*文档版本: v1.0*
*创建日期: 2026-02-26*

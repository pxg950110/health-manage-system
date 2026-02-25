# 健康管理知识共享平台设计

## 文档信息

| 项目 | 内容 |
|------|------|
| 版本 | v1.0 |
| 日期 | 2026-02-26 |
| 分析师 | 需求分析师 |
| 场景 | 不依赖医疗数据接入 |

---

## 一、设计背景

### 1.1 问题分析

| 问题 | 说明 |
|------|------|
| 数据依赖 | 平台价值高度依赖医疗数据接入 |
| 用户价值 | 没有数据时用户体验空洞 |
| 启动门槛 | 需要医院/医疗机构合作才能使用 |

### 1.2 设计目标

| 目标 | 说明 |
|------|------|
| 独立运行 | 无需医疗数据接入即可提供价值 |
| 知识驱动 | 以健康知识为核心内容 |
| AI 增强 | 利用 AI 提供智能化服务 |
| 用户粘性 | 通过内容和服务留住用户 |

---

## 二、功能架构

### 2.1 整体架构

```
┌─────────────────────────────────────────────────────────────────┐
│                    健康管理知识共享平台                           │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐              │
│  │  健康知识库  │ │  健康自测   │ │  健康计划   │              │
│  │  (内容)     │ │  (工具)    │ │  (服务)    │              │
│  └─────────────┘ └─────────────┘ └─────────────┘              │
│                                                                 │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐              │
│  │  健康社区   │ │  AI 助手    │ │  个人中心   │              │
│  │  (互动)    │ │  (智能)    │ │  (管理)    │              │
│  └─────────────┘ └─────────────┘ └─────────────┘              │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

### 2.2 功能模块

| 模块 | 功能 | 数据来源 |
|------|------|----------|
| 健康知识库 | 文章、视频、专题 | 编辑录入/AI生成 |
| 健康自测 | 评估问卷、风险计算 | 本地算法 |
| 健康计划 | 个性化建议、目标追踪 | AI 生成 |
| 健康社区 | 话题、问答、打卡 | 用户 UGC |
| AI 助手 | 智能问答、健康咨询 | GLM5 |
| 个人中心 | 健康档案、收藏、历史 | 本地存储 |

---

## 三、健康知识库

### 3.1 内容分类

```
健康知识库
├── 疾病百科
│   ├── 常见疾病 (感冒、高血压、糖尿病等)
│   ├── 慢性病管理
│   └── 传染病预防
├── 健康生活
│   ├── 饮食营养
│   ├── 运动健身
│   ├── 心理健康
│   └── 睡眠管理
├── 人群健康
│   ├── 儿童健康
│   ├── 女性健康
│   ├── 老年健康
│   └── 职场健康
├── 健康工具
│   ├── 用药指南
│   ├── 急救知识
│   └── 就医指南
└── 专题活动
    ├── 季节养生
    ├── 健康日专题
    └── 专家直播
```

### 3.2 内容结构

```typescript
interface HealthArticle {
  id: string
  title: string
  summary: string
  content: string           // 富文本内容
  category: string          // 分类
  tags: string[]            // 标签
  coverImage: string        // 封面图
  author: string            // 作者
  source: string            // 来源
  viewCount: number         // 浏览量
  likeCount: number         // 点赞数
  publishDate: Date
  relatedArticles: string[] // 相关文章
}

interface HealthVideo {
  id: string
  title: string
  description: string
  videoUrl: string
  coverImage: string
  duration: number          // 时长(秒)
  category: string
  speaker: string           // 讲者
  viewCount: number
}
```

### 3.3 内容来源

| 来源 | 说明 | 比例 |
|------|------|------|
| 专业编辑 | 医学编辑团队原创 | 30% |
| AI 生成 | GLM5 生成健康科普 | 40% |
| 用户贡献 | 医生/专家投稿 | 20% |
| 合作转载 | 权威机构授权 | 10% |

### 3.4 页面设计

#### 知识库首页
```
┌─────────────────────────────────────────────────────────────┐
│  健康知识库                              [搜索框]           │
├─────────────────────────────────────────────────────────────┤
│  [全部] [疾病] [营养] [运动] [心理] [儿童] [老年]           │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐        │
│  │ 📋 精选专题 │  │ 🔥 热门文章 │  │ 📹 健康视频 │        │
│  │             │  │             │  │             │        │
│  │ 春季养生    │  │ 高血压饮食  │  │ 糖尿病管理  │        │
│  │ 指南        │  │ 注意事项    │  │ 日常护理    │        │
│  └─────────────┘  └─────────────┘  └─────────────┘        │
│                                                             │
│  最新文章                                                   │
│  ┌──────────────────────────────────────────────────────┐ │
│  │ 📄 糖尿病患者如何科学饮食？                          │ │
│  │    2026-02-26  阅读 1.2k                             │ │
│  ├──────────────────────────────────────────────────────┤ │
│  │ 📄 春季过敏高发期，如何预防？                        │ │
│  │    2026-02-25  阅读 986                              │ │
│  └──────────────────────────────────────────────────────┘ │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

---

## 四、健康自测工具

### 4.1 自测工具列表

| 工具 | 说明 | 输出结果 |
|------|------|----------|
| BMI 计算器 | 体重指数计算 | BMI值+健康建议 |
| 心血管风险评估 | 心脏病风险计算 | 风险等级 |
| 糖尿病风险评估 | 2型糖尿病风险 | 风险等级 |
| 抑郁自评量表 | PHQ-9 量表 | 抑郁程度 |
| 焦虑自评量表 | GAD-7 量表 | 焦虑程度 |
| 睡眠质量评估 | PSQI 量表 | 睡眠质量 |
| 健康年龄测试 | 综合评估 | 健康年龄 |
| 骨质疏松风险 | 风险评估 | 风险等级 |

### 4.2 自测流程

```
┌─────────┐     ┌─────────┐     ┌─────────┐     ┌─────────┐
│ 选择工具 │ ──> │ 填写信息 │ ──> │ 计算分析 │ ──> │ 查看结果 │
└─────────┘     └─────────┘     └─────────┘     └─────────┘
                                                      │
                                                      ▼
                                               ┌─────────┐
                                               │ 健康建议 │
                                               └─────────┘
```

### 4.3 示例：心血管风险评估

```typescript
interface CVDRiskInput {
  age: number
  gender: 'male' | 'female'
  systolicBP: number       // 收缩压
  isSmoking: boolean
  hasDiabetes: boolean
  totalCholesterol: number // 总胆固醇
  hdlCholesterol: number   // 高密度脂蛋白
}

interface CVDRiskResult {
  riskScore: number        // 风险评分 0-100
  riskLevel: 'low' | 'medium' | 'high' | 'very_high'
  riskDescription: string  // 风险描述
  recommendations: string[] // 健康建议
  nextCheckDate: Date      // 下次检查建议
}
```

### 4.4 页面设计

```
┌─────────────────────────────────────────────────────────────┐
│  心血管风险评估                                             │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  请回答以下问题：                                            │
│                                                             │
│  1. 您的年龄：[    ] 岁                                     │
│                                                             │
│  2. 您的性别：○ 男  ○ 女                                    │
│                                                             │
│  3. 您的收缩压（高压）：[    ] mmHg                         │
│                                                             │
│  4. 您是否吸烟：○ 是  ○ 否                                  │
│                                                             │
│  5. 是否有糖尿病：○ 是  ○ 否                                │
│                                                             │
│  6. 总胆固醇：[    ] mmol/L                                 │
│                                                             │
│           [上一步]              [提交评估]                   │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

---

## 五、健康计划

### 5.1 计划类型

| 计划 | 周期 | 内容 |
|------|------|------|
| 减重计划 | 4-12周 | 饮食+运动方案 |
| 戒烟计划 | 8周 | 循序渐进戒烟 |
| 运动计划 | 4周 | 个性化运动方案 |
| 睡眠改善 | 2周 | 睡眠卫生指导 |
| 慢病管理 | 长期 | 疾病自我管理 |

### 5.2 计划生成流程

```
用户信息输入
     │
     ▼
┌─────────────┐
│  AI 分析    │
│  (GLM5)     │
└──────┬──────┘
       │
       ▼
┌─────────────┐
│ 生成个性化  │
│  健康计划   │
└──────┬──────┘
       │
       ▼
┌─────────────┐
│ 每日任务    │
│ + 进度追踪  │
└─────────────┘
```

### 5.3 计划结构

```typescript
interface HealthPlan {
  id: string
  type: 'weight_loss' | 'exercise' | 'sleep' | 'chronic'
  name: string
  description: string
  duration: number           // 天数
  startDate: Date
  endDate: Date
  goals: PlanGoal[]
  dailyTasks: DailyTask[]
  progress: number           // 进度 0-100
  status: 'active' | 'completed' | 'paused'
}

interface PlanGoal {
  type: string               // 目标类型
  target: number             // 目标值
  current: number            // 当前值
  unit: string               // 单位
}

interface DailyTask {
  day: number
  date: Date
  tasks: Task[]
  completed: boolean
}

interface Task {
  id: string
  title: string
  description: string
  type: 'diet' | 'exercise' | 'medication' | 'measurement'
  completed: boolean
}
```

---

## 六、健康社区

### 6.1 社区功能

| 功能 | 说明 |
|------|------|
| 话题讨论 | 健康话题讨论区 |
| 问答专区 | 用户提问、专家解答 |
| 打卡挑战 | 健康习惯打卡 |
| 经验分享 | 用户健康故事 |
| 专家专栏 | 医生/专家文章 |

### 6.2 话题分类

```
健康社区
├── 疾病交流
│   ├── 糖尿病交流群
│   ├── 高血压交流群
│   └── 其他疾病
├── 健康生活
│   ├── 减肥打卡
│   ├── 运动打卡
│   └── 养生交流
├── 心理健康
│   ├── 减压方法
│   └── 情绪管理
└── 问答专区
    ├── 问医生
    └── 问营养师
```

### 6.3 页面设计

```
┌─────────────────────────────────────────────────────────────┐
│  健康社区                                    [发帖]         │
├─────────────────────────────────────────────────────────────┤
│  [推荐] [关注] [热门] [最新]                                │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  ┌──────────────────────────────────────────────────────┐ │
│  │ 👤 用户A  ·  2小时前                                  │ │
│  │                                                       │ │
│  │ 分享我的控糖经验：坚持了3个月，血糖终于稳定了！      │ │
│  │                                                       │ │
│  │ 🏷️ #糖尿病 #经验分享                                 │ │
│  │                                                       │ │
│  │ ❤️ 128  💬 32  📤 分享                               │ │
│  └──────────────────────────────────────────────────────┘ │
│                                                             │
│  ┌──────────────────────────────────────────────────────┐ │
│  │ 👨‍⚕️ 李医生  ·  5小时前                               │ │
│  │                                                       │ │
│  │ 【科普】高血压患者冬季注意事项                       │ │
│  │                                                       │ │
│  │ 🏷️ #高血压 #科普                                     │ │
│  │                                                       │ │
│  │ ❤️ 256  💬 48  📤 分享                               │ │
│  └──────────────────────────────────────────────────────┘ │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

---

## 七、AI 健康助手

### 7.1 功能设计

| 功能 | 说明 |
|------|------|
| 健康问答 | 回答健康相关问题 |
| 症状自查 | 根据症状给出可能原因 |
| 用药咨询 | 常见药物信息查询 |
| 就医建议 | 给出就医科室建议 |
| 健康建议 | 个性化健康建议 |

### 7.2 对话示例

```
用户: 我最近总是失眠，怎么办？

AI 助手: 您好！失眠是很常见的问题，以下是一些建议：

1. **规律作息**
   - 每天固定时间睡觉和起床
   - 避免白天过长的午睡

2. **睡前准备**
   - 睡前1小时避免使用电子设备
   - 可以尝试热水泡脚
   - 保持卧室安静、黑暗

3. **饮食注意**
   - 避免睡前喝咖啡或茶
   - 晚餐不要过饱

如果失眠持续超过2周，建议您到医院就诊，可以挂：
- 神经内科
- 睡眠医学中心

需要我为您推荐附近的医院吗？
```

### 7.3 技术实现

```typescript
interface AIChatMessage {
  role: 'user' | 'assistant'
  content: string
  timestamp: Date
}

interface AIHealthAssistant {
  // 健康问答
  askHealthQuestion(question: string): Promise<string>
  
  // 症状自查
  checkSymptoms(symptoms: string[]): Promise<SymptomResult>
  
  // 用药咨询
  queryMedication(medName: string): Promise<MedicationInfo>
  
  // 就医建议
  getDepartmentAdvice(symptoms: string[]): Promise<DepartmentAdvice>
}
```

---

## 八、个人中心

### 8.1 功能模块

| 模块 | 功能 |
|------|------|
| 健康档案 | 基本信息、健康数据 |
| 我的计划 | 参与的健康计划 |
| 我的收藏 | 收藏的文章、视频 |
| 测评记录 | 历史自测结果 |
| 打卡记录 | 打卡历史 |
| 设置 | 账号、通知设置 |

### 8.2 健康档案

```typescript
interface HealthProfile {
  // 基本信息
  name: string
  gender: 'male' | 'female'
  birthDate: Date
  height: number
  weight: number
  
  // 计算指标
  bmi: number
  healthAge: number
  
  // 健康数据
  bloodType: string
  allergies: string[]
  chronicDiseases: string[]
  medications: string[]
  
  // 生活习惯
  smokingStatus: 'never' | 'former' | 'current'
  drinkingStatus: 'never' | 'occasional' | 'regular'
  exerciseFrequency: string
  sleepHours: number
}
```

---

## 九、数据模型

### 9.1 核心实体

```typescript
// 健康文章
interface HealthArticle {
  id: string
  title: string
  content: string
  category: string
  tags: string[]
  author: string
  viewCount: number
  likeCount: number
  createdAt: Date
}

// 自测记录
interface AssessmentRecord {
  id: string
  userId: string
  type: string
  input: any
  result: any
  createdAt: Date
}

// 健康计划
interface HealthPlan {
  id: string
  userId: string
  type: string
  name: string
  startDate: Date
  endDate: Date
  progress: number
  status: string
}

// 社区帖子
interface CommunityPost {
  id: string
  userId: string
  content: string
  images: string[]
  tags: string[]
  likeCount: number
  commentCount: number
  createdAt: Date
}

// AI 对话记录
interface ChatHistory {
  id: string
  userId: string
  messages: ChatMessage[]
  createdAt: Date
}
```

---

## 十、技术实现

### 10.1 API 接口

```typescript
// 健康知识库
GET  /api/knowledge/articles       // 文章列表
GET  /api/knowledge/articles/{id}  // 文章详情
GET  /api/knowledge/categories     // 分类列表
POST /api/knowledge/articles/{id}/like  // 点赞

// 健康自测
GET  /api/assessment/tools         // 工具列表
POST /api/assessment/cvd-risk      // 心血管风险评估
POST /api/assessment/diabetes-risk // 糖尿病风险评估
POST /api/assessment/phq9          // 抑郁自评
GET  /api/assessment/history       // 评估历史

// 健康计划
GET  /api/plans                    // 计划列表
POST /api/plans                    // 创建计划
GET  /api/plans/{id}               // 计划详情
PUT  /api/plans/{id}/progress      // 更新进度

// 健康社区
GET  /api/community/posts          // 帖子列表
POST /api/community/posts          // 发帖
POST /api/community/posts/{id}/like // 点赞
POST /api/community/posts/{id}/comment // 评论

// AI 助手
POST /api/ai/chat                  // 对话
POST /api/ai/symptom-check         // 症状自查
POST /api/ai/medication-query      // 用药咨询
```

### 10.2 数据存储

| 数据类型 | 存储方式 |
|----------|----------|
| 文章内容 | PostgreSQL |
| 用户数据 | PostgreSQL |
| 评估结果 | PostgreSQL |
| 对话历史 | PostgreSQL + Redis |
| 缓存数据 | Redis |

---

## 十一、实现优先级

### 11.1 第一阶段 (MVP)

| 功能 | 优先级 | 工作量 |
|------|--------|--------|
| 健康知识库 (基础) | 高 | 3天 |
| BMI 计算器 | 高 | 1天 |
| AI 健康问答 | 高 | 2天 |
| 个人中心 | 高 | 2天 |

### 11.2 第二阶段

| 功能 | 优先级 | 工作量 |
|------|--------|--------|
| 健康自测 (完整) | 中 | 3天 |
| 健康计划 | 中 | 5天 |
| 社区 (基础) | 中 | 4天 |

### 11.3 第三阶段

| 功能 | 优先级 | 工作量 |
|------|--------|--------|
| 社区 (完整) | 低 | 3天 |
| 专家专栏 | 低 | 2天 |
| 打卡挑战 | 低 | 2天 |

---

## 十二、总结

### 12.1 价值主张

| 用户 | 价值 |
|------|------|
| 普通用户 | 获取健康知识、自我评估、健康指导 |
| 慢病患者 | 疾病管理、经验交流、专业指导 |
| 健康人群 | 预防保健、健康计划、习惯养成 |

### 12.2 差异化优势

| 优势 | 说明 |
|------|------|
| AI 驱动 | GLM5 提供智能化服务 |
| 内容丰富 | 多维度健康知识 |
| 互动性强 | 社区+计划+打卡 |
| 个性化 | 基于用户数据的个性化建议 |

---

*文档版本: v1.0*
*创建日期: 2026-02-26*

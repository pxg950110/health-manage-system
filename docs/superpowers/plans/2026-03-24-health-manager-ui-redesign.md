# 健康管理系统UI重设计实施计划

> ⚠️ **已废弃 - DEPRECATED**
>
> **废弃日期**: 2026-03-28
> **废弃原因**: 历史任务清理
> **状态**: 此计划已停止执行，不再维护
>
> ---

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 使用Pencil重新设计健康管理系统的所有页面，创建用于评审的高质量UI设计稿，设计需与现有HTML设计稿保持一致

**Architecture:** 基于已创建的设计系统（design-pencil/design-system.pen）和现有HTML设计规范，使用可复用组件构建页面。采用模块化设计，每个页面独立成文件，支持评审和迭代。

**Tech Stack:** Pencil设计工具、设计Token系统、可复用组件库

## 设计规范（基于现有HTML设计稿）

### 通用规范
- 画布尺寸：1920x1080px
- 侧边栏宽度：240px，背景色#0F172A
- 顶部导航栏高度：64px
- 内容区背景色：#F5F5F5
- 卡片圆角：12px（普通）/ 24px（登录卡片）
- 输入框高度：40px（普通）/ 52px（登录页）
- 按钮高度：40px
- 主题渐变：#0EA5E9 → #06B6D4

### 登录页规范
- 布局：50%/50%分栏
- 左侧品牌区渐变：#0F172A → #0C4A6E → #164E63
- Logo：120x120px，圆角30px，渐变背景
- 右侧背景：#F0F9FF
- DNA螺旋装饰 + 心电图装饰

### 患者列表规范
- 顶部导航：面包屑 + 用户信息
- 筛选卡片：白色背景，圆角12px
- 表格：有序号列、性别徽章、疾病标签、风险等级
- 分页：显示统计信息 + 页码控制

---

## 文件结构

```
design-pencil/
├── design-system.pen          # 设计系统（已完成）
├── pages/
│   ├── auth/
│   │   ├── login.pen          # 登录页
│   │   └── register.pen       # 注册页
│   ├── patient/
│   │   ├── patient-list.pen   # 患者列表
│   │   └── patient-detail.pen # 患者详情
│   ├── chronic/
│   │   ├── chronic-list.pen   # 慢病列表
│   │   └── chronic-detail.pen # 慢病详情
│   ├── followup/
│   │   ├── followup-list.pen  # 随访列表
│   │   └── followup-execution.pen # 随访执行
│   ├── questionnaire/
│   │   ├── questionnaire-list.pen # 问卷列表
│   │   └── questionnaire-create.pen # 问卷创建
│   ├── health/
│   │   └── health-alert.pen   # 健康预警中心
│   ├── cdr/
│   │   └── cdr-homepage.pen   # CDR首页
│   ├── ai/
│   │   └── ai-analysis.pen    # AI智能分析
│   ├── gamification/
│   │   └── achievement-center.pen # 成就中心
│   └── settings/
│       ├── permission-management.pen # 权限管理
│       └── personal-center.pen # 个人中心
└── exports/                   # 导出的PNG/PDF文件
```

---

## 设计Token参考

```javascript
// 色彩系统
$primary-500: #1890FF      // 主色
$success-500: #52C41A      // 成功
$warning-500: #FAAD14      // 警告
$error-500: #FF4D4F        // 错误

// 预警等级
$alert-p0: #FF4D4F         // 紧急
$alert-p1: #FAAD14         // 重要
$alert-p2: #1890FF         // 一般
$alert-p3: #52C41A         // 提示

// 文字颜色
$text-primary: #262626     // 主文字
$text-secondary: #595959   // 次文字
$text-tertiary: #8C8C8C    // 辅助文字

// 间距系统（4px基准）
$space-4: 16px
$space-6: 24px
$space-8: 32px

// 圆角
$radius-base: 4px
$radius-md: 8px
$radius-lg: 12px
```

---

## Task 1: 创建页面目录结构

**Files:**
- Create: `design-pencil/pages/auth/`
- Create: `design-pencil/pages/patient/`
- Create: `design-pencil/pages/chronic/`
- Create: `design-pencil/pages/followup/`
- Create: `design-pencil/pages/questionnaire/`
- Create: `design-pencil/pages/health/`
- Create: `design-pencil/pages/cdr/`
- Create: `design-pencil/pages/ai/`
- Create: `design-pencil/pages/gamification/`
- Create: `design-pencil/pages/settings/`
- Create: `design-pencil/exports/`

- [ ] **Step 1: 创建目录结构**

```bash
mkdir -p design-pencil/pages/{auth,patient,chronic,followup,questionnaire,health,cdr,ai,gamification,settings}
mkdir -p design-pencil/exports
```

- [ ] **Step 2: 验证目录创建**

Run: `ls -la design-pencil/pages/`
Expected: 显示所有10个子目录

---

## Task 2: 设计登录页面

**Files:**
- Create: `design-pencil/pages/auth/login.pen`

**设计规格:**
- 尺寸: 1440x900px
- 布局: 左右分栏（左侧品牌区60%，右侧表单区40%）
- 组件: Logo、标题、输入框、按钮、链接

- [ ] **Step 1: 创建登录页面文件**

在Pencil中新建文件，设置画布尺寸1440x900px

- [ ] **Step 2: 创建左侧品牌区域**

```javascript
// 左侧品牌区（60%宽度）
brandArea=I(document,{type:"frame",layout:"vertical",x:0,y:0,width:864,height:900,fill:{type:"gradient",gradientType:"linear",rotation:135,colors:[{color:"#0F172A",position:0},{color:"#0C4A6E",position:0.5},{color:"#164E63",position:1}]},padding:80,gap:24,justifyContent:"center",alignItems:"center"})
```

- [ ] **Step 3: 创建右侧登录表单**

```javascript
// 右侧表单区（40%宽度）
formArea=I(document,{type:"frame",layout:"vertical",x:864,y:0,width:576,height:900,fill:"#FFFFFF",padding:80,gap:32,justifyContent:"center",alignItems:"center"})

// 登录卡片
loginCard=I(formArea,{type:"frame",layout:"vertical",width:360,gap:32})

// 标题
loginTitle=I(loginCard,{type:"text",content:"欢迎登录",fontSize:28,fontWeight:"600",fill:"$text-primary"})
loginSubtitle=I(loginCard,{type:"text",content:"健康管理系统",fontSize:16,fill:"$text-secondary"})

// 用户名输入框（使用设计系统组件）
usernameInput=I(loginCard,{type:"ref",ref:"Input/Group",width:"fill_container",descendants:{"label":{content:"用户名"},"placeholder":{content:"请输入用户名"}}})

// 密码输入框
passwordInput=I(loginCard,{type:"ref",ref:"Input/Group",width:"fill_container",descendants:{"label":{content:"密码"},"placeholder":{content:"请输入密码"}}})

// 登录按钮
loginBtn=I(loginCard,{type:"ref",ref:"Button/Primary",width:"fill_container",descendants:{"label":{content:"登 录"}}})

// 底部链接
linksRow=I(loginCard,{type:"frame",layout:"horizontal",width:"fill_container",justifyContent:"space_between"})
forgotLink=I(linksRow,{type:"text",content:"忘记密码?",fontSize:14,fill:"$primary-500"})
registerLink=I(linksRow,{type:"text",content:"立即注册",fontSize:14,fill:"$primary-500"})
```

- [ ] **Step 4: 导出设计稿**

导出为PNG到 `design-pencil/exports/login.png`

- [ ] **Step 5: 保存文件**

保存到 `design-pencil/pages/auth/login.pen`

---

## Task 3: 设计患者列表页面

**Files:**
- Create: `design-pencil/pages/patient/patient-list.pen`

**设计规格:**
- 尺寸: 1440x900px
- 布局: 侧边栏(240px) + 主内容区
- 组件: 搜索栏、筛选器、数据表格、分页

- [ ] **Step 1: 创建页面基础布局**

```javascript
// 页面容器
page=I(document,{type:"frame",layout:"horizontal",width:1440,height:900,fill:"#FAFAFA"})

// 侧边栏
sidebar=I(page,{type:"frame",layout:"vertical",width:240,height:"fill_container",fill:"#001529",padding:[24,16],gap:8})

// 主内容区
mainContent=I(page,{type:"frame",layout:"vertical",width:"fill_container",height:"fill_container",padding:24,gap:24})
```

- [ ] **Step 2: 创建侧边栏导航**

```javascript
// Logo区
logoArea=I(sidebar,{type:"frame",layout:"horizontal",height:64,padding:[0,8],gap:12,alignItems:"center"})
logo=I(logoArea,{type:"text",content:"🏥",fontSize:24})
logoText=I(logoArea,{type:"text",content:"健康管理",fontSize:16,fontWeight:"600",fill:"#FFFFFF"})

// 导航菜单
navMenu=I(sidebar,{type:"frame",layout:"vertical",width:"fill_container",gap:4})

// 导航项（使用设计系统）
navItems=[
  {icon:"home",label:"首页",active:false},
  {icon:"users",label:"患者管理",active:true},
  {icon:"heart",label:"慢病管理",active:false},
  {icon:"calendar",label:"随访管理",active:false},
  {icon:"clipboard",label:"问卷管理",active:false},
  {icon:"bell",label:"健康预警",active:false}
]
```

- [ ] **Step 3: 创建搜索和筛选区**

```javascript
// 页面标题区
headerArea=I(mainContent,{type:"frame",layout:"horizontal",width:"fill_container",justifyContent:"space_between",alignItems:"center"})
pageTitle=I(headerArea,{type:"text",content:"患者管理",fontSize:24,fontWeight:"600",fill:"$text-primary"})
addBtn=I(headerArea,{type:"ref",ref:"Button/Primary",descendants:{"label":{content:"+ 新增患者"}}})

// 搜索筛选区
searchArea=I(mainContent,{type:"frame",layout:"horizontal",width:"fill_container",gap:16})
searchInput=I(searchArea,{type:"ref",ref:"Input/Group",width:300,descendants:{"placeholder":{content:"搜索患者姓名/手机号..."}}})
filterBtn=I(searchArea,{type:"ref",ref:"Button/Default",descendants:{"label":{content:"筛选"}}})
```

- [ ] **Step 4: 创建数据表格**

```javascript
// 表格容器
tableContainer=I(mainContent,{type:"frame",layout:"vertical",width:"fill_container",fill:"#FFFFFF",cornerRadius:"$radius-md",stroke:{fill:"$border-secondary",thickness:1}})

// 表头
tableHeader=I(tableContainer,{type:"frame",layout:"horizontal",width:"fill_container",height:48,padding:[0,16],fill:"#FAFAFA",stroke:{fill:"$border-secondary",thickness:{bottom:1}},alignItems:"center"})
headerCells=["姓名","性别","年龄","手机号","慢病类型","健康状态","操作"]

// 数据行（示例3行）
for(i=0;i<3;i++){
  tableRow=I(tableContainer,{type:"frame",layout:"horizontal",width:"fill_container",height:56,padding:[0,16],stroke:{fill:"$border-secondary",thickness:{bottom:1}},alignItems:"center"})
  // 单元格内容...
}
```

- [ ] **Step 5: 创建分页组件**

```javascript
// 分页区
pagination=I(mainContent,{type:"frame",layout:"horizontal",width:"fill_container",justifyContent:"end",gap:8})
pageInfo=I(pagination,{type:"text",content:"共 156 条",fontSize:14,fill:"$text-secondary"})
pageButtons=I(pagination,{type:"frame",layout:"horizontal",gap:4})
```

- [ ] **Step 6: 导出并保存**

导出到 `exports/patient-list.png`，保存到 `pages/patient/patient-list.pen`

---

## Task 4: 设计患者详情页面

**Files:**
- Create: `design-pencil/pages/patient/patient-detail.pen`

**设计规格:**
- 尺寸: 1440x900px
- 布局: 侧边栏 + 主内容区（上部基本信息卡片区 + 下部Tab详情区）
- 组件: 信息卡片、Tab导航、数据图表

- [ ] **Step 1: 创建页面基础布局**（复用Task 3的侧边栏）

- [ ] **Step 2: 创建患者基本信息卡片**

```javascript
// 患者信息卡片
patientCard=I(mainContent,{type:"frame",layout:"horizontal",width:"fill_container",fill:"#FFFFFF",cornerRadius:"$radius-md",padding:24,gap:24})

// 头像区
avatarArea=I(patientCard,{type:"frame",layout:"vertical",width:120,gap:12,alignItems:"center"})
avatar=I(avatarArea,{type:"ellipse",width:80,height:80,fill:"#E6F7FF"})
avatarName=I(avatarArea,{type:"text",content:"张三",fontSize:16,fontWeight:"600",fill:"$text-primary"})

// 信息区
infoArea=I(patientCard,{type:"frame",layout:"vertical",width:"fill_container",gap:16})
infoRows=I(infoArea,{type:"frame",layout:"horizontal",width:"fill_container",gap:48})
// 基本信息：性别、年龄、手机号、身份证等
```

- [ ] **Step 3: 创建Tab导航区**

```javascript
// Tab容器
tabContainer=I(mainContent,{type:"frame",layout:"vertical",width:"fill_container",fill:"#FFFFFF",cornerRadius:"$radius-md"})

// Tab导航
tabNav=I(tabContainer,{type:"frame",layout:"horizontal",width:"fill_container",height:48,padding:[0,24],stroke:{fill:"$border-secondary",thickness:{bottom:1}},alignItems:"center",gap:32})
tabItems=["健康档案","随访记录","慢病管理","问卷记录"]
```

- [ ] **Step 4: 创建健康指标展示区**

```javascript
// 健康指标卡片组
metricsRow=I(tabContent,{type:"frame",layout:"horizontal",width:"fill_container",gap:16})

// 使用设计系统的健康指标卡片
metricCards=[
  {label:"血压",value:"120/80",status:"正常",color:"$success-500"},
  {label:"血糖",value:"5.6",status:"正常",color:"$success-500"},
  {label:"体重",value:"65kg",status:"正常",color:"$primary-500"},
  {label:"健康评分",value:"85",status:"良好",color:"$success-500"}
]
```

- [ ] **Step 5: 导出并保存**

---

## Task 5: 设计慢病列表页面

**Files:**
- Create: `design-pencil/pages/chronic/chronic-list.pen`

**设计规格:**
- 尺寸: 1440x900px
- 特色: 疾病分类筛选、预警等级标识

- [ ] **Step 1: 创建页面布局**（复用基础布局）

- [ ] **Step 2: 创建疾病分类筛选**

```javascript
// 分类标签组
categoryTabs=I(mainContent,{type:"frame",layout:"horizontal",width:"fill_container",gap:8})
categories=["全部","高血压","糖尿病","冠心病","脑卒中","慢阻肺"]
```

- [ ] **Step 3: 创建慢病卡片列表**

```javascript
// 卡片网格
cardGrid=I(mainContent,{type:"frame",layout:"horizontal",width:"fill_container",gap:16,wrap:true})

// 慢病卡片
chronicCard=I(cardGrid,{type:"frame",layout:"vertical",width:280,fill:"#FFFFFF",cornerRadius:"$radius-md",padding:20,gap:12})
```

- [ ] **Step 4: 添加预警标识**（使用设计系统的Tag组件）

- [ ] **Step 5: 导出并保存**

---

## Task 6: 设计慢病详情页面

**Files:**
- Create: `design-pencil/pages/chronic/chronic-detail.pen`

- [ ] **Step 1: 创建患者信息摘要**

- [ ] **Step 2: 创建病情趋势图表区**

- [ ] **Step 3: 创建用药记录列表**

- [ ] **Step 4: 创建随访计划时间线**

- [ ] **Step 5: 导出并保存**

---

## Task 7: 设计随访列表页面

**Files:**
- Create: `design-pencil/pages/followup/followup-list.pen`

- [ ] **Step 1: 创建筛选区（日期范围、状态、类型）**

- [ ] **Step 2: 创建随访任务表格**

- [ ] **Step 3: 添加状态标签**

- [ ] **Step 4: 创建批量操作栏**

- [ ] **Step 5: 导出并保存**

---

## Task 8: 设计随访执行页面

**Files:**
- Create: `design-pencil/pages/followup/followup-execution.pen`

- [ ] **Step 1: 创建随访表单布局**

- [ ] **Step 2: 创建健康数据录入区**

- [ ] **Step 3: 创建问卷填写区**

- [ ] **Step 4: 创建随访总结区**

- [ ] **Step 5: 导出并保存**

---

## Task 9: 设计问卷列表页面

**Files:**
- Create: `design-pencil/pages/questionnaire/questionnaire-list.pen`

- [ ] **Step 1: 创建问卷分类标签**

- [ ] **Step 2: 创建问卷卡片列表**

- [ ] **Step 3: 添加问卷状态标识**

- [ ] **Step 4: 创建操作按钮组**

- [ ] **Step 5: 导出并保存**

---

## Task 10: 设计问卷创建页面

**Files:**
- Create: `design-pencil/pages/questionnaire/questionnaire-create.pen`

- [ ] **Step 1: 创建问卷基本信息表单**

- [ ] **Step 2: 创建题目编辑区**

- [ ] **Step 3: 创建题目类型选择器**

- [ ] **Step 4: 创建预览/发布按钮**

- [ ] **Step 5: 导出并保存**

---

## Task 11: 设计健康预警中心页面

**Files:**
- Create: `design-pencil/pages/health/health-alert.pen`

- [ ] **Step 1: 创建预警统计卡片区**

```javascript
// 统计卡片
statsCards=I(mainContent,{type:"frame",layout:"horizontal",width:"fill_container",gap:16})
stats=[
  {label:"P0紧急",value:12,color:"$alert-p0"},
  {label:"P1重要",value:28,color:"$alert-p1"},
  {label:"P2一般",value:45,color:"$alert-p2"},
  {label:"P3提示",value:67,color:"$alert-p3"}
]
```

- [ ] **Step 2: 创建预警列表**（使用AlertCard组件）

- [ ] **Step 3: 创建预警详情面板**

- [ ] **Step 4: 创建处理操作区**

- [ ] **Step 5: 导出并保存**

---

## Task 12: 设计CDR首页

**Files:**
- Create: `design-pencil/pages/cdr/cdr-homepage.pen`

- [ ] **Step 1: 创建数据概览卡片区**

- [ ] **Step 2: 创建数据趋势图表**

- [ ] **Step 3: 创建快捷入口区**

- [ ] **Step 4: 创建最近访问记录**

- [ ] **Step 5: 导出并保存**

---

## Task 13: 设计AI智能分析页面

**Files:**
- Create: `design-pencil/pages/ai/ai-analysis.pen`

- [ ] **Step 1: 创建AI对话界面**

- [ ] **Step 2: 创建分析结果展示区**

- [ ] **Step 3: 创建建议推荐区**

- [ ] **Step 4: 创建历史记录侧边栏**

- [ ] **Step 5: 导出并保存**

---

## Task 14: 设计成就中心页面

**Files:**
- Create: `design-pencil/pages/gamification/achievement-center.pen`

- [ ] **Step 1: 创建用户积分展示**

- [ ] **Step 2: 创建成就徽章墙**

- [ ] **Step 3: 创建排行榜区**

- [ ] **Step 4: 创建任务进度区**

- [ ] **Step 5: 导出并保存**

---

## Task 15: 设计权限管理页面

**Files:**
- Create: `design-pencil/pages/settings/permission-management.pen`

- [ ] **Step 1: 创建角色列表**

- [ ] **Step 2: 创建权限树形结构**

- [ ] **Step 3: 创建用户分配区**

- [ ] **Step 4: 创建操作日志**

- [ ] **Step 5: 导出并保存**

---

## Task 16: 设计个人中心页面

**Files:**
- Create: `design-pencil/pages/settings/personal-center.pen`

- [ ] **Step 1: 创建个人信息卡片**

- [ ] **Step 2: 创建安全设置区**

- [ ] **Step 3: 创建偏好设置区**

- [ ] **Step 4: 创建操作历史**

- [ ] **Step 5: 导出并保存**

---

## Task 17: 批量导出所有设计稿

**Files:**
- Export: `design-pencil/exports/*.png`

- [ ] **Step 1: 导出所有页面为PNG格式（2x分辨率）**

- [ ] **Step 2: 导出所有页面为PDF格式（用于打印评审）**

- [ ] **Step 3: 创建设计稿索引页面**

- [ ] **Step 4: 生成设计稿清单**

---

## Task 18: 创建评审文档

**Files:**
- Create: `design-pencil/DESIGN_REVIEW.md`

- [ ] **Step 1: 创建设计评审文档**

```markdown
# 健康管理系统UI设计评审文档

## 设计概览
- 设计页面总数：16个
- 设计系统文件：design-system.pen
- 组件复用率：85%

## 页面清单
[列出所有页面及其缩略图]

## 设计规范遵循情况
[检查每个页面是否符合设计规范]

## 待评审项目
- [ ] 整体视觉风格
- [ ] 交互流程
- [ ] 信息架构
- [ ] 响应式适配
```

- [ ] **Step 2: 添加每个页面的评审要点**

- [ ] **Step 3: 创建评审反馈表格**

---

## 验证清单

### 设计一致性检查
- [ ] 所有页面使用统一的色彩系统
- [ ] 字体大小符合设计规范
- [ ] 间距使用$space-*变量
- [ ] 圆角使用$radius-*变量

### 组件复用检查
- [ ] 按钮使用Button/Primary、Button/Default组件
- [ ] 输入框使用Input/Group组件
- [ ] 标签使用Tag/P0-P3组件
- [ ] 预警卡片使用AlertCard组件

### 可访问性检查
- [ ] 文字对比度符合WCAG AA标准
- [ ] 交互元素有明确的焦点状态
- [ ] 图标有对应的文字说明

---

## 执行建议

**推荐使用Subagent-Driven方式执行：**
1. 每个Task分配给一个独立的子代理
2. 每完成一个Task进行设计评审
3. 评审通过后继续下一个Task
4. 所有Task完成后进行整体评审

**预计时间：**
- 每个页面设计：15-30分钟
- 总计：约8-12小时

---

## 附录：设计系统组件引用

```javascript
// 按钮组件
Button/Primary    // 主要按钮（蓝色）
Button/Default    // 默认按钮（白色边框）
Button/Danger     // 危险按钮（红色）

// 输入框组件
Input/Group       // 带标签的输入框组

// 标签组件
Tag/P0           // 紧急（红色）
Tag/P1           // 重要（橙色）
Tag/P2           // 一般（蓝色）
Tag/P3           // 提示（绿色）

// 卡片组件
Card/Basic       // 基础卡片
AlertCard/P0     // P0预警卡片
AlertCard/P1     // P1预警卡片
HealthCard/Metric // 健康指标卡片
```

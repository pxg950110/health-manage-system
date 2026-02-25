# 前端开发任务清单

## 开发信息

| 项目 | 内容 |
|------|------|
| 开发者 | 前端工程师 |
| 开始日期 | 2026-02-25 |
| 框架 | Vue 3 + TypeScript |
| 组件库 | Element Plus |

---

## 一、开发环境

### 1.1 本地环境

| 工具 | 版本 |
|------|------|
| Node.js | 18.x+ |
| npm/pnpm | 最新版 |
| IDE | VS Code |

### 1.2 启动命令

```bash
cd health-web-admin
npm install
npm run dev
```

### 1.3 访问地址

| 地址 | 说明 |
|------|------|
| http://localhost:3000 | 开发服务器 |
| http://localhost:9100 | API Gateway |
| http://localhost:9100/swagger-ui.html | API 文档 |

---

## 二、开发任务

### 2.1 高优先级

#### 任务 1: 登录流程测试与完善

**文件**: `src/views/login/index.vue`

**功能点**:
- [ ] 登录表单验证
- [ ] 登录 API 调用
- [ ] Token 存储到 localStorage
- [ ] 登录成功跳转到首页
- [ ] 错误提示处理

**API**:
```typescript
POST /api/auth/login
Body: { username: string, password: string }
Response: { token: string, user: UserInfo }
```

---

#### 任务 2: 患者列表页面

**文件**: `src/views/patients/index.vue`

**功能点**:
- [ ] 患者列表表格
- [ ] 搜索筛选功能
- [ ] 分页功能
- [ ] 点击行跳转详情
- [ ] 新增患者按钮

**API**:
```typescript
GET /api/management/patients?page=1&size=20&keyword=xxx
Response: { total: number, list: Patient[] }
```

**字段**:
| 字段 | 说明 |
|------|------|
| patientNo | 患者编号 |
| name | 姓名 |
| gender | 性别 |
| age | 年龄 |
| phone | 手机号 |
| status | 状态 |

---

#### 任务 3: 患者详情页面

**文件**: `src/views/patients/detail.vue`

**功能点**:
- [ ] 基本信息展示
- [ ] Tab 切换 (基本信息/健康档案/检验记录/随访)
- [ ] 风险评分展示
- [ ] 返回列表按钮

**API**:
```typescript
GET /api/management/patients/{id}
GET /api/management/chronic-records?patientId={id}
GET /api/data/cdr/lab-reports?empi={empi}
```

---

### 2.2 中优先级

#### 任务 4: 检验报告详情页面

**文件**: `src/views/cdr/lab-report/detail.vue`

**功能点**:
- [ ] 报告基本信息
- [ ] 检验结果表格
- [ ] 异常结果高亮
- [ ] 趋势图入口
- [ ] 导出/打印功能

---

#### 任务 5: 检验趋势分析页面

**文件**: `src/views/cdr/lab-trend/index.vue`

**功能点**:
- [ ] ECharts 折线图
- [ ] 参考范围线
- [ ] 时间范围筛选
- [ ] 异常点标记

---

#### 任务 6: 智能搜索页面

**文件**: `src/views/smart-search/index.vue`

**功能点**:
- [ ] 自然语言输入框
- [ ] 搜索建议
- [ ] 搜索结果展示
- [ ] 结果分页

---

### 2.3 低优先级

#### 任务 7: 慢病档案详情页面

**文件**: `src/views/chronic/detail.vue`

#### 任务 8: 随访记录页面

**文件**: `src/views/follow-up/index.vue`

---

## 三、API 接口定义

### 3.1 接口文件结构

```
src/api/
├── auth.ts       # 认证相关
├── patient.ts    # 患者相关
├── cdr.ts        # CDR数据
├── chronic.ts    # 慢病管理
├── ai.ts         # AI服务
└── questionnaire.ts # 问卷
```

### 3.2 接口示例

```typescript
// src/api/auth.ts
export interface LoginParams {
  username: string
  password: string
}

export interface LoginResult {
  token: string
  user: UserInfo
}

export function login(params: LoginParams) {
  return request.post<LoginResult>('/api/auth/login', params)
}

// src/api/patient.ts
export interface Patient {
  id: number
  patientNo: string
  name: string
  gender: string
  age: number
  phone: string
  status: string
}

export function getPatientList(params: { page: number; size: number; keyword?: string }) {
  return request.get<{ total: number; list: Patient[] }>('/api/management/patients', { params })
}

export function getPatientDetail(id: number) {
  return request.get<Patient>(`/api/management/patients/${id}`)
}

// src/api/cdr.ts
export interface LabReport {
  id: number
  reportId: string
  empi: string
  patientName: string
  examType: string
  reportDate: string
  reportStatus: string
}

export interface LabResult {
  id: number
  itemCode: string
  itemName: string
  resultValue: string
  resultUnit: string
  referenceRange: string
  abnormalFlag: string // N/H/L
}

export function getLabReportList(params: { empi?: string; page: number; size: number }) {
  return request.get<{ total: number; list: LabReport[] }>('/api/data/cdr/lab-reports', { params })
}

export function getLabReportDetail(id: number) {
  return request.get<LabReport>(`/api/data/cdr/lab-reports/${id}`)
}

export function getLabResults(reportId: number) {
  return request.get<LabResult[]>('/api/data/cdr/lab-results', { params: { reportId } })
}

// src/api/ai.ts
export interface SmartSearchParams {
  query: string
}

export interface SmartSearchResult {
  searchConditions: any
  results: any[]
  total: number
  explanation: string
}

export function smartSearch(params: SmartSearchParams) {
  return request.post<SmartSearchResult>('/api/ai/smart-search', params)
}
```

---

## 四、组件开发

### 4.1 通用组件

| 组件 | 路径 | 说明 |
|------|------|------|
| PageHeader | `components/PageHeader.vue` | 页面标题 |
| SearchForm | `components/SearchForm.vue` | 搜索表单 |
| DataTable | `components/DataTable.vue` | 数据表格 |
| StatusTag | `components/StatusTag.vue` | 状态标签 |
| RiskScore | `components/RiskScore.vue` | 风险评分 |

### 4.2 业务组件

| 组件 | 路径 | 说明 |
|------|------|------|
| PatientCard | `components/patient/PatientCard.vue` | 患者卡片 |
| LabResultTable | `components/cdr/LabResultTable.vue` | 检验结果表格 |
| TrendChart | `components/cdr/TrendChart.vue` | 趋势图表 |

---

## 五、状态管理

### 5.1 Store 结构

```
src/stores/
├── user.ts      # 用户状态
├── patient.ts   # 患者状态
└── app.ts       # 应用状态
```

### 5.2 用户状态示例

```typescript
// src/stores/user.ts
import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: null as UserInfo | null
  }),
  
  getters: {
    isLoggedIn: (state) => !!state.token
  },
  
  actions: {
    setToken(token: string) {
      this.token = token
      localStorage.setItem('token', token)
    },
    
    logout() {
      this.token = ''
      this.userInfo = null
      localStorage.removeItem('token')
    }
  }
})
```

---

## 六、路由配置

### 6.1 路由结构

```typescript
// src/router/index.ts
const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue')
      },
      {
        path: 'patients',
        name: 'PatientList',
        component: () => import('@/views/patients/index.vue')
      },
      {
        path: 'patients/:id',
        name: 'PatientDetail',
        component: () => import('@/views/patients/detail.vue')
      },
      {
        path: 'cdr/lab-reports/:id',
        name: 'LabReportDetail',
        component: () => import('@/views/cdr/lab-report/detail.vue')
      },
      {
        path: 'smart-search',
        name: 'SmartSearch',
        component: () => import('@/views/smart-search/index.vue')
      }
    ]
  }
]
```

---

## 七、开发规范

### 7.1 命名规范

| 类型 | 规范 | 示例 |
|------|------|------|
| 组件 | PascalCase | `PatientList.vue` |
| 变量 | camelCase | `patientList` |
| 常量 | UPPER_SNAKE_CASE | `API_BASE_URL` |
| CSS类 | kebab-case | `patient-card` |

### 7.2 代码规范

- 使用 TypeScript
- 使用 Composition API
- 使用 `<script setup>` 语法
- 组件 Props 添加类型定义

### 7.3 Git 提交规范

```
feat: 新功能
fix: 修复bug
docs: 文档更新
style: 代码格式
refactor: 重构
test: 测试
chore: 构建/工具
```

---

## 八、开发进度

| 任务 | 状态 | 进度 |
|------|------|------|
| 登录流程 | ⏳ 待开始 | 0% |
| 患者列表 | ⏳ 待开始 | 0% |
| 患者详情 | ⏳ 待开始 | 0% |
| 检验报告详情 | ⏳ 待开始 | 0% |
| 检验趋势 | ⏳ 待开始 | 0% |
| 智能搜索 | ⏳ 待开始 | 0% |

---

*文档版本: v1.0*
*创建日期: 2026-02-25*

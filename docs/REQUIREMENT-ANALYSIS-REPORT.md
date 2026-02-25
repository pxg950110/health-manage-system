# 需求设计分析报告

## 文档信息

| 项目 | 内容 |
|------|------|
| 版本 | v1.0 |
| 日期 | 2026-02-25 |
| 分析师 | 需求分析师 |
| 状态 | 已完成 |

---

## 一、需求分析概述

### 1.1 分析范围

| 模块 | 内容 |
|------|------|
| 系统架构 | 服务架构、端口配置、命名规范 |
| 数据模型 | 实体定义、数据库表结构、字段命名 |
| 功能模块 | 明细页面、智能搜索、AI分析 |
| 接口设计 | API定义、数据获取、前后端交互 |
| 开发规范 | 命名规范、代码规范、文档规范 |

### 1.2 产出文档

| 文档 | 路径 | 说明 |
|------|------|------|
| 命名规范 | `docs/NAMING-CONVENTION.md` | 全局命名规范 |
| 问题清单 | `docs/ISSUE-LIST.md` | 联调问题清单 |
| 任务分配 | `docs/TASK-ASSIGNMENT.md` | 开发任务分配 |
| 明细页面需求 | `docs/REQUIREMENT-DETAIL-PAGE.md` | 明细页面功能分析 |
| 智能搜索设计 | `docs/SMART-SEARCH-DESIGN.md` | GLM5智能搜索设计 |
| 开发指南 | `docs/DEV-GUIDE.md` | 前后端开发指南 |
| 测试报告 | `docs/TEST-REPORT.md` | 功能测试报告 |

---

## 二、命名规范分析

### 2.1 核心字段规范

| 含义 | 统一命名 | 类型 | 使用场景 |
|------|----------|------|----------|
| 患者ID | `patientId` | Long | 系统内部标识 |
| 患者编号 | `patientNo` | String | 业务编号 |
| EMPI | `empiId` | String | CDR域患者主索引 |
| 科室编码 | `deptCode` | String | 科室业务编码 |
| 科室名称 | `deptName` | String | 科室名称 |
| 员工类型 | `employmentType` | String | 员工类型 |
| 启用状态 | `isActive` | Boolean | 布尔状态 |
| 记录状态 | `status` | Integer | 多值状态 |

### 2.2 时间字段规范

| 含义 | 命名 | 类型 |
|------|------|------|
| 创建时间 | `createdAt` | LocalDateTime |
| 更新时间 | `updatedAt` | LocalDateTime |
| 入院日期 | `admissionDate` | LocalDateTime |
| 出院日期 | `dischargeDate` | LocalDateTime |
| 诊断日期 | `diagnosisDate` | LocalDate |
| 随访日期 | `followUpDate` | LocalDate |

### 2.3 命名规范决策

| 场景 | 决策 | 说明 |
|------|------|------|
| 系统内部患者标识 | `patientId` | Long类型主键 |
| CDR域患者标识 | `empiId` | String类型主索引 |
| 科室业务编码 | `deptCode` | 统一使用Code |
| 员工类型 | `employmentType` | 不使用staffType |

---

## 三、明细页面需求分析

### 3.1 页面清单

#### 患者相关
| 页面 | 路由 | 优先级 |
|------|------|--------|
| 患者详情 | `/patients/:id` | 高 |
| CDR患者详情 | `/cdr/patients/:empi` | 高 |

#### CDR数据明细
| 页面 | 路由 | 优先级 |
|------|------|--------|
| 检验报告详情 | `/cdr/lab-report/:id` | 高 |
| 检验趋势分析 | `/cdr/lab-trend/:empi/:itemCode` | 中 |
| 检查报告详情 | `/cdr/exam-report/:id` | 中 |
| 诊断记录详情 | `/cdr/diagnosis/:id` | 低 |
| 处方详情 | `/cdr/prescription/:id` | 低 |

#### 慢病管理
| 页面 | 路由 | 优先级 |
|------|------|--------|
| 慢病档案详情 | `/chronic/record/:id` | 高 |
| 随访记录详情 | `/chronic/followup/:id` | 中 |

### 3.2 数据获取API

#### 患者详情
```
GET /api/management/patients/{id}
GET /api/data/cdr/patients/{empi}
GET /api/management/chronic-records?patientId={id}
GET /api/data/cdr/lab-reports?empi={empi}
```

#### 检验报告详情
```
GET /api/data/cdr/lab-reports/{id}
GET /api/data/cdr/lab-results?reportId={id}
GET /api/data/cdr/lab-trend?empi={empi}&itemCode={code}
```

#### 慢病档案详情
```
GET /api/management/chronic-records/{id}
GET /api/management/follow-up-records?chronicRecordId={id}
```

### 3.3 交互流程

```
列表页 → 点击行 → 详情页
                    ↓
              并行加载数据
                    ↓
              渲染页面
                    ↓
         点击子项 → 子详情页
```

### 3.4 功能要点

| 功能 | 说明 |
|------|------|
| 并行加载 | 多个API同时请求提升性能 |
| Tab切换 | 按需加载数据 |
| 异常高亮 | 检验结果异常值标记 |
| 趋势图表 | 折线图展示历史变化 |
| 导出打印 | 支持PDF导出和打印 |

---

## 四、智能搜索需求分析

### 4.1 功能描述

通过自然语言描述，使用GLM5模型将用户输入转换为结构化检索条件，实现智能数据检索。

### 4.2 架构设计

```
用户输入 (自然语言)
       ↓
    GLM5 解析
       ↓
  检索条件 JSON
       ↓
   数据库查询
       ↓
    返回结果
```

### 4.3 检索条件JSON Schema

```json
{
  "dataType": "chronic_records",
  "conditions": [
    { "field": "diseaseName", "operator": "contains", "value": "糖尿病" },
    { "field": "status", "operator": "eq", "value": "active" }
  ],
  "sort": { "field": "riskScore", "order": "desc" },
  "pagination": { "page": 1, "size": 20 },
  "explanation": "查找状态为活跃的糖尿病患者"
}
```

### 4.4 可检索数据类型

| 数据类型 | 说明 |
|----------|------|
| patients | 患者基本信息 |
| lab_reports | 检验报告 |
| exam_reports | 检查报告 |
| diagnoses | 诊断记录 |
| chronic_records | 慢病档案 |
| follow_ups | 随访记录 |

### 4.5 搜索示例

| 用户输入 | 解析结果 |
|----------|----------|
| 查找最近一个月血糖偏高的糖尿病患者 | diseaseName=糖尿病 + abnormalFlag=H |
| 查找高血压控制不佳的老年患者 | diseaseName=高血压 + ageGte=60 |
| 查找需要随访的慢病患者 | nextFollowUp <= 今天 |

---

## 五、API接口需求

### 5.1 接口清单

#### 认证服务 (9101)
| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/auth/login` | POST | 用户登录 |
| `/api/auth/logout` | POST | 用户登出 |
| `/api/auth/refresh` | POST | 刷新Token |

#### 数据服务 (9103)
| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/cdr/patients` | GET | CDR患者列表 |
| `/api/cdr/patients/{empi}` | GET | CDR患者详情 |
| `/api/cdr/lab-reports` | GET | 检验报告列表 |
| `/api/cdr/lab-reports/{id}` | GET | 检验报告详情 |
| `/api/cdr/lab-results` | GET | 检验结果列表 |
| `/api/cdr/lab-trend` | GET | 检验趋势数据 |
| `/api/cdr/exam-reports` | GET | 检查报告列表 |
| `/api/cdr/diagnoses` | GET | 诊断记录列表 |

#### 管理服务 (9106)
| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/management/patients` | GET | 患者列表 |
| `/api/management/patients/{id}` | GET | 患者详情 |
| `/api/management/chronic-records` | GET | 慢病档案列表 |
| `/api/management/chronic-records/{id}` | GET | 慢病档案详情 |
| `/api/management/follow-up-records` | GET | 随访记录列表 |

#### AI服务 (9105)
| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/ai/smart-search` | POST | 智能搜索 |
| `/api/ai/parse-query` | POST | 解析自然语言 |
| `/api/ai/analyze/risk` | POST | 风险评估 |

#### 问卷服务 (9104)
| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/questionnaire/templates` | GET | 问卷模板列表 |
| `/api/questionnaire/templates/{id}` | GET | 问卷模板详情 |
| `/api/questionnaire/submit` | POST | 提交问卷答案 |

### 5.2 接口规范

| 规范 | 说明 |
|------|------|
| 认证 | 所有API需携带Token |
| 分页 | 使用page/size参数 |
| 响应格式 | `{ code, message, data }` |
| 时间格式 | ISO 8601: `YYYY-MM-DDTHH:mm:ss` |

---

## 六、数据模型需求

### 6.1 核心实体

#### 患者实体
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键 |
| patientNo | String | 患者编号 |
| name | String | 姓名 |
| gender | String | 性别 |
| birthDate | LocalDate | 出生日期 |
| idCard | String | 身份证 |
| phone | String | 手机号 |
| empiId | String | EMPI |

#### 慢病档案实体
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键 |
| patientId | Long | 患者ID |
| patientName | String | 患者姓名 |
| diseaseName | String | 疾病名称 |
| diseaseCategory | String | 疾病分类 |
| diagnosisDate | LocalDate | 诊断日期 |
| severity | String | 严重程度 |
| status | String | 管理状态 |
| riskScore | Integer | 风险评分 |

#### 检验报告实体
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键 |
| reportId | String | 报告ID |
| empi | String | 患者EMPI |
| examType | String | 检验类型 |
| reportDate | LocalDateTime | 报告日期 |
| reportStatus | String | 报告状态 |

#### 检验结果实体
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键 |
| reportId | Long | 报告ID |
| itemCode | String | 项目编码 |
| itemName | String | 项目名称 |
| resultValue | String | 结果值 |
| resultUnit | String | 单位 |
| referenceRange | String | 参考范围 |
| abnormalFlag | String | 异常标志 |

### 6.2 数据关系

```
Patient (1) ──────< ChronicDiseaseRecord (N)
    │
    │
    └── EMPI ──────< CdrLabReport (N)
                         │
                         └──< CdrLabResult (N)
```

---

## 七、开发任务分配

### 7.1 高优先级任务

| 任务 | 负责人 | 状态 |
|------|--------|------|
| Management Service 启动修复 | 后端 | ⏳ 进行中 |
| 患者详情页面开发 | 前端 | ⏳ 待开始 |
| 检验报告详情页面 | 前端 | ⏳ 待开始 |
| 智能搜索API开发 | 后端 | ⏳ 待开始 |
| GLM5集成 | 后端 | ⏳ 待开始 |

### 7.2 中优先级任务

| 任务 | 负责人 |
|------|--------|
| 检验趋势分析页面 | 前端 |
| 慢病档案详情页面 | 前端 |
| Repository单元测试 | 后端 |
| API文档完善 | 后端 |

---

## 八、风险与待确认事项

### 8.1 待确认事项

| 问题 | 需确认人 | 影响 |
|------|----------|------|
| 患者详情是否需要编辑功能 | 产品经理 | 功能范围 |
| 多项指标对比功能 | 产品经理 | 趋势分析页面 |
| 导出报告格式 | 产品经理 | 导出功能 |
| 打印功能需求 | 产品经理 | 打印功能 |
| 数据权限控制规则 | 架构师 | 安全性 |

### 8.2 风险项

| 风险 | 影响 | 缓解措施 |
|------|------|----------|
| GLM5 API调用延迟 | 用户体验 | 添加加载动画和缓存 |
| 数据量大时查询性能 | 系统性能 | 添加分页和索引 |
| 命名不一致导致bug | 代码质量 | 统一命名规范 |

---

## 九、总结

### 9.1 已完成工作

| 工作项 | 状态 |
|--------|------|
| 命名规范定义 | ✅ 完成 |
| 问题清单整理 | ✅ 完成 |
| 任务分配 | ✅ 完成 |
| 明细页面需求分析 | ✅ 完成 |
| 智能搜索设计 | ✅ 完成 |
| API接口定义 | ✅ 完成 |
| 数据模型定义 | ✅ 完成 |

### 9.2 产出文档

| 文档 | 路径 |
|------|------|
| 命名规范 | `docs/NAMING-CONVENTION.md` |
| 问题清单 | `docs/ISSUE-LIST.md` |
| 任务分配 | `docs/TASK-ASSIGNMENT.md` |
| 明细页面需求 | `docs/REQUIREMENT-DETAIL-PAGE.md` |
| 智能搜索设计 | `docs/SMART-SEARCH-DESIGN.md` |
| 开发指南 | `docs/DEV-GUIDE.md` |
| 测试报告 | `docs/TEST-REPORT.md` |
| 需求设计分析报告 | `docs/REQUIREMENT-ANALYSIS-REPORT.md` |

### 9.3 下一步工作

1. **产品经理**：确认待定事项
2. **架构师**：审核技术方案
3. **后端开发**：开始API开发
4. **前端开发**：开始页面开发
5. **测试**：准备测试用例

---

*报告版本: v1.0*
*完成日期: 2026-02-25*

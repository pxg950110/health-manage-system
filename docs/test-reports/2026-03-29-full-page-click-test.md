# 全页面点击测试报告

> 测试时间: 2026-03-29 20:04 ~ 20:15
> 测试人: Claude AI 自动化测试
> 环境: localhost:3000, 后端 8080-8085 全部运行中

---

## 一、API接口状态汇总

### 图例
- ✅ 有数据  ⚠️ 空数据  ❌ 错误  🔧 Bug

### 1. 仪表板 (Dashboard) `/`

| API | 状态 | 数据情况 |
|-----|------|---------|
| `GET /api/dashboard/overview` | 200 ✅ | totalPatients:100, todayNew:0, pendingFollowUp:0, highRisk:23 |
| `GET /api/dashboard/chronic-stats` | 200 ✅ | 冠心病3人, 高血压1人 |
| `GET /api/dashboard/todos` | 200 ✅ | 1条待办(复查提醒, count:0) |
| `GET /api/dashboard/activities?limit=5` | 200 ✅ | 5条活动记录 |
| `GET /api/chronic-disease-config/component-library/published` | 200 ⚠️ | 空数组 |

### 2. 患者管理 `/patient`

| API | 状态 | 数据情况 |
|-----|------|---------|
| `GET /api/management/patients/search?page=0&size=10` | 200 ✅ | 100条患者数据 |
| `GET /api/management/patients/statistics` | 200 🔧 | total:100但 inManagement:0, notManaged:0, pendingFollowUp:0 |

**前端Bug**: 性别列显示"-"，但API返回了gender值("男"/"女")
**前端Bug**: 管理状态/专病标签/所属科室列均为空

### 3. 患者详情 `/patient/:id`

| API | 状态 | 数据情况 |
|-----|------|---------|
| `GET /api/management/patients/:id` | 200 ✅ | 完整患者信息 |
| `GET /api/management/visits/patient/:id/current` | 200 ✅ | 当前就诊信息 |
| `GET /api/management/patients/:id/follow-ups` | 200 ⚠️ | 空数组 |
| `GET /api/management/patients/:id/health-records` | 200 ⚠️ | 空数组 |

**前端Bug**: 头部性别显示"女"，但API返回gender="男" (张建国应为男)

### 4. 专病管理中心 `/special-disease`

| API | 状态 | 数据情况 |
|-----|------|---------|
| `GET /api/management/special-disease/types?status=active` | 200 ✅ | 5种病种 |
| `GET /api/management/special-disease/statistics` | 200 ✅ | total:5, active:5, pendingFollowUp:1 |

**前端Bug**: 每种病种卡片显示"0 患者"，但实际有5个专病档案

### 5. 专病档案列表 `/special-disease/records`

| API | 状态 | 数据情况 |
|-----|------|---------|
| `GET /api/management/special-disease/search?page=1&size=10` | 200 🔧 | totalElements:5但content:[] |

**后端Bug**: 前端传`page=1`（1-indexed），后端期望`page=0`（0-indexed），导致第二页数据为空

### 6. 病种详情 `/special-disease/disease/DIABETES`

| API | 状态 | 数据情况 |
|-----|------|---------|
| `GET /api/management/special-disease/search?diseaseCode=DIABETES&size=1000` | 200 🔧 | 返回全部5条记录，diseaseCode过滤未生效 |

**后端Bug**: diseaseCode参数未正确过滤，返回所有病种数据
**前端Bug**: 概览统计全显示0

### 7. 随访管理 `/followup`

| API | 状态 | 数据情况 |
|-----|------|---------|
| `GET /api/management/follow-ups/search?...&page=0&size=10` | 200 ✅ | 500条随访记录 |
| `GET /api/management/follow-ups/statistics` | 200 ✅ | total:500, completed:500 |

**前端Bug**: "已安排"/"已逾期"卡片无数字值
**前端Bug**: 日期显示"2026-03-16T00:00:00"，ISO格式未格式化

### 8. 问卷管理 `/questionnaire`

| API | 状态 | 数据情况 |
|-----|------|---------|
| `GET /api/questionnaire/templates?...&page=0&size=10` | 200 ⚠️ | 空数组 |
| `GET /api/questionnaire/fills?...&page=0&size=10` | 500 ❌ | "用户未登录" |
| `GET /api/questionnaire/statistics` | 200 ⚠️ | 空数组 |

**后端Bug**: `/api/questionnaire/fills` 返回500 "用户未登录"，但用户已登录（其他API正常），认证透传问题

### 9. CDR数据中心 `/cdr`

| API | 状态 | 数据情况 |
|-----|------|---------|
| `GET /api/cdr/dashboard` | 200 ⚠️ | labReports:0, exams:0, diagnoses:0, prescriptions:0 |

### 10. 配置中心 - 概览 `/config-center/dashboard`

| API | 状态 | 数据情况 |
|-----|------|---------|
| `GET /api/config-center/dashboard/stats` | 500 ❌ | "No static resource" API端点不存在 |
| `GET /api/config-center/dashboard/recent-changes?limit=8` | 500 ❌ | "No static resource" API端点不存在 |

**后端Bug**: 两个API端点未实现，页面显示硬编码mock数据

### 11. 配置中心 - 数据字典 `/config-center/dictionary`

| API | 状态 | 数据情况 |
|-----|------|---------|
| `GET /api/config-center/dictionaries?pageNum=1&pageSize=20` | 200 ⚠️ | 空数据 |
| `GET /api/config-center/dictionaries?pageSize=1000` | 400 ❌ | "每页数量不能超过100" |

### 12. 配置中心 - 术语管理 `/config-center/terminology`

| API | 状态 | 数据情况 |
|-----|------|---------|
| `GET /api/management/terminology-categories/tree` | 200 ⚠️ | 空数组 |
| `GET /api/management/terminologies/search?page=0&size=20` | 200 ⚠️ | 空数据 |

### 13. 配置中心 - 标签管理 `/config-center/tag-management`

| API | 状态 | 数据情况 |
|-----|------|---------|
| `GET /api/tags/categories` | 200 ✅ | 3个分类(疾病标签, 年龄分组, 管理状态) |
| `GET /api/tags` | 200 ✅ | 12个标签 |

### 14. 配置中心 - 专病配置 `/config-center/chronic-disease`

| API | 状态 | 数据情况 |
|-----|------|---------|
| 页面内置数据 | - ✅ | 3条: COPD, 糖尿病, 高血压 (通过component-library API) |

### 15. 配置中心 - CDR模型 `/config-center/cdr-model`

| 状态 | 数据情况 |
|------|---------|
| 前端mock | ✅ 4条(患者基本信息, 检验结果, 检查报告, 处方信息) |

### 16. 配置中心 - 表模型 `/config-center/table-model`

| 状态 | 数据情况 |
|------|---------|
| 前端mock | ✅ 3条(健康记录表, 患者信息表, 随访记录表) |

### 17. 配置中心 - AI模型 `/config-center/ai-model`

| 状态 | 数据情况 |
|------|---------|
| 前端mock | ✅ 3条(健康风险评估, 健康咨询助手, 问卷答案分析) |

### 18. 配置中心 - 科室管理 `/config-center/department`

| API | 状态 | 数据情况 |
|-----|------|---------|
| `GET /api/departments` | 200 ⚠️ | 空数组 |

### 19. 配置中心 - 员工管理 `/config-center/staff`

| API | 状态 | 数据情况 |
|-----|------|---------|
| `GET /api/staff` | 200 ⚠️ | 空数组 |

### 20. 配置中心 - 主索引管理 `/config-center/empi`

| API | 状态 | 数据情况 |
|-----|------|---------|
| `GET /api/empi/search?keyword=&page=0&size=20` | 200 ⚠️ | 空数组 |

### 21. 配置中心 - 数据统计 `/config-center/statistics`

| API | 状态 | 数据情况 |
|-----|------|---------|
| `POST /api/statistics` | 200 ⚠️ | totalRecords:0, healthScore:0 |

### 22. 配置中心 - 随访模板 `/config-center/followup-template`

| API | 状态 | 数据情况 |
|-----|------|---------|
| `GET /api/management/follow-up/templates?page=0&size=20` | 500 ❌ | 服务器内部错误 |

### 23. 配置中心 - 全局设置 `/config-center/settings`

| 状态 | 数据情况 |
|------|---------|
| 前端占位 | ⚠️ "Coming soon" 未实现 |

### 24. 配置中心 - 指南文件 `/config-center/guideline`

| API | 状态 | 数据情况 |
|-----|------|---------|
| `GET /api/config-center/guidelines?pageNum=1&pageSize=20` | 200 ⚠️ | 空数据 |

---

## 二、问题分类汇总

### 🔴 P0 - 后端API错误（需立即修复）

| # | 问题 | 接口 | 影响 |
|---|------|------|------|
| 1 | API端点不存在 | `GET /api/config-center/dashboard/stats` | 配置中心概览无法获取真实数据 |
| 2 | API端点不存在 | `GET /api/config-center/dashboard/recent-changes` | 配置中心概览无法显示最近更新 |
| 3 | 服务器500错误 | `GET /api/management/follow-up/templates` | 随访模板页面无法使用 |
| 4 | 认证透传Bug | `GET /api/questionnaire/fills` 返回"用户未登录" | 问卷填写记录无法查看 |
| 5 | diseaseCode过滤不生效 | `GET /api/management/special-disease/search?diseaseCode=DIABETES` | 病种详情页显示所有患者 |

### 🟡 P1 - 前端Bug（需尽快修复）

| # | 问题 | 页面 | 影响 |
|---|------|------|------|
| 6 | 性别列显示"-" | 患者列表 | API有gender数据但未正确渲染 |
| 7 | 性别显示错误 | 患者详情 | 张建国(男)显示为"女" |
| 8 | 统计卡片全0 | 患者列表 | inManagement等字段后端返回0，需计算 |
| 9 | 分页索引不匹配 | 专病档案列表 | 前端发page=1，后端期望page=0 |
| 10 | 病种患者数0 | 专病管理中心 | 5种病种卡片均显示"0 患者" |
| 11 | 病种详情统计0 | 病种详情页 | 概览统计全部显示0 |
| 12 | 已安排/已逾期无值 | 随访管理 | 统计卡片缺少对应字段 |
| 13 | 日期格式未处理 | 随访管理 | "2026-03-16T00:00:00"原始ISO格式 |
| 14 | 管理状态等列为空 | 患者列表 | departmentName/tags/status未展示 |

### 🟢 P2 - 需要构建测试数据

| # | 模块 | 需要的数据 | 涉及API |
|---|------|-----------|---------|
| 15 | 数据字典 | ICD-10、药品、手术等字典数据 | `/api/config-center/dictionaries` |
| 16 | 术语管理 | 医学术语分类和术语 | `/api/management/terminologies` |
| 17 | 指南文件 | 临床指南文档 | `/api/config-center/guidelines` |
| 18 | 科室管理 | 医院科室树 | `/api/departments` |
| 19 | 员工管理 | 医生护士员工 | `/api/staff` |
| 20 | 主索引(EMPI) | 患者主索引映射 | `/api/empi/search` |
| 21 | CDR数据 | 检验/检查/诊断/处方记录 | `/api/cdr/dashboard` |
| 22 | 问卷模板 | 专病问卷 | `/api/questionnaire/templates` |
| 23 | 患者随访记录 | 患者维度的随访 | `/api/management/patients/:id/follow-ups` |
| 24 | 健康档案 | 患者健康档案 | `/api/management/patients/:id/health-records` |
| 25 | 组件库 | 专病组件库 | `/api/chronic-disease-config/component-library/published` |
| 26 | 专病指标数据 | 各病种核心指标历史值 | 病种详情指标趋势图 |
| 27 | 随访模板 | 专病随访模板 | `/api/management/follow-up/templates` |

---

## 三、已验证正常的功能

| 页面 | 状态 | 说明 |
|------|------|------|
| 仪表板 | ✅ 基本正常 | 4个统计卡片、慢病分布、专病库统计、待办、活动 |
| 患者列表 | ✅ 数据正常 | 100条患者，搜索分页正常 |
| 患者详情 | ✅ 基本信息正常 | 就诊历史、随访记录Tab可切换 |
| 随访管理 | ✅ 数据正常 | 500条随访记录 |
| 标签管理 | ✅ 数据正常 | 3分类12标签 |
| 专病配置 | ✅ 数据正常 | 3条专病配置 |
| CDR/表/AI模型 | ✅ Mock展示 | 前端mock数据展示正常 |
| 配置中心菜单 | ✅ 路由正常 | 15个菜单项全部可导航 |
| Settings重定向 | ✅ 正常 | /settings/* → /config-center/* |

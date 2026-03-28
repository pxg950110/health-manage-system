# 页面测试报告 - 2026/03/29

## 测试总览
共测试约30+个页面/路由，发现以下类别问题：

---

## 一、接口500错误（后端异常）

| 页面 | 接口 | 状态 |
|------|------|------|
| CDR检验报告 | `/api/cdr/lab-reports?page=1&pageSize=20` | 500 |
| CDR诊断历史 | `/api/cdr/diagnoses?page=1&pageSize=20` | 500 |
| CDR处方用药 | `/api/cdr/prescriptions?page=1&pageSize=20` | 500 |
| CDR检查报告 | `/api/cdr/exam-reports?page=1&pageSize=20` | 500 |
| CDR住院记录 | `/api/cdr/inpatient?page=1&pageSize=20` | 500 |
| 随访模板管理 | `/api/management/follow-up/templates?page=0&size=20` | 500 |
| 配置中心Dashboard | `/api/config-center/dashboard/stats` | 500 |
| 配置中心Dashboard | `/api/config-center/dashboard/recent-changes?limit=8` | 500 |
| 配置中心指南 | `/api/config-center/guidelines?pageNum=1&pageSize=20` | 500 |

## 二、接口404错误（API不存在）

| 页面 | 接口 | 状态 |
|------|------|------|
| 健康预警 | `/api/health-alerts/?limit=50` | 404 |
| 健康预警摘要 | `/api/health-alerts/summary` | 404 |
| 健康预警规则 | `/api/health-alerts/rules/` | 404 |
| 健康预警偏好 | `/api/health-alerts/preferences/` | 404 |
| 组件库管理 | `/api/component-library/all` | 404 |

## 三、接口返回空数据（需要生成Mock数据）

| 页面 | 接口 | 状态 | 说明 |
|------|------|------|------|
| 专病管理 | `/api/chronic-disease-config/list` | 200 空数组 | 无专病配置 |
| 问卷模板 | `/api/questionnaire/templates` | 200 空数组 | 无问卷模板 |
| 问卷填写 | `/api/questionnaire/fills` | 200 空数组 | 无填写记录 |
| 患者随访记录 | `/api/management/patients/{id}/follow-ups` | 200 空数组 | 患者维度随访空 |
| 患者健康档案 | `/api/management/patients/{id}/health-records` | 200 空数组 | 无健康档案 |
| CDR Dashboard | `/api/cdr/dashboard` | 200 全0 | 所有CDR数据为0 |
| 患者统计 | `/api/management/patients/statistics` | 200 全0 | inManagement/notManaged为0 |

## 四、页面报错/加载失败

| 页面 | 错误信息 |
|------|---------|
| 术语管理 | "加载术语列表失败" |
| 数据统计 | "加载失败" |
| 配置中心Dashboard | "服务暂时不可用，请稍后重试" |
| CDR检验报告 | "服务暂时不可用，请稍后重试" |

## 五、接口400错误（参数问题）

| 页面 | 接口 | 状态 |
|------|------|------|
| 配置中心数据字典 | `/api/config-center/dictionaries?pageSize=1000` | 400 |

## 六、正常工作的页面

| 页面 | 接口 | 数据量 |
|------|------|--------|
| Dashboard | `/api/dashboard/overview` | 100患者，23高危 |
| Dashboard慢病 | `/api/dashboard/chronic-stats` | 2种慢病 |
| Dashboard活动 | `/api/dashboard/activities` | 5条 |
| 患者列表 | `/api/management/patients/search` | 100条 |
| 随访列表 | `/api/management/follow-ups/search` | 500条 |
| 标签管理 | `/api/tags` | 200 |
| 科室管理 | `/api/departments` | 200 |
| 员工管理 | `/api/staff` | 200 |
| 诊断字典 | `/api/dict/diagnosis/search` | 200 |
| 手术字典 | `/api/dict/operation/search` | 200 |
| EMPI管理 | `/api/empi/search` | 200 |
| 表结构管理 | `/api/metadata/tables` | 200 |
| 配置中心数据字典 | `/api/config-center/dictionaries` | 200 |
| 配置中心专病 | 无独立API(使用前端缓存) | - |
| CDR/CDR模型/AI模型/系统设置 | 无独立API调用 | - |

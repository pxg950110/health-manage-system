# 集成测试问题清单

> 测试日期: 2026-03-28
> 测试范围: 前后端全链路集成点击测试
> 前端地址: http://localhost:3000
> 后端服务: Gateway(8080), Auth(8081), UserCenter(8082), DataCenter(8083), Intelligence(8084), Support(8085)

---

## 一、启动阶段修复记录（已完成）

| # | 服务 | 问题 | 修复方案 |
|---|------|------|----------|
| 1 | health-support | `GlobalExceptionHandler` 两个包同名冲突 | 重命名为 `Metadata/DictionaryGlobalExceptionHandler` |
| 2 | health-user-center | HQL 查询引用 `DiseaseType` 不存在的 `diseaseName` | 改为 `name` |
| 3 | health-data-center | 旧 `chronicdisease` 包编译产物残留 | 清理 target |
| 4 | health-data-center | `@Embeddable` 与 JSON 映射冲突 | 移除 `@Embeddable` |
| 5 | health-data-center | `Double` 类型使用 `scale` 参数不兼容 Hibernate 6 | 移除 scale |
| 6 | health-data-center | 旧 `cdr` 包重复实体/仓库 | 删除整个包 |
| 7 | health-data-center | JPQL 无法导航 JSON 字段 (`followUpStatus.nextFollowUpDate`) | 改用独立列 `nextFollowUpDate` |
| 8 | health-data-center | `findByEmpiOrderByReportDateDesc` 引用不存在属性 | 改为 `findByPatientId` |
| 9 | health-data-center | `ComponentLibraryRepository` JPQL `IS EMPTY`/`MEMBER OF` 不兼容 JSON 列 | 改为 native query + `jsonb_array_elements_text` |
| 10 | health-data-center | Native query 中 `?` PostgreSQL JSON 操作符与 JPA 参数冲突 | 改用 `jsonb_array_elements_text` 函数 |

---

## 二、前端集成测试问题（待解决）

### P0 - 严重问题

#### 1. 多数后端 API 返回 404/500
- **影响页面**: 几乎所有数据页面
- **现象**: 页面能加载但数据为空，控制台大量 404/500 错误
- **根因**: 后端 API 路由未正确配置或 Controller 未实现
- **涉及 API**:
  - `GET /chronic-disease-config/component-library/published` (404) - 多个页面依赖
  - `GET /component-library/all` (404)
  - `GET /api/management/follow-up/templates` (404)
  - `GET /terminology/*` (500, Service unavailable)
  - `GET /table-structure/*` (500, Service unavailable)
  - `GET /department.getAll` (404)
  - `GET /staff.getAll` (404)
  - `GET /diagnosis.search` (404)
  - `GET /tag/*` (404)

#### 2. 表结构管理页面数据不一致
- **页面**: `/settings/table-structure`
- **现象**: 统计卡片显示 "1,847 字段总数"、"75% 已发布"等硬编码数据，但实际表格为空
- **根因**: 前端 Mock 数据与 API 返回不匹配

### P1 - 高优先级

#### 3. i18n 翻译 key 未翻译
- **现象**: 多处显示原始 i18n key 而非翻译文本
- **涉及位置**:
  - Header 面包屑: `configCenter.dashboard`（仪表板页面）
  - 配置中心侧边栏子菜单: `configCenter.dashboard`, `configCenter.dictionary.list`, `configCenter.guideline.list`, `configCenter.chronicDisease`, `configCenter.cdrModel`, `configCenter.tableModel`, `configCenter.aiModel`, `configCenter.settings`
  - 多个设置页面表格: `common.actions`（应显示为"操作"）
- **影响页面**: 仪表板、标签管理、科室管理、员工管理、诊断字典、手术字典、系统设置、配置中心

#### 4. 随访管理日期格式未格式化
- **页面**: `/followup`
- **现象**: 随访日期列显示原始 ISO 格式 `2026-03-16T00:00:00` 而非 `2026-03-16`
- **修复**: 前端日期格式化

#### 5. 侧边栏导航标签页堆积
- **现象**: 点击多个菜单后，顶部标签栏不断堆积，且出现多个重复的 "健康管理系统" 按钮标签
- **影响**: 导航混乱，标签栏无限制增长

### P2 - 中优先级

#### 6. 术语管理页面 500 错误
- **页面**: `/settings/terminology`
- **错误**: `ApiError: Service unavailable (Code 7003)` - 500 Internal Server Error
- **根因**: 后端术语相关接口异常

#### 7. 表结构管理页面 500 错误
- **页面**: `/settings/table-structure`
- **错误**: `loadStatistics` 和 `loadTableList` 均返回 500
- **根因**: 后端表结构相关接口异常

#### 8. 专病管理子模块 API 缺失
- **影响页面**: `/chronic-disease/list`, `/chronic-disease/research`, `/chronic-disease/component-library`
- **错误**: `loadDiseases`, `loadDiseaseList` 返回 404
- **根因**: 后端专病配置 API 未实现

#### 9. 组件库远程加载失败
- **现象**: 多个页面加载组件库配置失败，回退到本地配置
- **错误**: `Failed to load component library from remote, falling back to local config`
- **根因**: 组件库 API (`/chronic-disease-config/component-library/published`) 未实现

### P3 - 低优先级

#### 10. 仪表板控制台 i18n 警告
- **页面**: `/` (仪表板)
- **警告**: `[intlify] Not found 'configCenter.dashboard' key in 'zh' locale messages`
- **影响**: 不影响功能，但产生不必要的控制台噪音

#### 11. 问卷管理 API 全部 404
- **页面**: `/questionnaire`
- **错误**: 疾病类型、问卷填写等 API 均返回 404
- **根因**: 后端问卷相关 API 未实现

#### 12. CDR 数据中心数据为空
- **页面**: `/cdr`
- **错误**: 同步状态 API 返回 404
- **根因**: 后端 CDR 同步相关 API 未实现

---

## 三、测试通过项

| 页面 | URL | 状态 | 数据 |
|------|-----|------|------|
| 登录页 | /login | ✅ 正常 | - |
| 仪表板 | / | ✅ 正常 | Mock 数据 |
| 患者管理 | /patient | ✅ 正常 | 100条数据 |
| 随访管理 | /followup | ✅ 加载（日期格式问题） | 500条数据 |
| 系统设置 | /settings/system-settings | ✅ 正常 | Mock 用户数据 |
| 其余 19 个页面 | - | ✅ UI 加载正常 | API 数据为空 |

---

## 四、修复优先级建议

1. **第一批（P0）**: 修复后端 API 404/500 路由问题 → 让数据页面能正常展示
2. **第二批（P1）**: 修复 i18n 翻译缺失、日期格式化、侧边栏标签堆积
3. **第三批（P2-P3）**: 完善各模块后端 API 实现

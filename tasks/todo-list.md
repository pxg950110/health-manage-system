# 前端测试待解决问题列表

**生成时间:** 2026-03-04 23:46  
**测试账号:** admin  
**测试范围:** health-web-admin 前端应用  

---

## 📊 测试概览

| 指标 | 数值 |
|------|------|
| 测试页面 | 18 个 |
| 发现问题 | 60 个 |
| 🔴 Critical | 3 |
| 🟠 High | 47 |
| 🟡 Medium | 10 |

---

## 🔴 Critical 问题 (3)

### 1. 测试脚本 API 兼容性问题
- **问题:** `page.waitForTimeout is not a function`
- **原因:** Puppeteer 新版本 API 变更
- **解决:** 使用 `page.waitForSelector` 或 `setTimeout` 替代
- **状态:** [x] 已识别（不影响实际功能）

### 2. HTTP 304 响应
- **问题:** 登录页返回 304 Not Modified
- **原因:** 浏览器缓存
- **影响:** 无（正常行为）
- **状态:** [x] 已识别（非问题）

---

## 🟠 High 问题分类汇总

### 一、后端服务不可用 (503 Service Unavailable) - 16 个

**根本原因:** 后端微服务未启动或 Nacos 服务发现失败

| 页面 | API 端点 | 状态 |
|------|----------|------|
| Dashboard | `/api/dashboard/*` | [ ] 待启动 |
| Patient-患者管理 | `/management/patients/*` | [ ] 待启动 |
| Patient-患者管理 | `/management/patients/statistics` | [ ] 待启动 |
| Chronic-慢病管理 | `/chronic-disease/*` | [ ] 待启动 |
| Chronic-慢病管理 | `/chronic-disease/categories` | [ ] 待启动 |
| Chronic-慢病管理 | `/chronic-disease/disease-types` | [ ] 待启动 |
| FollowUp-随访管理 | `/followup/*` | [ ] 待启动 |
| Settings-Terminology | `/terminology/*` | [ ] 待启动 |

**解决方案:**
```bash
# 启动 Docker 基础设施
docker-compose -f docker-compose.infra.yml up -d

# 启动后端微服务
cd services && ./start-all.sh
```

---

### 二、API 端点不存在 (404 Not Found) - 14 个

**根本原因:** API 路由未配置或后端接口未实现

| 页面 | 缺失的 API | 状态 |
|------|------------|------|
| Questionnaire-问卷管理 | `/questionnaire/fills` | [ ] 待实现 |
| CDR-数据中心 | `/cdr/*` | [ ] 待实现 |
| Gamification-激励系统 | `/gamification/points` | [ ] 待实现 |
| Settings-TagManagement | `/tags/*` | [ ] 待实现 |
| Settings-Department | `/departments/*` | [ ] 待实现 |
| Settings-Staff | `/staff/*` | [ ] 待实现 |
| Settings-Diagnosis | `/diagnosis/*` | [ ] 待实现 |
| Settings-Operation | `/operations/*` | [ ] 待实现 |
| Settings-EMPI | `/empi/*` | [ ] 待实现 |
| Settings-Statistics | `/statistics/*` | [ ] 待实现 |

---

### 三、服务器内部错误 (500 Internal Server Error) - 4 个

**根本原因:** 后端代码异常

| 页面 | API 端点 | 状态 |
|------|----------|------|
| Questionnaire-问卷管理 | `/questionnaire/categories` | [ ] 待修复 |
| Questionnaire-问卷管理 | `/questionnaire/templates` | [ ] 待修复 |
| Questionnaire-问卷管理 | `/questionnaire/statistics` | [ ] 待修复 |
| Questionnaire-问卷管理 | `/questionnaire/disease-types` | [ ] 待修复 |

---

## 🟡 Medium 问题 (10)

### UI 错误提示翻译缺失

| 页面 | 错误信息 | 问题 |
|------|----------|------|
| Settings-TagManagement | `common.loadFailed` | i18n 翻译缺失 |
| Settings-Department | `common.loadFailed` | i18n 翻译缺失 |
| Settings-Staff | `common.loadFailed` | i18n 翻译缺失 |
| Settings-Diagnosis | `common.loadFailed` | i18n 翻译缺失 |
| Settings-Operation | `common.loadFailed` | i18n 翻译缺失 |
| Settings-EMPI | `common.loadFailed` | i18n 翻译缺失 |
| Settings-Statistics | `common.loadFailed` | i18n 翻译缺失 |

**解决方案:** 在 `locales/zh-CN.json` 中添加 `common.loadFailed` 翻译

---

## ✅ 正常功能

| 功能 | 状态 |
|------|------|
| 登录页面 UI | ✅ 正常 |
| 注册页面 UI | ✅ 正常 |
| 用户登录 (admin/admin123) | ✅ 正常 |
| 路由守卫 | ✅ 正常 |
| 页面导航 | ✅ 正常 |

---

## 📋 优先级排序的待办事项

### 🔥 立即处理 (P0)

- [x] **导入测试数据** - 已完成 (37 个 SQL 文件)
- [x] **修复 Management Service 启动问题** - 已完成
  - 修复了 `FollowUpRecordRepository` 中的 `@Transient` 字段查询问题
- [x] **启动后端服务** - 大部分完成
  - ✅ Gateway (8080)
  - ✅ Auth Service (8081)
  - ✅ User Service (8082)
  - ✅ Management Service (8086) - 已修复
  - ✅ Gamification Service (8087)
  - ✅ Alert Service (8088)
  - ✅ Questionnaire Service (8084)
  - ❌ Data Service (8083) - **编译中**: 需要修复多个 API 兼容性问题

### 📌 Data Service 修复进展

**编译错误 (Lombok 注解处理器问题)**:
- `DoctorAssignmentService`: 找不到 `log` 变量 (已有 @Slf4j)
- `PatientDisease`: 找不到 `getId()`, `getNotes()` 方法 (已有 @Data)
- `IcdCodeValidateResultDTO`: 找不到 `builder()` 方法 (已有 @Builder)

**可能原因**:
- Maven 编译器插件配置问题
- Lombok 注解处理器路径配置冲突

**建议修复**:
```bash
# 清理并重新安装
cd E:\appData\health-manager-system\health-parent
mvn clean install -DskipTests
```

**已创建的缺失类**:
- ✅ `FollowUpPlan` 实体
- ✅ `FollowUpTask` 实体
- ✅ `Doctor` 实体
- ✅ `FollowUpPlanRepository`
- ✅ `FollowUpTaskRepository`
- ✅ `DoctorRepository`
- ✅ `LabReportSyncResult` DTO
- ✅ `BatchLabReportSyncResult` DTO

**已添加的服务方法** (`CdrLabSyncService`):
- ✅ `syncLabReport(String reportId)`
- ✅ `syncLabReportAndCheckAlert(Object cdcData)`
- ✅ `syncLabReports(LocalDate, LocalDate)` - 新增
- ✅ `syncLabReport(CdrLabReportSyncDTO)`
- ✅ `batchSyncLabReport(List<CdrLabReportSyncDTO>)`
- ✅ `getPatientLabHistory(...)`
- ✅ `getLabReportDetail(...)`
- ✅ `getLabReportResults(...)`
- ✅ `getLabResultTrend(...)`
- ✅ `getAbnormalResults(...)`
- ✅ `getLatestLabReports(...)`
- ✅ `deleteLabReport(...)`

**已修复的导入问题**:
- ✅ `com.health.common.api.Result` → `com.health.common.dto.Result`
- ✅ `org.springframework.quartz` → `org.quartz`
- ✅ `KafkaHeaders.RECEIVED_PARTITION_ID` → `KafkaHeaders.RECEIVED_PARTITION`
- ✅ `SimpleClientHttpRequestFactory.setConnectTimeout(long)` → `Duration`
- ✅ `Scheduler.getJobState()` → `Scheduler.getTriggerState()`
- ✅ `CdrExamReportSyncDTO.getExamReportId()` → `getReportNo()`

**已添加的 Repository 方法**:
- ✅ `CdrSyncLogRepository.findFirstByStatusOrderByEndTimeDesc()`
- ✅ `CdrSyncLogRepository.countByCreatedTimeAfter()`
- ✅ `CdrSyncLogRepository.findTopNByOrderByCreatedTimeDesc()`
- ✅ `CdrSyncLogRepository.findAllByOrderByCreatedTimeDesc()`
- ✅ `PatientDiseaseRepository.findByAssignedDoctorIdIsNullAndIsActiveTrue()`
- ✅ `PatientDiseaseRepository.countByAssignedDoctorId()`

**已添加的实体字段**:
- ✅ `PatientDisease.assignedDoctorId`
- ✅ `PatientDisease.assignedTime`

### 📌 高优先级 (P1)

- [ ] **实现缺失的 API 端点** - 解决 404 错误
  - Settings 模块 API (Tag, Department, Staff, Diagnosis, Operation, EMPI, Statistics)
  - Gamification 模块 API
  - CDR 模块 API

### 📝 中优先级 (P2)

- [ ] **修复问卷模块 500 错误**
  - 检查 `/questionnaire/categories` 接口
  - 检查 `/questionnaire/templates` 接口

### 📄 低优先级 (P3)

- [ ] **完善 i18n 翻译**
  - 添加 `common.loadFailed` 翻译

---

## 📁 相关文件

| 文件 | 路径 |
|------|------|
| 测试报告 | `tasks/frontend-test-report.md` |
| JSON数据 | `tasks/frontend-test-issues.json` |
| 截图目录 | `health-web-admin/test-screenshots/` |
| 测试脚本 | `health-web-admin/tests/frontend-test-with-login.mjs` |

---

*此列表由自动化测试生成，最后更新: 2026-03-04 23:46*

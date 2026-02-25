# 系统联调问题清单

## 文档信息

| 项目 | 内容 |
|------|------|
| 测试日期 | 2026-02-25 |
| 测试范围 | 前后端接口联调 |
| 测试人员 | AI Assistant |
| 版本 | v1.0 |

---

## 一、后端问题

### 1. Repository 属性名与实体不匹配（高优先级）

| Repository | 问题描述 | 状态 |
|------------|----------|------|
| HealthExamRepository | 使用 `empiId` 但实体属性为 `patientId` | ✅ 已修复 |
| InpatientAdmissionRepository | 使用 `empiId`、`deptId` 但实体为 `patientId`、`deptCode` | ✅ 已修复 |
| OutpatientVisitRepository | 使用 `empiId`、`deptId` 但实体为 `patientId`、`deptCode` | ✅ 已修复 |
| DictDepartmentRepository | 使用 `d.name` 但实体为 `d.deptName` | ✅ 已修复 |
| DepartmentRepository | 使用 `d.name`、`d.shortName` 但实体为 `d.deptName` | ✅ 已修复 |
| DictStaffRepository | 使用 `staffType` 但实体为 `employmentType` | ✅ 已修复 |
| DictOperationIcd9Repository | 使用 `opLevel`、`opType` 但实体不存在这些属性 | ✅ 已修复 |
| EmpiMergeLogRepository | 使用 `mergeTime` 但实体为 `mergedAt` | ✅ 已修复 |
| EmpiMatchRulesRepository | 使用 `ruleType` 但实体不存在 | ✅ 已修复 |
| HealthExamExamResultRepository | 使用 `examCategory` 但实体不存在 | ✅ 已修复 |
| HealthExamLabResultRepository | 使用 `labCategory` 但实体不存在 | ✅ 已修复 |
| TagRuleRepository | 使用 `triggerType`、`rulePriority` 等不存在的属性 | ✅ 已修复 |
| DiseaseTypeRepository | 使用 `isActive` 但实体为 `status` | ✅ 已修复 |
| TagRuleConditionRepository | 缺少 `findActiveByRuleId` 方法 | ✅ 已修复 |

**建议**: 
- 需求分析师需确认实体与数据库表结构的对应关系
- 后端开发需统一命名规范（如：使用 `patientId` 还是 `empiId`）

### 2. 循环依赖问题（中优先级）

| 问题 | 描述 | 状态 |
|------|------|------|
| CdrLabSyncService ↔ LabAlertService | 两个 Service 互相注入导致启动失败 | ✅ 已修复 |

**解决方案**: 使用 `@Lazy` 注解打破循环

### 3. Service 层调用不存在的 Repository 方法（高优先级）

| Service | 问题描述 | 状态 |
|---------|----------|------|
| DictServiceImpl | 调用 `findByOpLevel()` 但 Repository 不存在 | ✅ 已修复 |

### 4. 数据库表结构与实体不匹配（中优先级）

| 表 | 问题描述 | 状态 |
|-----|----------|------|
| disease_types | 实体使用 `status` 但表缺少该列 | ✅ 已修复 |

---

## 二、配置问题

### 1. Nacos 配置不一致（高优先级）

| 服务 | 问题描述 | 状态 |
|------|----------|------|
| 所有服务 | Nacos 密码配置不一致（`nacos` vs `fGEhhdnFdh`） | ✅ 已修复 |
| Questionnaire Service | Nacos 地址使用 `host.docker.internal` 但本地运行 | ✅ 已修复 |

### 2. YAML 配置问题（中优先级）

| 文件 | 问题描述 | 状态 |
|------|----------|------|
| application.yml (Questionnaire) | 存在重复的 `spring:` 节点 | ✅ 已修复 |
| application.yml (Management) | 存在重复的 `jpa:` 节点 | ✅ 已修复 |

### 3. Nacos Config 导入问题（中优先级）

| 服务 | 问题描述 | 状态 |
|------|----------|------|
| 所有服务 | `spring.config.import` 配置导致启动失败 | ✅ 已修复 |

**解决方案**: 添加 `import: "optional:nacos:"` 并禁用 `import-check`

---

## 三、端口变更

| 服务 | 旧端口 | 新端口 | 说明 |
|------|--------|--------|------|
| Gateway | 8080 | 9100 | 统一端口规范 |
| Auth Service | 8081 | 9101 | |
| Data Service | 8083 | 9103 | |
| Questionnaire Service | 8084 | 9104 | |
| AI Service | 8085 | 9105 | |
| Management Service | 8086 | 9106 | |

**前端影响**: API 代理配置需同步更新

---

## 四、前端问题

### 1. API 路由问题（待验证）

| 问题 | 描述 | 状态 |
|------|------|------|
| Gateway 路由配置 | 需确认 `/api/data/**` 路由到 Data Service | ⏳ 待验证 |
| Management API | `/api/management/**` 路由配置 | ⏳ 待验证 |

### 2. 功能测试（待完成）

| 功能模块 | 测试项 | 状态 |
|----------|--------|------|
| 登录页面 | 用户登录流程 | ⏳ 待测试 |
| 患者管理 | 列表查询、详情、新增 | ⏳ 待测试 |
| 慢病管理 | 档案管理、随访记录 | ⏳ 待测试 |
| CDR 模块 | 检验报告、趋势分析 | ⏳ 待测试 |
| AI 分析 | 风险评估、健康建议 | ⏳ 待测试 |

---

## 五、数据问题

### 1. 测试数据完整性（中优先级）

| 问题 | 描述 | 状态 |
|------|------|------|
| 部分表数据缺失 | 由于实体属性不匹配，部分测试数据未能导入 | ✅ 已修复 |

### 2. 数据库初始化（低优先级）

| 问题 | 描述 | 状态 |
|------|------|------|
| 自动建表 | JPA `ddl-auto` 设置为 `none`，需手动创建表 | ℹ️ 已提供脚本 |

---

## 六、建议事项

### 给需求分析师

1. **确认命名规范**
   - 患者标识：统一使用 `patientId` 还是 `empiId`
   - 科室标识：统一使用 `deptCode` 还是 `deptId`
   - 状态字段：统一使用 `status` 还是 `isActive`

2. **完善数据字典**
   - 明确各实体的属性定义
   - 与数据库表结构保持一致

3. **接口文档更新**
   - 更新 Swagger 文档中的字段说明
   - 补充接口返回示例

### 给后端开发

1. **代码规范**
   - Repository 方法命名需与实体属性一致
   - 避免 Service 层循环依赖
   - 统一使用 `@Lazy` 注解解决循环依赖

2. **配置管理**
   - 统一 Nacos 配置格式
   - 禁用不必要的 Config 导入

3. **单元测试**
   - 添加 Repository 层单元测试
   - 验证 JPA 查询语法

### 给前端开发

1. **API 调用**
   - 确认新的端口配置 (91xx)
   - 验证 Gateway 路由规则

2. **功能测试**
   - 按模块进行功能测试
   - 记录接口返回异常

---

## 七、修复记录

| 日期 | 提交 | 说明 |
|------|------|------|
| 2026-02-25 | fix(repository) | 修复多个 Repository 属性名问题 |
| 2026-02-25 | fix(service) | 修复循环依赖问题 |
| 2026-02-25 | fix(config) | 统一 Nacos 配置 |
| 2026-02-25 | fix(yaml) | 修复 YAML 格式问题 |
| 2026-02-25 | feat(docker) | 简化 Docker Compose 配置 |

---

## 八、当前状态

| 服务 | 状态 | 备注 |
|------|------|------|
| Gateway | ✅ 运行中 | 端口 9100 |
| Auth Service | ✅ 运行中 | 端口 9101 |
| Data Service | ✅ 运行中 | 端口 9103 |
| Questionnaire Service | ✅ 运行中 | 端口 9104 |
| AI Service | ✅ 运行中 | 端口 9105 |
| Management Service | ⏳ 启动中 | 端口 9106 |
| Frontend | ✅ 运行中 | 端口 3000 |

---

*文档更新时间: 2026-02-25*

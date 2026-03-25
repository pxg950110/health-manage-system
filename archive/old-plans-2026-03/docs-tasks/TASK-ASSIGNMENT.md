# 问题清单任务分配

## 文档信息

| 项目 | 内容 |
|------|------|
| 创建日期 | 2026-02-25 |
| 基于 | `docs/ISSUE-LIST.md` |
| 状态 | 待分配 |

---

## 一、需求分析师任务

### 1.1 命名规范确认（高优先级）

| 序号 | 问题 | 当前状态 | 需确认 | 负责人 | 截止日期 |
|------|------|----------|--------|--------|----------|
| NA-001 | 患者标识字段 | `patientId` / `empiId` 混用 | 统一使用哪个？ | | |
| NA-002 | 科室标识字段 | `deptCode` / `deptId` 混用 | 统一使用哪个？ | | |
| NA-003 | 状态字段 | `status` / `isActive` 混用 | 统一使用哪个？ | | |
| NA-004 | 员工类型字段 | `staffType` / `employmentType` | 确认正确字段名 | | |

**产出物**: 《数据字典命名规范》

### 1.2 实体属性确认（中优先级）

| 实体 | 需确认属性 | 当前问题 |
|------|------------|----------|
| DictOperationIcd9 | 是否需要 `opLevel`、`opType` | Repository 使用但实体不存在 |
| TagRule | 是否需要 `triggerType`、`rulePriority` | 同上 |
| DiseaseType | `status` vs `isActive` | 字段类型不一致 |

**产出物**: 《实体属性确认表》

### 1.3 接口文档更新（中优先级）

| 任务 | 说明 |
|------|------|
| 更新 Swagger 文档 | 确保字段说明与实际一致 |
| 补充返回示例 | 添加各接口的返回数据示例 |

---

## 二、架构师任务

### 2.1 服务架构优化（高优先级）

| 序号 | 任务 | 说明 | 状态 |
|------|------|------|------|
| AR-001 | 统一端口规范 | 已从 80xx 改为 91xx | ✅ 完成 |
| AR-002 | Nacos 配置规范 | 密码、地址统一 | ✅ 完成 |
| AR-003 | 循环依赖解决方案 | 使用 @Lazy 注解 | ✅ 完成 |

### 2.2 待完成任务

| 序号 | 任务 | 优先级 | 负责人 | 截止日期 |
|------|------|--------|--------|----------|
| AR-004 | Gateway 路由规则优化 | 高 | | |
| AR-005 | 服务熔断降级配置 | 中 | | |
| AR-006 | 链路追踪集成 | 低 | | |

**产出物**: 《服务架构优化方案》

### 2.3 配置管理规范

```yaml
# 标准配置模板
spring:
  cloud:
    nacos:
      server-addr: ${NACOS_ADDR:localhost:30848}
      username: ${NACOS_USERNAME:nacos}
      password: ${NACOS_PASSWORD:nacos}
      discovery:
        enabled: true
        namespace: ${NACOS_NAMESPACE:dev}
      config:
        enabled: false
        import-check:
          enabled: false
```

---

## 三、后端开发任务

### 3.1 Repository 修复（已完成）

| Repository | 问题 | 状态 | 提交 |
|------------|------|------|------|
| HealthExamRepository | `empiId` → `patientId` | ✅ | fix(repository) |
| InpatientAdmissionRepository | 属性名修复 | ✅ | fix(repository) |
| OutpatientVisitRepository | 属性名修复 | ✅ | fix(repository) |
| DictDepartmentRepository | `name` → `deptName` | ✅ | fix(repository) |
| DepartmentRepository | 属性名修复 | ✅ | fix(repository) |
| DictStaffRepository | `staffType` → `employmentType` | ✅ | fix(repository) |
| DictOperationIcd9Repository | 移除不存在的方法 | ✅ | fix(repository) |
| EmpiMergeLogRepository | `mergeTime` → `mergedAt` | ✅ | fix(repository) |
| EmpiMatchRulesRepository | 移除 `ruleType` | ✅ | fix(repository) |
| HealthExamExamResultRepository | 移除 `examCategory` | ✅ | fix(repository) |
| HealthExamLabResultRepository | 移除 `labCategory` | ✅ | fix(repository) |
| TagRuleRepository | 移除不存在的属性 | ✅ | fix(repository) |
| DiseaseTypeRepository | `isActive` → `status` | ✅ | fix(repository) |
| TagRuleConditionRepository | 添加缺失方法 | ✅ | fix(repository) |

### 3.2 Service 修复（已完成）

| Service | 问题 | 状态 | 提交 |
|---------|------|------|------|
| DictServiceImpl | `findByOpLevel` 方法不存在 | ✅ | fix(service) |
| LabAlertServiceImpl | 循环依赖 | ✅ | fix(circular-deps) |

### 3.3 待完成任务

| 序号 | 任务 | 优先级 | 负责人 | 截止日期 |
|------|------|--------|--------|----------|
| BE-001 | Management Service 启动问题 | 高 | | |
| BE-002 | 添加 Repository 单元测试 | 中 | | |
| BE-003 | 完善 API 文档注释 | 中 | | |
| BE-004 | 统一异常处理 | 中 | | |

### 3.4 代码规范

```java
// Repository 方法命名规范
// 正确: 使用实体中存在的属性名
List<HealthExam> findByPatientIdOrderByExamDateDesc(Long patientId);

// 错误: 使用实体中不存在的属性名
// List<HealthExam> findByEmpiIdOrderByExamDateDesc(Long empiId);
```

---

## 四、前端开发任务

### 4.1 端口配置更新（已完成）

| 配置项 | 旧值 | 新值 | 状态 |
|--------|------|------|------|
| API 代理端口 | 8080 | 9100 | ✅ |

### 4.2 待完成任务

| 序号 | 任务 | 优先级 | 负责人 | 截止日期 |
|------|------|--------|--------|----------|
| FE-001 | 验证 Gateway 路由 | 高 | | |
| FE-002 | 登录流程测试 | 高 | | |
| FE-003 | 患者管理模块测试 | 中 | | |
| FE-004 | CDR 模块测试 | 中 | | |
| FE-005 | AI 分析模块测试 | 中 | | |

### 4.3 API 调用示例

```typescript
// 登录
POST http://localhost:9100/api/auth/login
Body: { username: "admin", password: "admin123" }

// 患者列表
GET http://localhost:9100/api/management/patients?page=1&size=10

// CDR 检验报告
GET http://localhost:9100/api/data/cdr/lab-reports?page=1&size=10

// 问卷模板
GET http://localhost:9100/api/questionnaire/templates

// AI 风险评估
POST http://localhost:9100/api/ai/analyze/risk
Body: { userId: 1, data: { age: 45, bloodPressure: [140, 90] } }
```

---

## 五、任务进度跟踪

### 本周任务（2026-02-25 ~ 2026-03-03）

| 角色 | 总任务 | 已完成 | 进行中 | 待开始 |
|------|--------|--------|--------|--------|
| 需求分析师 | 3 | 0 | 0 | 3 |
| 架构师 | 6 | 3 | 0 | 3 |
| 后端开发 | 4 | 0 | 0 | 4 |
| 前端开发 | 5 | 0 | 0 | 5 |

### 优先级分布

| 优先级 | 数量 | 说明 |
|--------|------|------|
| 高 | 5 | 必须本周完成 |
| 中 | 7 | 可顺延至下周 |
| 低 | 2 | 可后续安排 |

---

## 六、沟通机制

### 日常沟通

| 方式 | 频率 | 参与者 |
|------|------|--------|
| 站会 | 每日 10:00 | 全员 |
| 周会 | 每周五 16:00 | 全员 |
| 技术评审 | 按需 | 架构师 + 开发 |

### 问题升级

| 级别 | 问题类型 | 处理时效 |
|------|----------|----------|
| P0 | 服务无法启动 | 2 小时 |
| P1 | 核心功能异常 | 4 小时 |
| P2 | 一般问题 | 1 天 |
| P3 | 优化建议 | 1 周 |

---

## 七、相关文档

| 文档 | 路径 | 说明 |
|------|------|------|
| 问题清单 | `docs/ISSUE-LIST.md` | 详细问题描述 |
| 测试报告 | `docs/TEST-REPORT.md` | 功能测试结果 |
| 部署指南 | `docs/DOCKER-INFRA-GUIDE.md` | Docker 部署说明 |
| 联调指南 | `docs/INTEGRATION-GUIDE.md` | 前后端联调说明 |

---

*文档创建时间: 2026-02-25*

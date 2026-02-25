# 前后端开发工作指南

## 快速启动

### 后端启动

```bash
# 方式一：Maven 命令行
cd E:\appData\health-manager-system\health-parent
mvn spring-boot:run -pl health-gateway -D "spring-boot.run.profiles=local"
mvn spring-boot:run -pl health-auth-service -D "spring-boot.run.profiles=local"
mvn spring-boot:run -pl health-data-service -D "spring-boot.run.profiles=local"
mvn spring-boot:run -pl health-management-service -D "spring-boot.run.profiles=local"
mvn spring-boot:run -pl health-questionnaire-service -D "spring-boot.run.profiles=local"

# 方式二：IDEA
# 打开 health-parent 项目，找到各服务的 Application.java，右键 Run
```

### 前端启动

```bash
cd E:\appData\health-manager-system\health-web-admin
npm install
npm run dev
```

### 基础设施启动

```bash
cd E:\appData\health-manager-system
docker-compose -f docker-compose.infra.yml up -d
```

---

## 服务地址

| 服务 | 地址 | 说明 |
|------|------|------|
| 前端 | http://localhost:3000 | Vue 3 应用 |
| API 文档 | http://localhost:9100/swagger-ui.html | Swagger UI |
| Nacos | http://localhost:30848/nacos | nacos/nacos |
| PostgreSQL | localhost:5432 | postgres/123456 |
| Redis | localhost:6379 | 无密码 |

---

## 后端开发任务

### 高优先级

| 任务 | 说明 | 状态 |
|------|------|------|
| Management Service 启动 | 修复 Repository 属性名问题 | ⏳ |
| 登录功能验证 | 确保登录 API 正常 | ⏳ |

### 中优先级

| 任务 | 说明 |
|------|------|
| 单元测试 | 添加 Repository 层测试 |
| API 文档 | 完善接口注释 |
| 异常处理 | 统一异常返回格式 |

### 代码规范

参考: `docs/NAMING-CONVENTION.md`

| 字段 | 命名 | 类型 |
|------|------|------|
| 患者ID | `patientId` | Long |
| EMPI | `empiId` | String |
| 科室编码 | `deptCode` | String |
| 科室名称 | `deptName` | String |
| 员工类型 | `employmentType` | String |
| 启用状态 | `isActive` | Boolean |

---

## 前端开发任务

### 高优先级

| 任务 | 说明 | 状态 |
|------|------|------|
| 登录流程测试 | 验证登录、Token、路由 | ⏳ |
| 患者管理测试 | 列表、详情、新增 | ⏳ |

### 中优先级

| 任务 | 说明 |
|------|------|
| CDR 模块测试 | 检验报告、趋势分析 |
| AI 模块测试 | 风险评估、健康建议 |
| 问卷模块测试 | 问卷填写、结果查看 |

### API 调用示例

```typescript
// 登录
POST /api/auth/login
Body: { username: "admin", password: "admin123" }

// 患者列表
GET /api/management/patients?page=1&size=10

// CDR 检验报告
GET /api/data/cdr/lab-reports?page=1&size=10

// 问卷模板
GET /api/questionnaire/templates

// AI 风险评估
POST /api/ai/analyze/risk
Body: { userId: 1, data: { age: 45, bloodPressure: [140, 90] } }
```

---

## 常见问题

### Q: Management Service 启动失败？

A: 使用 IDEA 启动查看完整错误日志，通常是 Repository 方法名与实体属性不匹配。

### Q: 前端无法访问后端 API？

A: 检查：
1. Gateway 是否启动 (9100)
2. 目标服务是否启动
3. Nacos 服务注册是否正常

### Q: 数据库连接失败？

A: 检查：
1. PostgreSQL 容器是否运行
2. 连接配置是否正确 (localhost:5432)

---

## 相关文档

| 文档 | 路径 |
|------|------|
| 命名规范 | `docs/NAMING-CONVENTION.md` |
| 问题清单 | `docs/ISSUE-LIST.md` |
| 测试报告 | `docs/TEST-REPORT.md` |
| 任务分配 | `docs/TASK-ASSIGNMENT.md` |

---

*更新时间: 2026-02-25*

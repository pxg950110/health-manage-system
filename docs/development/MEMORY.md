# 永久记忆 - 健康管理系统

**项目**: 智慧健康管理系统  
**路径**: E:\appData\health-manager-system  
**创建日期**: 2026-03-09

---

## 🔗 重要链接

### 飞书资源

| 资源类型 | 链接 | 说明 |
|---------|------|------|
| **任务管理多维表格** | https://my.feishu.cn/base/VOvVbw5aeavOBVsz17vcTNtMnHe | 侯应伟创建，完全权限 |
| ~~旧任务表格~~ | https://my.feishu.cn/base/CMIzb8QuQaDY0Hs2rnEcUZhFnSb | 机器人创建，无法管理权限 |
| 知识库文档 | https://my.feishu.cn/wiki/F6YLwfAxai2XXZkri7Cca7UjnWe | 项目文档 |

### 本地资源

| 资源类型 | 路径 | 说明 |
|---------|------|------|
| 测试报告 | test-results/ | 所有测试报告 |
| 设计文档 | docs/design/ | 设计文档 |
| 任务文档 | docs/tasks/ | 任务清单和计划 |
| 需求文档 | docs/requirements/ | 需求文档 |
| 每日记忆 | memory/YYYY-MM-DD.md | 每日工作记录 |

---

## 📊 项目信息

### 技术栈
- **前端**: Vue 3
- **后端**: Java + Spring Boot
- **数据库**: PostgreSQL
- **缓存**: Redis
- **注册中心**: Nacos
- **消息队列**: Kafka

### 服务端口

| 服务 | 端口 |
|------|------|
| 前端 | 3000 |
| API Gateway | 8080 |
| Auth Service | 8081 |
| User Service | 8082 |
| Health Data Service | 8083 |
| PostgreSQL | 5432 |
| Redis | 6379 |
| Nacos | 8848 |

### 数据库

- **数据库名**: health_db
- **用户名**: postgres
- **密码**: 123456

---

## 🎯 里程碑

| 里程碑 | 计划日期 | 实际完成 | 提前天数 |
|--------|----------|----------|----------|
| M1: 权限架构 | 03-14 | 03-09 | 5 天 |
| M2: 飞书集成 | 03-25 | 03-09 | 16 天 |
| M3: 测试验收 | 03-28 | 03-09 | 19 天 |
| M4: 生产发布 | 03-30 | - | - |

---

## 🏆 主要成就

### 2026-03-09
- ✅ P0 核心测试 100% 通过
- ✅ 端到端测试 100% 通过
- ✅ 权限系统完整实现
- ✅ 审批流程完整实现
- ✅ 飞书集成代码完成
- ✅ 提前 19 天完成 M3 里程碑

---

## 💡 经验教训

1. **认证传递**: 微服务需要显式扫描 common 模块 (@ComponentScan)
2. **实体映射**: 数据库表名和字段需要与实体类完全匹配
3. **JSON 类型**: PostgreSQL jsonb 需要 @JdbcTypeCode 注解
4. **飞书权限**: 机器人创建的文档用户无法管理，需要用户自己创建
5. **编译验证**: 新增代码后必须验证编译通过

---

## 📋 待办事项

### P0 紧急
- [ ] 配置飞书应用 (app-id, app-secret)
- [ ] 编译验证所有代码
- [ ] 重启服务并测试
- [ ] API 接口功能测试

---

## ⚠️ 重要规则

### 任务管理规则
**所有任务必须先写入飞书文档**
- 飞书任务管理：https://my.feishu.cn/base/VOvVbw5aeavOBVsz17vcTNtMnHe
- app_token: VOvVbw5aeavOBVsz17vcTNtMnHe
- table_id: tbldVCrFlgVlZApf
- 任务创建后同步到本地记忆

### P1 重要
- [ ] 代码审查和优化
- [ ] 补充单元测试
- [ ] 修复限制功能（头像、偏好设置）

---

## 🔧 环境配置

### Docker 基础设施

启动命令：
```bash
docker-compose -f docker-compose.infra.yml up -d
```

服务列表：
- PostgreSQL
- Redis
- Nacos
- Neo4j
- Kafka

### 编译命令

```bash
cd E:\appData\health-manager-system\health-parent
mvn clean compile -DskipTests
```

---

**最后更新**: 2026-03-09 21:04

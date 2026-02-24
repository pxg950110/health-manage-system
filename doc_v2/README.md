# 疾病健康管理系统 - 架构文档 v2.0

## 📚 文档导航

| 序号 | 文档 | 说明 |
|------|------|------|
| 01 | [系统架构文档](./01_ARCHITECTURE.md) | 整体架构设计、技术选型、部署架构 |
| 02 | [微服务设计文档](./02_MICROSERVICES.md) | 各微服务详细设计、API接口 |
| 03 | [前端设计文档](./03_FRONTEND.md) | 前端架构、目录结构、组件设计 |
| 04 | [数据库设计文档](./04_DATABASE.md) | 表结构设计、索引策略 |
| 05 | [开发计划文档](./05_DEVELOPMENT_PLAN.md) | 任务清单、里程碑、进度跟踪 |
| 06 | [CDR融合架构文档](./06_CDR_INTEGRATION.md) | CDR与健康管理融合设计、数据同步策略 |
| 07 | [CDR需求分析文档](./07_CDR_REQUIREMENTS.md) | CDR融合业务需求、用户场景、功能清单 |
| 08 | [前端需求分析文档](./08_FRONTEND_ANALYSIS.md) | 前端页面功能、组件设计、API规划 |
| 09 | [前端开发计划文档](./09_FRONTEND_PLAN.md) | 前端页面清单、开发进度、联调计划 |
| 10 | [前端页面详细设计](./10_FRONTEND_PAGE_DESIGN.md) | 各模块页面详细需求、字段定义、交互流程 |

---

## 🏗️ 系统概览

```
┌─────────────────────────────────────────────────────────────────┐
│                    疾病健康管理系统                               │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  技术栈: Spring Cloud Alibaba + Vue 3 + PostgreSQL             │
│                                                                 │
│  微服务:                                                        │
│  ├── health-gateway          API网关                           │
│  ├── health-auth-service     认证服务                           │
│  ├── health-user-service     用户服务                           │
│  ├── health-management-service  业务管理(患者/慢病/随访)        │
│  ├── health-data-service     数据服务 + CDR接入                 │
│  ├── health-questionnaire-service  问卷服务                     │
│  └── health-ai-service       AI服务                             │
│                                                                 │
│  前端: health-web-admin (Vue 3 + TypeScript + Element Plus)    │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

---

## 📊 项目状态

| 指标 | 状态 |
|------|------|
| 整体进度 | 70% |
| 后端服务 | 80% |
| 前端页面 | 90% |
| 数据库 | 100% |
| 接口联调 | 60% |

---

## 🚀 快速开始

### 环境要求

- Java 17+
- Node.js 18+
- PostgreSQL 16+
- Redis 7+
- Docker & Docker Compose

### 启动后端

```bash
cd health-parent
mvn clean install
# 启动各微服务
```

### 启动前端

```bash
cd frontend
npm install
npm run dev
```

### Docker部署

```bash
docker-compose up -d
```

---

## 📁 项目结构

```
E:\appData\health-manager-system\
├── health-parent/           # 后端微服务
│   ├── health-common/       # 公共模块
│   ├── health-gateway/      # API网关
│   ├── health-auth-service/ # 认证服务
│   └── ...                  # 其他服务
├── health-web-admin/        # 前端项目 (原frontend)
├── docs/                    # 旧版文档
├── doc_v2/                  # 新版架构文档
├── deploy/                  # 部署配置
└── scripts/                 # 脚本工具
```

---

## 🔗 相关链接

- [PRD需求文档](../docs/PRD.md)
- [任务清单](../docs/TASK_LIST.md)
- [测试计划](../docs/test-plan.md)

---

*最后更新: 2026-02-24*

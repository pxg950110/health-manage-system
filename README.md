# 健康管理系统 (Health Manager System)

基于 Spring Cloud 微服务架构的慢性病健康管理系统，整合患者管理、健康档案、慢病随访、AI 智能分析等功能，为医疗机构提供全方位的健康管理解决方案。

## 系统架构

### 服务划分

```
┌─────────────────────────────────────────────────────────────────┐
│                    API Gateway (health-gateway:8080)             │
│                    (Spring Cloud Gateway)                        │
└─────────────────────────────────────────────────────────────────┘
                              │
        ┌─────────────────────┼─────────────────────┐
        │                     │                     │
        ▼                     ▼                     ▼
┌───────────────┐   ┌─────────────────┐   ┌─────────────────┐
│ Auth Service  │   │ User Center     │   │ Data Center     │
│   (8081)      │   │   (8082)        │   │   (8083)        │
└───────────────┘   └─────────────────┘   └─────────────────┘
        │                     │                     │
        └─────────────────────┼─────────────────────┘
                              │
        ┌─────────────────────┼─────────────────────┐
        │                     │                     │
        ▼                     ▼                     ▼
┌───────────────┐   ┌─────────────────┐   ┌─────────────────┐
│ Intelligence  │   │ Support Service │   │ Infrastructure  │
│   (8084)      │   │   (8085)        │   │                 │
└───────────────┘   └─────────────────┘   ├─────────────────┤
                                          │ Nacos (8848)    │
                                          │ PostgreSQL      │
                                          │ Redis           │
                                          │ Kafka           │
                                          └─────────────────┘
```

### 服务说明

| 服务 | 端口 | 职责 |
|------|------|------|
| health-gateway | 8080 | API 网关，路由转发、统一鉴权、限流熔断 |
| health-auth-service | 8081 | 认证服务，JWT 令牌管理、用户登录注册 |
| health-user-center | 8082 | 用户中心，用户管理、患者管理、仪表盘 |
| health-data-center | 8083 | 数据中心，健康档案、问卷管理、记录管理 |
| health-intelligence | 8084 | AI 智能服务，健康分析、风险评估、智能问答 |
| health-support | 8085 | 支持服务，通知提醒、预警管理、知识库 |

### 技术栈

| 层级 | 技术 | 版本 |
|------|------|------|
| **后端框架** | Spring Boot | 3.2.2 |
| **微服务** | Spring Cloud | 2023.0.0 |
| **微服务(阿里)** | Spring Cloud Alibaba | 2023.0.3.3 |
| **网关** | Spring Cloud Gateway | - |
| **注册中心** | Nacos | 2.3.x |
| **数据库** | PostgreSQL | 16 |
| **缓存** | Redis | 7.x |
| **消息队列** | Kafka | - |
| **ORM** | Spring Data JPA | - |
| **前端框架** | Vue | 3.4.x |
| **UI 组件** | Element Plus | 2.5.x |
| **图表** | ECharts | 6.x |
| **状态管理** | Pinia | 2.x |
| **构建工具** | Vite | 5.x |
| **容器化** | Docker / Docker Compose | - |

## 项目结构

```
health-manager-system/
├── health-parent/                 # Maven 父项目
│   ├── health-common/            # 公共模块 (工具类、通用配置)
│   ├── health-gateway/           # API 网关 (8080)
│   ├── health-auth-service/      # 认证服务 (8081)
│   ├── health-user-center/       # 用户中心 (8082)
│   ├── health-data-center/       # 数据中心 (8083)
│   ├── health-intelligence/      # AI 智能服务 (8084)
│   ├── health-support/           # 支持服务 (8085)
│   └── pom.xml                   # 父 POM 配置
├── frontend/                     # 前端项目
│   ├── web-admin/               # Web 管理端 (Vue 3)
│   │   ├── src/
│   │   │   ├── api/             # API 调用
│   │   │   ├── components/      # 组件
│   │   │   ├── views/           # 页面
│   │   │   ├── stores/          # 状态管理
│   │   │   └── router/          # 路由配置
│   │   └── package.json
│   └── mobile/health-app/       # 移动端 (UniApp)
├── database/                     # 数据库脚本
│   ├── init/                    # 初始化脚本
│   ├── migrations/              # 迁移脚本
│   └── test/                    # 测试数据
├── docker/                       # Docker 配置
│   ├── docker-compose.yml       # 完整部署
│   ├── docker-compose.local.yml # 本地开发
│   └── docker-compose.infra.yml # 基础设施
├── scripts/                      # 启动脚本
│   ├── start-local.bat          # Windows 启动
│   └── start-local.sh           # Linux/Mac 启动
├── docs/                         # 项目文档
└── README.md
```

## 功能特性

### 核心功能

- **用户认证**: JWT 令牌认证、刷新机制、会话管理
- **患者管理**: 患者档案、慢病状态跟踪、批量导入导出
- **健康档案**: 生命体征、检验报告、就诊记录、用药记录
- **慢病管理**: 慢病类型库、风险评估、随访计划
- **问卷系统**: 问卷模板、在线填写、AI 分析
- **AI 智能**: 健康风险评估、诊断建议、智能问答
- **提醒通知**: 随访提醒、用药提醒、健康预警
- **数据可视化**: 健康仪表盘、趋势图表、统计报表

### 系统特性

- **微服务架构**: 服务独立部署、水平扩展
- **服务发现**: Nacos 注册中心，自动服务注册与发现
- **API 网关**: 统一入口、路由转发、限流熔断
- **分布式缓存**: Redis 缓存加速热点数据访问
- **消息队列**: Kafka 异步处理，解耦服务间通信
- **国际化**: 中英文切换支持

## 快速开始

### 前置要求

- JDK 17+
- Maven 3.8+
- Node.js 18+
- Docker & Docker Compose
- PostgreSQL 16 (或使用 Docker)
- Redis 7.x (或使用 Docker)

### 本地开发启动

#### 1. 克隆项目

```bash
git clone <repository-url>
cd health-manager-system
```

#### 2. 启动基础设施

```bash
cd docker
docker-compose -f docker-compose.infra.yml up -d
```

这将启动:
- Nacos (端口 8848)
- PostgreSQL (端口 5432)
- Redis (端口 6379)
- Kafka (端口 9092)

#### 3. 初始化数据库

```bash
# 连接 PostgreSQL 执行初始化脚本
psql -h localhost -U postgres -f database/init/01-init-database.sql
psql -h localhost -U postgres -f database/init/02-create-tables.sql
```

#### 4. 启动后端服务

```bash
cd health-parent

# 编译所有模块
mvn clean install -DskipTests

# 按顺序启动服务 (在不同终端窗口)
# 1. 网关
cd health-gateway && mvn spring-boot:run

# 2. 认证服务
cd health-auth-service && mvn spring-boot:run

# 3. 用户中心
cd health-user-center && mvn spring-boot:run

# 4. 数据中心
cd health-data-center && mvn spring-boot:run

# 5. AI 服务
cd health-intelligence && mvn spring-boot:run

# 6. 支持服务
cd health-support && mvn spring-boot:run
```

或使用启动脚本:

```bash
# Windows
scripts\start-local.bat

# Linux/Mac
./scripts/start-local.sh
```

#### 5. 启动前端

```bash
cd frontend/web-admin
npm install
npm run dev
```

### 访问地址

| 服务 | 地址 | 说明 |
|------|------|------|
| 前端应用 | http://localhost:3000 | Vue3 管理端 |
| API 网关 | http://localhost:8080 | 统一 API 入口 |
| Swagger UI | http://localhost:8080/swagger-ui.html | API 文档 |
| Nacos 控制台 | http://localhost:8848/nacos | 服务注册中心 |

**默认账号**:
- Nacos: nacos / nacos
- 系统: admin / admin123

## API 接口

### 认证服务 (health-auth-service)

路径前缀: `/api/auth`

| 接口 | 方法 | 描述 |
|------|------|------|
| `/login` | POST | 用户登录 |
| `/register` | POST | 用户注册 |
| `/refresh` | POST | 刷新令牌 |
| `/validate` | GET | 验证令牌 |
| `/logout` | POST | 用户登出 |

### 用户中心 (health-user-center)

路径前缀: `/api/user`, `/api/management`, `/api/dashboard`

| 接口 | 方法 | 描述 |
|------|------|------|
| `/profile` | GET | 获取用户信息 |
| `/profile` | PUT | 更新用户信息 |
| `/management/patients` | GET | 获取患者列表 |
| `/management/patients/{id}` | GET | 获取患者详情 |
| `/dashboard/stats` | GET | 获取仪表盘统计 |

### 数据中心 (health-data-center)

路径前缀: `/api/health`, `/api/questionnaire`, `/api/records`

| 接口 | 方法 | 描述 |
|------|------|------|
| `/records` | GET | 获取健康记录列表 |
| `/records` | POST | 创建健康记录 |
| `/records/{id}` | GET | 获取记录详情 |
| `/questionnaire/templates` | GET | 问卷模板列表 |
| `/questionnaire/templates/{id}` | GET | 模板详情 |
| `/questionnaire/submit` | POST | 提交问卷 |

### AI 智能服务 (health-intelligence)

路径前缀: `/api/ai`, `/api/analyze`

| 接口 | 方法 | 描述 |
|------|------|------|
| `/risk` | POST | 健康风险评估 |
| `/diagnosis` | POST | 诊断建议 |
| `/chat` | POST | AI 智能问答 |
| `/health-advice` | POST | 健康建议生成 |

### 支持服务 (health-support)

路径前缀: `/api/support`, `/api/alert`, `/api/notification`

| 接口 | 方法 | 描述 |
|------|------|------|
| `/notifications` | GET | 获取通知列表 |
| `/notifications/{id}/read` | PUT | 标记已读 |
| `/alerts` | GET | 获取预警列表 |
| `/knowledge` | GET | 获取知识库列表 |

## 数据库

### 核心数据表

| 表名 | 描述 |
|------|------|
| `users` | 用户表 |
| `patients` | 患者表 |
| `health_records` | 健康记录 |
| `chronic_diseases` | 慢病类型 |
| `questionnaire_templates` | 问卷模板 |
| `user_questionnaires` | 用户问卷 |
| `ai_analyses` | AI 分析记录 |
| `notifications` | 通知记录 |
| `alerts` | 预警记录 |

详细数据库结构见 `database/` 目录。

## 部署

### Docker Compose 部署

```bash
cd docker

# 启动所有服务
docker-compose up -d

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f
```

### 生产环境配置

1. 修改各服务的配置文件中的数据库、Redis 连接信息
2. 配置 Nacos 生产环境地址
3. 设置 JWT 密钥等安全配置
4. 配置 Kafka 集群地址

详细部署指南见 [docs/DOCKER-INFRA-GUIDE.md](docs/DOCKER-INFRA-GUIDE.md)

### 环境变量

| 变量名 | 描述 | 默认值 |
|--------|------|--------|
| `NACOS_SERVER_ADDR` | Nacos 服务地址 | localhost:8848 |
| `DB_HOST` | 数据库地址 | localhost |
| `DB_PORT` | 数据库端口 | 5432 |
| `DB_NAME` | 数据库名称 | health_manager |
| `DB_USERNAME` | 数据库用户名 | postgres |
| `DB_PASSWORD` | 数据库密码 | 123456 |
| `REDIS_HOST` | Redis 地址 | localhost |
| `REDIS_PORT` | Redis 端口 | 6379 |
| `JWT_SECRET` | JWT 密钥 | (生产环境必须修改) |

## 文档

- [环境配置指南](docs/ENVIRONMENT_SETUP.md)
- [架构设计](docs/architecture/)
- [API 设计](docs/architecture/api-design.md)
- [开发指南](docs/DEV-GUIDE.md)
- [测试指南](docs/testing/)

## 贡献指南

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'feat: Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 创建 Pull Request

## 许可证

MIT License

---

**注意**: 本系统仅供学习参考使用，不作为医疗诊断依据。如有健康问题，请咨询专业医生。

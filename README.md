# 健康管理系统 (Health Management System)

基于 Spring Cloud 微服务架构的慢性病健康管理系统，提供健康记录管理、问卷调查、AI分析等功能。

## 系统架构

### 服务划分

```
┌─────────────────────────────────────────────────────────────────┐
│                         API Gateway (8080)                       │
│                    (Spring Cloud Gateway)                        │
└─────────────────────────────────────────────────────────────────┘
                              │
        ┌─────────────────────┼─────────────────────┐
        │                     │                     │
        ▼                     ▼                     ▼
┌───────────────┐   ┌─────────────────┐   ┌─────────────────┐
│ Auth Service  │   │ User Service    │   │ Health Service  │
│   (8081)      │   │   (8082)        │   │   (8083)        │
└───────────────┘   └─────────────────┘   └─────────────────┘
                                                     │
        ┌────────────────────────────────────────────┼─────────────────┐
        │                                            │                 │
        ▼                                            ▼                 ▼
┌───────────────┐   ┌─────────────────┐   ┌─────────────────┐
│Questionnaire  │   │ AI Service      │   │ PostgreSQL      │
│ Service       │   │ (Python)        │   │   (5432)        │
│   (8084)      │   │   (8085)        │   │                 │
└───────────────┘   └─────────────────┘   └─────────────────┘
        │
        ▼
┌───────────────┐
│ Nacos (8848)  │
└───────────────┘
```

### 技术栈

| 组件 | 技术栈 |
|------|--------|
| 网关 | Spring Cloud Gateway |
| 注册中心 | Nacos 2.3.x |
| Java 服务 | Spring Boot 3.2.x + Spring Cloud 2023.x |
| 数据库 | PostgreSQL 16 |
| ORM | MyBatis-Plus 3.5.x |
| AI 服务 | Python FastAPI + Claude API |
| 前端 | Vue 3 + TypeScript + Element Plus + Vite |
| 容器化 | Docker + Docker Compose |

## 项目结构

```
health-management-system/
├── services/                      # 后端服务
│   ├── api-gateway/              # API网关
│   ├── auth-service/             # 认证服务
│   ├── user-service/             # 用户服务
│   ├── health-service/           # 健康管理服务
│   ├── questionnaire-service/    # 问卷服务
│   ├── ai-service/               # AI服务 (Python)
│   ├── common/                   # 公共模块
│   ├── database/                 # 数据库初始化脚本
│   └── pom.xml                   # Maven父项目配置
├── frontend/                     # 前端项目
│   ├── src/
│   │   ├── api/                 # API调用
│   │   ├── components/          # 组件
│   │   ├── locales/             # 国际化文件
│   │   ├── router/              # 路由
│   │   ├── stores/              # 状态管理
│   │   ├── views/               # 页面
│   │   └── main.ts
│   ├── package.json
│   └── vite.config.ts
├── docker-compose.yml            # Docker编排配置
└── README.md
```

## 功能特性

- **用户认证**: 基于JWT的用户认证，支持刷新令牌
- **用户管理**: 用户信息管理、个人资料更新、偏好设置
- **健康记录**: 生命体征、症状、检验结果、用药记录
- **疾病管理**: 疾病类型库，包含症状、风险因素、推荐检查
- **问卷系统**: 问卷模板管理、用户问卷填写
- **AI分析**: 健康风险评估、诊断建议、问卷答案分析
- **国际化**: 支持中文和英文界面切换

## 快速开始

### 前置要求

- Docker 20.10+
- Docker Compose 2.0+
- Java 17+ (本地开发)
- Python 3.11+ (本地开发)
- Node.js 18+ (前端开发)

### 1. 克隆项目

```bash
git clone <repository-url>
cd health-management-system
```

### 2. 选择启动方式

#### 方式一：Docker Compose (推荐)

创建 `.env` 文件：

```bash
# Anthropic API Key (用于Claude AI)
ANTHROPIC_API_KEY=your_api_key_here
```

启动所有服务：

```bash
# 启动所有服务
docker-compose up -d

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f
```

#### 方式二：本地开发环境

详见 [环境配置说明](docs/ENVIRONMENT_SETUP.md)

**启动步骤：**

1. **启动基础设施** (PostgreSQL, Redis) - 使用外部Nacos
   ```bash
   docker-compose -f docker-compose.local.yml up -d
   ```

2. **验证服务**
   ```bash
   # 访问 Nacos 控制台
   # http://localhost:8848/nacos (nacos/fGEhhdnFdh)
   ```

3. **启动应用服务**

   **Windows:**
   ```cmd
   # CMD
   scripts\start-local.bat

   # PowerShell
   scripts\start-local.ps1
   ```

   **Linux/Mac:**
   ```bash
   chmod +x scripts/start-local.sh scripts/stop-local.sh
   ./scripts/start-local.sh
   ```

### 4. 访问服务

| 服务 | 地址 | 说明 |
|------|------|------|
| 前端 | http://localhost | Vue3前端 |
| API网关 | http://localhost:8080 | 统一入口 |
| Nacos控制台 | http://host:30848/nacos | 服务注册中心 (nacos/fGEhhdnFdh) |
| Swagger-Health | http://localhost:8083/swagger-ui.html | 健康服务API |
| Swagger-Auth | http://localhost:8081/swagger-ui.html | 认证服务API |

**服务注册**: 启动后服务会自动注册到 Nacos，可在控制台查看

**本地开发环境配置：**
- Nacos: `localhost:30848`
- 数据库: `localhost:5432`
- Redis: `localhost:6379`

Nacos 默认账号/密码: `nacos/fGEhhdnFdh`

### 5. 初始化数据

数据库会在首次启动时自动初始化，包括：
- 表结构创建
- 疾病类型数据（高血压、糖尿病、冠心病等）
- 问卷模板数据

### 6. 测试用户注册

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"test","email":"test@example.com","password":"password123"}'
```

## 本地开发

> 详细的环境配置说明请参考：[环境配置指南](docs/ENVIRONMENT_SETUP.md)
> 服务命名统一标准请参考：[服务命名标准](docs/SERVICE_NAMING_STANDARDS.md)
> 当前服务命名分析请参考：[服务命名分析](docs/SERVICE_NAMING_ANALYSIS.md)

### 2. 配置环境变量

创建 `.env` 文件配置外部服务地址：

```bash
# 复制环境变量示例文件
cp .env.example .env

# 编辑 .env 文件，配置以下信息：
# - DB_HOST, DB_PORT, DB_NAME: PostgreSQL 配置
# - REDIS_HOST, REDIS_PORT: Redis 配置
# - ANTHROPIC_API_KEY: Claude AI API Key（可选）
```

**注意：** `.env` 文件包含敏感信息，请勿提交到版本控制

### 快速启动

1. **启动基础设施** (PostgreSQL, Redis) - 使用外部Nacos
   ```bash
   docker-compose -f docker-compose.local.yml up -d
   ```

2. **初始化数据库**
   ```bash
   # Windows
   psql -h localhost -U postgres -d postgres -f services/database/init.sql

   # Linux/Mac
   psql -h localhost -U postgres -d postgres -f services/database/init.sql
   ```

3. **启动Java服务**
   - Windows: `scripts\start-local.bat`
   - Linux/Mac: `./scripts/start-local.sh`

4. **访问服务**
   - API Gateway: http://localhost:8080
   - Health Service: http://localhost:8083/swagger-ui.html

### 单个服务开发

```bash
# 进入服务目录
cd services/auth-service

# 指定环境启动
mvn spring-boot:run -Dspring-boot.run.profiles=local

# 或使用IDE启动，设置环境变量: SPRING_PROFILES_ACTIVE=local

### Python AI服务开发

```bash
cd services/ai-service

# 安装依赖
pip install -r requirements.txt

# 配置API Key
cp .env.example .env
# 编辑 .env 文件，添加 ANTHROPIC_API_KEY

# 运行服务
python -m uvicorn app.main:app --reload
```

### 前端开发

```bash
cd frontend

# 安装依赖
npm install

# 运行开发服务器
npm run dev

# 构建生产版本
npm run build
```

## API接口

### 认证服务 (Auth Service)

| 接口 | 方法 | 描述 |
|------|------|------|
| `/api/auth/register` | POST | 用户注册 |
| `/api/auth/login` | POST | 用户登录 |
| `/api/auth/refresh` | POST | 刷新Token |
| `/api/auth/validate` | GET | 验证Token |
| `/api/auth/logout` | POST | 用户登出 |

### 用户服务 (User Service)

| 接口 | 方法 | 描述 |
|------|------|------|
| `/api/user/profile` | GET | 获取当前用户信息 |
| `/api/user/profile/{userId}` | GET | 获取指定用户信息 |
| `/api/user/profile` | PUT | 更新用户信息 |
| `/api/user/preferences` | PUT | 更新用户偏好 |

### 健康管理服务 (Health Service)

| 接口 | 方法 | 描述 |
|------|------|------|
| `/api/health/records` | POST | 创建健康记录 |
| `/api/health/records` | GET | 获取健康记录列表 |
| `/api/health/records/{recordId}` | GET | 获取记录详情 |
| `/api/health/records/{recordId}` | PUT | 更新记录 |
| `/api/health/records/{recordId}` | DELETE | 删除记录 |
| `/api/health/diseases` | GET | 获取疾病类型列表 |
| `/api/health/analyses` | GET | 获取AI分析记录 |
| `/api/health/analyses/risk-assessment` | POST | 执行风险评估 |

### 问卷服务 (Questionnaire Service)

| 接口 | 方法 | 描述 |
|------|------|------|
| `/api/questionnaire/templates` | GET | 获取问卷模板列表 |
| `/api/questionnaire/templates/{templateId}` | GET | 获取模板详情 |
| `/api/questionnaire/submit` | POST | 提交问卷答案 |
| `/api/questionnaire/user` | GET | 获取用户问卷列表 |
| `/api/questionnaire/analyze/{questionnaireId}` | POST | 分析问卷答案 |

### AI服务 (AI Service)

| 接口 | 方法 | 描述 |
|------|------|------|
| `/api/ai/analyze/risk` | POST | 健康风险评估 |
| `/api/ai/analyze/diagnosis` | POST | 诊断建议 |
| `/api/ai/analyze/questionnaire` | POST | 问卷答案分析 |
| `/api/ai/analyze/health-advice` | POST | 健康建议生成 |

## 数据库模型

### 核心表结构

| 表名 | 描述 |
|------|------|
| `users` | 用户表 |
| `refresh_tokens` | 刷新令牌表 |
| `health_records` | 健康记录表 |
| `disease_types` | 疾病类型表 |
| `questionnaire_templates` | 问卷模板表 |
| `user_questionnaires` | 用户问卷表 |
| `ai_analyses` | AI分析记录表 |

详细的数据库初始化脚本见 `services/database/init.sql`

## 国际化

系统支持中文和英文两种语言，支持运行时切换：

```typescript
import { setLanguage } from '@/locales'

// 切换到中文
setLanguage('zh-CN')

// 切换到英文
setLanguage('en-US')
```

## 部署

### 生产环境部署

1. 修改配置文件中的敏感信息
2. 构建生产镜像
3. 使用 `docker-compose.prod.yml` 部署

```bash
docker-compose -f docker-compose.prod.yml up -d
```

### 环境变量配置

| 变量名 | 描述 | 默认值 |
|--------|------|--------|
| `ANTHROPIC_API_KEY` | Claude AI API密钥 | - |
| `JWT_SECRET` | JWT签名密钥 | (默认值) |
| `POSTGRES_PASSWORD` | 数据库密码 | postgres |

## 常见问题

### 1. 服务启动失败

检查服务依赖是否正常启动：
```bash
docker-compose logs postgres
docker-compose logs nacos
```

### 2. AI服务无响应

确保配置了正确的 `ANTHROPIC_API_KEY`：
```bash
docker-compose logs ai-service
```

### 3. Nacos无法访问

等待Nacos完全启动（约30秒），检查健康状态：
```bash
curl http://localhost:8848/nacos/
```

## 测试数据

系统初始化时会创建以下测试数据：

### 疾病类型
- 高血压
- 糖尿病
- 冠心病
- 慢性阻塞性肺疾病
- 慢性肾病

### 问卷模板
- 高血压风险评估问卷
- 糖尿病风险评估问卷

## 贡献指南

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 创建 Pull Request

## 许可证

本项目采用 MIT 许可证 - 详见 [LICENSE](LICENSE) 文件

## 联系方式

如有问题或建议，请创建 Issue 或联系项目维护者。

---

**注意**: 本系统仅供学习参考使用，不作为医疗诊断依据。如有健康问题，请咨询专业医生。

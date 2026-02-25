# 前后端联调指南

## 架构概览

```
┌─────────────────────────────────────────────────────────────┐
│                        前端 (3000)                          │
│                   Vue 3 + Element Plus                      │
└─────────────────────┬───────────────────────────────────────┘
                      │ HTTP/Proxy
                      ▼
┌─────────────────────────────────────────────────────────────┐
│                   Gateway 网关 (8080)                       │
│              Spring Cloud Gateway + JWT                     │
└─────────────────────┬───────────────────────────────────────┘
                      │
        ┌─────────────┼─────────────┬─────────────┐
        │             │             │             │
        ▼             ▼             ▼             ▼
   ┌─────────┐  ┌─────────┐  ┌─────────┐  ┌─────────┐
   │ Auth    │  │ Data    │  │ Mgmt    │  │ Quest   │
   │ (8081)  │  │ (8083)  │  │ (8084)  │  │ (8082)  │
   └─────────┘  └─────────┘  └─────────┘  └─────────┘
        │             │             │             │
        └─────────────┴─────────────┴─────────────┘
                      │
        ┌─────────────┼─────────────┐
        ▼             ▼             ▼
   ┌─────────┐  ┌─────────┐  ┌─────────┐
   │PostgreSQL│ │  Redis  │  │  Nacos  │
   │  (5432) │ │  (6379) │  │  (8848) │
   └─────────┘  └─────────┘  └─────────┘
```

## 服务端口

| 服务 | 端口 | 说明 |
|------|------|------|
| **前端** | 3000 | Vue 3 + Vite |
| **Gateway** | 8080 | API 网关 |
| **Auth Service** | 8081 | 认证授权 |
| **Questionnaire Service** | 8082 | 问卷服务 |
| **Data Service** | 8083 | 健康数据 + CDR |
| **Management Service** | 8084 | 业务管理 |
| **PostgreSQL** | 5432 | 数据库 |
| **Redis** | 6379 | 缓存 |
| **Nacos** | 8848 | 注册中心 |

## 快速启动

### 1. 启动基础设施

```bash
# PostgreSQL (已安装的话)
# 确保 postgres 数据库运行在 5432 端口

# Redis (已安装的话)
redis-server

# Nacos (Docker)
docker run -d --name nacos -e MODE=standalone -p 8848:8848 nacos/nacos-server:latest
```

### 2. 启动后端服务

```bash
cd E:\appData\health-manager-system\health-parent

# 方式一: Maven 逐个启动
mvn spring-boot:run -pl health-gateway
mvn spring-boot:run -pl health-auth-service
mvn spring-boot:run -pl health-data-service
mvn spring-boot:run -pl health-management-service
mvn spring-boot:run -pl health-questionnaire-service

# 方式二: IDEA 启动
# 在 IDEA 中打开各个服务的 Application.java，右键 Run
```

### 3. 启动前端

```bash
cd E:\appData\health-manager-system\health-web-admin

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

### 4. 访问地址

| 地址 | 说明 |
|------|------|
| http://localhost:3000 | 前端应用 |
| http://localhost:8080/swagger-ui.html | API 文档 |
| http://localhost:8848/nacos | Nacos 控制台 |

## API 路由映射

| 前端请求 | 网关路由 | 目标服务 |
|----------|----------|----------|
| `/api/auth/**` | `/auth/**` | health-auth-service |
| `/api/user/**` | `/user/**` | health-user-service |
| `/api/health/**` | `/health/**` | health-data-service |
| `/api/management/**` | `/management/**` | health-management-service |
| `/api/questionnaire/**` | `/questionnaire/**` | health-questionnaire-service |

## 联调检查清单

### ✅ 后端检查

- [ ] PostgreSQL 数据库运行正常
- [ ] Redis 缓存服务运行正常
- [ ] Nacos 注册中心运行正常
- [ ] Gateway 网关启动成功 (8080)
- [ ] Auth Service 启动成功 (8081)
- [ ] Data Service 启动成功 (8083)
- [ ] Management Service 启动成功 (8084)
- [ ] 各服务注册到 Nacos

### ✅ 前端检查

- [ ] npm install 成功
- [ ] 前端启动成功 (3000)
- [ ] API 代理配置正确
- [ ] 登录页面可访问

### ✅ 功能联调

#### 认证模块
- [ ] 用户登录
- [ ] Token 获取
- [ ] Token 刷新
- [ ] 退出登录

#### 患者管理
- [ ] 患者列表查询
- [ ] 患者详情查看
- [ ] 患者信息新增/编辑

#### 慢病管理
- [ ] 慢病档案列表
- [ ] 慢病档案详情
- [ ] 慢病自动建档

#### 随访管理
- [ ] 随访记录列表
- [ ] 新增随访记录
- [ ] 随访详情查看

#### CDR 模块
- [ ] CDR 数据总览
- [ ] 检验报告查询
- [ ] 检验趋势分析
- [ ] 诊断历史查看
- [ ] 处方用药查询
- [ ] 住院记录查询

## 常见问题

### 1. 跨域问题

前端已配置 Vite 代理，确保 `vite.config.ts` 中配置正确：

```typescript
server: {
  port: 3000,
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true
    }
  }
}
```

### 2. 401 未授权

- 检查 Token 是否过期
- 检查请求头是否包含 `Authorization: Bearer <token>`
- 检查 JWT 密钥配置是否一致

### 3. 服务未注册到 Nacos

- 检查 Nacos 是否启动
- 检查服务配置中 Nacos 地址是否正确
- 检查 namespace 和 group 配置

### 4. 数据库连接失败

- 检查 PostgreSQL 是否运行
- 检查数据库连接配置
- 检查数据库用户名密码

## 测试账号

执行测试数据脚本后可用：

| 用户名 | 密码 | 角色 |
|--------|------|------|
| user1 | 123456 | doctor |
| user2 | 123456 | nurse |
| user3 | 123456 | admin |

## API 测试

### 登录测试

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user1","password":"123456"}'
```

### 获取患者列表

```bash
curl -X GET http://localhost:8080/api/management/patients \
  -H "Authorization: Bearer <token>"
```

---

*更新时间: 2026-02-25*

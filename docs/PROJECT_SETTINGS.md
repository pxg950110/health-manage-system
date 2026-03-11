# 健康管理系统 - 项目配置 (持久化记录)

> **重要提示: 这些是项目的标准配置，开发时请使用此配置**

> 最后更新: 2026-03-07

## 🔧 核心配置 (请记住)

### 数据库配置 ⚠️ 重要
```
类型: PostgreSQL
主机: localhost:5432
数据库名: postgres      (注意: 不是 health_db)
用户名: postgres
密码: 123456            (重要: 不是 postgres)
```

### 后端配置
```
端口: 8080
Context Path: /api
完整地址: http://localhost:8080/api
```

### 前端配置
```
开发端口: 3001 (Vite 自动分配)
API 代理: /api -> http://localhost:8080/api
```

### 默认账户
```
用户名: admin
密码: admin123
```

---

## 📁 配置文件位置

| 文件 | 路径 |
|------|------|
| 后端配置 | `health-service/src/main/resources/application.yml` |
| 数据库脚本 | `health-service/src/main/resources/schema.sql` |
| 前端环境变量 | `health-web-admin/.env.development` |
| 主配置文档 | `CONFIG.md` |
| 项目说明 | `README.md` |

---

## 🚀 快速启动命令

### 1. 启动 PostgreSQL (Docker)
```bash
docker run --name postgres-health --rm ^
  -e POSTGRES_PASSWORD=123456 ^
  -p 5432:5432 ^
  -d postgres:16-alpine
```

### 2. 初始化数据库
```bash
psql -U postgres -d postgres -f health-service/src/main/resources/schema.sql
```

### 3. 启动后端
```bash
cd health-service
mvn spring-boot:run
```

### 4. 启动前端
```bash
cd health-web-admin
npm run dev
```

---

## 📋 配置速查表

| 项目 | 配置值 |
|------|--------|
| **数据库类型** | PostgreSQL |
| **数据库主机** | localhost |
| **数据库端口** | 5432 |
| **数据库名** | postgres |
| **数据库用户** | postgres |
| **数据库密码** | 123456 |
| **后端端口** | 8080 |
| **后端 Context** | /api |
| **前端端口** | 3001 |
| **默认用户** | admin |
| **默认密码** | admin123 |

---

## 🔑 密码和密钥

| 用途 | 值 |
|------|-----|
| PostgreSQL 密码 | 123456 |
| Admin 用户密码 | admin123 |
| JWT Secret | health-management-system-secret-key-for-jwt-token-generation-must-be-at-least-256-bits |

---

## 📦 依赖版本

| 类别 | 依赖 | 版本 |
|------|------|------|
| 后端框架 | Spring Boot | 3.2.0 |
| 后端框架 | Java | 17 |
| ORM | MyBatis Plus | 3.5.5 |
| JWT | jjwt | 0.12.3 |
| 前端框架 | Vue | 3.4.0 |
| UI 库 | Element Plus | 2.5.0 |
| 状态管理 | Pinia | 2.1.7 |
| 路由 | Vue Router | 4.2.5 |
| 图表 | ECharts | 6.0.0 |

---

## 🌐 API 端点

```
POST /api/auth/login          - 用户登录
POST /api/auth/register       - 用户注册
POST /api/auth/logout         - 用户登出
POST /api/auth/send-code      - 发送验证码
POST /api/auth/reset-password - 重置密码
```

---

## 💾 Git 配置文件 (推荐添加到 .gitignore)

```
# IDE
.idea/
*.iml

# 构建
target/
dist/
node_modules/

# 日志
*.log

# 环境变量
.env.local
.env.*.local

# macOS
.DS_Store

# Windows
Thumbs.db
```

---

## 📝 开发笔记

### 首次启动
1. 确保 PostgreSQL 运行在 localhost:5432
2. 执行 schema.sql 初始化表结构
3. 启动后端 (端口 8080)
4. 启动前端 (端口 3001)
5. 访问 http://localhost:3001

### 常见问题
- 端口 8080 被占用: `taskkill //F //PID <进程号>`
- 数据库连接失败: 检查 PostgreSQL 是否启动
- 验证码测试: 后端会打印验证码到控制台

### 修改配置后
- 后端: 修改 application.yml 后重启
- 前端: 修改 .env 文件后重启 dev server
- 数据库: 修改密码后需同步更新 application.yml

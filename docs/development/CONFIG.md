# 健康管理系统 - 项目配置

> 最后更新: 2026-03-07

## 数据库配置

| 配置项 | 值 |
|--------|-----|
| 数据库类型 | PostgreSQL |
| 主机 | localhost |
| 端口 | 5432 |
| 数据库名 | postgres |
| 用户名 | postgres |
| 密码 | 123456 |
| 驱动 | org.postgresql.Driver |
| 连接URL | jdbc:postgresql://localhost:5432/postgres |

## 后端配置

### 应用配置

| 配置项 | 值 |
|--------|-----|
| 应用名称 | health-service |
| 版本 | 1.0.0 |
| Java 版本 | 17 |
| Spring Boot | 3.2.0 |
| 服务端口 | 8080 |
| Context Path | /api |
| API 地址 | http://localhost:8080/api |

### JWT 配置

| 配置项 | 值 |
|--------|-----|
| Secret | health-management-system-secret-key-for-jwt-token-generation-must-be-at-least-256-bits |
| Token 有效期 | 86400000 ms (24小时) |
| Refresh Token 有效期 | 604800000 ms (7天) |

### MyBatis Plus 配置

| 配置项 | 值 |
|--------|-----|
| Mapper 位置 | classpath*:mapper/**/*.xml |
| 实体包 | com.health.system.entity |
| 驼峰转换 | 开启 |
| SQL 日志 | 开启 |
| ID 类型 | 自增 (auto) |
| 逻辑删除字段 | deleted |
| 删除值 | 1 |
| 未删除值 | 0 |

## 前端配置

### 应用配置

| 配置项 | 值 |
|--------|-----|
| 应用名称 | health-management-frontend |
| 版本 | 1.0.0 |
| 开发端口 | 3001 |
| API Base | /api (代理到 8080) |

### 依赖版本

| 依赖 | 版本 |
|------|------|
| Vue | 3.4.0 |
| Vite | Latest |
| Element Plus | 2.5.0 |
| Element Plus Icons | 2.3.1 |
| Pinia | 2.1.7 |
| Vue Router | 4.2.5 |
| Axios | 1.6.5 |
| Vue I18n | 9.9.1 |
| ECharts | 6.0.0 |
| Chart.js | 4.4.1 |

## 默认账户

| 用户名 | 密码 | 说明 |
|--------|------|------|
| admin | admin123 | 系统管理员 |

## 启动命令

### 后端
```bash
cd health-service
mvn spring-boot:run
```

### 前端
```bash
cd health-web-admin
npm run dev
```

### PostgreSQL (Docker)
```bash
docker run --name postgres-health ^
  -e POSTGRES_PASSWORD=123456 ^
  -p 5432:5432 ^
  -d postgres:16-alpine
```

## API 接口

### 认证接口

| 接口 | 方法 | 描述 |
|------|------|------|
| `/api/auth/login` | POST | 用户登录 |
| `/api/auth/register` | POST | 用户注册 |
| `/api/auth/logout` | POST | 用户登出 |
| `/api/auth/send-code` | POST | 发送验证码 |
| `/api/auth/reset-password` | POST | 重置密码 |

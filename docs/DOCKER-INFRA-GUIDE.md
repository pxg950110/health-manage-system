# Docker 基础设施部署指南

## 概述

本指南说明如何使用 Docker Compose 部署健康管理系统的基础设施。

## 服务清单

| 服务 | 端口 | 说明 |
|------|------|------|
| PostgreSQL 16 | 5432 | 主数据库 |
| Redis 7 | 6379 | 缓存服务 |
| Nacos 2.3 | 8848/30848 | 服务注册中心 |
| PgAdmin4 | 5050 | 数据库管理 (可选) |
| Redis Commander | 8081 | Redis管理 (可选) |

## 快速启动

### Windows

```bash
# 方式一：使用脚本
scripts\start-infra.bat

# 方式二：命令行
docker-compose -f docker-compose.infra.yml up -d
```

### Linux/Mac

```bash
# 启动所有基础设施
docker-compose -f docker-compose.infra.yml up -d

# 查看服务状态
docker-compose -f docker-compose.infra.yml ps

# 查看日志
docker-compose -f docker-compose.infra.yml logs -f
```

## 服务信息

### PostgreSQL

| 配置 | 值 |
|------|------|
| 端口 | 5432 |
| 用户名 | postgres |
| 密码 | 123456 |
| 数据库 | postgres, nacos |

### Redis

| 配置 | 值 |
|------|------|
| 端口 | 6379 |
| 密码 | 无 |
| 最大内存 | 256MB |

### Nacos

| 配置 | 值 |
|------|------|
| HTTP 端口 | 8848 |
| API 端口 | 30848 |
| 用户名 | nacos |
| 密码 | nacos |
| 控制台 | http://localhost:8848/nacos |

## 可选工具

启动管理工具需要添加 `--profile tools` 参数：

```bash
# 启动基础服务 + 管理工具
docker-compose -f docker-compose.infra.yml --profile tools up -d
```

| 工具 | 地址 | 说明 |
|------|------|------|
| PgAdmin4 | http://localhost:5050 | PostgreSQL 管理界面 |
| Redis Commander | http://localhost:8081 | Redis 管理界面 |

### PgAdmin 登录

- Email: `admin@health.local`
- Password: `admin123`

## 常用命令

```bash
# 启动服务
docker-compose -f docker-compose.infra.yml up -d

# 停止服务
docker-compose -f docker-compose.infra.yml stop

# 重启服务
docker-compose -f docker-compose.infra.yml restart

# 停止并删除容器（保留数据）
docker-compose -f docker-compose.infra.yml down

# 停止并删除容器和数据卷（清空所有数据）
docker-compose -f docker-compose.infra.yml down -v

# 查看特定服务日志
docker-compose -f docker-compose.infra.yml logs -f postgres
docker-compose -f docker-compose.infra.yml logs -f nacos

# 进入 PostgreSQL 容器
docker exec -it health_postgres psql -U postgres

# 进入 Redis 容器
docker exec -it health_redis redis-cli
```

## 数据持久化

数据存储在 Docker 卷中：

| 卷名 | 说明 |
|------|------|
| `postgres_data` | PostgreSQL 数据 |
| `redis_data` | Redis 数据 |
| `nacos_data` | Nacos 配置数据 |
| `nacos_logs` | Nacos 日志 |

### 查看卷

```bash
docker volume ls | grep health
```

### 备份数据

```bash
# 备份 PostgreSQL
docker exec health_postgres pg_dumpall -U postgres > backup_$(date +%Y%m%d).sql

# 备份 Redis
docker exec health_redis redis-cli BGSAVE
docker cp health_redis:/data/dump.rdb ./redis_backup_$(date +%Y%m%d).rdb
```

## 故障排除

### 1. Nacos 启动失败

Nacos 依赖 PostgreSQL，确保 PostgreSQL 先启动并健康：

```bash
# 检查 PostgreSQL 状态
docker-compose -f docker-compose.infra.yml ps postgres

# 查看 Nacos 日志
docker-compose -f docker-compose.infra.yml logs nacos
```

### 2. 端口被占用

检查端口占用：

```bash
# Windows
netstat -an | findstr "5432"
netstat -an | findstr "6379"
netstat -an | findstr "8848"

# Linux/Mac
lsof -i :5432
lsof -i :6379
lsof -i :8848
```

### 3. 数据库连接失败

1. 确保 PostgreSQL 容器正常运行
2. 检查数据库是否已创建
3. 验证用户名密码

### 4. 重置所有数据

```bash
# 停止并删除所有容器和卷
docker-compose -f docker-compose.infra.yml down -v

# 重新启动
docker-compose -f docker-compose.infra.yml up -d
```

## 与后端服务集成

修改后端服务配置连接 Docker 中的服务：

```yaml
# application-local.yml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/postgres
    username: postgres
    password: 123456
  data:
    redis:
      host: localhost
      port: 6379
  cloud:
    nacos:
      server-addr: localhost:30848
      username: nacos
      password: nacos
```

---

*更新时间: 2026-02-25*

# Docker 基础设施部署指南

## 概述

本指南说明如何使用 Docker Compose 部署健康管理系统的基础设施（PostgreSQL + Redis + Nacos）。

## 快速启动

### 方式一：启动所有基础设施

```bash
# 启动 PostgreSQL + Redis + Nacos
docker-compose -f docker-compose.infra.yml up -d

# 查看服务状态
docker-compose -f docker-compose.infra.yml ps

# 查看日志
docker-compose -f docker-compose.infra.yml logs -f
```

### 方式二：单独启动服务

```bash
# 只启动 PostgreSQL + Redis
docker-compose -f docker-compose.infra.yml up -d postgres redis

# 只启动 Nacos（需要 PostgreSQL 先启动）
docker-compose -f docker-compose.infra.yml up -d nacos
```

### 方式三：启动管理工具

```bash
# 启动 PgAdmin 和 Redis Commander
docker-compose -f docker-compose.infra.yml --profile tools up -d pgadmin redis-commander
```

---

## 服务信息

| 服务 | 端口 | 用户名 | 密码 |
|------|------|--------|------|
| PostgreSQL | 5432 | postgres | 123456 |
| Redis | 6379 | - | - |
| Nacos | 8848/30848 | nacos | nacos |
| PgAdmin | 5050 | admin@health.local | admin123 |
| Redis Commander | 8081 | - | - |

---

## 访问地址

| 服务 | 地址 |
|------|------|
| Nacos 控制台 | http://localhost:8848/nacos |
| PgAdmin | http://localhost:5050 |
| Redis Commander | http://localhost:8081 |

---

## 数据库自动初始化

PostgreSQL 容器首次启动时会自动执行以下脚本：

| 顺序 | 脚本 | 说明 |
|------|------|------|
| 1 | `database/init/01-init-database.sql` | 创建数据库 |
| 2 | `database/init/02-create-tables.sql` | 创建表结构 |
| 3 | `database/test/test-data-1000-patients.sql` | 导入1000人测试数据 |
| 4 | `database/test/test-data-cdr.sql` | 导入CDR测试数据 |

### 跳过测试数据

如果不需要测试数据，修改 `docker-compose.infra.yml`：

```yaml
volumes:
  - ./database/init/01-init-database.sql:/docker-entrypoint-initdb.d/01-init-database.sql:ro
  - ./database/init/02-create-tables.sql:/docker-entrypoint-initdb.d/02-create-tables.sql:ro
  # 注释掉以下两行
  # - ./database/test/test-data-1000-patients.sql:/docker-entrypoint-initdb.d/03-test-data-patients.sql:ro
  # - ./database/test/test-data-cdr.sql:/docker-entrypoint-initdb.d/04-test-data-cdr.sql:ro
```

---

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

# 查看日志
docker-compose -f docker-compose.infra.yml logs -f postgres

# 进入 PostgreSQL 容器
docker exec -it health_postgres psql -U postgres

# 进入 Redis 容器
docker exec -it health_redis redis-cli
```

---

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

---

## 故障排除

### 1. Nacos 启动失败

Nacos 依赖 PostgreSQL，确保 PostgreSQL 先启动并健康：

```bash
# 检查 PostgreSQL 状态
docker-compose -f docker-compose.infra.yml ps postgres

# 查看 Nacos 日志
docker-compose -f docker-compose.infra.yml logs nacos
```

### 2. 数据库初始化失败

检查初始化脚本是否有语法错误：

```bash
# 查看 PostgreSQL 初始化日志
docker-compose -f docker-compose.infra.yml logs postgres | grep "init"
```

### 3. 端口被占用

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

### 4. 重置所有数据

```bash
# 停止并删除所有容器和卷
docker-compose -f docker-compose.infra.yml down -v

# 重新启动
docker-compose -f docker-compose.infra.yml up -d
```

---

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

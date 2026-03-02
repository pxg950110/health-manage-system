# CI/CD 部署指南

本指南介绍如何使用 CI/CD 系统部署健康管理系统的各个服务。

## 目录

- [概述](#概述)
- [架构](#架构)
- [前置要求](#前置要求)
- [本地部署](#本地部署)
- [GitHub Actions CI/CD](#github-actions-cicd)
- [手动部署](#手动部署)
- [更新服务](#更新服务)
- [回滚](#回滚)
- [健康检查](#健康检查)
- [故障排查](#故障排查)

## 概述

健康管理系统使用 Docker 容器化部署，支持以下部署方式：

1. **本地开发**: 使用 Docker Compose 在本地运行所有服务
2. **Staging 环境**: 自动部署测试环境
3. **生产环境**: 蓝绿部署或滚动更新

## 架构

```
┌─────────────────────────────────────────────────────────────┐
│                        负载均衡器 / Nginx                      │
└──────────────────────────┬──────────────────────────────────┘
                           │
┌──────────────────────────┴──────────────────────────────────┐
│                      API Gateway (8080)                      │
└──────┬────────┬────────┬────────┬────────┬────────┬─────────┤
       │        │        │        │        │        │         │
    Auth  User   Data    Question  Alert   AI    Frontend
    (81)  (82)   (83)    (84)     (86)    (85)    (80)
       │        │        │        │        │        │
       └────────┴────────┴────────┴────────┴────────┘
                        │
          ┌─────────────┼─────────────┐
          │             │             │
      PostgreSQL     Redis         Kafka
```

## 前置要求

### 本地开发

- Docker >= 24.0
- Docker Compose >= 2.20
- 8GB+ 内存
- 20GB+ 磁盘空间

### 生产服务器

- Docker >= 24.0
- Docker Compose >= 2.20
- 16GB+ 内存
- 100GB+ 磁盘空间
- SSH 访问权限

## 本地部署

### 1. 克隆仓库

```bash
git clone https://github.com/your-org/health-management-system.git
cd health-management-system
```

### 2. 配置环境变量

```bash
cp .env.example .env
# 编辑 .env 文件，设置必要的环境变量
```

### 3. 启动服务

```bash
# 启动所有服务
docker-compose up -d

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f
```

### 4. 访问服务

| 服务 | URL | 凭据 |
|-----|-----|------|
| 前端 | http://localhost | - |
| API Gateway | http://localhost:8080 | - |
| 认证服务 | http://localhost:8081 | - |

## GitHub Actions CI/CD

### 工作流

项目包含两个主要工作流：

1. **docker-build.yml**: 构建并推送 Docker 镜像
2. **deploy.yml**: 部署到 staging 或生产环境

### 配置 Secrets

在 GitHub 仓库设置中添加以下 Secrets：

| Secret 名称 | 描述 |
|------------|------|
| `GITHUB_TOKEN` | GitHub 自动提供，用于推送镜像到 GHCR |
| `STAGING_SSH_KEY` | Staging 服务器 SSH 私钥 |
| `STAGING_HOST` | Staging 服务器地址 |
| `STAGING_USER` | Staging 服务器用户名 |
| `PRODUCTION_SSH_KEY` | 生产服务器 SSH 私钥 |
| `PRODUCTION_HOST` | 生产服务器地址 |
| `PRODUCTION_USER` | 生产服务器用户名 |
| `SLACK_WEBHOOK` | Slack 通知 Webhook |

### 触发部署

#### 自动部署

- 推送到 `develop` 分支 → 部署到 Staging
- 推送到 `master` 分支 → 部署到 Production

#### 手动部署

1. 进入 GitHub Actions 页面
2. 选择 "Deploy" 工作流
3. 点击 "Run workflow"
4. 选择环境和目标服务

## 手动部署

### 使用部署脚本

```bash
# 赋予执行权限
chmod +x scripts/deploy.sh

# 部署到 staging
./scripts/deploy.sh staging latest

# 部署到生产环境（蓝绿部署）
./scripts/deploy.sh production v1.0.0 blue-green

# 部署特定提交版本
./scripts/deploy.sh production $(git rev-parse --short HEAD)
```

### 使用 Docker Compose

```bash
# 使用 staging 配置
docker-compose -f docker-compose.staging.yml up -d

# 使用生产配置
docker-compose -f docker-compose.production.yml up -d

# 拉取最新镜像后重启
docker-compose pull && docker-compose up -d
```

## 更新服务

### 更新单个服务

```bash
# 使用更新脚本
chmod +x scripts/update-services.sh
./scripts/update-services.sh gateway latest

# 或使用 docker-compose
docker-compose pull health-gateway
docker-compose up -d health-gateway
```

### 更新所有服务

```bash
# 拉取所有最新镜像
docker-compose pull

# 重启所有服务
docker-compose up -d

# 或使用更新脚本
./scripts/update-services.sh all latest
```

## 回滚

### 使用回滚脚本

```bash
# 赋予执行权限
chmod +x scripts/rollback.sh

# 回滚单个服务到上一版本
./scripts/rollback.sh gateway

# 回滚到指定版本
./scripts/rollback.sh auth v1.0.5

# 回滚所有服务
./scripts/rollback.sh all previous
```

### 手动回滚

```bash
# 1. 查看当前运行的镜像
docker-compose ps

# 2. 查看可用的镜像版本
docker images | grep health-system

# 3. 修改 docker-compose.yml 中的镜像标签
# 4. 重新部署
docker-compose up -d --force-recreate <service-name>
```

## 健康检查

### 使用健康检查脚本

```bash
# 赋予执行权限
chmod +x scripts/health-check.sh

# 运行健康检查
./scripts/health-check.sh

# 检查特定网关
GATEWAY_URL=http://localhost:8080 ./scripts/health-check.sh
```

### 手动检查

```bash
# 检查所有容器状态
docker-compose ps

# 检查特定服务日志
docker-compose logs -f health-gateway

# 进入容器检查
docker-compose exec health-gateway bash
```

### API 健康检查端点

| 服务 | 健康检查端点 |
|-----|-------------|
| Gateway | `GET /actuator/health` |
| Auth | `GET /auth/actuator/health` |
| User | `GET /user/actuator/health` |
| Data | `GET /data/actuator/health` |
| Questionnaire | `GET /questionnaire/actuator/health` |
| Alert | `GET /alert/actuator/health` |
| AI | `GET /health` |

## 故障排查

### 服务无法启动

1. 检查日志
   ```bash
   docker-compose logs <service-name>
   ```

2. 检查容器状态
   ```bash
   docker-compose ps
   ```

3. 检查资源使用
   ```bash
   docker stats
   ```

### 连接数据库失败

1. 检查数据库是否运行
   ```bash
   docker-compose ps postgres
   ```

2. 检查网络连接
   ```bash
   docker-compose exec health-auth-service ping postgres
   ```

3. 检查数据库连接配置
   ```bash
   docker-compose exec health-auth-service env | grep DATASOURCE
   ```

### 镜像拉取失败

1. 检查认证
   ```bash
   echo $GITHUB_TOKEN | docker login ghcr.io -u <username> --password-stdin
   ```

2. 检查镜像是否存在
   ```bash
   docker pull ghcr.io/<org>/health-system/<service>:<tag>
   ```

### 性能问题

1. 查看容器资源使用
   ```bash
   docker stats --no-stream
   ```

2. 调整资源限制（编辑 docker-compose.yml）
   ```yaml
   deploy:
     resources:
       limits:
         cpus: '2'
         memory: 2G
   ```

## 监控

### Prometheus 指标

各服务暴露以下端点：

- `/actuator/prometheus` - Spring Boot 指标
- `/metrics` - 自定义指标

### 日志

查看所有服务日志：
```bash
docker-compose logs -f
```

查看特定服务日志：
```bash
docker-compose logs -f health-gateway
```

导出日志：
```bash
docker-compose logs > logs_$(date +%Y%m%d_%H%M%S).txt
```

## 备份

### 数据库备份

```bash
# 备份数据库
docker-compose exec postgres pg_dump -U postgres health_production > backup_$(date +%Y%m%d).sql

# 恢复数据库
docker-compose exec -T postgres psql -U postgres health_production < backup_20240101.sql
```

### 数据卷备份

```bash
# 备份所有卷
docker run --rm \
  -v health_system_postgres_data:/data \
  -v $(pwd)/backups:/backup \
  alpine tar czf /backup/postgres_$(date +%Y%m%d).tar.gz -C /data .
```

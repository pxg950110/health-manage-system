# Phase 1 基础设施单机部署指南

## 概述

本文档描述健康管理系统 Phase 1 基础设施的单机部署方案，适用于开发、测试和小规模生产环境。

> **注意**: 本方案采用单机架构，简化部署流程，降低资源需求。如需高可用性，请参考集群部署文档。

## 架构对比

| 组件 | 集群架构 | 单机架构 | 简化说明 |
|------|----------|----------|----------|
| Kafka | 3节点ZK + 3节点Kafka | **KRaft单节点** | 无需ZooKeeper，简化部署 |
| Redis | 6节点Cluster (3主3从) | **单机 + 持久化** | RDB+AOF双持久化保证数据安全 |
| PostgreSQL | - | 单节点 | 保持不变 |
| Nacos | - | 单节点 (standalone) | 保持不变 |
| 监控系统 | - | Prometheus + Grafana | 保持不变 |
| AI平台 | - | TensorFlow Serving + MLflow | 保持不变 |

## 架构图

```
┌─────────────────────────────────────────────────────────────────┐
│                    Health Management System                       │
│                       Phase 1 Infrastructure                      │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  ┌─────────────────────────────────────────────────────────┐    │
│  │                   Message Queue                          │    │
│  │  ┌──────────────────────────────────────────────────┐   │    │
│  │  │      Kafka (KRaft Mode, Single Node)              │   │    │
│  │  │      - Port: 9092                                │   │    │
│  │  │      - No ZooKeeper Required                     │   │    │
│  │  │      - JMX: 9999                                 │   │    │
│  │  └──────────────────────────────────────────────────┘   │    │
│  │  ┌──────────────────────────────────────────────────┐   │    │
│  │  │      Kafka UI (Port: 9000)                        │   │    │
│  │  └──────────────────────────────────────────────────┘   │    │
│  └─────────────────────────────────────────────────────────┘    │
│                              │                                   │
│  ┌─────────────────────────────────────────────────────────┐    │
│  │                   Data Storage                            │    │
│  │  ┌────────────┐  ┌────────────┐  ┌────────────┐        │    │
│  │  │ PostgreSQL │  │   Redis    │  │   Neo4j    │        │    │
│  │  │  :5432     │  │   :6379    │  │  :7474/7687│       │    │
│  │  │  (主数据库) │  │(缓存/会话)  │  │  (图数据库) │        │    │
│  │  └────────────┘  └────────────┘  └────────────┘        │    │
│  └─────────────────────────────────────────────────────────┘    │
│                              │                                   │
│  ┌─────────────────────────────────────────────────────────┐    │
│  │                   Service Registry                         │    │
│  │  ┌──────────────────────────────────────────────────┐   │    │
│  │  │      Nacos (Standalone Mode)                      │   │    │
│  │  │      - HTTP: 8848                                │   │    │
│  │  │      - gRPC: 30848                               │   │    │
│  │  └──────────────────────────────────────────────────┘   │    │
│  └─────────────────────────────────────────────────────────┘    │
│                              │                                   │
│  ┌─────────────────────────────────────────────────────────┐    │
│  │                   Monitoring & Observability                │    │
│  │  ┌────────────┐  ┌────────────┐  ┌────────────┐        │    │
│  │  │ Prometheus │  │  Grafana   │  │AlertManager│        │    │
│  │  │  :9090     │  │  :3030     │  │  :9095     │        │    │
│  │  └────────────┘  └────────────┘  └────────────┘        │    │
│  └─────────────────────────────────────────────────────────┘    │
│                              │                                   │
│  ┌─────────────────────────────────────────────────────────┐    │
│  │                   AI Platform                              │    │
│  │  ┌────────────┐  ┌────────────┐  ┌────────────┐        │    │
│  │  │   MLflow   │  │    TF      │  │   MinIO    │        │    │
│  │  │  :5000     │  │ Serving    │  │  :9000/9001│       │    │
│  │  │(实验追踪)   │  │ :8500/8501 │  │(模型存储)   │        │    │
│  │  └────────────┘  └────────────┘  └────────────┘        │    │
│  └─────────────────────────────────────────────────────────┘    │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘
```

## 资源需求

### 最小配置

| 组件 | CPU | 内存 | 磁盘 |
|------|-----|------|------|
| PostgreSQL | 1核 | 1GB | 10GB |
| Redis | 0.5核 | 512MB | 5GB |
| Nacos | 0.5核 | 512MB | 5GB |
| Kafka (KRaft) | 1核 | 1GB | 20GB |
| 监控系统 | 1核 | 1GB | 20GB |
| AI平台 | 2核 | 2GB | 30GB |
| **总计** | **6核** | **6GB** | **90GB** |

### 推荐配置

| 组件 | CPU | 内存 | 磁盘 |
|------|-----|------|------|
| PostgreSQL | 2核 | 2GB | 50GB |
| Redis | 1核 | 1GB | 10GB |
| Nacos | 1核 | 1GB | 10GB |
| Kafka (KRaft) | 2核 | 2GB | 50GB |
| 监控系统 | 2核 | 2GB | 50GB |
| AI平台 | 4核 | 4GB | 100GB |
| **总计** | **12核** | **12GB** | **270GB** |

## 部署步骤

### 前置条件

- Docker Engine 20.10+
- Docker Compose 2.0+
- 以下端口未被占用: 5432, 6379, 7474, 7687, 8848, 9092, 9000, 9090, 3030, 5000, 8500

### 1. 核心基础设施部署

部署 PostgreSQL, Redis, Nacos, Neo4j:

```bash
cd docker

# 启动核心基础设施
docker-compose -f docker-compose.infra.yml up -d

# 查看服务状态
docker-compose -f docker-compose.infra.yml ps

# 查看日志
docker-compose -f docker-compose.infra.yml logs -f
```

**验证:**

```bash
# 验证 PostgreSQL
docker exec -it health_postgres psql -U postgres -c "SELECT version();"

# 验证 Redis
docker exec -it health_redis redis-cli ping

# 验证 Nacos (等待约30秒)
curl http://localhost:8848/nacos/v1/console/health/liveness

# 验证 Neo4j
curl -u neo4j:health123 http://localhost:7474
```

### 2. Kafka 单机部署 (KRaft模式)

```bash
# 启动 Kafka (KRaft模式，无需ZooKeeper)
docker-compose -f docker-compose.kafka-single.yml up -d

# 查看状态
docker-compose -f docker-compose.kafka-single.yml ps

# 查看日志
docker-compose -f docker-compose.kafka-single.yml logs -f kafka
```

**KRaft模式说明:**

Kafka KRaft (Kafka Raft) 模式是 Kafka 2.8+ 引入的新架构，不再依赖 ZooKeeper：

| 特性 | 传统模式 (ZooKeeper) | KRaft模式 |
|------|---------------------|-----------|
| 依赖组件 | 需要独立部署ZooKeeper | 无需外部依赖 |
| 部署复杂度 | 较高 | 简化 |
| 启动时间 | 较慢 | 更快 |
| 适用场景 | 集群部署 | 单机/集群均可 |

**验证:**

```bash
# 等待Kafka启动 (约30秒)
docker logs health_kafka --tail 50

# 检查Kafka状态
docker exec -it health_kafka kafka-broker-api-versions --bootstrap-server localhost:9092

# 创建测试主题
docker exec -it health_kafka kafka-topics --bootstrap-server localhost:9092 --create --topic test-topic --partitions 3 --replication-factor 1

# 列出主题
docker exec -it health_kafka kafka-topics --bootstrap-server localhost:9092 --list

# 访问 Kafka UI
# 浏览器打开: http://localhost:9000
```

**创建项目所需主题:**

```bash
# 健康数据主题
docker exec -it health_kafka kafka-topics --bootstrap-server localhost:9092 --create --topic health-data --partitions 3 --replication-factor 1

# 预警事件主题
docker exec -it health_kafka kafka-topics --bootstrap-server localhost:9092 --create --topic health-alert --partitions 3 --replication-factor 1

# 通知主题
docker exec -it health_kafka kafka-topics --bootstrap-server localhost:9092 --create --topic health-notification --partitions 3 --replication-factor 1

# CDR同步主题
docker exec -it health_kafka kafka-topics --bootstrap-server localhost:9092 --create --topic cdr-sync --partitions 3 --replication-factor 1
```

### 3. Redis 单机持久化配置

Redis 单机模式使用 RDB + AOF 双持久化保证数据安全：

**当前配置 (docker-compose.infra.yml):**

```yaml
redis:
  command: >
    redis-server
    --appendonly yes
    --maxmemory 256mb
    --maxmemory-policy allkeys-lru
```

**持久化说明:**

| 持久化方式 | 说明 | 配置 |
|-----------|------|------|
| RDB | 定时快照，恢复速度快 | 默认开启 |
| AOF | 记录写操作，数据更安全 | `--appendonly yes` |

**验证持久化:**

```bash
# 查看持久化配置
docker exec -it health_redis redis-cli CONFIG GET appendonly

# 查看持久化文件
docker exec -it health_redis ls -la /data/

# 测试数据持久化
docker exec -it health_redis redis-cli SET test_key "test_value"
docker exec -it health_redis redis-cli BGSAVE
```

### 4. 监控系统部署

```bash
# 启动监控系统
docker-compose -f docker-compose.monitoring.yml up -d

# 查看状态
docker-compose -f docker-compose.monitoring.yml ps
```

**访问监控界面:**

| 组件 | URL | 凭据 |
|------|-----|------|
| Prometheus | http://localhost:9090 | - |
| Grafana | http://localhost:3030 | admin/admin123 |
| AlertManager | http://localhost:9095 | - |

**配置数据源:**

1. 登录 Grafana (admin/admin123)
2. 添加 Prometheus 数据源: http://prometheus:9090
3. 导入预配置的 Dashboard

### 5. AI平台部署

```bash
# 启动AI平台
docker-compose -f docker-compose-ai.yml up -d

# 查看状态
docker-compose -f docker-compose.ai.yml ps
```

**访问AI平台:**

| 组件 | URL | 说明 |
|------|-----|------|
| MLflow | http://localhost:5000 | 实验追踪和模型管理 |
| TensorFlow Serving | http://localhost:8501 | 模型推理API |
| MinIO Console | http://localhost:9001 | 对象存储管理 (admin/admin123) |

## 一键启动脚本

### Windows

```batch
@echo off
echo Starting Health Management System Infrastructure...

cd docker

echo Starting core infrastructure...
docker-compose -f docker-compose.infra.yml up -d

echo Waiting for services to be ready...
timeout /t 30 /nobreak

echo Starting Kafka...
docker-compose -f docker-compose.kafka-single.yml up -d

echo Starting monitoring...
docker-compose -f docker-compose.monitoring.yml up -d

echo Starting AI platform...
docker-compose -f docker-compose-ai.yml up -d

echo All services started!
echo.
echo Service URLs:
echo - Nacos: http://localhost:8848/nacos
echo - Kafka UI: http://localhost:9000
echo - Grafana: http://localhost:3030
echo - MLflow: http://localhost:5000
pause
```

### Linux/Mac

```bash
#!/bin/bash
set -e

echo "Starting Health Management System Infrastructure..."

cd docker

echo "Starting core infrastructure..."
docker-compose -f docker-compose.infra.yml up -d

echo "Waiting for services to be ready..."
sleep 30

echo "Starting Kafka..."
docker-compose -f docker-compose.kafka-single.yml up -d

echo "Starting monitoring..."
docker-compose -f docker-compose.monitoring.yml up -d

echo "Starting AI platform..."
docker-compose -f docker-compose-ai.yml up -d

echo "All services started!"
echo ""
echo "Service URLs:"
echo "- Nacos: http://localhost:8848/nacos"
echo "- Kafka UI: http://localhost:9000"
echo "- Grafana: http://localhost:3030"
echo "- MLflow: http://localhost:5000"
```

## 验证清单

部署完成后，请验证以下项目：

### 核心服务

- [ ] PostgreSQL 可连接，数据库已创建
- [ ] Redis 可读写，持久化已配置
- [ ] Nacos 控制台可访问
- [ ] Neo4j 可连接
- [ ] Kafka 可创建/列出主题
- [ ] Kafka UI 可显示集群信息

### 监控系统

- [ ] Prometheus 可访问，目标服务正常
- [ ] Grafana 可登录，数据源已配置
- [ ] AlertManager 可访问

### AI平台

- [ ] MLflow UI 可访问
- [ ] TensorFlow Serving 健康检查通过
- [ ] MinIO 可访问

## 运维命令

### 服务管理

```bash
# 查看所有服务状态
docker-compose -f docker-compose.infra.yml ps
docker-compose -f docker-compose.kafka-single.yml ps
docker-compose -f docker-compose.monitoring.yml ps
docker-compose -f docker-compose.ai.yml ps

# 重启特定服务
docker-compose -f docker-compose.infra.yml restart postgres
docker-compose -f docker-compose.kafka-single.yml restart kafka

# 查看日志
docker-compose -f docker-compose.infra.yml logs -f postgres
docker-compose -f docker-compose.kafka-single.yml logs -f kafka

# 停止所有服务
docker-compose -f docker-compose.infra.yml down
docker-compose -f docker-compose.kafka-single.yml down
docker-compose -f docker-compose.monitoring.yml down
docker-compose -f docker-compose.ai.yml down

# 停止并删除数据
docker-compose -f docker-compose.infra.yml down -v
```

### 数据备份

```bash
# 备份 PostgreSQL
docker exec health_postgres pg_dumpall -U postgres > backup_$(date +%Y%m%d).sql

# 备份 Redis
docker exec health_redis redis-cli BGSAVE
docker cp health_redis:/data/dump.rdb ./redis_backup_$(date +%Y%m%d).rdb

# 备份 Kafka 数据
docker exec health_kafka tar czf /tmp/kafka-backup.tar.gz /var/lib/kafka/data
docker cp health_kafka:/tmp/kafka-backup.tar.gz ./kafka_backup_$(date +%Y%m%d).tar.gz
```

### 数据恢复

```bash
# 恢复 PostgreSQL
cat backup_YYYYMMDD.sql | docker exec -i health_postgres psql -U postgres

# 恢复 Redis
docker cp redis_backup_YYYYMMDD.rdb health_redis:/data/dump.rdb
docker-compose -f docker-compose.infra.yml restart redis
```

## 故障排除

### Kafka 启动失败

```bash
# 查看 Kafka 日志
docker logs health_kafka --tail 100

# 检查 KRaft 目录
docker exec health_kafka ls -la /var/lib/kafka/data/

# 重新初始化 KRaft
docker-compose -f docker-compose.kafka-single.yml down -v
docker-compose -f docker-compose.kafka-single.yml up -d
```

### Redis 数据丢失

```bash
# 检查持久化文件
docker exec health_redis ls -la /data/

# 检查 AOF 状态
docker exec health_redis redis-cli INFO persistence

# 手动触发保存
docker exec health_redis redis-cli BGSAVE
```

### 端口冲突

```bash
# Windows
netstat -an | findstr "5432"
netstat -an | findstr "6379"
netstat -an | findstr "9092"

# Linux/Mac
lsof -i :5432
lsof -i :6379
lsof -i :9092

# 解决方法: 修改 docker-compose 文件中的端口映射
```

### 内存不足

```bash
# 查看容器资源使用
docker stats

# 调整内存限制 (编辑 docker-compose 文件)
deploy:
  resources:
    limits:
      memory: 1G
    reservations:
      memory: 512M
```

## 性能优化

### Kafka 优化

```yaml
environment:
  KAFKA_NUM_PARTITIONS: 6          # 增加分区数
  KAFKA_LOG_RETENTION_HOURS: 168   # 日志保留7天
  KAFKA_LOG_SEGMENT_BYTES: 1073741824  # 1GB分段
  KAFKA_LOG_RETENTION_CHECK_INTERVAL_MS: 300000
```

### Redis 优化

```yaml
command: >
  redis-server
  --appendonly yes
  --appendfsync everysec           # 每秒同步
  --maxmemory 512mb                # 增加内存
  --maxmemory-policy allkeys-lru   # LRU淘汰策略
```

### PostgreSQL 优化

```yaml
environment:
  POSTGRES_SHARED_BUFFERS: 256MB   # 共享缓冲区
  POSTGRES_EFFECTIVE_CACHE_SIZE: 1GB
  POSTGRES_MAX_CONNECTIONS: 200
```

## 升级到集群架构

当业务增长需要高可用时，可以平滑升级到集群架构：

1. **Kafka**: 从单机 KRaft 升级到 3节点 KRaft 集群
2. **Redis**: 从单机升级到 Redis Cluster (6节点)
3. **PostgreSQL**: 使用主从复制或分片集群

参考文档:
- `02-kafka-deployment.md` - Kafka 集群部署
- `03-redis-deployment.md` - Redis 集群部署

## 附录

### A. 服务端口汇总

| 服务 | 端口 | 协议 | 说明 |
|------|------|------|------|
| PostgreSQL | 5432 | TCP | 数据库 |
| Redis | 6379 | TCP | 缓存 |
| Nacos HTTP | 8848 | HTTP | 服务注册 |
| Nacos gRPC | 30848 | gRPC | 服务注册 |
| Neo4j HTTP | 7474 | HTTP | 图数据库UI |
| Neo4j Bolt | 7687 | Bolt | 图数据库协议 |
| Kafka | 9092 | TCP | 消息队列 |
| Kafka JMX | 9999 | JMX | 监控 |
| Kafka UI | 9000 | HTTP | Kafka管理 |
| Prometheus | 9090 | HTTP | 监控数据 |
| Grafana | 3030 | HTTP | 监控可视化 |
| AlertManager | 9095 | HTTP | 告警管理 |
| MLflow | 5000 | HTTP | 实验追踪 |
| TensorFlow Serving | 8500/8501 | gRPC/HTTP | 模型服务 |
| MinIO | 9000/9001 | HTTP | 对象存储 |

### B. 目录结构

```
docker/
├── docker-compose.infra.yml          # 核心基础设施
├── docker-compose.kafka-single.yml   # Kafka单机(KRaft)
├── docker-compose.kafka.yml          # Kafka集群(3节点)
├── docker-compose.redis.yml          # Redis集群(6节点)
├── docker-compose.monitoring.yml     # 监控系统
├── docker-compose.ai.yml             # AI平台
├── docs/
│   ├── 01-docker-setup.md
│   ├── 02-kafka-deployment.md
│   ├── 03-redis-deployment.md
│   ├── 04-phase1-single-instances.md # 本文档
│   └── 05-ai-platform.md
├── config/
│   ├── prometheus/
│   ├── grafana/
│   └── alertmanager/
└── database/
    └── init/
```

### C. 参考链接

- [Kafka KRaft模式官方文档](https://kafka.apache.org/documentation/#kraft)
- [Redis持久化配置](https://redis.io/topics/persistence)
- [Prometheus配置指南](https://prometheus.io/docs/prometheus/latest/configuration/configuration/)
- [MLflow文档](https://mlflow.org/docs/latest/index.html)

---

**文档版本**: 1.0
**更新时间**: 2026-03-03
**维护者**: DevOps团队

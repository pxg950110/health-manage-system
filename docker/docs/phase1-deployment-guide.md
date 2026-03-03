# 单实例部署指南

## 概述

本部署方案包含以下组件的单实例配置：

| 组件 | 服务 | 访问地址 | 说明 |
|------|------|----------|------|
| **Kafka** | Kafka Broker | localhost:9092 | KRaft模式，无ZooKeeper |
| | Kafka UI | http://localhost:9002 | 管理界面 |
| **Redis** | Redis | localhost:6379 | 单机模式，RDB+AOF持久化 |
| | Redis Insight | http://localhost:8001 | 可视化管理 |
| **监控** | Prometheus | http://localhost:9090 | 指标采集 |
| | Grafana | http://localhost:3000 | 可视化面板 (admin/admin123) |
| | AlertManager | http://localhost:9093 | 告警管理 |
| **AI平台** | MLflow | http://localhost:5000 | 实验跟踪 |
| | TensorFlow Serving | http://localhost:8501 | 模型服务 |
| | Jupyter | http://localhost:8888 | 开发环境 (token: jupyter123) |
| | MinIO | http://localhost:9001 | 对象存储 (minioadmin/minioadmin123) |
| **链路追踪** | SkyWalking UI | http://localhost:8080 | 分布式追踪 |
| | Elasticsearch | http://localhost:9200 | 数据存储 |
| | Jaeger UI | http://localhost:16686 | 链路可视化 |

## 快速开始

### 前置要求

- Docker 20.10+
- Docker Compose 2.0+
- 至少 8GB 内存
- 至少 20GB 磁盘空间

### 一键部署

```bash
# Linux/Mac
cd docker/scripts
chmod +x deploy-all.sh
./deploy-all.sh

# Windows (PowerShell)
cd docker\scripts
.\deploy-all.bat
```

### 分步部署

```bash
# 1. 部署 Kafka
./deploy-all.sh kafka

# 2. 部署 Redis
./deploy-all.sh redis

# 3. 部署监控系统
./deploy-all.sh monitoring

# 4. 部署 AI 平台
./deploy-all.sh ai

# 5. 部署链路追踪
./deploy-all.sh tracing
```

### 查看状态

```bash
./deploy-all.sh status
```

### 停止服务

```bash
./deploy-all.sh stop
```

## 服务配置

### Kafka Topics

自动创建以下 Topics：

| Topic | 分区数 | 副本数 | 说明 |
|-------|--------|--------|------|
| health-data | 6 | 1 | 健康数据 |
| alert-events | 3 | 1 | 预警事件 |
| cdr-sync-events | 3 | 1 | CDR同步事件 |
| medication-reminders | 1 | 1 | 用药提醒 |
| follow-up-tasks | 1 | 1 | 随访任务 |

### Redis 持久化配置

- **RDB**: 900秒1次 / 300秒10次 / 60秒10000次
- **AOF**: 每秒同步 (everysec)
- **内存策略**: allkeys-lru
- **最大内存**: 512MB

### 监控告警规则

| 类别 | 告警 | 阈值 |
|------|------|------|
| 系统 | CPU使用率 | >80% Warning / >95% Critical |
| 系统 | 内存使用率 | >80% Warning / >95% Critical |
| 系统 | 磁盘使用率 | >80% Warning / >95% Critical |
| Redis | 内存使用率 | >80% |
| Redis | 连接使用率 | >80% |
| Kafka | 消费延迟 | >10000 |
| 应用 | 错误率 | >5% |
| 应用 | P95响应时间 | >1s |

## 故障排查

### Kafka 无法启动

```bash
# 查看日志
docker logs health_kafka_kraft

# 重新创建
docker compose -f docker-compose.kafka-kraft.yml down -v
docker compose -f docker-compose.kafka-kraft.yml up -d
```

### Redis 连接失败

```bash
# 测试连接
docker exec -it health_redis_single redis-cli -a health123 ping

# 查看日志
docker logs health_redis_single
```

### 监控数据未采集

```bash
# 检查 Prometheus 目标
curl http://localhost:9090/api/v1/targets

# 查看 Prometheus 日志
docker logs health_prometheus
```

### AI 平台服务异常

```bash
# 检查 PostgreSQL
docker exec -it health_postgres_mlflow pg_isready -U mlflow

# 检查 MinIO
curl http://localhost:9000/minio/health/live
```

## 清理

```bash
# 停止并删除容器
./deploy-all.sh stop

# 删除数据卷 (谨慎操作!)
cd docker
docker compose -f docker-compose.kafka-kraft.yml down -v
docker compose -f docker-compose.redis-single.yml down -v
docker compose -f docker-compose.monitoring.yml down -v
docker compose -f docker-compose.ai.yml down -v
docker compose -f docker-compose.skywalking.yml down -v
```

## 下一步

1. 根据实际需求调整配置文件
2. 配置告警通知渠道 (邮件/企业微信/钉钉)
3. 导入自定义 Grafana Dashboard
4. 部署应用服务并接入监控

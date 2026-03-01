# 基础设施部署指南

## 📋 目录结构

```
health-manager-system/
├── docker/
│   ├── docker-compose-infra.yml    # 基础设施Docker Compose配置
│   ├── prometheus.yml              # Prometheus配置
│   └── README.md                   # 本文档
│
└── tasks/
    ├── task-infra-001.json         # 基础设施任务定义
    ├── tasks-phase1.json           # Phase 1任务列表
    ├── task_monitor.py             # 任务监控脚本
    ├── SCHEDULE_CONFIG.md          # 定时配置说明
    └── monitor_status.json         # 监控状态(自动生成)
```

## 🚀 快速开始

### 1. 部署基础设施 (Docker方式)

```bash
# 进入docker目录
cd docker

# 启动所有基础设施服务
docker-compose -f docker-compose-infra.yml up -d

# 查看服务状态
docker-compose -f docker-compose-infra.yml ps

# 查看日志
docker-compose -f docker-compose-infra.yml logs -f
```

### 2. 访问服务

| 服务 | 地址 | 用户名/密码 |
|------|------|-------------|
| **Kafka UI** | http://localhost:9002 | - |
| **Redis Insight** | http://localhost:8001 | - |
| **Prometheus** | http://localhost:9090 | - |
| **Grafana** | http://localhost:3000 | admin/admin123 |
| **Kibana** | http://localhost:5601 | - |
| **MinIO Console** | http://localhost:9001 | admin/admin123 |
| **MLflow** | http://localhost:5000 | - |

### 3. 初始化Redis集群

```bash
# 进入任一Redis容器
docker exec -it redis-1 sh

# 创建集群
redis-cli --cluster create \
  redis-1:6379 redis-2:6379 redis-3:6379 \
  redis-4:6379 redis-5:6379 redis-6:6379 \
  --cluster-replicas 1

# 验证集群
redis-cli -c -h redis-1 -p 6379 cluster info
```

### 4. 创建Kafka Topic

```bash
# 进入Kafka容器
docker exec -it kafka-1 bash

# 创建Topic
kafka-topics --create \
  --bootstrap-server kafka-1:9092 \
  --topic health-data \
  --partitions 6 \
  --replication-factor 3

kafka-topics --create \
  --bootstrap-server kafka-1:9092 \
  --topic alert-events \
  --partitions 3 \
  --replication-factor 3

# 查看Topic列表
kafka-topics --list --bootstrap-server kafka-1:9092
```

## 📊 任务监控

### 启动任务监控

```bash
# 进入tasks目录
cd tasks

# 运行监控脚本
python task_monitor.py

# 或使用定时任务
# Linux/Mac: 配置cron
# Windows: 配置任务计划程序
```

### 配置定时任务

#### Linux/Mac (Cron)
```bash
# 编辑crontab
crontab -e

# 添加每小时执行
0 * * * * cd /path/to/tasks && python task_monitor.py
```

#### Windows (任务计划程序)
参见 `SCHEDULE_CONFIG.md` 文件

## 🔧 任务管理

### 任务文件结构

```json
{
  "taskId": "PHASE1-001",
  "taskName": "Kafka集群部署",
  "status": "pending",
  "subtasks": [
    {
      "id": "PHASE1-001-01",
      "name": "准备3台服务器",
      "status": "pending"
    }
  ]
}
```

### 更新任务状态

手动编辑JSON文件，或使用脚本:

```python
from task_monitor import TaskMonitor

monitor = TaskMonitor()
tasks = monitor.load_tasks('tasks-phase1.json')

# 更新任务状态
task = next(t for t in tasks['tasks'] if t['id'] == 'PHASE1-001')
task['status'] = 'in_progress'
task['progress'] = 50

monitor.save_tasks('tasks-phase1.json', tasks)
```

## 📈 监控指标

### 关键指标

- **Kafka**: 消息吞吐量、延迟、分区状态
- **Redis**: 内存使用、命中率、连接数
- **应用**: JVM内存、GC、HTTP请求
- **系统**: CPU、内存、磁盘、网络

### Grafana Dashboard

1. 访问 http://localhost:3000
2. 登录 (admin/admin123)
3. 导入Dashboard:
   - JVM Dashboard: ID 4701
   - Kafka Dashboard: ID 7589
   - Redis Dashboard: ID 11835

## 🛠️ 故障排查

### Kafka无法启动

```bash
# 检查日志
docker logs kafka-1

# 常见问题: ZooKeeper未就绪
# 解决: 等待ZooKeeper完全启动
docker logs zookeeper-1
```

### Redis集群初始化失败

```bash
# 检查节点状态
docker exec -it redis-1 redis-cli cluster nodes

# 重置集群
docker exec -it redis-1 redis-cli flushall
docker exec -it redis-1 redis-cli cluster reset
```

### Prometheus无法采集指标

```bash
# 检查目标状态
curl http://localhost:9090/api/v1/targets

# 检查网络连通性
docker network inspect health-network
```

## 🔐 安全配置

### 修改默认密码

1. **Grafana**:
```bash
docker exec -it grafana grafana-cli admin reset-admin-password new-password
```

2. **MinIO**:
```yaml
environment:
  MINIO_ROOT_USER: your-username
  MINIO_ROOT_PASSWORD: your-strong-password
```

3. **PostgreSQL**:
```yaml
environment:
  POSTGRES_PASSWORD: your-strong-password
```

## 📦 备份与恢复

### 备份

```bash
# 备份所有数据卷
docker run --rm -v $(pwd):/backup -v health-network:/data alpine tar czf /backup/backup.tar.gz /data

# 备份特定服务
docker exec postgres pg_dump -U postgres mlflow > mlflow_backup.sql
```

### 恢复

```bash
# 恢复数据卷
docker run --rm -v $(pwd):/backup -v health-network:/data alpine sh -c "cd /data && tar xzf /backup/backup.tar.gz --strip 1"

# 恢复数据库
cat mlflow_backup.sql | docker exec -i postgres psql -U postgres mlflow
```

## 🚦 健康检查

```bash
# 检查所有服务状态
docker-compose -f docker-compose-infra.yml ps

# 检查特定服务健康
curl http://localhost:9090/-/healthy  # Prometheus
curl http://localhost:3000/api/health  # Grafana
curl http://localhost:9200/_cluster/health  # Elasticsearch
```

## 📚 相关文档

- [任务监控配置](SCHEDULE_CONFIG.md)
- [Prometheus配置](../docker/prometheus.yml)
- [Docker Compose配置](../docker/docker-compose-infra.yml)

## 💡 最佳实践

1. **资源限制**: 为容器设置资源限制
```yaml
deploy:
  resources:
    limits:
      cpus: '2'
      memory: 4G
```

2. **日志管理**: 配置日志轮转
```yaml
logging:
  driver: "json-file"
  options:
    max-size: "10m"
    max-file: "3"
```

3. **网络隔离**: 使用不同的网络
```yaml
networks:
  frontend:
  backend:
```

4. **数据持久化**: 使用命名卷
```yaml
volumes:
  - data-volume:/var/lib/data
```

---

**祝部署顺利！** 🎉

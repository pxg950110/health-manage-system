# Redis集群部署文档

## 概述

本文档描述健康管理系统的Redis集群Docker部署步骤。

## 架构说明

```
┌──────────────────────────────────────────────────────────────┐
│                     Redis Cluster (6节点)                     │
├──────────────────────────────────────────────────────────────┤
│                                                                │
│  Master Nodes (3主)              Slave Nodes (3从)             │
│  ┌──────────┐    ┌──────────┐    ┌──────────┐                │
│  │ Redis-1  │────┤ Redis-2  │────┤ Redis-3  │                │
│  │ :6379    │    │ :6380    │    │ :6381    │                │
│  └────┬─────┘    └────┬─────┘    └────┬─────┘                │
│       │              │              │                         │
│       └──────────────┴──────────────┴────────┐                │
│                     │                     │                     │
│              ┌──────┴──────┐       ┌──────┴──────┐              │
│              │  Redis-4   │       │  Redis-5   │              │
│              │  :6382     │       │  :6383     │              │
│              └─────────────┘       └──────┬──────┘              │
│                                          │                     │
│                                   ┌──────┴──────┐              │
│                                   │  Redis-6   │              │
│                                   │  :6384     │              │
│                                   └─────────────┘              │
│                                                                │
│  ┌────────────────────────────────────────────────────────┐  │
│  │           Redis Insight (Port: 8001)                   │  │
│  └────────────────────────────────────────────────────────┘  │
│                                                                │
└──────────────────────────────────────────────────────────────┘
```

## 组件说明

| 组件 | 数量 | 端口 | 说明 |
|------|------|------|------|
| Redis Master | 3 | 6379-6381 | 主节点 |
| Redis Slave | 3 | 6382-6384 | 从节点 |
| Redis Insight | 1 | 8001 | 可视化管理工具 |

## 部署步骤

### 1. 启动Redis集群

```bash
cd docker
docker compose -f docker-compose-redis.yml up -d
```

### 2. 初始化集群

```bash
# 赋予执行权限
chmod +x scripts/init-redis-cluster.sh

# 执行初始化脚本
./scripts/init-redis-cluster.sh
```

或手动初始化:

```bash
# 创建集群 (3主3从)
docker exec -it redis-1 redis-cli -a health123 --cluster create \
  redis-1:6379 \
  redis-2:6379 \
  redis-3:6379 \
  redis-4:6379 \
  redis-5:6379 \
  redis-6:6379 \
  --cluster-replicas 1 \
  --cluster-yes
```

### 3. 验证集群

```bash
# 查看集群节点
docker exec -it redis-1 redis-cli -a health123 cluster nodes

# 查看集群信息
docker exec -it redis-1 redis-cli -a health123 cluster info

# 检查集群状态
docker exec -it redis-1 redis-cli -a health123 cluster check

# 测试数据写入
docker exec -it redis-1 redis-cli -a health123 set test_key "hello"
```

### 4. 访问Redis Insight

打开浏览器访问: http://localhost:8001

添加Redis数据库:
- 地址: redis-1 (或 localhost)
- 端口: 6379
- 密码: health123

## 配置说明

### Redis配置

| 参数 | 值 | 说明 |
|------|-----|------|
| port | 6379 | 服务端口 |
| cluster-enabled | yes | 启用集群模式 |
| cluster-node-timeout | 5000 | 节点超时时间(ms) |
| appendonly | yes | 启用AOF持久化 |
| appendfsync | everysec | 每秒同步一次 |
| requirepass | health123 | 访问密码 |
| maxmemory | 256MB | 最大内存限制 |

### 槽位分布

集群使用16384个哈希槽，分布如下:

| 节点 | 槽位范围 | 角色 |
|------|----------|------|
| redis-1 | 0-5460 | Master |
| redis-2 | 5461-10922 | Master |
| redis-3 | 10923-16383 | Master |
| redis-4 | (redis-1的从节点) | Slave |
| redis-5 | (redis-2的从节点) | Slave |
| redis-6 | (redis-3的从节点) | Slave |

## 常用命令

### 连接集群

```bash
# 连接到任意节点
docker exec -it redis-1 redis-cli -a health123 -c

# 查看集群状态
docker exec -it redis-1 redis-cli -a health123 cluster info

# 查看节点列表
docker exec -it redis-1 redis-cli -a health123 cluster nodes
```

### 数据操作

```bash
# 写入数据
docker exec -it redis-1 redis-cli -a health123 set key1 value1

# 读取数据
docker exec -it redis-1 redis-cli -a health123 get key1

# 查看所有key
docker exec -it redis-1 redis-cli -a health123 keys '*'
```

### 集群管理

```bash
# 手动故障转移
docker exec -it redis-1 redis-cli -a health123 cluster failover

# 添加节点
docker exec -it redis-1 redis-cli -a health123 cluster meet <new-node-ip> 6379

# 修复集群
docker exec -it redis-1 redis-cli -a health123 cluster fix <slots>
```

## 运维命令

### 启动/停止

```bash
# 启动
docker compose -f docker-compose-redis.yml start

# 停止
docker compose -f docker-compose-redis.yml stop

# 重启
docker compose -f docker-compose-redis.yml restart

# 删除 (保留数据)
docker compose -f docker-compose-redis.yml down

# 删除 (删除数据)
docker compose -f docker-compose-redis.yml down -v
```

### 备份与恢复

```bash
# 备份数据
docker exec redis-1 redis-cli -a health123 BGSAVE

# 查看备份文件
docker exec redis-1 ls -la /data/

# 复制备份文件
docker cp redis-1:/data/dump.rdb ./backup/
```

## 故障排除

### 集群无法创建

```bash
# 检查网络连接
docker exec -it redis-1 ping redis-2

# 检查节点状态
docker exec -it redis-1 redis-cli -a health123 ping
```

### 数据无法写入

```bash
# 检查槽位分配
docker exec -it redis-1 redis-cli -a health123 cluster slots

# 检查集群状态
docker exec -it redis-1 redis-cli -a health123 cluster info
```

## 高可用性

Redis集群提供以下高可用特性:

1. **自动故障转移**: 当主节点故障时，从节点自动升级为主节点
2. **数据分片**: 数据自动分布到多个节点
3. **主从复制**: 每个主节点都有对应的从节点
4. **槽位迁移**: 支持在线重新分片

## 下一步

完成Redis集群部署后，继续执行:
1. 监控系统部署 (INFRA-001-04)
2. ELK日志系统部署 (INFRA-001-05)
3. AI平台部署 (INFRA-001-06)

# Kafka集群部署文档

## 概述

本文档描述健康管理系统的Kafka集群Docker部署步骤。

## 架构说明

```
┌─────────────────────────────────────────────────────────────┐
│                      Kafka Cluster                           │
├─────────────────────────────────────────────────────────────┤
│                                                               │
│  ┌──────────────┐    ┌──────────────┐    ┌──────────────┐   │
│  │ ZooKeeper-1  │    │ ZooKeeper-2  │    │ ZooKeeper-3  │   │
│  │  Port: 2181  │    │  Port: 2182  │    │  Port: 2183  │   │
│  └──────────────┘    └──────────────┘    └──────────────┘   │
│         │                   │                   │           │
│         └───────────────────┴───────────────────┘           │
│                             │                               │
│  ┌──────────────┐    ┌──────────────┐    ┌──────────────┐   │
│  │   Kafka-1    │    │   Kafka-2    │    │   Kafka-3    │   │
│  │  Port: 9092  │    │  Port: 9093  │    │  Port: 9094  │   │
│  │  Broker: 1   │    │  Broker: 2   │    │  Broker: 3   │   │
│  └──────────────┘    └──────────────┘    └──────────────┘   │
│                                                               │
│  ┌──────────────────────────────────────────────────────┐  │
│  │              Kafka UI (Port: 9000)                    │  │
│  └──────────────────────────────────────────────────────┘  │
│                                                               │
└─────────────────────────────────────────────────────────────┘
```

## 组件说明

| 组件 | 数量 | 端口 | 说明 |
|------|------|------|------|
| ZooKeeper | 3 | 2181-2183 | 分布式协调服务 |
| Kafka Broker | 3 | 9092-9094 | 消息队列代理 |
| Kafka UI | 1 | 9000 | Kafka管理界面 |

## 部署步骤

### 1. 启动Kafka集群

```bash
cd docker
docker compose -f docker-compose-kafka.yml up -d
```

### 2. 查看集群状态

```bash
# 查看所有容器
docker compose -f docker-compose-kafka.yml ps

# 查看Kafka日志
docker compose -f docker-compose-kafka.yml logs kafka-1

# 查看ZooKeeper日志
docker compose -f docker-compose-kafka.yml logs zookeeper-1
```

### 3. 验证集群

#### 3.1 检查ZooKeeper

```bash
# 进入容器
docker exec -it zookeeper-1 bash

# 检查ZooKeeper状态
echo stat | nc localhost 2181
```

#### 3.2 检查Kafka

```bash
# 列出所有主题
docker exec -it kafka-1 kafka-topics --bootstrap-server localhost:9092 --list

# 创建测试主题
docker exec -it kafka-1 kafka-topics --bootstrap-server localhost:9092 --create --topic test-topic --partitions 3 --replication-factor 3

# 查看主题详情
docker exec -it kafka-1 kafka-topics --bootstrap-server localhost:9092 --describe --topic test-topic
```

#### 3.3 访问Kafka UI

打开浏览器访问: http://localhost:9000

## 配置说明

### Kafka Broker配置

| 参数 | 值 | 说明 |
|------|-----|------|
| broker.id | 1,2,3 | Broker唯一标识 |
| offsets.topic.replication.factor | 3 | 偏移量主题副本数 |
| default.replication.factor | 3 | 默认副本因子 |
| num.partitions | 6 | 默认分区数 |
| log.retention.hours | 168 | 日志保留时间(7天) |

### 主题创建

```bash
# 健康数据主题
docker exec -it kafka-1 kafka-topics --bootstrap-server localhost:9092 --create --topic health-data --partitions 6 --replication-factor 3

# 预警主题
docker exec -it kafka-1 kafka-topics --bootstrap-server localhost:9092 --create --topic health-alert --partitions 3 --replication-factor 3

# 通知主题
docker exec -it kafka-1 kafka-topics --bootstrap-server localhost:9092 --create --topic health-notification --partitions 3 --replication-factor 3
```

## 运维命令

### 启动/停止

```bash
# 启动
docker compose -f docker-compose-kafka.yml start

# 停止
docker compose -f docker-compose-kafka.yml stop

# 重启
docker compose -f docker-compose-kafka.yml restart

# 删除
docker compose -f docker-compose-kafka.yml down -v
```

### 消息测试

```bash
# 生产者
docker exec -it kafka-1 kafka-console-producer --bootstrap-server localhost:9092 --topic test-topic

# 消费者
docker exec -it kafka-1 kafka-console-consumer --bootstrap-server localhost:9092 --topic test-topic --from-beginning
```

## 监控指标

### JMX端口

每个Kafka Broker暴露JMX端口9999，可用于监控:

```bash
# 获取Kafka指标
docker exec -it kafka-1 kafka-broker-api-versions --bootstrap-server localhost:9092
```

### 关键指标

- 消息吞吐量
- 消费延迟
- Broker健康状态
- 主题分区分布

## 故障排除

### ZooKeeper连接失败

```bash
# 检查ZooKeeper日志
docker logs zookeeper-1 --tail 100

# 检查网络连接
docker exec -it zookeeper-1 ping kafka-1
```

### Kafka无法启动

```bash
# 检查Kafka日志
docker logs kafka-1 --tail 100

# 检查数据目录权限
docker exec -it kafka-1 ls -la /var/lib/kafka/data
```

## 下一步

完成Kafka集群部署后，继续执行:
1. Redis集群部署 (INFRA-001-03)
2. 监控系统部署 (INFRA-001-04)

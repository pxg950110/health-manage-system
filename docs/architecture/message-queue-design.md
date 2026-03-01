# 消息队列架构设计文档

## 1. Kafka集群架构

### 1.1 集群拓扑

```
┌─────────────────────────────────────────────────────────────────┐
│                        Kafka Cluster                             │
│                                                                  │
│  ┌────────────┐  ┌────────────┐  ┌────────────┐                │
│  │  Broker 1  │  │  Broker 2  │  │  Broker 3  │                │
│  │ Port: 9092 │  │ Port: 9093 │  │ Port: 9094 │                │
│  └────────────┘  └────────────┘  └────────────┘                │
│                                                                  │
│  ┌────────────────────────────────────────────────────────┐    │
│  │                  ZooKeeper Cluster                      │    │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐               │    │
│  │  │   ZK-1   │  │   ZK-2   │  │   ZK-3   │               │    │
│  │  │ Port:2181│  │ Port:2182│  │ Port:2183│               │    │
│  │  └──────────┘  └──────────┘  └──────────┘               │    │
│  └────────────────────────────────────────────────────────┘    │
│                                                                  │
│  ┌────────────────────────────────────────────────────────┐    │
│  │                     Kafka UI                            │    │
│  │                   Port: 9000                            │    │
│  └────────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────────┘
```

### 1.2 Topic规划

| Topic | 分区数 | 副本数 | 保留时间 | 说明 |
|-------|--------|--------|----------|------|
| health-data | 6 | 3 | 30天 | 健康数据事件 |
| alert-events | 3 | 3 | 7天 | 预警事件 |
| user-events | 3 | 3 | 7天 | 用户行为事件 |
| gamification-events | 3 | 3 | 7天 | 激励事件 |
| notification-events | 3 | 3 | 3天 | 通知事件 |
| analysis-events | 3 | 2 | 1天 | 分析事件 |

### 1.3 Topic配置

```bash
# 健康数据Topic (高吞吐)
kafka-topics.sh --create \
  --bootstrap-server localhost:9092 \
  --topic health-data \
  --partitions 6 \
  --replication-factor 3 \
  --config retention.ms=2592000000 \
  --config max.message.bytes=1048576 \
  --config compression.type=snappy

# 预警事件Topic
kafka-topics.sh --create \
  --bootstrap-server localhost:9092 \
  --topic alert-events \
  --partitions 3 \
  --replication-factor 3 \
  --config retention.ms=604800000

# 用户事件Topic
kafka-topics.sh --create \
  --bootstrap-server localhost:9092 \
  --topic user-events \
  --partitions 3 \
  --replication-factor 3 \
  --config retention.ms=604800000
```

## 2. 消息格式规范

### 2.1 通用消息结构

```json
{
  "eventId": "550e8400-e29b-41d4-a716-446655440000",
  "eventType": "HealthDataCreated",
  "eventVersion": "1.0",
  "timestamp": 1704096000000,
  "source": "data-service",
  "correlationId": "req-123456",
  "data": { },
  "metadata": {
    "userId": 12345,
    "patientId": 101,
    "traceId": "trace-abc123"
  }
}
```

### 2.2 健康数据消息 (health-data)

```json
{
  "eventId": "550e8400-e29b-41d4-a716-446655440000",
  "eventType": "HealthDataCreated",
  "eventVersion": "1.0",
  "timestamp": 1704096000000,
  "source": "data-service",
  "data": {
    "dataId": "HD20240101100000",
    "patientId": 101,
    "dataType": "BLOOD_PRESSURE",
    "deviceInfo": {
      "deviceId": "DEVICE001",
      "deviceName": "欧姆龙HEM-7124"
    },
    "sourceType": "device",
    "measureTime": "2024-01-01T10:30:00Z",
    "values": {
      "systolic": 120,
      "diastolic": 80,
      "pulse": 72
    }
  },
  "metadata": {
    "userId": 12345,
    "patientId": 101,
    "traceId": "trace-abc123"
  }
}
```

### 2.3 预警事件消息 (alert-events)

```json
{
  "eventId": "660e8400-e29b-41d4-a716-446655440001",
  "eventType": "AlertTriggered",
  "eventVersion": "1.0",
  "timestamp": 1704096600000,
  "source": "alert-service",
  "data": {
    "alertId": 1001,
    "patientId": 101,
    "ruleId": 1,
    "ruleName": "收缩压偏高预警",
    "alertLevel": "warning",
    "alertMessage": "收缩压持续偏高(145mmHg)，超过5分钟",
    "alertData": {
      "systolic": 145,
      "diastolic": 85,
      "duration": 300
    }
  },
  "metadata": {
    "patientId": 101,
    "traceId": "trace-def456"
  }
}
```

### 2.4 用户事件消息 (user-events)

```json
{
  "eventId": "770e8400-e29b-41d4-a716-446655440002",
  "eventType": "UserRegistered",
  "eventVersion": "1.0",
  "timestamp": 1704096000000,
  "source": "auth-service",
  "data": {
    "userId": 12345,
    "username": "zhangsan",
    "email": "zhangsan@example.com",
    "registeredAt": "2024-01-01T10:00:00Z"
  },
  "metadata": {
    "traceId": "trace-ghi789"
  }
}
```

### 2.5 激励事件消息 (gamification-events)

```json
{
  "eventId": "880e8400-e29b-41d4-a716-446655440003",
  "eventType": "PointsEarned",
  "eventVersion": "1.0",
  "timestamp": 1704096600000,
  "source": "gamification-service",
  "data": {
    "userId": 12345,
    "changeType": "earn",
    "points": 50,
    "balanceAfter": 15000,
    "sourceType": "daily_sign_in",
    "description": "每日签到奖励"
  },
  "metadata": {
    "traceId": "trace-jkl012"
  }
}
```

## 3. 消费者组设计

### 3.1 消费者组规划

| 消费者组 | 订阅Topic | 消费者数量 | 说明 |
|----------|-----------|------------|------|
| alert-processor-group | health-data | 3 | 预警处理 |
| analysis-processor-group | health-data | 3 | 数据分析 |
| notification-group | alert-events | 2 | 通知发送 |
| gamification-group | user-events, health-data | 2 | 激励处理 |
| reporting-group | health-data | 1 | 报表生成 |
| audit-group | * | 1 | 审计日志 |

### 3.2 消费者配置

```yaml
# application.yml
spring:
  kafka:
    consumer:
      group-id: alert-processor-group
      auto-offset-reset: earliest
      enable-auto-commit: false
      max-poll-records: 100
      key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
      value-deserializer: org.springframework.kafka.support.serializer.JsonDeserializer
      properties:
        spring.json.trusted.packages: "*"
        session.timeout.ms: 30000
        heartbeat.interval.ms: 10000
        max.poll.interval.ms: 300000
    listener:
      ack-mode: manual_immediate
      concurrency: 3
```

### 3.3 消费者幂等性

```java
@Component
public class AlertEventHandler {

    @KafkaListener(
        topics = "health-data",
        groupId = "alert-processor-group",
        concurrency = "3"
    )
    public void handleHealthData(
            ConsumerRecord<String, HealthDataEvent> record,
            Acknowledgment acknowledgment) {

        String eventId = record.value().getEventId();

        // 幂等性检查
        if (eventCache.hasProcessed(eventId)) {
            acknowledgment.acknowledge();
            return;
        }

        try {
            // 处理消息
            processHealthData(record.value());

            // 标记已处理
            eventCache.markProcessed(eventId);

            // 手动确认
            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("处理健康数据失败: eventId={}", eventId, e);
            // 不确认，触发重新消费
        }
    }
}
```

## 4. 分区策略

### 4.1 分区键选择

```
分区键 = {业务主键}

- health-data: patientId
- alert-events: patientId
- user-events: userId
- gamification-events: userId
```

### 4.2 分区器配置

```java
@Component
public class PatientIdPartitioner implements Partitioner {

    @Override
    public int partition(String topic, Object key, byte[] keyBytes,
                       Object value, byte[] valueBytes, Cluster cluster) {
        if (key instanceof Long) {
            Long patientId = (Long) key;
            int partitionCount = cluster.partitionCountForTopic(topic);
            return (int) (patientId % partitionCount);
        }
        return 0;
    }
}
```

### 4.3 消息顺序保证

```
同一患者ID的消息始终路由到同一分区，保证顺序性：

patientId=101 → partition 0
patientId=102 → partition 1
patientId=103 → partition 2
...
```

## 5. 消费模式

### 5.1 发布-订阅模式

```
┌─────────────┐                    ┌───────────────┐
│Data Service │ ──health-data──→  │   Kafka       │
└─────────────┘                    │               │
                                   │    Topic      │
┌─────────────┐                    │               │
 │Alert Svc   │ ←health-data───┤               │
 └─────────────┘                    └───────────────┘
┌─────────────┐
│Analysis Svc│ ←health-data───┤
└─────────────┘
```

### 5.2 事件溯源模式

```java
// 事件存储
public interface EventStore {
    void append(String streamId, List<Event> events);
    List<Event> read(String streamId);
}

// 事件重放
public class EventReplayer {
    public void replay(String streamId, long fromVersion) {
        List<Event> events = eventStore.read(streamId);
        events.stream()
            .filter(e -> e.getVersion() > fromVersion)
            .forEach(this::applyEvent);
    }
}
```

### 5.3 CQRS模式

```
写端: Command → Event → Kafka
读端: Kafka → Projection → Read Model
```

## 6. 死信队列处理

### 6.1 死信Topic配置

```bash
# 死信Topic
kafka-topics.sh --create \
  --bootstrap-server localhost:9092 \
  --topic health-data-dlt \
  --partitions 3 \
  --replication-factor 3
```

### 6.2 死信处理

```java
@Component
public class DeadLetterHandler {

    @KafkaListener(topics = "health-data-dlt", groupId = "dlt-handler")
    public void handleDeadLetter(ConsumerRecord<String, String> record) {

        // 记录失败消息
        log.error("死信消息: topic={}, partition={}, offset={}, value={}",
            record.topic(), record.partition(), record.offset(), record.value());

        // 保存到数据库供人工处理
        deadLetterRepository.save(DeadLetterMessage.builder()
            .topic(record.topic())
            .key(record.key())
            .value(record.value())
            .timestamp(Instant.now())
            .build());
    }
}
```

## 7. 监控指标

### 7.1 关键指标

| 指标 | 说明 | 告警阈值 |
|------|------|----------|
| 消息堆积量 | Lag | > 10000 |
| 消费延迟 | Consumer Lag | > 60s |
| 消费TPS | Messages/sec | 监控趋势 |
| 生产TPS | Messages/sec | 监控趋势 |
| 请求错误率 | Error Rate | > 1% |
| 消费失败率 | Failed Rate | > 0.1% |

### 7.2 Prometheus配置

```yaml
# prometheus.yml
scrape_configs:
  - job_name: 'kafka'
    static_configs:
      - targets: ['kafka-exporter:9308']

  - job_name: 'kafka-consumer'
    static_configs:
      - targets: ['kafka-consumer-exporter:9309']
```

### 7.3 Grafana监控面板

```json
{
  "dashboard": {
    "title": "Kafka监控",
    "panels": [
      {
        "title": "消息积压趋势",
        "targets": [
          "kafka_consumer_lag{topic=\"health-data\"}"
        ]
      },
      {
        "title": "消费TPS",
        "targets": [
          "rate(kafka_consumer_records_consumed_total[1m])"
        ]
      },
      {
        "title": "生产TPS",
        "targets": [
          "rate(kafka_producer_record_send_total[1m])"
        ]
      }
    ]
  }
}
```

## 8. 故障处理

### 8.1 Broker故障

```
策略:
1. 副本自动切换 (ISR)
2. Leader重新选举
3. 最小ISR配置: min.insync.replicas=2

生产者配置:
acks=all
retries=3
max.in.flight.requests.per.connection=1
```

### 8.2 消费者故障

```
策略:
1. 自动重平衡
2. 会话超时检测
3. 心跳机制

配置:
session.timeout.ms=30000
heartbeat.interval.ms=10000
max.poll.interval.ms=300000
```

### 8.3 网络分区

```
策略:
1. 最小同步副本数
2. unclean.leader.election.enable=false
3. 禁用离线分区Leader选举
```

## 9. 性能调优

### 9.1 生产者优化

```yaml
spring:
  kafka:
    producer:
      # 批量发送
      batch-size: 16384
      linger-ms: 10
      # 压缩
      compression-type: snappy
      # 缓冲区
      buffer-memory: 33554432
      # 重试
      retries: 3
      acks: all
```

### 9.2 消费者优化

```yaml
spring:
  kafka:
    consumer:
      # 批量拉取
      max-poll-records: 500
      # 预拉取
      fetch-min-bytes: 1024
      fetch-max-wait-ms: 500
```

### 9.3 Broker优化

```properties
# server.properties
num.network.threads=8
num.io.threads=16
socket.send.buffer.bytes=102400
socket.receive.buffer.bytes=102400
socket.request.max.bytes=104857600
log.flush.interval.messages=10000
log.flush.interval.ms=1000
```

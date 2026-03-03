# CDR系统集成部署指南

## 目录

- [环境要求](#环境要求)
- [配置说明](#配置说明)
- [部署步骤](#部署步骤)
- [验证测试](#验证测试)
- [常见问题](#常见问题)

---

## 环境要求

### 硬件要求

- CPU: 4核及以上
- 内存: 8GB及以上
- 磁盘: 100GB及以上

### 软件要求

- JDK: 17+
- PostgreSQL: 14+
- Kafka: 3.x
- Redis: 6+

---

## 配置说明

### application.yml配置

```yaml
cdr:
  sync:
    enabled: true
    base-url: http://cdr-hospital:8080/cdr
    auth-type: API_KEY
    api-key:
      header-name: X-API-Key
      key-value: ${CDR_API_KEY}
    connect-timeout: 10
    read-timeout: 30
    batch:
      page-size: 100
      max-records-per-sync: 10000

spring:
  kafka:
    bootstrap-servers: kafka1:9092,kafka2:9092,kafka3:9092
    consumer:
      group-id: health-cdr-consumer
      enable-auto-commit: false
      auto-offset-reset: earliest

quartz:
  enabled: true

quality:
  alert:
    enabled: true
    threshold: 85.0
```

### 环境变量

```bash
export CDR_API_KEY=your-api-key
export DB_PASSWORD=your-db-password
export KAFKA_PASSWORD=your-kafka-password
```

---

## 部署步骤

### 1. 数据库初始化

```bash
# 执行Quartz表创建脚本
psql -h localhost -U postgres -d health_db -f quartz_tables.sql

# 执行业务表创建脚本
psql -h localhost -U postgres -d health_db -f schema.sql
```

### 2. Kafka主题创建

```bash
# 创建CDR变更主题
kafka-topics.sh --create --topic cdr.diagnosis --partitions 3 --replication-factor 2
kafka-topics.sh --create --topic cdr.lab_report --partitions 3 --replication-factor 2
kafka-topics.sh --create --topic cdr.prescription --partitions 3 --replication-factor 2

# 创建死信队列主题
kafka-topics.sh --create --topic cdr.dlq --partitions 3 --replication-factor 2
```

### 3. 应用部署

```bash
# 构建应用
mvn clean package -DskipTests

# 启动应用
java -jar health-data-service.jar \
  --spring.profiles.active=prod \
  --server.port=8080
```

### 4. Docker部署

```bash
# 构建镜像
docker build -t health-data-service:latest .

# 运行容器
docker run -d \
  --name health-data-service \
  -p 8080:8080 \
  -e CDR_API_KEY=xxx \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://db:5432/health \
  health-data-service:latest
```

---

## 验证测试

### 1. 健康检查

```bash
curl http://localhost:8080/actuator/health
```

### 2. 手动触发同步

```bash
curl -X POST http://localhost:8080/api/cdr/schedule/trigger/incremental
```

### 3. 查看同步日志

```bash
curl http://localhost:8080/api/cdr/schedule/logs?limit=10
```

### 4. 质量检查

```bash
curl -X POST http://localhost:8080/api/cdr/quality/check
```

---

## 常见问题

### Q1: Kafka连接失败

检查Kafka地址和端口是否正确配置。

### Q2: 同步任务未执行

检查Quartz是否启用，查看日志中的调度器初始化信息。

### Q3: 数据质量分数过低

查看具体指标，检查数据源质量问题。

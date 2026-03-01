# 健康预警服务 (Health Alert Service)

## 服务概述

健康预警服务是健康管理系统的核心组件之一，负责监听健康数据、执行预警规则、生成预警通知，并通过WebSocket实时推送给医护人员和患者。

## 功能特性

### 1. 预警管理
- 创建、更新、查询预警
- 预警状态管理（待处理、处理中、已解决、已忽略）
- 批量处理预警
- 预警统计分析

### 2. 预警规则引擎
- 支持多种预警类型：
  - 血压预警（高血压/低血压）
  - 血糖预警（高血糖/低血糖）
  - 心率预警（过快/过慢）
  - 用药依从性预警
- 规则优先级管理
- 规则冷却时间机制
- 动态规则配置

### 3. 消息集成
- Kafka消息消费（health-data topic）
- Kafka消息生产（alert-events topic）
- WebSocket实时推送

### 4. 数据持久化
- PostgreSQL存储预警数据
- Redis缓存热点数据
- JPA规范数据访问

## 技术架构

```
┌─────────────────────────────────────────────────────────────┐
│                     Health Alert Service                      │
├─────────────────────────────────────────────────────────────┤
│  Controller Layer                                            │
│  ├── AlertController        (预警管理API)                     │
│  ├── AlertRuleController    (规则管理API)                     │
│  └── AlertHandlingController (处理记录API)                    │
├─────────────────────────────────────────────────────────────┤
│  Service Layer                                               │
│  ├── AlertService           (预警业务逻辑)                    │
│  ├── AlertRuleService       (规则业务逻辑)                    │
│  └── AlertHandlingService   (处理业务逻辑)                    │
├─────────────────────────────────────────────────────────────┤
│  Rule Engine                                                 │
│  ├── RuleEngine             (规则引擎)                        │
│  ├── BloodPressureRule      (血压规则)                        │
│  ├── BloodGlucoseRule       (血糖规则)                        │
│  ├── HeartRateRule          (心率规则)                        │
│  └── MedicationComplianceRule (依从性规则)                    │
├─────────────────────────────────────────────────────────────┤
│  Integration Layer                                            │
│  ├── HealthDataConsumer     (Kafka消费者)                    │
│  ├── AlertProcessor         (预警处理器)                      │
│  ├── AlertProducer          (Kafka生产者)                    │
│  └── MessagePusher          (WebSocket推送)                  │
├─────────────────────────────────────────────────────────────┤
│  Repository Layer                                            │
│  ├── AlertRepository        (预警数据访问)                    │
│  ├── AlertRuleRepository    (规则数据访问)                    │
│  └── AlertHandlingRepository (处理记录访问)                  │
└─────────────────────────────────────────────────────────────┘
```

## API接口

### 预警管理 API

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/alerts | 创建预警 |
| PUT | /api/alerts/{id} | 更新预警 |
| GET | /api/alerts/{id} | 获取预警详情 |
| POST | /api/alerts/query | 分页查询预警 |
| GET | /api/alerts/patient/{patientId} | 获取患者预警 |
| PUT | /api/alerts/{id}/status | 更新预警状态 |
| GET | /api/alerts/statistics | 获取预警统计 |

### 规则管理 API

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/rules | 创建规则 |
| PUT | /api/rules/{id} | 更新规则 |
| GET | /api/rules/{id} | 获取规则详情 |
| GET | /api/rules | 查询规则列表 |
| GET | /api/rules/active | 获取启用规则 |
| DELETE | /api/rules/{id} | 删除规则 |
| PUT | /api/rules/{id}/toggle | 切换规则状态 |

## Kafka消息格式

### 健康数据消息 (health-data topic)

```json
{
  "id": 1,
  "patientId": 1001,
  "dataType": "BLOOD_PRESSURE",
  "data": {
    "systolic": 145,
    "diastolic": 95,
    "measureTime": "2024-03-01T10:30:00"
  },
  "recordedAt": "2024-03-01T10:30:00",
  "deviceId": 100,
  "source": "iot_device"
}
```

### 预警事件消息 (alert-events topic)

```json
{
  "eventType": "alert_triggered",
  "patientId": 1001,
  "alertType": "BLOOD_PRESSURE",
  "ruleId": 1,
  "ruleName": "高血压预警",
  "severity": "HIGH",
  "timestamp": 1709289000000
}
```

## WebSocket连接

### 连接地址

```
ws://localhost:8086/ws/alerts?patientId={patientId}
```

### 消息格式

```json
{
  "type": "new_alert",
  "patientId": 1001,
  "alertId": 123,
  "title": "血压异常预警",
  "severity": "HIGH",
  "timestamp": 1709289000000
}
```

## 部署说明

### 环境要求

- JDK 17+
- PostgreSQL 14+
- Redis 6+
- Kafka 3.x

### 配置说明

主要配置位于 `application.yml`：

```yaml
server:
  port: 8086  # 服务端口

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/postgres
    username: postgres
    password: 123456

  kafka:
    bootstrap-servers: localhost:9092

alert:
  rules:
    blood-pressure:
      systolic-high: 140
      diastolic-high: 90
```

### 启动服务

```bash
cd health-parent
mvn clean install
cd health-alert-service
mvn spring-boot:run
```

### 访问Swagger文档

```
http://localhost:8086/swagger-ui.html
```

## 数据库表结构

### alerts - 预警表

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| patient_id | bigint | 患者ID |
| alert_type | varchar(50) | 预警类型 |
| severity | varchar(20) | 严重程度 |
| status | varchar(20) | 状态 |
| title | varchar(200) | 标题 |
| health_data | jsonb | 健康数据 |
| created_at | timestamp | 创建时间 |

### alert_rules - 预警规则表

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| name | varchar(200) | 规则名称 |
| rule_code | varchar(100) | 规则代码 |
| rule_type | varchar(50) | 规则类型 |
| conditions | jsonb | 规则条件 |
| is_active | boolean | 是否启用 |
| priority | integer | 优先级 |

### alert_handlings - 预警处理记录表

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| alert_id | bigint | 预警ID |
| handled_by | bigint | 处理人ID |
| handling_type | varchar(50) | 处理类型 |
| handling_content | text | 处理内容 |
| handling_time | timestamp | 处理时间 |

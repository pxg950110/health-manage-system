# 微服务架构设计文档

## 1. 概述

本文档定义健康管理系统的微服务架构设计，包括服务边界、通信方式、数据流转和交互模式。

## 2. 服务架构图

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                              API Gateway                                     │
│                         (Spring Cloud Gateway)                              │
│                         Port: 8080 / Health: 8080                           │
└─────────────────────────────────────────────────────────────────────────────┘
                                        │
                    ┌──────────────────┼──────────────────┐
                    │                  │                  │
                    ▼                  ▼                  ▼
        ┌───────────────┐  ┌───────────────┐  ┌───────────────┐
        │  Auth Service │  │  User Service │  │  Data Service │
        │   Port: 8081  │  │   Port: 8082  │  │   Port: 8083  │
        └───────────────┘  └───────────────┘  └───────────────┘
                    │                  │                  │
                    └──────────────────┼──────────────────┘
                                       │
                    ┌──────────────────┼──────────────────┐
                    ▼                  ▼                  ▼
        ┌───────────────┐  ┌───────────────┐  ┌───────────────┐
        │ Alert Service │  │  Analysis Svc │  │ Knowledge Svc  │
        │   Port: 8084  │  │   Port: 8085  │  │   Port: 8086  │
        └───────────────┘  └───────────────┘  └───────────────┘
                    │                  │                  │
                    ▼                  ▼                  ▼
        ┌───────────────┐  ┌───────────────┐  ┌───────────────┐
        │  Gamification │  │    ML Service │  │  Report Svc    │
        │   Port: 8087  │  │   Port: 8088  │  │   Port: 8089  │
        └───────────────┘  └───────────────┘  └───────────────┘

                    ┌───────────────────────────────────────┐
                    │           Message Queue (Kafka)        │
                    │  Topics:                              │
                    │  - health-data                        │
                    │  - alert-events                       │
                    │  - user-events                        │
                    │  - gamification-events                │
                    └───────────────────────────────────────┘
```

## 3. 服务边界定义

### 3.1 Auth Service (认证服务)
**职责**: 用户认证、授权、令牌管理

**核心功能**:
- 用户登录/注册
- JWT令牌签发与验证
- OAuth2.0集成
- 权限验证
- 会话管理

**不包含**:
- 用户资料管理 (由User Service负责)
- 业务逻辑处理

**数据依赖**:
- PostgreSQL: 用户账号、角色、权限
- Redis: 会话缓存、令牌黑名单

---

### 3.2 User Service (用户服务)
**职责**: 用户信息管理、患者档案管理

**核心功能**:
- 用户资料CRUD
- 患者健康档案
- 家庭关系管理
- 用户偏好设置
- 头像上传

**不包含**:
- 认证授权 (由Auth Service负责)
- 健康数据存储 (由Data Service负责)

**数据依赖**:
- PostgreSQL: 用户信息、患者档案
- MinIO: 头像文件存储

---

### 3.3 Data Service (数据服务)
**职责**: 健康数据采集、存储、查询

**核心功能**:
- 健康数据录入 (手动/设备)
- 健康数据查询
- 数据校验
- 数据聚合
- 设备数据对接

**不包含**:
- 预警规则处理 (由Alert Service负责)
- 数据分析 (由Analysis Service负责)

**数据依赖**:
- PostgreSQL: 业务数据
- TimescaleDB: 时序健康数据
- Redis: 最新数据缓存

---

### 3.4 Alert Service (预警服务)
**职责**: 健康预警规则处理、预警通知

**核心功能**:
- 预警规则配置
- 实时数据处理
- 预警触发判定
- 预警通知发送
- 预警历史记录

**不包含**:
- 数据采集 (由Data Service负责)
- 通知渠道管理 (由Notification Service负责)

**数据依赖**:
- PostgreSQL: 预警配置、历史
- TimescaleDB: 实时数据读取
- Kafka: 消费health-data topic

---

### 3.5 Analysis Service (数据分析服务)
**职责**: 健康数据分析、统计、趋势预测

**核心功能**:
- 数据统计分析
- 健康趋势分析
- 异常检测
- 报表生成
- 数据导出

**不包含**:
- 实时预警 (由Alert Service负责)
- AI模型推理 (由ML Service负责)

**数据依赖**:
- TimescaleDB: 时序数据分析
- PostgreSQL: 聚合结果存储

---

### 3.6 Knowledge Service (知识图谱服务)
**职责**: 医疗知识图谱管理、智能问答

**核心功能**:
- 知识图谱CRUD
- 图谱查询
- 智能问答
- 知识推荐
- 关系推理

**不包含**:
- AI模型训练 (由ML Service负责)

**数据依赖**:
- Neo4j: 知识图谱存储
- PostgreSQL: 知识库元数据

---

### 3.7 Gamification Service (激励服务)
**职责**: 积分、勋章、任务、排行榜

**核心功能**:
- 积分管理
- 勋章系统
- 任务系统
- 排行榜
- 成就统计

**数据依赖**:
- PostgreSQL: 积分、勋章、任务数据
- Redis: 排行榜缓存

---

### 3.8 ML Service (机器学习服务)
**职责**: AI模型推理、预测分析

**核心功能**:
- 健康预测
- 风险评估
- 推荐算法
- 模型版本管理

**数据依赖**:
- TensorFlow Serving: 模型推理
- MLflow: 模型管理

---

### 3.9 Report Service (报告服务)
**职责**: 健康报告生成、PDF导出

**核心功能**:
- 报告模板管理
- 报告生成
- PDF导出
- 报告分享

**数据依赖**:
- PostgreSQL: 报告配置、历史
- MinIO: 报告文件存储

---

## 4. 服务通信方式

### 4.1 同步通信 (REST)

| 场景 | 协议 | 说明 |
|------|------|------|
| 服务间调用 | HTTP/REST | 使用Feign客户端 |
| 外部API | HTTP/REST | 标准RESTful API |
| 文件上传 | HTTP/Multipart | 大文件分片上传 |

**调用示例**:
```java
// Feign客户端定义
@FeignClient(name = "user-service", path = "/api/users")
public interface UserClient {
    @GetMapping("/{userId}")
    UserInfoDTO getUserById(@PathVariable Long userId);

    @PostMapping
    UserInfoDTO createUser(@RequestBody CreateUserRequest request);
}
```

### 4.2 异步通信 (Kafka)

| Topic | 生产者 | 消费者 | 用途 |
|-------|--------|--------|------|
| health-data | data-service | alert-service, analysis-service | 健康数据事件 |
| alert-events | alert-service | notification-service, gamification-service | 预警事件 |
| user-events | user-service | gamification-service, analysis-service | 用户事件 |
| gamification-events | gamification-service | notification-service | 激励事件 |

**消息格式**:
```json
{
  "eventId": "uuid",
  "eventType": "HealthDataCreated",
  "timestamp": 1234567890,
  "source": "data-service",
  "data": {
    "userId": 123,
    "dataType": "BLOOD_PRESSURE",
    "systolic": 120,
    "diastolic": 80,
    "unit": "mmHg"
  }
}
```

### 4.3 服务发现与注册

使用 **Nacos** 作为服务注册中心：

```yaml
# application.yml
spring:
  cloud:
    nacos:
      discovery:
        server-addr: nacos:8848
        namespace: health-system
        group: DEFAULT_GROUP
```

## 5. 数据流图

### 5.1 用户登录流程

```
┌─────┐                ┌──────────┐              ┌──────────┐
│Client│ ──登录请求──→ │Gateway   │ ──转发请求──→ │Auth Svc  │
└─────┘                └──────────┘              └──────────┘
                                                          │
                                                          ▼
                                                   ┌──────────┐
                                                   │PostgreSQL│
                                                   └──────────┘
                                                          │
                                                          ▼
┌─────┐                ┌──────────┐              ┌──────────┐
│Client│ ←─JWT Token── │Gateway   │ ←─Token───── │Auth Svc  │
└─────┘                └──────────┘              └──────────┘
```

### 5.2 健康数据预警流程

```
┌────────────┐                   ┌────────────┐
│Data Service│ ──发布消息──────→ │   Kafka    │
└────────────┘                   └────────────┘
                                         │
                                         │ health-data topic
                                         │
                    ┌────────────────────┼────────────────────┐
                    ▼                    ▼                    ▼
            ┌────────────┐      ┌────────────┐      ┌────────────┐
            │Alert Svc   │      │Analysis Svc│      │   ML Svc   │
            └────────────┘      └────────────┘      └────────────┐
                    │                                       │
                    ▼                                       ▼
            ┌────────────┐                          ┌────────────┐
            │  Kafka     │                          │  Kafka     │
            │预警事件topic │                          │预测结果topic│
            └────────────┘                          └────────────┘
```

### 5.3 服务间依赖关系

```
                    ┌─────────────────────────────────┐
                    │         API Gateway             │
                    │         Port: 8080              │
                    └─────────────────────────────────┘
                                  │
        ┌─────────────────────────┼─────────────────────────┐
        │         │         │              │         │         │
        ▼         ▼         ▼              ▼         ▼         ▼
    ┌───────┐ ┌───────┐ ┌───────┐    ┌───────┐ ┌───────┐ ┌───────┐
    │ Auth  │ │ User  │ │ Data  │    │ Alert │ │Analysis│ │Knowledge│
    │ :8081 │ │ :8082 │ │ :8083 │    │ :8084 │ │ :8085 │ │ :8086 │
    └───────┘ └───────┘ └───────┘    └───────┘ └───────┘ └───────┘
        │         │         │              │         │         │
        └─────────┴─────────┴──────────────┴─────────┴─────────┘
                                  │
                    ┌─────────────┼─────────────┐
                    ▼             ▼             ▼
              ┌─────────┐  ┌─────────┐  ┌─────────┐
              │PostgreSQL│ │Redis    │  │Kafka    │
              │TimescaleDB│ │Neo4j   │  │MinIO    │
              └─────────┘  └─────────┘  └─────────┘
```

## 6. 服务治理

### 6.1 服务注册发现
- **注册中心**: Nacos 2.2.x
- **健康检查**: TCP/HTTP 心跳检测
- **实例剔除**: 15秒无心跳自动剔除

### 6.2 负载均衡
- **策略**: 加权轮询 (WeightedResponseTimeRule)
- **熔断**: Sentinel 熔断降级
- **限流**: Sentinel QPS限流

### 6.3 配置管理
- **配置中心**: Nacos Config
- **配置刷新**: @RefreshScope 动态刷新
- **配置版本**: Git版本控制

### 6.4 链路追踪
- **追踪系统**: SkyWalking
- **日志收集**: ELK Stack
- **指标监控**: Prometheus + Grafana

## 7. 部署架构

### 7.1 开发环境
```
单机部署，所有服务在一台机器
- 1个API Gateway
- 9个微服务
- 1个Nacos
- 1个Kafka (单节点)
- 1个Redis
- 1个PostgreSQL + TimescaleDB
- 1个Neo4j
```

### 7.2 生产环境
```
集群部署，高可用架构
- 3个API Gateway (负载均衡)
- 每个微服务3个实例
- 3个Nacos (集群)
- 3个Kafka Broker (集群)
- 6个Redis (3主3从)
- PostgreSQL主从 + TimescaleDB
- 3个Neo4j (因果集群)
```

## 8. 服务端口规划

| 服务 | 端口 | 说明 |
|------|------|------|
| API Gateway | 8080 | 统一入口 |
| Auth Service | 8081 | 认证服务 |
| User Service | 8082 | 用户服务 |
| Data Service | 8083 | 数据服务 |
| Alert Service | 8084 | 预警服务 |
| Analysis Service | 8085 | 分析服务 |
| Knowledge Service | 8086 | 知识图谱 |
| Gamification Service | 8087 | 激励服务 |
| ML Service | 8088 | 机器学习 |
| Report Service | 8089 | 报告服务 |
| Nacos | 8848 | 注册中心 |
| Kafka | 9092-9094 | 消息队列 |
| Redis | 7000-7005 | 缓存集群 |
| Prometheus | 9090 | 监控 |
| Grafana | 3030 | 可视化 |
| AlertManager | 9095 | 告警 |

## 9. 非功能性需求

### 9.1 性能要求
- API响应时间: < 200ms (P95)
- 服务可用性: > 99.9%
- 并发用户: > 10,000

### 9.2 可扩展性
- 水平扩展: 无状态服务可无限扩展
- 垂直扩展: 数据库支持读写分离

### 9.3 安全性
- 传输加密: HTTPS/TLS
- 认证: JWT + OAuth2.0
- 授权: RBAC
- 数据加密: 敏感数据AES-256加密

## 10. 附录

### 10.1 服务健康检查端点
```
GET /actuator/health
{
  "status": "UP",
  "components": {
    "db": {"status": "UP"},
    "redis": {"status": "UP"},
    "kafka": {"status": "UP"}
  }
}
```

### 10.2 服务元数据
```
GET /actuator/info
{
  "app": "health-auth-service",
  "version": "1.0.0",
  "description": "认证授权服务"
}
```

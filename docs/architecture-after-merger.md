# 微服务架构（合并后）

## 服务列表

| 服务名称 | 端口 | 职责 | 技术栈 |
|---------|------|------|--------|
| health-gateway | 8080 | API网关 | Spring Cloud Gateway |
| health-auth-service | 8081 | 认证授权 | Spring Security + JWT |
| health-user-center | 8082 | 用户中心 | Spring Boot + JPA |
| health-data-center | 8083 | 数据中心 | Spring Boot + JPA + Kafka |
| health-intelligence | 8084 | 智能中心 | Spring Boot + AI/ML |
| health-support | 8085 | 支持服务 | Spring Boot + Utils |

## 架构图

```
health-gateway (8080)
├── health-auth-service (8081)
├── health-user-center (8082)
├── health-data-center (8083)
├── health-intelligence (8084)
└── health-support (8085)
```

## 数据库

- PostgreSQL: localhost:5432
- 数据库: health_manager

## 中间件

- Nacos: localhost:8848 (服务发现 + 配置中心)
- Redis: localhost:6379 (缓存 + 会话)
- Kafka: localhost:9092 (消息队列)

## 服务说明

### health-gateway (8080)
- **职责**: API网关，统一入口
- **功能**: 路由转发、负载均衡、限流熔断、认证鉴权
- **技术栈**: Spring Cloud Gateway + Spring Security

### health-auth-service (8081)
- **职责**: 认证授权服务
- **功能**: 用户登录、JWT令牌管理、权限验证
- **技术栈**: Spring Security + JWT + Redis

### health-user-center (8082)
- **职责**: 用户中心服务
- **功能**: 用户管理、角色管理、部门管理、权限管理
- **技术栈**: Spring Boot + JPA + PostgreSQL

### health-data-center (8083)
- **职责**: 数据中心服务
- **功能**: 健康数据采集、存储、分析、告警
- **技术栈**: Spring Boot + JPA + Kafka + TimescaleDB

### health-intelligence (8084)
- **职责**: 智能中心服务
- **功能**: AI分析、智能推荐、预测预警
- **技术栈**: Spring Boot + Python + TensorFlow

### health-support (8085)
- **职责**: 支持服务
- **功能**: 文件存储、消息通知、系统配置、公共工具
- **技术栈**: Spring Boot + MinIO + SMTP

## 服务间通信

- **同步通信**: Spring Cloud OpenFeign
- **异步通信**: Apache Kafka
- **服务发现**: Nacos

## 配置管理

所有服务配置统一在Nacos配置中心管理：
- 数据库连接配置
- Redis连接配置
- Kafka配置
- 服务间调用配置

## 监控和日志

- **监控**: Spring Boot Actuator + Prometheus + Grafana
- **日志**: ELK Stack (Elasticsearch + Logstash + Kibana)
- **链路追踪**: Spring Cloud Sleuth + Zipkin

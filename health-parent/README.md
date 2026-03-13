# Health Manager System - 微服务架构（合并后）

## 项目简介

Health Manager System是一个基于Spring Cloud的微服务架构健康管理系统，提供用户管理、健康数据采集、智能分析等功能。

## 架构概览

```
health-gateway (8080)
├── health-auth-service (8081)
├── health-user-center (8082)
├── health-data-center (8083)
├── health-intelligence (8084)
└── health-support (8085)
```

## 服务列表

| 服务名称 | 端口 | 职责 | 技术栈 |
|---------|------|------|--------|
| health-gateway | 8080 | API网关 | Spring Cloud Gateway |
| health-auth-service | 8081 | 认证授权 | Spring Security + JWT |
| health-user-center | 8082 | 用户中心 | Spring Boot + JPA |
| health-data-center | 8083 | 数据中心 | Spring Boot + JPA + Kafka |
| health-intelligence | 8084/8086 | 智能中心 | Spring Boot + Neo4j + Python/FastAPI |
| health-support | 8085 | 支持服务 | Spring Boot + Utils |

> **注意**: health-intelligence 采用混合架构：
> - **8084**: Java 服务（知识图谱、Neo4j）
> - **8086**: Python 子服务（智谱AI、智能分析）
> - 使用 `./health-intelligence/start-all.ps1` 一键启动

## 技术栈

### 后端
- Java 17
- Python 3.9+
- Spring Boot 3.x
- Spring Cloud 2022.x
- Spring Security + JWT
- Spring Data JPA
- FastAPI (Python)
- Neo4j (图数据库)
- PostgreSQL 14
- Redis 7
- Nacos 2.2
- Kafka 3.0

### 前端
- Vue 3
- Element Plus
- Axios
- ECharts

### 中间件
- Nacos (服务发现 + 配置中心)
- Redis (缓存 + 会话)
- Kafka (消息队列)

### 监控
- Spring Boot Actuator
- Prometheus
- Grafana
- ELK Stack

## 快速开始

### 环境要求
- Java 17+
- Python 3.9+ (AI服务)
- Maven 3.8+
- PostgreSQL 14+
- Redis 7+
- Neo4j 4.4+ (知识图谱)
- Nacos 2.2+
- Node.js 16+ (前端)

### 启动步骤

#### 1. 启动基础设施

```bash
cd E:\appData\health-manager-system
docker-compose -f docker-compose.infra.yml up -d
```

#### 2. 编译项目

```bash
cd health-parent
mvn clean install -DskipTests
```

#### 3. 启动服务

```bash
# 启动网关
mvn spring-boot:run -pl health-gateway

# 启动其他服务
mvn spring-boot:run -pl health-auth-service
mvn spring-boot:run -pl health-user-center
mvn spring-boot:run -pl health-data-center

# 启动智能中心（包含 Java + Python 子服务）
cd health-intelligence
./start-all.ps1

# 或分别启动
mvn spring-boot:run -pl health-intelligence
# 然后手动启动 Python AI 服务（详见 health-intelligence/README.md）

mvn spring-boot:run -pl health-support
```

#### 4. 启动前端

```bash
cd health-frontend
npm install
npm run dev
```

### 访问地址

- **前端**: http://localhost:3000
- **API文档**: http://localhost:8080/swagger-ui.html
- **Nacos控制台**: http://localhost:8848/nacos (nacos/nacos)
- **智能中心 (Java)**: http://localhost:8084/swagger-ui.html
- **智能中心 (Python)**: http://localhost:8086/docs

## 项目结构

```
health-manager-system/
├── health-parent/              # 后端父项目
│   ├── health-gateway/         # API网关
│   ├── health-auth-service/    # 认证服务
│   ├── health-user-center/     # 用户中心
│   ├── health-data-center/     # 数据中心
│   ├── health-intelligence/    # 智能中心（混合架构）
│   │   ├── src/                # Java 服务（知识图谱）
│   │   └── ai-service/         # Python 子服务（智谱AI）
│   ├── health-support/         # 支持服务
│   └── health-common/          # 公共模块
├── health-frontend/            # 前端项目
├── database/                   # 数据库脚本
│   ├── init/                   # 初始化脚本
│   └── test/                   # 测试数据
├── scripts/                    # 运维脚本
│   ├── health-check.ps1        # 健康检查
│   └── grayscale-release/      # 灰度发布脚本
├── docs/                       # 文档
│   ├── architecture-after-merger.md        # 架构文档
│   ├── deployment-guide-after-merger.md    # 部署指南
│   └── microservices-merger-summary.md     # 项目总结
├── backup/                     # 备份目录
│   ├── old-services-config/    # 旧服务配置
│   └── old-services-jars/      # 旧服务jar包
├── logs/                       # 日志目录
└── docker-compose.infra.yml    # 基础设施Docker配置
```

## 配置说明

### Nacos配置

所有服务配置在Nacos配置中心管理，主要包括：

- `health-gateway.yaml` - 网关路由配置
- `database.yaml` - 数据库配置（共享）
- `redis.yaml` - Redis配置（共享）
- `kafka.yaml` - Kafka配置（共享）

### 数据库配置

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/health_manager
    username: postgres
    password: 123456
```

### Redis配置

```yaml
spring:
  redis:
    host: localhost
    port: 6379
```

## 监控和运维

### 健康检查

```bash
cd scripts
.\health-check.ps1
```

### 查看日志

```bash
# 查看所有服务日志
Get-Content logs\*.log -Tail 100

# 查看特定服务日志
Get-Content logs\health-gateway.log -Tail 100
```

### 监控指标

访问以下地址查看监控指标：
- **健康状态**: http://localhost:8080/actuator/health
- **监控指标**: http://localhost:8080/actuator/metrics
- **Prometheus**: http://localhost:8080/actuator/prometheus

## 测试

### 运行测试

```bash
# 运行所有测试
mvn test

# 运行特定模块测试
mvn test -pl health-user-center
```

### 测试报告

测试报告位于 `test-results/` 目录

## 部署

详细的部署指南请参考：[部署文档](./docs/deployment-guide-after-merger.md)

## 文档

- [架构文档](./docs/architecture-after-merger.md)
- [部署指南](./docs/deployment-guide-after-merger.md)
- [项目总结](./docs/microservices-merger-summary.md)

## 常见问题

### 1. 服务启动失败

检查Nacos是否启动，数据库连接是否正常。

### 2. 无法访问API

检查网关是否启动，路由配置是否正确。

### 3. 认证失败

检查JWT配置，Redis连接是否正常。

## 更新日志

### v2.1.0 (2026-03-13)
- 合并 health-ai-service 到 health-intelligence
- health-intelligence 采用混合架构（Java + Python）
- 新增智谱AI集成和智能分析功能

### v2.0.0 (2026-03-11)
- 完成微服务合并，从12个服务合并为6个
- 优化系统架构，提升性能
- 完善监控和文档

### v1.0.0 (2026-02-25)
- 初始版本
- 12个微服务架构

## 贡献指南

1. Fork项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 创建Pull Request

## 许可证

本项目仅供内部使用。

## 联系方式

- 项目负责人: 主指挥官
- 技术支持: devops

---

**当前版本**: v2.1.0
**最后更新**: 2026-03-13

# 部署指南（合并后）

## 环境要求

### 基础环境
- Java 17+
- Maven 3.8+
- PostgreSQL 14+
- Redis 7+
- Nacos 2.2+
- Kafka 3.0+

### 硬件要求
- CPU: 8核心以上
- 内存: 16GB以上
- 磁盘: 100GB以上

## 启动步骤

### 1. 启动基础设施

```bash
cd E:\appData\health-manager-system
docker-compose -f docker-compose.infra.yml up -d
```

验证基础设施状态：
```bash
# 检查PostgreSQL
docker ps | grep postgres

# 检查Redis
docker ps | grep redis

# 检查Nacos
docker ps | grep nacos

# 访问Nacos控制台
# http://localhost:8848/nacos
# 用户名: nacos
# 密码: nacos
```

### 2. 初始化数据库

数据库会在PostgreSQL容器启动时自动初始化，执行以下SQL脚本：
- `database/init/01-init-database.sql` - 创建数据库
- `database/init/02-create-tables.sql` - 创建表结构
- `database/test/test-data-1000-patients.sql` - 测试数据

### 3. 编译项目

```bash
cd E:\appData\health-manager-system\health-parent
mvn clean install -DskipTests
```

### 4. 启动微服务

#### 方式1: 使用Maven启动（开发环境）

```bash
cd E:\appData\health-manager-system\health-parent

# 启动网关
mvn spring-boot:run -pl health-gateway

# 启动认证服务
mvn spring-boot:run -pl health-auth-service

# 启动用户中心
mvn spring-boot:run -pl health-user-center

# 启动数据中心
mvn spring-boot:run -pl health-data-center

# 启动智能中心
mvn spring-boot:run -pl health-intelligence

# 启动支持服务
mvn spring-boot:run -pl health-support
```

#### 方式2: 使用jar包启动（生产环境）

```bash
cd E:\appData\health-manager-system\health-parent

# 启动网关
java -jar health-gateway/target/health-gateway.jar

# 启动认证服务
java -jar health-auth-service/target/health-auth-service.jar

# 启动用户中心
java -jar health-user-center/target/health-user-center.jar

# 启动数据中心
java -jar health-data-center/target/health-data-center.jar

# 启动智能中心
java -jar health-intelligence/target/health-intelligence.jar

# 启动支持服务
java -jar health-support/target/health-support.jar
```

### 5. 验证服务

#### 访问Nacos控制台
```
http://localhost:8848/nacos
```

检查服务注册情况，应该看到6个服务：
- health-gateway
- health-auth-service
- health-user-center
- health-data-center
- health-intelligence
- health-support

#### 访问API文档
```
http://localhost:8080/swagger-ui.html
```

#### 访问前端
```
http://localhost:3000
```

## 配置说明

### Nacos配置

在Nacos配置中心创建以下配置：

#### health-gateway.yaml
```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: auth-service
          uri: lb://health-auth-service
          predicates:
            - Path=/api/auth/**
        - id: user-center
          uri: lb://health-user-center
          predicates:
            - Path=/api/user/**
        - id: data-center
          uri: lb://health-data-center
          predicates:
            - Path=/api/data/**
        - id: intelligence
          uri: lb://health-intelligence
          predicates:
            - Path=/api/intelligence/**
        - id: support
          uri: lb://health-support
          predicates:
            - Path=/api/support/**
```

#### database.yaml（共享配置）
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/health_manager
    username: postgres
    password: 123456
    driver-class-name: org.postgresql.Driver
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: false
```

#### redis.yaml（共享配置）
```yaml
spring:
  redis:
    host: localhost
    port: 6379
    database: 0
```

## 监控配置

### Spring Boot Actuator

每个服务的application.yml中已配置：
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  metrics:
    export:
      prometheus:
        enabled: true
```

### 健康检查

使用健康检查脚本：
```bash
cd E:\appData\health-manager-system\scripts
.\health-check.ps1
```

## 常见问题

### 1. 服务启动失败

**问题**: 服务无法连接到Nacos

**解决方案**:
- 检查Nacos是否启动: `docker ps | grep nacos`
- 检查网络连接: `telnet localhost 8848`
- 查看服务日志

### 2. 数据库连接失败

**问题**: 服务无法连接到PostgreSQL

**解决方案**:
- 检查PostgreSQL是否启动: `docker ps | grep postgres`
- 检查数据库是否存在: `psql -U postgres -l`
- 检查用户名密码是否正确

### 3. Redis连接失败

**问题**: 服务无法连接到Redis

**解决方案**:
- 检查Redis是否启动: `docker ps | grep redis`
- 测试连接: `redis-cli ping`
- 检查Redis配置

## 停止服务

### 停止微服务
```bash
# 查找所有Java进程
jps -l

# 停止特定服务
kill -15 <pid>
```

### 停止基础设施
```bash
cd E:\appData\health-manager-system
docker-compose -f docker-compose.infra.yml down
```

## 备份和恢复

### 备份数据库
```bash
docker exec postgres pg_dump -U postgres health_manager > backup_$(date +%Y%m%d).sql
```

### 恢复数据库
```bash
cat backup_20260311.sql | docker exec -i postgres psql -U postgres health_manager
```

## 生产环境部署建议

1. **使用Docker Swarm或Kubernetes**进行容器编排
2. **配置负载均衡**（Nginx或HAProxy）
3. **设置监控告警**（Prometheus + Grafana + AlertManager）
4. **配置日志聚合**（ELK Stack）
5. **定期备份数据库**
6. **配置HTTPS证书**
7. **设置防火墙规则**
8. **配置自动扩缩容**

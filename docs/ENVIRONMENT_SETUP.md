# 环境配置说明
# Environment Configuration Guide

## 目录
- [环境概述](#环境概述)
- [本地开发环境](#本地开发环境)
- [开发环境](#开发环境)
- [生产环境](#生产环境)
- [启动服务](#启动服务)
- [环境变量](#环境变量)
- [数据库初始化](#数据库初始化)

---

## 环境概述

系统支持三种运行环境：

| 环境 | 说明 | Profile | Nacos | Swagger |
|------|------|----------|---------|
| **local** | 本地开发环境 | localhost:30848 | 启用 |
| **dev** | 开发/测试环境 | host.docker.internal:30848 | 启用 |
| **prod** | 生产环境 | 环境变量配置 | 禁用 |

---

## 本地开发环境

### 前置要求

1. **JDK 17+**
   ```bash
   java -version
   ```

2. **Maven 3.x**
   ```bash
   mvn -version
   ```

3. **外部服务**
   - **PostgreSQL**: 已在外部部署，使用环境变量配置
   - **Redis**: 已在外部部署，使用环境变量配置
   - **Nacos**: 已在外部部署 (http://host:30848/nacos)

### 启动方式

#### 1. 启动基础设施 (Docker)

```bash
# 启动 PostgreSQL, Redis（注意：使用外部已部署的Nacos）
docker-compose -f docker-compose.local.yml up -d

# 验证服务
docker ps

# 注意：Nacos使用外部已部署服务 (http://host:30848/nacos)
```
```

#### 2. 启动应用服务

##### Windows (CMD)
```cmd
cd E:\appData\health-manager-system
scripts\start-local.bat
```

##### Windows (PowerShell)
```powershell
cd E:\appData\health-manager-system
scripts\start-local.ps1
```

##### Linux/Mac
```bash
cd /path/to/health-manager-system
chmod +x scripts/start-local.sh scripts/stop-local.sh
./scripts/start-local.sh
```

### 配置文件位置

本地环境配置文件位于各服务的 `src/main/resources/application-local.yml`

**本地环境配置：**
- Nacos: `localhost:30848`
- 数据库: `localhost:5432`
- Redis: `localhost:6379`
- 服务会自动注册到 Nacos

### 服务端口

| 服务 | 端口 | 访问地址 |
|------|--------|----------|
| Nacos | 8848, 30848 | http://localhost:8848/nacos |
| API Gateway | 8080 | http://localhost:8080/swagger-ui.html |
| Auth Service | 8081 | http://localhost:8081/swagger-ui.html |
| User Service | 8082 | http://localhost:8082/swagger-ui.html |
| Health Service | 8083 | http://localhost:8083/swagger-ui.html |
| Questionnaire Service | 8084 | http://localhost:8084/swagger-ui.html |
| AI Service | 8085 | - |

**Nacos 默认账号密码**: `nacos/fGEhhdnFdh`

---

## 开发环境

### 使用 Docker Compose 启动基础设施

```bash
# 启动 PostgreSQL, Redis, Nacos
docker-compose -f docker-compose.local.yml up -d

# 带管理工具启动
docker-compose -f docker-compose.local.yml --profile tools up -d
```

### 访问地址

- **PostgreSQL**: `localhost:5432`
- **Redis**: `localhost:6379`
- **Nacos Console**: http://localhost:8848/nacos
- **Nacos Auth**: `nacos/fGEhhdnFdh`
- **Nacos Port**: `localhost:30848` (服务注册与配置)
- **PgAdmin**: http://localhost:5050 (admin@health.local/admin)
- **Redis Commander**: http://localhost:8081

### 单个服务启动

```bash
# 在各服务目录下
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

---

## 生产环境

### 环境变量

生产环境通过环境变量配置，推荐使用 `.env` 文件：

```bash
# Nacos配置
NACOS_SERVER=nacos.prod.example.com:30848
NACOS_USERNAME=nacos
NACOS_PASSWORD=your-strong-password
NACOS_NAMESPACE=prod

# 数据库配置
DB_HOST=postgres.prod.example.com
DB_PORT=5432
DB_NAME=health_prod
DB_USER=health_user
DB_PASSWORD=your-strong-db-password

# Redis配置
REDIS_HOST=redis.prod.example.com
REDIS_PORT=6379
REDIS_PASSWORD=your-redis-password

# JWT配置
JWT_SECRET=your-production-secret-key-change-regularly
JWT_EXPIRATION=86400000
JWT_REFRESH_EXPIRATION=604800000

# AI服务
AI_SERVICE_URL=http://ai-service:8085

# 日志配置
LOG_LEVEL=INFO
LOG_PATH=/var/log/health-service

# Swagger (生产环境建议禁用)
SWAGGER_ENABLED=false

# 监控
PROMETHEUS_ENABLED=true
```

### 打包部署

```bash
# 打包所有服务
mvn clean package -DskipTests

# 单个服务启动
java -jar services/auth-service/target/auth-service-1.0.0.jar --spring.profiles.active=prod

# 指定配置文件
java -jar services/auth-service/target/auth-service-1.0.0.jar \
    --spring.profiles.active=prod \
    --spring.config.location=/path/to/application-prod.yml
```

---

## 启动服务

### Maven 命令

```bash
# 指定环境
mvn spring-boot:run -Dspring-boot.run.profiles=local
mvn spring-boot:run -Dspring-boot.run.profiles=dev
mvn spring-boot:run -Dspring-boot.run.profiles=prod

# 指定JVM参数
mvn spring-boot:run -Dspring-boot.run.profiles=local \
    -Dspring-boot.run.jvmArguments="-Xmx512m -Xms256m"
```

### IDE 启动

#### IntelliJ IDEA
1. 打开 Run/Debug Configurations
2. 选择要运行的服务
3. 在 Environment variables 中添加：`SPRING_PROFILES_ACTIVE=local`
4. 或在 VM options 中添加：`-Dspring.profiles.active=local`

#### Eclipse/STS
1. Run As -> Run Configurations
2. Arguments 选项卡
3. VM arguments 中添加：`-Dspring.profiles.active=local`

#### VS Code (Java扩展)
1. 创建 `.vscode/launch.json`
2. 添加环境变量：
```json
{
  "type": "java",
  "name": "Health Service (Local)",
  "request": "launch",
  "mainClass": "com.health.HealthServiceApplication",
  "projectName": "health-service",
  "args": "",
  "env": {
    "SPRING_PROFILES_ACTIVE": "local"
  }
}
```

---

## 环境变量参考

### 数据库连接池配置

| 变量 | 默认值 | 说明 |
|--------|---------|------|
| DB_POOL_INIT | 10 | 初始连接数 |
| DB_POOL_MIN | 10 | 最小空闲连接 |
| DB_POOL_MAX | 50 | 最大活动连接 |

### Redis连接池配置

| 变量 | 默认值 | 说明 |
|--------|---------|------|
| REDIS_POOL_MAX | 20 | 最大连接数 |
| REDIS_POOL_MAX_IDLE | 10 | 最大空闲连接 |
| REDIS_POOL_MIN_IDLE | 5 | 最小空闲连接 |

### Tomcat线程配置

| 变量 | 默认值 | 说明 |
|--------|---------|------|
| TOMCAT_MAX_THREADS | 200 | 最大工作线程数 |
| TOMCAT_MIN_THREADS | 10 | 最小工作线程数 |

---

## 数据库初始化

### 本地开发环境

```bash
# 1. 创建数据库
createdb health_dev

# 2. 执行初始化脚本
psql -h localhost -U postgres -d health_dev -f services/database/init.sql

# 3. 执行疾病数据中心脚本
psql -h localhost -U postgres -d health_dev -f services/database/disease-data-center-init.sql
```

### Docker容器中

```bash
# 复制SQL文件到容器
docker cp services/database/init.sql postgres-latest:/tmp/init.sql
docker cp services/database/disease-data-center-init.sql postgres-latest:/tmp/disease-init.sql

# 执行脚本
docker exec postgres-latest psql -U postgres -d postgres -f /tmp/init.sql
docker exec postgres-latest psql -U postgres -d postgres -f /tmp/disease-init.sql
```

---

## 故障排查

### 1. PostgreSQL连接失败

```
错误: Connection refused
解决: 检查PostgreSQL是否运行
  pg_isready -h localhost -p 5432

  Windows: 在服务中查看 PostgreSQL 服务状态
  Mac: brew services list | grep postgresql
  Linux: systemctl status postgresql
```

### 2. Redis连接失败

```
错误: NOAUTH Authentication required
解决: 检查Redis密码配置

  redis-cli
  > PING  # 如果返回 PONG 则无需密码
```

### 3. 端口被占用

```
错误: Port 8080 was already in use
解决: 查找并终止占用端口的进程

  Windows:
    netstat -ano | findstr :8080
    taskkill /F /PID <进程ID>

  Mac/Linux:
    lsof -i :8080
    kill -9 <进程ID>
```

### 4. Maven依赖下载慢

```xml
<!-- 在 ~/.m2/settings.xml 中添加阿里镜像 -->
<mirrors>
  <mirror>
    <id>aliyunmaven</id>
    <mirrorOf>*</mirrorOf>
    <name>阿里云公共仓库</name>
    <url>https://maven.aliyun.com/repository/public</url>
  </mirror>
</mirrors>
```

---

## 监控和日志

### 本地开发日志位置

```bash
# 控制台输出
# 各服务的日志直接输出到控制台

# 日志级别 (local环境)
logging:
  level:
    com.health.*: DEBUG  # 详细SQL和业务日志
```

### 生产环境日志

```bash
# 日志文件位置
/var/log/health-service/health-service.log
/var/log/auth-service/auth-service.log
/var/log/user-service/user-service.log

# 查看日志
tail -f /var/log/health-service/health-service.log

# 日志轮转配置
logging:
  file:
    max-size: 100MB
    max-history: 30  # 保留30天
```

### 健康检查端点

```bash
# 服务健康状态
curl http://localhost:8083/actuator/health
curl http://localhost:8083/actuator/info

# Prometheus指标
curl http://localhost:8083/actuator/metrics
curl http://localhost:8083/actuator/prometheus
```

---

## 安全建议

### 生产环境必做项

1. **修改默认密码**
   - 数据库密码
   - Redis密码
   - JWT密钥
   - Nacos密码

2. **禁用Swagger**
   ```bash
   export SWAGGER_ENABLED=false
   ```

3. **启用数据库SSL**
   ```yaml
   url: jdbc:postgresql://host:port/db?ssl=true
   ```

4. **配置CORS白名单**
   ```yaml
   allowedOriginPatterns: "https://your-domain.com"
   ```

5. **启用连接池监控**
   ```bash
   export DRUID_STAT_ENABLED=true
   # 访问 http://host:port/druid/
   ```

---

## 相关文档

- [API文档](/docs/API.md)
- [部署指南](/docs/DEPLOYMENT.md)
- [Docker部署](/docs/DOCKER.md)

# 医疗标准库数据发布平台 - 部署说明

## 📋 前置要求

### 1. 环境要求

- **JDK**: 17+
- **Maven**: 3.8+
- **PostgreSQL**: 16+
- **操作系统**: Linux/Windows/macOS

### 2. 软件依赖

```bash
# 检查Java版本
java -version

# 检查Maven版本
mvn -version

# 检查PostgreSQL版本
psql --version
```

---

## 🚀 部署步骤

### 步骤1: 数据库初始化

#### 1.1 创建数据库

```bash
# 使用PostgreSQL创建数据库
psql -U postgres
```

```sql
CREATE DATABASE health_db;
CREATE USER health_user WITH PASSWORD 'health_password';
GRANT ALL PRIVILEGES ON DATABASE health_db TO health_user;
\q
```

#### 1.2 创建表结构

```bash
# 执行标准库表结构脚本
psql -U postgres -d health_db -f database/standard_library_schema.sql

# 执行测试数据初始化脚本（可选）
psql -U postgres -d health_db -f database/standard_library_test_data.sql
```

#### 1.3 验证表创建

```bash
psql -U postgres -d health_db -c "\dt"
```

应该能看到以下表：
- `standard_library_version`
- `data_release_log`
- `data_access_statistics`
- `dict_diagnosis_icd10`
- `dict_operation_icd9`
- `dict_drug`
- `clinical_guidelines`

---

### 步骤2: 配置数据库连接

编辑配置文件 `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/health_db
    username: health_user
    password: health_password
    driver-class-name: org.postgresql.Driver

  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
    database-platform: org.hibernate.dialect.PostgreSQLDialect
    properties:
      hibernate:
        format_sql: true
        use_sql_comments: true

  servlet:
    multipart:
      max-file-size: 100MB
      max-request-size: 100MB
```

---

### 步骤3: 编译和打包

```bash
# 进入项目目录
cd health-parent/health-data-center

# 清理并编译
mvn clean compile

# 打包（跳过测试）
mvn clean package -DskipTests

# 完整打包（包含测试）
mvn clean package
```

打包成功后，会在 `target/` 目录下生成 `health-data-center-1.0.0.jar`

---

### 步骤4: 运行服务

#### 4.1 使用Maven运行（开发模式）

```bash
mvn spring-boot:run
```

#### 4.2 使用JAR包运行（生产模式）

```bash
java -jar target/health-data-center-1.0.0.jar
```

#### 4.3 指定配置文件运行

```bash
java -jar target/health-data-center-1.0.0.jar --spring.profiles.active=prod
```

#### 4.4 后台运行（Linux）

```bash
nohup java -jar target/health-data-center-1.0.0.jar > app.log 2>&1 &
```

查看日志：
```bash
tail -f app.log
```

---

### 步骤5: 验证部署

#### 5.1 检查服务状态

```bash
# 检查端口是否监听
netstat -tuln | grep 8080

# 或者使用curl测试
curl http://localhost:8080/actuator/health
```

#### 5.2 访问API文档

打开浏览器访问：
```
http://localhost:8080/swagger-ui.html
```

#### 5.3 测试API接口

```bash
# 测试数据统计接口
curl http://localhost:8080/api/v1/standards/statistics

# 测试查询ICD-10诊断数据
curl http://localhost:8080/api/v1/standards/diagnosis?page=1&size=10

# 测试导出数据
curl http://localhost:8080/api/v1/standards/export/diagnosis?format=csv
```

---

## 🔧 Docker部署（可选）

### 使用Docker Compose部署

创建 `docker-compose.yml`:

```yaml
version: '3.8'

services:
  postgres:
    image: postgres:16
    container_name: health-db
    environment:
      POSTGRES_DB: health_db
      POSTGRES_USER: health_user
      POSTGRES_PASSWORD: health_password
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
      - ./database:/docker-entrypoint-initdb.d
    networks:
      - health-network

  app:
    build: .
    container_name: health-data-center
    depends_on:
      - postgres
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/health_db
      SPRING_DATASOURCE_USERNAME: health_user
      SPRING_DATASOURCE_PASSWORD: health_password
    ports:
      - "8080:8080"
    networks:
      - health-network
    volumes:
      - ./exports:/app/exports

volumes:
  postgres_data:

networks:
  health-network:
    driver: bridge
```

创建 `Dockerfile`:

```dockerfile
FROM maven:3.8.6-openjdk-17-slim AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn clean package -DskipTests

FROM openjdk:17-slim
WORKDIR /app
COPY --from=builder /app/target/health-data-center-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

启动服务：
```bash
docker-compose up -d
```

---

## 🔒 安全配置建议

### 1. 修改默认密码

修改数据库密码、API密钥等敏感信息。

### 2. 启用HTTPS

配置SSL证书，启用HTTPS访问。

### 3. 配置认证授权

添加JWT认证或OAuth2认证机制。

### 4. 配置防火墙

限制数据库端口和API端口的访问。

### 5. 定期备份数据

设置定期备份数据库的策略。

---

## 📊 性能优化建议

### 1. 数据库优化

- 创建适当的索引
- 定期分析表统计信息
- 配置连接池参数

### 2. JVM参数优化

```bash
java -Xms2g -Xmx4g \
     -XX:+UseG1GC \
     -XX:MaxGCPauseMillis=200 \
     -jar target/health-data-center-1.0.0.jar
```

### 3. 缓存配置

配置Redis缓存，提高查询性能。

---

## 🐛 故障排查

### 问题1: 服务无法启动

**检查步骤**:
1. 确认数据库连接是否正常
2. 检查端口是否被占用
3. 查看日志文件 `logs/application.log`

### 问题2: 数据库连接失败

**检查步骤**:
1. 确认数据库服务是否运行
2. 检查数据库用户名密码是否正确
3. 检查防火墙设置

### 问题3: API返回500错误

**检查步骤**:
1. 查看服务日志
2. 检查数据库表是否存在
3. 确认数据是否完整

---

## 📞 技术支持

如有问题，请联系：

- **技术支持邮箱**: support@healthdata.com
- **项目文档**: [README_STANDARD_LIBRARY.md](./README_STANDARD_LIBRARY.md)
- **API文档**: http://localhost:8080/swagger-ui.html

---

## 📄 许可证

Apache License 2.0

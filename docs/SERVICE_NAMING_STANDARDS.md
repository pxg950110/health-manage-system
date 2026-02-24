# 健康管理系统 - 服务命名统一标准

## 文档版本

| 版本 | 日期 | 作者 | 变更说明 |
|------|------|------|----------|
| 1.0 | 2025-02-11 | System | 初始版本 |

---

## 1. 概述

本文档定义健康管理系统（Health Manager System）中所有服务的统一命名标准，包括服务模块名、包名、端口分配、依赖引用等规范。

### 1.1 命名原则

- **一致性**: 所有服务遵循统一的命名模式
- **可读性**: 名称清晰表达服务的功能
- **扩展性**: 便于未来新增服务
- **标准化**: 遵循 Java 和 Spring Boot 最佳实践

---

## 2. 服务命名规范

### 2.1 模块/服务命名

**标准格式**: `health-{service-name}`

**规则**:
- 必须以 `health-` 前缀开头
- 服务名使用小写字母和连字符（kebab-case）
- 网关服务命名为 `health-gateway`
- 公共模块命名为 `health-common`

| 当前命名 | 标准命名 | 状态 |
|----------|----------|------|
| `api-gateway` | `health-gateway` | 需要修改 |
| `auth-service` | `health-auth-service` | 需要修改 |
| `user-service` | `health-user-service` | 需要修改 |
| `health-service` | `health-data-service` | 可选修改 |
| `questionnaire-service` | `health-questionnaire-service` | 需要修改 |
| `health-common` | `health-common` | ✓ 符合标准 |

### 2.2 Maven Artifact 命名

**pom.xml 配置示例**:

```xml
<artifactId>health-{service-name}</artifactId>
<name>Health {Service Name}</name>
<description>{Service Description}</description>
```

**示例**:
```xml
<artifactId>health-user-service</artifactId>
<name>Health User Service</name>
<description>User profile management microservice</description>
```

### 2.3 包命名规范

**标准格式**: `com.health.{service-context}`

**规则**:
- 基础包: `com.health`
- 服务上下文: 简短的服务功能标识
- 子包: `entity`, `dto`, `mapper`, `service`, `controller`, `config`

**标准包结构**:
```
com.health.{service-context}
├── config          # 配置类
├── controller      # 控制器
├── dto             # 数据传输对象
├── entity          # 实体类
├── mapper          # MyBatis Mapper
├── service         # 服务接口和实现
├── exception       # 自定义异常
└── util            # 工具类
```

| 服务 | 标准包名 | 当前包名 | 状态 |
|------|----------|----------|------|
| Gateway | `com.health.gateway` | `com.health.gateway` | ✓ 正确 |
| Auth | `com.health.auth` | `com.health.auth` | ✓ 正确 |
| User | `com.health.user` | `com.health.user` | ✓ 正确 |
| Data | `com.health.data` | `com.health.health` | ❌ 错误 |
| Questionnaire | `com.health.questionnaire` | `com.health.questionnaire` | ✓ 正确 |
| Common | `com.health.common` | `com.health.health.common` | ❌ 错误 |

### 2.4 应用启动类命名

**标准格式**: `{ServiceName}Application`

**示例**:
```java
package com.health.{service-context};

@SpringBootApplication
public class {ServiceName}Application {
    public static void main(String[] args) {
        SpringApplication.run({ServiceName}Application.class, args);
    }
}
```

| 服务 | 启动类名 |
|------|----------|
| health-gateway | `GatewayApplication` |
| health-auth-service | `AuthApplication` |
| health-user-service | `UserApplication` |
| health-data-service | `DataServiceApplication` |
| health-questionnaire-service | `QuestionnaireApplication` |

---

## 3. 端口分配规范

### 3.1 端口分配原则

- **基础端口**: 8080
- **服务顺序**: 按照服务重要性顺序递增
- **预留间隔**: 每个服务预留 100 个端口用于测试环境

### 3.2 端口分配表

| 服务 | 开发环境端口 | 测试环境端口 | 生产环境端口 |
|------|-------------|-------------|-------------|
| health-gateway | 8080 | 18080 | 8080 |
| health-auth-service | 8081 | 18081 | 8081 |
| health-user-service | 8082 | 18082 | 8082 |
| health-data-service | 8083 | 18083 | 8083 |
| health-questionnaire-service | 8084 | 18084 | 8084 |
| 预留 | 8085-8099 | - | - |

### 3.3 配置文件端口配置

**application.yml 示例**:
```yaml
server:
  port: ${SERVER_PORT:8080}
```

**环境变量优先**:
- 开发环境: 使用硬编码端口
- 生产环境: 使用环境变量 `SERVER_PORT`

---

## 4. 服务依赖规范

### 4.1 依赖声明

**所有业务服务必须依赖**:
```xml
<dependency>
    <groupId>com.health</groupId>
    <artifactId>health-common</artifactId>
</dependency>
```

**服务注册与发现**:
```xml
<dependency>
    <groupId>com.alibaba.cloud</groupId>
    <artifactId>spring-cloud-starter-alibaba-nacos-discovery</artifactId>
</dependency>
```

**配置中心**:
```xml
<dependency>
    <groupId>com.alibaba.cloud</groupId>
    <artifactId>spring-cloud-starter-alibaba-nacos-config</artifactId>
</dependency>
```

### 4.2 可选依赖

| 依赖 | 用途 | 服务类型 |
|------|------|----------|
| spring-cloud-starter-gateway | API 网关 | 仅网关服务 |
| spring-boot-starter-data-redis | 缓存/限流 | 需要缓存的服务 |
| spring-boot-starter-data-redis-reactive | 响应式缓存 | 网关服务 |
| spring-cloud-starter-openfeign | 服务调用 | 需要调用其他服务的服务 |
| mybatis-plus-boot-starter | 数据库访问 | 业务服务 |
| jjwt-* | JWT 认证 | 认证相关服务 |

---

## 5. 配置文件命名规范

### 5.1 配置文件结构

```
src/main/resources/
├── application.yml              # 通用配置
├── application-local.yml        # 本地开发环境
├── application-dev.yml          # 开发环境
└── application-prod.yml         # 生产环境
```

### 5.2 Nacos 配置命名

**格式**: `{service-name}-{profile}.yml`

**示例**:
- `health-gateway-local.yml`
- `health-auth-service-dev.yml`
- `health-user-service-prod.yml`

---

## 6. 数据库命名规范

### 6.1 Schema 命名

**开发环境**: `health_dev`
**测试环境**: `health_test`
**生产环境**: `health_prod`

### 6.2 表命名规范

**标准格式**: `{service_context}_{entity_name}`

**示例**:
- 用户服务: `user_profiles`, `user_diseases`
- 数据服务: `data_symptoms`, `data_medications`
- 认证服务: `auth_tokens`, `auth_refresh_tokens`

---

## 7. 服务创建模板

### 7.1 新建服务检查清单

创建新服务时，请确保完成以下步骤：

- [ ] 确定服务名称（格式: `health-{service-name}`）
- [ ] 分配服务端口
- [ ] 创建 Maven 模块
- [ ] 配置 pom.xml（依赖和父模块）
- [ ] 创建标准包结构
- [ ] 创建启动类
- [ ] 创建配置文件（local, dev, prod）
- [ ] 配置 Nacos 服务发现
- [ ] 配置数据库连接（如需要）
- [ ] 更新根 pom.xml 的 modules 列表
- [ ] 创建 Docker 启动脚本
- [ ] 编写 API 文档

### 7.2 服务创建命令模板

```bash
# 1. 创建服务目录
mkdir services/health-{service-name}
cd services/health-{service-name}

# 2. 创建标准目录结构
mkdir -p src/main/java/com/health/{service-context}/{config,controller,dto,entity,mapper,service,exception,util}
mkdir -p src/main/resources
mkdir -p src/test/java/com/health/{service-context}

# 3. 创建配置文件
touch src/main/resources/{application.yml,application-local.yml,application-dev.yml,application-prod.yml}
```

### 7.3 pom.xml 模板

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.health</groupId>
        <artifactId>health-parent</artifactId>
        <version>1.0.0</version>
    </parent>

    <artifactId>health-{service-name}</artifactId>
    <packaging>jar</packaging>
    <name>Health {Service Name}</name>
    <description>{Service description}</description>

    <dependencies>
        <!-- Common Module -->
        <dependency>
            <groupId>com.health</groupId>
            <artifactId>health-common</artifactId>
        </dependency>

        <!-- Nacos Discovery -->
        <dependency>
            <groupId>com.alibaba.cloud</groupId>
            <artifactId>spring-cloud-starter-alibaba-nacos-discovery</artifactId>
        </dependency>

        <!-- Nacos Config -->
        <dependency>
            <groupId>com.alibaba.cloud</groupId>
            <artifactId>spring-cloud-starter-alibaba-nacos-config</artifactId>
        </dependency>

        <!-- OpenFeign (可选) -->
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-starter-openfeign</artifactId>
        </dependency>

        <!-- MyBatis Plus -->
        <dependency>
            <groupId>com.baomidou</groupId>
            <artifactId>mybatis-plus-boot-starter</artifactId>
        </dependency>

        <!-- PostgreSQL Driver -->
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
        </dependency>

        <!-- Druid Connection Pool -->
        <dependency>
            <groupId>com.alibaba</groupId>
            <artifactId>druid-spring-boot-3-starter</artifactId>
        </dependency>

        <!-- OpenAPI -->
        <dependency>
            <groupId>org.springdoc</groupId>
            <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

---

## 8. 当前服务状态

### 8.1 需要重命名的服务

| 服务目录 | 当前 artifactId | 标准 artifactId | 当前包名 | 标准包名 | 优先级 |
|----------|------------------|-----------------|----------|----------|--------|
| `api-gateway` | `api-gateway` | `health-gateway` | `com.health.gateway` | `com.health.gateway` | 高 |
| `auth-service` | `auth-service` | `health-auth-service` | `com.health.auth` | `com.health.auth` | 中 |
| `user-service` | `user-service` | `health-user-service` | `com.health.user` | `com.health.user` | 中 |
| `health-service` | `health-service` | `health-data-service` | `com.health.health` | `com.health.data` | 高 |
| `questionnaire-service` | `questionnaire-service` | `health-questionnaire-service` | `com.health.questionnaire` | `com.health.questionnaire` | 中 |
| `health-common` | `health-common` | `health-common` | `com.health.health.common` | `com.health.common` | 高 |

### 8.2 重命名影响评估

**高优先级**:
- `health-service` 包名错误（`com.health.health`），会导致编译错误
- `health-common` 包名错误，影响所有依赖它的服务

**中优先级**:
- `api-gateway` 命名不符合 `health-xxx` 模式
- 其他服务命名不一致

---

## 9. 实施计划

### 9.1 第一阶段：修复包名错误（高优先级）

1. 修复 `health-service` 包名: `com.health.health` → `com.health.data`
2. 修复 `health-common` 包名: `com.health.health.common` → `com.health.common`
3. 更新所有引用这些包的服务

### 9.2 第二阶段：统一模块命名（中优先级）

1. 重命名 `api-gateway` → `health-gateway`
2. 重命名 `auth-service` → `health-auth-service`
3. 重命名 `user-service` → `health-user-service`
4. 重命名 `questionnaire-service` → `health-questionnaire-service`

### 9.3 第三阶段：文档和工具

1. 创建服务生成脚本
2. 更新开发文档
3. 更新 CI/CD 配置

---

## 10. 附录

### 10.1 快速参考

| 项目 | 格式 | 示例 |
|------|------|------|
| 服务目录名 | `health-{name}` | `health-user-service` |
| Artifact ID | `health-{name}` | `health-user-service` |
| 包名 | `com.health.{context}` | `com.health.user` |
| 启动类 | `{Name}Application` | `UserApplication` |
| 端口 | 8080 + N | 8082 |
| 配置前缀 | `health.{name}` | `health.user-service` |

### 10.2 相关文档

- [环境配置指南](ENVIRONMENT_SETUP.md)
- [Common模块迁移指南](COMMON_TO_HEALTH_COMMON.md)
- [Docker部署指南](../README.md)

### 10.3 修改历史

| 日期 | 版本 | 修改内容 |
|------|------|----------|
| 2025-02-11 | 1.0 | 初始版本，定义服务命名标准 |

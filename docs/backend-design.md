# 健康管理系统后端设计方案

## 文档信息

| 项目 | 内容 |
|------|------|
| 文档版本 | v1.0.0 |
| 创建日期 | 2026-02-23 |
| 负责人 | 后端开发组 |
| 技术栈 | Java 17 + Spring Boot 3 + MyBatis-Plus |

---

## 目录

- [1. 后端项目初始化步骤](#1-后端项目初始化步骤)
- [2. 后端目录结构](#2-后端目录结构)
- [3. 公共模块设计](#3-公共模块设计)
- [4. API接口规范](#4-api接口规范)
- [5. 超时重试机制设计](#5-超时重试机制设计)
- [6. 安全规范](#6-安全规范)
- [7. 数据库设计规范](#7-数据库设计规范)
- [8. 日志规范](#8-日志规范)

---

## 1. 后端项目初始化步骤

### 1.1 环境准备

#### 1.1.1 必备软件

| 软件 | 版本要求 | 用途 |
|------|---------|------|
| JDK | 17+ | Java开发环境 |
| Maven | 3.8+ | 项目构建工具 |
| MySQL | 8.0+ | 主数据库 |
| Redis | 7.0+ | 缓存/会话管理 |
| IntelliJ IDEA | 2023+ | IDE（推荐） |

#### 1.1.2 开发环境配置

```bash
# 1. 设置 JAVA_HOME
export JAVA_HOME=/path/to/jdk-17
export PATH=$JAVA_HOME/bin:$PATH

# 2. 验证 Java 版本
java -version  # 应显示 17.x.x

# 3. 配置 Maven 镜像（settings.xml）
<mirror>
    <id>aliyun</id>
    <mirrorOf>central</mirrorOf>
    <name>Aliyun Maven Mirror</name>
    <url>https://maven.aliyun.com/repository/public</url>
</mirror>
```

### 1.2 项目创建

#### 1.2.1 使用 Spring Initializr

```bash
# 方式一：使用 Spring Initializr 网站
# 访问：https://start.spring.io/
# 配置如下：
# - Project: Maven
# - Language: Java
# - Spring Boot: 3.2.x
# - Group: com.health
# - Artifact: health-manager
# - Package name: com.health.manager
# - Packaging: Jar
# - Java: 17
# - Dependencies: 见下方列表

# 方式二：使用命令行创建
curl https://start.spring.io/starter.zip \
  -d type=maven-project \
  -d language=java \
  -d bootVersion=3.2.0 \
  -d groupId=com.health \
  -d artifactId=health-manager \
  -d name=health-manager \
  -d packageName=com.health.manager \
  -d javaVersion=17 \
  -d dependencies=web,data-jpa,mysql,mybatis,validation,lombok,security \
  -o health-manager.zip
```

#### 1.2.2 核心依赖清单

```xml
<!-- pom.xml 核心依赖 -->
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.2.0</version>
</parent>

<properties>
    <java.version>17</java.version>
    <mybatis-plus.version>3.5.5</mybatis-plus.version>
    <jwt.version>0.12.3</jwt.version>
    <hutool.version>5.8.24</hutool.version>
    <knife4j.version>4.4.0</knife4j.version>
    <resilience4j.version>2.2.0</resilience4j.version>
</properties>

<dependencies>
    <!-- Spring Boot Web -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <!-- Spring Boot Validation -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    
    <!-- Spring Boot Security -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    
    <!-- MyBatis-Plus -->
    <dependency>
        <groupId>com.baomidou</groupId>
        <artifactId>mybatis-plus-boot-starter</artifactId>
        <version>${mybatis-plus.version}</version>
    </dependency>
    
    <!-- MySQL Driver -->
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
        <scope>runtime</scope>
    </dependency>
    
    <!-- Redis -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-redis</artifactId>
    </dependency>
    
    <!-- JWT -->
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-api</artifactId>
        <version>${jwt.version}</version>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-impl</artifactId>
        <version>${jwt.version}</version>
        <scope>runtime</scope>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-jackson</artifactId>
        <version>${jwt.version}</version>
        <scope>runtime</scope>
    </dependency>
    
    <!-- Resilience4j 重试与熔断 -->
    <dependency>
        <groupId>io.github.resilience4j</groupId>
        <artifactId>resilience4j-spring-boot3</artifactId>
        <version>${resilience4j.version}</version>
    </dependency>
    <dependency>
        <groupId>io.github.resilience4j</groupId>
        <artifactId>resilience4j-retry</artifactId>
        <version>${resilience4j.version}</version>
    </dependency>
    
    <!-- API 文档 Knife4j -->
    <dependency>
        <groupId>com.github.xiaoymin</groupId>
        <artifactId>knife4j-openapi3-jakarta-spring-boot-starter</artifactId>
        <version>${knife4j.version}</version>
    </dependency>
    
    <!-- Hutool 工具库 -->
    <dependency>
        <groupId>cn.hutool</groupId>
        <artifactId>hutool-all</artifactId>
        <version>${hutool.version}</version>
    </dependency>
    
    <!-- Lombok -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
    
    <!-- Test -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

### 1.3 项目结构初始化

```bash
# 创建项目目录结构
cd health-manager
mkdir -p src/main/java/com/health/manager/{config,controller,service,mapper,entity,dto,common,utils,exception}
mkdir -p src/main/resources/{mapper,static,templates}
mkdir -p src/test/java/com/health/manager

# 创建配置文件
touch src/main/resources/application.yml
touch src/main/resources/application-dev.yml
touch src/main/resources/application-prod.yml
```

### 1.4 配置文件

#### 1.4.1 application.yml 主配置

```yaml
spring:
  application:
    name: health-manager-system
  profiles:
    active: dev
  
  # 数据源配置
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/health_manager?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: ${DB_PASSWORD:root123}
    hikari:
      minimum-idle: 5
      maximum-pool-size: 20
      idle-timeout: 600000
      max-lifetime: 1800000
      connection-timeout: 30000
      pool-name: HealthManagerHikariCP
  
  # Redis 配置
  data:
    redis:
      host: ${REDIS_HOST:localhost}
      port: ${REDIS_PORT:6379}
      password: ${REDIS_PASSWORD:}
      database: 0
      timeout: 5000
      lettuce:
        pool:
          max-active: 20
          max-wait: -1
          max-idle: 10
          min-idle: 5
  
  # Jackson 配置
  jackson:
    date-format: yyyy-MM-dd HH:mm:ss
    time-zone: GMT+8
    serialization:
      write-dates-as-timestamps: false

# MyBatis-Plus 配置
mybatis-plus:
  mapper-locations: classpath:mapper/**/*.xml
  type-aliases-package: com.health.manager.entity
  global-config:
    db-config:
      id-type: auto
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0
  configuration:
    map-underscore-to-camel-case: true
    cache-enabled: false
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl

# JWT 配置
jwt:
  secret: ${JWT_SECRET:health-manager-jwt-secret-key-2026}
  expiration: 86400000  # 24小时
  refresh-expiration: 604800000  # 7天
  header: Authorization
  prefix: "Bearer "

# 日志配置
logging:
  level:
    root: INFO
    com.health.manager: DEBUG
    org.springframework.security: DEBUG
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{50} - %msg%n"
  file:
    name: logs/health-manager.log
    max-size: 10MB
    max-history: 30

# Actuator 监控
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      show-details: when-authorized

# Knife4j API文档
knife4j:
  enable: true
  setting:
    language: zh_cn
    swagger-model-name: 实体类列表
```

#### 1.4.2 application-dev.yml 开发环境

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/health_manager_dev?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: root123

logging:
  level:
    com.health.manager: DEBUG

# 开发环境关闭API文档密码
knife4j:
  basic:
    enable: false
```

---

## 2. 后端目录结构

### 2.1 标准分层架构

```
health-manager-system/
├── src/
│   ├── main/
│   │   ├── java/com/health/manager/
│   │   │   ├── HealthManagerApplication.java    # 启动类
│   │   │   │
│   │   │   ├── common/                          # 公共模块
│   │   │   │   ├── constant/                    # 常量定义
│   │   │   │   │   ├── CommonConstants.java
│   │   │   │   │   ├── RedisConstants.java
│   │   │   │   │   └── SecurityConstants.java
│   │   │   │   ├── enums/                       # 枚举类
│   │   │   │   │   ├── ResultCode.java
│   │   │   │   │   ├── BusinessType.java
│   │   │   │   │   └── UserStatus.java
│   │   │   │   └── domain/                      # 公共实体
│   │   │   │       ├── BaseEntity.java
│   │   │   │       └── R.java                   # 统一响应
│   │   │   │
│   │   │   ├── config/                          # 配置类
│   │   │   │   ├── MybatisPlusConfig.java       # MyBatis-Plus配置
│   │   │   │   ├── RedisConfig.java             # Redis配置
│   │   │   │   ├── SecurityConfig.java          # Security配置
│   │   │   │   ├── SwaggerConfig.java           # API文档配置
│   │   │   │   ├── CorsConfig.java              # 跨域配置
│   │   │   │   └── RetryConfig.java             # 重试配置
│   │   │   │
│   │   │   ├── controller/                      # 控制器层
│   │   │   │   ├── AuthController.java          # 认证控制器
│   │   │   │   ├── UserController.java          # 用户控制器
│   │   │   │   ├── PatientController.java       # 患者控制器
│   │   │   │   ├── HealthRecordController.java  # 健康档案控制器
│   │   │   │   └── FollowUpController.java      # 随访控制器
│   │   │   │
│   │   │   ├── service/                         # 服务层
│   │   │   │   ├── AuthService.java
│   │   │   │   ├── UserService.java
│   │   │   │   ├── PatientService.java
│   │   │   │   └── impl/                        # 服务实现
│   │   │   │       ├── AuthServiceImpl.java
│   │   │   │       ├── UserServiceImpl.java
│   │   │   │       └── PatientServiceImpl.java
│   │   │   │
│   │   │   ├── mapper/                          # 数据访问层
│   │   │   │   ├── UserMapper.java
│   │   │   │   ├── PatientMapper.java
│   │   │   │   └── HealthRecordMapper.java
│   │   │   │
│   │   │   ├── entity/                          # 实体类
│   │   │   │   ├── User.java
│   │   │   │   ├── Patient.java
│   │   │   │   ├── HealthRecord.java
│   │   │   │   └── FollowUp.java
│   │   │   │
│   │   │   ├── dto/                             # 数据传输对象
│   │   │   │   ├── request/                     # 请求DTO
│   │   │   │   │   ├── LoginRequest.java
│   │   │   │   │   ├── RegisterRequest.java
│   │   │   │   │   └── PatientQueryRequest.java
│   │   │   │   └── response/                    # 响应DTO
│   │   │   │       ├── UserResponse.java
│   │   │   │       ├── PatientDetailResponse.java
│   │   │   │       └── TokenResponse.java
│   │   │   │
│   │   │   ├── exception/                       # 异常处理
│   │   │   │   ├── GlobalExceptionHandler.java  # 全局异常处理器
│   │   │   │   ├── BusinessException.java       # 业务异常
│   │   │   │   ├── AuthException.java           # 认证异常
│   │   │   │   └── SystemException.java         # 系统异常
│   │   │   │
│   │   │   ├── security/                        # 安全模块
│   │   │   │   ├── JwtAuthenticationFilter.java # JWT过滤器
│   │   │   │   ├── JwtTokenProvider.java        # JWT工具类
│   │   │   │   ├── UserDetailsService.java      # 用户详情服务
│   │   │   │   └── AuthenticationEntryPointImpl.java
│   │   │   │
│   │   │   ├── utils/                           # 工具类
│   │   │   │   ├── SecurityUtils.java           # 安全工具
│   │   │   │   ├── StringUtils.java             # 字符串工具
│   │   │   │   ├── DateUtils.java               # 日期工具
│   │   │   │   ├── RedisUtils.java              # Redis工具
│   │   │   │   └── RetryUtils.java              # 重试工具
│   │   │   │
│   │   │   └── annotation/                      # 自定义注解
│   │   │       ├── RequireLogin.java            # 登录验证注解
│   │   │       ├── RequireRole.java             # 角色验证注解
│   │   │       └── Log.java                     # 操作日志注解
│   │   │
│   │   └── resources/
│   │       ├── mapper/                          # MyBatis XML
│   │       │   ├── UserMapper.xml
│   │       │   └── PatientMapper.xml
│   │       ├── static/                          # 静态资源
│   │       ├── templates/                       # 模板文件
│   │       ├── application.yml                  # 主配置
│   │       ├── application-dev.yml              # 开发配置
│   │       ├── application-prod.yml             # 生产配置
│   │       └── logback-spring.xml               # 日志配置
│   │
│   └── test/
│       └── java/com/health/manager/
│           ├── controller/                      # 控制器测试
│           ├── service/                         # 服务测试
│           └── mapper/                          # Mapper测试
│
├── logs/                                        # 日志目录
├── docs/                                        # 文档目录
│   ├── api/                                     # API文档
│   ├── sql/                                     # SQL脚本
│   └── design/                                  # 设计文档
├── pom.xml                                      # Maven配置
└── README.md                                    # 项目说明
```

### 2.2 模块职责说明

| 模块 | 职责 | 说明 |
|------|------|------|
| controller | 接收请求、参数校验、调用服务 | 不包含业务逻辑 |
| service | 业务逻辑处理 | 事务管理、业务规则 |
| mapper | 数据库访问 | SQL映射、CRUD操作 |
| entity | 数据库实体映射 | 与表结构一一对应 |
| dto | 数据传输对象 | 隔离实体与接口 |
| common | 公共组件 | 常量、枚举、工具 |
| config | 配置类 | Bean配置、第三方集成 |
| security | 安全模块 | 认证授权、JWT |
| exception | 异常处理 | 统一异常处理 |
| utils | 工具类 | 通用工具方法 |

---

## 3. 公共模块设计

### 3.1 统一响应格式

#### 3.1.1 响应类设计

```java
package com.health.manager.common.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.health.manager.common.enums.ResultCode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应结果
 * @param <T> 数据类型
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "统一响应结果")
public class R<T> implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @Schema(description = "状态码")
    private Integer code;
    
    @Schema(description = "提示信息")
    private String message;
    
    @Schema(description = "返回数据")
    private T data;
    
    @Schema(description = "时间戳")
    private Long timestamp;
    
    public R() {
        this.timestamp = System.currentTimeMillis();
    }
    
    public R(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }
    
    // 成功响应
    public static <T> R<T> ok() {
        return new R<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), null);
    }
    
    public static <T> R<T> ok(T data) {
        return new R<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), data);
    }
    
    public static <T> R<T> ok(String message, T data) {
        return new R<>(ResultCode.SUCCESS.getCode(), message, data);
    }
    
    // 失败响应
    public static <T> R<T> fail() {
        return new R<>(ResultCode.FAIL.getCode(), ResultCode.FAIL.getMessage(), null);
    }
    
    public static <T> R<T> fail(String message) {
        return new R<>(ResultCode.FAIL.getCode(), message, null);
    }
    
    public static <T> R<T> fail(Integer code, String message) {
        return new R<>(code, message, null);
    }
    
    public static <T> R<T> fail(ResultCode resultCode) {
        return new R<>(resultCode.getCode(), resultCode.getMessage(), null);
    }
    
    // 常用响应
    public static <T> R<T> unauthorized() {
        return new R<>(ResultCode.UNAUTHORIZED.getCode(), ResultCode.UNAUTHORIZED.getMessage(), null);
    }
    
    public static <T> R<T> forbidden() {
        return new R<>(ResultCode.FORBIDDEN.getCode(), ResultCode.FORBIDDEN.getMessage(), null);
    }
    
    public static <T> R<T> notFound() {
        return new R<>(ResultCode.NOT_FOUND.getCode(), ResultCode.NOT_FOUND.getMessage(), null);
    }
    
    // 判断是否成功
    public boolean isSuccess() {
        return ResultCode.SUCCESS.getCode().equals(this.code);
    }
}
```

#### 3.1.2 响应状态码枚举

```java
package com.health.manager.common.enums;

import lombok.Getter;

/**
 * 响应状态码
 */
@Getter
public enum ResultCode {
    
    // 成功状态码
    SUCCESS(200, "操作成功"),
    CREATED(201, "创建成功"),
    ACCEPTED(202, "请求已接受"),
    NO_CONTENT(204, "无内容"),
    
    // 客户端错误 4xx
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权，请先登录"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),
    CONFLICT(409, "资源冲突"),
    GONE(410, "资源已被删除"),
    UNPROCESSABLE_ENTITY(422, "参数验证失败"),
    TOO_MANY_REQUESTS(429, "请求过于频繁"),
    
    // 服务端错误 5xx
    FAIL(500, "操作失败"),
    INTERNAL_ERROR(500, "服务器内部错误"),
    SERVICE_UNAVAILABLE(503, "服务暂不可用"),
    GATEWAY_TIMEOUT(504, "网关超时"),
    
    // 业务错误 1xxx
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_ALREADY_EXISTS(1002, "用户已存在"),
    PASSWORD_ERROR(1003, "密码错误"),
    ACCOUNT_DISABLED(1004, "账号已被禁用"),
    TOKEN_EXPIRED(1005, "令牌已过期"),
    TOKEN_INVALID(1006, "令牌无效"),
    
    PATIENT_NOT_FOUND(1101, "患者不存在"),
    HEALTH_RECORD_NOT_FOUND(1102, "健康档案不存在"),
    FOLLOW_UP_NOT_FOUND(1103, "随访记录不存在"),
    
    // 外部服务错误 2xxx
    EXTERNAL_SERVICE_ERROR(2000, "外部服务调用失败"),
    AI_SERVICE_ERROR(2001, "AI服务调用失败"),
    SMS_SERVICE_ERROR(2002, "短信服务调用失败"),
    EMAIL_SERVICE_ERROR(2003, "邮件服务调用失败");
    
    private final Integer code;
    private final String message;
    
    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
```

### 3.2 异常处理

#### 3.2.1 业务异常类

```java
package com.health.manager.exception;

import com.health.manager.common.enums.ResultCode;
import lombok.Getter;

/**
 * 业务异常
 */
@Getter
public class BusinessException extends RuntimeException {
    
    private final Integer code;
    private final String message;
    
    public BusinessException(String message) {
        super(message);
        this.code = ResultCode.FAIL.getCode();
        this.message = message;
    }
    
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }
    
    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
        this.message = resultCode.getMessage();
    }
    
    public BusinessException(ResultCode resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
        this.message = message;
    }
}
```

#### 3.2.2 全局异常处理器

```java
package com.health.manager.exception;

import com.health.manager.common.domain.R;
import com.health.manager.common.enums.ResultCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    /**
     * 业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public R<?> handleBusinessException(BusinessException e, HttpServletRequest request) {
        log.warn("业务异常：{} - {}", request.getRequestURI(), e.getMessage());
        return R.fail(e.getCode(), e.getMessage());
    }
    
    /**
     * 参数校验异常 - @Valid
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public R<?> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        List<FieldError> fieldErrors = e.getBindingResult().getFieldErrors();
        String message = fieldErrors.stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        log.warn("参数校验失败: {}", message);
        return R.fail(ResultCode.UNPROCESSABLE_ENTITY.getCode(), message);
    }
    
    /**
     * 参数绑定异常
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public R<?> handleBindException(BindException e) {
        List<FieldError> fieldErrors = e.getBindingResult().getFieldErrors();
        String message = fieldErrors.stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        log.warn("参数绑定失败: {}", message);
        return R.fail(ResultCode.BAD_REQUEST.getCode(), message);
    }
    
    /**
     * 参数校验异常 - @Validated
     */
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public R<?> handleConstraintViolationException(ConstraintViolationException e) {
        String message = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining(", "));
        log.warn("参数校验失败: {}", message);
        return R.fail(ResultCode.UNPROCESSABLE_ENTITY.getCode(), message);
    }
    
    /**
     * 缺少请求参数
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public R<?> handleMissingServletRequestParameterException(MissingServletRequestParameterException e) {
        log.warn("缺少请求参数: {}", e.getParameterName());
        return R.fail(ResultCode.BAD_REQUEST.getCode(), "缺少请求参数: " + e.getParameterName());
    }
    
    /**
     * 参数类型不匹配
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public R<?> handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e) {
        log.warn("参数类型不匹配: {} - {}", e.getName(), e.getValue());
        return R.fail(ResultCode.BAD_REQUEST.getCode(), 
                "参数 '" + e.getName() + "' 类型错误，应为: " + e.getRequiredType());
    }
    
    /**
     * 请求方法不支持
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public R<?> handleHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException e) {
        log.warn("不支持的请求方法: {}", e.getMethod());
        return R.fail(ResultCode.METHOD_NOT_ALLOWED);
    }
    
    /**
     * 404异常
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public R<?> handleNoHandlerFoundException(NoHandlerFoundException e) {
        log.warn("资源不存在: {}", e.getRequestURL());
        return R.fail(ResultCode.NOT_FOUND);
    }
    
    /**
     * 认证异常
     */
    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public R<?> handleAuthenticationException(AuthenticationException e) {
        log.warn("认证失败: {}", e.getMessage());
        if (e instanceof BadCredentialsException) {
            return R.fail(ResultCode.PASSWORD_ERROR);
        }
        return R.fail(ResultCode.UNAUTHORIZED);
    }
    
    /**
     * 权限异常
     */
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public R<?> handleAccessDeniedException(AccessDeniedException e) {
        log.warn("权限不足: {}", e.getMessage());
        return R.fail(ResultCode.FORBIDDEN);
    }
    
    /**
     * 其他未知异常
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public R<?> handleException(Exception e, HttpServletRequest request) {
        log.error("系统异常：{} - {}", request.getRequestURI(), e.getMessage(), e);
        return R.fail(ResultCode.INTERNAL_ERROR.getCode(), "系统异常，请联系管理员");
    }
}
```

### 3.3 JWT认证模块

#### 3.3.1 JWT工具类

```java
package com.health.manager.security;

import com.health.manager.common.enums.ResultCode;
import com.health.manager.exception.BusinessException;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT Token 提供者
 */
@Slf4j
@Component
public class JwtTokenProvider {
    
    @Value("${jwt.secret}")
    private String secret;
    
    @Value("${jwt.expiration}")
    private Long expiration;
    
    @Value("${jwt.refresh-expiration}")
    private Long refreshExpiration;
    
    private SecretKey secretKey;
    
    @PostConstruct
    public void init() {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
    
    /**
     * 生成访问令牌
     */
    public String generateAccessToken(Long userId, String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);
        
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("username", username)
                .claim("type", "access")
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(secretKey)
                .compact();
    }
    
    /**
     * 生成刷新令牌
     */
    public String generateRefreshToken(Long userId) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + refreshExpiration);
        
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("type", "refresh")
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(secretKey)
                .compact();
    }
    
    /**
     * 从令牌中获取用户ID
     */
    public Long getUserIdFromToken(String token) {
        Claims claims = parseToken(token);
        return Long.parseLong(claims.getSubject());
    }
    
    /**
     * 从令牌中获取用户名
     */
    public String getUsernameFromToken(String token) {
        Claims claims = parseToken(token);
        return claims.get("username", String.class);
    }
    
    /**
     * 验证令牌
     */
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (SecurityException e) {
            log.error("Invalid JWT signature: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.error("Invalid JWT token: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            log.error("Expired JWT token: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.error("Unsupported JWT token: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.error("JWT claims string is empty: {}", e.getMessage());
        }
        return false;
    }
    
    /**
     * 解析令牌
     */
    private Claims parseToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            throw new BusinessException(ResultCode.TOKEN_EXPIRED);
        } catch (Exception e) {
            throw new BusinessException(ResultCode.TOKEN_INVALID);
        }
    }
    
    /**
     * 判断是否为刷新令牌
     */
    public boolean isRefreshToken(String token) {
        Claims claims = parseToken(token);
        return "refresh".equals(claims.get("type", String.class));
    }
}
```

#### 3.3.2 JWT认证过滤器

```java
package com.health.manager.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT 认证过滤器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    private final JwtTokenProvider jwtTokenProvider;
    private final UserDetailsServiceImpl userDetailsService;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                    HttpServletResponse response, 
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            // 从请求头获取token
            String token = getTokenFromRequest(request);
            
            // 验证token并设置认证信息
            if (StringUtils.hasText(token) && jwtTokenProvider.validateToken(token)) {
                Long userId = jwtTokenProvider.getUserIdFromToken(token);
                
                // 加载用户信息
                UserDetails userDetails = userDetailsService.loadUserById(userId);
                
                // 创建认证对象
                UsernamePasswordAuthenticationToken authentication = 
                        new UsernamePasswordAuthenticationToken(
                                userDetails, 
                                null, 
                                userDetails.getAuthorities());
                
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                
                // 设置到安全上下文
                SecurityContextHolder.getContext().setAuthentication(authentication);
                
                log.debug("Set Authentication for user: {}", userId);
            }
        } catch (Exception e) {
            log.error("Cannot set user authentication: {}", e.getMessage());
        }
        
        filterChain.doFilter(request, response);
    }
    
    /**
     * 从请求头获取token
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
```

#### 3.3.3 Spring Security 配置

```java
package com.health.manager.config;

import com.health.manager.security.JwtAuthenticationFilter;
import com.health.manager.security.JwtAuthenticationEntryPoint;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security 配置
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final UserDetailsService userDetailsService;
    
    /**
     * 密码编码器
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    /**
     * 认证提供者
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }
    
    /**
     * 认证管理器
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
    
    /**
     * 安全过滤器链
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 禁用CSRF
                .csrf(AbstractHttpConfigurer::disable)
                
                // 异常处理
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(jwtAuthenticationEntryPoint))
                
                // 会话管理 - 无状态
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                
                // 授权规则
                .authorizeHttpRequests(auth -> auth
                        // 公开接口
                        .requestMatchers(
                                "/api/auth/login",
                                "/api/auth/register",
                                "/api/auth/refresh",
                                "/doc.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/webjars/**",
                                "/actuator/health"
                        ).permitAll()
                        
                        // 其他请求需要认证
                        .anyRequest().authenticated()
                )
                
                // 认证提供者
                .authenticationProvider(authenticationProvider())
                
                // JWT过滤器
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
}
```

### 3.4 基础实体类

```java
package com.health.manager.common.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 基础实体类
 */
@Data
@Schema(description = "基础实体")
public class BaseEntity implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @Schema(description = "主键ID")
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @Schema(description = "创建人ID")
    @TableField(fill = FieldFill.INSERT)
    private Long createBy;
    
    @Schema(description = "更新人ID")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Long updateBy;
    
    @Schema(description = "删除标志")
    @TableLogic
    private Integer deleted;
}
```

---

## 4. API接口规范

### 4.1 RESTful API 设计规范

#### 4.1.1 URL设计规范

```
# 基础路径
/api/v1/{resource}

# 资源命名
- 使用名词复数形式：/patients, /users
- 使用小写字母和连字符：/health-records
- 避免动词：/patients (正确) vs /getPatients (错误)

# 示例
GET    /api/v1/patients           # 获取患者列表
POST   /api/v1/patients           # 创建患者
GET    /api/v1/patients/{id}      # 获取单个患者
PUT    /api/v1/patients/{id}      # 更新患者
DELETE /api/v1/patients/{id}      # 删除患者

# 子资源
GET    /api/v1/patients/{id}/health-records     # 患者的健康档案
POST   /api/v1/patients/{id}/health-records     # 为患者创建健康档案

# 查询参数
GET    /api/v1/patients?page=1&size=20&name=张三
GET    /api/v1/patients?sort=createTime,desc
```

#### 4.1.2 HTTP方法规范

| HTTP方法 | 操作 | 幂等性 | 示例 |
|---------|------|--------|------|
| GET | 查询 | 是 | 获取资源列表或详情 |
| POST | 创建 | 否 | 创建新资源 |
| PUT | 全量更新 | 是 | 更新整个资源 |
| PATCH | 部分更新 | 否 | 更新部分字段 |
| DELETE | 删除 | 是 | 删除资源 |

#### 4.1.3 HTTP状态码规范

| 状态码 | 说明 | 使用场景 |
|-------|------|---------|
| 200 | OK | GET/PUT/PATCH/DELETE 成功 |
| 201 | Created | POST 创建成功 |
| 204 | No Content | DELETE 成功（无返回内容） |
| 400 | Bad Request | 参数错误 |
| 401 | Unauthorized | 未认证 |
| 403 | Forbidden | 无权限 |
| 404 | Not Found | 资源不存在 |
| 422 | Unprocessable Entity | 参数验证失败 |
| 500 | Internal Server Error | 服务器错误 |

### 4.2 统一请求响应格式

#### 4.2.1 分页请求参数

```java
package com.health.manager.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 分页请求基类
 */
@Data
@Schema(description = "分页请求")
public class PageRequest {
    
    @Schema(description = "页码", example = "1")
    private Integer page = 1;
    
    @Schema(description = "每页大小", example = "20")
    private Integer size = 20;
    
    @Schema(description = "排序字段", example = "createTime")
    private String sort;
    
    @Schema(description = "排序方向", example = "desc")
    private String order = "desc";
    
    /**
     * 获取MyBatis-Plus的offset
     */
    public long getOffset() {
        return (long) (page - 1) * size;
    }
}
```

#### 4.2.2 分页响应格式

```java
package com.health.manager.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 分页响应
 */
@Data
@Schema(description = "分页响应")
public class PageResponse<T> implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @Schema(description = "数据列表")
    private List<T> list;
    
    @Schema(description = "总数")
    private Long total;
    
    @Schema(description = "当前页")
    private Integer page;
    
    @Schema(description = "每页大小")
    private Integer size;
    
    @Schema(description = "总页数")
    private Integer totalPages;
    
    public static <T> PageResponse<T> of(List<T> list, Long total, Integer page, Integer size) {
        PageResponse<T> response = new PageResponse<>();
        response.setList(list);
        response.setTotal(total);
        response.setPage(page);
        response.setSize(size);
        response.setTotalPages((int) Math.ceil((double) total / size));
        return response;
    }
}
```

### 4.3 接口文档规范

#### 4.3.1 Controller示例

```java
package com.health.manager.controller;

import com.health.manager.common.domain.R;
import com.health.manager.dto.request.PatientQueryRequest;
import com.health.manager.dto.request.PatientSaveRequest;
import com.health.manager.dto.response.PatientDetailResponse;
import com.health.manager.dto.response.PageResponse;
import com.health.manager.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 患者管理接口
 */
@Tag(name = "患者管理", description = "患者信息管理相关接口")
@RestController
@RequestMapping("/api/v1/patients")
@RequiredArgsConstructor
public class PatientController {
    
    private final PatientService patientService;
    
    @Operation(summary = "分页查询患者列表", description = "根据条件分页查询患者信息")
    @GetMapping
    public R<PageResponse<PatientDetailResponse>> page(PatientQueryRequest request) {
        return R.ok(patientService.pageList(request));
    }
    
    @Operation(summary = "查询患者详情", description = "根据ID查询患者详细信息")
    @GetMapping("/{id}")
    public R<PatientDetailResponse> getById(
            @Parameter(description = "患者ID", required = true) @PathVariable Long id) {
        return R.ok(patientService.getDetailById(id));
    }
    
    @Operation(summary = "新增患者", description = "创建新的患者信息")
    @PostMapping
    public R<Long> save(@Valid @RequestBody PatientSaveRequest request) {
        return R.ok(patientService.savePatient(request));
    }
    
    @Operation(summary = "更新患者", description = "更新患者信息")
    @PutMapping("/{id}")
    public R<Void> update(
            @Parameter(description = "患者ID", required = true) @PathVariable Long id,
            @Valid @RequestBody PatientSaveRequest request) {
        patientService.updatePatient(id, request);
        return R.ok();
    }
    
    @Operation(summary = "删除患者", description = "逻辑删除患者信息")
    @DeleteMapping("/{id}")
    public R<Void> delete(
            @Parameter(description = "患者ID", required = true) @PathVariable Long id) {
        patientService.deletePatient(id);
        return R.ok();
    }
}
```

### 4.4 参数校验规范

#### 4.4.1 常用校验注解

```java
package com.health.manager.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

/**
 * 患者保存请求
 */
@Data
@Schema(description = "患者保存请求")
public class PatientSaveRequest {
    
    @Schema(description = "患者姓名", example = "张三", required = true)
    @NotBlank(message = "患者姓名不能为空")
    @Size(min = 2, max = 50, message = "患者姓名长度必须在2-50个字符之间")
    private String name;
    
    @Schema(description = "身份证号", example = "110101199001011234")
    @Pattern(regexp = "^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[\\dXx]$", 
             message = "身份证号格式不正确")
    private String idCard;
    
    @Schema(description = "手机号", example = "13800138000", required = true)
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
    
    @Schema(description = "性别", example = "MALE", allowableValues = {"MALE", "FEMALE", "UNKNOWN"})
    @NotBlank(message = "性别不能为空")
    private String gender;
    
    @Schema(description = "出生日期", example = "1990-01-01")
    @Past(message = "出生日期必须是过去的日期")
    private LocalDate birthDate;
    
    @Schema(description = "年龄", example = "35")
    @Min(value = 0, message = "年龄不能小于0")
    @Max(value = 150, message = "年龄不能大于150")
    private Integer age;
    
    @Schema(description = "邮箱", example = "zhangsan@example.com")
    @Email(message = "邮箱格式不正确")
    private String email;
}
```

---

## 5. 超时重试机制设计

### 5.1 Resilience4j 配置

```yaml
# application.yml 添加重试配置
resilience4j:
  retry:
    configs:
      default:
        max-attempts: 3
        wait-duration: 1s
        exponential-backoff-multiplier: 2
        retry-exceptions:
          - java.io.IOException
          - java.net.SocketTimeoutException
          - java.net.ConnectException
        ignore-exceptions:
          - com.health.manager.exception.BusinessException
    
    instances:
      # 智谱AI专用重试配置 - 10次
      zhipu-ai:
        max-attempts: 10
        wait-duration: 2s
        exponential-backoff-multiplier: 1.5
        retry-exceptions:
          - java.io.IOException
          - java.net.SocketTimeoutException
          - java.net.ConnectException
          - java.util.concurrent.TimeoutException
      
      # 通用外部服务调用 - 3次
      external-service:
        max-attempts: 3
        wait-duration: 1s
        exponential-backoff-multiplier: 2
      
      # 数据库操作重试 - 2次
      database:
        max-attempts: 2
        wait-duration: 500ms
  
  # 熔断配置
  circuitbreaker:
    configs:
      default:
        failure-rate-threshold: 50
        slow-call-duration-threshold: 2s
        slow-call-rate-threshold: 100
        permitted-number-of-calls-in-half-open-state: 3
        sliding-window-type: COUNT_BASED
        sliding-window-size: 10
        minimum-number-of-calls: 5
        wait-duration-in-open-state: 10s
    
    instances:
      zhipu-ai:
        base-config: default
        failure-rate-threshold: 60
        wait-duration-in-open-state: 30s
```

### 5.2 重试工具类

```java
package com.health.manager.utils;

import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import lombok.extern.slf4j.Slf4j;

import java.util.function.Supplier;

/**
 * 重试工具类
 */
@Slf4j
public class RetryUtils {
    
    /**
     * 执行带重试的操作
     * @param retryName 重试配置名称
     * @param supplier 要执行的操作
     * @param <T> 返回类型
     * @return 操作结果
     */
    public static <T> T executeWithRetry(String retryName, Supplier<T> supplier) {
        Retry retry = Retry.of(retryName);
        
        // 添加重试监听器
        retry.getEventPublisher()
                .onRetry(event -> log.warn(
                        "重试第 {} 次: {}", 
                        event.getNumberOfRetryAttempts(), 
                        event.getLastThrowable().getMessage()))
                .onError(event -> log.error(
                        "重试失败，共重试 {} 次", 
                        event.getNumberOfRetryAttempts()));
        
        return Retry.decorateSupplier(retry, supplier).get();
    }
    
    /**
     * 执行带重试的无返回值操作
     * @param retryName 重试配置名称
     * @param runnable 要执行的操作
     */
    public static void executeWithRetry(String retryName, Runnable runnable) {
        Retry retry = Retry.of(retryName);
        
        retry.getEventPublisher()
                .onRetry(event -> log.warn(
                        "重试第 {} 次: {}", 
                        event.getNumberOfRetryAttempts(), 
                        event.getLastThrowable().getMessage()));
        
        Retry.decorateRunnable(retry, runnable).run();
    }
    
    /**
     * 智谱AI专用重试（10次）
     */
    public static <T> T executeWithZhipuAIRetry(Supplier<T> supplier) {
        return executeWithRetry("zhipu-ai", supplier);
    }
}
```

### 5.3 外部服务调用示例

#### 5.3.1 智谱AI服务调用

```java
package com.health.manager.service.impl;

import com.health.manager.utils.RetryUtils;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.concurrent.TimeoutException;

/**
 * AI服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AIServiceImpl {
    
    private final RestTemplate restTemplate;
    private static final String ZHIPU_API_URL = "https://open.bigmodel.cn/api/paas/v3/model-api";
    
    /**
     * 调用智谱AI接口 - 使用注解方式
     */
    @Retry(name = "zhipu-ai", fallbackMethod = "analyzeHealthRiskFallback")
    public String analyzeHealthRisk(String healthData) {
        log.info("调用智谱AI进行健康风险分析");
        
        // 构建请求
        String url = ZHIPU_API_URL + "/chatglm_pro/invoke";
        
        // 发起请求
        String response = restTemplate.postForObject(url, healthData, String.class);
        
        return response;
    }
    
    /**
     * 调用智谱AI接口 - 使用编程式重试
     */
    public String analyzeHealthRiskWithRetry(String healthData) {
        return RetryUtils.executeWithZhipuAIRetry(() -> {
            log.info("调用智谱AI进行健康风险分析");
            String url = ZHIPU_API_URL + "/chatglm_pro/invoke";
            return restTemplate.postForObject(url, healthData, String.class);
        });
    }
    
    /**
     * 降级方法
     */
    public String analyzeHealthRiskFallback(String healthData, Exception e) {
        log.error("智谱AI调用失败，执行降级逻辑: {}", e.getMessage());
        return "AI服务暂不可用，请稍后重试";
    }
}
```

#### 5.3.2 通用HTTP客户端配置

```java
package com.health.manager.config;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

/**
 * HTTP客户端配置
 */
@Configuration
public class RestTemplateConfig {
    
    /**
     * 配置带超时的RestTemplate
     */
    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder
                .setConnectTimeout(Duration.ofSeconds(5))      // 连接超时5秒
                .setReadTimeout(Duration.ofSeconds(30))         // 读取超时30秒
                .build();
    }
    
    /**
     * 智谱AI专用RestTemplate - 更长的超时时间
     */
    @Bean("zhipuRestTemplate")
    public RestTemplate zhipuRestTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);      // 连接超时5秒
        factory.setReadTimeout(60000);        // 读取超时60秒（AI响应可能较慢）
        return new RestTemplate(factory);
    }
}
```

---

## 6. 安全规范

### 6.1 密码安全

```java
package com.health.manager.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码工具类
 */
public class PasswordUtils {
    
    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    
    /**
     * 加密密码
     */
    public static String encode(String rawPassword) {
        return encoder.encode(rawPassword);
    }
    
    /**
     * 验证密码
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        return encoder.matches(rawPassword, encodedPassword);
    }
}
```

### 6.2 敏感数据脱敏

```java
package com.health.manager.utils;

import org.apache.commons.lang3.StringUtils;

/**
 * 数据脱敏工具
 */
public class MaskUtils {
    
    /**
     * 手机号脱敏：138****8000
     */
    public static String maskPhone(String phone) {
        if (StringUtils.isBlank(phone) || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
    
    /**
     * 身份证号脱敏：110***********1234
     */
    public static String maskIdCard(String idCard) {
        if (StringUtils.isBlank(idCard) || idCard.length() < 8) {
            return idCard;
        }
        return idCard.substring(0, 3) + "***********" + idCard.substring(idCard.length() - 4);
    }
    
    /**
     * 姓名脱敏：张**
     */
    public static String maskName(String name) {
        if (StringUtils.isBlank(name)) {
            return name;
        }
        return name.charAt(0) + "*".repeat(Math.max(0, name.length() - 1));
    }
    
    /**
     * 邮箱脱敏：z***@example.com
     */
    public static String maskEmail(String email) {
        if (StringUtils.isBlank(email) || !email.contains("@")) {
            return email;
        }
        int atIndex = email.indexOf("@");
        if (atIndex <= 1) {
            return email;
        }
        return email.charAt(0) + "***" + email.substring(atIndex);
    }
}
```

### 6.3 SQL注入防护

```java
// 使用MyBatis-Plus提供的防注入机制
// 1. 使用LambdaQueryWrapper，自动进行参数化查询
// 2. 避免使用字符串拼接SQL
// 3. 对用户输入进行严格校验

// ✅ 正确示例
LambdaQueryWrapper<Patient> wrapper = new LambdaQueryWrapper<>();
wrapper.eq(Patient::getName, name);

// ❌ 错误示例
@Select("SELECT * FROM patient WHERE name = '" + name + "'")
```

---

## 7. 数据库设计规范

### 7.1 表命名规范

| 规则 | 示例 | 说明 |
|------|------|------|
| 使用小写字母 | user, patient | 避免大小写问题 |
| 使用下划线分隔 | health_record | 提高可读性 |
| 使用单数形式 | user, patient | 统一规范 |
| 添加业务前缀 | sys_user, biz_patient | 区分业务模块 |

### 7.2 字段命名规范

```sql
-- 主键：id
`id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',

-- 外键：关联表名_id
`patient_id` BIGINT NOT NULL COMMENT '患者ID',

-- 状态字段：xxx_status
`audit_status` TINYINT DEFAULT 0 COMMENT '审核状态：0-待审核 1-已通过 2-已拒绝',

-- 时间字段：xxx_time
`create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
`update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

-- 布尔字段：is_xxx
`is_deleted` TINYINT DEFAULT 0 COMMENT '是否删除：0-否 1-是',

-- 通用字段
`create_by` BIGINT COMMENT '创建人ID',
`update_by` BIGINT COMMENT '更新人ID',
`remark` VARCHAR(500) COMMENT '备注',
```

### 7.3 索引设计规范

```sql
-- 主键索引
PRIMARY KEY (`id`),

-- 唯一索引（业务唯一字段）
UNIQUE KEY `uk_phone` (`phone`),
UNIQUE KEY `uk_id_card` (`id_card`),

-- 普通索引（常查询字段）
KEY `idx_create_time` (`create_time`),
KEY `idx_patient_id` (`patient_id`),

-- 联合索引（多字段组合查询，遵循最左前缀）
KEY `idx_patient_status_time` (`patient_id`, `status`, `create_time`),

-- 外键索引（关联字段）
KEY `fk_patient_user` (`user_id`)
```

---

## 8. 日志规范

### 8.1 日志级别使用

| 级别 | 使用场景 |
|------|---------|
| ERROR | 系统异常、业务异常、需要立即处理的问题 |
| WARN | 潜在问题、不推荐的用法、需要关注的信息 |
| INFO | 关键业务流程、系统启动关闭、重要操作 |
| DEBUG | 调试信息、详细的业务流程、性能分析 |

### 8.2 日志格式规范

```java
// ✅ 推荐：使用占位符
log.info("用户[{}]登录成功，IP: {}", userId, ip);
log.error("查询患者[{}]失败", patientId, e);

// ❌ 不推荐：字符串拼接
log.info("用户[" + userId + "]登录成功");

// ✅ 推荐：结构化日志
log.info("创建患者|userId:{}|patientId:{}|name:{}", userId, patientId, name);

// ❌ 不推荐：日志中打印敏感信息
log.info("用户登录|password:{}", password);  // 错误！
```

### 8.3 操作日志注解

```java
package com.health.manager.annotation;

import com.health.manager.common.enums.BusinessType;

import java.lang.annotation.*;

/**
 * 操作日志注解
 */
@Target({ElementType.PARAMETER, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Log {
    
    /**
     * 模块名称
     */
    String module() default "";
    
    /**
     * 操作类型
     */
    BusinessType type() default BusinessType.OTHER;
    
    /**
     * 操作说明
     */
    String description() default "";
    
    /**
     * 是否保存请求参数
     */
    boolean saveParams() default true;
    
    /**
     * 是否保存响应结果
     */
    boolean saveResult() default false;
}
```

---

## 附录：开发环境启动步骤

### A.1 数据库初始化

```sql
-- 1. 创建数据库
CREATE DATABASE health_manager DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 2. 创建用户（可选）
CREATE USER 'health'@'%' IDENTIFIED BY 'health123';
GRANT ALL PRIVILEGES ON health_manager.* TO 'health'@'%';
FLUSH PRIVILEGES;
```

### A.2 启动Redis

```bash
# Windows
redis-server.exe

# Linux/Mac
redis-server
```

### A.3 启动应用

```bash
# 方式一：Maven命令
mvn spring-boot:run

# 方式二：IDEA启动
# 运行 HealthManagerApplication.java

# 方式三：打包后启动
mvn clean package -DskipTests
java -jar target/health-manager-1.0.0.jar
```

### A.4 访问API文档

```
# Knife4j文档地址
http://localhost:8080/doc.html

# Swagger UI地址
http://localhost:8080/swagger-ui/index.html
```

---

## 文档版本历史

| 版本 | 日期 | 修改人 | 修改内容 |
|------|------|--------|----------|
| v1.0.0 | 2026-02-23 | 后端开发组 | 初始版本 |

---

**注意：本文档为设计方案，等待开发指令后再进行代码实现。**

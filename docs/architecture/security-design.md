# 安全架构设计文档

## 1. 安全架构概述

### 1.1 安全层次

```
┌─────────────────────────────────────────────────────────────────┐
│                        安全防护层次                               │
├─────────────────────────────────────────────────────────────────┤
│  ┌───────────────────────────────────────────────────────────┐ │
│  │  1. 网络安全                                               │ │
│  │     - HTTPS/TLS加密                                        │ │
│  │     - 防火墙规则                                           │ │
│  │     - DDoS防护                                             │ │
│  └───────────────────────────────────────────────────────────┘ │
│  ┌───────────────────────────────────────────────────────────┐ │
│  │  2. 接入安全                                               │ │
│  │     - API Gateway鉴权                                      │ │
│  │     - 限流/熔断                                             │ │
│  │     - IP白名单                                             │ │
│  └───────────────────────────────────────────────────────────┘ │
│  ┌───────────────────────────────────────────────────────────┐ │
│  │  3. 认证授权                                               │ │
│  │     - JWT令牌                                              │ │
│  │     - OAuth2.0                                             │ │
│  │     - RBAC权限控制                                         │ │
│  └───────────────────────────────────────────────────────────┘ │
│  ┌───────────────────────────────────────────────────────────┐ │
│  │  4. 数据安全                                               │ │
│  │     - 敏感数据加密                                         │ │
│  │     - 数据脱敏                                             │ │
│  │     - 备份加密                                             │ │
│  └───────────────────────────────────────────────────────────┘ │
│  ┌───────────────────────────────────────────────────────────┐ │
│  │  5. 审计日志                                               │ │
│  │     - 操作审计                                             │ │
│  │     - 访问日志                                             │ │
│  │     - 异常检测                                             │ │
│  └───────────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────────┘
```

### 1.2 安全目标

| 目标 | 说明 | 度量指标 |
|------|------|----------|
| 机密性 | 防止未授权访问 | 敏感数据100%加密 |
| 完整性 | 防止数据篡改 | 关键操作100%审计 |
| 可用性 | 防止服务拒绝 | 服务可用性>99.9% |
| 可追溯 | 操作可追溯 | 审计日志保留180天 |

## 2. 认证授权设计

### 2.1 JWT认证流程

```
┌───────┐                    ┌──────────┐                    ┌──────────┐
│Client │ ──1.登录请求──────→ │Gateway  │ ──2.转发请求─────→ │Auth Svc  │
└───────┘                    └──────────┘                    └──────────┘
                                                                  │
                                                                  ▼
                                                           ┌──────────┐
                                                           │PostgreSQL│
                                                           │验证密码  │
                                                           └──────────┘
                                                                  │
                                                                  ▼
┌───────┐                    ┌──────────┐                    ┌──────────┐
│Client │ ←─4.JWT Token──── │Gateway  │ ←─3.JWT Token───── │Auth Svc  │
└───────┘                    └──────────┘                    └──────────┘
                                                                  │
                                                                  ▼
                                                           ┌──────────┐
                                                           │  Redis   │
                                                           │Token黑名单│
                                                           └──────────┘

┌───────┐                    ┌──────────┐
│Client │ ──5.JWT Token────→ │Gateway  │ ──6.验证Token────→ 业务服务
└───────┘                    └──────────┘
```

### 2.2 JWT Token结构

```json
// Header
{
  "alg": "RS256",
  "typ": "JWT",
  "kid": "key-2024-01"
}

// Payload (Access Token)
{
  "iss": "health-system",
  "sub": "12345",
  "aud": "health-api",
  "exp": 1704182400,
  "iat": 1704175200,
  "jti": "550e8400-e29b-41d4-a716-446655440000",
  "type": "access",
  "scopes": ["read", "write"],
  "roles": ["USER"]
}

// Payload (Refresh Token)
{
  "iss": "health-system",
  "sub": "12345",
  "exp": 1706767200,
  "iat": 1704175200,
  "jti": "660e8400-e29b-41d4-a716-446655440001",
  "type": "refresh"
}
```

### 2.3 Token配置

```yaml
jwt:
  secret: ${JWT_SECRET:your-256-bit-secret-key}
  access-token-expiration: 7200       # 2小时
  refresh-token-expiration: 604800    # 7天
  issuer: health-system
  audience: health-api
  algorithm: RS256
  public-key: classpath:keys/public.pem
  private-key: classpath:keys/private.pem
```

### 2.4 OAuth2.0集成

```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          wechat:
            client-id: ${WECHAT_APP_ID}
            client-secret: ${WECHAT_APP_SECRET}
            authorization-grant-type: authorization_code
            redirect-uri: ${WECHAT_REDIRECT_URI}
            scope: snsapi_userinfo
          alipay:
            client-id: ${ALIPAY_APP_ID}
            client-secret: ${ALIPAY_PRIVATE_KEY}
            authorization-grant-type: authorization_code
            redirect-uri: ${ALIPAY_REDIRECT_URI}
        provider:
          wechat:
            authorization-uri: https://open.weixin.qq.com/connect/qrconnect
            token-uri: https://api.weixin.qq.com/sns/oauth2/access_token
            user-info-uri: https://api.weixin.qq.com/sns/userinfo
```

## 3. RBAC权限模型

### 3.1 权限模型图

``┌─────────────┐       ┌─────────────┐       ┌─────────────┐
│    User     │       │    Role     │       │ Permission  │
│             │ 1   N │             │ N   M │             │
│ ┌─────────┐ │ ←──→ │ ┌─────────┐ │ ←──→ │ ┌─────────┐ │
│ │ id      │ │       │ │ id      │ │       │ │ id      │ │
│ │username │ │       │ │code     │ │       │ │code     │ │
│ │email    │ │       │ │name     │ │       │ │name     │ │
│ │status   │ │       │ │status   │ │       │ │resource │ │
│ └─────────┘ │       │ └─────────┘ │       │ │action   │ │
└─────────────┘       └─────────────┘       │ └─────────┘ │
                                            └─────────────┘

┌─────────────────────────────────────────────────────────────┐
│                        数据权限                               │
│  ┌────────────┐    ┌────────────┐    ┌────────────┐        │
│  │ 全部数据   │    │  本部门    │    │  仅本人    │        │
│  │ALL_DATA    │    │DEPT_DATA   │    │SELF_DATA   │        │
│  └────────────┘    └────────────┘    └────────────┘        │
└─────────────────────────────────────────────────────────────┘
```

### 3.2 角色定义

| 角色代码 | 角色名称 | 描述 | 权限范围 |
|----------|----------|------|----------|
| SUPER_ADMIN | 超级管理员 | 系统最高权限 | 全部 |
| ADMIN | 管理员 | 运营管理 | 全部业务数据 |
| DOCTOR | 医生 | 医疗服务 | 患者数据、健康数据 |
| PATIENT | 患者 | 普通用户 | 仅本人数据 |
| FAMILY | 家属 | 家庭成员 | 关联患者数据 |

### 3.3 权限定义

```sql
-- 权限表结构
CREATE TABLE sys_permission (
    id              BIGSERIAL PRIMARY KEY,
    parent_id       BIGINT DEFAULT 0,
    permission_code VARCHAR(100) NOT NULL UNIQUE,
    permission_name VARCHAR(100) NOT NULL,
    resource_type   VARCHAR(20), -- menu/button/api
    resource_path   VARCHAR(500),
    method          VARCHAR(10), -- GET/POST/PUT/DELETE
    sort_order      INT DEFAULT 0,
    status          SMALLINT DEFAULT 1,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 示例权限数据
INSERT INTO sys_permission (permission_code, permission_name, resource_type, resource_path, method) VALUES
-- 用户管理
('user:list', '用户列表', 'api', '/api/v1/users', 'GET'),
('user:view', '查看用户', 'api', '/api/v1/users/{id}', 'GET'),
('user:create', '创建用户', 'api', '/api/v1/users', 'POST'),
('user:update', '更新用户', 'api', '/api/v1/users/{id}', 'PUT'),
('user:delete', '删除用户', 'api', '/api/v1/users/{id}', 'DELETE'),
-- 患者管理
('patient:list', '患者列表', 'api', '/api/v1/patients', 'GET'),
('patient:view', '查看患者', 'api', '/api/v1/patients/{id}', 'GET'),
('patient:create', '创建患者', 'api', '/api/v1/patients', 'POST'),
('patient:update', '更新患者', 'api', '/api/v1/patients/{id}', 'PUT'),
-- 健康数据
('health-data:view', '查看健康数据', 'api', '/api/v1/health-data', 'GET'),
('health-data:create', '上报健康数据', 'api', '/api/v1/health-data', 'POST'),
-- 预警管理
('alert:list', '预警列表', 'api', '/api/v1/alert-records', 'GET'),
('alert:handle', '处理预警', 'api', '/api/v1/alert-records/{id}/handle', 'PUT'),
-- 系统管理
('system:config', '系统配置', 'api', '/api/v1/system/config', 'GET'),
('system:user', '用户管理', 'api', '/api/v1/system/users', 'GET'),
('system:role', '角色管理', 'api', '/api/v1/system/roles', 'GET');
```

### 3.4 权限检查实现

```java
@Component
public class PermissionChecker {

    @Autowired
    private RedisTemplate redisTemplate;

    public boolean hasPermission(Long userId, String permissionCode) {
        // 从缓存获取用户权限
        Set<String> permissions = getUserPermissions(userId);
        return permissions.contains(permissionCode);
    }

    public boolean hasAnyPermission(Long userId, String... permissionCodes) {
        Set<String> permissions = getUserPermissions(userId);
        return Arrays.stream(permissionCodes)
            .anyMatch(permissions::contains);
    }

    public boolean hasRole(Long userId, String roleCode) {
        Set<String> roles = getUserRoles(userId);
        return roles.contains(roleCode);
    }

    @SuppressWarnings("unchecked")
    private Set<String> getUserPermissions(Long userId) {
        String key = "health:user:permissions:" + userId;
        Set<String> permissions = (Set<String>) redisTemplate.opsForValue().get(key);
        if (permissions == null) {
            permissions = loadUserPermissionsFromDB(userId);
            redisTemplate.opsForValue().set(key, permissions, 1, TimeUnit.HOURS);
        }
        return permissions;
    }
}

// 注解方式
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@PreAuthorize("hasPermission(#userId, 'patient:view')")
public @interface RequirePermission {
    String value();
}

// 使用示例
@GetMapping("/patients/{id}")
@RequirePermission("patient:view")
public PatientInfo getPatient(@PathVariable Long id) {
    return patientService.getById(id);
}
```

## 4. 数据加密设计

### 4.1 加密算法选择

| 数据类型 | 加密算法 | 密钥长度 | 说明 |
|----------|----------|----------|------|
| 密码 | BCrypt | - | 单向加密，带盐 |
| 敏感字段 | AES-256 | 256位 | 对称加密 |
| Token签名 | RSA-2048/4096 | 2048/4096位 | 非对称加密 |
| 传输加密 | TLS 1.3 | - | HTTPS |
| 文件存储 | AES-256 | 256位 | MinIO服务端加密 |

### 4.2 密码加密

```java
@Component
public class PasswordEncoder {

    private static final int BCRYPT_ROUNDS = 12;

    public String encode(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(BCRYPT_ROUNDS));
    }

    public boolean matches(String rawPassword, String encodedPassword) {
        return BCrypt.checkpw(rawPassword, encodedPassword);
    }
}
```

### 4.3 敏感字段加密

```java
@Component
public class FieldEncryptor {

    private static final String ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final String TRANSFORMATION = "AES";
    private static final int KEY_SIZE = 256;
    private static final int IV_SIZE = 16;

    private final SecretKey secretKey;
    private final String base64Encoder;

    @PostConstruct
    public void init() {
        // 从配置读取密钥
        String keyStr = environment.getProperty("encrypt.field.key");
        byte[] keyBytes = Base64.getDecoder().decode(keyStr);
        this.secretKey = new SecretKeySpec(keyBytes, TRANSFORMATION);
    }

    public String encrypt(String plainText) {
        try {
            // 生成随机IV
            byte[] iv = new byte[IV_SIZE];
            SecureRandom random = new SecureRandom();
            random.nextBytes(iv);

            // 加密
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, new IvParameterSpec(iv));
            byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

            // 组合IV和密文
            byte[] combined = new byte[IV_SIZE + encrypted.length];
            System.arraycopy(iv, 0, combined, 0, IV_SIZE);
            System.arraycopy(encrypted, 0, combined, IV_SIZE, encrypted.length);

            return Base64.getEncoder().encodeToString(combined);
        } catch (Exception e) {
            throw new EncryptionException("字段加密失败", e);
        }
    }

    public String decrypt(String cipherText) {
        try {
            byte[] combined = Base64.getDecoder().decode(cipherText);

            // 分离IV和密文
            byte[] iv = new byte[IV_SIZE];
            byte[] encrypted = new byte[combined.length - IV_SIZE];
            System.arraycopy(combined, 0, iv, 0, IV_SIZE);
            System.arraycopy(combined, IV_SIZE, encrypted, 0, encrypted.length);

            // 解密
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, new IvParameterSpec(iv));
            byte[] decrypted = cipher.doFinal(encrypted);

            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new DecryptionException("字段解密失败", e);
        }
    }
}

// 使用示例
@Entity
@Table(name = "pat_patient")
public class Patient {
    private String idCard;

    public void setIdCard(String idCard) {
        this.idCard = fieldEncryptor.encrypt(idCard);
    }

    public String getIdCard() {
        return fieldEncryptor.decrypt(this.idCard);
    }
}
```

### 4.4 数据脱敏

```java
@Component
public class DataMasking {

    // 手机号脱敏: 138****8000
    public String maskPhone(String phone) {
        if (phone == null || phone.length() != 11) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }

    // 身份证脱敏: 110101********1234
    public String maskIdCard(String idCard) {
        if (idCard == null || idCard.length() != 18) {
            return idCard;
        }
        return idCard.substring(0, 6) + "********" + idCard.substring(14);
    }

    // 姓名脱敏: 张*
    public String maskName(String name) {
        if (name == null || name.isEmpty()) {
            return name;
        }
        if (name.length() == 1) {
            return "*";
        }
        return name.charAt(0) + "*".repeat(name.length() - 1);
    }

    // 邮箱脱敏: z***@example.com
    public String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return email;
        }
        String[] parts = email.split("@");
        String name = parts[0];
        if (name.length() <= 1) {
            return "*" + "@" + parts[1];
        }
        return name.charAt(0) + "***@" + parts[1];
    }
}

// 注解方式
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface Mask {
    MaskType type() default MaskType.PHONE;
}

public enum MaskType {
    PHONE, ID_CARD, NAME, EMAIL, ADDRESS
}

// 使用
public class PatientDTO {
    @Mask(MaskType.PHONE)
    private String phone;

    @Mask(MaskType.ID_CARD)
    private String idCard;
}
```

## 5. API限流设计

### 5.1 限流策略

| 限流类型 | 限制 | 说明 |
|----------|------|------|
| 用户限流 | 100 req/min | 普通用户 |
| VIP限流 | 500 req/min | VIP用户 |
| IP限流 | 200 req/min | 单IP限制 |
| 接口限流 | 按接口配置 | 特殊接口 |

### 5.2 限流实现

```java
@Component
public class RateLimiter {

    @Autowired
    private RedisTemplate redisTemplate;

    private static final String LIMIT_PREFIX = "health:limit:";

    public boolean allowRequest(String key, int maxRequests, int windowSeconds) {
        String redisKey = LIMIT_PREFIX + key;
        long currentTime = System.currentTimeMillis();
        long windowStart = currentTime - windowSeconds * 1000L;

        // 使用Lua脚本保证原子性
        DefaultRedisScript<Long> script = new DefaultRedisScript<>(
            "local key = KEYS[1]\n" +
            "local window = tonumber(ARGV[1])\n" +
            "local now = tonumber(ARGV[2])\n" +
            "local limit = tonumber(ARGV[3])\n" +
            "redis.call('zremrangebyscore', key, '-inf', window)\n" +
            "local count = redis.call('zcard', key)\n" +
            "if count < limit then\n" +
            "  redis.call('zadd', key, now, now)\n" +
            "  redis.call('expire', key, window / 1000)\n" +
            "  return 1\n" +
            "else\n" +
            "  return 0\n" +
            "end",
            Long.class
        );

        Long result = redisTemplate.execute(
            script,
            Collections.singletonList(redisKey),
            String.valueOf(windowStart),
            String.valueOf(currentTime),
            String.valueOf(maxRequests)
        );

        return result != null && result == 1L;
    }
}

// 拦截器
@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    @Autowired
    private RateLimiter rateLimiter;

    @Override
    public boolean preHandle(HttpServletRequest request,
                           HttpServletResponse response,
                           Object handler) {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        RateLimit rateLimit = handlerMethod.getMethodAnnotation(RateLimit.class);

        if (rateLimit != null) {
            String key = getLimitKey(request, rateLimit);
            boolean allowed = rateLimiter.allowRequest(
                key,
                rateLimit.value(),
                rateLimit.window()
            );

            if (!allowed) {
                response.setStatus(429);
                response.setContentType("application/json");
                try {
                    response.getWriter().write("{\"code\":1031,\"message\":\"请求过于频繁\"}");
                } catch (IOException e) {
                    // ignore
                }
                return false;
            }
        }

        return true;
    }

    private String getLimitKey(HttpServletRequest request, RateLimit rateLimit) {
        switch (rateLimit.type()) {
            case USER:
                return "user:" + getUserId(request);
            case IP:
                return "ip:" + getClientIP(request);
            case GLOBAL:
                return "global";
            default:
                return "ip:" + getClientIP(request);
        }
    }
}
```

## 6. 安全审计

### 6.1 审计日志

```sql
-- 审计日志表
CREATE TABLE sec_audit_log (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT,
    username        VARCHAR(50),
    operation       VARCHAR(50) NOT NULL,  -- LOGIN/CREATE/UPDATE/DELETE/EXPORT
    resource_type   VARCHAR(50),            -- USER/PATIENT/HEALTH_DATA/ALERT
    resource_id     VARCHAR(100),
    request_method  VARCHAR(10),
    request_uri     VARCHAR(500),
    request_params  TEXT,
    client_ip       VARCHAR(50),
    user_agent      VARCHAR(500),
    status          VARCHAR(20),            -- SUCCESS/FAILED
    error_message   TEXT,
    duration        INT,                   -- 毫秒
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_audit_user ON sec_audit_log(user_id, created_at);
CREATE INDEX idx_audit_resource ON sec_audit_log(resource_type, resource_id);
CREATE INDEX idx_audit_operation ON sec_audit_log(operation, created_at);
```

### 6.2 审计日志记录

```java
@Aspect
@Component
public class AuditLogAspect {

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Around("@annotation(auditLog)")
    public Object logAudit(ProceedingJoinPoint joinPoint, AuditLog auditLog) throws Throwable {
        HttpServletRequest request = ((ServletRequestAttributes)
            RequestContextHolder.getRequestAttributes()).getRequest();

        long startTime = System.currentTimeMillis();
        AuditLogEntity log = new AuditLogEntity();
        log.setOperation(auditLog.operation());
        log.setResourceType(auditLog.resourceType());
        log.setRequestMethod(request.getMethod());
        log.setRequestUri(request.getRequestURI());
        log.setClientIP(getClientIP(request));
        log.setUserAgent(request.getHeader("User-Agent"));

        try {
            Object result = joinPoint.proceed();
            log.setStatus("SUCCESS");
            log.setDuration((int)(System.currentTimeMillis() - startTime));
            return result;
        } catch (Exception e) {
            log.setStatus("FAILED");
            log.setErrorMessage(e.getMessage());
            log.setDuration((int)(System.currentTimeMillis() - startTime));
            throw e;
        } finally {
            // 异步保存日志
            auditLogRepository.save(log);
        }
    }
}

// 使用
@PostMapping("/patients")
@AuditLog(operation = "CREATE", resourceType = "PATIENT")
public PatientDTO createPatient(@RequestBody CreatePatientRequest request) {
    // ...
}
```

### 6.3 异常检测

```java
@Component
public class SecurityMonitor {

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private NotificationService notificationService;

    // 检测暴力破解
    public void checkBruteForce(String username, String clientIP) {
        String failKey = "security:login:fail:" + clientIP;
        String failCount = redisTemplate.opsForValue().get(failKey);

        if (failCount != null && Integer.parseInt(failCount) >= 5) {
            // 锁定IP
            redisTemplate.opsForValue().set("security:block:ip:" + clientIP, "1", 1, TimeUnit.HOURS);

            // 发送告警
            notificationService.sendSecurityAlert("检测到暴力破解攻击", Map.of(
                "username", username,
                "ip", clientIP
            ));
        }
    }

    // 检测异常访问
    public void checkAbnormalAccess(Long userId, String operation) {
        String key = "security:access:" + userId + ":" + operation;
        Long count = redisTemplate.opsForValue().increment(key);

        if (count == 1) {
            redisTemplate.expire(key, 1, TimeUnit.MINUTES);
        }

        if (count > 100) {
            // 1分钟内超过100次操作
            notificationService.sendSecurityAlert("检测到异常访问", Map.of(
                "userId", userId,
                "operation", operation,
                "count", count
            ));
        }
    }
}
```

## 7. HTTPS配置

### 7.1 TLS配置

```yaml
server:
  port: 8443
  ssl:
    enabled: true
    key-store: classpath:keystore.p12
    key-store-password: ${SSL_KEY_STORE_PASSWORD}
    key-store-type: PKCS12
    key-alias: health-system
    trust-store: classpath:truststore.jks
    trust-store-password: ${SSL_TRUST_STORE_PASSWORD}
    protocol: TLSv1.3
    enabled-protocols:
      - TLSv1.3
      - TLSv1.2
    ciphers:
      - TLS_AES_256_GCM_SHA384
      - TLS_CHACHA20_POLY1305_SHA256
      - TLS_AES_128_GCM_SHA256
```

### 7.2 HTTP重定向HTTPS

```java
@Configuration
public class HttpsRedirectConfig {

    @Bean
    public ServletWebServerFactory servletContainer() {
        TomcatServletWebServerFactory tomcat = new TomcatServletWebServerFactory() {
            @Override
            protected void postProcessContext(Context context) {
                SecurityConstraint securityConstraint = new SecurityConstraint();
                securityConstraint.setUserConstraint("CONFIDENTIAL");
                SecurityCollection collection = new SecurityCollection();
                collection.addPattern("/*");
                securityConstraint.addCollection(collection);
                context.addConstraint(securityConstraint);
            }
        };

        tomcat.addAdditionalTomcatConnectors(redirectConnector());
        return tomcat;
    }

    private Connector redirectConnector() {
        Connector connector = new Connector("org.apache.coyote.http11.Http11NioProtocol");
        connector.setScheme("http");
        connector.setPort(8080);
        connector.setSecure(false);
        connector.setRedirectPort(8443);
        return connector;
    }
}
```

## 8. 安全配置清单

### 8.1 Spring Security配置

```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // CSRF禁用（使用JWT）
            .csrf(csrf -> csrf.disable())

            // CORS配置
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // Session管理（无状态）
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // 异常处理
            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(new JwtAuthenticationEntryPoint())
                .accessDeniedHandler(new JwtAccessDeniedHandler())
            )

            // 授权配置
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/v1/auth/**").permitAll()
                .requestMatchers("/api/v1/health").permitAll()
                .requestMatchers("/actuator/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )

            // JWT过滤器
            .addFilterBefore(jwtAuthenticationFilter(),
                           UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList(
            "https://app.health.com",
            "https://admin.health.com"
        ));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
```

### 8.2 密码策略

```java
@Component
public class PasswordValidator {

    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
        "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$"
    );

    public void validate(String password) {
        if (password == null) {
            throw new PasswordException("密码不能为空");
        }
        if (password.length() < 8) {
            throw new PasswordException("密码长度不能少于8位");
        }
        if (password.length() > 20) {
            throw new PasswordException("密码长度不能超过20位");
        }
        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            throw new PasswordException(
                "密码必须包含大小写字母、数字和特殊字符"
            );
        }
    }
}
```

### 8.3 敏感词过滤

```java
@Component
public class SensitiveWordFilter {

    private final Set<String> sensitiveWords = new HashSet<>();

    @PostConstruct
    public void init() {
        // 加载敏感词库
        loadSensitiveWords();
    }

    public String filter(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        String result = text;
        for (String word : sensitiveWords) {
            result = result.replaceAll(
                Pattern.quote(word),
                "*".repeat(word.length())
            );
        }
        return result;
    }

    public boolean contains(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        for (String word : sensitiveWords) {
            if (text.contains(word)) {
                return true;
            }
        }
        return false;
    }
}
```

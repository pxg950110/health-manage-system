# 权限架构评估报告

**评估日期**: 2026-03-09 16:38
**项目**: 智慧健康管理系统
**评估人**: AI 主指挥官

---

## 1. 当前权限架构分析

### 1.1 SecurityConfig.java 评估

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)        // ❌ CSRF 已禁用
            .cors(AbstractHttpConfigurer::disable)        // ❌ CORS 已禁用
            .securityContext(security -> security.disable())  // ❌ 安全上下文已禁用
            .sessionManagement(session -> session.disable())  // ❌ Session 已禁用
            .authorizeHttpRequests(auth -> auth
                .anyRequest().permitAll()                 // ❌ 所有请求都允许
            );

        return http.build();
    }
}
```

### 1.2 评估结论

| 项目 | 状态 | 说明 |
|------|------|------|
| **权限控制** | ⚠️ **缺失** | 所有 API 都是公开的 |
| **CSRF 保护** | ⚠️ **禁用** | 存在 CSRF 攻击风险 |
| **CORS 配置** | ⚠️ **禁用** | 缺少跨域保护 |
| **会话管理** | ℹ️ **无状态** | 使用 JWT，无需 Session |
| **认证机制** | ✅ **已有** | JWT Token 验证（在 Gateway） |

**严重性**: 🔴 **高**

**影响**:
- 任何用户都可以访问任何 API
- 缺少权限控制
- 数据安全风险

---

## 2. 认证流程分析

### 2.1 当前认证流程

```
[客户端]
   ↓
[API Gateway] ← JwtAuthenticationFilter 验证 Token
   ↓
[添加请求头: X-User-Id, X-Username]
   ↓
[微服务] ← UserContextFilter 提取用户信息
   ↓
[业务逻辑]
```

### 2.2 问题

- ✅ 认证机制正常工作
- ❌ 缺少权限检查（Authorization）
- ❌ 所有用户权限相同

---

## 3. 建议的权限架构

### 3.1 RBAC 模型

```
用户 (User)
   ↓ N:M
角色 (Role)
   ↓ N:M
权限 (Permission)
   ↓ 1:N
资源 (Resource)
```

### 3.2 数据库设计

#### users 表（已存在）
```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE,
    hashed_password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100),
    role VARCHAR(20) DEFAULT 'user',  -- 新增字段
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

#### roles 表（新增）
```sql
CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) UNIQUE NOT NULL,
    description VARCHAR(200),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 初始化角色
INSERT INTO roles (name, description) VALUES
('user', '普通用户'),
('admin', '管理员');
```

#### permissions 表（新增）
```sql
CREATE TABLE permissions (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL,
    resource VARCHAR(50) NOT NULL,
    action VARCHAR(20) NOT NULL,
    description VARCHAR(200),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 初始化权限
INSERT INTO permissions (name, resource, action) VALUES
('patient:view', 'patient', 'view'),
('patient:create', 'patient', 'create'),
('patient:edit', 'patient', 'edit'),
('patient:delete', 'patient', 'delete'),
('health_record:view', 'health_record', 'view'),
('health_record:create', 'health_record', 'create'),
('system:manage', 'system', 'manage'),
('approval:review', 'approval', 'review');
```

#### role_permissions 表（新增）
```sql
CREATE TABLE role_permissions (
    role_id BIGINT REFERENCES roles(id),
    permission_id BIGINT REFERENCES permissions(id),
    PRIMARY KEY (role_id, permission_id)
);

-- 分配权限
-- 普通用户权限
INSERT INTO role_permissions (role_id, permission_id) VALUES
(1, 1), (1, 2), (1, 3),  -- patient: view, create, edit
(1, 5), (1, 6);          -- health_record: view, create

-- 管理员权限（全部）
INSERT INTO role_permissions (role_id, permission_id)
SELECT 2, id FROM permissions;
```

---

## 4. 实施方案

### 4.1 修改 SecurityConfig

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .securityContext(security -> security.disable())
            .sessionManagement(session -> session.disable())
            .authorizeHttpRequests(auth -> auth
                // 公开接口
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                
                // 管理员接口
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/approval/**").hasRole("ADMIN")
                
                // 其他接口需要认证
                .anyRequest().authenticated()
            )
            .addFilterBefore(new JwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
    
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:3000"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
```

### 4.2 权限注解

```java
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@PreAuthorize("hasRole('ADMIN')")
public @interface RequireAdmin {
}

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
public @interface RequireUser {
}
```

### 4.3 使用示例

```java
@RestController
@RequestMapping("/api/patients")
public class PatientController {

    @GetMapping
    @RequireUser
    public Result<List<Patient>> list() {
        // 所有用户都可以查看
    }
    
    @PostMapping
    @RequireUser
    public Result<Patient> create(@RequestBody Patient patient) {
        // 所有用户都可以创建
    }
    
    @DeleteMapping("/{id}")
    @RequireAdmin
    public Result<Void> delete(@PathVariable Long id) {
        // 只有管理员可以删除
    }
}
```

---

## 5. 审批流程设计

### 5.1 审批表

```sql
CREATE TABLE approvals (
    id BIGSERIAL PRIMARY KEY,
    type VARCHAR(50) NOT NULL,          -- 审批类型
    target_id BIGINT NOT NULL,          -- 目标ID
    target_type VARCHAR(50) NOT NULL,   -- 目标类型
    requester_id BIGINT NOT NULL,       -- 申请人ID
    approver_id BIGINT,                 -- 审批人ID
    status VARCHAR(20) NOT NULL,        -- PENDING, APPROVED, REJECTED
    comment TEXT,                        -- 审批意见
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 5.2 审批流程

```
[用户提交] 
   ↓
[创建审批记录 (status=PENDING)]
   ↓
[管理员审批]
   ↓
[更新状态 (APPROVED/REJECTED)]
   ↓
[执行操作 / 拒绝]
```

### 5.3 审批接口

```java
@RestController
@RequestMapping("/api/approvals")
public class ApprovalController {

    @PostMapping
    @RequireUser
    public Result<Approval> submit(@RequestBody ApprovalRequest request) {
        // 提交审批
    }
    
    @GetMapping("/pending")
    @RequireAdmin
    public Result<List<Approval>> listPending() {
        // 查看待审批列表
    }
    
    @PostMapping("/{id}/approve")
    @RequireAdmin
    public Result<Approval> approve(@PathVariable Long id, @RequestBody ApprovalDecision decision) {
        // 审批通过
    }
    
    @PostMapping("/{id}/reject")
    @RequireAdmin
    public Result<Approval> reject(@PathVariable Long id, @RequestBody ApprovalDecision decision) {
        // 审批拒绝
    }
}
```

---

## 6. 实施步骤

### 6.1 第一阶段：权限基础（P0）
- [ ] 创建角色和权限表
- [ ] 修改 SecurityConfig
- [ ] 实现权限注解
- [ ] 为现有用户分配角色
- [ ] 测试验证

### 6.2 第二阶段：权限细化（P1）
- [ ] 实现细粒度权限控制
- [ ] 添加数据权限（只能访问自己的数据）
- [ ] 权限管理界面
- [ ] 审计日志

### 6.3 第三阶段：审批流程（P1）
- [ ] 创建审批表
- [ ] 实现审批接口
- [ ] 审批工作流
- [ ] 通知机制

---

## 7. 风险评估

### 7.1 当前风险

| 风险 | 严重性 | 影响 |
|------|--------|------|
| 无权限控制 | 🔴 高 | 数据泄露、越权操作 |
| CSRF 禁用 | 🟡 中 | CSRF 攻击 |
| CORS 禁用 | 🟡 中 | 跨域攻击 |

### 7.2 修复后风险

| 风险 | 严重性 | 影响 |
|------|--------|------|
| 权限配置错误 | 🟡 中 | 功能异常 |
| 性能影响 | 🟢 低 | 权限检查开销 |

---

## 8. 建议

### 8.1 立即执行（P0）
1. ✅ 创建角色权限表
2. ✅ 修改 SecurityConfig
3. ✅ 实现基础权限控制
4. ✅ 为用户分配角色

### 8.2 后续优化（P1）
1. 细粒度权限控制
2. 数据权限
3. 审批流程
4. 审计日志

---

## 9. 预估工作量

| 任务 | 工时 | 负责人 |
|------|------|--------|
| 数据库设计 | 0.5天 | 后端开发 |
| Security 修改 | 1天 | 后端开发 |
| 权限注解实现 | 1天 | 后端开发 |
| 审批流程实现 | 2天 | 后端开发 |
| 测试 | 1天 | 测试工程师 |
| **总计** | **5.5天** | - |

---

**评估结论**: 
- 当前权限控制严重缺失
- 需要立即实施 RBAC 权限模型
- 建议先实现基础权限，再逐步完善

**文档版本**: v1.0
**创建时间**: 2026-03-09 16:38

# 服务命名分析报告

## 当前服务清单

| 序号 | 服务目录 | Artifact ID | 包名 | 端口 | 启动类 | 命名状态 |
|------|----------|-------------|------|------|--------|----------|
| 1 | `api-gateway` | `api-gateway` | `com.health.gateway` | 8080 | `GatewayApplication` | ⚠️ 不符合标准 |
| 2 | `auth-service` | `auth-service` | `com.health.auth` | 8081 | `AuthApplication` | ⚠️ 不符合标准 |
| 3 | `user-service` | `user-service` | `com.health.user` | 8082 | `UserApplication` | ⚠️ 不符合标准 |
| 4 | `health-service` | `health-service` | `com.health.health` | 8083 | `HealthApplication` | ❌ 包名错误 |
| 5 | `questionnaire-service` | `questionnaire-service` | `com.health.questionnaire` | 8084 | `QuestionnaireApplication` | ⚠️ 不符合标准 |
| 6 | `health-common` | `health-common` | `com.health.health.common` | N/A | N/A | ❌ 包名错误 |

---

## 问题详情

### 1. health-service 包名错误 ❌

**问题**: 包名 `com.health.health` 存在重复单词

**影响**:
- 所有引用 health-common 的代码需要更新
- 代码可读性差
- 不符合 Java 命名规范

**修复方案**:
```
com.health.health → com.health.data
```

**影响范围**:
- `services/health-service/src/main/java/com/health/` 下所有类
- 依赖 health-service 的其他服务

---

### 2. health-common 包名错误 ❌

**问题**: 包名 `com.health.health.common` 存在重复单词

**影响**:
- 所有业务服务都依赖 health-common
- 所有导入语句需要更新
- Maven 依赖引用需要更新

**修复方案**:
```
com.health.health.common → com.health.common
```

**影响范围**:
- 所有业务服务
- `services/health-common/src/main/java/com/health/health/common/` 下所有类

---

### 3. api-gateway 命名不一致 ⚠️

**问题**: 缺少 `health-` 前缀

**修复方案**:
```
api-gateway → health-gateway
```

**影响**:
- Maven 模块名
- 依赖引用（如果有）
- Docker 配置
- 启动脚本

---

### 4. auth-service 命名不一致 ⚠️

**问题**: 缺少 `health-` 前缀

**修复方案**:
```
auth-service → health-auth-service
```

---

### 5. user-service 命名不一致 ⚠️

**问题**: 缺少 `health-` 前缀

**修复方案**:
```
user-service → health-user-service
```

---

### 6. questionnaire-service 命名不一致 ⚠️

**问题**: 缺少 `health-` 前缀

**修复方案**:
```
questionnaire-service → health-questionnaire-service
```

---

## 命名标准

### 模块命名
- **格式**: `health-{service-name}`
- **示例**: `health-user-service`, `health-gateway`

### 包命名
- **格式**: `com.health.{service-context}`
- **示例**: `com.health.user`, `com.health.gateway`

### 端口分配
- **起始端口**: 8080
- **递增规则**: 按服务重要性 +1

---

## 修复优先级

### P0 - 立即修复（阻塞性问题）
1. ✅ `health-common`: `com.health.health.common` → `com.health.common`
2. ✅ `health-service`: `com.health.health` → `com.health.data`

### P1 - 高优先级（一致性问题）
3. `api-gateway` → `health-gateway`

### P2 - 中优先级（一致性问题）
4. `auth-service` → `health-auth-service`
5. `user-service` → `health-user-service`
6. `health-service` → `health-data-service`
7. `questionnaire-service` → `health-questionnaire-service`

---

## 依赖关系图

```
health-common (com.health.common)
    ↓
    ├── api-gateway (com.health.gateway)
    ├── auth-service (com.health.auth)
    ├── user-service (com.health.user)
    ├── health-service (com.health.data)
    └── questionnaire-service (com.health.questionnaire)
```

---

## 修复命令参考

### 重命名目录
```powershell
# Windows PowerShell
Rename-Item -Path "services\api-gateway" -NewName "health-gateway"
```

### 更新 pom.xml
```xml
<!-- 修改前 -->
<artifactId>api-gateway</artifactId>

<!-- 修改后 -->
<artifactId>health-gateway</artifactId>
```

### 更新父模块引用
```xml
<!-- services/pom.xml -->
<modules>
    <module>health-gateway</module>  <!-- 原 api-gateway -->
    <module>health-auth-service</module>  <!-- 原 auth-service -->
    <module>health-user-service</module>  <!-- 原 user-service -->
    <module>health-data-service</module>  <!-- 原 health-service -->
    <module>health-questionnaire-service</module>  <!-- 原 questionnaire-service -->
</modules>
```

### 更新依赖引用
```xml
<!-- 其他服务引用 health-common 时 -->
<dependency>
    <groupId>com.health</groupId>
    <artifactId>health-common</artifactId>
</dependency>
```

---

## 测试验证

修复完成后需要执行以下测试：

1. ✅ 编译所有服务
   ```bash
   mvn clean compile
   ```

2. ✅ 运行单元测试
   ```bash
   mvn test
   ```

3. ✅ 本地启动所有服务
   ```bash
   ./scripts/start-all-local.bat
   ```

4. ✅ 验证服务注册到 Nacos
   ```bash
   curl http://localhost:30848/nacos/v1/ns/instance/list?serviceName=*
   ```

5. ✅ 验证 API 请求
   ```bash
   curl http://localhost:8080/api/v1/auth/login
   ```

---

## 相关文档

- [服务命名统一标准](SERVICE_NAMING_STANDARDS.md)
- [环境配置指南](ENVIRONMENT_SETUP.md)
- [Common模块迁移指南](COMMON_TO_HEALTH_COMMON.md)

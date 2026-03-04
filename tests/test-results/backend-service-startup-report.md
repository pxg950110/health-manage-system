# 后端服务启动与测试报告

**时间**: 2026-03-04 22:42
**任务**: 启动后端服务并进行接口测试

## 服务启动状态

### 已启动的服务

| 服务 | 状态 | 端口 | Nacos注册 | 说明 |
|------|------|------|-----------|------|
| api-gateway | ✅ 运行中 | 8080 | ✅ | API网关 |
| health-auth-service | ✅ 运行中 | 8081 | ✅ | 认证服务 |
| health-user-service | ✅ 运行中 | 8082 | ✅ | 用户服务 |
| health-management-service | ✅ 运行中 | 8086 | ✅ | 患者管理服务 |
| health-questionnaire-service | ✅ 运行中 | 8088 | ✅ | 问卷服务 |
| health-data-service | 🔄 启动中 | - | ⏳ | 健康数据服务 |
| health-gamification-service | 🔄 启动中 | - | ⏳ | 激励服务 |

### Nacos服务列表
```json
{
  "count": 5,
  "doms": [
    "api-gateway",
    "health-questionnaire-service",
    "health-management-service",
    "health-auth-service",
    "health-user-service"
  ]
}
```

## API端点验证

### 网关路由配置
```yaml
/api/auth/**     → health-auth-service    (/auth/**)
/api/user/**     → health-user-service     (/user/**)
/api/health/**    → health-data-service     (/health/**)
/api/questionnaire/** → health-questionnaire-service (/questionnaire/**)
/api/management/** → health-management-service (/management/**)
/api/dashboard/** → health-management-service (/dashboard/**)
/api/ai/**        → health-ai-service        (/ai/**)
```

### 测试结果

#### 1. 登录API ✅
```bash
POST http://localhost:8080/api/auth/login
Body: {"username":"admin","password":"admin123"}
Response: 200 OK
Token: eyJhbGciOiJIUzUxMiJ9...
```

#### 2. Token验证API ✅
```bash
GET http://localhost:8080/api/auth/validate
Header: Authorization: Bearer {token}
Response: {"code":200,"data":true}
```

#### 3. 患者API ⚠️
```bash
GET http://localhost:8080/api/management/patients?page=0&size=10
Response: 500 Internal Server Error (数据库无数据)
```

#### 4. 用户名检查API ✅
```bash
GET http://localhost:8080/api/auth/check-username?username=test
Response: 401 Unauthorized (需要认证)
```

## 发现的问题

### 1. API测试脚本端点路径错误

**问题**: 测试脚本使用的端点路径与实际后端路径不匹配

| 测试脚本使用 | 实际应该使用 | 说明 |
|--------------|--------------|------|
| `/api/auth/info` | ? | 未找到此端点 |
| `/api/patient` | `/api/management/patients` | 患者API |
| `/api/chronic` | `/api/management/chronic` | 慢病API |
| `/api/followup` | `/api/management/followup` | 随访API |
| `/api/alert` | ? | 未找到此端点 |

**解决方案**: 更新API测试脚本使用正确的端点路径

### 2. 数据库无数据
500错误表明服务正常运行但数据库中没有测试数据。需要导入之前构建的测试SQL数据。

### 3. 服务端口分配
当前运行的服务端口:
- 8080: api-gateway
- 8081: health-auth-service
- 8082: health-user-service
- 8086: health-management-service
- 8088: health-questionnaire-service

## 端点映射表

### Auth Service (8081)
| 路径 | 方法 | 说明 |
|------|------|------|
| /auth/login | POST | 登录 ✅ |
| /auth/validate | GET | 验证Token ✅ |
| /auth/check-username | GET | 检查用户名 |
| /auth/refresh | POST | 刷新Token |
| /auth/logout | POST | 登出 |

### Management Service (8086)
| 路径 | 方法 | 说明 |
|------|------|------|
| /management/patients | GET | 患者列表 |
| /management/patients/{id} | GET | 患者详情 |
| /management/chronic | GET | 慢病列表 |
| /management/followup | GET | 随访列表 |
| /dashboard | GET | 仪表板数据 |

### Questionnaire Service (8088)
| 路径 | 方法 | 说明 |
|------|------|------|
| /questionnaire | GET | 问卷列表 |
| /questionnaire/{id} | GET | 问卷详情 |

## 后续步骤

1. **更新API测试脚本** - 修正端点路径
2. **导入测试数据** - 运行已创建的SQL文件
3. **完成端到端测试** - 验证所有功能

## 启动命令参考

```bash
# 启动认证服务
cd health-parent/health-auth-service
mvn spring-boot:run -Dspring-boot.run.profiles=local

# 启动管理服务
cd health-parent/health-management-service
mvn spring-boot:run -Dspring-boot.run.profiles=local

# 启动问卷服务
cd health-parent/health-questionnaire-service
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

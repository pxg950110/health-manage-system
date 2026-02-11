# API 集成测试指南

## 概述

本文档描述了健康管理系统API集成测试的测试用例和测试方法。

## 测试环境

- 基础URL: `http://localhost:8080`
- 认证方式: JWT Bearer Token
- 内容类型: `application/json`

## 测试前准备

### 1. 启动服务

```bash
# 启动所有微服务
docker-compose up -d

# 或单独启动各服务
cd services/auth-service && mvn spring-boot:run
cd services/user-service && mvn spring-boot:run
cd services/health-service && mvn spring-boot:run
cd services/ai-service && mvn spring-boot:run
cd services/questionnaire-service && mvn spring-boot:run
cd services/api-gateway && mvn spring-boot:run
```

### 2. 准备测试数据

- 测试用户: `testuser`
- 测试密码: `password123`
- 测试邮箱: `test@example.com`

## 认证服务 API 测试

### 1. 用户注册

**请求**
```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "newuser",
  "email": "newuser@example.com",
  "password": "password123"
}
```

**预期响应 (200 OK)**
```json
{
  "code": 200,
  "message": "注册成功",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresIn": 86400,
    "userId": 1,
    "username": "newuser",
    "email": "newuser@example.com"
  }
}
```

**测试用例**
| 用例ID | 描述 | 输入 | 预期结果 |
|--------|------|------|----------|
| AUTH-001 | 正常注册 | 有效用户名、邮箱、密码 | 200 OK, 返回Token |
| AUTH-002 | 用户名已存在 | 重复用户名 | 400 Bad Request, 错误提示 |
| AUTH-003 | 邮箱已存在 | 重复邮箱 | 400 Bad Request, 错误提示 |
| AUTH-004 | 密码太短 | 密码长度<6 | 400 Bad Request, 验证失败 |
| AUTH-005 | 缺少必填字段 | 缺少username | 400 Bad Request, 验证失败 |

### 2. 用户登录

**请求**
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "testuser",
  "password": "password123"
}
```

**预期响应 (200 OK)**
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresIn": 86400,
    "userId": 1,
    "username": "testuser",
    "email": "test@example.com"
  }
}
```

**测试用例**
| 用例ID | 描述 | 输入 | 预期结果 |
|--------|------|------|----------|
| AUTH-006 | 正常登录 | 正确的用户名和密码 | 200 OK, 返回Token |
| AUTH-007 | 用户名不存在 | 不存在的用户名 | 400 Bad Request, 错误提示 |
| AUTH-008 | 密码错误 | 错误的密码 | 400 Bad Request, 错误提示 |
| AUTH-009 | 账户被禁用 | 被禁用的账户 | 400 Bad Request, 错误提示 |
| AUTH-010 | 缺少用户名 | 缺少username | 400 Bad Request, 验证失败 |

### 3. 刷新Token

**请求**
```http
POST /api/auth/refresh
Content-Type: application/json

{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**预期响应 (200 OK)**
```json
{
  "code": 200,
  "message": "Token刷新成功",
  "data": {
    "accessToken": "新的accessToken",
    "refreshToken": "新的refreshToken",
    "tokenType": "Bearer",
    "expiresIn": 86400
  }
}
```

**测试用例**
| 用例ID | 描述 | 输入 | 预期结果 |
|--------|------|------|----------|
| AUTH-011 | 正常刷新 | 有效的refreshToken | 200 OK, 返回新Token |
| AUTH-012 | Token已撤销 | 已撤销的token | 400 Bad Request, 错误提示 |
| AUTH-013 | Token已过期 | 过期的token | 400 Bad Request, 错误提示 |
| AUTH-014 | 无效Token | 无效的token | 400 Bad Request, 错误提示 |

### 4. 验证Token

**请求**
```http
GET /api/auth/validate
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**预期响应 (200 OK)**
```json
{
  "code": 200,
  "message": "success",
  "data": true
}
```

**测试用例**
| 用例ID | 描述 | 输入 | 预期结果 |
|--------|------|------|----------|
| AUTH-015 | 有效Token | 有效accessToken | 200 OK, data=true |
| AUTH-016 | 无效Token | 无效token | 200 OK, data=false |
| AUTH-017 | 无Authorization头 | 缺少header | 200 OK, data=false |

### 5. 修改密码

**请求**
```http
POST /api/auth/change-password
Authorization: Bearer <access_token>
Content-Type: application/json

{
  "oldPassword": "password123",
  "newPassword": "newpassword123",
  "confirmPassword": "newpassword123"
}
```

**预期响应 (200 OK)**
```json
{
  "code": 200,
  "message": "密码修改成功",
  "data": null
}
```

**测试用例**
| 用例ID | 描述 | 输入 | 预期结果 |
|--------|------|------|----------|
| AUTH-018 | 正常修改密码 | 正确的旧密码，新密码一致 | 200 OK |
| AUTH-019 | 旧密码错误 | 错误的旧密码 | 400 Bad Request |
| AUTH-020 | 新密码不一致 | newPassword != confirmPassword | 400 Bad Request |
| AUTH-021 | 新密码与旧密码相同 | newPassword == oldPassword | 400 Bad Request |
| AUTH-022 | 新密码太短 | 长度<6 | 400 Bad Request |

### 6. 登出

**请求**
```http
POST /api/auth/logout
Authorization: Bearer <access_token>
Content-Type: application/json

{
  "refreshToken": "refresh_token_value"
}
```

**预期响应 (200 OK)**
```json
{
  "code": 200,
  "message": "登出成功",
  "data": null
}
```

## 用户服务 API 测试

### 1. 获取用户资料

**请求**
```http
GET /api/user/profile
Authorization: Bearer <access_token>
```

**预期响应 (200 OK)**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "userId": 1,
    "username": "testuser",
    "email": "test@example.com",
    "isActive": true,
    "avatarUrl": "https://example.com/avatar.jpg",
    "createdAt": "2024-01-01T00:00:00",
    "preferences": {
      "theme": "light",
      "language": "zh"
    }
  }
}
```

**测试用例**
| 用例ID | 描述 | 输入 | 预期结果 |
|--------|------|------|----------|
| USER-001 | 正常获取 | 有效Token | 200 OK, 返回用户信息 |
| USER-002 | 无效Token | 无效Token | 401 Unauthorized |

### 2. 更新用户资料

**请求**
```http
PUT /api/user/profile
Authorization: Bearer <access_token>
Content-Type: application/json

{
  "email": "newemail@example.com",
  "preferences": {
    "theme": "dark"
  }
}
```

**测试用例**
| 用例ID | 描述 | 输入 | 预期结果 |
|--------|------|------|----------|
| USER-003 | 正常更新 | 有效数据 | 200 OK |
| USER-004 | 邮箱格式错误 | 无效邮箱 | 400 Bad Request |
| USER-005 | 邮箱已被使用 | 其他用户邮箱 | 400 Bad Request |

### 3. 上传头像

**请求**
```http
POST /api/file/upload-avatar
Authorization: Bearer <access_token>
Content-Type: multipart/form-data

file: <image_file>
```

**测试用例**
| 用例ID | 描述 | 输入 | 预期结果 |
|--------|------|------|----------|
| USER-006 | 正常上传 | 有效图片文件 | 200 OK, 返回URL |
| USER-007 | 文件太大 | >5MB文件 | 400 Bad Request |
| USER-008 | 非图片文件 | .txt文件 | 400 Bad Request |

## 健康管理服务 API 测试

### 1. 创建健康记录

**请求**
```http
POST /api/health/records
Authorization: Bearer <access_token>
Content-Type: application/json

{
  "recordDate": "2024-01-15",
  "diseaseTypeId": 1,
  "systolicPressure": 120,
  "diastolicPressure": 80,
  "heartRate": 72,
  "bloodSugar": 5.5,
  "notes": "正常"
}
```

**测试用例**
| 用例ID | 描述 | 输入 | 预期结果 |
|--------|------|------|----------|
| HLTH-001 | 正常创建 | 完整有效数据 | 201 Created |
| HLTH-002 | 疾病类型不存在 | 无效diseaseTypeId | 400 Bad Request |
| HLTH-003 | 数据验证失败 | 收缩压<舒张压 | 400 Bad Request |

### 2. 获取健康记录列表

**请求**
```http
GET /api/health/records?page=1&size=10
Authorization: Bearer <access_token>
```

**测试用例**
| 用例ID | 描述 | 输入 | 预期结果 |
|--------|------|------|----------|
| HLTH-004 | 正常获取 | 有效分页参数 | 200 OK, 返回分页数据 |
| HLTH-005 | 无效分页 | page<1 | 400 Bad Request |

### 3. 获取健康统计

**请求**
```http
GET /api/health/statistics?startDate=2024-01-01&endDate=2024-01-31
Authorization: Bearer <access_token>
```

**预期响应 (200 OK)**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "avgSystolicPressure": 125,
    "avgDiastolicPressure": 82,
    "avgHeartRate": 74,
    "avgBloodSugar": 5.8,
    "maxSystolicPressure": 140,
    "minSystolicPressure": 110,
    "recordCount": 30
  }
}
```

## AI服务 API 测试

### 1. 健康风险评估

**请求**
```http
POST /api/ai/analyze
Authorization: Bearer <access_token>
Content-Type: application/json

{
  "healthDataId": 1,
  "diseaseTypeId": 1
}
```

**测试用例**
| 用例ID | 描述 | 输入 | 预期结果 |
|--------|------|------|----------|
| AI-001 | 正常分析 | 有效数据 | 200 OK, 返回分析结果 |
| AI-002 | 健康记录不存在 | 无效healthDataId | 400 Bad Request |

### 2. 问卷分析

**请求**
```http
POST /api/ai/analyze-questionnaire
Authorization: Bearer <access_token>
Content-Type: application/json

{
  "questionnaireId": 1,
  "answers": {
    "q1": "选项A",
    "q2": "选项B"
  }
}
```

## 问卷服务 API 测试

### 1. 获取问卷列表

**请求**
```http
GET /api/questionnaires
Authorization: Bearer <access_token>
```

**测试用例**
| 用例ID | 描述 | 输入 | 预期结果 |
|--------|------|------|----------|
| QST-001 | 正常获取 | 有效Token | 200 OK, 返回问卷列表 |

### 2. 提交问卷

**请求**
```http
POST /api/questionnaires/1/submit
Authorization: Bearer <access_token>
Content-Type: application/json

{
  "answers": {
    "q1": "A",
    "q2": "B",
    "q3": "C"
  }
}
```

## 性能测试

### 并发测试

使用Apache Bench进行压力测试:

```bash
# 登录接口并发测试
ab -n 1000 -c 100 -p login.json -T application/json \
   http://localhost:8080/api/auth/login

# 健康记录查询并发测试
ab -n 1000 -c 50 \
   -H "Authorization: Bearer <token>" \
   http://localhost:8080/api/health/records
```

### 性能指标

| API | 目标响应时间 | 最大并发数 |
|-----|-------------|-----------|
| 登录 | < 500ms | 100 |
| 注册 | < 1000ms | 50 |
| 获取健康记录 | < 300ms | 200 |
| 创建健康记录 | < 500ms | 100 |
| AI分析 | < 5000ms | 20 |

## 测试自动化

### Maven测试命令

```bash
# 运行所有测试
mvn test

# 运行特定测试类
mvn test -Dtest=AuthServiceTest

# 运行特定测试方法
mvn test -Dtest=AuthServiceTest#testRegisterSuccess

# 生成测试报告
mvn test surefire-report:report
```

### 测试覆盖率

```bash
# 生成JaCoCo覆盖率报告
mvn test jacoco:report

# 查看报告
open target/site/jacoco/index.html
```

## 测试数据清理

测试后清理数据:

```bash
# 使用Docker Compose重启数据库
docker-compose restart postgresql

# 或执行清理脚本
psql -h localhost -U health_user -d health_db -f scripts/cleanup_test_data.sql
```

## 故障排查

### 常见问题

1. **连接失败**: 检查服务是否启动，端口是否正确
2. **认证失败**: 检查Token是否有效，是否过期
3. **数据库错误**: 检查数据库连接是否正常
4. **限流错误**: 降低请求频率或修改限流配置

### 测试日志

查看测试日志:

```bash
# 查看服务日志
docker-compose logs -f auth-service

# 查看网关日志
docker-compose logs -f api-gateway
```

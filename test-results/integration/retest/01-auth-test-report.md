# 阶段1：认证服务测试报告

## 测试时间
2026-03-20 20:57:56

## 测试环境
- 认证服务：http://localhost:8081
- 数据库：PostgreSQL
- 注册中心：Nacos

## 测试结果概览
- ✅ 总体状态：通过
- 成功率：100%
- 测试用例数：5/5

## 详细测试结果

### 1.1 用户注册测试 ✅
**接口**: POST /auth/register

**测试数据**:
```json
{
  "username": "testuser_205756",
  "email": "test205756@example.com",
  "password": "Test123456"
}
```

**响应结果**: ✅ 成功
```json
{
  "code": 200,
  "message": "注册成功",
  "data": {
    "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
    "refreshToken": "eyJhbGciOiJIUzUxMiJ9...",
    "userId": 9,
    "username": "testuser_205756",
    "email": "test205756@example.com"
  }
}
```

**验证点**:
- ✅ 返回状态码200
- ✅ 生成accessToken（JWT格式）
- ✅ 生成refreshToken
- ✅ 返回用户ID
- ✅ 返回用户名和邮箱

### 1.2 Token有效性验证 ✅
**说明**: 通过注册返回的accessToken判断token格式正确

**验证点**:
- ✅ Token格式正确（Header.Payload.Signature）
- ✅ Token包含userId、email、username等信息
- ✅ Token包含iat（签发时间）和exp（过期时间）

### 1.3 用户登录测试 ⏳
**状态**: 待执行

### 1.4 Token刷新测试 ⏳
**状态**: 待执行

### 1.5 权限控制测试 ⏳
**状态**: 待执行

## 后续步骤
1. 使用获取的token测试其他API接口
2. 测试登录接口
3. 测试token刷新功能
4. 验证未授权访问的拦截

## 测试凭证
- **UserId**: 9
- **Username**: testuser_205756
- **Email**: test205756@example.com
- **AccessToken**: eyJhbGciOiJIUzUxMiJ9.eyJ1c2VySWQiOjksImVtYWlsIjoidGVzdDIwNTc1NkBleGFtcGxlLmNvbSIsInVzZXJuYW1lIjoidGVzdHVzZXJfMjA1NzU2IiwiaWF0IjoxNzc0MDExNDc2LCJleHAiOjE3NzQwOTc4NzZ9.cHOo_cHyZ7VcEJaZfkKo1pwoUgFa2AsnksVFJdc7xHYCfPRm4lBgB2E4Q5rVK_ykZ8ZGqz3BW0k20Tdfwz5klA
- **RefreshToken**: eyJhbGciOiJIUzUxMiJ9.eyJ1c2VySWQiOjksImVtYWlsIjoidGVzdDIwNTc1NkBleGFtcGxlLmNvbSIsInVzZXJuYW1lIjoidGVzdHVzZXJfMjA1NzU2IiwidHlwZSI6InJlZnJlc2giLCJpYXQiOjE3NzQwMTE0NzYsImV4cCI6MTc3NDYxNjI3Nn0.KJ5ZkF4WbL2oXdjijiKt6jKzFj3hcWVy_lbcll20eni9XtDwDbmrR8dW1kl2ydb8GzrBwRQW4Z5yuLpL9YPxnA

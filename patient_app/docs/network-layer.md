# 网络层说明

## 概述

本项目使用 Dio 作为 HTTP 客户端，封装了一套完整的网络请求层，支持：

- 统一的请求/响应处理
- 自动 Token 管理
- 请求日志记录
- 错误统一处理
- 自动重试机制

## 架构设计

```
lib/core/network/
├── dio_client.dart          # Dio 客户端配置
├── api_exception.dart       # 异常定义
├── interceptors/            # 拦截器
│   ├── auth_interceptor.dart      # 认证拦截器
│   ├── error_interceptor.dart     # 错误拦截器
│   ├── logging_interceptor.dart   # 日志拦截器
│   └── interceptors.dart          # 导出和重试拦截器
└── api/                     # API 服务
    ├── api.dart             # API 导出
    ├── auth_api.dart        # 认证 API
    ├── user_api.dart        # 用户 API
    ├── appointment_api.dart # 预约 API
    └── health_api.dart      # 健康 API
```

## 使用方法

### 1. 基本请求

```dart
// 通过 Provider 获取 DioClient
final dioClient = ref.read(dioClientProvider);

// GET 请求
final response = await dioClient.get('/users');

// POST 请求
final response = await dioClient.post('/users', data: {'name': 'John'});
```

### 2. 使用 API 服务

```dart
// 获取 AuthApi 实例
final authApi = ref.read(authApiProvider);

// 调用登录
final response = await authApi.login(
  LoginRequest(phone: '13800138000', password: '123456'),
);

if (response.isSuccess) {
  print('登录成功: ${response.data?.user.name}');
}
```

### 3. 错误处理

```dart
try {
  final response = await authApi.login(request);
  // 处理成功响应
} on DioException catch (e) {
  final apiException = e.error as ApiException;
  print('错误码: ${apiException.code}');
  print('错误信息: ${apiException.displayMessage}');
  
  if (apiException.isAuthError) {
    // Token 过期，跳转登录
  }
}
```

## 拦截器

### 认证拦截器 (AuthInterceptor)

- 自动在请求头添加 `Authorization: Bearer {token}`
- 支持从响应头获取新 Token 并更新

### 错误拦截器 (ErrorInterceptor)

- 统一处理 HTTP 错误码
- 将 DioException 转换为 ApiException
- 特殊处理 401 未授权情况

### 日志拦截器 (LoggingInterceptor)

- 仅在 Debug 模式启用
- 打印请求和响应的详细信息
- 自动截断过长的响应数据

### 重试拦截器 (RetryInterceptor)

- 网络错误自动重试
- 可配置重试次数和间隔
- 支持 5xx 服务器错误重试

## 配置

### 修改 Base URL

在 `dio_client.dart` 中修改 `_getBaseUrl()` 方法：

```dart
String _getBaseUrl() {
  if (kDebugMode) {
    return 'http://localhost:8080/api';
  } else if (kReleaseMode) {
    return 'https://api.example.com/api';
  } else {
    return 'http://test-api.example.com/api';
  }
}
```

### 添加新的 API 服务

1. 在 `lib/core/network/api/` 创建新文件
2. 定义 API 类，注入 Dio
3. 在 `api.dart` 中导出
4. 创建对应的 Provider

```dart
// user_api.dart
class UserApi {
  final Dio _dio;
  UserApi(this._dio);
  
  Future<ApiResponse<User>> getProfile() async {
    final response = await _dio.get('/user/profile');
    return ApiResponse.fromJson(response.data, User.fromJson);
  }
}

final userApiProvider = Provider<UserApi>((ref) {
  return UserApi(ref.watch(dioProvider));
});
```

## 响应格式

### 标准响应

```json
{
  "code": 0,
  "message": "success",
  "data": { ... },
  "success": true
}
```

### 分页响应

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "list": [ ... ],
    "total": 100,
    "page": 1,
    "pageSize": 10,
    "totalPages": 10
  }
}
```

## 最佳实践

1. **使用 API 服务类**：不要直接使用 Dio，通过 API 服务类封装请求
2. **统一错误处理**：使用 ApiException 处理错误，展示用户友好的信息
3. **Token 管理**：使用 TokenStorage 统一管理 Token
4. **请求取消**：对于可能重复的请求，使用 CancelToken 取消之前的请求
5. **超时设置**：根据接口特点设置合理的超时时间

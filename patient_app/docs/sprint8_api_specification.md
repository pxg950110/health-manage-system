# Sprint 8 - 消息中心 API 接口文档

## 📋 概述

本文档定义了患者端APP消息中心模块所需的后端API接口。

**Base URL**: `/api/v1`

**认证方式**: Bearer Token (JWT)

---

## 1. 获取消息列表

### 接口信息
- **URL**: `/messages`
- **Method**: `GET`
- **描述**: 获取消息列表，支持分页和筛选

### 请求参数

| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| type | string | 否 | 消息类型：system, health, appointment |
| isRead | boolean | 否 | 是否已读：true, false |
| page | int | 否 | 页码，默认1 |
| pageSize | int | 否 | 每页数量，默认20 |

### 请求示例
```http
GET /api/v1/messages?type=system&isRead=false&page=1&pageSize=20
Authorization: Bearer {token}
```

### 响应示例

**成功响应 (200 OK)**:
```json
{
  "data": [
    {
      "id": "msg_001",
      "title": "系统维护通知",
      "content": "系统将于今晚22:00-次日02:00进行维护，届时部分功能可能无法使用。",
      "type": "system",
      "isRead": false,
      "createdAt": "2026-03-10T10:30:00Z",
      "readAt": null,
      "actionUrl": null,
      "actionText": null,
      "extra": null
    },
    {
      "id": "msg_002",
      "title": "健康数据异常提醒",
      "content": "您的血压数据出现异常，请及时关注。",
      "type": "health",
      "isRead": true,
      "createdAt": "2026-03-09T15:20:00Z",
      "readAt": "2026-03-09T16:00:00Z",
      "actionUrl": "/health/blood-pressure",
      "actionText": "查看详情",
      "extra": {
        "value": "150/95",
        "level": "high"
      }
    }
  ],
  "total": 35,
  "page": 1,
  "pageSize": 20
}
```

**错误响应**:
- `401 Unauthorized`: 未授权
- `500 Internal Server Error`: 服务器错误

---

## 2. 获取消息详情

### 接口信息
- **URL**: `/messages/{id}`
- **Method**: `GET`
- **描述**: 获取指定消息的详细信息

### 路径参数

| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| id | string | 是 | 消息ID |

### 请求示例
```http
GET /api/v1/messages/msg_001
Authorization: Bearer {token}
```

### 响应示例

**成功响应 (200 OK)**:
```json
{
  "data": {
    "id": "msg_001",
    "title": "预约成功提醒",
    "content": "您已成功预约2026-03-15 上午10:00的门诊，医生：张三（主任医师），科室：心内科，地点：门诊楼3楼302室。请准时就诊。",
    "type": "appointment",
    "isRead": false,
    "createdAt": "2026-03-10T09:00:00Z",
    "readAt": null,
    "actionUrl": "/appointment/detail/123",
    "actionText": "查看预约详情",
    "extra": {
      "appointmentId": "123",
      "doctorName": "张三",
      "department": "心内科",
      "time": "2026-03-15T10:00:00Z",
      "location": "门诊楼3楼302室"
    }
  }
}
```

**错误响应**:
- `401 Unauthorized`: 未授权
- `404 Not Found`: 消息不存在
- `500 Internal Server Error`: 服务器错误

---

## 3. 获取分类统计

### 接口信息
- **URL**: `/messages/stats`
- **Method**: `GET`
- **描述**: 获取各类型消息的未读数量统计

### 请求示例
```http
GET /api/v1/messages/stats
Authorization: Bearer {token}
```

### 响应示例

**成功响应 (200 OK)**:
```json
{
  "systemCount": 3,
  "healthCount": 5,
  "appointmentCount": 2
}
```

**错误响应**:
- `401 Unauthorized`: 未授权
- `500 Internal Server Error`: 服务器错误

---

## 4. 标记消息为已读

### 接口信息
- **URL**: `/messages/{id}/read`
- **Method**: `PUT`
- **描述**: 将指定消息标记为已读

### 路径参数

| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| id | string | 是 | 消息ID |

### 请求示例
```http
PUT /api/v1/messages/msg_001/read
Authorization: Bearer {token}
```

### 响应示例

**成功响应 (200 OK)**:
```json
{
  "data": {
    "id": "msg_001",
    "title": "系统维护通知",
    "content": "系统将于今晚22:00-次日02:00进行维护...",
    "type": "system",
    "isRead": true,
    "createdAt": "2026-03-10T10:30:00Z",
    "readAt": "2026-03-10T14:30:00Z",
    "actionUrl": null,
    "actionText": null,
    "extra": null
  }
}
```

**错误响应**:
- `401 Unauthorized`: 未授权
- `404 Not Found`: 消息不存在
- `500 Internal Server Error`: 服务器错误

---

## 5. 批量标记为已读

### 接口信息
- **URL**: `/messages/batch-read`
- **Method**: `PUT`
- **描述**: 批量将消息标记为已读

### 请求体
```json
{
  "messageIds": ["msg_001", "msg_002", "msg_003"]
}
```

### 请求示例
```http
PUT /api/v1/messages/batch-read
Authorization: Bearer {token}
Content-Type: application/json

{
  "messageIds": ["msg_001", "msg_002", "msg_003"]
}
```

### 响应示例

**成功响应 (200 OK)**:
```json
{
  "success": true,
  "message": "已成功标记3条消息为已读"
}
```

**错误响应**:
- `400 Bad Request`: 请求参数错误
- `401 Unauthorized`: 未授权
- `500 Internal Server Error`: 服务器错误

---

## 6. 全部标记为已读

### 接口信息
- **URL**: `/messages/read-all`
- **Method**: `PUT`
- **描述**: 将所有未读消息标记为已读，可按类型筛选

### 请求参数

| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| type | string | 否 | 消息类型：system, health, appointment |

### 请求示例
```http
PUT /api/v1/messages/read-all?type=system
Authorization: Bearer {token}
```

### 响应示例

**成功响应 (200 OK)**:
```json
{
  "success": true,
  "message": "已成功标记所有系统通知为已读"
}
```

**错误响应**:
- `401 Unauthorized`: 未授权
- `500 Internal Server Error`: 服务器错误

---

## 7. 删除消息

### 接口信息
- **URL**: `/messages/{id}`
- **Method**: `DELETE`
- **描述**: 删除指定消息

### 路径参数

| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| id | string | 是 | 消息ID |

### 请求示例
```http
DELETE /api/v1/messages/msg_001
Authorization: Bearer {token}
```

### 响应示例

**成功响应 (200 OK)**:
```json
{
  "success": true,
  "message": "消息已删除"
}
```

**错误响应**:
- `401 Unauthorized`: 未授权
- `404 Not Found`: 消息不存在
- `500 Internal Server Error`: 服务器错误

---

## 8. 批量删除消息

### 接口信息
- **URL**: `/messages/batch`
- **Method**: `DELETE`
- **描述**: 批量删除消息

### 请求体
```json
{
  "messageIds": ["msg_001", "msg_002", "msg_003"]
}
```

### 请求示例
```http
DELETE /api/v1/messages/batch
Authorization: Bearer {token}
Content-Type: application/json

{
  "messageIds": ["msg_001", "msg_002", "msg_003"]
}
```

### 响应示例

**成功响应 (200 OK)**:
```json
{
  "success": true,
  "message": "已成功删除3条消息"
}
```

**错误响应**:
- `400 Bad Request`: 请求参数错误
- `401 Unauthorized`: 未授权
- `500 Internal Server Error`: 服务器错误

---

## 📊 数据模型

### Message（消息模型）

| 字段名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| id | string | 是 | 消息唯一标识 |
| title | string | 是 | 消息标题 |
| content | string | 是 | 消息内容 |
| type | string | 是 | 消息类型：system, health, appointment |
| isRead | boolean | 是 | 是否已读 |
| createdAt | datetime | 是 | 创建时间（ISO 8601格式） |
| readAt | datetime | 否 | 已读时间（ISO 8601格式） |
| actionUrl | string | 否 | 操作链接（内部路由或外部链接） |
| actionText | string | 否 | 操作按钮文本 |
| extra | object | 否 | 扩展数据（JSON对象） |

### MessageCategoryStats（消息分类统计）

| 字段名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| systemCount | int | 是 | 系统通知未读数量 |
| healthCount | int | 是 | 健康提醒未读数量 |
| appointmentCount | int | 是 | 预约提醒未读数量 |

---

## 🔐 认证说明

所有接口都需要在请求头中携带Bearer Token：

```http
Authorization: Bearer {access_token}
```

Token通过登录接口获取，有效期建议设置为：
- Access Token: 2小时
- Refresh Token: 7天

---

## 📝 注意事项

1. **分页**: 所有列表接口都支持分页，默认每页20条记录
2. **时间格式**: 所有时间字段使用ISO 8601格式（如：2026-03-10T10:30:00Z）
3. **错误处理**: 统一返回标准错误格式
4. **数据验证**: 后端需对输入参数进行验证
5. **权限控制**: 用户只能查看和操作自己的消息

---

## 🚀 性能建议

1. **缓存**: 建议对消息统计数据使用缓存（Redis）
2. **索引**: 在数据库中对常用查询字段建立索引
3. **分页**: 强制使用分页，避免一次查询过多数据
4. **异步处理**: 批量操作建议使用异步处理

---

**文档版本**: v1.0.0
**更新日期**: 2026-03-10
**维护人员**: Backend Team

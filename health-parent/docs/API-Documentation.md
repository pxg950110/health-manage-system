# 健康管理系统 API 文档

## 目录

- [审批管理接口](#审批管理接口)
- [飞书集成接口](#飞书集成接口)
- [错误码说明](#错误码说明)

---

## 审批管理接口

### 概述

审批管理接口提供了完整的审批流程功能，包括提交审批、审批处理、查询等操作。

### 权限说明

| 角色 | 权限范围 |
|------|---------|
| 普通用户 | 提交审批、查询我的审批、取消审批、查询审批详情 |
| 管理员 | 审批通过、审批拒绝、查询待审批列表、统计待审批数量 |

---

### 1. 提交审批

**接口地址**: `POST /api/approval`

**功能说明**: 提交新的审批申请，需要管理员审核

**权限要求**: 需要登录 (`@RequireUser`)

#### 请求参数

**Headers**:
```
Content-Type: application/json
Authorization: Bearer {token}
```

**Body**:
```json
{
  "type": "PATIENT_INFO_CHANGE",
  "targetId": 123,
  "targetType": "PATIENT",
  "comment": "需要修改患者基本信息"
}
```

**字段说明**:

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| type | String | 是 | 审批类型，如：PATIENT_INFO_CHANGE（患者信息变更）、SENSITIVE_DATA_MODIFY（敏感数据修改） |
| targetId | Long | 是 | 目标ID（如：患者ID、记录ID） |
| targetType | String | 是 | 目标类型，如：PATIENT（患者）、HEALTH_RECORD（健康记录） |
| comment | String | 否 | 申请说明 |

#### 响应示例

**成功响应** (200):
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "type": "PATIENT_INFO_CHANGE",
    "targetId": 123,
    "targetType": "PATIENT",
    "requesterId": 1001,
    "approverId": null,
    "status": "PENDING",
    "comment": "需要修改患者基本信息",
    "createdAt": "2026-03-09T14:30:00",
    "updatedAt": "2026-03-09T14:30:00"
  }
}
```

**错误响应**:
- 401 未登录或无权限
- 400 请求参数错误

---

### 2. 审批通过

**接口地址**: `POST /api/approval/{id}/approve`

**功能说明**: 管理员审批通过申请

**权限要求**: 管理员权限 (`@RequireAdmin`)

#### 请求参数

**路径参数**:

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | Long | 是 | 审批ID |

**Headers**:
```
Content-Type: application/json
Authorization: Bearer {token}
```

**Body**:
```json
{
  "comment": "同意修改"
}
```

**字段说明**:

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| comment | String | 否 | 审批意见 |

#### 响应示例

**成功响应** (200):
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "type": "PATIENT_INFO_CHANGE",
    "targetId": 123,
    "targetType": "PATIENT",
    "requesterId": 1001,
    "approverId": 2001,
    "status": "APPROVED",
    "comment": "同意修改",
    "createdAt": "2026-03-09T14:30:00",
    "updatedAt": "2026-03-09T15:00:00"
  }
}
```

**错误响应**:
- 401 未登录或无管理员权限
- 404 审批记录不存在
- 400 审批状态不允许该操作

---

### 3. 审批拒绝

**接口地址**: `POST /api/approval/{id}/reject`

**功能说明**: 管理员拒绝审批申请

**权限要求**: 管理员权限 (`@RequireAdmin`)

#### 请求参数

**路径参数**:

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | Long | 是 | 审批ID |

**Headers**:
```
Content-Type: application/json
Authorization: Bearer {token}
```

**Body**:
```json
{
  "comment": "信息不完整，请补充"
}
```

**字段说明**:

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| comment | String | 否 | 拒绝原因 |

#### 响应示例

**成功响应** (200):
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "type": "PATIENT_INFO_CHANGE",
    "targetId": 123,
    "targetType": "PATIENT",
    "requesterId": 1001,
    "approverId": 2001,
    "status": "REJECTED",
    "comment": "信息不完整，请补充",
    "createdAt": "2026-03-09T14:30:00",
    "updatedAt": "2026-03-09T15:00:00"
  }
}
```

**错误响应**:
- 401 未登录或无管理员权限
- 404 审批记录不存在
- 400 审批状态不允许该操作

---

### 4. 查询待审批列表

**接口地址**: `GET /api/approval/pending`

**功能说明**: 查询所有待审批的申请，仅管理员可访问

**权限要求**: 管理员权限 (`@RequireAdmin`)

#### 请求参数

**Headers**:
```
Authorization: Bearer {token}
```

#### 响应示例

**成功响应** (200):
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "type": "PATIENT_INFO_CHANGE",
      "targetId": 123,
      "targetType": "PATIENT",
      "requesterId": 1001,
      "approverId": null,
      "status": "PENDING",
      "comment": "需要修改患者基本信息",
      "createdAt": "2026-03-09T14:30:00",
      "updatedAt": "2026-03-09T14:30:00"
    },
    {
      "id": 2,
      "type": "SENSITIVE_DATA_MODIFY",
      "targetId": 456,
      "targetType": "HEALTH_RECORD",
      "requesterId": 1002,
      "approverId": null,
      "status": "PENDING",
      "comment": "需要修改敏感数据",
      "createdAt": "2026-03-09T15:30:00",
      "updatedAt": "2026-03-09T15:30:00"
    }
  ]
}
```

**错误响应**:
- 401 未登录或无管理员权限

---

### 5. 查询我的审批

**接口地址**: `GET /api/approval/my`

**功能说明**: 查询当前用户提交的所有审批记录

**权限要求**: 需要登录 (`@RequireUser`)

#### 请求参数

**Headers**:
```
Authorization: Bearer {token}
```

#### 响应示例

**成功响应** (200):
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "type": "PATIENT_INFO_CHANGE",
      "targetId": 123,
      "targetType": "PATIENT",
      "requesterId": 1001,
      "approverId": 2001,
      "status": "APPROVED",
      "comment": "同意修改",
      "createdAt": "2026-03-09T14:30:00",
      "updatedAt": "2026-03-09T15:00:00"
    },
    {
      "id": 3,
      "type": "SENSITIVE_DATA_MODIFY",
      "targetId": 789,
      "targetType": "HEALTH_RECORD",
      "requesterId": 1001,
      "approverId": null,
      "status": "PENDING",
      "comment": "需要修改敏感数据",
      "createdAt": "2026-03-09T16:00:00",
      "updatedAt": "2026-03-09T16:00:00"
    }
  ]
}
```

**错误响应**:
- 401 未登录

---

### 6. 查询审批详情

**接口地址**: `GET /api/approval/{id}`

**功能说明**: 根据ID查询审批记录的详细信息

**权限要求**: 需要登录 (`@RequireUser`)

#### 请求参数

**路径参数**:

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | Long | 是 | 审批ID |

**Headers**:
```
Authorization: Bearer {token}
```

#### 响应示例

**成功响应** (200):
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "type": "PATIENT_INFO_CHANGE",
    "targetId": 123,
    "targetType": "PATIENT",
    "requesterId": 1001,
    "approverId": 2001,
    "status": "APPROVED",
    "comment": "同意修改",
    "createdAt": "2026-03-09T14:30:00",
    "updatedAt": "2026-03-09T15:00:00"
  }
}
```

**错误响应**:
- 401 未登录
- 404 审批记录不存在

---

### 7. 取消审批

**接口地址**: `POST /api/approval/{id}/cancel`

**功能说明**: 取消自己提交的待审批申请

**权限要求**: 需要登录 (`@RequireUser`)

#### 请求参数

**路径参数**:

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | Long | 是 | 审批ID |

**Headers**:
```
Authorization: Bearer {token}
```

#### 响应示例

**成功响应** (200):
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "type": "PATIENT_INFO_CHANGE",
    "targetId": 123,
    "targetType": "PATIENT",
    "requesterId": 1001,
    "approverId": null,
    "status": "CANCELLED",
    "comment": "需要修改患者基本信息",
    "createdAt": "2026-03-09T14:30:00",
    "updatedAt": "2026-03-09T15:30:00"
  }
}
```

**错误响应**:
- 401 未登录
- 404 审批记录不存在
- 403 无权取消该审批（只能取消自己提交的）
- 400 审批状态不允许取消（已审批的不能取消）

---

### 8. 统计待审批数量

**接口地址**: `GET /api/approval/count`

**功能说明**: 统计当前待审批的申请数量

**权限要求**: 管理员权限 (`@RequireAdmin`)

#### 请求参数

**Headers**:
```
Authorization: Bearer {token}
```

#### 响应示例

**成功响应** (200):
```json
{
  "code": 200,
  "message": "success",
  "data": 5
}
```

**错误响应**:
- 401 未登录或无管理员权限

---

## 飞书集成接口

### 概述

飞书集成接口提供了飞书多维表格与健康管理系统之间的数据同步功能。

### 功能说明

- **Webhook 接收**: 自动接收飞书多维表格的变更通知
- **手动同步**: 支持手动触发同步操作

---

### 1. 接收飞书 Webhook 事件

**接口地址**: `POST /api/integration/feishu/webhook`

**功能说明**: 接收飞书多维表格的变更通知，支持记录创建、更新、删除事件

**权限要求**: 公开接口（飞书服务器调用）

#### 请求参数

**Headers**:
```
Content-Type: application/json
X-Feishu-Signature: {signature}
X-Feishu-Timestamp: {timestamp}
X-Feishu-Nonce: {nonce}
```

**Body 示例**:
```json
{
  "type": "bitable.record.created",
  "event": {
    "data": {
      "app_token": "bascnXXXXXX",
      "table_id": "tblXXXXXX",
      "record_id": "recXXXXXX"
    }
  }
}
```

**字段说明**:

| 字段 | 类型 | 说明 |
|------|------|------|
| type | String | 事件类型：bitable.record.created（创建）、bitable.record.updated（更新）、bitable.record.deleted（删除） |
| event.data.app_token | String | 飞书多维表格应用 Token |
| event.data.table_id | String | 表格ID |
| event.data.record_id | String | 记录ID |

#### 响应示例

**成功响应** (200):
```
success
```

**错误响应**:
- 401 签名验证失败
- 500 服务器内部错误

---

### 2. 手动触发同步

**接口地址**: `POST /api/integration/feishu/sync/{tableName}`

**功能说明**: 手动从飞书同步指定表格的数据到本地数据库

**权限要求**: 需要登录

#### 请求参数

**路径参数**:

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| tableName | String | 是 | 飞书表格名称 |

**Headers**:
```
Authorization: Bearer {token}
```

#### 响应示例

**成功响应** (200):
```json
同步完成: table=patients, count=150
```

**错误响应**:
- 404 表格不存在
- 500 同步失败

---

## 错误码说明

### 通用错误码

| 错误码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未登录或无权限 |
| 403 | 禁止访问 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

### 审批模块错误码

| 错误码 | 说明 |
|--------|------|
| 400001 | 审批状态不允许该操作 |
| 400002 | 无权取消该审批 |
| 404001 | 审批记录不存在 |

### 飞书集成错误码

| 错误码 | 说明 |
|--------|------|
| 401001 | 签名验证失败 |
| 404002 | 飞书表格不存在 |
| 500001 | 同步失败 |

---

## 数据模型

### Approval（审批实体）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 审批ID |
| type | String | 审批类型 |
| targetId | Long | 目标ID |
| targetType | String | 目标类型 |
| requesterId | Long | 申请人ID |
| approverId | Long | 审批人ID |
| status | String | 审批状态：PENDING（待审批）、APPROVED（已通过）、REJECTED（已拒绝）、CANCELLED（已取消） |
| comment | String | 审批意见 |
| createdAt | LocalDateTime | 创建时间 |
| updatedAt | LocalDateTime | 更新时间 |

### 审批类型说明

| 类型 | 说明 |
|------|------|
| PATIENT_INFO_CHANGE | 患者信息变更 |
| SENSITIVE_DATA_MODIFY | 敏感数据修改 |

---

## 访问方式

### Swagger UI

启动服务后，访问以下地址查看完整的 API 文档：

```
http://localhost:8080/swagger-ui.html
```

### 基础 URL

```
开发环境: http://localhost:8080/api
生产环境: https://your-domain.com/api
```

---

## 版本历史

| 版本 | 日期 | 说明 |
|------|------|------|
| 1.0.0 | 2026-03-09 | 初始版本 |

---

## 联系方式

如有问题，请联系开发团队。

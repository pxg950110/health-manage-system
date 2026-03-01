# API接口设计文档

## 1. 接口设计规范

### 1.1 RESTful 设计原则

| 原则 | 说明 |
|------|------|
| 资源导向 | URL表示资源，HTTP方法表示操作 |
| 统一接口 | 使用标准HTTP方法和状态码 |
| 无状态 | 每个请求包含所有必要信息 |
| 版本管理 | 通过URL路径进行版本控制 |

### 1.2 URL命名规范

```
格式: /api/{version}/{resource}/{id}/{sub-resource}

示例:
GET    /api/v1/users                    # 获取用户列表
GET    /api/v1/users/{id}               # 获取用户详情
POST   /api/v1/users                    # 创建用户
PUT    /api/v1/users/{id}               # 更新用户
DELETE /api/v1/users/{id}               # 删除用户
GET    /api/v1/users/{id}/roles         # 获取用户角色
```

### 1.3 HTTP方法使用

| 方法 | 说明 | 幂等性 | 安全性 |
|------|------|--------|--------|
| GET | 获取资源 | 是 | 是 |
| POST | 创建资源 | 否 | 否 |
| PUT | 全量更新资源 | 是 | 否 |
| PATCH | 部分更新资源 | 否 | 否 |
| DELETE | 删除资源 | 是 | 否 |

### 1.4 状态码规范

| 状态码 | 说明 | 使用场景 |
|--------|------|----------|
| 200 | OK | 请求成功 |
| 201 | Created | 资源创建成功 |
| 204 | No Content | 删除成功 |
| 400 | Bad Request | 请求参数错误 |
| 401 | Unauthorized | 未认证 |
| 403 | Forbidden | 无权限 |
| 404 | Not Found | 资源不存在 |
| 409 | Conflict | 资源冲突 |
| 422 | Unprocessable Entity | 业务验证失败 |
| 429 | Too Many Requests | 限流 |
| 500 | Internal Server Error | 服务器错误 |
| 503 | Service Unavailable | 服务不可用 |

## 2. 通用响应格式

### 2.1 成功响应

```json
{
  "code": 200,
  "message": "success",
  "data": { },
  "timestamp": 1234567890123
}
```

### 2.2 分页响应

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "items": [ ],
    "pagination": {
      "page": 1,
      "size": 20,
      "total": 100,
      "pages": 5
    }
  },
  "timestamp": 1234567890123
}
```

### 2.3 错误响应

```json
{
  "code": 400,
  "message": "参数验证失败",
  "errors": [
    {
      "field": "username",
      "message": "用户名不能为空"
    }
  ],
  "timestamp": 1234567890123
}
```

### 2.4 业务错误响应

```json
{
  "code": 1001,
  "message": "用户名已存在",
  "timestamp": 1234567890123
}
```

## 3. 认证授权API (Auth Service)

### 3.1 用户注册

```
POST /api/v1/auth/register

Request:
{
  "username": "zhangsan",
  "email": "zhangsan@example.com",
  "phone": "13800138000",
  "password": "Pass123!@#",
  "confirmPassword": "Pass123!@#"
}

Response 201:
{
  "code": 201,
  "message": "注册成功",
  "data": {
    "userId": 12345,
    "username": "zhangsan",
    "email": "zhangsan@example.com"
  }
}

Response 400:
{
  "code": 1001,
  "message": "用户名已存在"
}
```

### 3.2 用户登录

```
POST /api/v1/auth/login

Request:
{
  "username": "zhangsan",
  "password": "Pass123!@#"
}

Response 200:
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresIn": 7200,
    "user": {
      "id": 12345,
      "username": "zhangsan",
      "email": "zhangsan@example.com",
      "avatar": "https://...",
      "roles": ["USER"]
    }
  }
}

Response 401:
{
  "code": 1010,
  "message": "用户名或密码错误"
}
```

### 3.3 刷新令牌

```
POST /api/v1/auth/refresh

Request:
{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}

Response 200:
{
  "code": 200,
  "message": "刷新成功",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "expiresIn": 7200
  }
}
```

### 3.4 登出

```
POST /api/v1/auth/logout
Authorization: Bearer {token}

Response 204:
(无内容)
```

## 4. 用户管理API (User Service)

### 4.1 获取当前用户信息

```
GET /api/v1/users/me
Authorization: Bearer {token}

Response 200:
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 12345,
    "username": "zhangsan",
    "email": "zhangsan@example.com",
    "phone": "13800138000",
    "avatar": "https://...",
    "status": 1,
    "createdAt": "2024-01-01T10:00:00Z"
  }
}
```

### 4.2 更新用户信息

```
PUT /api/v1/users/me
Authorization: Bearer {token}

Request:
{
  "email": "newemail@example.com",
  "phone": "13900139000",
  "avatar": "https://..."
}

Response 200:
{
  "code": 200,
  "message": "更新成功",
  "data": { }
}
```

### 4.3 修改密码

```
PUT /api/v1/users/me/password
Authorization: Bearer {token}

Request:
{
  "oldPassword": "Pass123!@#",
  "newPassword": "NewPass456!@#",
  "confirmPassword": "NewPass456!@#"
}

Response 200:
{
  "code": 200,
  "message": "密码修改成功"
}
```

### 4.4 获取患者列表

```
GET /api/v1/patients?page=1&size=20&keyword=张
Authorization: Bearer {token}

Response 200:
{
  "code": 200,
  "message": "success",
  "data": {
    "items": [
      {
        "id": 101,
        "patientNo": "P20240101001",
        "name": "张三",
        "gender": 1,
        "birthDate": "1980-01-01",
        "phone": "13800138000",
        "bloodType": "A+",
        "createdAt": "2024-01-01T10:00:00Z"
      }
    ],
    "pagination": {
      "page": 1,
      "size": 20,
      "total": 50,
      "pages": 3
    }
  }
}
```

### 4.5 获取患者详情

```
GET /api/v1/patients/{id}
Authorization: Bearer {token}

Response 200:
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 101,
    "patientNo": "P20240101001",
    "userId": 12345,
    "name": "张三",
    "gender": 1,
    "genderName": "男",
    "birthDate": "1980-01-01",
    "age": 44,
    "idCard": "110101198001011234",
    "phone": "13800138000",
    "emergencyContact": "李四",
    "emergencyPhone": "13900139000",
    "bloodType": "A+",
    "height": 175.00,
    "weight": 70.50,
    "bmi": 23.02,
    "medicalHistory": ["高血压", "糖尿病"],
    "allergies": ["青霉素"],
    "address": "北京市朝阳区xxx",
    "tags": [
      {"id": 1, "name": "VIP", "color": "#FF0000"}
    ],
    "createdAt": "2024-01-01T10:00:00Z"
  }
}
```

### 4.6 创建患者档案

```
POST /api/v1/patients
Authorization: Bearer {token}

Request:
{
  "userId": 12345,
  "name": "张三",
  "gender": 1,
  "birthDate": "1980-01-01",
  "phone": "13800138000",
  "emergencyContact": "李四",
  "emergencyPhone": "13900139000",
  "bloodType": "A+",
  "height": 175.00,
  "weight": 70.50
}

Response 201:
{
  "code": 201,
  "message": "创建成功",
  "data": {
    "id": 101,
    "patientNo": "P20240101001"
  }
}
```

## 5. 健康数据API (Data Service)

### 5.1 上报健康数据

```
POST /api/v1/health-data
Authorization: Bearer {token}

Request:
{
  "patientId": 101,
  "dataType": "BLOOD_PRESSURE",
  "deviceInfo": {
    "deviceId": "DEVICE001",
    "deviceName": "欧姆龙HEM-7124"
  },
  "sourceType": "device",
  "measureTime": "2024-01-01T10:30:00Z",
  "data": {
    "systolic": 120,
    "diastolic": 80,
    "pulse": 72
  }
}

Response 201:
{
  "code": 201,
  "message": "上报成功",
  "data": {
    "dataId": "HD20240101100000",
    "triggeredAlerts": [
      {
        "ruleId": 1,
        "ruleName": "血压偏高预警",
        "level": "warning"
      }
    ]
  }
}
```

### 5.2 批量上报健康数据

```
POST /api/v1/health-data/batch
Authorization: Bearer {token}

Request:
{
  "patientId": 101,
  "datas": [
    {
      "dataType": "BLOOD_PRESSURE",
      "measureTime": "2024-01-01T10:30:00Z",
      "data": {"systolic": 120, "diastolic": 80, "pulse": 72}
    },
    {
      "dataType": "BLOOD_SUGAR",
      "measureTime": "2024-01-01T10:31:00Z",
      "data": {"value": 5.8, "timing": "fasting"}
    },
    {
      "dataType": "WEIGHT",
      "measureTime": "2024-01-01T10:32:00Z",
      "data": {"value": 70.5}
    }
  ]
}

Response 201:
{
  "code": 201,
  "message": "批量上报成功",
  "data": {
    "successCount": 3,
    "failedCount": 0,
    "dataIds": ["HD001", "HD002", "HD003"]
  }
}
```

### 5.3 查询健康数据

```
GET /api/v1/patients/{patientId}/health-data?dataType=BLOOD_PRESSURE&startTime=2024-01-01&endTime=2024-01-31
Authorization: Bearer {token}

Response 200:
{
  "code": 200,
  "message": "success",
  "data": {
    "patientId": 101,
    "dataType": "BLOOD_PRESSURE",
    "items": [
      {
        "dataId": "HD20240101100000",
        "measureTime": "2024-01-01T10:30:00Z",
        "sourceType": "device",
        "data": {
          "systolic": 120,
          "diastolic": 80,
          "pulse": 72
        }
      }
    ],
    "summary": {
      "avgSystolic": 125.5,
      "avgDiastolic": 82.3,
      "avgPulse": 74.1,
      "maxSystolic": 140,
      "minSystolic": 110,
      "count": 30
    }
  }
}
```

### 5.4 获取最新健康数据

```
GET /api/v1/patients/{patientId}/health-data/latest
Authorization: Bearer {token}

Response 200:
{
  "code": 200,
  "message": "success",
  "data": {
    "bloodPressure": {
      "measureTime": "2024-01-01T10:30:00Z",
      "systolic": 120,
      "diastolic": 80,
      "pulse": 72
    },
    "bloodSugar": {
      "measureTime": "2024-01-01T10:31:00Z",
      "value": 5.8,
      "timing": "fasting"
    },
    "heartRate": {
      "measureTime": "2024-01-01T10:32:00Z",
      "value": 72
    },
    "weight": {
      "measureTime": "2024-01-01T08:00:00Z",
      "value": 70.5
    }
  }
}
```

## 6. 预警服务API (Alert Service)

### 6.1 获取预警规则列表

```
GET /api/v1/alert-rules?page=1&size=20&enabled=true
Authorization: Bearer {token}

Response 200:
{
  "code": 200,
  "message": "success",
  "data": {
    "items": [
      {
        "id": 1,
        "ruleName": "收缩压偏高预警",
        "ruleCode": "SYS_HIGH_ALERT",
        "dataType": "BLOOD_PRESSURE",
        "conditionType": "threshold",
        "maxValue": 140,
        "duration": 300,
        "severity": "warning",
        "notificationChannels": ["push", "sms"],
        "enabled": true
      }
    ],
    "pagination": {
      "page": 1,
      "size": 20,
      "total": 25,
      "pages": 2
    }
  }
}
```

### 6.2 创建预警规则

```
POST /api/v1/alert-rules
Authorization: Bearer {token}

Request:
{
  "ruleName": "舒张压偏低预警",
  "ruleCode": "DIA_LOW_ALERT",
  "dataType": "BLOOD_PRESSURE",
  "conditionType": "threshold",
  "minValue": 60,
  "duration": 180,
  "severity": "warning",
  "notificationChannels": ["push"]
}

Response 201:
{
  "code": 201,
  "message": "创建成功",
  "data": {
    "id": 10,
    "ruleCode": "DIA_LOW_ALERT"
  }
}
```

### 6.3 获取预警记录

```
GET /api/v1/alert-records?patientId=101&status=pending&page=1&size=20
Authorization: Bearer {token}

Response 200:
{
  "code": 200,
  "message": "success",
  "data": {
    "items": [
      {
        "id": 1001,
        "patientId": 101,
        "patientName": "张三",
        "ruleId": 1,
        "ruleName": "收缩压偏高预警",
        "alertLevel": "warning",
        "alertMessage": "收缩压持续偏高(145mmHg)，超过5分钟",
        "alertData": {
          "systolic": 145,
          "diastolic": 85,
          "duration": 300
        },
        "status": "pending",
        "createdAt": "2024-01-01T10:35:00Z"
      }
    ],
    "pagination": {
      "page": 1,
      "size": 20,
      "total": 5,
      "pages": 1
    }
  }
}
```

### 6.4 处理预警

```
PUT /api/v1/alert-records/{id}/handle
Authorization: Bearer {token}

Request:
{
  "status": "resolved",
  "remark": "已联系患者，建议复查"
}

Response 200:
{
  "code": 200,
  "message": "处理成功"
}
```

## 7. 激励服务API (Gamification Service)

### 7.1 获取积分账户

```
GET /api/v1/points/account
Authorization: Bearer {token}

Response 200:
{
  "code": 200,
  "message": "success",
  "data": {
    "userId": 12345,
    "totalPoints": 15000,
    "availablePoints": 12000,
    "frozenPoints": 3000,
    "level": "黄金会员",
    "nextLevelPoints": 20000,
    "rank": {
      "current": 15,
      "total": 10000
    }
  }
}
```

### 7.2 获取积分流水

```
GET /api/v1/points/logs?page=1&size=20
Authorization: Bearer {token}

Response 200:
{
  "code": 200,
  "message": "success",
  "data": {
    "items": [
      {
        "id": 5001,
        "changeType": "earn",
        "points": 50,
        "balanceAfter": 15000,
        "sourceType": "daily_sign_in",
        "description": "每日签到奖励",
        "createdAt": "2024-01-01T08:00:00Z"
      },
      {
        "id": 5002,
        "changeType": "consume",
        "points": -100,
        "balanceAfter": 14900,
        "sourceType": "redeem",
        "description": "兑换礼品",
        "createdAt": "2024-01-01T10:00:00Z"
      }
    ],
    "pagination": {
      "page": 1,
      "size": 20,
      "total": 200,
      "pages": 10
    }
  }
}
```

### 7.3 签到

```
POST /api/v1/gamification/check-in
Authorization: Bearer {token}

Response 200:
{
  "code": 200,
  "message": "签到成功",
  "data": {
    "todayChecked": true,
    "continuousDays": 7,
    "earnedPoints": 50,
    "bonusPoints": 20,
    "totalPoints": 15050
  }
}
```

### 7.4 获取任务列表

```
GET /api/v1/tasks?taskType=daily
Authorization: Bearer {token}

Response 200:
{
  "code": 200,
  "message": "success",
  "data": {
    "tasks": [
      {
        "id": 1,
        "taskCode": "MEASURE_BP_3_TIMES",
        "taskName": "测量血压3次",
        "taskType": "daily",
        "description": "今日测量血压3次",
        "rewardPoints": 30,
        "userProgress": {
          "progress": 66,
          "currentValue": 2,
          "targetValue": 3,
          "completed": false,
          "canClaim": false
        }
      },
      {
        "id": 2,
        "taskCode": "WALK_10000_STEPS",
        "taskName": "步行10000步",
        "taskType": "daily",
        "description": "今日步数达到10000步",
        "rewardPoints": 50,
        "userProgress": {
          "progress": 100,
          "currentValue": 10500,
          "targetValue": 10000,
          "completed": true,
          "canClaim": true
        }
      }
    ]
  }
}
```

### 7.5 领取任务奖励

```
POST /api/v1/tasks/{id}/claim
Authorization: Bearer {token}

Response 200:
{
  "code": 200,
  "message": "领取成功",
  "data": {
    "earnedPoints": 50,
    "earnedMedal": null,
    "totalPoints": 15100
  }
}
```

### 7.6 获取勋章

```
GET /api/v1/medals
Authorization: Bearer {token}

Response 200:
{
  "code": 200,
  "message": "success",
  "data": {
    "earned": [
      {
        "id": 1,
        "medalCode": "FIRST_BLOOD",
        "medalName": "初出茅庐",
        "medalIcon": "https://...",
        "description": "完成首次健康数据录入",
        "earnTime": "2024-01-01T10:00:00Z"
      }
    ],
    "unearned": [
      {
        "id": 2,
        "medalCode": "PERSISTENCE_7",
        "medalName": "坚持七天",
        "medalIcon": "https://...",
        "description": "连续7天完成数据测量",
        "unlockProgress": {
          "current": 5,
          "target": 7,
          "percentage": 71
        }
      }
    ]
  }
}
```

### 7.7 获取排行榜

```
GET /api/v1/rankings?type=points&page=1&size=50
Authorization: Bearer {token}

Response 200:
{
  "code": 200,
  "message": "success",
  "data": {
    "type": "points",
    "items": [
      {
        "rank": 1,
        "userId": 100,
        "username": "健康达人",
        "avatar": "https://...",
        "value": 50000
      }
    ],
    "myRanking": {
      "rank": 15,
      "value": 15000
    }
  }
}
```

## 8. 知识图谱API (Knowledge Service)

### 8.1 知识问答

```
POST /api/v1/knowledge/qa
Authorization: Bearer {token}

Request:
{
  "question": "高血压患者吃什么食物好？"
}

Response 200:
{
  "code": 200,
  "message": "success",
  "data": {
    "answer": "高血压患者建议食用以下食物：\n1. 芹菜：富含钾元素，有助于降低血压\n2. 香蕉：含钾丰富，有助于平衡钠\n3. 燕麦：富含膳食纤维，有助于控制血压\n4. 深海鱼：富含Omega-3脂肪酸",
    "relatedDiseases": ["高血压"],
    "relatedFoods": [
      {"name": "芹菜", "reason": "含钾丰富"},
      {"name": "香蕉", "reason": "有助于平衡钠"}
    ],
    "confidence": 0.92
  }
}
```

### 8.2 知识检索

```
GET /api/v1/knowledge/search?keyword=高血压&type=disease
Authorization: Bearer {token}

Response 200:
{
  "code": 200,
  "message": "success",
  "data": {
    "results": [
      {
        "id": "D001",
        "type": "disease",
        "name": "高血压",
        "nameEn": "Hypertension",
        "icd10": "I10",
        "summary": "动脉血压持续升高的慢性疾病...",
        "tags": ["慢性病", "心血管疾病"]
      }
    ]
  }
}
```

### 8.3 获取疾病相关知识

```
GET /api/v1/knowledge/diseases/{id}/related
Authorization: Bearer {token}

Response 200:
{
  "code": 200,
  "message": "success",
  "data": {
    "disease": {
      "id": "D001",
      "name": "高血压"
    },
    "symptoms": [
      {"name": "头痛", "frequency": "common"},
      {"name": "头晕", "frequency": "common"}
    ],
    "medications": [
      {"name": "氨氯地平", "usage": "口服，每日一次"}
    ],
    "beneficialFoods": [
      {"name": "芹菜", "reason": "含钾丰富"}
    ],
    "recommendedExercises": [
      {"name": "慢跑", "duration": "30分钟"}
    ],
    "complications": [
      {"name": "冠心病", "risk": "high"}
    ]
  }
}
```

## 9. 数据分析API (Analysis Service)

### 9.1 获取健康趋势

```
GET /api/v1/patients/{patientId}/trends?dataType=BLOOD_PRESSURE&period=30d
Authorization: Bearer {token}

Response 200:
{
  "code": 200,
  "message": "success",
  "data": {
    "patientId": 101,
    "dataType": "BLOOD_PRESSURE",
    "period": "30d",
    "trend": "stable",
    "datasets": [
      {
        "label": "收缩压",
        "data": [
          {"date": "2024-01-01", "value": 125},
          {"date": "2024-01-02", "value": 123}
        ]
      },
      {
        "label": "舒张压",
        "data": [
          {"date": "2024-01-01", "value": 82},
          {"date": "2024-01-02", "value": 80}
        ]
      }
    ],
    "summary": {
      "avgSystolic": 125.5,
      "avgDiastolic": 81.2,
      "maxSystolic": 140,
      "minSystolic": 115,
      "trendDirection": "down",
      "changeRate": -2.5
    }
  }
}
```

### 9.2 获取统计报告

```
GET /api/v1/reports/summary?patientId=101&period=2024-01
Authorization: Bearer {token}

Response 200:
{
  "code": 200,
  "message": "success",
  "data": {
    "period": "2024-01",
    "overallHealth": "good",
    "measurements": {
      "totalDays": 25,
      "totalCount": 150,
      "completionRate": 83
    },
    "byType": [
      {
        "dataType": "BLOOD_PRESSURE",
        "count": 75,
        "avgValue": 125.5,
        "status": "normal"
      },
      {
        "dataType": "BLOOD_SUGAR",
        "count": 50,
        "avgValue": 5.8,
        "status": "normal"
      }
    ],
    "alerts": {
      "total": 5,
      "byLevel": {
        "warning": 4,
        "critical": 1
      }
    }
  }
}
```

### 9.3 生成健康报告

```
POST /api/v1/reports/generate
Authorization: Bearer {token}

Request:
{
  "patientId": 101,
  "reportType": "monthly",
  "period": "2024-01",
  "includeSections": ["overview", "trends", "alerts", "advice"]
}

Response 200:
{
  "code": 200,
  "message": "生成中",
  "data": {
    "reportId": "RPT202401001",
    "status": "generating",
    "estimatedTime": 30
  }
}
```

## 10. 错误码体系

### 10.1 通用错误码 (1xxx)

| 错误码 | 说明 |
|--------|------|
| 1001 | 参数验证失败 |
| 1002 | 参数格式错误 |
| 1003 | 必填参数缺失 |
| 1004 | 参数值超出范围 |
| 1010 | 未认证 |
| 1011 | Token过期 |
| 1012 | Token无效 |
| 1013 | 无权限访问 |
| 1020 | 资源不存在 |
| 1021 | 资源已存在 |
| 1022 | 资源冲突 |
| 1030 | 操作频繁 |
| 1031 | 触发限流 |
| 1040 | 系统繁忙 |
| 1041 | 服务降级 |
| 1042 | 维护中 |

### 10.2 用户模块错误码 (2xxx)

| 错误码 | 说明 |
|--------|------|
| 2001 | 用户名已存在 |
| 2002 | 邮箱已存在 |
| 2003 | 手机号已存在 |
| 2004 | 用户不存在 |
| 2005 | 用户被禁用 |
| 2006 | 密码错误 |
| 2007 | 原密码错误 |
| 2010 | 患者档案不存在 |
| 2011 | 患者档案已存在 |

### 10.3 数据模块错误码 (3xxx)

| 错误码 | 说明 |
|--------|------|
| 3001 | 数据类型不支持 |
| 3002 | 数据格式错误 |
| 3003 | 设备未绑定 |
| 3004 | 上报频率过高 |

### 10.4 预警模块错误码 (4xxx)

| 错误码 | 说明 |
|--------|------|
| 4001 | 预警规则不存在 |
| 4002 | 预警规则已存在 |
| 4003 | 预警规则冲突 |
| 4004 | 预警记录不存在 |

### 10.5 激励模块错误码 (5xxx)

| 错误码 | 说明 |
|--------|------|
| 5001 | 积分不足 |
| 5002 | 今日已签到 |
| 5003 | 任务已完成 |
| 5004 | 奖励已领取 |
| 5005 | 勋章已获得 |

## 11. 版本管理策略

### 11.1 版本号规范

```
格式: v{major}.{minor}

major: 主版本，不兼容的API修改
minor: 次版本，向后兼容的功能新增

示例:
v1.0 - 初始版本
v1.1 - 新增接口
v2.0 - 重大变更
```

### 11.2 版本支持策略

| 版本 | 发布时间 | 停止维护 | 停止服务 |
|------|----------|----------|----------|
| v1.0 | 2024-01 | 2025-01 | 2026-01 |
| v2.0 | 2025-06 | 2026-06 | 2027-06 |

### 11.3 版本切换通知

```
响应头:
X-API-Version: v1
X-API-Deprecated: true
X-API-Sunset: 2025-01-01
X-API-Alternative: /api/v2/users
```

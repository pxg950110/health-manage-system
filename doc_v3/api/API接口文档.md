# 健康管理系统 API 接口文档

## 文档信息

| 项目 | 内容 |
|------|------|
| 文档名称 | API接口文档 |
| 版本 | V3.0 |
| 基础路径 | http://localhost:8080/api |
| 更新日期 | 2024年2月 |

---

## 1. 概述

### 1.1 接口规范

- 协议：HTTP/HTTPS
- 数据格式：JSON
- 编码：UTF-8
- 认证方式：JWT Token

### 1.2 认证说明

除登录接口外，其他接口需在请求头中携带Token：

```
Authorization: Bearer {token}
```

### 1.3 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": { },
  "timestamp": 1709000000000
}
```

### 1.4 错误码说明

| 错误码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未授权/Token过期 |
| 403 | 无权限访问 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

---

## 2. 认证接口

### 2.1 用户登录

**请求**
```
POST /auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "123456"
}
```

**响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIs...",
    "expiresIn": 86400,
    "user": {
      "id": 1,
      "username": "admin",
      "fullName": "系统管理员",
      "role": "admin"
    }
  }
}
```

### 2.2 刷新Token

**请求**
```
POST /auth/refresh
Authorization: Bearer {token}
```

**响应**
```json
{
  "code": 200,
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIs...",
    "expiresIn": 86400
  }
}
```

### 2.3 退出登录

**请求**
```
POST /auth/logout
Authorization: Bearer {token}
```

---

## 3. 患者管理接口

### 3.1 获取患者列表

**请求**
```
GET /management/patients/search?name=张三&status=active&page=0&size=10
Authorization: Bearer {token}
```

**参数说明**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| name | String | 否 | 患者姓名（模糊查询） |
| patientNo | String | 否 | 病历号 |
| phone | String | 否 | 手机号 |
| status | String | 否 | 状态：active/hospitalized/discharged/archived |
| riskLevel | String | 否 | 风险等级：low/medium/high/critical |
| page | int | 否 | 页码，默认0 |
| size | int | 否 | 每页数量，默认10 |

**响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [
      {
        "id": 1,
        "patientNo": "P20240001",
        "name": "张三",
        "gender": "male",
        "age": 65,
        "phone": "13900001001",
        "status": "active",
        "riskLevel": "high",
        "tags": [
          { "id": 1, "name": "高血压", "color": "#409eff" }
        ],
        "createdAt": "2024-01-15T10:30:00"
      }
    ],
    "total": 100,
    "page": 0,
    "size": 10
  }
}
```

### 3.2 获取患者详情

**请求**
```
GET /management/patients/{id}
Authorization: Bearer {token}
```

**响应**
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "patientNo": "P20240001",
    "name": "张三",
    "gender": "male",
    "birthDate": "1959-03-15",
    "age": 65,
    "idCard": "310101195903150011",
    "phone": "13900001001",
    "emergencyContact": "张四",
    "emergencyPhone": "13900001002",
    "province": "上海市",
    "city": "浦东新区",
    "address": "张江路100号",
    "bloodType": "A",
    "allergies": ["青霉素"],
    "medicalHistory": ["高血压", "糖尿病"],
    "familyHistory": ["高血压"],
    "status": "active",
    "riskLevel": "high",
    "tags": [],
    "createdAt": "2024-01-15T10:30:00",
    "updatedAt": "2024-01-15T10:30:00"
  }
}
```

### 3.3 创建患者

**请求**
```
POST /management/patients
Authorization: Bearer {token}
Content-Type: application/json

{
  "name": "张三",
  "gender": "male",
  "birthDate": "1959-03-15",
  "phone": "13900001001",
  "idCard": "310101195903150011",
  "bloodType": "A",
  "riskLevel": "low",
  "allergies": ["青霉素"],
  "medicalHistory": ["高血压"]
}
```

**响应**
```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 1,
    "patientNo": "P20240001",
    "name": "张三"
  }
}
```

### 3.4 更新患者

**请求**
```
PUT /management/patients/{id}
Authorization: Bearer {token}
Content-Type: application/json

{
  "name": "张三",
  "phone": "13900001001"
}
```

### 3.5 更新患者状态

**请求**
```
PATCH /management/patients/{id}/status?status=archived
Authorization: Bearer {token}
```

### 3.6 更新风险等级

**请求**
```
PATCH /management/patients/{id}/risk-level?riskLevel=high
Authorization: Bearer {token}
```

### 3.7 AI智能搜索

**请求**
```
POST /management/patients/ai-search
Authorization: Bearer {token}
Content-Type: application/json

{
  "query": "65岁以上有高血压的男性患者",
  "searchType": "hybrid",
  "size": 20
}
```

**响应**
```json
{
  "code": 200,
  "data": {
    "originalQuery": "65岁以上有高血压的男性患者",
    "intent": {
      "type": "search_by_condition",
      "conditions": [
        { "field": "age", "operator": ">=", "value": "65", "displayText": "年龄 ≥ 65岁" },
        { "field": "medicalHistory", "operator": "contains", "value": "高血压", "displayText": "病史包含高血压" },
        { "field": "gender", "operator": "=", "value": "male", "displayText": "性别=男" }
      ]
    },
    "patients": [
      {
        "id": 1,
        "patientNo": "P20240001",
        "name": "张三",
        "score": 0.95,
        "reason": "匹配条件：年龄65岁，有高血压病史，男性"
      }
    ],
    "total": 15,
    "duration": 125,
    "hasMore": false
  }
}
```

### 3.8 获取患者统计

**请求**
```
GET /management/patients/statistics
Authorization: Bearer {token}
```

**响应**
```json
{
  "code": 200,
  "data": {
    "total": 1000,
    "active": 800,
    "hospitalized": 50,
    "discharged": 140,
    "highRisk": 80,
    "criticalRisk": 20
  }
}
```

---

## 4. 慢病管理接口

### 4.1 获取慢病记录列表

**请求**
```
GET /management/chronic?patientId=1&page=0&size=10
Authorization: Bearer {token}
```

### 4.2 创建慢病记录

**请求**
```
POST /management/chronic
Authorization: Bearer {token}
Content-Type: application/json

{
  "patientId": 1,
  "diseaseTypeId": 1,
  "diseaseName": "高血压",
  "diagnosisDate": "2020-01-15",
  "diagnosisHospital": "上海市第一人民医院",
  "severity": "moderate",
  "status": "active",
  "followUpFrequency": 30,
  "treatmentPlan": "规律服药，定期监测血压"
}
```

---

## 5. 随访管理接口

### 5.1 获取随访记录列表

**请求**
```
GET /management/follow-ups?patientId=1&status=completed&page=0&size=10
Authorization: Bearer {token}
```

### 5.2 创建随访记录

**请求**
```
POST /management/follow-ups
Authorization: Bearer {token}
Content-Type: application/json

{
  "patientId": 1,
  "followUpType": "phone",
  "followUpDate": "2024-02-15",
  "symptoms": "无明显不适",
  "vitalSigns": {
    "bloodPressure": [130, 80],
    "heartRate": 72,
    "bloodSugar": 6.5
  },
  "medicationCompliance": "good",
  "conditionAssessment": "stable",
  "intervention": "继续当前治疗方案",
  "nextPlan": "2周后复诊"
}
```

---

## 6. 问卷管理接口

### 6.1 获取问卷模板列表

**请求**
```
GET /questionnaire/templates
Authorization: Bearer {token}
```

### 6.2 获取问卷模板详情

**请求**
```
GET /questionnaire/templates/{id}
Authorization: Bearer {token}
```

### 6.3 创建问卷模板

**请求**
```
POST /questionnaire/templates
Authorization: Bearer {token}
Content-Type: application/json

{
  "name": "高血压随访问卷",
  "description": "用于高血压患者定期随访评估",
  "diseaseType": "高血压",
  "category": "chronic",
  "version": "1.0",
  "questionList": [
    {
      "questionText": "您最近的血压测量值是多少？",
      "questionType": "text",
      "required": true,
      "orderNum": 1
    },
    {
      "questionText": "您是否按时服用降压药物？",
      "questionType": "single",
      "options": "[{\"label\":\"每天按时服用\",\"score\":10},{\"label\":\"偶尔漏服\",\"score\":5}]",
      "required": true,
      "orderNum": 2
    }
  ]
}
```

### 6.4 提交问卷答案

**请求**
```
POST /questionnaire/submit
Authorization: Bearer {token}
Content-Type: application/json

{
  "templateId": 1,
  "patientId": 1,
  "answers": [
    { "questionId": 1, "answer": "130/80mmHg" },
    { "questionId": 2, "answer": "每天按时服用", "score": 10 }
  ],
  "status": "completed"
}
```

---

## 7. CDR数据接口

### 7.1 获取检验报告列表

**请求**
```
GET /cdr/lab/reports?empi=P20240001&examType=血常规&page=0&size=10
Authorization: Bearer {token}
```

### 7.2 获取检验报告详情

**请求**
```
GET /cdr/lab/reports/{id}
Authorization: Bearer {token}
```

**响应**
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "reportNo": "R20240215001",
    "examType": "血常规",
    "reportDate": "2024-02-15T09:30:00",
    "reporterName": "检验科",
    "results": [
      {
        "itemName": "白细胞计数",
        "itemCode": "WBC",
        "resultValue": "6.5",
        "unit": "10^9/L",
        "referenceRange": "4.0-10.0",
        "abnormalFlag": "N"
      },
      {
        "itemName": "血红蛋白",
        "itemCode": "HGB",
        "resultValue": "135",
        "unit": "g/L",
        "referenceRange": "120-160",
        "abnormalFlag": "N"
      }
    ]
  }
}
```

### 7.3 获取检查报告列表

**请求**
```
GET /cdr/exam/reports?empi=P20240001&examType=CT&page=0&size=10
Authorization: Bearer {token}
```

### 7.4 获取诊断记录

**请求**
```
GET /cdr/diagnosis?empi=P20240001&page=0&size=10
Authorization: Bearer {token}
```

### 7.5 获取处方记录

**请求**
```
GET /cdr/prescriptions?empi=P20240001&page=0&size=10
Authorization: Bearer {token}
```

---

## 8. 系统管理接口

### 8.1 获取用户列表

**请求**
```
GET /users?page=0&size=10
Authorization: Bearer {token}
```

### 8.2 获取科室列表

**请求**
```
GET /departments
Authorization: Bearer {token}
```

### 8.3 获取标签列表

**请求**
```
GET /tags?categoryId=1
Authorization: Bearer {token}
```

---

## 9. 动态搜索接口

### 9.1 动态查询

**请求**
```
POST /search/dynamic
Authorization: Bearer {token}
Content-Type: application/json

{
  "conditions": [
    { "field": "age", "operator": ">=", "value": 60 },
    { "field": "riskLevel", "operator": "=", "value": "high" }
  ],
  "page": 0,
  "size": 20,
  "sortBy": "createdAt",
  "sortDir": "desc"
}
```

### 9.2 获取支持的字段

**请求**
```
GET /search/fields
Authorization: Bearer {token}
```

**响应**
```json
{
  "code": 200,
  "data": {
    "fields": [
      {
        "name": "name",
        "label": "患者姓名",
        "type": "string",
        "operators": ["=", "like", "startsWith", "endsWith"]
      },
      {
        "name": "age",
        "label": "年龄",
        "type": "integer",
        "operators": ["=", ">=", "<=", ">", "<", "between"]
      },
      {
        "name": "riskLevel",
        "label": "风险等级",
        "type": "enum",
        "operators": ["=", "in"],
        "options": ["low", "medium", "high", "critical"]
      }
    ]
  }
}
```

---

## 10. AI服务接口

### 10.1 创建对话会话

**请求**
```
POST /management/patients/chat/session
Authorization: Bearer {token}
```

### 10.2 发送对话消息

**请求**
```
POST /management/patients/chat/{sessionId}/message
Authorization: Bearer {token}
Content-Type: application/json

{
  "message": "查找有高血压的老年患者"
}
```

**响应**
```json
{
  "code": 200,
  "data": {
    "sessionId": "xxx",
    "status": "waiting_confirm",
    "messages": [
      {
        "role": "assistant",
        "content": "我理解您要查找：年龄>=65岁且患有高血压的患者，共找到15人。是否确认搜索？",
        "timestamp": 1709000000000
      }
    ],
    "conditions": [
      { "field": "age", "operator": ">=", "value": 65 },
      { "field": "medicalHistory", "operator": "contains", "value": "高血压" }
    ]
  }
}
```

---

*文档结束*

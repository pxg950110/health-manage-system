# CDR系统集成API文档

## 概述

本文档描述了健康管理系统与医院CDR系统的集成接口规范。

## 目录

- [认证方式](#认证方式)
- [诊断数据接口](#诊断数据接口)
- [检验报告接口](#检验报告接口)
- [处方数据接口](#处方数据接口)
- [检查报告接口](#检查报告接口)
- [错误码说明](#错误码说明)

---

## 认证方式

### API Key认证

```http
X-API-Key: your-api-key-here
```

### OAuth2认证

```http
Authorization: Bearer your-access-token
```

获取Token端点: `POST /oauth2/token`

---

## 诊断数据接口

### 获取诊断列表

```http
GET /api/v1/diagnoses
```

**请求参数:**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| patientId | String | 否 | 患者ID |
| startDate | String | 否 | 开始日期 (yyyy-MM-dd) |
| endDate | String | 否 | 结束日期 (yyyy-MM-dd) |
| page | Integer | 否 | 页码，默认0 |
| size | Integer | 否 | 每页数量，默认100 |

**响应示例:**

```json
{
  "success": true,
  "code": "200",
  "message": "成功",
  "data": [
    {
      "diagnosisId": "DX-20260101-001",
      "patientId": "PAT001",
      "visitId": "VISIT001",
      "diagnosisCode": "I10",
      "diagnosisName": "原发性高血压",
      "diagnosisType": "PRIMARY",
      "diagnosisDate": "2026-01-01"
    }
  ],
  "total": 100
}
```

### 获取诊断详情

```http
GET /api/v1/diagnoses/{id}
```

---

## 检验报告接口

### 获取检验报告列表

```http
GET /api/v1/lab-reports
```

**请求参数:**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| patientId | String | 否 | 患者ID |
| reportNo | String | 否 | 报告单号 |
| startDate | String | 否 | 开始日期 |
| endDate | String | 否 | 结束日期 |
| page | Integer | 否 | 页码 |
| size | Integer | 否 | 每页数量 |

**响应示例:**

```json
{
  "success": true,
  "data": [
    {
      "reportId": "LAB-20260101-001",
      "reportNo": "LAB20260101001",
      "patientId": "PAT001",
      "reportDate": "2026-01-01T10:30:00",
      "reportStatus": "FINAL",
      "items": [
        {
          "itemCode": "GLU",
          "itemName": "空腹血糖",
          "resultValue": 7.5,
          "unit": "mmol/L",
          "referenceRange": "3.9-6.1",
          "abnormalFlag": "H"
        }
      ]
    }
  ]
}
```

---

## 处方数据接口

### 获取处方列表

```http
GET /api/v1/prescriptions
```

**响应示例:**

```json
{
  "success": true,
  "data": [
    {
      "prescriptionId": "RX-20260101-001",
      "patientId": "PAT001",
      "visitId": "VISIT001",
      "prescribeDate": "2026-01-01",
      "prescriber": "DR001",
      "items": [
        {
          "drugCode": "DRUG001",
          "drugName": "阿司匹林肠溶片",
          "dosage": "100mg",
          "frequency": "qd",
          "days": 30
        }
      ]
    }
  ]
}
```

---

## 检查报告接口

### 获取检查报告列表

```http
GET /api/v1/exam-reports
```

---

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未授权 |
| 403 | 无权限 |
| 404 | 资源不存在 |
| 429 | 请求过于频繁 |
| 500 | 服务器内部错误 |
| 503 | 服务不可用 |

---

## 联系方式

如有问题，请联系技术支持团队。

- 邮箱: support@health.com
- 电话: 400-xxx-xxxx

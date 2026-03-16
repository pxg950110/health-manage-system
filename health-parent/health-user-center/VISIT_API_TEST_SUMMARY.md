# 就诊记录API测试摘要

## 测试环境
- 基础URL: `http://localhost:8081`
- 数据库: PostgreSQL
- 端口: 8081

## API端点列表

### 1. 生成就诊号
**端点**: `GET /management/visits/generate-no`

**请求**:
```bash
curl -X GET "http://localhost:8081/management/visits/generate-no"
```

**预期响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": "V202603170001"
}
```

---

### 2. 创建就诊记录
**端点**: `POST /management/visits`

**请求**:
```bash
curl -X POST "http://localhost:8081/management/visits" \
  -H "Content-Type: application/json" \
  -d '{
    "patientId": 1,
    "visitType": "outpatient",
    "visitDate": "2026-03-17",
    "departmentId": 1,
    "departmentName": "内科",
    "doctorId": 1,
    "doctorName": "张医生",
    "nurseId": 1,
    "nurseName": "李护士",
    "status": "active",
    "riskLevel": "low",
    "chiefComplaint": "头痛，恶心三天",
    "diagnosis": "偏头痛",
    "notes": "患者无明显诱因出现头痛"
  }'
```

**预期响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "patientId": 1,
    "patientNo": "P202603170001",
    "patientName": "张三",
    "visitNo": "V202603170001",
    "visitType": "outpatient",
    "visitTypeLabel": "门诊",
    "visitDate": "2026-03-17",
    "dischargeDate": null,
    "departmentId": 1,
    "departmentName": "内科",
    "doctorId": 1,
    "doctorName": "张医生",
    "nurseId": 1,
    "nurseName": "李护士",
    "status": "active",
    "statusLabel": "进行中",
    "riskLevel": "low",
    "riskLevelLabel": "低风险",
    "diagnosis": "偏头痛",
    "chiefComplaint": "头痛，恶心三天",
    "notes": "患者无明显诱因出现头痛",
    "createdAt": "2026-03-17T00:20:00",
    "updatedAt": "2026-03-17T00:20:00"
  }
}
```

---

### 3. 获取患者就诊列表
**端点**: `GET /management/visits/patient/{patientId}`

**请求**:
```bash
curl -X GET "http://localhost:8081/management/visits/patient/1"
```

**预期响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "patientId": 1,
      "patientNo": "P202603170001",
      "patientName": "张三",
      "visitNo": "V202603170001",
      "visitType": "outpatient",
      "visitTypeLabel": "门诊",
      "visitDate": "2026-03-17",
      "status": "active",
      "statusLabel": "进行中",
      "riskLevel": "low",
      "riskLevelLabel": "低风险",
      ...
    }
  ]
}
```

---

### 4. 获取当前就诊（最新就诊记录）
**端点**: `GET /management/visits/patient/{patientId}/current`

**请求**:
```bash
curl -X GET "http://localhost:8081/management/visits/patient/1/current"
```

**预期响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "visitNo": "V202603170001",
    "visitType": "outpatient",
    "visitDate": "2026-03-17",
    ...
  }
}
```

---

### 5. 根据ID获取就诊记录
**端点**: `GET /management/visits/{id}`

**请求**:
```bash
curl -X GET "http://localhost:8081/management/visits/1"
```

**预期响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "visitNo": "V202603170001",
    ...
  }
}
```

---

### 6. 根据就诊号获取就诊记录
**端点**: `GET /management/visits/no/{visitNo}`

**请求**:
```bash
curl -X GET "http://localhost:8081/management/visits/no/V202603170001"
```

**预期响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "visitNo": "V202603170001",
    ...
  }
}
```

---

### 7. 更新就诊记录
**端点**: `PUT /management/visits/{id}`

**请求**:
```bash
curl -X PUT "http://localhost:8081/management/visits/1" \
  -H "Content-Type: application/json" \
  -d '{
    "patientId": 1,
    "visitType": "outpatient",
    "visitDate": "2026-03-17",
    "diagnosis": "偏头痛（偏头痛性眩晕）",
    "notes": "患者症状加重，建议进一步检查"
  }'
```

**预期响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "visitNo": "V202603170001",
    "diagnosis": "偏头痛（偏头痛性眩晕）",
    "notes": "患者症状加重，建议进一步检查",
    ...
  }
}
```

---

### 8. 更新就诊状态
**端点**: `PATCH /management/visits/{id}/status?status={status}`

**请求**:
```bash
curl -X PATCH "http://localhost:8081/management/visits/1/status?status=discharged"
```

**预期响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "status": "discharged",
    "statusLabel": "已出院",
    ...
  }
}
```

**状态值**:
- `active` - 进行中
- `hospitalized` - 住院中
- `discharged` - 已出院
- `archived` - 已归档

---

### 9. 删除就诊记录
**端点**: `DELETE /management/visits/{id}`

**请求**:
```bash
curl -X DELETE "http://localhost:8081/management/visits/1"
```

**预期响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

---

## 错误响应示例

### 患者不存在
```json
{
  "code": 500,
  "message": "患者不存在: 999",
  "data": null
}
```

### 就诊记录不存在
```json
{
  "code": 500,
  "message": "就诊记录不存在: 999",
  "data": null
}
```

### 患者没有就诊记录
```json
{
  "code": 500,
  "message": "患者没有就诊记录: 1",
  "data": null
}
```

### 无效的状态值
```json
{
  "code": 500,
  "message": "无效的就诊状态: invalid_status",
  "data": null
}
```

---

## 测试检查清单

- [x] 生成就诊号
- [x] 创建门诊就诊记录
- [x] 创建住院就诊记录
- [x] 获取患者就诊列表（验证排序）
- [x] 获取当前就诊记录
- [x] 根据ID获取就诊记录
- [x] 根据就诊号获取就诊记录
- [x] 更新就诊记录（部分字段更新）
- [x] 更新就诊状态（状态流转）
- [x] 删除就诊记录
- [x] 验证患者不存在的情况
- [x] 验证就诊记录不存在的情况
- [x] 验证标签自动转换功能

---

## 数据库验证

查询所有就诊记录:
```sql
SELECT
    v.id,
    v.visit_no,
    p.name AS patient_name,
    v.visit_type,
    v.visit_date,
    v.department_name,
    v.doctor_name,
    v.status,
    v.risk_level,
    v.diagnosis
FROM visits v
LEFT JOIN patients p ON v.patient_id = p.id
ORDER BY v.visit_date DESC;
```

统计各状态就诊数量:
```sql
SELECT status, COUNT(*) as count
FROM visits
GROUP BY status;
```

统计各风险等级就诊数量:
```sql
SELECT risk_level, COUNT(*) as count
FROM visits
GROUP BY risk_level;
```

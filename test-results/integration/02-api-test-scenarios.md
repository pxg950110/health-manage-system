# API 集成测试场景

**测试时间**: 2026-03-20 20:32:00
**测试范围**: 专病管理模块 API 集成测试

## 1. API 接口清单

### 1.1 专病类型管理 API

| 接口 | 方法 | 路径 | 认证 | 优先级 |
|-----|------|------|------|--------|
| 获取类型列表 | GET | /api/management/special-disease/types | ✅ Required | P0 |
| 获取类型详情 | GET | /api/management/special-disease/types/{id} | ✅ Required | P0 |
| 创建专病类型 | POST | /api/management/special-disease/types | ✅ Required | P1 |
| 更新专病类型 | PUT | /api/management/special-disease/types/{id} | ✅ Required | P1 |
| 删除专病类型 | DELETE | /api/management/special-disease/types/{id} | ✅ Required | P1 |
| 分页查询 | GET | /api/management/special-disease/types/search | ✅ Required | P0 |
| 获取分类列表 | GET | /api/management/special-disease/types/categories | ✅ Required | P2 |
| 获取评估模板 | GET | /api/management/special-disease/types/{id}/assessment-template | ✅ Required | P1 |

### 1.2 专病档案管理 API

| 接口 | 方法 | 路径 | 认证 | 优先级 |
|-----|------|------|------|--------|
| 查询档案列表 | GET | /api/management/special-disease/search | ✅ Required | P0 |
| 获取档案详情 | GET | /api/management/special-disease/{id} | ✅ Required | P0 |
| 创建专病档案 | POST | /api/management/special-disease | ✅ Required | P0 |
| 更新专病档案 | PUT | /api/management/special-disease/{id} | ✅ Required | P0 |
| 删除专病档案 | DELETE | /api/management/special-disease/{id} | ✅ Required | P1 |
| 获取患者档案 | GET | /api/management/special-disease/patient/{patientId} | ✅ Required | P0 |
| 更新档案状态 | PATCH | /api/management/special-disease/{id}/status | ✅ Required | P1 |
| 获取统计数据 | GET | /api/management/special-disease/statistics | ✅ Required | P1 |

### 1.3 专病评估 API

| 接口 | 方法 | 路径 | 认证 | 优先级 |
|-----|------|------|------|--------|
| 获取评估列表 | GET | /api/management/special-disease/{recordId}/assessments | ✅ Required | P0 |
| 获取评估详情 | GET | /api/management/special-disease/{recordId}/assessments/{id} | ✅ Required | P0 |
| 创建评估记录 | POST | /api/management/special-disease/{recordId}/assessments | ✅ Required | P0 |
| 获取最新评估 | GET | /api/management/special-disease/{recordId}/assessments/latest | ✅ Required | P1 |

### 1.4 专病指标 API

| 接口 | 方法 | 路径 | 认证 | 优先级 |
|-----|------|------|------|--------|
| 获取指标记录 | GET | /api/management/special-disease/{recordId}/indicators | ✅ Required | P0 |
| 添加指标记录 | POST | /api/management/special-disease/{recordId}/indicators | ✅ Required | P0 |
| 批量添加指标 | POST | /api/management/special-disease/{recordId}/indicators/batch | ✅ Required | P1 |
| 获取指标趋势 | GET | /api/management/special-disease/{recordId}/indicators/trend | ✅ Required | P1 |
| 获取异常指标 | GET | /api/management/special-disease/{recordId}/indicators/abnormal | ✅ Required | P1 |

### 1.5 随访模板 API

| 接口 | 方法 | 路径 | 认证 | 优先级 |
|-----|------|------|------|--------|
| 获取模板列表 | GET | /api/management/special-disease/follow-templates | ✅ Required | P1 |
| 获取模板详情 | GET | /api/management/special-disease/follow-templates/{id} | ✅ Required | P1 |
| 获取类型模板 | GET | /api/management/special-disease/types/{id}/follow-template | ✅ Required | P1 |

## 2. 测试数据准备

### 2.1 专病类型测试数据

```json
{
  "diseaseCode": "TEST_DISEASE_001",
  "diseaseName": "测试专病类型",
  "icd10Codes": "T00-T99",
  "category": "TEST",
  "description": "用于集成测试的专病类型",
  "status": "active",
  "coreIndicators": [
    {
      "code": "IND_001",
      "name": "测试指标1",
      "unit": "mg/dL",
      "normalRange": "0-100",
      "targetRange": "50-80"
    }
  ]
}
```

### 2.2 专病档案测试数据

```json
{
  "patientId": 1,
  "diseaseTypeId": 1,
  "diagnosisDate": "2026-03-20",
  "diagnosisHospital": "测试医院",
  "diagnosisDoctor": "测试医生",
  "icdCode": "T00.1",
  "severity": "moderate",
  "riskLevel": "medium",
  "stage": "II",
  "complications": ["complication1", "complication2"],
  "managementPlan": "测试管理计划",
  "status": "active"
}
```

### 2.3 评估记录测试数据

```json
{
  "assessmentType": "routine",
  "assessmentDate": "2026-03-20",
  "assessorName": "测试评估师",
  "items": {
    "item1": 10,
    "item2": 20
  },
  "totalScore": 30,
  "riskLevel": "low",
  "recommendations": "定期复查"
}
```

## 3. 测试场景设计

### 3.1 基础功能测试 (P0)

#### 场景1: 专病类型管理完整流程
1. 获取专病类型列表
2. 创建新的专病类型
3. 查询创建的类型
4. 更新类型信息
5. 删除测试类型
6. 验证删除结果

#### 场景2: 专病档案管理完整流程
1. 获取患者档案列表
2. 创建新的专病档案
3. 查询档案详情
4. 更新档案信息
5. 更新档案状态
6. 删除测试档案

#### 场景3: 评估记录管理
1. 创建专病档案
2. 添加评估记录
3. 查询评估历史
4. 获取最新评估
5. 验证评估数据完整性

#### 场景4: 指标监测管理
1. 创建专病档案
2. 添加单个指标记录
3. 批量添加指标记录
4. 查询指标趋势
5. 获取异常指标列表

### 3.2 数据完整性测试 (P0)

#### 场景5: 数据关联测试
1. 创建专病类型
2. 创建对应的专病档案
3. 添加评估记录
4. 添加指标记录
5. 验证数据关联关系

#### 场景6: 并发操作测试
1. 同时创建多个专病档案
2. 同时更新同一档案
3. 验证数据一致性

### 3.3 错误处理测试 (P1)

#### 场景7: 异常情况测试
1. 无效的专病类型ID
2. 无效的患者ID
3. 缺少必填字段
4. 数据格式错误
5. 权限验证失败

#### 场景8: 边界条件测试
1. 空列表查询
2. 分页边界
3. 超长字段
4. 特殊字符处理

### 3.4 性能测试 (P2)

#### 场景9: 大数据量测试
1. 批量创建100个专病档案
2. 查询大量数据
3. 统计接口性能
4. 数据库查询优化验证

## 4. 预期结果

### 4.1 成功标准
- ✅ 所有P0场景100%通过
- ✅ 所有P1场景≥90%通过
- ✅ API响应时间<2秒
- ✅ 数据完整性100%
- ✅ 错误处理覆盖率100%

### 4.2 数据验证点
- 创建返回的ID不为空
- 更新时间戳正确
- 数据关联关系正确
- 分页数据准确
- 统计数据准确

## 5. 测试执行状态

### 当前阻塞
- ❌ **认证服务未运行** - 无法获取认证token
- 影响: 所有需要认证的API测试无法执行

### 可执行测试
- ✅ API接口文档验证
- ✅ 前端组件结构验证
- ✅ 数据库表结构验证
- ✅ 服务注册状态验证

## 6. 后续行动

1. **启动认证服务**
   ```bash
   cd E:\appData\health-manager-system\health-parent\health-auth-service
   mvn spring-boot:run
   ```

2. **验证服务启动**
   ```bash
   curl http://localhost:9101/actuator/health
   ```

3. **获取认证token**
   ```bash
   curl -X POST http://localhost:8080/api/auth/login \
     -H "Content-Type: application/json" \
     -d '{"username":"admin","password":"admin123"}'
   ```

4. **执行API测试**
   - 使用获取的token执行所有P0测试场景
   - 记录测试结果
   - 生成测试报告

---

**状态**: ⏸️ 等待认证服务启动
**下一步**: 启动 health-auth-service 服务

# 就诊记录（Visit）后端API开发文档

## 概述
为健康管理系统开发就诊记录功能，支持患者有多次就诊记录。

## 开发内容

### 1. 实体类 (Entity)
**文件**: `com/health/usercenter/management/entity/Visit.java`

- 表名: `visits`
- 主要字段:
  - id: 主键
  - patientId: 患者ID
  - visitNo: 就诊号（唯一）
  - visitType: 就诊类型（outpatient/inpatient）
  - visitDate: 就诊日期
  - dischargeDate: 出院日期
  - departmentId/Name: 科室信息
  - doctorId/Name: 医生信息
  - nurseId/Name: 护士信息
  - status: 就诊状态（active/hospitalized/discharged/archived）
  - riskLevel: 风险等级（low/medium/high/critical）
  - diagnosis: 诊断
  - chiefComplaint: 主诉
  - notes: 备注
  - createdAt/updatedAt: 时间戳

### 2. Repository 接口
**文件**: `com/health/usercenter/management/repository/VisitRepository.java`

提供的方法:
- `findByPatientIdOrderByVisitDateDesc`: 查询患者的所有就诊记录
- `findFirstByPatientIdOrderByVisitDateDesc`: 查询患者的最新就诊记录
- `findByPatientIdAndStatus`: 查询患者指定状态的就诊记录
- `existsByVisitNo`: 检查就诊号是否存在
- `findByDoctorIdOrderByVisitDateDesc`: 查询医生的所有就诊记录
- `findByDepartmentIdOrderByVisitDateDesc`: 查询科室的所有就诊记录
- `findByVisitDateBetweenOrderByVisitDateDesc`: 查询日期范围内的就诊记录
- `countByPatientId`: 统计患者的就诊次数
- `countByStatus`: 统计指定状态的就诊数量
- `findActiveVisitsForHighRiskPatients`: 查询高风险患者的活跃就诊记录

### 3. Service 服务层
**接口**: `com/health/usercenter/management/service/VisitService.java`
**实现**: `com/health/usercenter/management/service/impl/VisitServiceImpl.java`

核心方法:
- `getVisitsByPatientId(Long patientId)`: 获取患者的所有就诊记录
- `getCurrentVisit(Long patientId)`: 获取患者的当前就诊记录
- `createVisit(CreateVisitRequest request)`: 创建就诊记录
- `updateVisit(Long id, CreateVisitRequest request)`: 更新就诊记录
- `deleteVisit(Long id)`: 删除就诊记录
- `updateVisitStatus(Long id, String status)`: 更新就诊状态
- `getVisitById(Long id)`: 根据ID获取就诊记录
- `getVisitByVisitNo(String visitNo)`: 根据就诊号获取就诊记录
- `generateVisitNo()`: 生成就诊号（格式：V + 年月日 + 4位序号）

### 4. Controller 控制器
**文件**: `com/health/usercenter/management/controller/VisitController.java`

API端点:
- `GET /management/visits/patient/{patientId}`: 获取患者就诊列表
- `GET /management/visits/patient/{patientId}/current`: 获取当前就诊
- `POST /management/visits`: 创建就诊记录
- `PUT /management/visits/{id}`: 更新就诊记录
- `GET /management/visits/{id}`: 获取就诊记录详情
- `GET /management/visits/no/{visitNo}`: 根据就诊号查询
- `DELETE /management/visits/{id}`: 删除就诊记录
- `PATCH /management/visits/{id}/status`: 更新就诊状态
- `GET /management/visits/generate-no`: 生成就诊号

### 5. DTO 数据传输对象
**文件**:
- `com/health/usercenter/management/dto/VisitDTO.java`: 就诊记录DTO
- `com/health/usercenter/management/dto/CreateVisitRequest.java`: 创建就诊请求DTO

VisitDTO包含额外字段:
- patientNo: 患者病历号
- patientName: 患者姓名
- visitTypeLabel: 就诊类型标签（门诊/住院）
- statusLabel: 状态标签（进行中/住院中/已出院/已归档）
- riskLevelLabel: 风险等级标签（低风险/中风险/高风险/危急）

### 6. 数据库脚本
**文件**:
- `database/visits-schema.sql`: 建表脚本
- `database/visits-test-data.sql`: 测试数据脚本

## 业务逻辑

### 状态流转
```
active（进行中）→ hospitalized（住院中）→ discharged（已出院）→ archived（已归档）
```

### 就诊号生成规则
格式：`V + 年月日 + 4位序号`
示例：`V202603170001`

### 风险等级
- low: 低风险
- medium: 中风险
- high: 高风险
- critical: 危急

## 测试

### 运行测试脚本
```bash
# 1. 创建数据库表
psql -U postgres -d health_db -f database/visits-schema.sql

# 2. 插入测试数据
psql -U postgres -d health_db -f database/visits-test-data.sql

# 3. 启动应用
mvn spring-boot:run -pl health-parent/health-user-center

# 4. 运行API测试
bash test-visit-api.sh
```

### 手动测试（使用curl）

```bash
# 1. 生成就诊号
curl -X GET "http://localhost:8081/management/visits/generate-no"

# 2. 创建就诊记录
curl -X POST "http://localhost:8081/management/visits" \
  -H "Content-Type: application/json" \
  -d '{
    "patientId": 1,
    "visitType": "outpatient",
    "visitDate": "2026-03-17",
    "departmentName": "内科",
    "doctorName": "张医生",
    "chiefComplaint": "头痛三天",
    "diagnosis": "偏头痛"
  }'

# 3. 获取患者就诊列表
curl -X GET "http://localhost:8081/management/visits/patient/1"

# 4. 获取当前就诊
curl -X GET "http://localhost:8081/management/visits/patient/1/current"

# 5. 更新就诊状态
curl -X PATCH "http://localhost:8081/management/visits/1/status?status=discharged"

# 6. 删除就诊记录
curl -X DELETE "http://localhost:8081/management/visits/1"
```

## 注意事项

1. **数据完整性**: 所有操作都包含患者存在性验证
2. **唯一性约束**: 就诊号（visitNo）具有唯一性约束
3. **级联删除**: 删除患者时，相关就诊记录会级联删除
4. **时间戳**: createdAt 和 updatedAt 自动管理
5. **标签转换**: DTO会自动将代码转换为中文标签
6. **软删除支持**: 可通过更新status为archived实现软删除

## 技术栈
- Spring Boot 3.x
- Spring Data JPA
- PostgreSQL
- Lombok
- Swagger/OpenAPI

## 后续优化建议

1. **分页支持**: 为查询接口添加分页功能
2. **权限控制**: 添加医生、护士等角色的权限限制
3. **审计日志**: 记录就诊记录的变更历史
4. **报表统计**: 就诊统计、科室统计等功能
5. **缓存优化**: 对频繁查询的数据添加缓存
6. **异步处理**: 对于耗时操作使用异步处理

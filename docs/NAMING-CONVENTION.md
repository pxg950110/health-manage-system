# 全局命名规范

## 文档信息

| 项目 | 内容 |
|------|------|
| 版本 | v1.0 |
| 创建日期 | 2026-02-25 |
| 适用范围 | 全项目 |

---

## 一、命名规范原则

### 1.1 基本原则

1. **一致性**: 相同含义的字段在不同层（实体、DTO、前端）使用相同命名
2. **可读性**: 使用有意义的英文单词，避免缩写
3. **规范性**: 遵循各语言的命名约定

### 1.2 命名约定

| 层级 | 约定 | 示例 |
|------|------|------|
| 数据库表 | snake_case | `patient_info` |
| 数据库列 | snake_case | `patient_id` |
| Java 实体字段 | camelCase | `patientId` |
| Java 方法 | camelCase | `findByPatientId` |
| 前端变量 | camelCase | `patientId` |
| API 参数 | camelCase | `patientId` |

---

## 二、核心字段命名规范

### 2.1 患者相关

| 含义 | 统一命名 | 类型 | 说明 |
|------|----------|------|------|
| 患者ID | `patientId` | Long | 系统内部唯一标识 |
| 患者编号 | `patientNo` | String | 业务编号（如 P000001） |
| EMPI | `empiId` | String | 患者主索引ID |
| 患者姓名 | `patientName` | String | 患者姓名 |
| 患者性别 | `gender` | String | 男/女 |
| 出生日期 | `birthDate` | LocalDate | 出生日期 |
| 身份证号 | `idCard` | String | 身份证号码 |
| 手机号 | `phone` | String | 手机号码 |

**决策**: 
- ✅ `patientId` - 系统内部使用
- ✅ `empiId` - CDR数据域使用（患者主索引）
- ❌ 不再使用 `empi`、`patient_id` 等其他变体

### 2.2 科室相关

| 含义 | 统一命名 | 类型 | 说明 |
|------|----------|------|------|
| 科室ID | `deptId` | Long | 科室内部ID |
| 科室编码 | `deptCode` | String | 科室编码（如 D001） |
| 科室名称 | `deptName` | String | 科室名称 |
| 科室别名 | `deptAlias` | String | 科室简称 |

**决策**:
- ✅ `deptCode` - 业务编码
- ✅ `deptName` - 名称
- ❌ 不再使用 `departmentId`、`dept_id` 等

### 2.3 员工相关

| 含义 | 统一命名 | 类型 | 说明 |
|------|----------|------|------|
| 员工ID | `staffId` | Long | 员工内部ID |
| 员工编码 | `staffCode` | String | 员工编码 |
| 员工姓名 | `staffName` | String | 员工姓名 |
| 员工类型 | `employmentType` | String | 员工类型 |

**决策**:
- ✅ `employmentType` - 员工类型
- ❌ 不再使用 `staffType`

### 2.4 状态相关

| 含义 | 统一命名 | 类型 | 说明 |
|------|----------|------|------|
| 启用状态 | `isActive` | Boolean | true/false |
| 记录状态 | `status` | Integer | 1=正常, 0=禁用 |
| 删除标记 | `isDeleted` | Boolean | 逻辑删除 |

**决策**:
- ✅ `isActive` - 布尔类型状态
- ✅ `status` - 整型状态（多状态值）
- ❌ 不再混用

### 2.5 时间相关

| 含义 | 统一命名 | 类型 |
|------|----------|------|
| 创建时间 | `createdAt` | LocalDateTime |
| 更新时间 | `updatedAt` | LocalDateTime |
| 开始日期 | `startDate` | LocalDate |
| 结束日期 | `endDate` | LocalDate |
| 入院日期 | `admissionDate` | LocalDateTime |
| 出院日期 | `dischargeDate` | LocalDateTime |
| 诊断日期 | `diagnosisDate` | LocalDate |
| 随访日期 | `followUpDate` | LocalDate |

---

## 三、CDR 数据域命名规范

### 3.1 通用字段

| 含义 | 统一命名 | 类型 |
|------|----------|------|
| 就诊ID | `visitId` | String |
| 申请单ID | `orderId` | String |
| 报告ID | `reportId` | String |
| 处方ID | `prescriptionId` | String |

### 3.2 检验相关

| 含义 | 统一命名 | 类型 |
|------|----------|------|
| 检验项目编码 | `itemCode` | String |
| 检验项目名称 | `itemName` | String |
| 检验结果值 | `resultValue` | String |
| 结果单位 | `resultUnit` | String |
| 参考范围 | `referenceRange` | String |
| 异常标志 | `abnormalFlag` | String |

---

## 四、当前代码修改清单

### 4.1 已修复的命名不一致

| 文件 | 旧命名 | 新命名 | 状态 |
|------|--------|--------|------|
| HealthExamRepository | `empiId` | `patientId` | ✅ |
| InpatientAdmissionRepository | `empiId` | `patientId` | ✅ |
| OutpatientVisitRepository | `empiId` | `patientId` | ✅ |
| DictDepartmentRepository | `d.name` | `d.deptName` | ✅ |
| DepartmentRepository | `d.name` | `d.deptName` | ✅ |
| DictStaffRepository | `staffType` | `employmentType` | ✅ |
| DiseaseTypeRepository | `isActive` | `status` | ✅ |

### 4.2 待确认的命名

| 当前使用 | 建议统一 | 影响范围 | 状态 |
|----------|----------|----------|------|
| `patientId` / `empiId` | 需决策 | 患者相关实体 | ⏳ |
| `deptCode` / `deptId` | `deptCode` | 科室相关 | ⏳ |

---

## 五、命名检查脚本

```bash
# 检查命名不一致
grep -r "empiId" --include="*.java" | grep -v "empiId.*String"
grep -r "patientId" --include="*.java" | grep -v "patientId.*Long"
```

---

## 六、命名规范执行

### 6.1 新增代码

- 所有新增代码必须遵循本规范
- 代码审查时检查命名是否符合规范

### 6.2 现有代码

- 逐步修改不符合规范的命名
- 优先修改高频使用的字段

### 6.3 检查清单

| 检查项 | 状态 |
|--------|------|
| 实体类字段命名 | ⏳ 进行中 |
| Repository 方法命名 | ⏳ 进行中 |
| DTO 字段命名 | ⏳ 待开始 |
| 前端变量命名 | ⏳ 待开始 |

---

## 七、附录

### A. 常见命名对照表

| 中文 | 英文 | Java命名 | DB命名 |
|------|------|----------|--------|
| 患者 | patient | patientId | patient_id |
| 科室 | department | deptCode | dept_code |
| 医生 | doctor | doctorId | doctor_id |
| 诊断 | diagnosis | diagnosisName | diagnosis_name |
| 处方 | prescription | prescriptionId | prescription_id |
| 随访 | follow-up | followUpDate | follow_up_date |

### B. 禁用命名

| 禁用 | 原因 | 替代方案 |
|------|------|----------|
| `id` | 太通用，易混淆 | `patientId`, `orderId` |
| `name` | 太通用 | `patientName`, `deptName` |
| `type` | 太通用 | `visitType`, `examType` |
| `flag` | 不够明确 | `isActive`, `isDeleted` |

---

*文档版本: v1.0*
*最后更新: 2026-02-25*

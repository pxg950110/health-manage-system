# 前后端接口修复设计文档

> **创建日期:** 2026-03-27
> **状态:** 评审通过
> **版本:** v1.1

## 背景

经过代码审查，发现前后端接口存在以下问题：
1. 前端部分 API 返回 Mock 数据而非真实调用
2. 部分前端调用的接口后端未实现
3. 后端部分功能标记为 TODO 未完成
4. 代码中存在死代码
5. **前后端状态枚举不一致**（新增发现）

## 修复策略

采用**分阶段修复**策略，按优先级逐步实施：

- **第一阶段**：高优先级 - 影响核心功能的接口
- **第二阶段**：中优先级 - 功能不完整但可降级处理
- **第三阶段**：低优先级 - 代码清理

---

## 前置说明

### API 路径前缀约定

- **前端 `client.ts`** 已配置 `baseURL: '/api'`
- **后端网关** 统一添加 `/api` 前缀
- 因此前端调用路径**不需要**包含 `/api` 前缀

示例：
- 前端调用：`/chronic-disease-config/list`
- 实际请求：`/api/chronic-disease-config/list`

### 状态枚举映射

**问题发现：** 前后端状态定义不一致

| 端 | 状态值 |
|----|--------|
| 后端 | `DRAFT`, `PUBLISHED`, `ARCHIVED` |
| 前端 | `'active'`, `'inactive'` |

**解决方案：** 前端类型需要与后端对齐

```typescript
// 修复后的类型定义 (types/chronic-disease.ts)

// ChronicDiseaseConfig 接口
status: 'draft' | 'published' | 'archived'

// ChronicDiseaseConfigRequest 接口
status?: 'draft' | 'published' | 'archived'

// PaginationParams 接口
status?: 'draft' | 'published' | 'archived' | 'all'
```

---

## 第一阶段：高优先级修复

### 1.1 后端新增 toggle-status 接口

**问题：** 前端调用 `POST /chronic-disease-config/{id}/toggle-status`，但后端无此接口。

**解决方案：** 后端新增接口，实现 `published` ↔ `archived` 切换

**文件：** `health-parent/health-data-center/src/main/java/com/health/datacenter/chronic-disease/controller/ChronicDiseaseConfigController.java`

```java
@Operation(summary = "切换状态", description = "切换专病配置的发布/归档状态")
@PostMapping("/{id}/toggle-status")
public Result<ChronicDiseaseConfigDTO> toggleStatus(
        @Parameter(description = "配置ID") @PathVariable String id) {
    String operator = String.valueOf(UserContext.getCurrentUserId());
    ChronicDiseaseConfigDTO config = configService.toggleStatus(id, operator);
    return Result.success("状态切换成功", config);
}
```

**Service 层：** `ChronicDiseaseConfigServiceImpl.java` 新增：

```java
public ChronicDiseaseConfigDTO toggleStatus(String id, String operator) {
    ChronicDiseaseConfigDTO config = getConfig(id);
    String currentStatus = config.getStatus();
    String newStatus;

    // 状态切换逻辑：published ↔ archived
    if ("published".equalsIgnoreCase(currentStatus)) {
        newStatus = "archived";
    } else if ("archived".equalsIgnoreCase(currentStatus)) {
        newStatus = "published";
    } else {
        // draft 状态不允许直接切换，需先发布
        throw new BusinessException("草稿状态需先发布才能切换");
    }

    UpdateChronicDiseaseConfigRequest request = new UpdateChronicDiseaseConfigRequest();
    request.setStatus(newStatus);
    return updateConfig(id, request, operator);
}
```

### 1.2 前端状态类型修复

**文件：** `frontend/web-admin/src/types/chronic-disease.ts`

需要修复所有涉及 status 字段的类型：

```typescript
// 修复前
status: 'active' | 'inactive'

// 修复后
status: 'draft' | 'published' | 'archived'
```

同时修复 `ChronicDiseaseConfigRequest` 和 `PaginationParams` 中的 status：

```typescript
// ChronicDiseaseConfigRequest
status?: 'draft' | 'published' | 'archived'

// PaginationParams（查询参数）
status?: 'draft' | 'published' | 'archived' | 'all'
```

更新 `stores/chronic-disease.ts` 中的计算属性：

```typescript
// 修复前
const activeDiseases = computed(() =>
  chronicDiseases.value.filter(d => d.status === 'active')
)

// 修复后
const activeDiseases = computed(() =>
  chronicDiseases.value.filter(d => d.status === 'published')
)
```

更新 `stores/chronic-disease.ts` 中的 toggleStatus Mock 逻辑：

```typescript
// 修复前（第218-219行）
chronicDiseases.value[index].status =
  chronicDiseases.value[index].status === 'active' ? 'inactive' : 'active'

// 修复后（与后端行为一致：published ↔ archived，draft 不允许切换）
const currentStatus = chronicDiseases.value[index].status
if (currentStatus === 'draft') {
  throw new Error('草稿状态需先发布才能切换')
}
chronicDiseases.value[index].status =
  currentStatus === 'published' ? 'archived' : 'published'
```

**注意：** 后端返回大写枚举值（DRAFT/PUBLISHED/ARCHIVED），前端需转换为小写：

```typescript
// API 响应处理
const normalizedStatus = response.status.toLowerCase()
```
```

### 1.3 患者相关后端接口实现

**问题：** 前端 `patient.ts` 中 `getChronicDiseases`、`getFollowUps`、`getHealthRecords` 返回空数组。

**解决方案：** 后端新增三个接口

**文件：** `health-parent/health-user-center/src/main/java/com/health/usercenter/management/controller/PatientController.java`

| 接口 | HTTP方法 | 路径 | 说明 |
|------|----------|------|------|
| 获取慢病记录 | GET | `/management/patients/{id}/chronic-diseases` | 返回患者的慢性病记录列表 |
| 获取随访记录 | GET | `/management/patients/{id}/follow-ups` | 返回患者的随访记录列表 |
| 获取健康档案 | GET | `/management/patients/{id}/health-records` | 返回患者的健康档案列表 |

**依赖服务验证：**
- ✅ `PatientChronicDiseaseServiceImpl` - 已存在于 `health-data-center`
- ✅ `FollowUpServiceImpl` - 已存在于 `health-user-center`
- ✅ `HealthRecordService` - 已存在于 `health-data-center`

**返回 DTO 定义：**

```java
// 患者慢病记录 DTO (PatientChronicDiseaseDTO.java)
public class PatientChronicDiseaseDTO {
    private Long id;
    private Long patientId;
    private String diseaseCode;
    private String diseaseName;
    private String stage;
    private LocalDate diagnosisDate;
    private String status;
    private LocalDateTime createdAt;
}

// 患者随访记录 DTO (PatientFollowUpDTO.java)
public class PatientFollowUpDTO {
    private Long id;
    private Long patientId;
    private String followUpType;
    private LocalDate followUpDate;
    private String status;
    private String notes;
    private LocalDateTime createdAt;
}

// 患者健康档案 DTO (PatientHealthRecordDTO.java)
public class PatientHealthRecordDTO {
    private Long id;
    private Long patientId;
    private String recordType;
    private String recordDate;
    private String content;
    private LocalDateTime createdAt;
}
```

### 1.4 前端 patient.ts 修复

**问题：**
1. 三个方法返回 Mock 空数组
2. `getImportTemplate` 存在死代码

**文件：** `frontend/web-admin/src/api/patient.ts`

**修复内容：**

```typescript
// 修复前（第343-347行）
getChronicDiseases: async (_patientId: number | string): Promise<{ data: any[] }> => {
  // TODO: 后端接口待实现，暂时返回空数组
  return Promise.resolve({ data: [] })
},

// 修复后
getChronicDiseases: async (patientId: number | string): Promise<{ data: any[] }> => {
  return request.get(`/management/patients/${patientId}/chronic-diseases`)
},
```

同样修复 `getFollowUps` 和 `getHealthRecords`。

**死代码清理（第262行第二个 return 语句）：**

```typescript
// 修复前
getImportTemplate: async (): Promise<{ data: { templateUrl: string } }> => {
  return request.get('/management/patients/import/template')
  return Promise.resolve({ data: { templateUrl: '/templates/patient_import_template.xlsx' } })  // 删除此行（死代码）
},

// 修复后
getImportTemplate: async (): Promise<{ data: { templateUrl: string } }> => {
  return request.get('/management/patients/import/template')
},
```

---

## 第二阶段：中优先级修复

### 2.1 chronic-disease.ts Store 对接真实 API

**问题：** Store 中所有方法使用 Mock 数据（从 `@/api/chronic-disease-config` 导入的 mock 数据）

**文件：** `frontend/web-admin/src/stores/chronic-disease.ts`

**修改方法：**

| 方法 | 当前实现 | 修改为 |
|------|----------|--------|
| `fetchChronicDiseases` | `mockChronicDiseases` | `getChronicDiseaseList()` |
| `fetchChronicDisease` | `mockChronicDiseases.find()` | `getChronicDiseaseDetail(id)` |
| `createDisease` | 本地 Mock 创建 | `createChronicDisease(data)` |
| `updateDisease` | 本地 Mock 更新 | `updateChronicDisease(id, data)` |
| `deleteDisease` | 本地过滤删除 | `deleteChronicDisease(id)` |
| `toggleStatus` | 本地切换状态 | `toggleChronicDiseaseStatus(id)` |
| `fetchComponentLibraries` | `mockComponentLibraries` | `getAllComponentLibraries()` |

**错误处理策略：**

```typescript
async function fetchChronicDiseases(params?: { page?: number; pageSize?: number; keyword?: string }) {
  loading.value = true
  try {
    const response = await getChronicDiseaseList(params)
    chronicDiseases.value = response.list || response.records || []
    total.value = response.total || 0
  } catch (error) {
    console.error('Failed to fetch chronic diseases:', error)
    // 降级策略：保持空数组，显示错误提示
    chronicDiseases.value = []
    total.value = 0
    throw error
  } finally {
    loading.value = false
  }
}
```

### 2.2 慢病配置 TODO 功能实现

**文件：** `health-parent/health-data-center/src/main/java/com/health/datacenter/chronic-disease/controller/ChronicDiseaseConfigController.java`

| 接口 | 路径 | 当前状态 | 实现说明 |
|------|------|----------|----------|
| 导出配置 | `GET /{id}/export` | 返回占位文本 | 将配置序列化为 JSON 并触发下载 |
| 导入配置 | `POST /import` | 返回占位文本 | 解析上传的 JSON 文件并创建配置 |
| 预览配置 | `POST /preview` | 返回占位文本 | 根据请求参数生成预览数据 |
| 测试识别规则 | `POST /{id}/test-identification` | 返回占位文本 | 测试患者识别规则匹配 |

---

## 第三阶段：低优先级修复

### 3.1 代码清理

**文件：** `frontend/web-admin/src/api/patient.ts`

- 删除 `getImportTemplate` 方法中的死代码（第262行）

### 3.2 后续优化项（不在本次范围）

- 统一后端返回字段命名规范（camelCase vs snake_case）
- `dashboard.ts` 类型定义简化
- 组件库管理接口完善

---

## 文件修改清单

| 完整文件路径 | 修改类型 | 阶段 |
|--------------|----------|------|
| `health-parent/health-data-center/src/main/java/com/health/datacenter/chronic-disease/controller/ChronicDiseaseConfigController.java` | 新增接口 | 1 |
| `health-parent/health-data-center/src/main/java/com/health/datacenter/chronic-disease/service/impl/ChronicDiseaseConfigServiceImpl.java` | 新增方法 | 1 |
| `health-parent/health-user-center/src/main/java/com/health/usercenter/management/controller/PatientController.java` | 新增3个接口 | 1 |
| `health-parent/health-user-center/src/main/java/com/health/usercenter/management/service/PatientService.java` | 新增方法 | 1 |
| `frontend/web-admin/src/api/patient.ts` | 移除Mock/死代码 | 1 |
| `frontend/web-admin/src/types/chronic-disease.ts` | 状态类型修复 | 1 |
| `frontend/web-admin/src/stores/chronic-disease.ts` | 对接真实API | 2 |
| `health-parent/health-data-center/src/main/java/com/health/datacenter/chronic-disease/controller/ChronicDiseaseConfigController.java` | 实现TODO | 2 |

---

## 测试要点

### 第一阶段测试：
- [ ] 验证 `toggle-status` 接口状态切换正确（published ↔ archived）
- [ ] 验证 draft 状态调用 toggle-status 返回错误提示
- [ ] 验证患者详情页慢病/随访/健康档案数据加载
- [ ] 验证前端状态类型与后端一致

### 第二阶段测试：
- [ ] 验证慢病配置列表页数据加载
- [ ] 验证慢病配置创建后列表正确显示
- [ ] 验证慢病配置编辑后数据正确更新
- [ ] 验证慢病配置删除后列表不再显示该记录
- [ ] 验证 API 调用失败时显示错误提示

### 回归测试：
- [ ] 确保现有功能不受影响
- [ ] 验证错误处理正常

---

## 风险与缓解

| 风险 | 影响 | 缓解措施 |
|------|------|----------|
| API 返回格式不匹配 | 前端显示异常 | 仔细比对类型定义，使用可选链处理 |
| 后端依赖服务返回空 | 接口返回空数据 | 前端添加空状态处理 |
| 状态类型变更影响现有代码 | 功能异常 | 全局搜索替换，确保所有引用更新 |

---

## 回滚策略

如果修复后出现问题，可通过以下方式回滚：

1. **前端回滚：**
   - 恢复 `patient.ts` 中的 Mock 返回
   - 恢复 `chronic-disease.ts` store 中的 Mock 数据
   - 恢复 `types/chronic-disease.ts` 中的状态类型

2. **后端回滚：**
   - 移除新增的接口方法
   - 恢复 TODO 占位返回

---

## 验收标准

- [ ] 所有 Mock 数据替换为真实 API 调用
- [ ] `toggle-status` 接口正常工作（published ↔ archived）
- [ ] 患者详情页显示慢病/随访/健康档案数据
- [ ] 创建专病配置后列表正确显示
- [ ] 切换状态后状态值正确更新
- [ ] 删除后列表不再显示该记录
- [ ] 无死代码残留
- [ ] 前后端状态类型一致

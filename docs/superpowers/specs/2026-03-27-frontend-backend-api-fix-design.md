# 前后端接口修复设计文档

> **创建日期:** 2026-03-27
> **状态:** 待审批

## 背景

经过代码审查，发现前后端接口存在以下问题：
1. 前端部分 API 返回 Mock 数据而非真实调用
2. 部分前端调用的接口后端未实现
3. 后端部分功能标记为 TODO 未完成
4. 代码中存在死代码

## 修复策略

采用**分阶段修复**策略，按优先级逐步实施：

- **第一阶段**：高优先级 - 影响核心功能的接口
- **第二阶段**：中优先级 - 功能不完整但可降级处理
- **第三阶段**：低优先级 - 代码清理

---

## 第一阶段：高优先级修复

### 1.1 后端新增 toggle-status 接口

**问题：** 前端调用 `POST /chronic-disease-config/{id}/toggle-status`，但后端无此接口。

**解决方案：** 后端新增接口

**文件：** `health-parent/health-data-center/src/main/java/com/health/datacenter/chronic-disease/controller/ChronicDiseaseConfigController.java`

```java
@Operation(summary = "切换状态", description = "切换专病配置的启用/停用状态")
@PostMapping("/{id}/toggle-status")
public Result<ChronicDiseaseConfigDTO> toggleStatus(
        @Parameter(description = "配置ID") @PathVariable String id) {
    String operator = String.valueOf(UserContext.getCurrentUserId());
    ChronicDiseaseConfigDTO config = configService.toggleStatus(id, operator);
    return Result.success("状态切换成功", config);
}
```

**Service 层：** `ChronicDiseaseConfigService.java` 新增：

```java
public ChronicDiseaseConfigDTO toggleStatus(String id, String operator) {
    ChronicDiseaseConfigDTO config = getConfig(id);
    String newStatus = "active".equals(config.getStatus()) ? "inactive" : "active";
    UpdateChronicDiseaseConfigRequest request = new UpdateChronicDiseaseConfigRequest();
    request.setStatus(newStatus);
    return updateConfig(id, request, operator);
}
```

### 1.2 患者相关后端接口实现

**问题：** 前端 `patient.ts` 中 `getChronicDiseases`、`getFollowUps`、`getHealthRecords` 返回空数组。

**解决方案：** 后端新增三个接口

**文件：** `health-parent/health-user-center/src/main/java/com/health/usercenter/management/controller/PatientController.java`

| 接口 | HTTP方法 | 路径 | 说明 |
|------|----------|------|------|
| 获取慢病记录 | GET | `/management/patients/{id}/chronic-diseases` | 返回患者的慢性病记录列表 |
| 获取随访记录 | GET | `/management/patients/{id}/follow-ups` | 返回患者的随访记录列表 |
| 获取健康档案 | GET | `/management/patients/{id}/health-records` | 返回患者的健康档案列表 |

**实现说明：**
- 复用现有的 `PatientChronicDiseaseService`、`FollowUpService`、`HealthRecordService`
- 返回格式统一使用 `Result<List<DTO>>`

### 1.3 前端 patient.ts 修复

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

**死代码清理（第260-262行）：**

```typescript
// 修复前
getImportTemplate: async (): Promise<{ data: { templateUrl: string } }> => {
  return request.get('/management/patients/import/template')
  return Promise.resolve({ data: { templateUrl: '/templates/patient_import_template.xlsx' } })  // 删除此行
},
```

---

## 第二阶段：中优先级修复

### 2.1 chronic-disease.ts Store 对接真实 API

**问题：** Store 中所有方法使用 Mock 数据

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

**注意事项：**
- 需处理 API 返回格式与现有类型的兼容
- 保留错误处理逻辑

### 2.2 慢病配置 TODO 功能实现

**文件：** `ChronicDiseaseConfigController.java`

| 接口 | 当前状态 | 实现说明 |
|------|----------|----------|
| `GET /{id}/export` | 返回占位文本 | 将配置序列化为 JSON 并返回下载链接 |
| `POST /import` | 返回占位文本 | 解析上传的 JSON 文件并创建配置 |
| `POST /preview` | 返回占位文本 | 根据请求参数生成预览数据 |

---

## 第三阶段：低优先级修复

### 3.1 代码清理

**文件：** `frontend/web-admin/src/api/patient.ts`

- 删除 `getImportTemplate` 方法中的死代码（第262行）

### 3.2 后续优化项（不在本次范围）

- 统一后端返回字段命名规范（camelCase vs snake_case）
- `dashboard.ts` 类型定义简化

---

## 文件修改清单

| 文件路径 | 修改类型 | 阶段 |
|----------|----------|------|
| `health-data-center/.../ChronicDiseaseConfigController.java` | 新增接口 | 1 |
| `health-data-center/.../ChronicDiseaseConfigService.java` | 新增方法 | 1 |
| `health-user-center/.../PatientController.java` | 新增3个接口 | 1 |
| `health-user-center/.../PatientService.java` | 新增方法 | 1 |
| `frontend/web-admin/src/api/patient.ts` | 移除Mock/死代码 | 1 |
| `frontend/web-admin/src/stores/chronic-disease.ts` | 对接真实API | 2 |
| `health-data-center/.../ChronicDiseaseConfigController.java` | 实现TODO | 2 |

---

## 测试要点

1. **第一阶段测试：**
   - 验证 `toggle-status` 接口状态切换正确
   - 验证患者详情页慢病/随访/健康档案数据加载

2. **第二阶段测试：**
   - 验证慢病配置列表页数据加载
   - 验证慢病配置创建/编辑/删除功能

3. **回归测试：**
   - 确保现有功能不受影响
   - 验证错误处理正常

---

## 风险与缓解

| 风险 | 影响 | 缓解措施 |
|------|------|----------|
| API 返回格式不匹配 | 前端显示异常 | 仔细比对类型定义，必要时调整 |
| 后端依赖服务未就绪 | 接口返回空数据 | 添加适当的空数据处理 |

---

## 验收标准

- [ ] 所有 Mock 数据替换为真实 API 调用
- [ ] `toggle-status` 接口正常工作
- [ ] 患者详情页显示慢病/随访/健康档案数据
- [ ] 慢病配置管理功能完整可用
- [ ] 无死代码残留

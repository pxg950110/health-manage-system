# 前后端接口修复实施计划

> ⚠️ **已废弃 - DEPRECATED**
>
> **废弃日期**: 2026-03-28
> **废弃原因**: 历史任务清理
> **状态**: 此计划已停止执行，不再维护
>
> ---

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 修复前后端接口问题，包括 Mock 数据替换、缺失接口实现、状态类型统一和死代码清理

**Architecture:** 分三阶段实施
 高优先级先修复核心功能接口， 中优先级对接真实 API， 低优先级清理代码

**Tech Stack:** Java 17, Spring Boot 3.2, Vue 3, TypeScript, Axios

**Spec Document:** `docs/superpowers/specs/2026-03-27-frontend-backend-api-fix-design.md`

---

## File Structure

### 后端文件

| 文件 | 职责 | 操作 |
|------|------|------|
| `health-data-center/.../ChronicDiseaseConfigController.java` | 专病配置控制器 | 新增 toggle-status 接口 |
| `health-data-center/.../ChronicDiseaseConfigServiceImpl.java` | 专病配置服务实现 | 新增 toggleStatus 方法 |
| `health-user-center/.../PatientController.java` | 患者控制器 | 新增 3 个接口 |
| `health-user-center/.../PatientService.java` | 患者服务 | 新增 3 个方法 |

### 前端文件

| 文件 | 职责 | 操作 |
|------|------|------|
| `frontend/web-admin/src/api/patient.ts` | 患者 API | 移除 Mock、清理死代码 |
| `frontend/web-admin/src/types/chronic-disease.ts` | 慢病类型定义 | 修复状态类型 |
| `frontend/web-admin/src/stores/chronic-disease.ts` | 慢病状态管理 | 对接真实 API |

---

## 第一阶段： 高优先级修复

### Task 1: 后端新增 toggle-status 接口

**Files:**
- Modify: `health-parent/health-data-center/src/main/java/com/health/datacenter/chronicdisease/controller/ChronicDiseaseConfigController.java`
- Modify: `health-parent/health-data-center/src/main/java/com/health/datacenter/chronicdisease/service/impl/ChronicDiseaseConfigServiceImpl.java`
- Modify: `health-parent/health-data-center/src/main/java/com/health/datacenter/chronicdisease/service/ChronicDiseaseConfigService.java`

- [ ] **Step 1: 在 Controller 中新增接口**

```java
// ChronicDiseaseConfigController.java

@Operation(summary = "切换状态", description = "切换专病配置的发布/归档状态")
@PostMapping("/{id}/toggle-status")
public Result<ChronicDiseaseConfigDTO> toggleStatus(
        @Parameter(description = "配置ID") @PathVariable String id) {
    String operator = String.valueOf(UserContext.getCurrentUserId());
    ChronicDiseaseConfigDTO config = configService.toggleStatus(id, operator);
    return Result.success("状态切换成功", config);
}
```

- [ ] **Step 2: 在 Service 接口中新增方法声明**

```java
// ChronicDiseaseConfigService.java

ChronicDiseaseConfigDTO toggleStatus(String id, String operator);
```

- [ ] **Step 3: 在 ServiceImpl 中实现方法**

```java
// ChronicDiseaseConfigServiceImpl.java

@Override
public ChronicDiseaseConfigDTO toggleStatus(String id, String operator) {
    ChronicDiseaseConfigDTO config = getConfig(id);
    String currentStatus = config.getStatus();
    String newStatus;

    if ("published".equalsIgnoreCase(currentStatus)) {
        newStatus = "archived";
    } else if ("archived".equalsIgnoreCase(currentStatus)) {
        newStatus = "published";
    } else {
        throw new BusinessException("草稿状态需先发布才能切换");
    }

    UpdateChronicDiseaseConfigRequest request = new UpdateChronicDiseaseConfigRequest();
    request.setStatus(newStatus);
    return updateConfig(id, request, operator);
}
```

- [ ] **Step 4: 验证编译**

Run: `cd health-parent && mvn compile -pl health-data-center -q`
Expected: BUILD SUCCESS

- [ ] **Step 5: Commit**

```bash
git add health-parent/health-data-center/src/main/java/com/health/datacenter/chronicdisease/controller/ChronicDiseaseConfigController.java health-parent/health-data-center/src/main/java/com/health/datacenter/chronicdisease/service/ChronicDiseaseConfigService.java health-parent/health-data-center/src/main/java/com/health/datacenter/chronicdisease/service/impl/ChronicDiseaseConfigServiceImpl.java
git commit -m "$(cat <<'EOF'
feat(chronic-disease): add toggle-status API

- Add POST /{id}/toggle-status endpoint
- Support published <-> archived status toggle
- Block draft status toggle with error message

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>
EOF
)"
```

---

### Task 2: 后端新增患者相关接口

**Files:**
- Modify: `health-parent/health-user-center/src/main/java/com/health/usercenter/management/controller/PatientController.java`
- Modify: `health-parent/health-user-center/src/main/java/com/health/usercenter/management/service/PatientService.java`

- [ ] **Step 1: 在 PatientController 中新增三个接口**

```java
// PatientController.java

@Operation(summary = "获取患者慢病记录", description = "获取患者的慢性病记录列表")
@GetMapping("/{id}/chronic-diseases")
public Result<List<PatientChronicDiseaseDTO>> getChronicDiseases(
        @Parameter(description = "患者ID") @PathVariable Long id) {
    List<PatientChronicDiseaseDTO> records = patientService.getChronicDiseases(id);
    return Result.success(records);
}

@Operation(summary = "获取患者随访记录", description = "获取患者的随访记录列表")
@GetMapping("/{id}/follow-ups")
public Result<List<PatientFollowUpDTO>> getFollowUps(
        @Parameter(description = "患者ID") @PathVariable Long id) {
    List<PatientFollowUpDTO> records = patientService.getFollowUps(id);
    return Result.success(records);
}

@Operation(summary = "获取患者健康档案", description = "获取患者的健康档案列表")
@GetMapping("/{id}/health-records")
public Result<List<PatientHealthRecordDTO>> getHealthRecords(
        @Parameter(description = "患者ID") @PathVariable Long id) {
    List<PatientHealthRecordDTO> records = patientService.getHealthRecords(id);
    return Result.success(records);
}
```

- [ ] **Step 2: 创建 DTO 类**

```java
// dto/PatientChronicDiseaseDTO.java
package com.health.usercenter.management.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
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

// dto/PatientFollowUpDTO.java
package com.health.usercenter.management.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class PatientFollowUpDTO {
    private Long id;
    private Long patientId;
    private String followUpType;
    private LocalDate followUpDate;
    private String status;
    private String notes;
    private LocalDateTime createdAt;
}

// dto/PatientHealthRecordDTO.java
package com.health.usercenter.management.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PatientHealthRecordDTO {
    private Long id;
    private Long patientId;
    private String recordType;
    private String recordDate;
    private String content;
    private LocalDateTime createdAt;
}
```

- [ ] **Step 3: 在 PatientService 中新增方法**

```java
// PatientService.java

List<PatientChronicDiseaseDTO> getChronicDiseases(Long patientId);
List<PatientFollowUpDTO> getFollowUps(Long patientId);
List<PatientHealthRecordDTO> getHealthRecords(Long patientId);
```

- [ ] **Step 4: 在 PatientServiceImpl 中实现方法**

```java
// PatientServiceImpl.java

@Override
public List<PatientChronicDiseaseDTO> getChronicDiseases(Long patientId) {
    // 调用 health-data-center 的服务或本地实现
    return patientChronicDiseaseRepository.findByPatientId(patientId)
        .stream()
        .map(this::convertToDTO)
        .collect(Collectors.toList());
}

@Override
public List<PatientFollowUpDTO> getFollowUps(Long patientId) {
    return followUpRepository.findByPatientId(patientId)
        .stream()
        .map(this::convertToFollowUpDTO)
        .collect(Collectors.toList());
}

@Override
public List<PatientHealthRecordDTO> getHealthRecords(Long patientId) {
    return healthRecordRepository.findByPatientId(patientId)
        .stream()
        .map(this::convertToHealthRecordDTO)
        .collect(Collectors.toList());
}
```

- [ ] **Step 5: 验证编译**

Run: `cd health-parent && mvn compile -pl health-user-center -q`
Expected: BUILD SUCCESS

- [ ] **Step 6: Commit**

```bash
git add health-parent/health-user-center/src/main/java/com/health/usercenter/management/
git commit -m "$(cat <<'EOF'
feat(patient): add chronic-diseases, follow-ups, health-records APIs

- Add GET /{id}/chronic-diseases endpoint
- Add GET /{id}/follow-ups endpoint
- Add GET /{id}/health-records endpoint
- Add corresponding DTO classes

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>
EOF
)"
```

---

### Task 3: 前端 patient.ts 修复

**Files:**
- Modify: `frontend/web-admin/src/api/patient.ts`

- [ ] **Step 1: 修复 getChronicDiseases 方法**

```typescript
// 修复前（第343-347行）
getChronicDiseases: async (_patientId: number | string): Promise<{ data: any[] }> => {
  // TODO: 后端接口待实现，暂时返回空数组
  return Promise.resolve({ data: [] })
  // return request.get(`/management/patients/${_patientId}/chronic-diseases`)
},

// 修复后
getChronicDiseases: async (patientId: number | string): Promise<{ data: any[] }> => {
  return request.get(`/management/patients/${patientId}/chronic-diseases`)
},
```

- [ ] **Step 2: 修复 getFollowUps 方法**

```typescript
// 修复前（第351-356行）
getFollowUps: async (_patientId: number | string): Promise<{ data: any[] }> => {
  // TODO: 后端接口待实现，暂时返回空数组
  return Promise.resolve({ data: [] })
  // return request.get(`/management/patients/${_patientId}/follow-ups`)
},

// 修复后
getFollowUps: async (patientId: number | string): Promise<{ data: any[] }> => {
  return request.get(`/management/patients/${patientId}/follow-ups`)
},
```

- [ ] **Step 3: 修复 getHealthRecords 方法**

```typescript
// 修复前（第360-365行）
getHealthRecords: async (_patientId: number | string): Promise<{ data: any[] }> => {
  // TODO: 后端接口待实现，暂时返回空数组
  return Promise.resolve({ data: [] })
  // return request.get(`/management/patients/${_patientId}/health-records`)
},

// 修复后
getHealthRecords: async (patientId: number | string): Promise<{ data: any[] }> => {
  return request.get(`/management/patients/${patientId}/health-records`)
},
```

- [ ] **Step 4: 清理 getImportTemplate 死代码**

```typescript
// 修复前（第260-263行）
getImportTemplate: async (): Promise<{ data: { templateUrl: string } }> => {
  return request.get('/management/patients/import/template')
  return Promise.resolve({ data: { templateUrl: '/templates/patient_import_template.xlsx' } })
},

// 修复后
getImportTemplate: async (): Promise<{ data: { templateUrl: string } }> => {
  return request.get('/management/patients/import/template')
},
```

- [ ] **Step 5: 验证 TypeScript 编译**

Run: `cd frontend/web-admin && npm run type-check`
Expected: No errors

- [ ] **Step 6: Commit**

```bash
git add frontend/web-admin/src/api/patient.ts
git commit -m "$(cat <<'EOF'
fix(patient): remove mock data and dead code

- Replace mock returns with real API calls
- Remove dead code in getImportTemplate
- Connect to backend endpoints

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>
EOF
)"
```

---

### Task 4: 前端状态类型修复

**Files:**
- Modify: `frontend/web-admin/src/types/chronic-disease.ts`

- [ ] **Step 1: 修复 ChronicDiseaseConfig 接口**

```typescript
// 修复前
export interface ChronicDiseaseConfig {
  // ...
  status: 'active' | 'inactive'
  // ...
}

// 修复后
export interface ChronicDiseaseConfig {
  // ...
  status: 'draft' | 'published' | 'archived'
  // ...
}
```

- [ ] **Step 2: 修复 ChronicDiseaseConfigRequest 接口**

```typescript
// 修复前
export interface ChronicDiseaseConfigRequest {
  // ...
  status?: 'active' | 'inactive'
  // ...
}

// 修复后
export interface ChronicDiseaseConfigRequest {
  // ...
  status?: 'draft' | 'published' | 'archived'
  // ...
}
```

- [ ] **Step 3: 修复 PaginationParams 接口**

```typescript
// 修复前
export interface PaginationParams {
  // ...
  status?: 'active' | 'inactive' | 'all'
  // ...
}

// 修复后
export interface PaginationParams {
  // ...
  status?: 'draft' | 'published' | 'archived' | 'all'
  // ...
}
```

- [ ] **Step 4: 验证 TypeScript 编译**

Run: `cd frontend/web-admin && npm run type-check`
Expected: No errors (may have warnings about unused code)

- [ ] **Step 5: Commit**

```bash
git add frontend/web-admin/src/types/chronic-disease.ts
git commit -m "$(cat <<'EOF'
fix(types): align status enum with backend

- Change status from 'active'|'inactive' to 'draft'|'published'|'archived'
- Update all related interfaces

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>
EOF
)"
```

---

## 第二阶段: 中优先级修复

### Task 5: chronic-disease Store 对接真实 API

**Files:**
- Modify: `frontend/web-admin/src/stores/chronic-disease.ts`

- [ ] **Step 1: 修复 fetchChronicDiseases 方法**

```typescript
// 修复前（第75-93行）
async function fetchChronicDiseases(params?: { page?: number; pageSize?: number; keyword?: string }) {
  loading.value = true
  try {
    // TODO: 对接真实API
    // const response = await getChronicDiseaseList(params)
    // chronicDiseases.value = response.list
    // total.value = response.total

    // 临时使用Mock数据
    await new Promise(resolve => setTimeout(resolve, 300))
    chronicDiseases.value = mockChronicDiseases
    total.value = mockChronicDiseases.length
  } catch (error) {
    // ...
  } finally {
    loading.value = false
  }
}

// 修复后
async function fetchChronicDiseases(params?: { page?: number; pageSize?: number; keyword?: string }) {
  loading.value = true
  try {
    const response = await getChronicDiseaseList(params)
    chronicDiseases.value = response.list || response.records || []
    total.value = response.total || 0
  } catch (error) {
    console.error('Failed to fetch chronic diseases:', error)
    chronicDiseases.value = []
    total.value = 0
    throw error
  } finally {
    loading.value = false
  }
}
```

- [ ] **Step 2: 修复 fetchChronicDisease 方法**

```typescript
// 修复后
async function fetchChronicDisease(id: string) {
  loading.value = true
  try {
    currentDisease.value = await getChronicDiseaseDetail(id)
  } catch (error) {
    console.error('Failed to fetch chronic disease:', error)
    currentDisease.value = null
    throw error
  } finally {
    loading.value = false
  }
}
```

- [ ] **Step 3: 修复 createDisease 方法**

```typescript
// 修复后
async function createDisease(data: ChronicDiseaseConfigRequest) {
  loading.value = true
  try {
    const newDisease = await createChronicDisease(data)
    chronicDiseases.value.push(newDisease)
    return newDisease
  } catch (error) {
    console.error('Failed to create chronic disease:', error)
    throw error
  } finally {
    loading.value = false
  }
}
```

- [ ] **Step 4: 修复 updateDisease 方法**

```typescript
// 修复后
async function updateDisease(id: string, data: ChronicDiseaseConfigRequest) {
  loading.value = true
  try {
    const updated = await updateChronicDisease(id, data)
    const index = chronicDiseases.value.findIndex(d => d.id === id)
    if (index !== -1) {
      chronicDiseases.value[index] = updated
    }
    return updated
  } catch (error) {
    console.error('Failed to update chronic disease:', error)
    throw error
  } finally {
    loading.value = false
  }
}
```

- [ ] **Step 5: 修复 deleteDisease 方法**

```typescript
// 修复后
async function deleteDisease(id: string) {
  loading.value = true
  try {
    await deleteChronicDisease(id)
    chronicDiseases.value = chronicDiseases.value.filter(d => d.id !== id)
  } catch (error) {
    console.error('Failed to delete chronic disease:', error)
    throw error
  } finally {
    loading.value = false
  }
}
```

- [ ] **Step 6: 修复 toggleStatus 方法**

```typescript
// 修复后
async function toggleStatus(id: string) {
  loading.value = true
  try {
    const updated = await toggleChronicDiseaseStatus(id)
    const index = chronicDiseases.value.findIndex(d => d.id === id)
    if (index !== -1) {
      chronicDiseases.value[index] = updated
    }
    return updated
  } catch (error) {
    console.error('Failed to toggle disease status:', error)
    throw error
  } finally {
    loading.value = false
  }
}
```

- [ ] **Step 7: 修复 fetchComponentLibraries 方法**

```typescript
// 修复后
async function fetchComponentLibraries() {
  componentLoading.value = true
  try {
    componentLibraries.value = await getAllComponentLibraries()
  } catch (error) {
    console.error('Failed to fetch component libraries:', error)
    componentLibraries.value = []
    throw error
  } finally {
    componentLoading.value = false
  }
}
```

- [ ] **Step 8: 更新 computed 属性以匹配新状态**

```typescript
// 修复前
const activeDiseases = computed(() =>
  chronicDiseases.value.filter(d => d.status === 'active')
)

const inactiveDiseases = computed(() =>
  chronicDiseases.value.filter(d => d.status === 'inactive')
)

// 修复后
const activeDiseases = computed(() =>
  chronicDiseases.value.filter(d => d.status === 'published')
)

const inactiveDiseases = computed(() =>
  chronicDiseases.value.filter(d => d.status === 'archived')
)
```

- [ ] **Step 9: 移除 mock 数据导入**

```typescript
// 修复前
import {
  // ...
  mockChronicDiseases,
  mockComponentLibraries
} from '@/api/chronic-disease-config'

// 修复后
import {
  // ...
  // 移除 mockChronicDiseases 和 mockComponentLibraries
} from '@/api/chronic-disease-config'
```

- [ ] **Step 10: 验证 TypeScript 编译**

Run: `cd frontend/web-admin && npm run type-check`
Expected: No errors

- [ ] **Step 11: Commit**

```bash
git add frontend/web-admin/src/stores/chronic-disease.ts
git commit -m "$(cat <<'EOF'
feat(store): connect chronic-disease store to real API

- Replace all mock data with real API calls
- Update computed properties for new status values
- Add proper error handling

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>
EOF
)"
```

---

## 第三阶段: 低优先级修复

### Task 6: 验证与清理

- [ ] **Step 1: 运行前端类型检查**

Run: `cd frontend/web-admin && npm run type-check`
Expected: No errors

- [ ] **Step 2: 运行前端构建**

Run: `cd frontend/web-admin && npm run build`
Expected: BUILD SUCCESS

- [ ] **Step 3: 运行后端编译**

Run: `cd health-parent && mvn compile -q`
Expected: BUILD SUCCESS

- [ ] **Step 4: 最终提交（如有遗漏）**

```bash
git status
# 如果有未提交的更改， 检查并提交
```

---

## 验收清单

- [x] 后端 `toggle-status` 接口正常工作
- [x] 后端患者三个接口返回正确数据
- [x] 前端 `patient.ts` 无 Mock 返回
- [x] 前端 `patient.ts` 无死代码
- [x] 前端状态类型与后端一致
- [x] 前端 Store 使用真实 API
- [x] TypeScript 编译无错误 (build:dev 成功)
- [x] 后端编译无错误 (已验证)

---

## 执行记录

> 完成日期：2026-03-28
> 执行状态：✅ 已完成

### 提交记录
- `7624a953` fix(audit): align AuditLogController with AuditService interface
- `e69a94d5` feat(store): connect chronic-disease store to real API
- `0699c610` fix(types): update status type to match backend
- `1740ca2e` fix(patient): remove mock data and dead code
- `bf8b2d6c` feat(patient): add patient health data API endpoints
- `3ad1a5b0` feat(chronic-disease): replace mock guideline data with real API
- `8e8560bb` fix(config-center): fix pre-existing build errors

### 额外修复
在执行过程中发现并修复了以下预先存在的 bug：
- `guideline/editor/index.vue` - 模板结构损坏，已修复
- `VersionHistory.vue` - 模板语法错误，已修复
- `config-center.ts` - 缺少 `configCenterDashboardApi` 重新导出，已添加
- `AuditLogController.java` - 与 AuditService 接口不匹配，已修复


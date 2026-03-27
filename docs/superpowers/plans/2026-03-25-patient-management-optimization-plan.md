# 患者管理界面优化实现计划

> ⚠️ **已废弃 - DEPRECATED**
>
> **废弃日期**: 2026-03-28
> **废弃原因**: 历史任务清理
> **状态**: 此计划已停止执行，不再维护
>
> ---

> 基于：docs/superpowers/specs/2026-03-25-patient-management-optimization-design.md
> 创建日期：2026-03-25
> 预计工时：2-4小时

## 1. 概述

本计划将患者管理界面的关注点从"住院状态"转向"慢病管理状态"，涉及前端界面调整和后端接口适配。

## 2. 任务列表

### Phase 1: 后端接口调整 (可选)

> 注：如果后端API已经支持新字段，可跳过此阶段

#### Task 1.1: 更新患者统计接口
- **文件**: `backend/.../PatientController.java`
- **变更**:
  - 修改 `PatientStatistics` DTO 字段
  - 修改统计查询SQL
- **验证**: 调用接口返回正确的统计数据

#### Task 1.2: 更新患者查询接口
- **文件**: `backend/.../PatientController.java`
- **变更**:
  - 添加 `managementStatus` 查询参数
  - 移除 `status`、`riskLevel` 参数
- **验证**: 使用新参数查询返回正确结果

#### Task 1.3: 添加专病标签关联
- **文件**: `backend/.../PatientService.java`
- **变更**:
  - 在患者列表查询中 LEFT JOIN 慢病档案表
  - 限制每个患者最多返回5条专病记录
- **验证**: 患者列表包含 chronicDiseases 数组

---

### Phase 2: 傣者端类型定义

#### Task 2.1: 更新患者统计类型
- **文件**: `frontend/web-admin/src/api/patient.ts`
- **变更**:
  ```typescript
  // 修改 PatientStatistics 接口
  export interface PatientStatistics {
    total: number
    pendingFollowUp: number
    inManagement: number
    notManaged: number
  }
  ```
- **验证**: TypeScript编译通过

#### Task 2.2: 更新患者查询类型
- **文件**: `frontend/web-admin/src/api/patient.ts`
- **变更**:
  ```typescript
  // 修改 PatientQuery 接口
  export interface PatientQuery {
    name?: string
    patientNo?: string
    phone?: string
    managementStatus?: 'pending_follow_up' | 'in_management' | 'not_managed'
    page?: number
    size?: number
  }
  ```
- **验证**: TypeScript编译通过

#### Task 2.3: 添加专病标签类型
- **文件**: `frontend/web-admin/src/api/patient.ts`
- **变更**:
  ```typescript
  // 添加 ChronicDiseaseTag 接口
  export interface ChronicDiseaseTag {
    id: number
    name: string
    stage?: string
    color?: string
  }

  // 更新 Patient 接口
  export interface Patient {
    id: number
    patientNo: string
    name: string
    gender: 'male' | 'female'
    age: number
    phone?: string
    managementStatus: 'pending_follow_up' | 'in_management' | 'not_managed'
    chronicDiseases?: ChronicDiseaseTag[]
  }
  ```
- **验证**: TypeScript编译通过

---

### Phase 3: 国际化文案

#### Task 3.1: 添加中文文案
- **文件**: `frontend/web-admin/src/locales/zh-CN.ts`
- **变更**: 在 `patient` 对象中添加新文案
  ```typescript
  patient: {
    // 统计卡片
    totalPatients: '总患者数',
    pendingFollowUp: '待随访',
    inManagement: '已纳入管理',
    notManaged: '未纳入管理',
    // 筛选和表格
    managementStatus: '管理状态',
    chronicDiseases: '专病标签',
    // 状态标签
    statusPendingFollowUp: '待随访',
    statusInManagement: '已纳入管理',
    statusNotManaged: '未纳入管理'
  }
  ```
- **验证**: 页面显示正确的中文文案

#### Task 3.2: 添加英文文案
- **文件**: `frontend/web-admin/src/locales/en-US.ts`
- **变更**: 在 `patient` 对象中添加新文案
  ```typescript
  patient: {
    totalPatients: 'Total Patients',
    pendingFollowUp: 'Pending Follow-up',
    inManagement: 'In Management',
    notManaged: 'Not Managed',
    managementStatus: 'Management Status',
    chronicDiseases: 'Chronic Diseases',
    statusPendingFollowUp: 'Pending',
    statusInManagement: 'In Management',
    statusNotManaged: 'Not Managed'
  }
  ```
- **验证**: 页面显示正确的英文文案

---

### Phase 4: 患者列表页面调整

#### Task 4.1: 更新统计卡片
- **文件**: `frontend/web-admin/src/views/patient/index.vue`
- **变更**:
  1. 更新 `statisticsCards` computed 属性
  2. 更新图标导入
  3. 更新 CSS 样式类名
- **代码位置**: 第517-522行
- **验证**: 统计卡片显示4个新指标

#### Task 4.2: 更新搜索筛选
- **文件**: `frontend/web-admin/src/views/patient/index.vue`
- **变更**:
  1. 移除 `status` 筛选项
  2. 移除 `riskLevel` 筛选项
  3. 添加 `managementStatus` 筛选项
  4. 更新 `searchForm` reactive 对象
  5. 更新 `handleReset` 函数
- **代码位置**: 第488-494行, 第606-614行
- **验证**: 筛选功能正常工作

#### Task 4.3: 更新表格列
- **文件**: `frontend/web-admin/src/views/patient/index.vue`
- **变更**:
  1. 移除 `status` 列
  2. 移除 `riskLevel` 列
  3. 移除 `tags` 列
  4. 添加 `managementStatus` 列
  5. 添加 `chronicDiseases` 列
  6. 添加 `getManagementStatusType` 和 `getManagementStatusLabel` 函数
- **代码位置**: 第87-173行
- **验证**: 表格显示正确的列和数据

#### Task 4.4: 更新表单对话框
- **文件**: `frontend/web-admin/src/views/patient/index.vue`
- **变更**:
  1. 移除 `riskLevel` 表单字段
  2. 移除 `status` 表单字段（如果存在）
- **代码位置**: 第248-280行
- **验证**: 表单不再包含已移除的字段

#### Task 4.5: 更新测试数据生成
- **文件**: `frontend/web-admin/src/views/patient/index.vue`
- **变更**:
  1. 移除 `randomRisk` 选项
  2. 移除 `randomStatus` 选项
  3. 添加 `randomManagementStatus` 选项
- **代码位置**: 第394-418行
- **验证**: 测试数据生成功能正常

---

### Phase 5: 备用页面调整 (可选)

#### Task 5.1: 更新 PatientManagement.vue
- **文件**: `frontend/web-admin/src/views/PatientManagement.vue`
- **变更**: 应用与 Task 4.1-4.5 相同的变更
- **验证**: 页面功能正常

---

### Phase 6: 测试与验证

#### Task 6.1: 手动测试
- **操作**:
  1. 启动前端开发服务器
  2. 访问患者列表页面
  3. 验证统计卡片显示正确
  4. 验证筛选功能正常
  5. 验证表格列显示正确
  6. 验证表单提交正常
- **验证**: 所有功能正常工作

#### Task 6.2: 代码审查
- **操作**:
  1. 检查 TypeScript 编译无错误
  2. 检查 ESLint 无警告
  3. 检查无未使用的导入
- **验证**: 代码质量符合标准

---

## 3. 执行顺序

```
Phase 1 (后端) → Phase 2 (类型) → Phase 3 (i18n) → Phase 4 (主页面) → Phase 5 (备用页面) → Phase 6 (测试)
```

## 4. 风险点

| 鎮 | 风险 | 缓解措施 |
|----|------|---------|
| 后端接口未就绪 | 中 | 先检查API是否支持新字段，必要时先完成Mock数据 |
| 数据迁移问题 | 低 | 现有数据可保留，新字段有默认值 |

## 5. 验收标准

- [x] 统计卡片显示4个新指标
- [x] 搜索筛选包含管理状态选项
- [x] 表格显示管理状态和专病标签列
- [x] 表单不包含风险等级字段
- [x] TypeScript编译无错误
- [x] 国际化文案正确显示

---

## 6. 执行记录

> 完成日期：2026-03-27
> 执行状态：✅ 已完成
> 提交记录：f21cf68f feat(patient): 优化患者管理界面，从住院状态转向慢病管理状态

# 患者管理界面优化设计文档

> 创建日期：2026-03-25
> 状态：待审核
> 作者：Claude

## 1. 背景

当前患者管理界面以"住院状态"为核心关注点，展示统计指标如：活跃患者数、住院患者数、出院患者数等。然而，数据来源于CDR（临床数据中心）的住院、门诊、体检患者，这些患者本质上都是健康管理的服务对象，不应以"是否在院"作为主要区分维度。

本设计旨在将患者管理界面的关注点从"住院状态"转向"慢病管理状态"，使其更符合健康管理系统的业务定位。

## 2. 目标

1. 统计指标聚焦于慢病管理状态维度
2. 搜索筛选条件与新的管理维度对齐
3. 表格展示更加关注专病标签和患者基础属性
4. 移除与健康管理核心业务无关的字段（如风险等级）

## 3. 设计方案

### 3.1 统计卡片区域

**调整前（4个）**：
- 总患者数
- 活跃患者数
- 住院患者数
- 高危患者数

**调整后（4个）**：

| 指标 | 字段名 | 图标 | 颜色 | 说明 |
|------|--------|-----|------|------|
| 总患者数 | `total` | User | 蓝色 `#3b82f6` | 来自CDR的所有患者 |
| 待随访 | `pendingFollowUp` | Clock | 橙色 `#f59e0b` | 需要进行随访评估的患者 |
| 已纳入管理 | `inManagement` | CircleCheck | 绿色 `#10b981` | 正在进行慢病管理的患者 |
| 未纳入管理 | `notManaged` | Warning | 灰色 `#6b7280` | 尚未纳入任何慢病管理的患者 |

### 3.2 搜索筛选区域

**保留的筛选条件**：
- 姓名 (`name`)
- 患者编号 (`patientNo`)
- 手机号 (`phone`)

**新增的筛选条件**：
- 管理状态 (`managementStatus`)
  - 选项：待随访 / 已纳入管理 / 未纳入管理

**移除的筛选条件**：
- ~~状态~~ (`status`)
- ~~风险等级~~ (`riskLevel`)

### 3.3 表格列调整

| 列名 | 字段 | 宽度 | 类型 | 说明 |
|-----|------|------|------|------|
| 患者编号 | `patientNo` | 120px | 文本 | 保留 |
| 姓名 | `name` | 100px | 链接 | 保留，可点击查看详情 |
| 性别 | `gender` | 70px | 标签 | 保留，显示"男"/"女" |
| 年龄 | `age` | 70px | 文本 | 保留 |
| 手机号 | `phone` | 130px | 文本 | 保留 |
| 管理状态 | `managementStatus` | 110px | 标签 | **新增**，显示：待随访/已纳入管理/未纳入管理 |
| 专病标签 | `chronicDiseases` | min 180px | 标签组 | **新增**，显示疾病名称+分期，如"高血压(II期)" |
| 操作 | - | 180px | 按钮组 | 保留 |

**移除的列**：
- ~~状态~~ (`status`)
- ~~风险等级~~ (`riskLevel`)
- ~~通用标签~~ (`tags`)

### 3.4 管理状态定义

| 状态 | 英文标识 | 颜色 | 说明 |
|-----|---------|------|------|
| 待随访 | `pending_follow_up` | 橙色 | 患者已登记但尚未进行首次随访评估 |
| 已纳入管理 | `in_management` | 绿色 | 患者已完成评估并纳入慢病管理计划 |
| 未纳入管理 | `not_managed` | 灰色 | 患者不符合管理条件或已退出管理 |

### 3.5 专病标签展示规则

- **数据来源**：患者的慢病档案记录
- **展示格式**：`疾病名称(分期)`
- **示例**：
  - 高血压(II期)
  - 糖尿病(III期)
  - 冠心病(I期)
- **多条展示**：最多显示3条，超出部分显示"+N"
- **无数据时**：显示"-"

## 4. 接口变更

### 4.1 统计接口响应结构

**接口**：`GET /management/patients/statistics`

```typescript
// 调整前
interface PatientStatistics {
  total: number
  active: number
  hospitalized: number
  discharged: number
  highRisk: number
  criticalRisk: number
}

// 调整后
interface PatientStatistics {
  total: number           // 总患者数
  pendingFollowUp: number // 待随访
  inManagement: number    // 已纳入管理
  notManaged: number      // 未纳入管理
}
```

### 4.2 查询参数结构

**接口**：`GET /management/patients/search`

```typescript
// 调整前
interface PatientQuery {
  name?: string
  patientNo?: string
  phone?: string
  status?: 'active' | 'hospitalized' | 'discharged' | 'archived'
  riskLevel?: 'low' | 'medium' | 'high' | 'critical'
  page?: number
  size?: number
}

// 调整后
interface PatientQuery {
  name?: string
  patientNo?: string
  phone?: string
  managementStatus?: 'pending_follow_up' | 'in_management' | 'not_managed'
  page?: number
  size?: number
}
```

### 4.3 患者列表响应结构

```typescript
interface Patient {
  id: number
  patientNo: string
  name: string
  gender: 'male' | 'female'
  age: number
  phone?: string
  managementStatus: 'pending_follow_up' | 'in_management' | 'not_managed'
  chronicDiseases?: ChronicDiseaseTag[]
  // 移除: status, riskLevel, tags
}

interface ChronicDiseaseTag {
  id: number
  name: string        // 疾病名称，如"高血压"
  stage?: string      // 分期，如"II期"
  color?: string      // 标签颜色
}
```

## 5. 前端组件变更

### 5.1 需要修改的文件

| 文件路径 | 变更类型 | 说明 |
|---------|---------|------|
| `src/views/patient/index.vue` | 修改 | 主患者列表页面 |
| `src/views/PatientManagement.vue` | 修改 | 患者管理页面（备用） |
| `src/api/patient.ts` | 修改 | 患者API类型定义 |
| `src/types/patient.ts` | 修改 | 患者类型导出 |

### 5.2 统计卡片组件

```vue
<el-row :gutter="16" class="stat-cards">
  <el-col :span="6" v-for="stat in statisticsCards" :key="stat.key">
    <el-card shadow="hover" class="stat-card" :class="stat.class">
      <div class="stat-content">
        <div class="stat-icon">
          <el-icon :size="32"><component :is="stat.icon" /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stat.value }}</div>
          <div class="stat-label">{{ $t(stat.label) }}</div>
        </div>
      </div>
    </el-card>
  </el-col>
</el-row>
```

```typescript
const statisticsCards = computed(() => [
  { key: 'total', icon: User, label: 'patient.totalPatients', value: statistics.value.total, class: 'card-blue' },
  { key: 'pendingFollowUp', icon: Clock, label: 'patient.pendingFollowUp', value: statistics.value.pendingFollowUp, class: 'card-orange' },
  { key: 'inManagement', icon: CircleCheck, label: 'patient.inManagement', value: statistics.value.inManagement, class: 'card-green' },
  { key: 'notManaged', icon: Warning, label: 'patient.notManaged', value: statistics.value.notManaged, class: 'card-gray' }
])
```

### 5.3 表格列定义

```vue
<el-table-column prop="patientNo" :label="$t('patient.patientNo')" width="120" />
<el-table-column prop="name" :label="$t('patient.patientName')" width="100">
  <template #default="{ row }">
    <el-link type="primary" @click="handleView(row)">{{ row.name }}</el-link>
  </template>
</el-table-column>
<el-table-column :label="$t('patient.gender')" width="70">
  <template #default="{ row }">
    {{ row.gender === 'male' ? $t('common.male') : $t('common.female') }}
  </template>
</el-table-column>
<el-table-column prop="age" :label="$t('patient.age')" width="70" />
<el-table-column prop="phone" :label="$t('patient.phone')" width="130" />
<el-table-column :label="$t('patient.managementStatus')" width="110">
  <template #default="{ row }">
    <el-tag :type="getManagementStatusType(row.managementStatus)" size="small">
      {{ getManagementStatusLabel(row.managementStatus) }}
    </el-tag>
  </template>
</el-table-column>
<el-table-column :label="$t('patient.chronicDiseases')" min-width="180">
  <template #default="{ row }">
    <el-tag
      v-for="disease in row.chronicDiseases?.slice(0, 3)"
      :key="disease.id"
      :style="{ backgroundColor: disease.color, borderColor: disease.color, color: '#fff' }"
      size="small"
      class="disease-tag"
    >
      {{ disease.name }}{{ disease.stage ? `(${disease.stage})` : '' }}
    </el-tag>
    <el-tag v-if="row.chronicDiseases?.length > 3" size="small" type="info">
      +{{ row.chronicDiseases.length - 3 }}
    </el-tag>
    <span v-if="!row.chronicDiseases?.length">-</span>
  </template>
</el-table-column>
```

## 6. 国际化文案

需要在 `locales/zh-CN.ts` 和 `locales/en-US.ts` 中添加以下文案：

```typescript
// zh-CN
patient: {
  totalPatients: '总患者数',
  pendingFollowUp: '待随访',
  inManagement: '已纳入管理',
  notManaged: '未纳入管理',
  managementStatus: '管理状态',
  chronicDiseases: '专病标签',
  // 状态标签
  statusPendingFollowUp: '待随访',
  statusInManagement: '已纳入管理',
  statusNotManaged: '未纳入管理'
}

// en-US
patient: {
  totalPatients: 'Total Patients',
  pendingFollowUp: 'Pending Follow-up',
  inManagement: 'In Management',
  notManaged: 'Not Managed',
  managementStatus: 'Management Status',
  chronicDiseases: 'Chronic Diseases',
  // 状态标签
  statusPendingFollowUp: 'Pending',
  statusInManagement: 'In Management',
  statusNotManaged: 'Not Managed'
}
```

## 7. 数据迁移说明

### 7.1 管理状态映射

现有患者的 `status` 字段需要映射到新的 `managementStatus`：

| 旧状态 | 新管理状态 |
|-------|----------|
| active | not_managed |
| hospitalized | in_management |
| discharged | not_managed |
| archived | not_managed |

**注意**：这是一个简化的映射逻辑，实际应根据业务需求进行更精确的数据迁移。

### 7.2 风险等级处理

`riskLevel` 字段将被废弃，相关数据可以保留在数据库中，但前端不再展示和筛选。

## 8. 实施计划

### Phase 1: 后端接口调整
1. 修改 `PatientStatistics` 接口响应结构
2. 修改 `PatientQuery` 查询参数
3. 添加 `managementStatus` 字段到 Patient 实体
4. 添加 `chronicDiseases` 关联数据到列表响应

### Phase 2: 前端界面调整
1. 更新统计卡片组件
2. 更新搜索筛选表单
3. 更新表格列定义
4. 更新 API 类型定义
5. 添加国际化文案

### Phase 3: 测试与验证
1. 单元测试
2. 集成测试
3. UI/UX 验收

## 9. 风险评估

| 风险 | 影响 | 缓解措施 |
|-----|------|---------|
| 现有数据迁移 | 中 | 提供数据迁移脚本，支持回滚 |
| 用户习惯改变 | 低 | 提供操作指引，渐进式切换 |
| 后端接口兼容 | 中 | 保留旧接口一段时间，支持版本切换 |

## 10. 附录

### A. 相关文件清单

```
frontend/web-admin/src/
├── views/
│   ├── patient/
│   │   └── index.vue          # 主患者列表页面
│   └── PatientManagement.vue  # 患者管理页面
├── api/
│   └── patient.ts             # 患者API
├── types/
│   └── patient.ts             # 患者类型
└── locales/
    ├── zh-CN.ts               # 中文文案
    └── en-US.ts               # 英文文案
```

### B. 参考资料

- CDR数据结构文档
- 慢病管理业务流程
- 患者管理模块需求文档

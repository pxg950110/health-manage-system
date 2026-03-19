# 专病组件注册系统

## 概述

专病组件注册系统是一个灵活的前端组件管理系统，支持动态组件加载、配置管理和按疾病类型组织组件。该系统使开发者能够轻松地为不同疾病类型创建、注册和使用专用组件。

## 目录结构

```
src/components/specialized/
├── register.ts              # 组件注册系统核心
├── index.ts                 # 组件导出和初始化
├── README.md                # 本文档
├── Common/                  # 通用组件目录
│   └── PatientSummary.vue   # 患者基本信息组件
├── Specialized/             # 专病组件目录
│   └── DiabetesMonitor.vue  # 糖尿病监测组件
└── Composite/               # 组合组件目录
    └── DiseaseOverview.vue  # 疾病综合概览组件
```

## 组件类型

系统支持三种类型的组件：

### 1. 通用组件 (Common)
适用于所有疾病类型的组件，例如：
- 患者基本信息
- 通用健康指标
- 共享的辅助功能

### 2. 专病组件 (Specialized)
仅适用于特定疾病类型的组件，例如：
- 糖尿病血糖监测
- 高血压血压管理
- 冠心病心功能评估

### 3. 组合组件 (Composite)
综合展示多个维度信息的组件，例如：
- 疾病综合概览
- 多维度评估报告
- 综合治疗方案

## 核心API

### 组件注册

#### 注册单个组件

```typescript
import { registerComponent, ComponentType } from '@/components/specialized'

registerComponent({
  component_code: 'my-component',
  component_name: '我的组件',
  component: MyComponent,
  diseases: ['DIABETES'],
  type: ComponentType.SPECIALIZED,
  icon: 'Document',
  description: '组件描述',
  order: 1,
  enabled: true
})
```

#### 批量注册组件

```typescript
import { registerComponents } from '@/components/specialized'

const configs = [
  { /* 配置1 */ },
  { /* 配置2 */ },
  // ...
]

const successCount = registerComponents(configs)
console.log(`成功注册 ${successCount} 个组件`)
```

### 组件查询

#### 根据组件代码查询

```typescript
import { getComponent } from '@/components/specialized'

const config = getComponent('patient-summary')
if (config) {
  console.log('找到组件:', config.component_name)
}
```

#### 根据疾病代码查询组件

```typescript
import { getDiseaseComponents } from '@/components/specialized'

const components = getDiseaseComponents('DIABETES')
components.forEach(comp => {
  console.log(comp.component_name)
})
```

#### 获取所有组件

```typescript
import { getAllComponents } from '@/components/specialized'

const allComponents = getAllComponents()
const enabledComponents = getAllComponents(true)
```

#### 根据类型查询组件

```typescript
import { getComponentsByType, ComponentType } from '@/components/specialized'

const specializedComponents = getComponentsByType(ComponentType.SPECIALIZED)
```

### 组件管理

#### 卸载组件

```typescript
import { unregisterComponent } from '@/components/specialized'

const success = unregisterComponent('my-component')
```

#### 清空所有组件

```typescript
import { clearAllComponents } from '@/components/specialized'

clearAllComponents()
```

#### 获取统计信息

```typescript
import { getRegistryStats } from '@/components/specialized'

const stats = getRegistryStats()
console.log(`
  总数: ${stats.total}
  通用: ${stats.common}
  专病: ${stats.specialized}
  组合: ${stats.composite}
  启用: ${stats.enabled}
  禁用: ${stats.disabled}
`)
```

## 组件配置接口

```typescript
interface ComponentConfig {
  // 必填字段
  component_code: string       // 组件唯一标识（如: 'patient-summary'）
  component_name: string       // 组件显示名称（如: '患者基本信息'）
  component: any               // Vue组件对象
  type: ComponentType         // 组件类型

  // 可选字段
  props?: Record<string, any>  // 组件属性
  diseases?: string[]          // 适用疾病列表（空数组表示所有疾病）
  icon?: string                // 组件图标（Element Plus图标名称）
  description?: string         // 组件描述
  order?: number               // 排序权重（默认999）
  enabled?: boolean            // 是否启用（默认true）
}
```

## 创建新组件

### 1. 创建组件文件

在对应的目录下创建组件文件：

```
# 通用组件
src/components/specialized/Common/MyComponent.vue

# 专病组件
src/components/specialized/Specialized/MyDiseaseComponent.vue

# 组合组件
src/components/specialized/Composite/MyCompositeComponent.vue
```

### 2. 组件模板

```vue
<template>
  <div class="my-component">
    <h3>{{ title }}</h3>
    <!-- 组件内容 -->
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'

// Props定义
interface Props {
  diseaseCode?: string
  diseaseInfo?: any
  patientData?: any
}

const props = withDefaults(defineProps<Props>(), {
  diseaseCode: '',
  diseaseInfo: null,
  patientData: null
})

// 组件状态
const title = ref('我的组件')

// 监听props变化
watch(() => props.diseaseCode, (newCode) => {
  if (newCode) {
    // 根据疾病代码调整组件行为
    console.log('疾病代码变化:', newCode)
  }
}, { immediate: true })
</script>

<style scoped lang="scss">
.my-component {
  // 样式
}
</style>
```

### 3. 注册组件

在 `src/components/specialized/index.ts` 中添加组件配置：

```typescript
// 导入组件
import MyComponent from './Common/MyComponent.vue'

// 添加到配置数组
const commonComponentConfigs: ComponentConfig[] = [
  // ... 其他配置
  {
    component_code: 'my-component',
    component_name: '我的组件',
    component: MyComponent,
    diseases: [],
    type: ComponentType.COMMON,
    icon: 'Document',
    description: '组件描述',
    order: 1,
    enabled: true
  }
]
```

## 使用专病详情页

专病详情页位于 `src/views/management/SpecializedDiseaseDetail.vue`，自动加载和显示相关组件。

### 路由配置

```typescript
{
  path: '/specialized/:code',
  name: 'SpecializedDiseaseDetail',
  component: () => import('@/views/management/SpecializedDiseaseDetail.vue'),
  props: true
}
```

### 访问方式

```
/specialized/DIABETES      # 糖尿病详情
/specialized/HYPERTENSION  # 高血压详情
/specialized/CHD           # 冠心病详情
```

## 初始化系统

在应用启动时初始化组件注册系统：

### 在 main.ts 中

```typescript
import { createApp } from 'vue'
import { initSpecializedComponents } from '@/components/specialized'

const app = createApp(App)

// 初始化专病组件
initSpecializedComponents()

app.mount('#app')
```

### 或在需要时初始化

```typescript
import { initSpecializedComponents } from '@/components/specialized'

onMounted(() => {
  initSpecializedComponents()
})
```

## 类型定义

所有类型定义位于 `src/types/specialized.ts`：

```typescript
import type {
  ComponentType,
  ComponentConfig,
  DiseaseInfo,
  SpecialDiseaseRecord,
  // ... 其他类型
} from '@/types'
```

## 示例组件

### 通用组件示例

**PatientSummary.vue** - 患者基本信息组件
- 显示患者基本信息
- 展示健康指标概览
- 适用于所有疾病

### 专病组件示例

**DiabetesMonitor.vue** - 糖尿病血糖监测组件
- 显示血糖记录
- 监测血糖趋势
- 仅适用于糖尿病

### 组合组件示例

**DiseaseOverview.vue** - 疾病综合概览组件
- 综合展示核心指标
- 显示风险提示
- 提供行动建议

## 最佳实践

1. **组件命名规范**
   - component_code: kebab-case (如: 'patient-summary')
   - component_name: 中文描述 (如: '患者基本信息')

2. **组件类型选择**
   - 通用功能 → Common
   - 疾病特定功能 → Specialized
   - 综合展示 → Composite

3. **疾病代码规范**
   ```typescript
   const DISEASE_CODES = {
     DIABETES: 'DIABETES',
     HYPERTENSION: 'HYPERTENSION',
     CHD: 'CHD',
     STROKE: 'STROKE',
     COPD: 'COPD'
   }
   ```

4. **组件设计原则**
   - 保持组件独立性
   - 通过props传递数据
   - 避免直接修改外部状态
   - 提供清晰的props定义

5. **错误处理**
   - 组件应优雅处理缺少props的情况
   - 提供默认值和加载状态
   - 记录错误日志

## 调试技巧

### 查看已注册组件

```typescript
import { getRegistryStats } from '@/components/specialized'

console.log(getRegistryStats())
```

### 查看特定疾病的组件

```typescript
import { getDiseaseComponents } from '@/components/specialized'

const components = getDiseaseComponents('DIABETES')
console.table(components.map(c => ({
  code: c.component_code,
  name: c.component_name,
  type: c.type
})))
```

### 启用调试日志

组件注册系统内置了日志输出，在控制台查看：
- `[ComponentRegistry]` - 组件注册相关日志
- `[SpecializedDiseaseDetail]` - 详情页日志
- `[组件名]` - 具体组件的日志

## 性能优化

1. **按需加载**
   - 懒加载大型组件
   - 使用动态import

2. **组件缓存**
   - 避免重复渲染
   - 使用v-if/v-show合理控制

3. **数据优化**
   - 减少不必要的prop传递
   - 合理使用computed

## 扩展功能

### 添加新的疾病类型

1. 创建疾病专有组件
2. 在组件配置中指定diseases数组
3. 系统自动根据疾病代码加载对应组件

### 添加组件权限控制

```typescript
registerComponent({
  // ... 其他配置
  enabled: hasPermission('view-component')
})
```

### 添加组件缓存

```typescript
const componentCache = new Map()

function getComponentWithCache(code: string) {
  if (!componentCache.has(code)) {
    componentCache.set(code, getComponent(code))
  }
  return componentCache.get(code)
}
```

## 常见问题

### Q: 组件没有显示？

A: 检查以下内容：
1. 组件是否已注册
2. 组件的enabled是否为true
3. diseases配置是否正确
4. 查看控制台是否有错误

### Q: 如何禁用某个组件？

A: 设置enabled为false，或使用unregisterComponent卸载

### Q: 如何动态添加组件？

A: 在运行时调用registerComponent即可

### Q: 组件props如何传递？

A: 通过专病详情页自动传递diseaseCode和diseaseInfo

## 更新日志

### v1.0.0 (2024-03-19)
- 初始版本
- 实现组件注册系统
- 创建示例组件
- 完善文档

## 联系方式

如有问题或建议，请联系开发团队。

# 心电图监测基础组件 (ECGMonitor)

## 组件概述

`ECGMonitor.vue` 是冠心病专病管理系统中的心电图监测基础组件，提供完整的心电图记录管理功能，包括心电图记录展示、异常标记、动态心电图报告、趋势分析和临床指南提醒等功能。

## 功能特性

### 1. 心电图记录列表

- 展示患者近期心电图检查记录
- 支持多种心电图类型（静息心电图、动态心电图、运动心电图）
- 显示心率、心律、ST段、T波等关键指标
- 异常标记高亮显示
- 支持查看详情和心电图图片预览

### 2. 心电图异常标记

组件支持以下异常类型的标记：

#### ST段改变
- **正常**: ST段无偏移
- **轻度下移**: ST段下移 <0.1mV
- **明显下移**: ST段下移 ≥0.1mV（有临床意义）
- **抬高**: ST段抬高

#### T波改变
- **正常**: T波形态正常
- **倒置**: T波倒置
- **平坦**: T波低平
- **高尖**: T波高尖

#### 心律失常
- 窦性心律失常（心动过速、心动过缓）
- 房性早搏
- 室性早搏
- 心房颤动/扑动
- 传导阻滞

### 3. 动态心电图报告展示

- 监测时长和检查日期
- 心率统计（最小、最大、平均）
- 异常心搏统计（室性早搏、房性早搏）
- ST段改变事件记录
- 诊断结论

### 4. 心电图趋势对比

- 心率变化趋势图
- ST段偏差趋势图
- 双Y轴展示，直观对比
- 支持时间范围筛选

### 5. ST段变化分析

- 最新ST段状态卡片
- 异常次数统计（近30天）
- 平均心率监测
- 趋势判断和预警

### 6. 临床指南提醒

基于临床指南提供以下提醒：

- **静息心电图复查频率**: 每3-6个月复查
- **动态心电图检查**: 有症状时检查
- **ST段变化监测**: >0.1mV有意义

## 技术实现

### 技术栈

- **Vue 3**: 使用 Composition API
- **TypeScript**: 完整类型定义
- **Element Plus**: UI 组件库
- **ECharts**: 图表可视化
- **SCSS**: 样式预处理

### 组件结构

```
ECGMonitor.vue
├── Template
│   ├── 组件标题栏
│   ├── 状态概览（Alert）
│   ├── 近期心电图记录（Table）
│   ├── ST段变化分析（Cards）
│   ├── 心电图趋势图表（ECharts）
│   ├── 动态心电图报告（Descriptions）
│   ├── 临床指南提醒（Timeline）
│   ├── 详情查看弹窗（Dialog）
│   └── 图片预览弹窗（Dialog）
└── Script
    ├── Props 定义
    ├── 响应式数据
    ├── 计算属性
    ├── 方法函数
    └── 生命周期钩子
```

### 核心接口

#### ECGRecord - 心电图记录

```typescript
interface ECGRecord {
  id: string                    // 记录ID
  patientId: string             // 患者ID
  examDate: string              // 检查日期
  examType: ECGExamType         // 检查类型
  heartRate: number             // 心率
  rhythm: string                // 心律
  stSegment: STSegmentChangeType // ST段状态
  tWave: TWaveChangeType        // T波状态
  abnormalities: ECGAbnormality[] // 异常标记
  // ... 其他字段
}
```

#### ECGAbnormality - 异常标记

```typescript
interface ECGAbnormality {
  id: string                    // 异常ID
  type: string                  // 异常类型
  name: string                  // 异常名称
  description: string           // 异常描述
  severity: 'mild' | 'moderate' | 'severe' // 严重程度
  clinicalSignificance?: string // 临床意义
  detectedAt?: string           // 检测时间
}
```

#### HolterReport - 动态心电图报告

```typescript
interface HolterReport {
  id: string                    // 报告ID
  examDate: string              // 检查日期
  duration: number              // 监测时长（小时）
  minHeartRate: number          // 最小心率
  maxHeartRate: number          // 最大心率
  avgHeartRate: number          // 平均心率
  ventricularEctopicCount: number // 室性早搏次数
  atrialEctopicCount: number    // 房性早搏次数
  stSegmentChangeCount: number  // ST段改变次数
  conclusion: string            // 诊断结论
  // ... 其他字段
}
```

## 使用方法

### 基础用法

```vue
<template>
  <ECGMonitor
    :disease-code="diseaseCode"
    :disease-info="diseaseInfo"
    :patient-data="patientData"
  />
</template>

<script setup lang="ts">
import ECGMonitor from '@/components/specialized/Specialized/CHD/ECGMonitor.vue'

const diseaseCode = 'CHD'
const diseaseInfo = { /* 疾病信息 */ }
const patientData = { /* 患者数据 */ }
</script>
```

### Props 说明

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| diseaseCode | string | 否 | '' | 疾病代码（CHD） |
| diseaseInfo | any | 否 | null | 疾病详细信息 |
| patientData | any | 否 | null | 患者数据 |

### 事件说明

组件暂未暴露自定义事件，可通过修改源码添加 `emit` 事件：

```typescript
// 添加记录
const emit = defineEmits<{
  (e: 'add-record'): void
  (e: 'view-detail', record: ECGRecord): void
  (e: 'preview-image', image: ECGImagePreview): void
}>()
```

## 临床指南依据

### 静息心电图

- **复查频率**: 每3-6个月复查一次
- **适用场景**: 病情稳定的冠心病患者
- **观察重点**: ST-T改变、心律失常

### 动态心电图

- **检查指征**: 
  - 心悸、胸闷、头晕等症状
  - 疑似心律失常
  - 评估抗心律失常药物疗效
- **监测时长**: 通常24-48小时

### ST段改变

- **正常范围**: 等电位线
- **有意义改变**: >0.1mV（1mm）
- **临床意义**: 
  - ST段下移：提示心肌缺血
  - ST段抬高：提示急性心肌损伤

### T波改变

- **正常形态**: 直立，与主波方向一致
- **异常形态**:
  - 倒置：提示心肌缺血
  - 平坦：非特异性改变
  - 高尖：提示高钾血症或超急性期心肌梗死

## 数据类型定义

所有类型定义位于 `@/types/chd.ts` 文件中，包括：

### 枚举类型

- `ECGExamType`: 心电图检查类型
- `STSegmentChangeType`: ST段改变类型
- `TWaveChangeType`: T波改变类型
- `ArrhythmiaType`: 心律失常类型
- `LeadPosition`: 导联位置

### 接口类型

- `ECGRecord`: 心电图记录
- `ECGAbnormality`: 异常标记
- `HolterReport`: 动态心电图报告
- `STSegmentChangeEvent`: ST段改变事件
- `HolterActivityLog`: 活动日志
- `HolterSymptomRecord`: 症状记录
- `ECGTrendData`: 趋势数据
- `ECGTrendAnalysis`: 趋势分析
- `ECGReminder`: 复查提醒
- `ECGImagePreview`: 图片预览
- `ClinicalGuideline`: 临床指南

## 样式说明

### 主题色

- **成功色**: `#67c23a` - 正常状态
- **警告色**: `#e6a23c` - 轻度异常
- **危险色**: `#f56c6c` - 明显异常
- **信息色**: `#409eff` - 一般信息

### 响应式设计

组件支持响应式布局：

- **桌面端**: 多列卡片布局
- **平板端**: 自适应列数
- **移动端**: 单列堆叠布局

## 后续优化建议

### 功能增强

1. **数据持久化**: 集成后端API，实现数据增删改查
2. **导出功能**: 支持导出PDF报告
3. **打印功能**: 支持打印心电图记录
4. **对比功能**: 支持多次心电图对比
5. **AI辅助**: 集成AI诊断建议

### 交互优化

1. **图表交互**: 添加图表缩放、平移功能
2. **筛选过滤**: 添加时间范围、异常类型筛选
3. **批量操作**: 支持批量标记、导出
4. **快捷键**: 添加常用操作快捷键

### 性能优化

1. **虚拟滚动**: 长列表性能优化
2. **懒加载**: 图片懒加载
3. **缓存策略**: 数据缓存优化
4. **按需加载**: 组件按需加载

## 测试建议

### 单元测试

- 测试数据计算逻辑（平均心率、异常统计等）
- 测试类型判断函数（心率异常、ST段状态等）
- 测试数据格式化函数

### 集成测试

- 测试组件挂载和渲染
- 测试用户交互（点击、滚动等）
- 测试弹窗打开和关闭

### E2E测试

- 测试完整用户流程
- 测试跨浏览器兼容性
- 测试响应式布局

## 维护说明

### 文件位置

```
frontend/web-admin/src/
├── components/
│   └── specialized/
│       └── Specialized/
│           └── CHD/
│               ├── ECGMonitor.vue          # 主组件
│               └── ECG_MONITOR_README.md   # 本文档
└── types/
    └── chd.ts                               # 类型定义
```

### 依赖关系

- `@/types/chd.ts`: 类型定义
- `element-plus`: UI组件
- `echarts`: 图表库
- `@element-plus/icons-vue`: 图标库

### 更新日志

#### v1.0.0 (2024-03-20)

- ✅ 创建心电图监测基础组件
- ✅ 实现心电图记录列表展示
- ✅ 实现异常标记功能
- ✅ 实现动态心电图报告展示
- ✅ 实现心电图趋势对比
- ✅ 实现ST段变化分析
- ✅ 添加临床指南提醒
- ✅ 创建完整的类型定义文件
- ✅ 添加组件文档

## 联系方式

如有问题或建议，请联系开发团队。

---

**文档版本**: v1.0.0  
**最后更新**: 2024-03-20  
**维护者**: 前端开发团队

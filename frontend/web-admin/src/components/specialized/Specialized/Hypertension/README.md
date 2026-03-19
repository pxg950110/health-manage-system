# 心血管风险评估组件

## 概述

心血管风险评估组件是一个基于《中国心血管病预防指南》的风险评估工具，用于评估个体10年心血管疾病风险，并提供个性化的干预建议。

## 文件结构

```
Hypertension/
├── CardiovascularRisk.vue          # 主组件（30KB）
├── BloodPressureMonitor.vue        # 血压监测组件
└── BloodPressureChart.vue          # 血压图表组件

utils/
└── risk-calculator.ts              # 风险计算工具类（15KB）

types/
└── cardiovascular-risk.ts          # 类型定义文件（6KB）
```

## 功能特性

### 1. 分步骤表单
- **步骤1**: 基本信息（年龄、性别）
- **步骤2**: 生活方式与疾病史（吸烟、糖尿病、心血管疾病史）
- **步骤3**: 生理指标（收缩压、总胆固醇、HDL胆固醇）
- **步骤4**: 评估结果展示

### 2. 风险计算
- 采用中国心血管风险评分模型（基于China-PAR模型）
- 计算因素包括：
  - 年龄
  - 性别
  - 吸烟状态
  - 糖尿病
  - 总胆固醇
  - HDL胆固醇
  - 收缩压
  - 已患心血管疾病

### 3. 风险分层
- **低危**: 10年风险 <5%
- **中危**: 10年风险 5%-9%
- **高危**: 10年风险 10%-19%
- **很高危**: 10年风险 ≥20% 或已患CVD

### 4. 可视化展示
- **风险仪表盘**: 仪表盘式进度展示10年风险百分比
- **雷达图**: 多维度展示各风险因素的评分
- **风险因素列表**: 详细展示每个因素的状态和评分

### 5. 个性化建议
根据风险等级和具体风险因素生成针对性建议：
- **生活方式建议**: 饮食、运动、戒烟等
- **药物治疗建议**: 降压、调脂、降糖等
- **监测随访建议**: 定期检查项目和频率
- **专科就诊建议**: 根据风险等级推荐就诊科室

## 使用方法

### 基本用法

```vue
<template>
  <CardiovascularRisk />
</template>

<script setup lang="ts">
import CardiovascularRisk from '@/components/specialized/Specialized/Hypertension/CardiovascularRisk.vue'
</script>
```

### 独立使用风险计算工具

```typescript
import { assessCardiovascularRisk, RiskLevel } from '@/utils/risk-calculator'

const factors = {
  age: 55,
  gender: 'male',
  smoking: true,
  diabetes: false,
  totalCholesterol: 5.8,
  hdlCholesterol: 1.0,
  systolicPressure: 145,
  hasCVD: false
}

const result = assessCardiovascularRisk(factors)
console.log('10年风险:', result.tenYearRisk + '%')
console.log('风险等级:', result.riskLevel)
console.log('建议:', result.recommendations)
```

## 类型定义

### RiskFactors
```typescript
interface RiskFactors {
  age: number                    // 年龄（20-100岁）
  gender: 'male' | 'female'      // 性别
  smoking: boolean               // 是否吸烟
  diabetes: boolean              // 是否患糖尿病
  totalCholesterol: number       // 总胆固醇（mmol/L）
  hdlCholesterol: number         // HDL胆固醇（mmol/L）
  systolicPressure: number       // 收缩压（mmHg）
  hasCVD?: boolean               // 是否已患心血管疾病
}
```

### RiskAssessment
```typescript
interface RiskAssessment {
  riskScore: number              // 风险评分
  riskLevel: RiskLevel           // 风险等级
  tenYearRisk: number            // 10年风险（%）
  riskFactors: RiskFactorAnalysis[] // 风险因素分析
  recommendations: Recommendation[] // 干预建议
}
```

## 技术栈

- **Vue 3**: Composition API
- **TypeScript**: 类型安全
- **Element Plus**: UI组件库
- **ECharts**: 图表可视化
- **SCSS**: 样式预处理

## 响应式设计

组件支持多种屏幕尺寸：
- **桌面端**: 完整展示所有功能
- **平板**: 优化布局，保持核心功能
- **移动端**: 垂直布局，优化触摸交互

## 临床指南依据

- 《中国心血管病预防指南（2017）》
- 《中国高血压防治指南（2018年修订版）》
- 《中国成人血脂异常防治指南（2016年修订版）》
- China-PAR项目风险预测模型

## 注意事项

1. 本评估工具仅供临床参考，不能替代医生的专业判断
2. 评估结果应结合患者实际情况综合分析
3. 已患心血管疾病患者直接判定为很高危
4. 建议定期（每3-12个月）重新评估风险

## 后续优化方向

1. 增加更多风险因素（如家族史、肥胖等）
2. 支持风险评估历史记录和趋势分析
3. 增加打印和导出PDF功能
4. 集成电子病历系统
5. 支持多语言

## 版本历史

- **v1.0.0** (2026-03-20): 初始版本
  - 完成基础风险评估功能
  - 实现4步表单流程
  - 添加风险仪表盘和雷达图
  - 生成个性化干预建议

## 作者

健康管理系统 - 前端开发团队

## 许可证

内部项目，仅供团队使用

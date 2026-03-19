/**
 * 专病组件管理模块
 *
 * 组件注册初始化文件
 * 在应用启动时自动注册所有专病组件
 */

import {
  registerComponent,
  registerComponents,
  getComponent,
  getAllComponents,
  getDiseaseComponents,
  getComponentsByType,
  unregisterComponent,
  clearAllComponents,
  type ComponentConfig,
  ComponentType
} from './register'

// 导入通用组件
import PatientSummary from './Common/PatientSummary.vue'

// 导入专病组件
import DiabetesMonitor from './Specialized/DiabetesMonitor.vue'

// 导入组合组件
import DiseaseOverview from './Composite/DiseaseOverview.vue'

/**
 * 通用组件配置
 */
const commonComponentConfigs: ComponentConfig[] = [
  {
    component_code: 'patient-summary',
    component_name: '患者基本信息',
    component: PatientSummary,
    diseases: [], // 空数组表示适用于所有疾病
    type: ComponentType.COMMON,
    icon: 'User',
    description: '显示患者的基本信息和健康指标概览',
    order: 1,
    enabled: true
  }
]

/**
 * 专病组件配置
 */
const specializedComponentConfigs: ComponentConfig[] = [
  {
    component_code: 'diabetes-monitor',
    component_name: '糖尿病血糖监测',
    component: DiabetesMonitor,
    diseases: ['DIABETES'],
    type: ComponentType.SPECIALIZED,
    icon: 'TrendCharts',
    description: '监测糖尿病患者的血糖水平、记录历史数据和趋势分析',
    order: 1,
    enabled: true
  }
]

/**
 * 组合组件配置
 */
const compositeComponentConfigs: ComponentConfig[] = [
  {
    component_code: 'disease-overview',
    component_name: '疾病综合概览',
    component: DiseaseOverview,
    diseases: [], // 适用于所有疾病
    type: ComponentType.COMPOSITE,
    icon: 'DataAnalysis',
    description: '综合展示疾病控制情况、风险提示和行动建议',
    order: 2,
    enabled: true
  }
]

/**
 * 初始化组件注册
 * 在应用启动时调用
 */
export function initSpecializedComponents(): void {
  console.log('[SpecializedComponents] 开始初始化组件注册...')

  // 注册通用组件
  const commonCount = registerComponents(commonComponentConfigs)
  console.log(`[SpecializedComponents] 通用组件注册完成: ${commonCount} 个`)

  // 注册专病组件
  const specializedCount = registerComponents(specializedComponentConfigs)
  console.log(`[SpecializedComponents] 专病组件注册完成: ${specializedCount} 个`)

  // 注册组合组件
  const compositeCount = registerComponents(compositeComponentConfigs)
  console.log(`[SpecializedComponents] 组合组件注册完成: ${compositeCount} 个`)

  console.log('[SpecializedComponents] 组件初始化完成')
}

/**
 * 导出所有组件供手动注册使用
 */
export {
  // 注册函数
  registerComponent,
  registerComponents,

  // 查询函数
  getComponent,
  getAllComponents,
  getDiseaseComponents,
  getComponentsByType,

  // 卸载函数
  unregisterComponent,
  clearAllComponents,

  // 类型和枚举
  ComponentConfig,
  ComponentType,

  // 导出组件
  PatientSummary,
  DiabetesMonitor,
  DiseaseOverview,

  // 组件配置
  commonComponentConfigs,
  specializedComponentConfigs,
  compositeComponentConfigs
}

export default {
  initSpecializedComponents,
  registerComponent,
  registerComponents,
  getComponent,
  getAllComponents,
  getDiseaseComponents,
  getComponentsByType,
  unregisterComponent,
  clearAllComponents
}

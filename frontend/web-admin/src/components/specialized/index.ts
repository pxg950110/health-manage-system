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

// 导入专病组件 - 高血压
import BloodPressureMonitor from './Specialized/Hypertension/BloodPressureMonitor.vue'
import BloodPressureChart from './Specialized/Hypertension/BloodPressureChart.vue'
import CardiovascularRisk from './Specialized/Hypertension/CardiovascularRisk.vue'
import AntihypertensivePlan from './Specialized/Hypertension/AntihypertensivePlan.vue'

// 导入专病组件 - 糖尿病
import DiabetesMonitor from './Specialized/DiabetesMonitor.vue'
import BloodGlucoseMonitor from './Specialized/Diabetes/BloodGlucoseMonitor.vue'
import GlucoseChart from './Specialized/Diabetes/GlucoseChart.vue'
import ComplicationScreening from './Specialized/Diabetes/ComplicationScreening.vue'
import DietExercisePlan from './Specialized/Diabetes/DietExercisePlan.vue'

// 导入专病组件 - 冠心病
import ECGMonitor from './Specialized/CHD/ECGMonitor.vue'
import ECGChart from './Specialized/CHD/ECGChart.vue'
import AnginaAssessment from './Specialized/CHD/AnginaAssessment.vue'
import PCIRecords from './Specialized/CHD/PCIRecords.vue'

// 导入专病组件 - 脑梗死
import NeurologicalAssessment from './Specialized/Stroke/NeurologicalAssessment.vue'
import RehabilitationRecords from './Specialized/Stroke/RehabilitationRecords.vue'
import SecondaryPrevention from './Specialized/Stroke/SecondaryPrevention.vue'

// 导入专病组件 - 慢阻肺(COPD)
import LungFunctionMonitor from './Specialized/COPD/LungFunctionMonitor.vue'
import ExacerbationAssessment from './Specialized/COPD/ExacerbationAssessment.vue'
import RespiratoryRehab from './Specialized/COPD/RespiratoryRehab.vue'

// 导入组合组件
import DiseaseOverview from './Composite/DiseaseOverview.vue'
import MultimorbidityAssessment from './Composite/MultimorbidityAssessment.vue'
import DrugInteractionChecker from './Composite/DrugInteractionChecker.vue'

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
  // 高血压专病组件
  {
    component_code: 'blood-pressure-monitor',
    component_name: '血压监测',
    component: BloodPressureMonitor,
    diseases: ['HYPERTENSION'],
    type: ComponentType.SPECIALIZED,
    icon: 'Odometer',
    description: '定期监测血压，守护心血管健康',
    order: 1,
    enabled: true
  },
  {
    component_code: 'blood-pressure-chart',
    component_name: '血压趋势图表',
    component: BloodPressureChart,
    diseases: ['HYPERTENSION'],
    type: ComponentType.SPECIALIZED,
    icon: 'TrendCharts',
    description: '血压变化趋势可视化分析',
    order: 2,
    enabled: true
  },
  {
    component_code: 'cardiovascular-risk',
    component_name: '心血管风险评估',
    component: CardiovascularRisk,
    diseases: ['HYPERTENSION'],
    type: ComponentType.SPECIALIZED,
    icon: 'Warning',
    description: '评估心血管疾病风险等级',
    order: 3,
    enabled: true
  },
  {
    component_code: 'antihypertensive-plan',
    component_name: '降压方案',
    component: AntihypertensivePlan,
    diseases: ['HYPERTENSION'],
    type: ComponentType.SPECIALIZED,
    icon: 'Document',
    description: '个性化降压治疗方案',
    order: 4,
    enabled: true
  },

  // 糖尿病专病组件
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
  },
  {
    component_code: 'blood-glucose-monitor',
    component_name: '血糖监测',
    component: BloodGlucoseMonitor,
    diseases: ['DIABETES'],
    type: ComponentType.SPECIALIZED,
    icon: 'Odometer',
    description: '血糖数据录入和监测',
    order: 2,
    enabled: true
  },
  {
    component_code: 'glucose-chart',
    component_name: '血糖趋势图表',
    component: GlucoseChart,
    diseases: ['DIABETES'],
    type: ComponentType.SPECIALIZED,
    icon: 'DataLine',
    description: '血糖变化趋势可视化分析',
    order: 3,
    enabled: true
  },
  {
    component_code: 'complication-screening',
    component_name: '并发症筛查',
    component: ComplicationScreening,
    diseases: ['DIABETES'],
    type: ComponentType.SPECIALIZED,
    icon: 'Search',
    description: '糖尿病并发症筛查和预防',
    order: 4,
    enabled: true
  },
  {
    component_code: 'diet-exercise-plan',
    component_name: '饮食运动计划',
    component: DietExercisePlan,
    diseases: ['DIABETES'],
    type: ComponentType.SPECIALIZED,
    icon: 'Calendar',
    description: '个性化饮食和运动方案',
    order: 5,
    enabled: true
  },

  // 冠心病专病组件
  {
    component_code: 'ecg-monitor',
    component_name: '心电图监测',
    component: ECGMonitor,
    diseases: ['CHD'],
    type: ComponentType.SPECIALIZED,
    icon: 'Monitor',
    description: '心电图数据监测和分析',
    order: 1,
    enabled: true
  },
  {
    component_code: 'ecg-chart',
    component_name: '心电图趋势图表',
    component: ECGChart,
    diseases: ['CHD'],
    type: ComponentType.SPECIALIZED,
    icon: 'TrendCharts',
    description: '心电图变化趋势分析',
    order: 2,
    enabled: true
  },
  {
    component_code: 'angina-assessment',
    component_name: '心绞痛评估',
    component: AnginaAssessment,
    diseases: ['CHD'],
    type: ComponentType.SPECIALIZED,
    icon: 'Warning',
    description: '心绞痛症状评估和分级',
    order: 3,
    enabled: true
  },
  {
    component_code: 'pci-records',
    component_name: 'PCI手术记录',
    component: PCIRecords,
    diseases: ['CHD'],
    type: ComponentType.SPECIALIZED,
    icon: 'Document',
    description: '经皮冠状动脉介入治疗记录',
    order: 4,
    enabled: true
  },

  // 脑梗死专病组件
  {
    component_code: 'neurological-assessment',
    component_name: '神经功能评估',
    component: NeurologicalAssessment,
    diseases: ['STROKE'],
    type: ComponentType.SPECIALIZED,
    icon: 'Cpu',
    description: 'NIHSS、mRS、Barthel等神经功能评估',
    order: 1,
    enabled: true
  },
  {
    component_code: 'rehabilitation-records',
    component_name: '康复训练记录',
    component: RehabilitationRecords,
    diseases: ['STROKE'],
    type: ComponentType.SPECIALIZED,
    icon: 'FirstAidKit',
    description: '康复训练计划和记录',
    order: 2,
    enabled: true
  },
  {
    component_code: 'secondary-prevention',
    component_name: '二级预防方案',
    component: SecondaryPrevention,
    diseases: ['STROKE'],
    type: ComponentType.SPECIALIZED,
    icon: 'Shield',
    description: '脑卒中二级预防和危险因素控制',
    order: 3,
    enabled: true
  },

  // 慢阻肺专病组件
  {
    component_code: 'lung-function-monitor',
    component_name: '肺功能监测',
    component: LungFunctionMonitor,
    diseases: ['COPD'],
    type: ComponentType.SPECIALIZED,
    icon: 'DataAnalysis',
    description: 'FEV1、FVC等肺功能指标监测',
    order: 1,
    enabled: true
  },
  {
    component_code: 'exacerbation-assessment',
    component_name: '急性加重评估',
    component: ExacerbationAssessment,
    diseases: ['COPD'],
    type: ComponentType.SPECIALIZED,
    icon: 'WarningFilled',
    description: 'COPD急性加重风险评估和预防',
    order: 2,
    enabled: true
  },
  {
    component_code: 'respiratory-rehab',
    component_name: '呼吸康复方案',
    component: RespiratoryRehab,
    diseases: ['COPD'],
    type: ComponentType.SPECIALIZED,
    icon: 'Lung',
    description: '呼吸训练和运动康复计划',
    order: 3,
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
    order: 1,
    enabled: true
  },
  {
    component_code: 'multimorbidity-assessment',
    component_name: '多病共存评估',
    component: MultimorbidityAssessment,
    diseases: [], // 空数组表示适用于所有疾病
    type: ComponentType.COMPOSITE,
    icon: 'DataAnalysis',
    description: '多种疾病综合评估和整合型照护计划',
    order: 2,
    enabled: true
  },
  {
    component_code: 'drug-interaction-checker',
    component_name: '用药冲突检测',
    component: DrugInteractionChecker,
    diseases: [], // 空数组表示适用于所有疾病
    type: ComponentType.COMPOSITE,
    icon: 'Warning',
    description: '多重用药检测和药物相互作用分析',
    order: 3,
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
 * 从远程API初始化组件注册
 * 优先使用远程配置，失败时回退到本地配置
 */
export async function initSpecializedComponentsFromRemote(): Promise<void> {
  console.log('[SpecializedComponents] 开始从远程加载组件配置...')

  try {
    // 动态导入API以避免循环依赖
    const { getPublishedComponents } = await import('@/api/component-library')
    const response = await getPublishedComponents()
    const remoteConfigs = response.data || []

    if (remoteConfigs.length > 0) {
      // 清除现有注册
      clearAllComponents()

      // 动态导入组件的映射
      const componentModules = import.meta.glob('./**/*.vue')

      let registeredCount = 0

      for (const config of remoteConfigs) {
        try {
          // 转换路径格式: @/components/specialized/... -> ./...
          const vuePath = config.componentPath
            .replace('@/', './')
            .replace('.vue', '') + '.vue'

          if (componentModules[vuePath]) {
            const module = await componentModules[vuePath]() as { default: any }

            registerComponent({
              component_code: config.componentCode,
              component_name: config.componentName,
              component: module.default,
              diseases: config.diseaseCodes || [],
              type: config.componentType as ComponentType,
              icon: config.icon,
              description: config.description,
              order: config.sortOrder,
              props: config.defaultProps,
              enabled: config.status === 'published'
            })
            registeredCount++
          } else {
            console.warn(`[SpecializedComponents] 组件路径不存在: ${vuePath}`)
          }
        } catch (error) {
          console.warn(`[SpecializedComponents] 注册组件失败: ${config.componentCode}`, error)
        }
      }

      console.log(`[SpecializedComponents] 远程组件注册完成: ${registeredCount} 个`)
    } else {
      // 回退到本地配置
      console.log('[SpecializedComponents] 远程配置为空，使用本地配置')
      initSpecializedComponents()
    }
  } catch (error) {
    console.error('[SpecializedComponents] 远程加载失败，回退到本地配置', error)
    initSpecializedComponents()
  }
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
  MultimorbidityAssessment,
  DrugInteractionChecker,

  // 组件配置
  commonComponentConfigs,
  specializedComponentConfigs,
  compositeComponentConfigs
}

export default {
  initSpecializedComponents,
  initSpecializedComponentsFromRemote,
  registerComponent,
  registerComponents,
  getComponent,
  getAllComponents,
  getDiseaseComponents,
  getComponentsByType,
  unregisterComponent,
  clearAllComponents
}

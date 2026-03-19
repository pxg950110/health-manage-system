/**
 * 高血压专病组件集成配置
 * @description 注册所有高血压相关组件，配置元数据、依赖关系和加载顺序
 * @author 健康管理系统前端团队
 * @date 2026-03-20
 */

import { ComponentType, type ComponentConfig } from '../register'
import BloodPressureMonitor from '../Specialized/Hypertension/BloodPressureMonitor.vue'
import BloodPressureChart from '../Specialized/Hypertension/BloodPressureChart.vue'
import CardiovascularRisk from '../Specialized/Hypertension/CardiovascularRisk.vue'
import AntihypertensivePlan from '../Specialized/Hypertension/AntihypertensivePlan.vue'

/**
 * 组件依赖关系定义
 */
interface ComponentDependency {
  /** 依赖的组件代码 */
  dependsOn?: string[]
  /** 数据依赖（需要从其他组件获取的数据） */
  dataDependency?: string[]
}

/**
 * 高血压组件扩展配置
 */
interface HypertensionComponentConfig extends ComponentConfig {
  /** 组件依赖关系 */
  dependencies?: ComponentDependency
  /** 组件分组 */
  group?: string
  /** 是否为核心组件 */
  isCore?: boolean
}

/**
 * 1. 血压监测组件配置
 * @description 基础数据采集组件，用于记录患者的血压数据
 */
export const BloodPressureMonitorConfig: HypertensionComponentConfig = {
  // 基本信息
  component_code: 'ht_bp_monitor_001',
  component_name: '血压监测',
  component: BloodPressureMonitor,
  
  // 组件分类
  type: ComponentType.SPECIALIZED,
  group: 'hypertension',
  isCore: true,
  
  // 适用疾病（ICD-10代码）
  diseases: ['I10', 'I11', 'I12', 'I13', 'I15'],
  
  // 显示配置
  icon: 'Odometer',
  description: '用于记录和监测患者的血压数据，包括收缩压、舒张压、心率等指标，提供历史记录查询和统计分析功能。',
  order: 100,
  enabled: true,
  
  // 组件属性
  props: {
    patientId: {
      type: Number,
      required: false,
      default: undefined,
      description: '患者ID，用于关联患者数据'
    }
  },
  
  // 依赖关系（无依赖，是基础组件）
  dependencies: {
    dependsOn: [],
    dataDependency: []
  },
  
  // 元数据
  metadata: {
    version: '1.0.0',
    author: 'Health Manager System',
    createdAt: '2026-03-19',
    updatedAt: '2026-03-20',
    tags: ['高血压', '血压监测', '慢病管理', '心血管', '数据采集'],
    features: [
      '血压数据录入（收缩压、舒张压、心率）',
      '测量时间和位置记录',
      '测量状态标记（静息、运动后、服药后等）',
      '数据验证（收缩压90-200、舒张压60-130）',
      '历史记录查询和展示',
      '数据统计分析（平均值、异常率等）',
      '血压等级自动判断',
      '异常数据标记和提醒',
      '本地数据存储（localStorage）'
    ],
    apiDependencies: [],
    dataOutput: ['bloodPressureRecords', 'statistics']
  }
}

/**
 * 2. 血压趋势图表组件配置
 * @description 数据可视化组件，依赖血压监测组件的数据
 */
export const BloodPressureChartConfig: HypertensionComponentConfig = {
  // 基本信息
  component_code: 'ht_bp_chart_002',
  component_name: '血压趋势图',
  component: BloodPressureChart,
  
  // 组件分类
  type: ComponentType.SPECIALIZED,
  group: 'hypertension',
  isCore: true,
  
  // 适用疾病
  diseases: ['I10', 'I11', 'I12', 'I13', 'I15'],
  
  // 显示配置
  icon: 'TrendCharts',
  description: '以图表形式展示血压数据的历史趋势，支持日、周、月三种视图，提供达标率统计和异常数据标记功能。',
  order: 200,
  enabled: true,
  
  // 组件属性
  props: {
    patientId: {
      type: Number,
      required: false,
      default: undefined,
      description: '患者ID'
    },
    defaultView: {
      type: String,
      required: false,
      default: 'week',
      description: '默认视图（day/week/month）'
    }
  },
  
  // 依赖关系
  dependencies: {
    dependsOn: ['ht_bp_monitor_001'],
    dataDependency: ['bloodPressureRecords']
  },
  
  // 元数据
  metadata: {
    version: '1.0.0',
    author: 'Health Manager System',
    createdAt: '2026-03-19',
    updatedAt: '2026-03-20',
    tags: ['高血压', '血压趋势', '数据可视化', '图表', 'ECharts'],
    features: [
      '日/周/月三种趋势视图',
      '收缩压和舒张压双线图',
      '达标区域可视化',
      '异常数据点标记',
      '达标率统计',
      '数据导出功能',
      '图表缩放和平移',
      '响应式设计'
    ],
    apiDependencies: [],
    dataOutput: ['trendAnalysis', 'complianceRate']
  }
}

/**
 * 3. 心血管风险评估组件配置
 * @description 风险评估工具，基于临床指南
 */
export const CardiovascularRiskConfig: HypertensionComponentConfig = {
  // 基本信息
  component_code: 'ht_cv_risk_003',
  component_name: '心血管风险评估',
  component: CardiovascularRisk,
  
  // 组件分类
  type: ComponentType.SPECIALIZED,
  group: 'hypertension',
  isCore: true,
  
  // 适用疾病
  diseases: ['I10', 'I11', 'I12', 'I13', 'I15'],
  
  // 显示配置
  icon: 'Warning',
  description: '基于《中国心血管病预防指南》的风险评估工具，评估个体10年心血管疾病风险，并提供个性化干预建议。',
  order: 300,
  enabled: true,
  
  // 组件属性
  props: {
    patientId: {
      type: Number,
      required: false,
      default: undefined,
      description: '患者ID'
    },
    prefillData: {
      type: Object,
      required: false,
      default: undefined,
      description: '预填充的评估数据'
    }
  },
  
  // 依赖关系（可依赖血压数据，但也可独立使用）
  dependencies: {
    dependsOn: [],
    dataDependency: ['bloodPressureRecords'] // 可选依赖
  },
  
  // 元数据
  metadata: {
    version: '1.0.0',
    author: 'Health Manager System',
    createdAt: '2026-03-20',
    updatedAt: '2026-03-20',
    tags: ['高血压', '心血管风险', '风险评估', 'China-PAR', '预防指南'],
    features: [
      '分步骤表单（4步）',
      '基于China-PAR模型的风险计算',
      '风险分层（低危/中危/高危/很高危）',
      '风险仪表盘可视化',
      '雷达图多维度展示',
      '个性化干预建议',
      '生活方式建议',
      '药物治疗建议',
      '监测随访建议'
    ],
    apiDependencies: [],
    dataOutput: ['riskAssessment', 'recommendations'],
    clinicalGuidelines: [
      '《中国心血管病预防指南（2017）》',
      '《中国高血压防治指南（2018年修订版）》',
      '《中国成人血脂异常防治指南（2016年修订版）》'
    ]
  }
}

/**
 * 4. 降压方案管理组件配置
 * @description 用药管理组件，提供完整的降压药物管理
 */
export const AntihypertensivePlanConfig: HypertensionComponentConfig = {
  // 基本信息
  component_code: 'ht_plan_004',
  component_name: '降压方案',
  component: AntihypertensivePlan,
  
  // 组件分类
  type: ComponentType.SPECIALIZED,
  group: 'hypertension',
  isCore: true,
  
  // 适用疾病
  diseases: ['I10', 'I11', 'I12', 'I13', 'I15'],
  
  // 显示配置
  icon: 'FirstAidKit',
  description: '提供完整的降压药物管理功能，包括用药记录、血压控制分析、药物相互作用检查和方案调整建议。',
  order: 400,
  enabled: true,
  
  // 组件属性
  props: {
    patientId: {
      type: Number,
      required: false,
      default: undefined,
      description: '患者ID'
    }
  },
  
  // 依赖关系
  dependencies: {
    dependsOn: ['ht_bp_monitor_001'],
    dataDependency: ['bloodPressureRecords', 'statistics']
  },
  
  // 元数据
  metadata: {
    version: '1.0.0',
    author: 'Health Manager System',
    createdAt: '2026-03-20',
    updatedAt: '2026-03-20',
    tags: ['高血压', '降压方案', '用药管理', '药物相互作用', '临床指南'],
    features: [
      '当前用药列表（时间轴展示）',
      '添加/编辑/停用药物',
      '药物信息卡片',
      '用药历史记录',
      '血压达标率分析',
      '平均血压统计',
      '目标血压对比',
      '控制状态评估',
      '药物相互作用检查',
      '相互作用严重程度分级（轻微/中等/严重/禁忌）',
      '基于临床指南的联合用药推荐',
      '方案调整建议',
      '不良反应记录'
    ],
    apiDependencies: [],
    dataOutput: ['medicationPlan', 'interactions', 'recommendations'],
    supportedDrugs: {
      CCB: ['氨氯地平', '硝苯地平控释片'],
      ACEI: ['依那普利', '雷米普利'],
      ARB: ['氯沙坦', '缬沙坦'],
      diuretic: ['氢氯噻嗪', '吲达帕胺'],
      betaBlocker: ['美托洛尔', '比索洛尔']
    }
  }
}

/**
 * 高血压专病所有组件配置列表
 * @description 按照加载顺序排列
 */
export const HypertensionComponents: HypertensionComponentConfig[] = [
  BloodPressureMonitorConfig,   // 1. 数据采集（无依赖）
  BloodPressureChartConfig,     // 2. 数据可视化（依赖1）
  CardiovascularRiskConfig,     // 3. 风险评估（可选依赖1）
  AntihypertensivePlanConfig    // 4. 方案管理（依赖1）
]

/**
 * 组件依赖关系图
 */
export const ComponentDependencyGraph: Record<string, string[]> = {
  'ht_bp_monitor_001': [],
  'ht_bp_chart_002': ['ht_bp_monitor_001'],
  'ht_cv_risk_003': [],
  'ht_plan_004': ['ht_bp_monitor_001']
}

/**
 * 组件加载顺序（拓扑排序）
 * @description 确保依赖组件先加载
 */
export const ComponentLoadOrder: string[] = [
  'ht_bp_monitor_001',  // 基础数据采集
  'ht_bp_chart_002',    // 数据可视化
  'ht_cv_risk_003',     // 风险评估（可与2并行）
  'ht_plan_004'         // 方案管理
]

/**
 * 组件分组信息
 */
export const HypertensionComponentGroup = {
  name: '高血压专病组件',
  code: 'hypertension',
  description: '高血压患者的综合管理组件，包括血压监测、趋势分析、风险评估和降压方案管理',
  components: HypertensionComponents,
  totalCount: 4,
  coreCount: 4,
  version: '1.0.0',
  clinicalGuidelines: [
    '《中国高血压防治指南（2018年修订版）》',
    '《中国心血管病预防指南（2017）》',
    '《中国成人血脂异常防治指南（2016年修订版）》'
  ]
}

/**
 * 获取组件依赖关系
 * @param componentCode 组件代码
 * @returns 依赖的组件代码列表
 */
export function getComponentDependencies(componentCode: string): string[] {
  return ComponentDependencyGraph[componentCode] || []
}

/**
 * 检查组件是否可以加载
 * @param componentCode 组件代码
 * @param loadedComponents 已加载的组件代码列表
 * @returns 是否可以加载
 */
export function canLoadComponent(
  componentCode: string,
  loadedComponents: string[]
): boolean {
  const dependencies = getComponentDependencies(componentCode)
  return dependencies.every(dep => loadedComponents.includes(dep))
}

/**
 * 获取下一个可加载的组件
 * @param loadedComponents 已加载的组件代码列表
 * @returns 下一个可加载的组件配置，如果没有则返回null
 */
export function getNextLoadableComponent(
  loadedComponents: string[]
): HypertensionComponentConfig | null {
  for (const componentCode of ComponentLoadOrder) {
    if (!loadedComponents.includes(componentCode) && 
        canLoadComponent(componentCode, loadedComponents)) {
      return HypertensionComponents.find(c => c.component_code === componentCode) || null
    }
  }
  return null
}

/**
 * 验证组件配置完整性
 * @param config 组件配置
 * @returns 验证结果
 */
export function validateComponentConfig(
  config: HypertensionComponentConfig
): { valid: boolean; errors: string[] } {
  const errors: string[] = []

  // 必填字段检查
  if (!config.component_code) errors.push('缺少 component_code')
  if (!config.component_name) errors.push('缺少 component_name')
  if (!config.component) errors.push('缺少 component')
  if (!config.type) errors.push('缺少 type')
  if (!config.diseases || config.diseases.length === 0) {
    errors.push('缺少 diseases 或 diseases 为空')
  }

  // 依赖关系检查
  if (config.dependencies?.dependsOn) {
    for (const dep of config.dependencies.dependsOn) {
      if (!ComponentDependencyGraph[config.component_code]?.includes(dep)) {
        errors.push(`依赖关系不一致：${dep} 未在依赖图中声明`)
      }
    }
  }

  return {
    valid: errors.length === 0,
    errors
  }
}

/**
 * 批量验证所有组件配置
 * @returns 验证结果列表
 */
export function validateAllComponents(): Array<{
  componentCode: string
  valid: boolean
  errors: string[]
}> {
  return HypertensionComponents.map(config => ({
    componentCode: config.component_code,
    ...validateComponentConfig(config)
  }))
}

/**
 * 默认导出
 */
export default {
  components: HypertensionComponents,
  group: HypertensionComponentGroup,
  dependencyGraph: ComponentDependencyGraph,
  loadOrder: ComponentLoadOrder,
  getComponentDependencies,
  canLoadComponent,
  getNextLoadableComponent,
  validateComponentConfig,
  validateAllComponents
}

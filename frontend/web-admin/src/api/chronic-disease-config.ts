/**
 * 专病配置管理 - API接口
 */

import request from '@/utils/request'
import type {
  ChronicDiseaseConfig,
  ChronicDiseaseConfigRequest,
  ComponentLibrary,
  ComponentLibraryRequest,
  PaginationParams,
  PaginationResponse
} from '@/types/chronic-disease'

// ==================== 专病配置相关API ====================

/**
 * 获取专病配置列表
 */
export function getChronicDiseaseList(params?: PaginationParams) {
  return request<PaginationResponse<ChronicDiseaseConfig>>({
    url: '/chronic-disease-config/list',
    method: 'get',
    params
  })
}

/**
 * 获取专病配置详情
 */
export function getChronicDiseaseDetail(id: string) {
  return request<ChronicDiseaseConfig>({
    url: `/chronic-disease-config/${id}`,
    method: 'get'
  })
}

/**
 * 创建专病配置
 */
export function createChronicDisease(data: ChronicDiseaseConfigRequest) {
  return request<ChronicDiseaseConfig>({
    url: '/chronic-disease-config',
    method: 'post',
    data
  })
}

/**
 * 更新专病配置
 */
export function updateChronicDisease(id: string, data: ChronicDiseaseConfigRequest) {
  return request<ChronicDiseaseConfig>({
    url: `/chronic-disease-config/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除专病配置
 */
export function deleteChronicDisease(id: string) {
  return request<void>({
    url: `/chronic-disease-config/${id}`,
    method: 'delete'
  })
}

/**
 * 切换专病状态
 */
export function toggleChronicDiseaseStatus(id: string) {
  return request<ChronicDiseaseConfig>({
    url: `/chronic-disease-config/${id}/toggle-status`,
    method: 'post'
  })
}

// ==================== 组件库相关API ====================

/**
 * 获取组件库列表
 */
export function getComponentLibraryList(params?: PaginationParams) {
  return request<PaginationResponse<ComponentLibrary>>({
    url: '/component-library/list',
    method: 'get',
    params
  })
}

/**
 * 获取所有组件库（不分页）
 */
export function getAllComponentLibraries() {
  return request<ComponentLibrary[]>({
    url: '/component-library/all',
    method: 'get'
  })
}

/**
 * 获取组件库详情
 */
export function getComponentLibraryDetail(id: string) {
  return request<ComponentLibrary>({
    url: `/component-library/${id}`,
    method: 'get'
  })
}

/**
 * 创建组件
 */
export function createComponentLibrary(data: ComponentLibraryRequest) {
  return request<ComponentLibrary>({
    url: '/component-library',
    method: 'post',
    data
  })
}

/**
 * 更新组件
 */
export function updateComponentLibrary(id: string, data: ComponentLibraryRequest) {
  return request<ComponentLibrary>({
    url: `/component-library/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除组件
 */
export function deleteComponentLibrary(id: string) {
  return request<void>({
    url: `/component-library/${id}`,
    method: 'delete'
  })
}

/**
 * 按分类获取组件列表
 */
export function getComponentsByCategory(category: string) {
  return request<ComponentLibrary[]>({
    url: `/component-library/category/${category}`,
    method: 'get'
  })
}

// ==================== Mock数据（临时使用，后续对接真实API） ====================

// 临时导出Mock数据用于开发
export const mockComponentLibraries: ComponentLibrary[] = [
  {
    id: 'monitor-vital-signs',
    name: '生命体征监测',
    category: 'monitor',
    description: '监测患者血压、心率、体温等基本生命体征',
    icon: 'Monitor',
    component: 'VitalSignsMonitor',
    propsSchema: [
      {
        name: 'showBloodPressure',
        type: 'boolean',
        label: '显示血压',
        default: true
      },
      {
        name: 'showHeartRate',
        type: 'boolean',
        label: '显示心率',
        default: true
      },
      {
        name: 'showTemperature',
        type: 'boolean',
        label: '显示体温',
        default: true
      },
      {
        name: 'refreshInterval',
        type: 'number',
        label: '刷新间隔（秒）',
        default: 60,
        validation: { min: 10, max: 3600 }
      }
    ],
    createdAt: new Date(),
    updatedAt: new Date()
  },
  {
    id: 'monitor-blood-glucose',
    name: '血糖监测',
    category: 'monitor',
    description: '监测患者空腹血糖、餐后血糖等指标',
    icon: 'Odometer',
    component: 'BloodGlucoseMonitor',
    propsSchema: [
      {
        name: 'showFasting',
        type: 'boolean',
        label: '显示空腹血糖',
        default: true
      },
      {
        name: 'showPostprandial',
        type: 'boolean',
        label: '显示餐后血糖',
        default: true
      },
      {
        name: 'targetRange',
        type: 'string',
        label: '目标范围',
        default: '4.4-7.0'
      }
    ],
    createdAt: new Date(),
    updatedAt: new Date()
  },
  {
    id: 'assessment-risk',
    name: '风险评估',
    category: 'assessment',
    description: '评估患者疾病风险等级',
    icon: 'Warning',
    component: 'RiskAssessment',
    propsSchema: [
      {
        name: 'riskLevels',
        type: 'select',
        label: '风险等级',
        default: 'low',
        options: ['low', 'medium', 'high', 'critical']
      },
      {
        name: 'showRecommendations',
        type: 'boolean',
        label: '显示建议',
        default: true
      }
    ],
    createdAt: new Date(),
    updatedAt: new Date()
  },
  {
    id: 'assessment-quality-life',
    name: '生活质量评估',
    category: 'assessment',
    description: '评估患者生活质量状况',
    icon: 'TrendCharts',
    component: 'QualityOfLifeAssessment',
    propsSchema: [
      {
        name: 'assessmentType',
        type: 'select',
        label: '评估类型',
        default: 'SF-36',
        options: ['SF-36', 'EQ-5D', 'WHOQOL']
      }
    ],
    createdAt: new Date(),
    updatedAt: new Date()
  },
  {
    id: 'plan-medication',
    name: '用药计划',
    category: 'plan',
    description: '管理患者用药计划和提醒',
    icon: 'Calendar',
    component: 'MedicationPlan',
    propsSchema: [
      {
        name: 'showReminders',
        type: 'boolean',
        label: '显示提醒',
        default: true
      },
      {
        name: 'reminderTimes',
        type: 'string',
        label: '提醒时间',
        default: '08:00,12:00,18:00'
      }
    ],
    createdAt: new Date(),
    updatedAt: new Date()
  },
  {
    id: 'plan-rehabilitation',
    name: '康复计划',
    category: 'plan',
    description: '制定和管理患者康复训练计划',
    icon: 'SetUp',
    component: 'RehabilitationPlan',
    propsSchema: [
      {
        name: 'planDuration',
        type: 'number',
        label: '计划周期（周）',
        default: 12,
        validation: { min: 1, max: 52 }
      },
      {
        name: 'showProgress',
        type: 'boolean',
        label: '显示进度',
        default: true
      }
    ],
    createdAt: new Date(),
    updatedAt: new Date()
  },
  {
    id: 'other-notes',
    name: '备注说明',
    category: 'other',
    description: '显示备注和说明信息',
    icon: 'Document',
    component: 'NotesDisplay',
    propsSchema: [
      {
        name: 'title',
        type: 'string',
        label: '标题',
        default: '备注信息'
      },
      {
        name: 'allowEdit',
        type: 'boolean',
        label: '允许编辑',
        default: false
      }
    ],
    createdAt: new Date(),
    updatedAt: new Date()
  }
]

export const mockChronicDiseases: ChronicDiseaseConfig[] = [
  {
    id: 'diabetes',
    name: '糖尿病',
    code: 'DIABETES',
    description: '糖尿病患者的综合管理，包括血糖监测、并发症预防等',
    icon: 'Odometer',
    color: '#667eea',
    status: 'published',
    components: [
      {
        id: 'inst-1',
        componentId: 'monitor-blood-glucose',
        name: '血糖监测',
        props: { showFasting: true, showPostprandial: true },
        order: 1,
        visible: true
      },
      {
        id: 'inst-2',
        componentId: 'plan-medication',
        name: '用药计划',
        props: { showReminders: true },
        order: 2,
        visible: true
      }
    ],
    createdAt: new Date(),
    updatedAt: new Date()
  },
  {
    id: 'hypertension',
    name: '高血压',
    code: 'HYPERTENSION',
    description: '高血压患者的血压管理和并发症预防',
    icon: 'Monitor',
    color: '#f5576c',
    status: 'published',
    components: [
      {
        id: 'inst-3',
        componentId: 'monitor-vital-signs',
        name: '生命体征监测',
        props: { showBloodPressure: true, showHeartRate: true },
        order: 1,
        visible: true
      },
      {
        id: 'inst-4',
        componentId: 'assessment-risk',
        name: '心血管风险评估',
        props: { riskLevels: 'medium' },
        order: 2,
        visible: true
      }
    ],
    createdAt: new Date(),
    updatedAt: new Date()
  }
]

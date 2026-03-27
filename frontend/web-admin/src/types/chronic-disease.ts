/**
 * 专病管理系统 - TypeScript 类型定义
 */

// 属性定义
export interface PropSchema {
  name: string
  type: 'string' | 'number' | 'boolean' | 'select' | 'color'
  label: string
  default?: any
  options?: string[]
  validation?: {
    min?: number
    max?: number
    required?: boolean
  }
}

// 组件库
export interface ComponentLibrary {
  id: string                    // 组件ID
  name: string                  // 组件名称
  category: 'monitor' | 'assessment' | 'plan' | 'other' // 分类
  description: string           // 描述
  icon: string                  // 图标
  propsSchema: PropSchema[]     // 属性定义
  component: string             // Vue组件名
  createdAt?: Date
  updatedAt?: Date
}

// 组件实例
export interface ComponentInstance {
  id: string                    // 组件实例ID
  componentId: string           // 组件库ID
  name: string                  // 显示名称
  props: Record<string, any>    // 组件属性
  order: number                 // 显示顺序
  visible: boolean              // 是否可见
}

// 专病配置
export interface ChronicDiseaseConfig {
  id: string                    // 专病ID
  name: string                  // 专病名称
  code: string                  // 专病代码
  description: string           // 描述
  icon: string                  // 图标
  color: string                 // 主题色
  components: ComponentInstance[] // 包含的组件
  status: 'draft' | 'published' | 'archived' // 状态
  createdAt: Date
  updatedAt: Date
}

// 专病配置创建/更新请求
export interface ChronicDiseaseConfigRequest {
  name: string
  code: string
  description: string
  icon: string
  color: string
  components: ComponentInstance[]
  status?: 'draft' | 'published' | 'archived'
}

// 组件库创建/更新请求
export interface ComponentLibraryRequest {
  name: string
  category: 'monitor' | 'assessment' | 'plan' | 'other'
  description: string
  icon: string
  propsSchema: PropSchema[]
  component: string
}

// 分页请求
export interface PaginationParams {
  page: number
  pageSize: number
  keyword?: string
  status?: 'draft' | 'published' | 'archived' | 'all'
  category?: string
}

// 分页响应
export interface PaginationResponse<T> {
  list: T[]
  total: number
  page: number
  pageSize: number
}

// 组件分类枚举
export const ComponentCategoryMap = {
  monitor: '监测组件',
  assessment: '评估组件',
  plan: '计划组件',
  other: '其他组件'
} as const

export type ComponentCategory = keyof typeof ComponentCategoryMap

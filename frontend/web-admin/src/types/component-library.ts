/**
 * 组件库类型定义
 */

/** 组件类型 */
export type ComponentType = 'common' | 'specialized' | 'composite'

/** 组件状态 */
export type ComponentStatus = 'draft' | 'published' | 'archived'

/** 属性配置项 */
export interface PropsSchemaItem {
  name: string
  type: 'string' | 'number' | 'boolean' | 'select'
  label: string
  defaultValue?: any
  validation?: {
    min?: number
    max?: number
    required?: boolean
  }
  options?: string[]
}

/** 组件库配置 */
export interface ComponentLibrary {
  id: number
  componentCode: string
  componentName: string
  componentType: ComponentType
  componentPath: string
  diseaseCodes: string[]
  icon: string
  description: string
  sortOrder: number
  propsSchema: PropsSchemaItem[]
  defaultProps: Record<string, any>
  status: ComponentStatus
  version: string
  createdAt: string
  updatedAt: string
}

/** 创建组件请求 */
export interface CreateComponentRequest {
  componentCode: string
  componentName: string
  componentType: ComponentType
  componentPath?: string
  diseaseCodes?: string[]
  icon?: string
  description?: string
  sortOrder?: number
  propsSchema?: PropsSchemaItem[]
  defaultProps?: Record<string, any>
}

/** 更新组件请求 */
export interface UpdateComponentRequest {
  componentName?: string
  componentType?: ComponentType
  componentPath?: string
  diseaseCodes?: string[]
  icon?: string
  description?: string
  sortOrder?: number
  propsSchema?: PropsSchemaItem[]
  defaultProps?: Record<string, any>
  status?: ComponentStatus
}

/** 组件统计 */
export interface ComponentStats {
  total: number
  common: number
  specialized: number
  composite: number
  published: number
}

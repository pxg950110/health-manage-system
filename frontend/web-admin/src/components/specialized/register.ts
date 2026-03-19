/**
 * 组件配置接口
 */
export interface ComponentConfig {
  /** 组件唯一标识 */
  component_code: string
  /** 组件显示名称 */
  component_name: string
  /** Vue组件对象 */
  component: any
  /** 组件属性 */
  props?: Record<string, any>
  /** 适用疾病列表，为空表示适用于所有疾病 */
  diseases?: string[]
  /** 组件类型 */
  type: 'common' | 'specialized' | 'composite'
  /** 组件图标（可选） */
  icon?: string
  /** 组件描述（可选） */
  description?: string
  /** 排序权重，越小越靠前 */
  order?: number
  /** 是否启用 */
  enabled?: boolean
}

/**
 * 组件类型枚举
 */
export enum ComponentType {
  COMMON = 'common',
  SPECIALIZED = 'specialized',
  COMPOSITE = 'composite'
}

/**
 * 组件注册表
 * 使用Map存储，key为component_code
 */
const componentRegistry = new Map<string, ComponentConfig>()

/**
 * 疾病到组件的映射索引
 * 用于快速查询某个疾病相关的所有组件
 */
const diseaseToComponentsMap = new Map<string, ComponentConfig[]>()

/**
 * 注册组件
 * @param config 组件配置
 * @returns 是否注册成功
 */
export function registerComponent(config: ComponentConfig): boolean {
  try {
    // 验证必填字段
    if (!config.component_code || !config.component_name || !config.component) {
      console.error('[ComponentRegistry] 组件配置不完整:', config)
      return false
    }

    // 检查是否已注册
    if (componentRegistry.has(config.component_code)) {
      console.warn(`[ComponentRegistry] 组件 ${config.component_code} 已存在，将被覆盖`)
    }

    // 注册到主表
    componentRegistry.set(config.component_code, config)

    // 更新疾病索引
    updateDiseaseIndex(config)

    console.log(`[ComponentRegistry] 组件 ${config.component_code} (${config.component_name}) 注册成功`)
    return true
  } catch (error) {
    console.error('[ComponentRegistry] 注册组件失败:', error)
    return false
  }
}

/**
 * 批量注册组件
 * @param configs 组件配置数组
 * @returns 成功注册的数量
 */
export function registerComponents(configs: ComponentConfig[]): number {
  let successCount = 0
  configs.forEach(config => {
    if (registerComponent(config)) {
      successCount++
    }
  })
  return successCount
}

/**
 * 根据组件代码获取组件配置
 * @param code 组件代码
 * @returns 组件配置，不存在返回undefined
 */
export function getComponent(code: string): ComponentConfig | undefined {
  return componentRegistry.get(code)
}

/**
 * 获取所有已注册的组件
 * @param includeDisabled 是否包含禁用的组件，默认false
 * @returns 组件配置数组
 */
export function getAllComponents(includeDisabled: boolean = false): ComponentConfig[] {
  const components = Array.from(componentRegistry.values())
  if (includeDisabled) {
    return components
  }
  return components.filter(c => c.enabled !== false)
}

/**
 * 根据疾病代码获取相关组件
 * @param diseaseCode 疾病代码
 * @param includeDisabled 是否包含禁用的组件，默认false
 * @returns 组件配置数组
 */
export function getDiseaseComponents(diseaseCode: string, includeDisabled: boolean = false): ComponentConfig[] {
  // 获取通用组件（无diseases限制或diseases为空数组）
  let components = getAllComponents(includeDisabled).filter(c =>
    !c.diseases || c.diseases.length === 0
  )

  // 获取该疾病专有组件
  const specializedComponents = getAllComponents(includeDisabled).filter(c =>
    c.diseases && c.diseases.includes(diseaseCode)
  )

  // 合并并按order排序
  components = [...components, ...specializedComponents].sort((a, b) => {
    const orderA = a.order ?? 999
    const orderB = b.order ?? 999
    return orderA - orderB
  })

  return components
}

/**
 * 根据组件类型获取组件列表
 * @param type 组件类型
 * @param includeDisabled 是否包含禁用的组件，默认false
 * @returns 组件配置数组
 */
export function getComponentsByType(
  type: ComponentType,
  includeDisabled: boolean = false
): ComponentConfig[] {
  return getAllComponents(includeDisabled).filter(c => c.type === type)
}

/**
 * 卸载组件
 * @param code 组件代码
 * @returns 是否卸载成功
 */
export function unregisterComponent(code: string): boolean {
  const config = componentRegistry.get(code)
  if (!config) {
    console.warn(`[ComponentRegistry] 组件 ${code} 不存在，无法卸载`)
    return false
  }

  // 从主表中移除
  componentRegistry.delete(code)

  // 从疾病索引中移除
  diseaseToComponentsMap.forEach((components, diseaseCode) => {
    const index = components.findIndex(c => c.component_code === code)
    if (index !== -1) {
      components.splice(index, 1)
    }
  })

  console.log(`[ComponentRegistry] 组件 ${code} 卸载成功`)
  return true
}

/**
 * 清空所有注册的组件
 * 用于测试或重置
 */
export function clearAllComponents(): void {
  componentRegistry.clear()
  diseaseToComponentsMap.clear()
  console.log('[ComponentRegistry] 已清空所有组件')
}

/**
 * 更新疾病索引
 * @param config 组件配置
 */
function updateDiseaseIndex(config: ComponentConfig): void {
  // 如果组件有疾病限制，更新对应疾病的组件列表
  if (config.diseases && config.diseases.length > 0) {
    config.diseases.forEach(diseaseCode => {
      if (!diseaseToComponentsMap.has(diseaseCode)) {
        diseaseToComponentsMap.set(diseaseCode, [])
      }
      const components = diseaseToComponentsMap.get(diseaseCode)!
      // 避免重复添加
      if (!components.find(c => c.component_code === config.component_code)) {
        components.push(config)
      }
    })
  }
}

/**
 * 获取注册统计信息
 */
export function getRegistryStats(): {
  total: number
  common: number
  specialized: number
  composite: number
  enabled: number
  disabled: number
} {
  const components = Array.from(componentRegistry.values())
  return {
    total: components.length,
    common: components.filter(c => c.type === ComponentType.COMMON).length,
    specialized: components.filter(c => c.type === ComponentType.SPECIALIZED).length,
    composite: components.filter(c => c.type === ComponentType.COMPOSITE).length,
    enabled: components.filter(c => c.enabled !== false).length,
    disabled: components.filter(c => c.enabled === false).length
  }
}

// 导出单例访问器，便于在其他模块中使用
export default {
  registerComponent,
  registerComponents,
  getComponent,
  getAllComponents,
  getDiseaseComponents,
  getComponentsByType,
  unregisterComponent,
  clearAllComponents,
  getRegistryStats
}

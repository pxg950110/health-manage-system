/**
 * 高血压专病组件集成测试
 * @description 测试高血压专病4个组件的注册、加载、数据流转和API集成
 * @author 健康管理系统前端团队
 * @date 2026-03-20
 */

import { describe, it, expect, beforeEach, afterEach, vi } from 'vitest'
import { mount, VueWrapper } from '@vue/test-utils'
import { nextTick } from 'vue'

// 导入组件注册系统
import {
  registerComponent,
  registerComponents,
  getComponent,
  getAllComponents,
  getDiseaseComponents,
  unregisterComponent,
  clearAllComponents,
  getRegistryStats,
  ComponentType
} from '../register'

// 导入高血压组件配置
import {
  HypertensionComponents,
  HypertensionComponentGroup,
  ComponentDependencyGraph,
  ComponentLoadOrder,
  getComponentDependencies,
  canLoadComponent,
  getNextLoadableComponent,
  validateComponentConfig,
  validateAllComponents,
  BloodPressureMonitorConfig,
  BloodPressureChartConfig,
  CardiovascularRiskConfig,
  AntihypertensivePlanConfig
} from '../configs/hypertension-components.config'

// 导入组件
import BloodPressureMonitor from '../Specialized/Hypertension/BloodPressureMonitor.vue'
import BloodPressureChart from '../Specialized/Hypertension/BloodPressureChart.vue'
import CardiovascularRisk from '../Specialized/Hypertension/CardiovascularRisk.vue'
import AntihypertensivePlan from '../Specialized/Hypertension/AntihypertensivePlan.vue'

/**
 * 测试套件1: 组件配置验证
 */
describe('组件配置验证', () => {
  it('应该正确验证血压监测组件配置', () => {
    const result = validateComponentConfig(BloodPressureMonitorConfig)
    expect(result.valid).toBe(true)
    expect(result.errors).toHaveLength(0)
  })

  it('应该正确验证血压趋势图组件配置', () => {
    const result = validateComponentConfig(BloodPressureChartConfig)
    expect(result.valid).toBe(true)
    expect(result.errors).toHaveLength(0)
  })

  it('应该正确验证心血管风险评估组件配置', () => {
    const result = validateComponentConfig(CardiovascularRiskConfig)
    expect(result.valid).toBe(true)
    expect(result.errors).toHaveLength(0)
  })

  it('应该正确验证降压方案组件配置', () => {
    const result = validateComponentConfig(AntihypertensivePlanConfig)
    expect(result.valid).toBe(true)
    expect(result.errors).toHaveLength(0)
  })

  it('应该验证所有组件配置', () => {
    const results = validateAllComponents()
    expect(results).toHaveLength(4)
    results.forEach(result => {
      expect(result.valid).toBe(true)
      expect(result.errors).toHaveLength(0)
    })
  })

  it('应该检测到缺少必填字段的配置', () => {
    const invalidConfig = {
      component_code: '',
      component_name: '测试组件',
      component: {},
      type: ComponentType.SPECIALIZED,
      diseases: []
    }
    const result = validateComponentConfig(invalidConfig as any)
    expect(result.valid).toBe(false)
    expect(result.errors.length).toBeGreaterThan(0)
  })
})

/**
 * 测试套件2: 组件注册测试
 */
describe('组件注册测试', () => {
  beforeEach(() => {
    // 每个测试前清空注册表
    clearAllComponents()
  })

  afterEach(() => {
    // 每个测试后清空注册表
    clearAllComponents()
  })

  it('应该成功注册单个高血压组件', () => {
    const result = registerComponent(BloodPressureMonitorConfig)
    expect(result).toBe(true)

    const registered = getComponent('ht_bp_monitor_001')
    expect(registered).toBeDefined()
    expect(registered?.component_name).toBe('血压监测')
  })

  it('应该成功批量注册所有高血压组件', () => {
    const count = registerComponents(HypertensionComponents)
    expect(count).toBe(4)

    const allComponents = getAllComponents()
    expect(allComponents).toHaveLength(4)
  })

  it('应该正确设置组件类型为专病组件', () => {
    registerComponents(HypertensionComponents)
    
    HypertensionComponents.forEach(config => {
      const registered = getComponent(config.component_code)
      expect(registered?.type).toBe(ComponentType.SPECIALIZED)
    })
  })

  it('应该正确设置组件的疾病列表', () => {
    registerComponents(HypertensionComponents)
    
    const expectedDiseases = ['I10', 'I11', 'I12', 'I13', 'I15']
    HypertensionComponents.forEach(config => {
      const registered = getComponent(config.component_code)
      expect(registered?.diseases).toEqual(expect.arrayContaining(expectedDiseases))
    })
  })

  it('应该正确设置组件的排序权重', () => {
    registerComponents(HypertensionComponents)
    
    const monitor = getComponent('ht_bp_monitor_001')
    const chart = getComponent('ht_bp_chart_002')
    const risk = getComponent('ht_cv_risk_003')
    const plan = getComponent('ht_plan_004')

    expect(monitor?.order).toBe(100)
    expect(chart?.order).toBe(200)
    expect(risk?.order).toBe(300)
    expect(plan?.order).toBe(400)
  })

  it('应该能够卸载已注册的组件', () => {
    registerComponent(BloodPressureMonitorConfig)
    expect(getComponent('ht_bp_monitor_001')).toBeDefined()

    const result = unregisterComponent('ht_bp_monitor_001')
    expect(result).toBe(true)
    expect(getComponent('ht_bp_monitor_001')).toBeUndefined()
  })
})

/**
 * 测试套件3: 组件依赖关系测试
 */
describe('组件依赖关系测试', () => {
  it('应该正确获取组件依赖关系', () => {
    // 血压监测组件无依赖
    expect(getComponentDependencies('ht_bp_monitor_001')).toEqual([])
    
    // 血压趋势图依赖血压监测
    expect(getComponentDependencies('ht_bp_chart_002')).toEqual(['ht_bp_monitor_001'])
    
    // 心血管风险评估无强制依赖
    expect(getComponentDependencies('ht_cv_risk_003')).toEqual([])
    
    // 降压方案依赖血压监测
    expect(getComponentDependencies('ht_plan_004')).toEqual(['ht_bp_monitor_001'])
  })

  it('应该正确判断组件是否可以加载', () => {
    // 初始状态：只有血压监测组件可以加载
    expect(canLoadComponent('ht_bp_monitor_001', [])).toBe(true)
    expect(canLoadComponent('ht_bp_chart_002', [])).toBe(false)
    expect(canLoadComponent('ht_plan_004', [])).toBe(false)

    // 加载血压监测后：趋势图和方案可以加载
    const loaded = ['ht_bp_monitor_001']
    expect(canLoadComponent('ht_bp_chart_002', loaded)).toBe(true)
    expect(canLoadComponent('ht_cv_risk_003', loaded)).toBe(true)
    expect(canLoadComponent('ht_plan_004', loaded)).toBe(true)
  })

  it('应该按正确顺序获取下一个可加载组件', () => {
    // 第一步：应该返回血压监测组件
    let next = getNextLoadableComponent([])
    expect(next?.component_code).toBe('ht_bp_monitor_001')

    // 第二步：加载血压监测后，应该返回血压趋势图
    next = getNextLoadableComponent(['ht_bp_monitor_001'])
    expect(next?.component_code).toBe('ht_bp_chart_002')

    // 第三步：加载趋势图后，应该返回心血管风险评估
    next = getNextLoadableComponent(['ht_bp_monitor_001', 'ht_bp_chart_002'])
    expect(next?.component_code).toBe('ht_cv_risk_003')

    // 第四步：加载风险评估后，应该返回降压方案
    next = getNextLoadableComponent(['ht_bp_monitor_001', 'ht_bp_chart_002', 'ht_cv_risk_003'])
    expect(next?.component_code).toBe('ht_plan_004')

    // 全部加载完成后，应该返回null
    next = getNextLoadableComponent(ComponentLoadOrder)
    expect(next).toBeNull()
  })

  it('依赖图应该包含所有组件', () => {
    const graphKeys = Object.keys(ComponentDependencyGraph)
    expect(graphKeys).toHaveLength(4)
    expect(graphKeys).toContain('ht_bp_monitor_001')
    expect(graphKeys).toContain('ht_bp_chart_002')
    expect(graphKeys).toContain('ht_cv_risk_003')
    expect(graphKeys).toContain('ht_plan_004')
  })

  it('加载顺序应该包含所有组件且顺序正确', () => {
    expect(ComponentLoadOrder).toHaveLength(4)
    expect(ComponentLoadOrder[0]).toBe('ht_bp_monitor_001')
    expect(ComponentLoadOrder[1]).toBe('ht_bp_chart_002')
    expect(ComponentLoadOrder[2]).toBe('ht_cv_risk_003')
    expect(ComponentLoadOrder[3]).toBe('ht_plan_004')
  })
})

/**
 * 测试套件4: 组件查询测试
 */
describe('组件查询测试', () => {
  beforeEach(() => {
    clearAllComponents()
    registerComponents(HypertensionComponents)
  })

  afterEach(() => {
    clearAllComponents()
  })

  it('应该能够根据疾病代码查询组件', () => {
    const components = getDiseaseComponents('I10')
    expect(components.length).toBeGreaterThanOrEqual(4)
    
    // 验证所有高血压组件都被返回
    const codes = components.map(c => c.component_code)
    expect(codes).toContain('ht_bp_monitor_001')
    expect(codes).toContain('ht_bp_chart_002')
    expect(codes).toContain('ht_cv_risk_003')
    expect(codes).toContain('ht_plan_004')
  })

  it('查询结果应该按order排序', () => {
    const components = getDiseaseComponents('I10')
    const hypertensionComponents = components.filter(c => 
      c.component_code.startsWith('ht_')
    )
    
    for (let i = 0; i < hypertensionComponents.length - 1; i++) {
      expect(hypertensionComponents[i].order).toBeLessThanOrEqual(
        hypertensionComponents[i + 1].order
      )
    }
  })

  it('应该能够获取注册统计信息', () => {
    const stats = getRegistryStats()
    expect(stats.total).toBe(4)
    expect(stats.specialized).toBe(4)
    expect(stats.common).toBe(0)
    expect(stats.composite).toBe(0)
    expect(stats.enabled).toBe(4)
    expect(stats.disabled).toBe(0)
  })

  it('应该能够查询所有启用的组件', () => {
    const enabled = getAllComponents(false)
    expect(enabled).toHaveLength(4)
    
    const all = getAllComponents(true)
    expect(all).toHaveLength(4)
  })
})

/**
 * 测试套件5: 组件元数据测试
 */
describe('组件元数据测试', () => {
  it('所有组件应该有完整的元数据', () => {
    HypertensionComponents.forEach(config => {
      expect(config.metadata).toBeDefined()
      expect(config.metadata?.version).toBeDefined()
      expect(config.metadata?.author).toBeDefined()
      expect(config.metadata?.createdAt).toBeDefined()
      expect(config.metadata?.tags).toBeDefined()
      expect(config.metadata?.tags?.length).toBeGreaterThan(0)
      expect(config.metadata?.features).toBeDefined()
      expect(config.metadata?.features?.length).toBeGreaterThan(0)
    })
  })

  it('组件应该有正确的图标和描述', () => {
    HypertensionComponents.forEach(config => {
      expect(config.icon).toBeDefined()
      expect(config.description).toBeDefined()
      expect(config.description?.length).toBeGreaterThan(0)
    })
  })

  it('组件分组信息应该正确', () => {
    expect(HypertensionComponentGroup.name).toBe('高血压专病组件')
    expect(HypertensionComponentGroup.code).toBe('hypertension')
    expect(HypertensionComponentGroup.totalCount).toBe(4)
    expect(HypertensionComponentGroup.coreCount).toBe(4)
    expect(HypertensionComponentGroup.clinicalGuidelines.length).toBeGreaterThan(0)
  })

  it('组件应该定义了Props', () => {
    HypertensionComponents.forEach(config => {
      expect(config.props).toBeDefined()
      expect(config.props?.patientId).toBeDefined()
    })
  })
})

/**
 * 测试套件6: 组件加载和初始化测试
 */
describe('组件加载和初始化测试', () => {
  beforeEach(() => {
    clearAllComponents()
  })

  afterEach(() => {
    clearAllComponents()
  })

  it('应该能够按依赖顺序加载所有组件', () => {
    const loadedComponents: string[] = []
    
    // 按照加载顺序逐个加载
    ComponentLoadOrder.forEach(code => {
      // 检查是否可以加载
      expect(canLoadComponent(code, loadedComponents)).toBe(true)
      
      // 获取配置并注册
      const config = HypertensionComponents.find(c => c.component_code === code)
      expect(config).toBeDefined()
      
      const result = registerComponent(config!)
      expect(result).toBe(true)
      
      loadedComponents.push(code)
    })

    // 验证所有组件都已加载
    expect(loadedComponents).toHaveLength(4)
    const stats = getRegistryStats()
    expect(stats.total).toBe(4)
  })

  it('应该能够使用getNextLoadableComponent逐个加载', () => {
    const loadedComponents: string[] = []
    let next = getNextLoadableComponent(loadedComponents)
    
    while (next !== null) {
      const result = registerComponent(next)
      expect(result).toBe(true)
      loadedComponents.push(next.component_code)
      next = getNextLoadableComponent(loadedComponents)
    }

    expect(loadedComponents).toHaveLength(4)
    expect(loadedComponents).toEqual(ComponentLoadOrder)
  })
})

/**
 * 测试套件7: 数据流转测试
 */
describe('数据流转测试', () => {
  beforeEach(() => {
    clearAllComponents()
  })

  afterEach(() => {
    clearAllComponents()
  })

  it('血压监测组件应该输出正确的数据结构', () => {
    registerComponent(BloodPressureMonitorConfig)
    const config = getComponent('ht_bp_monitor_001')
    
    expect(config?.metadata?.dataOutput).toBeDefined()
    expect(config?.metadata?.dataOutput).toContain('bloodPressureRecords')
    expect(config?.metadata?.dataOutput).toContain('statistics')
  })

  it('血压趋势图组件应该依赖血压监测的数据', () => {
    registerComponent(BloodPressureChartConfig)
    const config = getComponent('ht_bp_chart_002')
    
    expect(config?.dependencies?.dataDependency).toContain('bloodPressureRecords')
  })

  it('降压方案组件应该依赖血压统计数据', () => {
    registerComponent(AntihypertensivePlanConfig)
    const config = getComponent('ht_plan_004')
    
    expect(config?.dependencies?.dataDependency).toContain('bloodPressureRecords')
    expect(config?.dependencies?.dataDependency).toContain('statistics')
  })

  it('组件数据输出和依赖应该匹配', () => {
    registerComponents(HypertensionComponents)
    
    // 获取血压监测的数据输出
    const monitorConfig = getComponent('ht_bp_monitor_001')
    const monitorOutputs = monitorConfig?.metadata?.dataOutput || []
    
    // 检查依赖这些数据的组件
    const chartConfig = getComponent('ht_bp_chart_002')
    const planConfig = getComponent('ht_plan_004')
    
    // 验证依赖的数据都在输出中
    chartConfig?.dependencies?.dataDependency?.forEach(dep => {
      expect(monitorOutputs).toContain(dep)
    })
    
    planConfig?.dependencies?.dataDependency?.forEach(dep => {
      expect(monitorOutputs).toContain(dep)
    })
  })
})

/**
 * 测试套件8: API集成测试
 */
describe('API集成测试', () => {
  beforeEach(() => {
    clearAllComponents()
  })

  afterEach(() => {
    clearAllComponents()
  })

  it('组件应该正确声明API依赖', () => {
    HypertensionComponents.forEach(config => {
      expect(config.metadata?.apiDependencies).toBeDefined()
      // 当前版本没有外部API依赖，使用localStorage
      expect(config.metadata?.apiDependencies).toEqual([])
    })
  })

  it('心血管风险评估组件应该有临床指南引用', () => {
    const config = CardiovascularRiskConfig
    expect(config.metadata?.clinicalGuidelines).toBeDefined()
    expect(config.metadata?.clinicalGuidelines?.length).toBeGreaterThan(0)
  })

  it('降压方案组件应该定义支持的药物', () => {
    const config = AntihypertensivePlanConfig
    expect(config.metadata?.supportedDrugs).toBeDefined()
    expect(config.metadata?.supportedDrugs?.CCB).toBeDefined()
    expect(config.metadata?.supportedDrugs?.ACEI).toBeDefined()
    expect(config.metadata?.supportedDrugs?.ARB).toBeDefined()
  })

  it('组件应该支持患者ID参数', () => {
    HypertensionComponents.forEach(config => {
      expect(config.props?.patientId).toBeDefined()
      expect(config.props?.patientId?.type).toBe(Number)
    })
  })
})

/**
 * 测试套件9: 组件组配置测试
 */
describe('组件组配置测试', () => {
  it('组件组应该包含所有4个组件', () => {
    expect(HypertensionComponentGroup.components).toHaveLength(4)
    expect(HypertensionComponentGroup.totalCount).toBe(4)
    expect(HypertensionComponentGroup.coreCount).toBe(4)
  })

  it('组件组应该有正确的名称和代码', () => {
    expect(HypertensionComponentGroup.name).toBe('高血压专病组件')
    expect(HypertensionComponentGroup.code).toBe('hypertension')
  })

  it('组件组应该引用临床指南', () => {
    expect(HypertensionComponentGroup.clinicalGuidelines).toBeDefined()
    expect(HypertensionComponentGroup.clinicalGuidelines.length).toBeGreaterThan(0)
    
    const guidelines = HypertensionComponentGroup.clinicalGuidelines
    expect(guidelines.some(g => g.includes('高血压'))).toBe(true)
  })

  it('组件组应该有版本号', () => {
    expect(HypertensionComponentGroup.version).toBeDefined()
    expect(HypertensionComponentGroup.version).toMatch(/^\d+\.\d+\.\d+$/)
  })
})

/**
 * 测试套件10: 错误处理和边界测试
 */
describe('错误处理和边界测试', () => {
  beforeEach(() => {
    clearAllComponents()
  })

  afterEach(() => {
    clearAllComponents()
  })

  it('应该拒绝注册配置不完整的组件', () => {
    const incompleteConfig = {
      component_code: 'test',
      component_name: '测试'
      // 缺少 component 和 type
    }
    
    const result = registerComponent(incompleteConfig as any)
    expect(result).toBe(false)
  })

  it('应该能够处理重复注册', () => {
    registerComponent(BloodPressureMonitorConfig)
    const result = registerComponent(BloodPressureMonitorConfig)
    
    // 重复注册应该成功（覆盖）
    expect(result).toBe(true)
    
    const stats = getRegistryStats()
    expect(stats.total).toBe(1)
  })

  it('应该能够处理不存在的组件查询', () => {
    const component = getComponent('non_existent_component')
    expect(component).toBeUndefined()
  })

  it('应该能够处理不存在的依赖查询', () => {
    const deps = getComponentDependencies('non_existent_component')
    expect(deps).toEqual([])
  })

  it('应该能够卸载不存在的组件（返回false）', () => {
    const result = unregisterComponent('non_existent_component')
    expect(result).toBe(false)
  })

  it('查询不存在的疾病代码应该返回空数组', () => {
    registerComponents(HypertensionComponents)
    const components = getDiseaseComponents('NON_EXISTENT_DISEASE')
    // 应该只返回通用组件（diseases为空的组件），但高血压组件都有疾病限制
    const hypertensionComponents = components.filter(c => c.component_code.startsWith('ht_'))
    expect(hypertensionComponents).toHaveLength(0)
  })
})

/**
 * 测试套件11: 性能测试
 */
describe('性能测试', () => {
  beforeEach(() => {
    clearAllComponents()
  })

  afterEach(() => {
    clearAllComponents()
  })

  it('批量注册4个组件应该在合理时间内完成', () => {
    const startTime = performance.now()
    registerComponents(HypertensionComponents)
    const endTime = performance.now()
    
    // 注册4个组件应该在100ms内完成
    expect(endTime - startTime).toBeLessThan(100)
  })

  it('查询组件应该在合理时间内完成', () => {
    registerComponents(HypertensionComponents)
    
    const startTime = performance.now()
    for (let i = 0; i < 1000; i++) {
      getComponent('ht_bp_monitor_001')
    }
    const endTime = performance.now()
    
    // 1000次查询应该在50ms内完成
    expect(endTime - startTime).toBeLessThan(50)
  })

  it('依赖检查应该在合理时间内完成', () => {
    const loadedComponents = ['ht_bp_monitor_001']
    
    const startTime = performance.now()
    for (let i = 0; i < 1000; i++) {
      canLoadComponent('ht_bp_chart_002', loadedComponents)
    }
    const endTime = performance.now()
    
    // 1000次依赖检查应该在50ms内完成
    expect(endTime - startTime).toBeLessThan(50)
  })
})

/**
 * 测试套件12: 组件完整性测试
 */
describe('组件完整性测试', () => {
  it('所有组件代码应该是唯一的', () => {
    const codes = HypertensionComponents.map(c => c.component_code)
    const uniqueCodes = new Set(codes)
    expect(uniqueCodes.size).toBe(codes.length)
  })

  it('所有组件应该属于高血压组', () => {
    HypertensionComponents.forEach(config => {
      expect(config.group).toBe('hypertension')
    })
  })

  it('所有组件应该标记为核心组件', () => {
    HypertensionComponents.forEach(config => {
      expect(config.isCore).toBe(true)
    })
  })

  it('所有组件应该启用', () => {
    HypertensionComponents.forEach(config => {
      expect(config.enabled).toBe(true)
    })
  })

  it('所有组件应该有有效的ICD-10疾病代码', () => {
    const validICD10 = ['I10', 'I11', 'I12', 'I13', 'I15']
    
    HypertensionComponents.forEach(config => {
      config.diseases?.forEach(disease => {
        expect(validICD10).toContain(disease)
      })
    })
  })
})

/**
 * 测试套件13: 集成测试总结
 */
describe('集成测试总结', () => {
  beforeEach(() => {
    clearAllComponents()
  })

  afterEach(() => {
    clearAllComponents()
  })

  it('完整集成测试：注册 -> 查询 -> 验证', () => {
    // 1. 注册所有组件
    const count = registerComponents(HypertensionComponents)
    expect(count).toBe(4)

    // 2. 验证注册统计
    const stats = getRegistryStats()
    expect(stats.total).toBe(4)
    expect(stats.specialized).toBe(4)
    expect(stats.enabled).toBe(4)

    // 3. 按疾病查询
    const diseaseComponents = getDiseaseComponents('I10')
    const hypertensionComponents = diseaseComponents.filter(c => 
      c.component_code.startsWith('ht_')
    )
    expect(hypertensionComponents).toHaveLength(4)

    // 4. 验证依赖关系
    expect(canLoadComponent('ht_bp_chart_002', ['ht_bp_monitor_001'])).toBe(true)
    expect(canLoadComponent('ht_plan_004', ['ht_bp_monitor_001'])).toBe(true)

    // 5. 验证元数据完整性
    hypertensionComponents.forEach(config => {
      expect(config.metadata).toBeDefined()
      expect(config.metadata?.version).toBeDefined()
      expect(config.metadata?.features?.length).toBeGreaterThan(0)
    })

    // 6. 清理
    clearAllComponents()
    expect(getRegistryStats().total).toBe(0)
  })
})

/**
 * 导出测试运行器
 */
export function runHypertensionIntegrationTests() {
  console.log('========== 高血压专病组件集成测试 ==========')
  console.log('测试时间:', new Date().toLocaleString())
  console.log('组件数量:', HypertensionComponents.length)
  console.log('测试套件数: 13')
  console.log('==========================================')
  
  // Vitest会自动运行所有测试
  // 这里只是提供手动运行的入口
}

export default {
  runHypertensionIntegrationTests
}

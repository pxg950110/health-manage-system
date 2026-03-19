/**
 * 组件注册系统测试示例
 *
 * 这个文件演示了如何测试组件注册系统的各个功能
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
  getRegistryStats,
  ComponentType,
  type ComponentConfig
} from './register'

/**
 * 测试组件定义（模拟Vue组件）
 */
const MockComponent = {
  name: 'MockComponent',
  template: '<div>Mock Component</div>'
}

const DiabetesComponent = {
  name: 'DiabetesComponent',
  template: '<div>Diabetes Component</div>'
}

/**
 * 测试1: 注册单个组件
 */
function testRegisterSingle() {
  console.log('\n=== 测试1: 注册单个组件 ===')

  const config: ComponentConfig = {
    component_code: 'test-component',
    component_name: '测试组件',
    component: MockComponent,
    diseases: [],
    type: ComponentType.COMMON,
    description: '这是一个测试组件',
    order: 1,
    enabled: true
  }

  const result = registerComponent(config)
  console.log('注册结果:', result ? '成功' : '失败')

  // 验证注册
  const retrieved = getComponent('test-component')
  console.log('查询结果:', retrieved?.component_name === '测试组件' ? '正确' : '错误')

  // 清理
  unregisterComponent('test-component')
}

/**
 * 测试2: 批量注册组件
 */
function testRegisterBatch() {
  console.log('\n=== 测试2: 批量注册组件 ===')

  const configs: ComponentConfig[] = [
    {
      component_code: 'component-1',
      component_name: '组件1',
      component: MockComponent,
      diseases: [],
      type: ComponentType.COMMON
    },
    {
      component_code: 'component-2',
      component_name: '组件2',
      component: MockComponent,
      diseases: ['DIABETES'],
      type: ComponentType.SPECIALIZED
    },
    {
      component_code: 'component-3',
      component_name: '组件3',
      component: MockComponent,
      diseases: [],
      type: ComponentType.COMPOSITE
    }
  ]

  const count = registerComponents(configs)
  console.log(`成功注册 ${count} 个组件`)

  // 验证
  const all = getAllComponents()
  console.log('已注册组件数:', all.length)

  // 清理
  configs.forEach(c => unregisterComponent(c.component_code))
}

/**
 * 测试3: 按疾病查询组件
 */
function testGetDiseaseComponents() {
  console.log('\n=== 测试3: 按疾病查询组件 ===')

  // 注册测试组件
  const configs: ComponentConfig[] = [
    {
      component_code: 'common-1',
      component_name: '通用组件1',
      component: MockComponent,
      diseases: [], // 通用组件
      type: ComponentType.COMMON,
      order: 1
    },
    {
      component_code: 'common-2',
      component_name: '通用组件2',
      component: MockComponent,
      diseases: [], // 通用组件
      type: ComponentType.COMMON,
      order: 2
    },
    {
      component_code: 'diabetes-1',
      component_name: '糖尿病组件1',
      component: DiabetesComponent,
      diseases: ['DIABETES'], // 糖尿病专有
      type: ComponentType.SPECIALIZED,
      order: 1
    },
    {
      component_code: 'hypertension-1',
      component_name: '高血压组件1',
      component: MockComponent,
      diseases: ['HYPERTENSION'], // 高血压专有
      type: ComponentType.SPECIALIZED,
      order: 1
    }
  ]

  registerComponents(configs)

  // 查询糖尿病相关组件
  const diabetesComponents = getDiseaseComponents('DIABETES')
  console.log('糖尿病相关组件数:', diabetesComponents.length)
  console.log('组件列表:')
  diabetesComponents.forEach(c => {
    console.log(`  - ${c.component_name} (${c.type})`)
  })

  // 预期: 通用组件2个 + 糖尿病组件1个 = 3个
  console.log('预期: 3个组件, 实际:', diabetesComponents.length)

  // 清理
  configs.forEach(c => unregisterComponent(c.component_code))
}

/**
 * 测试4: 按类型查询组件
 */
function testGetComponentsByType() {
  console.log('\n=== 测试4: 按类型查询组件 ===')

  const configs: ComponentConfig[] = [
    {
      component_code: 'c1',
      component_name: '通用组件',
      component: MockComponent,
      diseases: [],
      type: ComponentType.COMMON
    },
    {
      component_code: 's1',
      component_name: '专病组件',
      component: DiabetesComponent,
      diseases: ['DIABETES'],
      type: ComponentType.SPECIALIZED
    },
    {
      component_code: 'comp1',
      component_name: '组合组件',
      component: MockComponent,
      diseases: [],
      type: ComponentType.COMPOSITE
    }
  ]

  registerComponents(configs)

  // 查询各类型组件
  const common = getComponentsByType(ComponentType.COMMON)
  const specialized = getComponentsByType(ComponentType.SPECIALIZED)
  const composite = getComponentsByType(ComponentType.COMPOSITE)

  console.log('通用组件数:', common.length)
  console.log('专病组件数:', specialized.length)
  console.log('组合组件数:', composite.length)

  // 清理
  configs.forEach(c => unregisterComponent(c.component_code))
}

/**
 * 测试5: 组件启用/禁用
 */
function testComponentEnableDisable() {
  console.log('\n=== 测试5: 组件启用/禁用 ===')

  const config: ComponentConfig = {
    component_code: 'test-enabled',
    component_name: '测试启用组件',
    component: MockComponent,
    diseases: [],
    type: ComponentType.COMMON,
    enabled: false // 禁用
  }

  registerComponent(config)

  // 查询所有组件（不包含禁用）
  const enabledOnly = getAllComponents(false)
  console.log('启用的组件数:', enabledOnly.length)

  // 查询所有组件（包含禁用）
  const all = getAllComponents(true)
  console.log('所有组件数:', all.length)

  // 清理
  unregisterComponent('test-enabled')
}

/**
 * 测试6: 组件排序
 */
function testComponentOrder() {
  console.log('\n=== 测试6: 组件排序 ===')

  const configs: ComponentConfig[] = [
    {
      component_code: 'comp-a',
      component_name: '组件A',
      component: MockComponent,
      diseases: [],
      type: ComponentType.COMMON,
      order: 3
    },
    {
      component_code: 'comp-b',
      component_name: '组件B',
      component: MockComponent,
      diseases: [],
      type: ComponentType.COMMON,
      order: 1
    },
    {
      component_code: 'comp-c',
      component_name: '组件C',
      component: MockComponent,
      diseases: [],
      type: ComponentType.COMMON,
      order: 2
    }
  ]

  registerComponents(configs)

  const components = getDiseaseComponents('TEST')
  console.log('排序后的组件:')
  components.forEach((c, index) => {
    console.log(`  ${index + 1}. ${c.component_name} (order: ${c.order})`)
  })

  // 验证顺序
  const isCorrect = components[0].component_code === 'comp-b' &&
                    components[1].component_code === 'comp-c' &&
                    components[2].component_code === 'comp-a'
  console.log('顺序正确:', isCorrect)

  // 清理
  configs.forEach(c => unregisterComponent(c.component_code))
}

/**
 * 测试7: 统计信息
 */
function testRegistryStats() {
  console.log('\n=== 测试7: 统计信息 ===')

  clearAllComponents()

  const configs: ComponentConfig[] = [
    {
      component_code: 'c1',
      component_name: '通用1',
      component: MockComponent,
      diseases: [],
      type: ComponentType.COMMON
    },
    {
      component_code: 'c2',
      component_name: '通用2',
      component: MockComponent,
      diseases: [],
      type: ComponentType.COMMON
    },
    {
      component_code: 's1',
      component_name: '专病1',
      component: DiabetesComponent,
      diseases: ['DIABETES'],
      type: ComponentType.SPECIALIZED
    },
    {
      component_code: 'comp1',
      component_name: '组合1',
      component: MockComponent,
      diseases: [],
      type: ComponentType.COMPOSITE
    },
    {
      component_code: 'comp2',
      component_name: '组合2（禁用）',
      component: MockComponent,
      diseases: [],
      type: ComponentType.COMPOSITE,
      enabled: false
    }
  ]

  registerComponents(configs)

  const stats = getRegistryStats()
  console.log('统计信息:')
  console.log(`  总数: ${stats.total}`)
  console.log(`  通用: ${stats.common}`)
  console.log(`  专病: ${stats.specialized}`)
  console.log(`  组合: ${stats.composite}`)
  console.log(`  启用: ${stats.enabled}`)
  console.log(`  禁用: ${stats.disabled}`)

  // 验证
  console.log('验证通过:',
    stats.total === 5 &&
    stats.common === 2 &&
    stats.specialized === 1 &&
    stats.composite === 2 &&
    stats.enabled === 4 &&
    stats.disabled === 1
  )

  // 清理
  clearAllComponents()
}

/**
 * 测试8: 覆盖注册
 */
function testOverrideRegister() {
  console.log('\n=== 测试8: 覆盖注册 ===')

  const config1: ComponentConfig = {
    component_code: 'override-test',
    component_name: '原始组件',
    component: MockComponent,
    diseases: [],
    type: ComponentType.COMMON
  }

  const config2: ComponentConfig = {
    component_code: 'override-test',
    component_name: '覆盖组件',
    component: DiabetesComponent,
    diseases: [],
    type: ComponentType.COMMON
  }

  registerComponent(config1)
  console.log('第一次注册后:', getComponent('override-test')?.component_name)

  registerComponent(config2) // 覆盖
  console.log('第二次注册后:', getComponent('override-test')?.component_name)

  // 清理
  unregisterComponent('override-test')
}

/**
 * 运行所有测试
 */
export function runAllTests() {
  console.log('========== 开始组件注册系统测试 ==========')
  console.log('测试时间:', new Date().toLocaleString())

  try {
    testRegisterSingle()
    testRegisterBatch()
    testGetDiseaseComponents()
    testGetComponentsByType()
    testComponentEnableDisable()
    testComponentOrder()
    testRegistryStats()
    testOverrideRegister()

    console.log('\n========== 所有测试完成 ==========')
  } catch (error) {
    console.error('测试过程中出错:', error)
  }

  // 最终清理
  clearAllComponents()
}

// 如果直接运行此文件，执行所有测试
if (typeof window === 'undefined' && require.main === module) {
  runAllTests()
}

// 导出测试函数供其他模块使用
export default {
  runAllTests,
  testRegisterSingle,
  testRegisterBatch,
  testGetDiseaseComponents,
  testGetComponentsByType,
  testComponentEnableDisable,
  testComponentOrder,
  testRegistryStats,
  testOverrideRegister
}

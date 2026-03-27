/**
 * 专病配置管理 - Pinia 状态管理
 */

import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type {
  ChronicDiseaseConfig,
  ChronicDiseaseConfigRequest,
  ComponentLibrary,
  ComponentLibraryRequest,
  ComponentInstance
} from '@/types/chronic-disease'
import {
  getChronicDiseaseList,
  getChronicDiseaseDetail,
  createChronicDisease,
  updateChronicDisease,
  deleteChronicDisease,
  toggleChronicDiseaseStatus,
  getComponentLibraryList,
  getAllComponentLibraries,
  getComponentLibraryDetail,
  createComponentLibrary,
  updateComponentLibrary,
  deleteComponentLibrary
} from '@/api/chronic-disease-config'

export const useChronicDiseaseStore = defineStore('chronic-disease', () => {
  // ==================== 专病配置相关状态 ====================

  const chronicDiseases = ref<ChronicDiseaseConfig[]>([])
  const currentDisease = ref<ChronicDiseaseConfig | null>(null)
  const loading = ref(false)
  const total = ref(0)

  // ==================== 组件库相关状态 ====================

  const componentLibraries = ref<ComponentLibrary[]>([])
  const currentComponent = ref<ComponentLibrary | null>(null)
  const componentLoading = ref(false)

  // ==================== 计算属性 ====================

  const publishedDiseases = computed(() =>
    chronicDiseases.value.filter(d => d.status === 'published')
  )

  const archivedDiseases = computed(() =>
    chronicDiseases.value.filter(d => d.status === 'archived')
  )

  const componentsByCategory = computed(() => {
    const map: Record<string, ComponentLibrary[]> = {
      monitor: [],
      assessment: [],
      plan: [],
      other: []
    }
    componentLibraries.value.forEach(comp => {
      if (map[comp.category]) {
        map[comp.category].push(comp)
      }
    })
    return map
  })

  // ==================== 专病配置相关Actions ====================

  /**
   * 加载专病配置列表
   */
  async function fetchChronicDiseases(params?: { page?: number; pageSize?: number; keyword?: string }) {
    loading.value = true
    try {
      const response = await getChronicDiseaseList(params)
      chronicDiseases.value = response.list || response.records || []
      total.value = response.total
    } catch (error) {
      console.error('Failed to fetch chronic diseases:', error)
      chronicDiseases.value = []
      total.value = 0
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 加载单个专病配置详情
   */
  async function fetchChronicDisease(id: string) {
    loading.value = true
    try {
      currentDisease.value = await getChronicDiseaseDetail(id)
    } catch (error) {
      console.error('Failed to fetch chronic disease:', error)
      currentDisease.value = null
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 创建专病配置
   */
  async function createDisease(data: ChronicDiseaseConfigRequest) {
    loading.value = true
    try {
      const newDisease = await createChronicDisease(data)
      chronicDiseases.value.push(newDisease)
      return newDisease
    } catch (error) {
      console.error('Failed to create chronic disease:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 更新专病配置
   */
  async function updateDisease(id: string, data: ChronicDiseaseConfigRequest) {
    loading.value = true
    try {
      const updated = await updateChronicDisease(id, data)
      const index = chronicDiseases.value.findIndex(d => d.id === id)
      if (index !== -1) {
        chronicDiseases.value[index] = updated
      }
      return updated
    } catch (error) {
      console.error('Failed to update chronic disease:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 删除专病配置
   */
  async function deleteDisease(id: string) {
    loading.value = true
    try {
      await deleteChronicDisease(id)
      chronicDiseases.value = chronicDiseases.value.filter(d => d.id !== id)
    } catch (error) {
      console.error('Failed to delete chronic disease:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 切换专病状态
   */
  async function toggleStatus(id: string) {
    loading.value = true
    try {
      const updated = await toggleChronicDiseaseStatus(id)
      const index = chronicDiseases.value.findIndex(d => d.id === id)
      if (index !== -1) {
        chronicDiseases.value[index] = updated
      }
      return updated
    } catch (error) {
      console.error('Failed to toggle disease status:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 清空当前专病
   */
  function clearCurrentDisease() {
    currentDisease.value = null
  }

  // ==================== 组件库相关Actions ====================

  /**
   * 加载组件库列表
   */
  async function fetchComponentLibraries() {
    componentLoading.value = true
    try {
      componentLibraries.value = await getAllComponentLibraries()
    } catch (error) {
      console.error('Failed to fetch component libraries:', error)
      componentLibraries.value = []
      throw error
    } finally {
      componentLoading.value = false
    }
  }

  /**
   * 加载单个组件详情
   */
  async function fetchComponentLibrary(id: string) {
    componentLoading.value = true
    try {
      currentComponent.value = await getComponentLibraryDetail(id)
    } catch (error) {
      console.error('Failed to fetch component library:', error)
      currentComponent.value = null
      throw error
    } finally {
      componentLoading.value = false
    }
  }

  /**
   * 创建组件
   */
  async function createComponent(data: ComponentLibraryRequest) {
    componentLoading.value = true
    try {
      const newComponent = await createComponentLibrary(data)
      componentLibraries.value.push(newComponent)
      return newComponent
    } catch (error) {
      console.error('Failed to create component:', error)
      throw error
    } finally {
      componentLoading.value = false
    }
  }

  /**
   * 更新组件
   */
  async function updateComponent(id: string, data: ComponentLibraryRequest) {
    componentLoading.value = true
    try {
      const updated = await updateComponentLibrary(id, data)
      const index = componentLibraries.value.findIndex(c => c.id === id)
      if (index !== -1) {
        componentLibraries.value[index] = updated
      }
      return updated
    } catch (error) {
      console.error('Failed to update component:', error)
      throw error
    } finally {
      componentLoading.value = false
    }
  }

  /**
   * 删除组件
   */
  async function deleteComponent(id: string) {
    componentLoading.value = true
    try {
      await deleteComponentLibrary(id)
      componentLibraries.value = componentLibraries.value.filter(c => c.id !== id)
    } catch (error) {
      console.error('Failed to delete component:', error)
      throw error
    } finally {
      componentLoading.value = false
    }
  }

  /**
   * 根据ID获取组件
   */
  function getComponentById(id: string) {
    return componentLibraries.value.find(c => c.id === id)
  }

  /**
   * 清空当前组件
   */
  function clearCurrentComponent() {
    currentComponent.value = null
  }

  // ==================== 辅助方法 ====================

  /**
   * 生成组件实例ID
   */
  function generateComponentInstanceId() {
    return `inst-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`
  }

  /**
   * 创建组件实例
   */
  function createComponentInstance(componentId: string, name: string): ComponentInstance {
    const component = getComponentById(componentId)
    if (!component) {
      throw new Error('Component not found')
    }

    // 从propsSchema生成默认props
    const defaultProps: Record<string, any> = {}
    component.propsSchema.forEach(schema => {
      if (schema.default !== undefined) {
        defaultProps[schema.name] = schema.default
      }
    })

    return {
      id: generateComponentInstanceId(),
      componentId,
      name,
      props: defaultProps,
      order: 0,
      visible: true
    }
  }

  return {
    // State
    chronicDiseases,
    currentDisease,
    loading,
    total,
    componentLibraries,
    currentComponent,
    componentLoading,

    // Computed
    publishedDiseases,
    archivedDiseases,
    componentsByCategory,

    // Actions - 专病配置
    fetchChronicDiseases,
    fetchChronicDisease,
    createDisease,
    updateDisease,
    deleteDisease,
    toggleStatus,
    clearCurrentDisease,

    // Actions - 组件库
    fetchComponentLibraries,
    fetchComponentLibrary,
    createComponent,
    updateComponent,
    deleteComponent,
    getComponentById,
    clearCurrentComponent,

    // Helpers
    generateComponentInstanceId,
    createComponentInstance
  }
})

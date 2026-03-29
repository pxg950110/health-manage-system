import { ref, type Ref } from 'vue'
import {
  specialDiseaseApi,
  specialDiseaseTypeApi,
  type SpecialDiseaseStatistics,
  type SpecialDiseaseType,
} from '@/api/special-disease'
import {
  getDiseaseConfig,
  getDiseaseColor,
  getDiseaseEmoji,
  type DiseaseConfig,
} from './diseaseConfigs'

export function useSpecialDisease() {
  // ---- reactive state ----
  const loading: Ref<boolean> = ref(false)
  const statistics: Ref<SpecialDiseaseStatistics | null> = ref(null)
  const diseaseTypes: Ref<SpecialDiseaseType[]> = ref([])

  // ---- data loaders ----

  async function loadStatistics(): Promise<void> {
    try {
      loading.value = true
      const res = await specialDiseaseApi.getStatistics()
      statistics.value = res.data ?? res as unknown as SpecialDiseaseStatistics
    } catch (error) {
      console.error('[useSpecialDisease] loadStatistics failed:', error)
    } finally {
      loading.value = false
    }
  }

  async function loadDiseaseTypes(): Promise<void> {
    try {
      loading.value = true
      const res = await specialDiseaseTypeApi.getTypes({ status: 'active' })
      diseaseTypes.value = (res.data ?? res) as unknown as SpecialDiseaseType[]
    } catch (error) {
      console.error('[useSpecialDisease] loadDiseaseTypes failed:', error)
    } finally {
      loading.value = false
    }
  }

  // ---- helpers ----

  function getRiskLevel(level: string): { label: string; color: string; type: string } {
    const map: Record<string, { label: string; color: string; type: string }> = {
      low: { label: '低风险', color: '#67C23A', type: 'success' },
      medium: { label: '中风险', color: '#E6A23C', type: 'warning' },
      high: { label: '高风险', color: '#F56C6C', type: 'danger' },
      very_high: { label: '极高风险', color: '#C0392B', type: 'danger' },
    }
    return map[level] ?? { label: '未知', color: '#909399', type: 'info' }
  }

  function getSeverityInfo(severity: string): { label: string; type: string } {
    const map: Record<string, { label: string; type: string }> = {
      mild: { label: '轻度', type: 'success' },
      moderate: { label: '中度', type: 'warning' },
      severe: { label: '重度', type: 'danger' },
    }
    return map[severity] ?? { label: '未知', type: 'info' }
  }

  function isOverdue(date: string): boolean {
    if (!date) return false
    return new Date(date).getTime() < Date.now()
  }

  return {
    loading,
    statistics,
    diseaseTypes,
    loadStatistics,
    loadDiseaseTypes,
    getRiskLevel,
    getSeverityInfo,
    isOverdue,
  }
}

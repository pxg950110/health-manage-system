/**
 * 专病患者数据 - Pinia 状态管理
 * 用于管理从CDR派生的患者专病记录
 */

import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type {
  PatientDiseaseRecordV2,
  IndicatorValue,
  PatientHistory,
  IndicatorTrendData,
  RiskLevel,
  TrendDirection
} from '@/api/chronic-disease/types'

export const useChronicDiseasePatientStore = defineStore('chronic-disease-patient', () => {
  // ==================== 状态 ====================

  /** 患者列表 */
  const patients = ref<PatientDiseaseRecordV2[]>([])

  /** 当前选中的患者 */
  const currentPatient = ref<PatientDiseaseRecordV2 | null>(null)

  /** 患者历史数据 */
  const patientHistory = ref<PatientHistory | null>(null)

  /** 指标趋势数据 */
  const indicatorTrends = ref<Record<string, IndicatorTrendData>>({})

  /** 加载状态 */
  const loading = ref(false)
  const historyLoading = ref(false)
  const trendsLoading = ref(false)

  /** 总数 */
  const total = ref(0)

  /** 当前筛选条件 */
  const currentFilters = ref<{
    diseaseId?: string
    riskLevel?: RiskLevel
    keyword?: string
  }>({})

  // ==================== 计算属性 ====================

  /** 按风险等级分组 */
  const patientsByRiskLevel = computed(() => {
    const result: Record<RiskLevel, PatientDiseaseRecordV2[]> = {
      low: [],
      medium: [],
      high: []
    }
    patients.value.forEach(patient => {
      result[patient.riskLevel].push(patient)
    })
    return result
  })

  /** 高风险患者 */
  const highRiskPatients = computed(() =>
    patients.value.filter(p => p.riskLevel === 'high')
  )

  /** 当前患者指标列表 */
  const currentPatientIndicators = computed(() => {
    if (!currentPatient.value) return []
    return Object.entries(currentPatient.value.currentIndicators).map(
      ([code, value]) => ({
        code,
        ...value
      })
    )
  })

  /** 异常指标 */
  const abnormalIndicators = computed(() =>
    currentPatientIndicators.value.filter(
      i => i.status === 'warning' || i.status === 'critical'
    )
  )

  // ==================== Actions ====================

  /**
   * 获取患者列表
   */
  async function fetchPatients(params: {
    diseaseId: string
    page?: number
    pageSize?: number
    riskLevel?: RiskLevel
    keyword?: string
  }) {
    loading.value = true
    currentFilters.value = {
      diseaseId: params.diseaseId,
      riskLevel: params.riskLevel,
      keyword: params.keyword
    }

    try {
      // TODO: 对接真实API
      // const response = await chronicDiseasePatientApi.list(params)
      // patients.value = response.data.list
      // total.value = response.data.total

      // 临时Mock数据
      await new Promise(resolve => setTimeout(resolve, 300))
      const mockPatients = generateMockPatients(params.diseaseId, params.page || 1, params.pageSize || 20)
      patients.value = mockPatients.list
      total.value = mockPatients.total
    } catch (error) {
      console.error('Failed to fetch patients:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 获取患者详情
   */
  async function fetchPatientDetail(empi: string, diseaseId: string) {
    loading.value = true
    try {
      // TODO: 对接真实API
      // const response = await chronicDiseasePatientApi.get(empi, diseaseId)
      // currentPatient.value = response.data

      // 临时Mock
      await new Promise(resolve => setTimeout(resolve, 200))
      currentPatient.value = generateMockPatientDetail(empi, diseaseId)
    } catch (error) {
      console.error('Failed to fetch patient detail:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 获取患者历史数据
   */
  async function fetchPatientHistory(empi: string, diseaseId: string) {
    historyLoading.value = true
    try {
      // TODO: 对接真实API
      // const response = await chronicDiseasePatientApi.getHistory(empi, { diseaseId })
      // patientHistory.value = response.data

      // 临时Mock
      await new Promise(resolve => setTimeout(resolve, 300))
      patientHistory.value = generateMockPatientHistory()
    } catch (error) {
      console.error('Failed to fetch patient history:', error)
      throw error
    } finally {
      historyLoading.value = false
    }
  }

  /**
   * 获取指标趋势
   */
  async function fetchIndicatorTrends(empi: string, diseaseId: string, indicatorCodes: string[]) {
    trendsLoading.value = true
    try {
      // TODO: 对接真实API
      // const response = await chronicDiseasePatientApi.getIndicatorTrends(empi, {
      //   diseaseId,
      //   indicatorCodes,
      //   period: '1y'
      // })
      // indicatorTrends.value = response.data

      // 临时Mock
      await new Promise(resolve => setTimeout(resolve, 200))
      const trends: Record<string, IndicatorTrendData> = {}
      indicatorCodes.forEach(code => {
        trends[code] = generateMockIndicatorTrend(code)
      })
      indicatorTrends.value = trends
    } catch (error) {
      console.error('Failed to fetch indicator trends:', error)
      throw error
    } finally {
      trendsLoading.value = false
    }
  }

  /**
   * 更新患者风险等级
   */
  async function updatePatientRiskLevel(empi: string, diseaseId: string, riskLevel: RiskLevel) {
    try {
      // TODO: 对接真实API
      // await chronicDiseasePatientApi.updateRiskLevel(empi, diseaseId, riskLevel)

      // 临时Mock
      await new Promise(resolve => setTimeout(resolve, 200))

      // 更新本地状态
      const patient = patients.value.find(p => p.empi === empi)
      if (patient) {
        patient.riskLevel = riskLevel
        patient.updatedAt = new Date().toISOString()
      }
      if (currentPatient.value?.empi === empi) {
        currentPatient.value.riskLevel = riskLevel
        currentPatient.value.updatedAt = new Date().toISOString()
      }
    } catch (error) {
      console.error('Failed to update risk level:', error)
      throw error
    }
  }

  /**
   * 刷新患者数据
   */
  async function refreshPatientData(empi: string, diseaseId: string) {
    loading.value = true
    try {
      // TODO: 对接真实API
      // const response = await chronicDiseasePatientApi.refreshPatientData(empi, diseaseId)
      // currentPatient.value = response.data

      // 临时Mock
      await new Promise(resolve => setTimeout(resolve, 300))
      currentPatient.value = generateMockPatientDetail(empi, diseaseId)
    } catch (error) {
      console.error('Failed to refresh patient data:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 清空当前患者
   */
  function clearCurrentPatient() {
    currentPatient.value = null
    patientHistory.value = null
    indicatorTrends.value = {}
  }

  /**
   * 清空所有状态
   */
  function reset() {
    patients.value = []
    currentPatient.value = null
    patientHistory.value = null
    indicatorTrends.value = {}
    total.value = 0
    currentFilters.value = {}
  }

  return {
    // State
    patients,
    currentPatient,
    patientHistory,
    indicatorTrends,
    loading,
    historyLoading,
    trendsLoading,
    total,
    currentFilters,

    // Computed
    patientsByRiskLevel,
    highRiskPatients,
    currentPatientIndicators,
    abnormalIndicators,

    // Actions
    fetchPatients,
    fetchPatientDetail,
    fetchPatientHistory,
    fetchIndicatorTrends,
    updatePatientRiskLevel,
    refreshPatientData,
    clearCurrentPatient,
    reset
  }
})

// ==================== Mock 数据生成函数 ====================

function generateMockPatients(diseaseId: string, page: number, pageSize: number) {
  const total = 156
  const start = (page - 1) * pageSize
  const list: PatientDiseaseRecordV2[] = []

  const riskLevels: RiskLevel[] = ['low', 'medium', 'high']

  for (let i = 0; i < pageSize && start + i < total; i++) {
    const empi = `EMPI${String(start + i + 1).padStart(8, '0')}`
    list.push({
      id: `patient-disease-${diseaseId}-${empi}`,
      empi,
      diseaseId,
      diseaseCode: diseaseId.toUpperCase(),
      patientName: `测试患者${start + i + 1}`,
      gender: i % 2 === 0 ? 'male' : 'female',
      birthDate: `19${50 + (i % 30)}-${String((i % 12) + 1).padStart(2, '0')}-${String((i % 28) + 1).padStart(2, '0')}`,
      phone: `138${String(Math.floor(Math.random() * 100000000)).padStart(8, '0')}`,
      diagnosisDate: `2024-${String((i % 12) + 1).padStart(2, '0')}-${String((i % 28) + 1).padStart(2, '0')}`,
      currentIndicators: {
        [`${diseaseId}_indicator_1`]: {
          value: Math.random() * 100,
          date: new Date().toISOString().split('T')[0],
          status: ['normal', 'warning', 'critical'][i % 3] as 'normal' | 'warning' | 'critical',
          trend: ['up', 'down', 'stable'][i % 3] as 'up' | 'down' | 'stable'
        }
      },
      riskLevel: riskLevels[i % 3],
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString()
    })
  }

  return { list, total }
}

function generateMockPatientDetail(empi: string, diseaseId: string): PatientDiseaseRecordV2 {
  return {
    id: `patient-disease-${diseaseId}-${empi}`,
    empi,
    diseaseId,
    diseaseCode: diseaseId.toUpperCase(),
    patientName: '张三',
    gender: 'male',
    birthDate: '1965-05-15',
    phone: '13800138000',
    idCard: '110101196505150011',
    diagnosisDate: '2024-01-15',
    latestDiagnosis: {
      id: '1',
      empi,
      visitId: 'V001',
      visitType: 'outpatient',
      diagnosisCode: `${diseaseId.toUpperCase()}_CODE`,
      diagnosisName: `${diseaseId}诊断`,
      diagnosisDate: '2024-01-15',
      department: '呼吸内科',
      doctor: '王医生',
      isMainDiagnosis: true,
      createdAt: new Date().toISOString()
    },
    currentIndicators: {
      [`${diseaseId}_indicator_1`]: {
        value: 75.5,
        date: new Date().toISOString().split('T')[0],
        status: 'normal',
        trend: 'stable',
        unit: '%'
      },
      [`${diseaseId}_indicator_2`]: {
        value: 2.35,
        date: new Date().toISOString().split('T')[0],
        status: 'warning',
        trend: 'up',
        unit: 'L'
      }
    },
    riskLevel: 'medium',
    createdAt: '2024-01-15T10:00:00Z',
    updatedAt: new Date().toISOString()
  }
}

function generateMockPatientHistory(): PatientHistory {
  return {
    diagnoses: [
      {
        diagnosisCode: 'J44.1',
        diagnosisName: '慢性阻塞性肺疾病',
        diagnosisDate: '2024-01-15',
        department: '呼吸内科',
        doctor: '王医生',
        visitType: 'outpatient'
      }
    ],
    labReports: [
      {
        reportId: 'LAB001',
        examType: '血常规',
        reportDate: '2024-03-01',
        abnormalCount: 2,
        totalCount: 20,
        results: [
          {
            itemCode: 'WBC',
            itemName: '白细胞计数',
            resultValue: '12.5',
            unit: '10^9/L',
            abnormalFlag: 'H'
          },
          {
            itemCode: 'HGB',
            itemName: '血红蛋白',
            resultValue: '135',
            unit: 'g/L',
            abnormalFlag: 'N'
          }
        ]
      }
    ],
    prescriptions: [
      {
        prescriptionId: 'RX001',
        prescriptionDate: '2024-03-01',
        department: '呼吸内科',
        doctor: '王医生',
        items: [
          {
            drugName: '布地奈德福莫特罗吸入剂',
            dosage: '160/4.5μg',
            frequency: '每日2次'
          }
        ]
      }
    ],
    examReports: [
      {
        reportId: 'EXAM001',
        examType: '胸部CT',
        examDate: '2024-02-15',
        conclusion: '双肺纹理增多、模糊，考虑慢性支气管炎改变',
        reportDoctor: '李医生'
      }
    ]
  }
}

function generateMockIndicatorTrend(code: string): IndicatorTrendData {
  const data = []
  const baseValue = 50 + Math.random() * 30

  for (let i = 11; i >= 0; i--) {
    const date = new Date()
    date.setMonth(date.getMonth() - i)
    data.push({
      date: date.toISOString().split('T')[0],
      value: baseValue + (Math.random() - 0.5) * 20,
      status: Math.random() > 0.7 ? 'warning' : 'normal'
    })
  }

  return {
    code,
    name: `${code}指标`,
    unit: '%',
    data,
    trend: ['up', 'down', 'stable'][Math.floor(Math.random() * 3)] as TrendDirection,
    referenceRange: {
      min: 60,
      max: 100
    }
  }
}

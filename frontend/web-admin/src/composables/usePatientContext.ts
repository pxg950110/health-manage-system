import { ref, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'

export interface Patient {
  id: string
  name: string
  gender: 'male' | 'female'
  age: number
  medicalRecordNo: string
  phone?: string
  idCard?: string
  tags?: string[]
  avatar?: string
}

const STORAGE_KEY = 'selected_patient'

// 全局状态
const currentPatient = ref<Patient | null>(null)
const isInitialized = ref(false)

export function usePatientContext() {
  const router = useRouter()
  const route = useRoute()

  // 初始化 - 从 localStorage 恢复患者选择
  const initialize = () => {
    if (isInitialized.value) return

    try {
      const stored = localStorage.getItem(STORAGE_KEY)
      if (stored) {
        currentPatient.value = JSON.parse(stored)
      }
    } catch (e) {
      console.error('Failed to restore patient context:', e)
    }

    isInitialized.value = true
  }

  // 设置当前患者
  const setPatient = (patient: Patient | null) => {
    currentPatient.value = patient

    if (patient) {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(patient))
    } else {
      localStorage.removeItem(STORAGE_KEY)
    }
  }

  // 清除当前患者
  const clearPatient = () => {
    setPatient(null)
  }

  // 切换患者
  const switchPatient = (patient: Patient) => {
    setPatient(patient)
  }

  // 检查是否有选中患者
  const hasPatient = computed(() => currentPatient.value !== null)

  // 获取患者显示名称
  const patientDisplayName = computed(() => {
    if (!currentPatient.value) return ''
    const genderText = currentPatient.value.gender === 'male' ? '男' : '女'
    return `${currentPatient.value.name} (${genderText}, ${currentPatient.value.age}岁)`
  })

  // 患者简要信息
  const patientBrief = computed(() => {
    if (!currentPatient.value) return null
    return {
      name: currentPatient.value.name,
      gender: currentPatient.value.gender,
      age: currentPatient.value.age,
      medicalRecordNo: currentPatient.value.medicalRecordNo,
      tags: currentPatient.value.tags || []
    }
  })

  // 需要患者上下文的路由前缀
  const patientRequiredRoutes = [
    '/chronic-disease/copd',
    '/chronic-disease/asthma',
    '/chronic-disease/stroke',
    '/chronic-disease/osteoporosis',
    '/chronic-disease/hyperlipidemia',
    '/chronic-disease/gout',
    '/chronic-disease/chronic-bronchitis',
    '/chronic-disease/cor-pulmonale',
    '/chronic-disease/pulmonary-embolism',
    '/chronic-disease/hepatitis-b',
    '/chronic-disease/rheumatoid-arthritis',
    '/chronic-disease/thyroid',
    '/chronic-disease/kidney'
  ]

  // 检查当前路由是否需要患者上下文
  const requiresPatient = computed(() => {
    return patientRequiredRoutes.some(prefix => route.path.startsWith(prefix))
  })

  // 如果需要患者但未选择，跳转到患者选择
  const ensurePatient = () => {
    if (requiresPatient.value && !hasPatient.value) {
      router.push('/chronic-disease')
      return false
    }
    return true
  }

  // 监听路由变化，自动检查患者上下文
  watch(
    () => route.path,
    () => {
      if (requiresPatient.value && !hasPatient.value) {
        // 可以在这里显示提示或自动跳转
        console.log('Patient context required for route:', route.path)
      }
    }
  )

  // 初始化
  initialize()

  return {
    currentPatient,
    hasPatient,
    patientDisplayName,
    patientBrief,
    setPatient,
    clearPatient,
    switchPatient,
    ensurePatient,
    requiresPatient
  }
}

// 模拟患者数据用于测试
export const mockPatients: Patient[] = [
  {
    id: '1',
    name: '张三',
    gender: 'male',
    age: 65,
    medicalRecordNo: 'P20230001',
    phone: '13800138001',
    tags: ['高血压', '糖尿病']
  },
  {
    id: '2',
    name: '李四',
    gender: 'female',
    age: 58,
    medicalRecordNo: 'P20230002',
    phone: '13800138002',
    tags: ['慢阻肺']
  },
  {
    id: '3',
    name: '王五',
    gender: 'male',
    age: 72,
    medicalRecordNo: 'P20230003',
    phone: '13800138003',
    tags: ['骨质疏松', '高血压']
  },
  {
    id: '4',
    name: '赵六',
    gender: 'female',
    age: 45,
    medicalRecordNo: 'P20230004',
    phone: '13800138004',
    tags: ['哮喘']
  }
]

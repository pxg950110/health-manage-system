/**
 * 患者识别 Composable
 * 噪于从CDR数据中识别专病患者
 */

import { ref, computed } from 'vue'
import { cdrApi } from '@/api/cdr'
import { chronicDiseaseConfigApi } from '@/api/chronic-disease/config'
import type {
  ChronicDiseaseConfigV2,
  PatientIdentificationRules
} from '@/api/chronic-disease/types'

export interface IdentifiedPatient {
  empi: string
  patientName: string
  gender: string
  birthDate: string
  phone?: string
  diagnosisDate: string
  matchedIcdCodes: string[]
  matchSource: 'primary' | 'secondary'
}

export interface IdentificationResult {
  diseaseCode: string
  diseaseName: string
  totalIdentified: number
  newPatients: number
  existingPatients: number
  patients: IdentifiedPatient[]
  scannedAt: string
}

/**
 * 患者识别
 */
export function usePatientIdentification() {
  const loading = ref(false)
  const error = ref<Error | null>(null)
  const lastScanResult = ref<IdentificationResult | null>(null)

  /**
   * 扫描识别患者
   */
  async function scanPatients(diseaseCode: string): Promise<IdentificationResult> {
    loading.value = true
    error.value = null

    try {
    // 获取疾病配置
      const configResponse = await chronicDiseaseConfigApi.getByCode(diseaseCode)
      const config = configResponse.data.data

      if (!config.patientIdentification) {
        throw new Error('患者识别规则未配置')
      }

      const rules = config.patientIdentification
      const identifiedPatients = new Map<string, IdentifiedPatient>()

      // 根据主要ICD范围识别患者
      for (const icdCode of rules.primaryIcdRanges) {
        const diagnoses = await fetchDiagnosesByIcd(icdCode)

        for (const diagnosis of diagnoses) {
          const empi = diagnosis.empi

          if (!identifiedPatients.has(empi)) {
            identifiedPatients.set(empi, {
              empi,
              patientName: diagnosis.patientName || '',
              gender: 'unknown',
              birthDate: '',
              diagnosisDate: diagnosis.diagnosisDate,
              matchedIcdCodes: [diagnosis.diagnosisCode],
              matchSource: 'primary'
            })
          } else {
            const patient = identifiedPatients.get(empi)!
            if (!patient.matchedIcdCodes.includes(diagnosis.diagnosisCode)) {
              patient.matchedIcdCodes.push(diagnosis.diagnosisCode)
            }
            // 更新为最早的诊断日期
            if (new Date(diagnosis.diagnosisDate) < new Date(patient.diagnosisDate)) {
              patient.diagnosisDate = diagnosis.diagnosisDate
            }
          }
        }
      }

      // 应用排除条件
      if (rules.exclusionIcdCodes?.length) {
        for (const excludeCode of rules.exclusionIcdCodes) {
          const excludedDiagnoses = await fetchDiagnosesByIcd(excludeCode)
          for (const diagnosis of excludedDiagnoses) {
            identifiedPatients.delete(diagnosis.empi)
          }
        }
      }

      // 应用检验标准（如果配置了matchLogic为'all'）
      if (rules.matchLogic === 'all' && rules.labCriteria?.length) {
        // TODO: 实现检验标准过滤
      }

      const result: IdentificationResult = {
        diseaseCode: config.code,
        diseaseName: config.name,
        totalIdentified: identifiedPatients.size,
        newPatients: 0, // 需要与现有记录比较
        existingPatients: 0,
        patients: Array.from(identifiedPatients.values()),
        scannedAt: new Date().toISOString()
      }

      lastScanResult.value = result
      return result

    } catch (e) {
      error.value = e as Error
      throw e
    } finally {
      loading.value = false
    }
  }

  /**
   * 根据ICD代码获取诊断记录
   */
  async function fetchDiagnosesByIcd(icdCode: string) {
    try {
      const response = await cdrApi.getDiagnoses({
        diagnosisCode: icdCode,
        pageSize: 1000
      })
      return response.data.list || []
    } catch (e) {
      console.error('获取诊断记录失败:', e)
      return []
    }
  }

  /**
   * 检查患者是否匹配识别规则
   */
  function checkPatientMatch(
    diagnoses: any[],
    rules: PatientIdentificationRules
  ): boolean {
    if (!rules.primaryIcdRanges?.length) {
      return false
    }

    // 检查是否匹配主要ICD范围
    const hasPrimaryMatch = diagnoses.some(d =>
      rules.primaryIcdRanges.some(range =>
        d.diagnosisCode?.startsWith(range) ||
        d.diagnosisCode === range
      )
    )

    if (!hasPrimaryMatch) {
      return false
    }

    // 如果要求匹配所有条件
    if (rules.matchLogic === 'all') {
      // TODO: 实现检验标准检查
      return true
    }

    // 如果匹配任意条件
    if (rules.matchLogic === 'any') {
      return true
    }

    // 自定义数量
    if (rules.matchLogic === 'custom') {
      // TODO: 实现自定义匹配数量检查
      return true
    }

    return true
  }

  /**
   * 获取匹配的ICD代码
   */
  function getMatchedIcdCodes(
    diagnoses: any[],
    icdRanges: string[]
  ): string[] {
    const matched = new Set<string>()

    for (const diagnosis of diagnoses) {
      for (const range of icdRanges) {
        if (diagnosis.diagnosisCode?.startsWith(range) ||
            diagnosis.diagnosisCode === range) {
          matched.add(diagnosis.diagnosisCode)
        }
      }
    }

    return Array.from(matched)
  }

  /**
   * 计算患者年龄
   */
  function calculateAge(birthDate: string): number | null {
    if (!birthDate) return null

    try {
      const birth = new Date(birthDate)
      const today = new Date()
      let age = today.getFullYear() - birth.getFullYear()
      const monthDiff = today.getMonth() - birth.getMonth()

      if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birth.getDate())) {
        age--
      }

      return age
    } catch {
      return null
    }
  }

  /**
   * 格式化识别结果摘要
   */
  function formatScanSummary(result: IdentificationResult): string {
    return `扫描完成: ${result.diseaseName} - ` +
           `识别 ${result.totalIdentified} 名患者 ` +
           `(新增 ${result.newPatients}, 已有 ${result.existingPatients})`
  }

  return {
    loading,
    error,
    lastScanResult,
    scanPatients,
    fetchDiagnosesByIcd,
    checkPatientMatch,
    getMatchedIcdCodes,
    calculateAge,
    formatScanSummary
  }
}

export default usePatientIdentification

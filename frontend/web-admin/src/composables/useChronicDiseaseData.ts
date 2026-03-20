/**
 * 专病CDR数据获取与转换 Composable
 */

import { ref, computed, watch } from 'vue'
import { cdrApi } from '@/api/cdr'
import type {
  CdrDiagnosis,
  CdrLabReport,
  CdrLabResult,
  CdrPrescription,
  CdrExamReport
} from '@/api/cdr'
import type {
  ChronicDiseaseConfigV2,
  CdrDataBinding,
  IndicatorDefinition,
  PatientDiseaseRecordV2,
  IndicatorValue
} from '@/api/chronic-disease/types'

/**
 * CDR数据获取与转换
 */
export function useChronicDiseaseData() {
  const loading = ref(false)
  const error = ref<Error | null>(null)

  /**
   * 根据ICD范围识别患者
   */
  async function identifyPatients(
    diseaseConfig: ChronicDiseaseConfigV2
  ): Promise<Array<{
    empi: string
    patientName: string
    diagnosisDate: string
    matchedIcdCodes: string[]
  }>> {
    loading.value = true
    error.value = null

    try {
      const { patientIdentification } = diseaseConfig
      const identifiedPatients: Map<string, any> = new Map()

      // 遍历主要ICD范围
      for (const icdCode of patientIdentification.primaryIcdRanges) {
        const diagnoses = await cdrApi.getDiagnoses({
          diagnosisCode: icdCode,
          pageSize: 1000
        })

        diagnoses.list?.forEach(diagnosis => {
          if (!identifiedPatients.has(diagnosis.empi)) {
            identifiedPatients.set(diagnosis.empi, {
              empi: diagnosis.empi,
              patientName: diagnosis.patientName,
              diagnosisDate: diagnosis.diagnosisDate,
              matchedIcdCodes: [diagnosis.diagnosisCode]
            })
          } else {
            const existing = identifiedPatients.get(diagnosis.empi)
            if (!existing.matchedIcdCodes.includes(diagnosis.diagnosisCode)) {
              existing.matchedIcdCodes.push(diagnosis.diagnosisCode)
            }
            // 更新为最早的诊断日期
            if (new Date(diagnosis.diagnosisDate) < new Date(existing.diagnosisDate)) {
              existing.diagnosisDate = diagnosis.diagnosisDate
            }
          }
        })
      }

      // 应用排除条件
      if (patientIdentification.exclusionIcdCodes?.length) {
        for (const excludeCode of patientIdentification.exclusionIcdCodes) {
          const exclusions = await cdrApi.getDiagnoses({
            diagnosisCode: excludeCode,
            pageSize: 1000
          })
          exclusions.list?.forEach(diagnosis => {
            identifiedPatients.delete(diagnosis.empi)
          })
        }
      }

      return Array.from(identifiedPatients.values())
    } catch (e) {
      error.value = e as Error
      throw e
    } finally {
      loading.value = false
    }
  }

  /**
   * 获取患者CDR数据
   */
  async function fetchPatientCdrData(
    empi: string,
    cdrBindings: CdrDataBinding[]
  ): Promise<{
    diagnoses: CdrDiagnosis[]
    labReports: CdrLabReport[]
    prescriptions: CdrPrescription[]
    examReports: CdrExamReport[]
  }> {
    loading.value = true
    error.value = null

    try {
      const result = {
        diagnoses: [] as CdrDiagnosis[],
        labReports: [] as CdrLabReport[],
        prescriptions: [] as CdrPrescription[],
        examReports: [] as CdrExamReport[]
      }

      for (const binding of cdrBindings) {
        switch (binding.source) {
          case 'diagnosis':
            if (binding.icdRanges?.length) {
              for (const range of binding.icdRanges) {
                for (const code of range.codes) {
                  const response = await cdrApi.getDiagnoses({
                    empi,
                    diagnosisCode: code
                  })
                  result.diagnoses.push(...(response.list || []))
                }
              }
            }
            break

          case 'lab_report':
            const labResponse = await cdrApi.getLabReports({
              empi,
              pageSize: 100
            })
            if (binding.labItemCodes?.length) {
              // 筛选特定检验项目
              result.labReports = (labResponse.list || []).filter(report =>
                report.results?.some(r => binding.labItemCodes!.includes(r.itemCode))
              )
            } else {
              result.labReports.push(...(labResponse.list || []))
            }
            break

          case 'prescription':
            const rxResponse = await cdrApi.getPrescriptions({
              empi,
              pageSize: 100
            })
            result.prescriptions.push(...(rxResponse.list || []))
            break

          case 'exam_report':
            const examResponse = await cdrApi.getExamReports({
              empi,
              pageSize: 100
            })
            result.examReports.push(...(examResponse.list || []))
            break
        }
      }

      // 按日期排序
      result.diagnoses.sort((a, b) =>
        new Date(b.diagnosisDate).getTime() - new Date(a.diagnosisDate).getTime()
      )
      result.labReports.sort((a, b) =>
        new Date(b.reportDate).getTime() - new Date(a.reportDate).getTime()
      )
      result.prescriptions.sort((a, b) =>
        new Date(b.prescriptionDate).getTime() - new Date(a.prescriptionDate).getTime()
      )
      result.examReports.sort((a, b) =>
        new Date(b.examDate).getTime() - new Date(a.examDate).getTime()
      )

      return result
    } catch (e) {
      error.value = e as Error
      throw e
    } finally {
      loading.value = false
    }
  }

  /**
   * 构建患者专病记录
   */
  async function buildPatientDiseaseRecord(
    empi: string,
    diseaseConfig: ChronicDiseaseConfigV2
  ): Promise<PatientDiseaseRecordV2 | null> {
    loading.value = true
    error.value = null

    try {
      // 获取CDR数据
      const cdrData = await fetchPatientCdrData(empi, diseaseConfig.cdrBindings)

      // 检查是否有相关诊断
      if (!cdrData.diagnoses.length) {
        return null
      }

      const latestDiagnosis = cdrData.diagnoses[0]
      const firstDiagnosis = cdrData.diagnoses[cdrData.diagnoses.length - 1]

      // 计算当前指标值
      const currentIndicators = await calculateCurrentIndicators(
        empi,
        diseaseConfig.indicators,
        cdrData.labReports
      )

      // 计算风险等级
      const riskLevel = calculateRiskLevel(
        diseaseConfig.riskStratification,
        currentIndicators
      )

      return {
        id: `patient-disease-${diseaseConfig.id}-${empi}`,
        empi,
        diseaseId: diseaseConfig.id,
        diseaseCode: diseaseConfig.code,
        patientName: latestDiagnosis.patientName || '',
        gender: 'unknown', // TODO: 从患者基本信息获取
        birthDate: '', // TODO: 从患者基本信息获取
        diagnosisDate: firstDiagnosis.diagnosisDate,
        latestDiagnosis,
        currentIndicators,
        riskLevel,
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString()
      }
    } catch (e) {
      error.value = e as Error
      throw e
    } finally {
      loading.value = false
    }
  }

  /**
   * 计算当前指标值
   */
  async function calculateCurrentIndicators(
    empi: string,
    indicatorDefinitions: IndicatorDefinition[],
    labReports: CdrLabReport[]
  ): Promise<Record<string, IndicatorValue>> {
    const indicators: Record<string, IndicatorValue> = {}

    for (const def of indicatorDefinitions) {
      if (def.dataSource === 'lab' && def.labItemCode) {
        // 从检验报告中查找最新值
        let latestResult: CdrLabResult | null = null
        let latestDate = ''

        for (const report of labReports) {
          const result = report.results?.find(r => r.itemCode === def.labItemCode)
          if (result) {
            const reportDate = report.reportDate
            if (!latestDate || new Date(reportDate) > new Date(latestDate)) {
              latestResult = result
              latestDate = reportDate
            }
          }
        }

        if (latestResult) {
          const value = parseFloat(latestResult.resultValue) || latestResult.resultValue
          indicators[def.code] = {
            code: def.code,
            name: def.name,
            value,
            date: latestDate,
            status: determineIndicatorStatus(value, def),
            trend: 'stable', // TODO: 计算趋势
            unit: def.unit || latestResult.unit
          }
        }
      }
    }

    return indicators
  }

  /**
   * 判断指标状态
   */
  function determineIndicatorStatus(
    value: number | string,
    definition: IndicatorDefinition
  ): 'normal' | 'warning' | 'critical' | 'unknown' {
    if (typeof value !== 'number') {
      return 'unknown'
    }

    const { referenceRange, thresholds } = definition

    // 先检查阈值告警
    if (thresholds) {
      for (const threshold of thresholds) {
        let triggered = false
        switch (threshold.operator) {
          case '>':
            triggered = value > threshold.value
            break
          case '<':
            triggered = value < threshold.value
            break
          case '>=':
            triggered = value >= threshold.value
            break
          case '<=':
            triggered = value <= threshold.value
            break
          case '==':
            triggered = value === threshold.value
            break
        }

        if (triggered) {
          if (threshold.level === 'critical') {
            return 'critical'
          } else if (threshold.level === 'warning') {
            return 'warning'
          }
        }
      }
    }

    // 检查参考范围
    if (referenceRange) {
      const { min, max } = referenceRange
      if (min !== undefined && value < min) {
        return 'warning'
      }
      if (max !== undefined && value > max) {
        return 'warning'
      }
    }

    return 'normal'
  }

  /**
   * 计算风险等级
   */
  function calculateRiskLevel(
    stratification: ChronicDiseaseConfigV2['riskStratification'],
    indicators: Record<string, IndicatorValue>
  ): 'low' | 'medium' | 'high' {
    if (!stratification) {
      // 默认规则：根据指标状态判断
      const statusCounts = {
        critical: 0,
        warning: 0,
        normal: 0
      }

      Object.values(indicators).forEach(ind => {
        statusCounts[ind.status]++
      })

      if (statusCounts.critical > 0) return 'high'
      if (statusCounts.warning > 1) return 'high'
      if (statusCounts.warning > 0) return 'medium'
      return 'low'
    }

    // TODO: 根据配置的风险分层规则计算
    return 'low'
  }

  return {
    loading,
    error,
    identifyPatients,
    fetchPatientCdrData,
    buildPatientDiseaseRecord,
    calculateCurrentIndicators,
    determineIndicatorStatus,
    calculateRiskLevel
  }
}

export default useChronicDiseaseData

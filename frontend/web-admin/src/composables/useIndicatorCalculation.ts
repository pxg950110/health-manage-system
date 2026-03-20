/**
 * 指标计算 Composable
 * 用于从CDR数据计算专病指标
 */

import { ref, computed } from 'vue'
import type {
  IndicatorDefinition,
  IndicatorValue,
  TrendDirection
} from '@/api/chronic-disease/types'
import type { CdrLabReport, CdrLabResult } from '@/api/cdr'

/**
 * 指标计算
 */
export function useIndicatorCalculation() {
  const loading = ref(false)
  const error = ref<Error | null>(null)

  /**
   * 从检验报告计算指标值
   */
  function calculateFromLabReports(
    labReports: CdrLabReport[],
    indicatorDefinitions: IndicatorDefinition[]
  ): Record<string, IndicatorValue> {
    const indicators: Record<string, IndicatorValue> = {}

    for (const def of indicatorDefinitions) {
      if (def.dataSource === 'lab' && def.labItemCode) {
        const indicator = calculateLabIndicator(labReports, def)
        if (indicator) {
          indicators[def.code] = indicator
        }
      }
    }

    return indicators
  }

  /**
   * 计算单个检验指标
   */
  function calculateLabIndicator(
    labReports: CdrLabReport[],
    definition: IndicatorDefinition
  ): IndicatorValue | null {
    const values: Array<{
      value: number
      date: string
      result: CdrLabResult
    }> = []

    // 收集所有历史值
    for (const report of labReports) {
      const result = report.results?.find(r => r.itemCode === definition.labItemCode)
      if (result) {
        const numValue = parseFloat(result.resultValue)
        if (!isNaN(numValue)) {
          values.push({
            value: numValue,
            date: report.reportDate,
            result
          })
        }
      }
    }

    if (values.length === 0) {
      return null
    }

    // 按日期排序（最新的在前）
    values.sort((a, b) => new Date(b.date).getTime() - new Date(a.date).getTime())

    const latest = values[0]
    const previous = values.length > 1 ? values[1] : null

    // 计算趋势
    const trend = calculateTrend(values.slice(0, Math.min(5, values.length)))

    // 判断状态
    const status = determineStatus(latest.value, definition)

    return {
      code: definition.code,
      name: definition.name,
      value: latest.value,
      date: latest.date,
      status,
      trend,
      unit: definition.unit || latest.result.unit
    }
  }

  /**
   * 计算趋势方向
   */
  function calculateTrend(
    recentValues: Array<{ value: number; date: string }>
  ): TrendDirection {
    if (recentValues.length < 2) {
      return 'stable'
    }

    // 计算变化率
    const changes: number[] = []
    for (let i = 0; i < recentValues.length - 1; i++) {
      const change = (recentValues[i].value - recentValues[i + 1].value) / recentValues[i + 1].value
      changes.push(change)
    }

    // 平均变化率
    const avgChange = changes.reduce((a, b) => a + b, 0) / changes.length

    // 判断趋势（阈值5%）
    if (avgChange > 0.05) return 'up'
    if (avgChange < -0.05) return 'down'
    return 'stable'
  }

  /**
   * 判断指标状态
   */
  function determineStatus(
    value: number,
    definition: IndicatorDefinition
  ): 'normal' | 'warning' | 'critical' | 'unknown' {
    const { referenceRange, thresholds } = definition

    // 先检查临界阈值（优先级更高）
    if (thresholds && thresholds.length > 0) {
      // 按级别排序，critical优先
      const sortedThresholds = [...thresholds].sort((a, b) => {
        const levelOrder = { critical: 0, warning: 1 }
        return levelOrder[a.level] - levelOrder[b.level]
      })

      for (const threshold of sortedThresholds) {
        if (checkThreshold(value, threshold)) {
          return threshold.level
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
   * 检查阈值条件
   */
  function checkThreshold(
    value: number,
    threshold: IndicatorDefinition['thresholds']![0]
  ): boolean {
    switch (threshold.operator) {
      case '>':
        return value > threshold.value
      case '<':
        return value < threshold.value
      case '>=':
        return value >= threshold.value
      case '<=':
        return value <= threshold.value
      case '==':
        return value === threshold.value
      default:
        return false
    }
  }

  /**
   * 计算指标统计值
   */
  function calculateStatistics(
    labReports: CdrLabReport[],
    indicatorCode: string
  ): {
    mean: number
    median: number
    min: number
    max: number
    stdDev: number
    count: number
  } | null {
    const values: number[] = []

    for (const report of labReports) {
      const result = report.results?.find(r => r.itemCode === indicatorCode)
      if (result) {
        const numValue = parseFloat(result.resultValue)
        if (!isNaN(numValue)) {
          values.push(numValue)
        }
      }
    }

    if (values.length === 0) {
      return null
    }

    values.sort((a, b) => a - b)

    const sum = values.reduce((a, b) => a + b, 0)
    const mean = sum / values.length
    const min = values[0]
    const max = values[values.length - 1]

    // 中位数
    const mid = Math.floor(values.length / 2)
    const median = values.length % 2 !== 0
      ? values[mid]
      : (values[mid - 1] + values[mid]) / 2

    // 标准差
    const squaredDiffs = values.map(v => Math.pow(v - mean, 2))
    const avgSquaredDiff = squaredDiffs.reduce((a, b) => a + b, 0) / values.length
    const stdDev = Math.sqrt(avgSquaredDiff)

    return {
      mean,
      median,
      min,
      max,
      stdDev,
      count: values.length
    }
  }

  /**
   * 计算指标变化率
   */
  function calculateChangeRate(
    currentValue: number,
    previousValue: number
  ): number {
    if (previousValue === 0) return 0
    return ((currentValue - previousValue) / previousValue) * 100
  }

  /**
   * 格式化指标值
   */
  function formatIndicatorValue(
    value: number | string,
    definition: IndicatorDefinition
  ): string {
    if (typeof value === 'string') {
      return value
    }

    const { display } = definition
    const decimalPlaces = display?.decimalPlaces ?? 2

    let formatted = value.toFixed(decimalPlaces)

    if (display?.unitPosition === 'suffix' && definition.unit) {
      formatted += ` ${definition.unit}`
    } else if (display?.unitPosition === 'prefix' && definition.unit) {
      formatted = `${definition.unit} ${formatted}`
    }

    return formatted
  }

  return {
    loading,
    error,
    calculateFromLabReports,
    calculateLabIndicator,
    calculateTrend,
    determineStatus,
    checkThreshold,
    calculateStatistics,
    calculateChangeRate,
    formatIndicatorValue
  }
}

export default useIndicatorCalculation

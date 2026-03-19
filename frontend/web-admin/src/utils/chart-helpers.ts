/**
 * 图表工具类
 * 提供日期格式化、数据聚合、达标率计算、图表主题配置等功能
 */

import type { EChartsOption } from 'echarts'

/**
 * 日期格式化类型
 */
export enum DateFormatType {
  /** 日：MM-DD */
  DAY = 'day',
  /** 周：YYYY-WW */
  WEEK = 'week',
  /** 月：YYYY-MM */
  MONTH = 'month',
  /** 完整：YYYY-MM-DD HH:mm */
  FULL = 'full'
}

/**
 * 数据聚合类型
 */
export enum AggregationType {
  /** 按日聚合 */
  BY_DAY = 'by_day',
  /** 按周聚合 */
  BY_WEEK = 'by_week',
  /** 按月聚合 */
  BY_MONTH = 'by_month'
}

/**
 * 血压数据点接口
 */
export interface BloodPressureDataPoint {
  date: string
  systolic: number
  diastolic: number
  heartRate?: number
  isAbnormal?: boolean
}

/**
 * 聚合后的血压数据点接口
 */
export interface AggregatedDataPoint {
  period: string
  avgSystolic: number
  avgDiastolic: number
  avgHeartRate?: number
  maxSystolic: number
  minSystolic: number
  maxDiastolic: number
  minDiastolic: number
  count: number
  abnormalCount: number
}

/**
 * 达标率统计接口
 */
export interface ComplianceRate {
  total: number
  normal: number
  abnormal: number
  rate: number // 百分比
}

/**
 * 图表主题配置接口
 */
export interface ChartTheme {
  colors: string[]
  backgroundColor: string
  textStyle: {
    color: string
    fontSize: number
  }
  lineStyle: {
    width: number
    smooth: boolean
  }
  areaStyle?: {
    opacity: number
  }
}

/**
 * 预定义的图表主题
 */
export const CHART_THEMES: Record<string, ChartTheme> = {
  // 默认主题
  default: {
    colors: ['#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de'],
    backgroundColor: 'transparent',
    textStyle: {
      color: '#333',
      fontSize: 12
    },
    lineStyle: {
      width: 2,
      smooth: true
    },
    areaStyle: {
      opacity: 0.1
    }
  },
  
  // 暗色主题
  dark: {
    colors: ['#4992ff', '#7cffb2', '#fddd60', '#ff6e76', '#58d9f9'],
    backgroundColor: '#1a1a1a',
    textStyle: {
      color: '#fff',
      fontSize: 12
    },
    lineStyle: {
      width: 2,
      smooth: true
    },
    areaStyle: {
      opacity: 0.15
    }
  },
  
  // 医疗主题
  medical: {
    colors: ['#667eea', '#764ba2', '#f093fb', '#f5576c', '#4facfe'],
    backgroundColor: 'transparent',
    textStyle: {
      color: '#333',
      fontSize: 12
    },
    lineStyle: {
      width: 3,
      smooth: true
    },
    areaStyle: {
      opacity: 0.2
    }
  }
}

/**
 * 格式化日期
 * @param date 日期字符串或Date对象
 * @param formatType 格式化类型
 * @returns 格式化后的日期字符串
 */
export function formatDate(
  date: string | Date,
  formatType: DateFormatType = DateFormatType.FULL
): string {
  const d = typeof date === 'string' ? new Date(date) : date
  
  if (isNaN(d.getTime())) {
    return '--'
  }
  
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  
  switch (formatType) {
    case DateFormatType.DAY:
      return `${month}-${day}`
    
    case DateFormatType.WEEK:
      const weekNumber = getWeekNumber(d)
      return `${year}-W${String(weekNumber).padStart(2, '0')}`
    
    case DateFormatType.MONTH:
      return `${year}-${month}`
    
    case DateFormatType.FULL:
    default:
      return `${year}-${month}-${day} ${hours}:${minutes}`
  }
}

/**
 * 获取周数
 * @param date 日期对象
 * @returns 周数（1-53）
 */
export function getWeekNumber(date: Date): number {
  const d = new Date(Date.UTC(date.getFullYear(), date.getMonth(), date.getDate()))
  const dayNum = d.getUTCDay() || 7
  d.setUTCDate(d.getUTCDate() + 4 - dayNum)
  const yearStart = new Date(Date.UTC(d.getUTCFullYear(), 0, 1))
  return Math.ceil((((d.getTime() - yearStart.getTime()) / 86400000) + 1) / 7)
}

/**
 * 获取日期范围
 * @param days 天数
 * @returns 日期范围数组 [startDate, endDate]
 */
export function getDateRange(days: number): [Date, Date] {
  const endDate = new Date()
  const startDate = new Date()
  startDate.setDate(startDate.getDate() - days)
  return [startDate, endDate]
}

/**
 * 按日聚合数据
 * @param data 原始数据点数组
 * @param days 天数（最近N天）
 * @returns 聚合后的数据点数组
 */
export function aggregateByDay(
  data: BloodPressureDataPoint[],
  days: number = 7
): AggregatedDataPoint[] {
  const [startDate, endDate] = getDateRange(days)
  const filtered = filterDataByDateRange(data, startDate, endDate)
  
  // 按日期分组
  const grouped = new Map<string, BloodPressureDataPoint[]>()
  filtered.forEach(point => {
    const dateKey = formatDate(point.date, DateFormatType.DAY)
    if (!grouped.has(dateKey)) {
      grouped.set(dateKey, [])
    }
    grouped.get(dateKey)!.push(point)
  })
  
  // 聚合计算
  const result: AggregatedDataPoint[] = []
  grouped.forEach((points, period) => {
    const systolicValues = points.map(p => p.systolic)
    const diastolicValues = points.map(p => p.diastolic)
    const heartRateValues = points.map(p => p.heartRate).filter((hr): hr is number => hr !== undefined)
    const abnormalCount = points.filter(p => p.isAbnormal).length
    
    result.push({
      period,
      avgSystolic: Math.round(average(systolicValues)),
      avgDiastolic: Math.round(average(diastolicValues)),
      avgHeartRate: heartRateValues.length > 0 ? Math.round(average(heartRateValues)) : undefined,
      maxSystolic: Math.max(...systolicValues),
      minSystolic: Math.min(...systolicValues),
      maxDiastolic: Math.max(...diastolicValues),
      minDiastolic: Math.min(...diastolicValues),
      count: points.length,
      abnormalCount
    })
  })
  
  return result.sort((a, b) => a.period.localeCompare(b.period))
}

/**
 * 按周聚合数据
 * @param data 原始数据点数组
 * @param weeks 周数（最近N周）
 * @returns 聚合后的数据点数组
 */
export function aggregateByWeek(
  data: BloodPressureDataPoint[],
  weeks: number = 4
): AggregatedDataPoint[] {
  const [startDate, endDate] = getDateRange(weeks * 7)
  const filtered = filterDataByDateRange(data, startDate, endDate)
  
  // 按周分组
  const grouped = new Map<string, BloodPressureDataPoint[]>()
  filtered.forEach(point => {
    const weekKey = formatDate(point.date, DateFormatType.WEEK)
    if (!grouped.has(weekKey)) {
      grouped.set(weekKey, [])
    }
    grouped.get(weekKey)!.push(point)
  })
  
  // 聚合计算
  const result: AggregatedDataPoint[] = []
  grouped.forEach((points, period) => {
    const systolicValues = points.map(p => p.systolic)
    const diastolicValues = points.map(p => p.diastolic)
    const heartRateValues = points.map(p => p.heartRate).filter((hr): hr is number => hr !== undefined)
    const abnormalCount = points.filter(p => p.isAbnormal).length
    
    result.push({
      period,
      avgSystolic: Math.round(average(systolicValues)),
      avgDiastolic: Math.round(average(diastolicValues)),
      avgHeartRate: heartRateValues.length > 0 ? Math.round(average(heartRateValues)) : undefined,
      maxSystolic: Math.max(...systolicValues),
      minSystolic: Math.min(...systolicValues),
      maxDiastolic: Math.max(...diastolicValues),
      minDiastolic: Math.min(...diastolicValues),
      count: points.length,
      abnormalCount
    })
  })
  
  return result.sort((a, b) => a.period.localeCompare(b.period))
}

/**
 * 按月聚合数据
 * @param data 原始数据点数组
 * @param months 月数（最近N个月）
 * @returns 聚合后的数据点数组
 */
export function aggregateByMonth(
  data: BloodPressureDataPoint[],
  months: number = 6
): AggregatedDataPoint[] {
  const endDate = new Date()
  const startDate = new Date()
  startDate.setMonth(startDate.getMonth() - months)
  
  const filtered = filterDataByDateRange(data, startDate, endDate)
  
  // 按月分组
  const grouped = new Map<string, BloodPressureDataPoint[]>()
  filtered.forEach(point => {
    const monthKey = formatDate(point.date, DateFormatType.MONTH)
    if (!grouped.has(monthKey)) {
      grouped.set(monthKey, [])
    }
    grouped.get(monthKey)!.push(point)
  })
  
  // 聚合计算
  const result: AggregatedDataPoint[] = []
  grouped.forEach((points, period) => {
    const systolicValues = points.map(p => p.systolic)
    const diastolicValues = points.map(p => p.diastolic)
    const heartRateValues = points.map(p => p.heartRate).filter((hr): hr is number => hr !== undefined)
    const abnormalCount = points.filter(p => p.isAbnormal).length
    
    result.push({
      period,
      avgSystolic: Math.round(average(systolicValues)),
      avgDiastolic: Math.round(average(diastolicValues)),
      avgHeartRate: heartRateValues.length > 0 ? Math.round(average(heartRateValues)) : undefined,
      maxSystolic: Math.max(...systolicValues),
      minSystolic: Math.min(...systolicValues),
      maxDiastolic: Math.max(...diastolicValues),
      minDiastolic: Math.min(...diastolicValues),
      count: points.length,
      abnormalCount
    })
  })
  
  return result.sort((a, b) => a.period.localeCompare(b.period))
}

/**
 * 根据日期范围过滤数据
 * @param data 原始数据点数组
 * @param startDate 开始日期
 * @param endDate 结束日期
 * @returns 过滤后的数据点数组
 */
export function filterDataByDateRange(
  data: BloodPressureDataPoint[],
  startDate: Date,
  endDate: Date
): BloodPressureDataPoint[] {
  return data.filter(point => {
    const pointDate = new Date(point.date)
    return pointDate >= startDate && pointDate <= endDate
  })
}

/**
 * 计算达标率
 * @param data 数据点数组
 * @param systolicThreshold 收缩压阈值（默认140）
 * @param diastolicThreshold 舒张压阈值（默认90）
 * @returns 达标率统计
 */
export function calculateComplianceRate(
  data: BloodPressureDataPoint[],
  systolicThreshold: number = 140,
  diastolicThreshold: number = 90
): ComplianceRate {
  const total = data.length
  
  if (total === 0) {
    return {
      total: 0,
      normal: 0,
      abnormal: 0,
      rate: 0
    }
  }
  
  const normal = data.filter(point => 
    point.systolic < systolicThreshold && point.diastolic < diastolicThreshold
  ).length
  
  const abnormal = total - normal
  const rate = Math.round((normal / total) * 100)
  
  return {
    total,
    normal,
    abnormal,
    rate
  }
}

/**
 * 计算平均值
 * @param values 数值数组
 * @returns 平均值
 */
function average(values: number[]): number {
  if (values.length === 0) return 0
  return values.reduce((sum, val) => sum + val, 0) / values.length
}

/**
 * 生成渐变色配置
 * @param color1 起始颜色
 * @param color2 结束颜色
 * @param direction 方向（'vertical' | 'horizontal'）
 * @returns 渐变色配置对象
 */
export function generateGradientColor(
  color1: string,
  color2: string,
  direction: 'vertical' | 'horizontal' = 'vertical'
): any {
  return {
    type: 'linear',
    x: 0,
    y: direction === 'vertical' ? 0 : 1,
    x2: direction === 'vertical' ? 0 : 1,
    y2: direction === 'vertical' ? 1 : 0,
    colorStops: [
      { offset: 0, color: color1 },
      { offset: 1, color: color2 }
    ]
  }
}

/**
 * 创建达标区域标记配置
 * @param systolicRange 收缩压达标范围 [min, max]
 * @param diastolicRange 舒张压达标范围 [min, max]
 * @returns ECharts标记区域配置
 */
export function createComplianceZone(
  systolicRange: [number, number] = [90, 140],
  diastolicRange: [number, number] = [60, 90]
): any[] {
  return [
    {
      // 收缩压达标区域
      name: '收缩压达标区',
      yAxis: systolicRange[0],
      itemStyle: {
        color: 'rgba(103, 194, 58, 0.1)'
      }
    },
    {
      yAxis: systolicRange[1]
    },
    {
      // 舒张压达标区域
      name: '舒张压达标区',
      yAxis: diastolicRange[0],
      itemStyle: {
        color: 'rgba(103, 194, 58, 0.1)'
      }
    },
    {
      yAxis: diastolicRange[1]
    }
  ]
}

/**
 * 创建异常点标记配置
 * @param threshold 阈值配置
 * @returns ECharts标记点配置
 */
export function createAbnormalMarkPoint(
  threshold: { systolic: number; diastolic: number } = { systolic: 140, diastolic: 90 }
): any {
  return {
    symbol: 'circle',
    symbolSize: 10,
    itemStyle: {
      color: '#F56C6C'
    },
    label: {
      show: true,
      position: 'top',
      formatter: '异常',
      color: '#F56C6C',
      fontSize: 10
    }
  }
}

/**
 * 获取基础图表配置
 * @param theme 主题名称
 * @returns ECharts配置对象
 */
export function getBaseChartOption(theme: string = 'default'): EChartsOption {
  const themeConfig = CHART_THEMES[theme] || CHART_THEMES.default
  
  return {
    backgroundColor: themeConfig.backgroundColor,
    textStyle: {
      color: themeConfig.textStyle.color,
      fontSize: themeConfig.textStyle.fontSize
    },
    color: themeConfig.colors,
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(50, 50, 50, 0.9)',
      borderColor: '#333',
      borderWidth: 1,
      textStyle: {
        color: '#fff'
      }
    },
    legend: {
      top: 10,
      textStyle: {
        color: themeConfig.textStyle.color
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    }
  }
}

/**
 * 导出数据为CSV格式
 * @param data 数据点数组
 * @param filename 文件名
 */
export function exportToCSV(
  data: AggregatedDataPoint[] | BloodPressureDataPoint[],
  filename: string = 'blood_pressure_data'
): void {
  // 判断是否为聚合数据
  const isAggregated = 'avgSystolic' in data[0]
  
  let csvContent = ''
  
  if (isAggregated) {
    // 聚合数据
    csvContent = [
      'Period,Avg Systolic,Avg Diastolic,Avg Heart Rate,Max Systolic,Min Systolic,Max Diastolic,Min Diastolic,Count,Abnormal Count',
      ...(data as AggregatedDataPoint[]).map(d => 
        `${d.period},${d.avgSystolic},${d.avgDiastolic},${d.avgHeartRate || ''},${d.maxSystolic},${d.minSystolic},${d.maxDiastolic},${d.minDiastolic},${d.count},${d.abnormalCount}`
      )
    ].join('\n')
  } else {
    // 原始数据
    csvContent = [
      'Date,Systolic,Diastolic,Heart Rate,Is Abnormal',
      ...(data as BloodPressureDataPoint[]).map(d => 
        `${d.date},${d.systolic},${d.diastolic},${d.heartRate || ''},${d.isAbnormal ? 'Yes' : 'No'}`
      )
    ].join('\n')
  }
  
  // 创建Blob并下载
  const blob = new Blob(['\ufeff' + csvContent], { type: 'text/csv;charset=utf-8;' })
  const link = document.createElement('a')
  const url = URL.createObjectURL(blob)
  
  link.setAttribute('href', url)
  link.setAttribute('download', `${filename}_${formatDate(new Date(), DateFormatType.DAY)}.csv`)
  link.style.visibility = 'hidden'
  
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
}

/**
 * 生成模拟数据（用于测试）
 * @param days 天数
 * @returns 模拟数据点数组
 */
export function generateMockData(days: number = 30): BloodPressureDataPoint[] {
  const data: BloodPressureDataPoint[] = []
  const now = new Date()
  
  for (let i = 0; i < days; i++) {
    const date = new Date(now)
    date.setDate(date.getDate() - i)
    
    // 生成随机血压值（模拟真实波动）
    const baseSystolic = 120 + Math.random() * 20
    const baseDiastolic = 80 + Math.random() * 10
    
    // 偶尔生成异常值
    const isAbnormal = Math.random() < 0.15
    const systolic = isAbnormal ? baseSystolic + 20 + Math.random() * 10 : baseSystolic
    const diastolic = isAbnormal ? baseDiastolic + 10 + Math.random() * 5 : baseDiastolic
    
    data.push({
      date: date.toISOString(),
      systolic: Math.round(systolic),
      diastolic: Math.round(diastolic),
      heartRate: Math.round(60 + Math.random() * 30),
      isAbnormal
    })
  }
  
  return data.reverse()
}

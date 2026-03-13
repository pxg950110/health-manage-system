/**
 * 日期工具函数
 */

/**
 * 格式化日期
 * @param date 日期对象、时间戳或日期字符串
 * @param format 格式化模板，默认 'YYYY-MM-DD'
 * @returns 格式化后的日期字符串
 */
export function formatDate(
  date: Date | string | number | null | undefined,
  format: string = 'YYYY-MM-DD'
): string {
  if (!date) return ''

  const d = typeof date === 'string' || typeof date === 'number'
    ? new Date(date)
    : date

  if (isNaN(d.getTime())) return ''

  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  const seconds = String(d.getSeconds()).padStart(2, '0')

  return format
    .replace('YYYY', String(year))
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hours)
    .replace('mm', minutes)
    .replace('ss', seconds)
}

/**
 * 格式化时间
 * @param date 日期对象、时间戳或日期字符串
 * @param format 格式化模板，默认 'HH:mm:ss'
 * @returns 格式化后的时间字符串
 */
export function formatTime(
  date: Date | string | number | null | undefined,
  format: string = 'HH:mm:ss'
): string {
  return formatDate(date, format)
}

/**
 * 格式化日期时间
 * @param date 日期对象、时间戳或日期字符串
 * @returns 格式化后的日期时间字符串 'YYYY-MM-DD HH:mm:ss'
 */
export function formatDateTime(
  date: Date | string | number | null | undefined
): string {
  return formatDate(date, 'YYYY-MM-DD HH:mm:ss')
}

/**
 * 获取相对时间描述
 * @param date 日期对象、时间戳或日期字符串
 * @param baseDate 基准日期，默认为当前时间
 * @returns 相对时间描述，如 '3天前'、'2小时后'
 */
export function getRelativeTime(
  date: Date | string | number | null | undefined,
  baseDate: Date = new Date()
): string {
  if (!date) return ''

  const target = typeof date === 'string' || typeof date === 'number'
    ? new Date(date)
    : date

  if (isNaN(target.getTime())) return ''

  const diff = target.getTime() - baseDate.getTime()
  const absDiff = Math.abs(diff)
  const isPast = diff < 0

  const minute = 60 * 1000
  const hour = 60 * minute
  const day = 24 * hour
  const week = 7 * day
  const month = 30 * day
  const year = 365 * day

  let value: number
  let unit: string

  if (absDiff < minute) {
    value = Math.floor(absDiff / 1000)
    unit = '秒'
  } else if (absDiff < hour) {
    value = Math.floor(absDiff / minute)
    unit = '分钟'
  } else if (absDiff < day) {
    value = Math.floor(absDiff / hour)
    unit = '小时'
  } else if (absDiff < week) {
    value = Math.floor(absDiff / day)
    unit = '天'
  } else if (absDiff < month) {
    value = Math.floor(absDiff / week)
    unit = '周'
  } else if (absDiff < year) {
    value = Math.floor(absDiff / month)
    unit = '个月'
  } else {
    value = Math.floor(absDiff / year)
    unit = '年'
  }

  return isPast ? `${value}${unit}前` : `${value}${unit}后`
}

/**
 * 获取友好的日期显示
 * @param date 日期对象、时间戳或日期字符串
 * @returns 友好的日期显示，如 '今天 14:30'、'昨天 09:15'、'2024-01-15'
 */
export function getFriendlyDate(
  date: Date | string | number | null | undefined
): string {
  if (!date) return ''

  const target = typeof date === 'string' || typeof date === 'number'
    ? new Date(date)
    : date

  if (isNaN(target.getTime())) return ''

  const now = new Date()
  const today = new Date(now.getFullYear(), now.getMonth(), now.getDate())
  const targetDay = new Date(target.getFullYear(), target.getMonth(), target.getDate())

  const diffDays = Math.floor((targetDay.getTime() - today.getTime()) / (24 * 60 * 60 * 1000))

  const time = formatDate(target, 'HH:mm')

  if (diffDays === 0) {
    return `今天 ${time}`
  } else if (diffDays === -1) {
    return `昨天 ${time}`
  } else if (diffDays === 1) {
    return `明天 ${time}`
  } else if (diffDays > -7 && diffDays < 7) {
    const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
    return `${weekdays[target.getDay()]} ${time}`
  } else {
    return formatDate(target, 'YYYY-MM-DD')
  }
}

/**
 * 计算年龄（基于出生日期）
 * @param birthDate 出生日期
 * @param baseDate 基准日期，默认为当前日期
 * @returns 年龄（周岁）
 */
export function calculateAge(
  birthDate: Date | string | number,
  baseDate: Date = new Date()
): number {
  const birth = typeof birthDate === 'string' || typeof birthDate === 'number'
    ? new Date(birthDate)
    : birthDate

  if (isNaN(birth.getTime())) return 0

  let age = baseDate.getFullYear() - birth.getFullYear()
  const monthDiff = baseDate.getMonth() - birth.getMonth()

  if (monthDiff < 0 || (monthDiff === 0 && baseDate.getDate() < birth.getDate())) {
    age--
  }

  return Math.max(0, age)
}

/**
 * 判断是否为今天
 * @param date 日期对象、时间戳或日期字符串
 * @returns 是否为今天
 */
export function isToday(date: Date | string | number): boolean {
  const target = typeof date === 'string' || typeof date === 'number'
    ? new Date(date)
    : date

  const today = new Date()

  return (
    target.getFullYear() === today.getFullYear() &&
    target.getMonth() === today.getMonth() &&
    target.getDate() === today.getDate()
  )
}

/**
 * 获取日期范围
 * @param type 范围类型
 * @returns 日期范围 [开始日期, 结束日期]
 */
export function getDateRange(
  type: 'today' | 'yesterday' | 'week' | 'month' | 'year' | 'lastWeek' | 'lastMonth' | 'lastYear'
): [Date, Date] {
  const now = new Date()
  const today = new Date(now.getFullYear(), now.getMonth(), now.getDate())
  let start: Date
  let end: Date

  switch (type) {
    case 'today':
      start = today
      end = new Date(today.getTime() + 24 * 60 * 60 * 1000 - 1)
      break
    case 'yesterday':
      start = new Date(today.getTime() - 24 * 60 * 60 * 1000)
      end = new Date(today.getTime() - 1)
      break
    case 'week':
      start = new Date(today)
      start.setDate(today.getDate() - today.getDay())
      end = new Date(start)
      end.setDate(start.getDate() + 7)
      break
    case 'month':
      start = new Date(now.getFullYear(), now.getMonth(), 1)
      end = new Date(now.getFullYear(), now.getMonth() + 1, 0, 23, 59, 59)
      break
    case 'year':
      start = new Date(now.getFullYear(), 0, 1)
      end = new Date(now.getFullYear(), 11, 31, 23, 59, 59)
      break
    case 'lastWeek':
      start = new Date(today)
      start.setDate(today.getDate() - today.getDay() - 7)
      end = new Date(start)
      end.setDate(start.getDate() + 6)
      break
    case 'lastMonth':
      start = new Date(now.getFullYear(), now.getMonth() - 1, 1)
      end = new Date(now.getFullYear(), now.getMonth(), 0, 23, 59, 59)
      break
    case 'lastYear':
      start = new Date(now.getFullYear() - 1, 0, 1)
      end = new Date(now.getFullYear() - 1, 11, 31, 23, 59, 59)
      break
    default:
      start = today
      end = now
  }

  return [start, end]
}

/**
 * 解析日期字符串
 * @param dateStr 日期字符串
 * @returns 日期对象，解析失败返回null
 */
export function parseDate(dateStr: string): Date | null {
  const date = new Date(dateStr)
  return isNaN(date.getTime()) ? null : date
}

/**
 * 添加天数
 * @param date 日期对象
 * @param days 要添加的天数
 * @returns 新的日期对象
 */
export function addDays(date: Date, days: number): Date {
  const result = new Date(date)
  result.setDate(result.getDate() + days)
  return result
}

/**
 * 添加月数
 * @param date 日期对象
 * @param months 要添加的月数
 * @returns 新的日期对象
 */
export function addMonths(date: Date, months: number): Date {
  const result = new Date(date)
  result.setMonth(result.getMonth() + months)
  return result
}

/**
 * 添加年数
 * @param date 日期对象
 * @param years 要添加的年数
 * @returns 新的日期对象
 */
export function addYears(date: Date, years: number): Date {
  const result = new Date(date)
  result.setFullYear(result.getFullYear() + years)
  return result
}

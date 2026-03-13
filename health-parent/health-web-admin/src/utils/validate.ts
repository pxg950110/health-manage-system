/**
 * 表单验证工具函数
 */

/**
 * 手机号验证
 * @param phone 手机号
 * @returns 是否有效
 */
export function isValidPhone(phone: string): boolean {
  const phoneRegex = /^1[3-9]\d{9}$/
  return phoneRegex.test(phone)
}

/**
 * 固定电话验证
 * @param landline 固定电话
 * @returns 是否有效
 */
export function isValidLandline(landline: string): boolean {
  // 支持格式：区号-号码，如 010-12345678
  const landlineRegex = /^(0\d{2,3}-?)?\d{7,8}$/
  return landlineRegex.test(landline)
}

/**
 * 身份证号验证
 * @param idCard 身份证号
 * @returns 是否有效
 */
export function isValidIdCard(idCard: string): boolean {
  // 18位身份证号
  const idCardRegex18 = /^[1-9]\d{5}(18|19|20)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}[\dXx]$/
  // 15位身份证号
  const idCardRegex15 = /^[1-9]\d{5}\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}$/

  if (idCardRegex18.test(idCard)) {
    // 验证校验位
    return verifyIdCardCheckCode(idCard)
  }

  return idCardRegex15.test(idCard)
}

/**
 * 验证身份证校验位
 * @param idCard 18位身份证号
 * @returns 校验位是否正确
 */
function verifyIdCardCheckCode(idCard: string): boolean {
  if (idCard.length !== 18) return false

  const weights = [7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2]
  const checkCodes = ['1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2']

  let sum = 0
  for (let i = 0; i < 17; i++) {
    sum += parseInt(idCard[i]) * weights[i]
  }

  const checkCode = checkCodes[sum % 11]
  return checkCode === idCard[17].toUpperCase()
}

/**
 * 从身份证号提取出生日期
 * @param idCard 身份证号
 * @returns 出生日期字符串 YYYY-MM-DD，无效返回 null
 */
export function getBirthDateFromIdCard(idCard: string): string | null {
  if (!isValidIdCard(idCard)) return null

  let year: string
  let month: string
  let day: string

  if (idCard.length === 18) {
    year = idCard.substring(6, 10)
    month = idCard.substring(10, 12)
    day = idCard.substring(12, 14)
  } else {
    year = '19' + idCard.substring(6, 8)
    month = idCard.substring(8, 10)
    day = idCard.substring(10, 12)
  }

  return `${year}-${month}-${day}`
}

/**
 * 从身份证号提取性别
 * @param idCard 身份证号
 * @returns 性别 'male' | 'female' | null
 */
export function getGenderFromIdCard(idCard: string): 'male' | 'female' | null {
  if (!isValidIdCard(idCard)) return null

  let genderCode: string

  if (idCard.length === 18) {
    genderCode = idCard[16]
  } else {
    genderCode = idCard[14]
  }

  return parseInt(genderCode) % 2 === 1 ? 'male' : 'female'
}

/**
 * 邮箱验证
 * @param email 邮箱地址
 * @returns 是否有效
 */
export function isValidEmail(email: string): boolean {
  const emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/
  return emailRegex.test(email)
}

/**
 * 密码强度验证
 * @param password 密码
 * @returns 强度等级 0-4
 */
export function getPasswordStrength(password: string): number {
  let strength = 0

  if (!password) return 0

  // 长度检查
  if (password.length >= 8) strength++
  if (password.length >= 12) strength++

  // 包含小写字母
  if (/[a-z]/.test(password)) strength++

  // 包含大写字母
  if (/[A-Z]/.test(password)) strength++

  // 包含数字
  if (/\d/.test(password)) strength++

  // 包含特殊字符
  if (/[^a-zA-Z0-9]/.test(password)) strength++

  return Math.min(strength, 4)
}

/**
 * 密码强度描述
 * @param password 密码
 * @returns 强度描述
 */
export function getPasswordStrengthLabel(password: string): string {
  const strength = getPasswordStrength(password)
  const labels = ['非常弱', '弱', '中等', '强', '非常强']
  return labels[strength]
}

/**
 * 密码是否符合基本要求
 * @param password 密码
 * @param minLength 最小长度，默认 6
 * @returns 是否符合
 */
export function isValidPassword(password: string, minLength: number = 6): boolean {
  return password && password.length >= minLength
}

/**
 * URL 验证
 * @param url URL地址
 * @returns 是否有效
 */
export function isValidUrl(url: string): boolean {
  try {
    new URL(url)
    return true
  } catch {
    return false
  }
}

/**
 * IP 地址验证
 * @param ip IP地址
 * @returns 是否有效
 */
export function isValidIP(ip: string): boolean {
  const ipRegex = /^(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$/
  return ipRegex.test(ip)
}

/**
 * IPv6 地址验证
 * @param ip IPv6地址
 * @returns 是否有效
 */
export function isValidIPv6(ip: string): boolean {
  const ipv6Regex = /^(?:[0-9a-fA-F]{1,4}:){7}[0-9a-fA-F]{1,4}$|^::(?:[0-9a-fA-F]{1,4}:){0,6}[0-9a-fA-F]{1,4}$|^(?:[0-9a-fA-F]{1,4}:){1,7}:$|^(?:[0-9a-fA-F]{1,4}:){0,6}::$/
  return ipv6Regex.test(ip)
}

/**
 * 邮政编码验证
 * @param postalCode 邮政编码
 * @returns 是否有效
 */
export function isValidPostalCode(postalCode: string): boolean {
  const postalCodeRegex = /^[1-9]\d{5}$/
  return postalCodeRegex.test(postalCode)
}

/**
 * 车牌号验证
 * @param plateNumber 车牌号
 * @returns 是否有效
 */
export function isValidPlateNumber(plateNumber: string): boolean {
  // 普通车牌号
  const normalPlateRegex = /^[京津沪渝冀豫云辽黑湘皖鲁新苏浙赣鄂桂甘晋蒙陕吉闽贵粤青藏川宁琼使领][A-HJ-NP-Z][A-HJ-NP-Z0-9]{5}$/
  // 新能源车牌号
  const newEnergyPlateRegex = /^[京津沪渝冀豫云辽黑湘皖鲁新苏浙赣鄂桂甘晋蒙陕吉闽贵粤青藏川宁琼使领][A-HJ-NP-Z](?:[0-9]{5}[DF]|[DF][A-HJ-NP-Z0-9]{4})$/

  return normalPlateRegex.test(plateNumber) || newEnergyPlateRegex.test(plateNumber)
}

/**
 * 银行卡号验证
 * @param cardNumber 银行卡号
 * @returns 是否有效
 */
export function isValidBankCard(cardNumber: string): boolean {
  // 去除空格
  const cleaned = cardNumber.replace(/\s/g, '')

  // 长度检查
  if (cleaned.length < 13 || cleaned.length > 19) return false

  // 使用 Luhn 算法验证
  return luhnCheck(cleaned)
}

/**
 * Luhn 算法验证
 * @param number 数字字符串
 * @returns 是否有效
 */
function luhnCheck(number: string): boolean {
  let sum = 0
  let isEven = false

  for (let i = number.length - 1; i >= 0; i--) {
    let digit = parseInt(number[i])

    if (isEven) {
      digit *= 2
      if (digit > 9) digit -= 9
    }

    sum += digit
    isEven = !isEven
  }

  return sum % 10 === 0
}

/**
 * 年龄验证
 * @param age 年龄
 * @param minAge 最小年龄，默认 0
 * @param maxAge 最大年龄，默认 150
 * @returns 是否有效
 */
export function isValidAge(age: number | string, minAge: number = 0, maxAge: number = 150): boolean {
  const numAge = typeof age === 'string' ? parseInt(age) : age
  return !isNaN(numAge) && numAge >= minAge && numAge <= maxAge
}

/**
 * 金额验证
 * @param amount 金额
 * @param allowNegative 是否允许负数，默认 false
 * @returns 是否有效
 */
export function isValidAmount(amount: string | number, allowNegative: boolean = false): boolean {
  const amountStr = String(amount).trim()

  if (allowNegative) {
    return /^-?\d+(\.\d{1,2})?$/.test(amountStr)
  }

  return /^\d+(\.\d{1,2})?$/.test(amountStr)
}

/**
 * 数字范围验证
 * @param value 值
 * @param min 最小值
 * @param max 最大值
 * @returns 是否在范围内
 */
export function isInRange(value: number | string, min: number, max: number): boolean {
  const num = typeof value === 'string' ? parseFloat(value) : value
  return !isNaN(num) && num >= min && num <= max
}

/**
 * 字符串长度验证
 * @param str 字符串
 * @param minLength 最小长度
 * @param maxLength 最大长度
 * @returns 是否符合长度要求
 */
export function isValidLength(str: string, minLength: number, maxLength: number): boolean {
  return str.length >= minLength && str.length <= maxLength
}

/**
 * 必填验证
 * @param value 值
 * @returns 是否有值
 */
export function isRequired(value: any): boolean {
  if (value === null || value === undefined) return false
  if (typeof value === 'string') return value.trim().length > 0
  if (Array.isArray(value)) return value.length > 0
  return true
}

/**
 * 正则表达式验证
 * @param value 值
 * @param pattern 正则表达式或模式字符串
 * @returns 是否匹配
 */
export function isPattern(value: string, pattern: RegExp | string): boolean {
  const regex = typeof pattern === 'string' ? new RegExp(pattern) : pattern
  return regex.test(value)
}

/**
 * 中文姓名验证
 * @param name 姓名
 * @returns 是否有效
 */
export function isValidChineseName(name: string): boolean {
  const nameRegex = /^[\u4e00-\u9fa5]{2,10}$/
  return nameRegex.test(name)
}

/**
 * 用户名验证（字母、数字、下划线，4-20位）
 * @param username 用户名
 * @returns 是否有效
 */
export function isValidUsername(username: string): boolean {
  const usernameRegex = /^[a-zA-Z0-9_]{4,20}$/
  return usernameRegex.test(username)
}

/**
 * QQ号验证
 * @param qq QQ号
 * @returns 是否有效
 */
export function isValidQQ(qq: string): boolean {
  const qqRegex = /^[1-9]\d{4,10}$/
  return qqRegex.test(qq)
}

/**
 * 微信号验证
 * @param wechatId 微信号
 * @returns 是否有效
 */
export function isValidWechatId(wechatId: string): boolean {
  const wechatIdRegex = /^[a-zA-Z][-_a-zA-Z0-9]{5,19}$/
  return wechatIdRegex.test(wechatId)
}

/**
 * 社会统一信用代码验证
 * @param code 代码
 * @returns 是否有效
 */
export function isValidSocialCreditCode(code: string): boolean {
  const codeRegex = /^[0-9A-HJ-NPQRTUWXY]{2}\d{6}[0-9A-HJ-NPQRTUWXY]{10}$/
  if (!codeRegex.test(code)) return false

  // 校验码验证
  const weights = [1, 3, 9, 27, 19, 26, 16, 17, 20, 29, 25, 13, 8, 24, 10, 30, 28]
  const chars = '0123456789ABCDEFGHJKLMNPQRTUWXY'
  const checkCodes = ['0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'J', 'K', 'L', 'M', 'N', 'P', 'Q', 'R', 'T', 'U', 'W', 'X', 'Y']

  let sum = 0
  for (let i = 0; i < 17; i++) {
    const char = code[i]
    const index = chars.indexOf(char)
    sum += index * weights[i]
  }

  const checkCode = checkCodes[31 - (sum % 31)]
  return checkCode === code[17]
}

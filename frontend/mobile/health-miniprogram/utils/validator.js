// utils/validator.js

/**
 * 验证手机号
 */
function isPhone(value) {
  return /^1[3-9]\d{9}$/.test(value)
}

/**
 * 验证身份证号
 */
function isIdCard(value) {
  return /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/.test(value)
}

/**
 * 验证邮箱
 */
function isEmail(value) {
  return /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(value)
}

/**
 * 验证是否为空
 */
function isEmpty(value) {
  return value === null || value === undefined || value === '' || 
         (Array.isArray(value) && value.length === 0) ||
         (typeof value === 'object' && Object.keys(value).length === 0)
}

/**
 * 验证数字范围
 */
function isInRange(value, min, max) {
  const num = Number(value)
  return !isNaN(num) && num >= min && num <= max
}

/**
 * 验证血压值
 */
function validateBloodPressure(systolic, diastolic) {
  const errors = []
  
  if (!systolic || !diastolic) {
    errors.push('请输入血压值')
    return { valid: false, errors }
  }
  
  const sys = parseInt(systolic)
  const dia = parseInt(diastolic)
  
  if (sys < 60 || sys > 250) {
    errors.push('收缩压应在60-250之间')
  }
  
  if (dia < 40 || dia > 150) {
    errors.push('舒张压应在40-150之间')
  }
  
  if (sys <= dia) {
    errors.push('收缩压应大于舒张压')
  }
  
  return {
    valid: errors.length === 0,
    errors
  }
}

/**
 * 验证血糖值
 */
function validateBloodSugar(value) {
  const errors = []
  const num = parseFloat(value)
  
  if (!value) {
    errors.push('请输入血糖值')
    return { valid: false, errors }
  }
  
  if (isNaN(num)) {
    errors.push('请输入有效的数字')
  } else if (num < 1.0 || num > 35.0) {
    errors.push('血糖值应在1.0-35.0之间')
  }
  
  return {
    valid: errors.length === 0,
    errors
  }
}

/**
 * 验证体重
 */
function validateWeight(value) {
  const errors = []
  const num = parseFloat(value)
  
  if (!value) {
    return { valid: true, errors: [] }
  }
  
  if (isNaN(num)) {
    errors.push('请输入有效的数字')
  } else if (num < 20 || num > 300) {
    errors.push('体重应在20-300kg之间')
  }
  
  return {
    valid: errors.length === 0,
    errors
  }
}

/**
 * 验证心率
 */
function validateHeartRate(value) {
  const errors = []
  const num = parseInt(value)
  
  if (!value) {
    return { valid: true, errors: [] }
  }
  
  if (isNaN(num)) {
    errors.push('请输入有效的数字')
  } else if (num < 30 || num > 200) {
    errors.push('心率应在30-200次/分之间')
  }
  
  return {
    valid: errors.length === 0,
    errors
  }
}

/**
 * 表单验证
 */
function validateForm(rules, data) {
  const errors = {}
  
  for (const field in rules) {
    const rule = rules[field]
    const value = data[field]
    
    // 必填验证
    if (rule.required && isEmpty(value)) {
      errors[field] = rule.message || `${field}不能为空`
      continue
    }
    
    // 其他验证
    if (!isEmpty(value)) {
      if (rule.validator && typeof rule.validator === 'function') {
        const result = rule.validator(value, data)
        if (result !== true) {
          errors[field] = result
        }
      }
    }
  }
  
  return {
    valid: Object.keys(errors).length === 0,
    errors
  }
}

module.exports = {
  isPhone,
  isIdCard,
  isEmail,
  isEmpty,
  isInRange,
  validateBloodPressure,
  validateBloodSugar,
  validateWeight,
  validateHeartRate,
  validateForm
}

/**
 * 心血管风险评估计算工具
 * 基于《中国心血管病预防指南》的风险评估模型
 */

/**
 * 风险因素数据接口
 */
export interface RiskFactors {
  age: number                    // 年龄（岁）
  gender: 'male' | 'female'      // 性别
  smoking: boolean               // 是否吸烟
  diabetes: boolean              // 是否患有糖尿病
  totalCholesterol: number       // 总胆固醇（mmol/L）
  hdlCholesterol: number         // HDL胆固醇（mmol/L）
  systolicPressure: number       // 收缩压（mmHg）
  hasCVD?: boolean               // 是否已患心血管疾病
}

/**
 * 风险评估结果接口
 */
export interface RiskAssessment {
  riskScore: number              // 风险评分
  riskLevel: RiskLevel           // 风险等级
  tenYearRisk: number            // 10年心血管风险（%）
  riskFactors: RiskFactorAnalysis[] // 风险因素分析
  recommendations: Recommendation[] // 干预建议
}

/**
 * 风险等级枚举
 */
export enum RiskLevel {
  LOW = 'low',                   // 低危
  MODERATE = 'moderate',         // 中危
  HIGH = 'high',                 // 高危
  VERY_HIGH = 'very_high'        // 很高危
}

/**
 * 风险等级中文映射
 */
export const RiskLevelLabels: Record<RiskLevel, string> = {
  [RiskLevel.LOW]: '低危',
  [RiskLevel.MODERATE]: '中危',
  [RiskLevel.HIGH]: '高危',
  [RiskLevel.VERY_HIGH]: '很高危'
}

/**
 * 风险等级颜色映射
 */
export const RiskLevelColors: Record<RiskLevel, string> = {
  [RiskLevel.LOW]: '#52c41a',      // 绿色
  [RiskLevel.MODERATE]: '#faad14', // 黄色
  [RiskLevel.HIGH]: '#ff7a45',     // 橙色
  [RiskLevel.VERY_HIGH]: '#f5222d' // 红色
}

/**
 * 风险因素分析接口
 */
export interface RiskFactorAnalysis {
  factor: string                 // 风险因素名称
  value: string | number | boolean // 实际值
  normalRange: string            // 正常范围
  isAbnormal: boolean            // 是否异常
  severity: 'normal' | 'mild' | 'moderate' | 'severe' // 严重程度
  score: number                  // 该因素的评分
}

/**
 * 干预建议接口
 */
export interface Recommendation {
  category: 'lifestyle' | 'medication' | 'monitoring' | 'specialist' // 建议类别
  priority: 'high' | 'medium' | 'low'  // 优先级
  title: string                  // 建议标题
  content: string                // 建议内容
  actionable: boolean            // 是否可执行
}

/**
 * 中国心血管风险评分系数
 * 基于China-PAR模型的简化版本
 */
const RISK_COEFFICIENTS = {
  male: {
    age: 0.063,
    totalCholesterol: 0.145,
    hdlCholesterol: -0.254,
    systolicPressure: 0.018,
    smoking: 0.512,
    diabetes: 0.689,
    baselineMean: 24.1,
    baselineSurvival: 0.9489
  },
  female: {
    age: 0.059,
    totalCholesterol: 0.121,
    hdlCholesterol: -0.289,
    systolicPressure: 0.016,
    smoking: 0.456,
    diabetes: 0.621,
    baselineMean: 21.3,
    baselineSurvival: 0.9612
  }
}

/**
 * 计算心血管风险评分
 */
export function calculateRiskScore(factors: RiskFactors): number {
  const coeffs = factors.gender === 'male' ? RISK_COEFFICIENTS.male : RISK_COEFFICIENTS.female
  
  // 计算加权评分
  let score = 0
  score += coeffs.age * factors.age
  score += coeffs.totalCholesterol * factors.totalCholesterol
  score += coeffs.hdlCholesterol * factors.hdlCholesterol
  score += coeffs.systolicPressure * (factors.systolicPressure - 120)
  if (factors.smoking) score += coeffs.smoking
  if (factors.diabetes) score += coeffs.diabetes
  
  // 标准化评分
  score = (score - coeffs.baselineMean) * 0.1
  
  return Math.max(0, Math.round(score * 10) / 10)
}

/**
 * 计算10年心血管风险百分比
 */
export function calculateTenYearRisk(factors: RiskFactors, score: number): number {
  const coeffs = factors.gender === 'male' ? RISK_COEFFICIENTS.male : RISK_COEFFICIENTS.female
  
  // 使用Weibull生存模型计算风险
  const risk = 1 - Math.pow(coeffs.baselineSurvival, Math.exp(score / 10))
  
  // 转换为百分比
  const riskPercentage = risk * 100
  
  return Math.min(99, Math.max(1, Math.round(riskPercentage * 10) / 10))
}

/**
 * 确定风险等级
 */
export function determineRiskLevel(tenYearRisk: number, hasCVD: boolean = false): RiskLevel {
  // 已患心血管疾病，直接判定为很高危
  if (hasCVD) {
    return RiskLevel.VERY_HIGH
  }
  
  // 根据风险百分比分层
  if (tenYearRisk < 5) {
    return RiskLevel.LOW
  } else if (tenYearRisk >= 5 && tenYearRisk < 10) {
    return RiskLevel.MODERATE
  } else if (tenYearRisk >= 10 && tenYearRisk < 20) {
    return RiskLevel.HIGH
  } else {
    return RiskLevel.VERY_HIGH
  }
}

/**
 * 分析各个风险因素
 */
export function analyzeRiskFactors(factors: RiskFactors): RiskFactorAnalysis[] {
  const analyses: RiskFactorAnalysis[] = []
  
  // 年龄分析
  analyses.push({
    factor: '年龄',
    value: `${factors.age}岁`,
    normalRange: '<55岁',
    isAbnormal: factors.age >= 55,
    severity: factors.age >= 65 ? 'severe' : factors.age >= 55 ? 'moderate' : 'normal',
    score: factors.age >= 65 ? 3 : factors.age >= 55 ? 2 : 0
  })
  
  // 性别分析（男性风险略高）
  analyses.push({
    factor: '性别',
    value: factors.gender === 'male' ? '男' : '女',
    normalRange: '-',
    isAbnormal: factors.gender === 'male',
    severity: 'mild',
    score: factors.gender === 'male' ? 1 : 0
  })
  
  // 吸烟状态分析
  analyses.push({
    factor: '吸烟',
    value: factors.smoking ? '是' : '否',
    normalRange: '不吸烟',
    isAbnormal: factors.smoking,
    severity: factors.smoking ? 'severe' : 'normal',
    score: factors.smoking ? 3 : 0
  })
  
  // 糖尿病分析
  analyses.push({
    factor: '糖尿病',
    value: factors.diabetes ? '是' : '否',
    normalRange: '无',
    isAbnormal: factors.diabetes,
    severity: factors.diabetes ? 'severe' : 'normal',
    score: factors.diabetes ? 4 : 0
  })
  
  // 总胆固醇分析
  const tcLevel = getCholesterolLevel(factors.totalCholesterol, 'total')
  analyses.push({
    factor: '总胆固醇',
    value: `${factors.totalCholesterol} mmol/L`,
    normalRange: '<5.2 mmol/L',
    isAbnormal: factors.totalCholesterol >= 5.2,
    severity: tcLevel,
    score: tcLevel === 'severe' ? 3 : tcLevel === 'moderate' ? 2 : tcLevel === 'mild' ? 1 : 0
  })
  
  // HDL胆固醇分析（HDL低是风险）
  const hdlLevel = getHDLLevel(factors.hdlCholesterol)
  analyses.push({
    factor: 'HDL胆固醇',
    value: `${factors.hdlCholesterol} mmol/L`,
    normalRange: '≥1.0 mmol/L',
    isAbnormal: factors.hdlCholesterol < 1.0,
    severity: hdlLevel,
    score: hdlLevel === 'severe' ? 2 : hdlLevel === 'moderate' ? 1 : 0
  })
  
  // 收缩压分析
  const bpLevel = getBloodPressureLevel(factors.systolicPressure)
  analyses.push({
    factor: '收缩压',
    value: `${factors.systolicPressure} mmHg`,
    normalRange: '<120 mmHg',
    isAbnormal: factors.systolicPressure >= 120,
    severity: bpLevel,
    score: bpLevel === 'severe' ? 4 : bpLevel === 'moderate' ? 3 : bpLevel === 'mild' ? 2 : 0
  })
  
  return analyses
}

/**
 * 获取胆固醇水平等级
 */
function getCholesterolLevel(value: number, type: 'total' | 'ldl'): 'normal' | 'mild' | 'moderate' | 'severe' {
  if (type === 'total') {
    if (value < 5.2) return 'normal'
    if (value < 6.2) return 'mild'
    if (value < 7.2) return 'moderate'
    return 'severe'
  }
  return 'normal'
}

/**
 * 获取HDL胆固醇水平等级
 */
function getHDLLevel(value: number): 'normal' | 'mild' | 'moderate' | 'severe' {
  if (value >= 1.0) return 'normal'
  if (value >= 0.9) return 'mild'
  if (value >= 0.8) return 'moderate'
  return 'severe'
}

/**
 * 获取血压水平等级
 */
function getBloodPressureLevel(systolic: number): 'normal' | 'mild' | 'moderate' | 'severe' {
  if (systolic < 120) return 'normal'
  if (systolic < 140) return 'mild'
  if (systolic < 160) return 'moderate'
  return 'severe'
}

/**
 * 生成干预建议
 */
export function generateRecommendations(
  factors: RiskFactors,
  riskLevel: RiskLevel,
  riskFactors: RiskFactorAnalysis[]
): Recommendation[] {
  const recommendations: Recommendation[] = []
  
  // 基础生活方式建议
  recommendations.push({
    category: 'lifestyle',
    priority: 'high',
    title: '健康饮食',
    content: '采用DASH饮食或地中海饮食，减少钠盐摄入（<6g/日），增加蔬果、全谷物摄入',
    actionable: true
  })
  
  recommendations.push({
    category: 'lifestyle',
    priority: 'high',
    title: '规律运动',
    content: '每周至少150分钟中等强度有氧运动，如快走、游泳、骑自行车',
    actionable: true
  })
  
  recommendations.push({
    category: 'lifestyle',
    priority: 'high',
    title: '体重管理',
    content: '维持BMI在18.5-23.9之间，男性腰围<90cm，女性腰围<85cm',
    actionable: true
  })
  
  // 吸烟者特殊建议
  if (factors.smoking) {
    recommendations.push({
      category: 'lifestyle',
      priority: 'high',
      title: '戒烟',
      content: '立即戒烟，可寻求戒烟门诊帮助。戒烟后心血管风险在1年内明显下降',
      actionable: true
    })
  }
  
  // 血压异常建议
  if (factors.systolicPressure >= 140) {
    recommendations.push({
      category: 'medication',
      priority: 'high',
      title: '降压治疗',
      content: '血压≥140/90mmHg，建议启动降压药物治疗。目标血压<130/80mmHg',
      actionable: true
    })
  } else if (factors.systolicPressure >= 120) {
    recommendations.push({
      category: 'lifestyle',
      priority: 'medium',
      title: '血压管理',
      content: '血压偏高，需通过生活方式干预降低血压',
      actionable: true
    })
  }
  
  // 糖尿病建议
  if (factors.diabetes) {
    recommendations.push({
      category: 'medication',
      priority: 'high',
      title: '糖尿病管理',
      content: '严格控制血糖，HbA1c目标<7%。建议使用具有心血管保护作用的降糖药物',
      actionable: true
    })
    
    recommendations.push({
      category: 'monitoring',
      priority: 'medium',
      title: '血糖监测',
      content: '定期监测血糖、HbA1c，每3个月复查一次',
      actionable: true
    })
  }
  
  // 血脂异常建议
  if (factors.totalCholesterol >= 5.2 || factors.hdlCholesterol < 1.0) {
    const targetLDL = riskLevel === RiskLevel.VERY_HIGH ? '<1.4' : 
                      riskLevel === RiskLevel.HIGH ? '<1.8' : 
                      riskLevel === RiskLevel.MODERATE ? '<2.6' : '<3.0'
    
    recommendations.push({
      category: 'medication',
      priority: riskLevel === RiskLevel.HIGH || riskLevel === RiskLevel.VERY_HIGH ? 'high' : 'medium',
      title: '调脂治疗',
      content: `LDL-C目标${targetLDL} mmol/L。如生活方式干预3个月仍未达标，建议启动他汀类药物治疗`,
      actionable: true
    })
  }
  
  // 根据风险等级的监测建议
  if (riskLevel === RiskLevel.LOW) {
    recommendations.push({
      category: 'monitoring',
      priority: 'low',
      title: '定期体检',
      content: '每1-2年进行一次心血管风险评估，监测血压、血脂、血糖',
      actionable: true
    })
  } else if (riskLevel === RiskLevel.MODERATE) {
    recommendations.push({
      category: 'monitoring',
      priority: 'medium',
      title: '定期监测',
      content: '每6-12个月复查血压、血脂、血糖，每年进行心血管风险评估',
      actionable: true
    })
  } else if (riskLevel === RiskLevel.HIGH) {
    recommendations.push({
      category: 'specialist',
      priority: 'high',
      title: '专科就诊',
      content: '建议心内科就诊，进行全面心血管评估，必要时进行冠状动脉CT或造影检查',
      actionable: true
    })
    
    recommendations.push({
      category: 'monitoring',
      priority: 'high',
      title: '密切监测',
      content: '每3-6个月复查，监测血压、血脂、血糖及心电图变化',
      actionable: true
    })
  } else if (riskLevel === RiskLevel.VERY_HIGH) {
    recommendations.push({
      category: 'specialist',
      priority: 'high',
      title: '立即就诊',
      content: '需立即心内科就诊，进行全面心血管评估。已患CVD者需长期规律服药并定期随访',
      actionable: true
    })
    
    recommendations.push({
      category: 'medication',
      priority: 'high',
      title: '二级预防',
      content: '长期服用阿司匹林（或氯吡格雷）、他汀类药物、β受体阻滞剂、ACEI/ARB等',
      actionable: true
    })
    
    recommendations.push({
      category: 'monitoring',
      priority: 'high',
      title: '严密监测',
      content: '每1-3个月复查，监测血压、血脂、血糖、心电图及心脏超声',
      actionable: true
    })
  }
  
  // 年龄相关建议
  if (factors.age >= 65) {
    recommendations.push({
      category: 'specialist',
      priority: 'medium',
      title: '老年综合评估',
      content: '建议进行老年综合评估，关注多重用药、跌倒风险、认知功能等',
      actionable: true
    })
  }
  
  return recommendations
}

/**
 * 完整的心血管风险评估
 */
export function assessCardiovascularRisk(factors: RiskFactors): RiskAssessment {
  // 1. 计算风险评分
  const riskScore = calculateRiskScore(factors)
  
  // 2. 计算10年风险
  const tenYearRisk = calculateTenYearRisk(factors, riskScore)
  
  // 3. 确定风险等级
  const riskLevel = determineRiskLevel(tenYearRisk, factors.hasCVD)
  
  // 4. 分析风险因素
  const riskFactors = analyzeRiskFactors(factors)
  
  // 5. 生成干预建议
  const recommendations = generateRecommendations(factors, riskLevel, riskFactors)
  
  return {
    riskScore,
    riskLevel,
    tenYearRisk,
    riskFactors,
    recommendations
  }
}

/**
 * 获取风险等级的描述文本
 */
export function getRiskLevelDescription(level: RiskLevel): string {
  const descriptions = {
    [RiskLevel.LOW]: '您的心血管风险较低，继续保持健康的生活方式，定期体检即可。',
    [RiskLevel.MODERATE]: '您的心血管风险为中等，需要加强生活方式干预，定期监测相关指标。',
    [RiskLevel.HIGH]: '您的心血管风险较高，建议在医生指导下进行药物干预，并密切监测相关指标。',
    [RiskLevel.VERY_HIGH]: '您的心血管风险很高，需要立即就医，在专科医生指导下进行综合治疗。'
  }
  return descriptions[level]
}

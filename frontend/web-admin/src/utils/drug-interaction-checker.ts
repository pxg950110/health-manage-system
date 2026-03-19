/**
 * 药物相互作用检查工具
 * 基于临床指南和药物数据库的相互作用检测
 */

import {
  AntihypertensiveDrugClass,
  DRUG_CLASS_NAMES,
  type DrugInteraction,
  type AntihypertensiveDrug
} from '@/types/hypertension'

/**
 * 药物分类组合的相互作用规则
 */
const DRUG_CLASS_INTERACTIONS: Record<string, Partial<DrugInteraction>> = {
  // ACEI + ARB
  'acei-arb': {
    severity: 'moderate',
    description: 'ACEI和ARB联合使用可能增加高血钾、肾功能损害的风险',
    recommendation: '不推荐常规联合使用ACEI和ARB，除非有特殊临床需求并在严密监测下',
    reference: '中国高血压防治指南2018'
  },
  
  // ACEI/ARB + 利尿剂（有益）
  'acei-diuretic': {
    severity: 'minor',
    description: 'ACEI与利尿剂联合使用是优选方案，但需监测血钾和肾功能',
    recommendation: '推荐联合使用，但应定期监测血钾、血肌酐',
    reference: '中国高血压防治指南2018'
  },
  'arb-diuretic': {
    severity: 'minor',
    description: 'ARB与利尿剂联合使用是优选方案，但需监测血钾和肾功能',
    recommendation: '推荐联合使用，但应定期监测血钾、血肌酐',
    reference: '中国高血压防治指南2018'
  },
  
  // ACEI/ARB + CCB（有益）
  'acei-ccb': {
    severity: 'minor',
    description: 'ACEI与CCB联合使用是优选方案，协同降压且减少不良反应',
    recommendation: '推荐联合使用，可减少CCB引起的水肿',
    reference: '中国高血压防治指南2018'
  },
  'arb-ccb': {
    severity: 'minor',
    description: 'ARB与CCB联合使用是优选方案，协同降压且减少不良反应',
    recommendation: '推荐联合使用，可减少CCB引起的水肿',
    reference: '中国高血压防治指南2018'
  },
  
  // CCB + 利尿剂
  'ccb-diuretic': {
    severity: 'minor',
    description: 'CCB与利尿剂联合使用可有效降压',
    recommendation: '可用于不能耐受ACEI/ARB的患者',
    reference: '中国高血压防治指南2018'
  },
  
  // β受体阻滞剂 + CCB（非二氢吡啶类）
  'beta_blocker-ccb': {
    severity: 'moderate',
    description: 'β受体阻滞剂与非二氢吡啶类CCB（如维拉帕米、地尔硫卓）合用可能增加心动过缓和房室传导阻滞风险',
    recommendation: '避免β受体阻滞剂与非二氢吡啶类CCB联合使用',
    reference: '药物相互作用数据库'
  },
  
  // ACEI/ARB + β受体阻滞剂
  'acei-beta_blocker': {
    severity: 'minor',
    description: 'ACEI与β受体阻滞剂可联合使用，但降压效果可能不如A+C或A+D方案',
    recommendation: '可用于合并冠心病或心力衰竭的患者',
    reference: '中国高血压防治指南2018'
  },
  
  // 多种利尿剂合用
  'diuretic-diuretic': {
    severity: 'moderate',
    description: '多种利尿剂联合使用可能增加电解质紊乱风险',
    recommendation: '需密切监测电解质，避免过度利尿',
    reference: '临床药理学'
  },
  
  // α受体阻滞剂 + β受体阻滞剂
  'alpha_blocker-beta_blocker': {
    severity: 'moderate',
    description: 'α受体阻滞剂与β受体阻滞剂合用可能增加体位性低血压风险',
    recommendation: '谨慎联合使用，监测血压变化',
    reference: '临床药理学'
  }
}

/**
 * 特殊药物组合的相互作用
 */
const SPECIFIC_DRUG_INTERACTIONS: Record<string, Partial<DrugInteraction>> = {
  // ACEI与钾补充剂
  'acei-potassium': {
    severity: 'major',
    description: 'ACEI与钾补充剂或保钾利尿剂合用可能引起严重高血钾',
    recommendation: '避免合用，或密切监测血钾',
    reference: '药物说明书'
  },
  
  // ARB与钾补充剂
  'arb-potassium': {
    severity: 'major',
    description: 'ARB与钾补充剂或保钾利尿剂合用可能引起严重高血钾',
    recommendation: '避免合用，或密切监测血钾',
    reference: '药物说明书'
  },
  
  // 利尿剂与NSAIDs
  'diuretic-nsaids': {
    severity: 'moderate',
    description: '利尿剂与NSAIDs（如布洛芬、吲哚美辛）合用可能降低降压效果并增加肾功能损害风险',
    recommendation: '如需使用NSAIDs，应监测血压和肾功能',
    reference: '药物相互作用数据库'
  },
  
  // ACEI/ARB与NSAIDs
  'acei-nsaids': {
    severity: 'moderate',
    description: 'ACEI与NSAIDs合用可能降低降压效果并增加肾功能损害风险',
    recommendation: '如需使用NSAIDs，应监测血压和肾功能，短期使用',
    reference: '药物相互作用数据库'
  },
  'arb-nsaids': {
    severity: 'moderate',
    description: 'ARB与NSAIDs合用可能降低降压效果并增加肾功能损害风险',
    recommendation: '如需使用NSAIDs，应监测血压和肾功能，短期使用',
    reference: '药物相互作用数据库'
  }
}

/**
 * 检查两个药物分类之间的相互作用
 */
export function checkDrugClassInteraction(
  class1: AntihypertensiveDrugClass,
  class2: AntihypertensiveDrugClass
): DrugInteraction | null {
  // 相同分类，跳过
  if (class1 === class2) {
    return null
  }
  
  // 生成查找键（两种顺序都检查）
  const key1 = `${class1}-${class2}`
  const key2 = `${class2}-${class1}`
  
  const interaction = DRUG_CLASS_INTERACTIONS[key1] || DRUG_CLASS_INTERACTIONS[key2]
  
  if (!interaction) {
    return null
  }
  
  return {
    drug1: DRUG_CLASS_NAMES[class1],
    drug2: DRUG_CLASS_NAMES[class2],
    severity: interaction.severity || 'minor',
    description: interaction.description || '',
    recommendation: interaction.recommendation || '',
    reference: interaction.reference
  }
}

/**
 * 检查药物列表中所有可能的相互作用
 */
export function checkAllInteractions(
  drugs: AntihypertensiveDrug[]
): DrugInteraction[] {
  const interactions: DrugInteraction[] = []
  
  // 两两检查
  for (let i = 0; i < drugs.length; i++) {
    for (let j = i + 1; j < drugs.length; j++) {
      const interaction = checkDrugClassInteraction(
        drugs[i].drugClass,
        drugs[j].drugClass
      )
      
      if (interaction) {
        // 添加具体药物名称
        interactions.push({
          ...interaction,
          drug1: drugs[i].name,
          drug2: drugs[j].name
        })
      }
    }
  }
  
  return interactions
}

/**
 * 获取相互作用的严重程度权重
 */
export function getInteractionSeverityWeight(severity: DrugInteraction['severity']): number {
  const weights = {
    contraindicated: 100,
    major: 75,
    moderate: 50,
    minor: 25
  }
  return weights[severity] || 0
}

/**
 * 按严重程度排序相互作用
 */
export function sortInteractionsBySeverity(
  interactions: DrugInteraction[]
): DrugInteraction[] {
  return [...interactions].sort((a, b) => {
    return getInteractionSeverityWeight(b.severity) - getInteractionSeverityWeight(a.severity)
  })
}

/**
 * 获取相互作用的严重程度颜色
 */
export function getInteractionSeverityColor(severity: DrugInteraction['severity']): string {
  const colors = {
    contraindicated: '#f5222d',  // 红色
    major: '#fa541c',            // 橙红色
    moderate: '#faad14',         // 黄色
    minor: '#52c41a'             // 绿色
  }
  return colors[severity] || '#909399'
}

/**
 * 获取相互作用的严重程度标签
 */
export function getInteractionSeverityLabel(severity: DrugInteraction['severity']): string {
  const labels = {
    contraindicated: '禁忌',
    major: '严重',
    moderate: '中等',
    minor: '轻微'
  }
  return labels[severity] || '未知'
}

/**
 * 生成相互作用风险提示
 */
export function generateInteractionAlert(
  interactions: DrugInteraction[]
): {
  hasRisk: boolean
  maxSeverity: DrugInteraction['severity'] | null
  summary: string
  details: string[]
} {
  if (interactions.length === 0) {
    return {
      hasRisk: false,
      maxSeverity: null,
      summary: '未发现明显药物相互作用',
      details: []
    }
  }
  
  const sorted = sortInteractionsBySeverity(interactions)
  const maxSeverity = sorted[0].severity
  
  // 生成摘要
  const majorCount = interactions.filter(i => 
    i.severity === 'major' || i.severity === 'contraindicated'
  ).length
  const moderateCount = interactions.filter(i => i.severity === 'moderate').length
  const minorCount = interactions.filter(i => i.severity === 'minor').length
  
  const summaryParts: string[] = []
  if (majorCount > 0) {
    summaryParts.push(`${majorCount}个严重相互作用`)
  }
  if (moderateCount > 0) {
    summaryParts.push(`${moderateCount}个中等相互作用`)
  }
  if (minorCount > 0) {
    summaryParts.push(`${minorCount}个轻微相互作用`)
  }
  
  // 生成详细信息
  const details: string[] = sorted.map(interaction => {
    return `${interaction.drug1} + ${interaction.drug2}：${interaction.description}`
  })
  
  return {
    hasRisk: true,
    maxSeverity,
    summary: `发现${summaryParts.join('，')}`,
    details
  }
}

/**
 * 检查特殊人群用药注意事项
 */
export function checkSpecialPopulation(
  drugs: AntihypertensiveDrug[],
  population: 'elderly' | 'diabetes' | 'kidneyDisease' | 'pregnancy'
): {
  drug: AntihypertensiveDrug
  note: string
}[] {
  const notes: { drug: AntihypertensiveDrug; note: string }[] = []
  
  for (const drug of drugs) {
    const note = drug.specialPopulationNotes?.[population]
    if (note) {
      notes.push({ drug, note })
    }
  }
  
  return notes
}

/**
 * 获取推荐的联合用药方案
 */
export function getRecommendedCombinations(): {
  code: string
  name: string
  description: string
  advantages: string[]
  suitableFor: string[]
}[] {
  return [
    {
      code: 'A+C',
      name: 'ACEI/ARB + CCB',
      description: 'ACEI或ARB与钙通道阻滞剂联合',
      advantages: [
        '协同降压效果好',
        '减少CCB引起的水肿',
        '保护靶器官',
        '代谢中性'
      ],
      suitableFor: [
        '高血压伴糖尿病',
        '高血压伴肾病',
        '高血压伴冠心病',
        '中青年高血压'
      ]
    },
    {
      code: 'A+D',
      name: 'ACEI/ARB + 利尿剂',
      description: 'ACEI或ARB与利尿剂联合',
      advantages: [
        '协同降压效果好',
        '减少新发糖尿病风险',
        '适合老年患者',
        '降低心血管事件'
      ],
      suitableFor: [
        '老年人高血压',
        '盐敏感性高血压',
        '高血压伴心力衰竭',
        '单纯收缩期高血压'
      ]
    },
    {
      code: 'C+D',
      name: 'CCB + 利尿剂',
      description: '钙通道阻滞剂与利尿剂联合',
      advantages: [
        '降压效果强',
        '代谢中性',
        '适合不能耐受ACEI/ARB者'
      ],
      suitableFor: [
        'ACEI/ARB不耐受者',
        '单纯收缩期高血压',
        '老年人高血压'
      ]
    }
  ]
}

/**
 * 评估联合用药方案合理性
 */
export function evaluateCombinationTherapy(
  drugs: AntihypertensiveDrug[]
): {
  score: number  // 0-100分
  level: 'excellent' | 'good' | 'fair' | 'poor'
  comments: string[]
} {
  const comments: string[] = []
  let score = 50  // 基础分
  
  // 检查药物分类
  const classes = drugs.map(d => d.drugClass)
  const uniqueClasses = [...new Set(classes)]
  
  // 单药治疗
  if (uniqueClasses.length === 1) {
    comments.push('当前为单药治疗，如血压未达标可考虑联合用药')
    score += 0
  }
  // 联合用药
  else if (uniqueClasses.length === 2) {
    const class1 = uniqueClasses[0]
    const class2 = uniqueClasses[1]
    
    // 检查是否为优选方案
    const hasACEIorARB = 
      class1 === AntihypertensiveDrugClass.ACEI || 
      class1 === AntihypertensiveDrugClass.ARB ||
      class2 === AntihypertensiveDrugClass.ACEI || 
      class2 === AntihypertensiveDrugClass.ARB
    
    const hasCCB = 
      class1 === AntihypertensiveDrugClass.CCB || 
      class2 === AntihypertensiveDrugClass.CCB
    
    const hasDiuretic = 
      class1 === AntihypertensiveDrugClass.DIURETIC || 
      class2 === AntihypertensiveDrugClass.DIURETIC
    
    // A+C方案
    if (hasACEIorARB && hasCCB) {
      comments.push('A+C联合方案是优选方案，适合大多数高血压患者')
      score += 30
    }
    // A+D方案
    else if (hasACEIorARB && hasDiuretic) {
      comments.push('A+D联合方案是优选方案，适合老年人和心衰患者')
      score += 30
    }
    // C+D方案
    else if (hasCCB && hasDiuretic) {
      comments.push('C+D联合方案适合不能耐受ACEI/ARB的患者')
      score += 20
    }
    // ACEI + ARB（不推荐）
    else if (
      (class1 === AntihypertensiveDrugClass.ACEI && class2 === AntihypertensiveDrugClass.ARB) ||
      (class1 === AntihypertensiveDrugClass.ARB && class2 === AntihypertensiveDrugClass.ACEI)
    ) {
      comments.push('不推荐ACEI和ARB联合使用，可能增加不良反应风险')
      score -= 20
    }
    else {
      comments.push('当前联合方案不是优选方案，建议评估是否有更合适的组合')
      score += 10
    }
  }
  // 三联或更多
  else if (uniqueClasses.length >= 3) {
    comments.push('多药联合治疗，需注意药物相互作用和不良反应')
    score += 15
  }
  
  // 检查相互作用
  const interactions = checkAllInteractions(drugs)
  const majorInteractions = interactions.filter(i => 
    i.severity === 'major' || i.severity === 'contraindicated'
  )
  
  if (majorInteractions.length > 0) {
    comments.push(`存在${majorInteractions.length}个严重药物相互作用，需要调整方案`)
    score -= 30
  }
  
  // 确定等级
  let level: 'excellent' | 'good' | 'fair' | 'poor'
  if (score >= 80) {
    level = 'excellent'
  } else if (score >= 60) {
    level = 'good'
  } else if (score >= 40) {
    level = 'fair'
  } else {
    level = 'poor'
  }
  
  return {
    score: Math.max(0, Math.min(100, score)),
    level,
    comments
  }
}

/**
 * 导出所有工具函数
 */
export default {
  checkDrugClassInteraction,
  checkAllInteractions,
  getInteractionSeverityWeight,
  sortInteractionsBySeverity,
  getInteractionSeverityColor,
  getInteractionSeverityLabel,
  generateInteractionAlert,
  checkSpecialPopulation,
  getRecommendedCombinations,
  evaluateCombinationTherapy
}

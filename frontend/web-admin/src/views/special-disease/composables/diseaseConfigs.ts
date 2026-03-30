/**
 * 专病配置文件 - 5种预置专病配置
 */

export interface IndicatorConfig {
  code: string
  name: string
  unit: string
  normalRange: string
  targetRange: string
  frequency: 'daily' | 'weekly' | 'monthly' | 'quarterly'
}

export interface AssessmentConfig {
  code: string
  name: string
  type: 'scale' | 'select' | 'multi' | 'text'
}

export interface RiskRule {
  indicator: string
  operator: '>' | '<' | '>=' | '<=' | '=='
  value: number
  level: 'low' | 'medium' | 'high' | 'very_high'
}

export interface DiseaseConfig {
  code: string
  name: string
  color: string
  gradient: string
  emoji: string
  apiBase: string
  coreIndicators: IndicatorConfig[]
  assessmentTemplates: AssessmentConfig[]
  riskRules: RiskRule[]
  managementGuidelines?: string
  followUpDefaultFrequency: number
}

// ============================================================
// 2型糖尿病
// ============================================================
const DIABETES: DiseaseConfig = {
  code: 'DIABETES',
  name: '2型糖尿病',
  color: '#EF4444',
  gradient: 'linear-gradient(135deg, #EF4444 0%, #DC2626 100%)',
  emoji: '\u{1FA7A}',
  apiBase: '/management/special-disease',
  coreIndicators: [
    {
      code: 'FBG',
      name: '空腹血糖',
      unit: 'mmol/L',
      normalRange: '3.9-6.1',
      targetRange: '4.4-7.0',
      frequency: 'daily',
    },
    {
      code: 'HBA1C',
      name: '糖化血红蛋白',
      unit: '%',
      normalRange: '4.0-6.0',
      targetRange: '<7.0',
      frequency: 'quarterly',
    },
    {
      code: 'PBG',
      name: '餐后血糖',
      unit: 'mmol/L',
      normalRange: '3.9-7.8',
      targetRange: '<10.0',
      frequency: 'daily',
    },
    {
      code: 'BMI',
      name: '体质指数',
      unit: 'kg/m\u00B2',
      normalRange: '18.5-24.0',
      targetRange: '18.5-24.0',
      frequency: 'monthly',
    },
  ],
  assessmentTemplates: [
    { code: 'DIABETIC_FOOT', name: '糖尿病足筛查', type: 'scale' },
    { code: 'RETINOPATHY', name: '视网膜病变筛查', type: 'select' },
    { code: 'NEPHROPATHY', name: '糖尿病肾病筛查', type: 'scale' },
    { code: 'SELF_MANAGEMENT', name: '自我管理能力评估', type: 'multi' },
  ],
  riskRules: [
    { indicator: 'FBG', operator: '>', value: 11.1, level: 'very_high' },
    { indicator: 'FBG', operator: '>', value: 7.0, level: 'high' },
    { indicator: 'FBG', operator: '>', value: 6.1, level: 'medium' },
    { indicator: 'HBA1C', operator: '>', value: 9.0, level: 'very_high' },
    { indicator: 'HBA1C', operator: '>', value: 7.0, level: 'high' },
    { indicator: 'PBG', operator: '>', value: 13.0, level: 'very_high' },
    { indicator: 'PBG', operator: '>', value: 11.1, level: 'high' },
    { indicator: 'BMI', operator: '>', value: 28, level: 'high' },
  ],
  managementGuidelines: '参照《中国2型糖尿病防治指南》进行规范化管理，定期监测血糖、糖化血红蛋白等指标。',
  followUpDefaultFrequency: 30,
}

// ============================================================
// 原发性高血压
// ============================================================
const HYPERTENSION: DiseaseConfig = {
  code: 'HYPERTENSION',
  name: '原发性高血压',
  color: '#3B82F6',
  gradient: 'linear-gradient(135deg, #3B82F6 0%, #2563EB 100%)',
  emoji: '\u{1FA78}',
  apiBase: '/management/special-disease',
  coreIndicators: [
    {
      code: 'SBP',
      name: '收缩压',
      unit: 'mmHg',
      normalRange: '90-140',
      targetRange: '<140',
      frequency: 'daily',
    },
    {
      code: 'DBP',
      name: '舒张压',
      unit: 'mmHg',
      normalRange: '60-90',
      targetRange: '<90',
      frequency: 'daily',
    },
    {
      code: 'HEART_RATE',
      name: '心率',
      unit: '次/分',
      normalRange: '60-100',
      targetRange: '60-100',
      frequency: 'daily',
    },
  ],
  assessmentTemplates: [
    { code: 'CARDIOVASCULAR_RISK', name: '心血管风险评估', type: 'scale' },
    { code: 'TARGET_ORGAN_DAMAGE', name: '靶器官损害评估', type: 'multi' },
    { code: 'MEDICATION_COMPLIANCE', name: '服药依从性评估', type: 'scale' },
  ],
  riskRules: [
    { indicator: 'SBP', operator: '>=', value: 180, level: 'very_high' },
    { indicator: 'SBP', operator: '>=', value: 160, level: 'high' },
    { indicator: 'SBP', operator: '>=', value: 140, level: 'medium' },
    { indicator: 'DBP', operator: '>=', value: 110, level: 'very_high' },
    { indicator: 'DBP', operator: '>=', value: 100, level: 'high' },
    { indicator: 'DBP', operator: '>=', value: 90, level: 'medium' },
    { indicator: 'HEART_RATE', operator: '>', value: 100, level: 'high' },
    { indicator: 'HEART_RATE', operator: '<', value: 60, level: 'medium' },
  ],
  managementGuidelines: '参照《中国高血压防治指南》进行规范化管理，定期监测血压，合理用药。',
  followUpDefaultFrequency: 30,
}

// ============================================================
// 冠心病
// ============================================================
const CHD: DiseaseConfig = {
  code: 'CHD',
  name: '冠心病',
  color: '#8B5CF6',
  gradient: 'linear-gradient(135deg, #8B5CF6 0%, #7C3AED 100%)',
  emoji: '\u2764\uFE0F',
  apiBase: '/management/special-disease',
  coreIndicators: [
    {
      code: 'LDL',
      name: '低密度脂蛋白',
      unit: 'mmol/L',
      normalRange: '0-3.4',
      targetRange: '<1.8',
      frequency: 'monthly',
    },
    {
      code: 'TC',
      name: '总胆固醇',
      unit: 'mmol/L',
      normalRange: '0-5.2',
      targetRange: '<4.1',
      frequency: 'monthly',
    },
    {
      code: 'TG',
      name: '甘油三酯',
      unit: 'mmol/L',
      normalRange: '0-1.7',
      targetRange: '<1.7',
      frequency: 'monthly',
    },
  ],
  assessmentTemplates: [
    { code: 'CCS_CLASS', name: '心绞痛分级(CCS)', type: 'select' },
    { code: 'CARDIAC_FUNCTION', name: '心功能评估(NYHA)', type: 'scale' },
    { code: 'LIFESTYLE', name: '生活方式评估', type: 'multi' },
  ],
  riskRules: [
    { indicator: 'LDL', operator: '>', value: 4.1, level: 'very_high' },
    { indicator: 'LDL', operator: '>', value: 2.6, level: 'high' },
    { indicator: 'LDL', operator: '>', value: 1.8, level: 'medium' },
    { indicator: 'TC', operator: '>', value: 6.2, level: 'very_high' },
    { indicator: 'TC', operator: '>', value: 5.2, level: 'high' },
    { indicator: 'TG', operator: '>', value: 2.3, level: 'high' },
  ],
  managementGuidelines: '参照《中国冠心病诊治指南》进行规范化管理，定期监测血脂指标，评估心功能。',
  followUpDefaultFrequency: 30,
}

// ============================================================
// 脑卒中
// ============================================================
const STROKE: DiseaseConfig = {
  code: 'STROKE',
  name: '脑卒中',
  color: '#EC4899',
  gradient: 'linear-gradient(135deg, #EC4899 0%, #DB2777 100%)',
  emoji: '\u{1F9E0}',
  apiBase: '/management/special-disease',
  coreIndicators: [
    {
      code: 'SBP',
      name: '收缩压',
      unit: 'mmHg',
      normalRange: '90-140',
      targetRange: '<140',
      frequency: 'daily',
    },
    {
      code: 'NIHSS',
      name: 'NIHSS评分',
      unit: '分',
      normalRange: '0',
      targetRange: '0',
      frequency: 'monthly',
    },
  ],
  assessmentTemplates: [
    { code: 'NIHSS_SCORE', name: 'NIHSS神经功能缺损评分', type: 'scale' },
    { code: 'MRS_SCORE', name: 'mRS改良Rankin量表', type: 'scale' },
    { code: 'ADL_ASSESSMENT', name: '日常生活能力评估(Barthel指数)', type: 'scale' },
    { code: 'SWALLOWING', name: '吞咽功能评估', type: 'select' },
  ],
  riskRules: [
    { indicator: 'SBP', operator: '>=', value: 180, level: 'very_high' },
    { indicator: 'SBP', operator: '>=', value: 160, level: 'high' },
    { indicator: 'SBP', operator: '>=', value: 140, level: 'medium' },
    { indicator: 'NIHSS', operator: '>=', value: 16, level: 'very_high' },
    { indicator: 'NIHSS', operator: '>=', value: 5, level: 'high' },
    { indicator: 'NIHSS', operator: '>=', value: 1, level: 'medium' },
  ],
  managementGuidelines: '参照《中国脑卒中防治指南》进行规范化管理，定期评估神经功能缺损程度。',
  followUpDefaultFrequency: 30,
}

// ============================================================
// 慢阻肺
// ============================================================
const COPD: DiseaseConfig = {
  code: 'COPD',
  name: '慢阻肺',
  color: '#F59E0B',
  gradient: 'linear-gradient(135deg, #F59E0B 0%, #D97706 100%)',
  emoji: '\u{1FAB1}',
  apiBase: '/management/special-disease',
  coreIndicators: [
    {
      code: 'FEV1',
      name: '第一秒用力呼气量',
      unit: 'L',
      normalRange: '>2.0',
      targetRange: '>1.5',
      frequency: 'quarterly',
    },
    {
      code: 'FEV1_FVC',
      name: 'FEV1/FVC比值',
      unit: '%',
      normalRange: '>70',
      targetRange: '>60',
      frequency: 'quarterly',
    },
    {
      code: 'CAT_SCORE',
      name: 'CAT评分',
      unit: '分',
      normalRange: '<10',
      targetRange: '<10',
      frequency: 'monthly',
    },
  ],
  assessmentTemplates: [
    { code: 'GOLD_STAGE', name: 'GOLD分级评估', type: 'select' },
    { code: 'CAT_ASSESSMENT', name: 'CAT症状评估', type: 'scale' },
    { code: 'EXACERBATION_HISTORY', name: '急性加重史评估', type: 'select' },
    { code: 'MRC_DYSPNEA', name: 'mMRC呼吸困难评分', type: 'scale' },
  ],
  riskRules: [
    { indicator: 'FEV1', operator: '<', value: 1.0, level: 'very_high' },
    { indicator: 'FEV1', operator: '<', value: 1.5, level: 'high' },
    { indicator: 'FEV1', operator: '<', value: 2.0, level: 'medium' },
    { indicator: 'FEV1_FVC', operator: '<', value: 50, level: 'very_high' },
    { indicator: 'FEV1_FVC', operator: '<', value: 60, level: 'high' },
    { indicator: 'FEV1_FVC', operator: '<', value: 70, level: 'medium' },
    { indicator: 'CAT_SCORE', operator: '>=', value: 20, level: 'very_high' },
    { indicator: 'CAT_SCORE', operator: '>=', value: 10, level: 'high' },
  ],
  managementGuidelines: '参照《中国慢阻肺诊治指南》进行规范化管理，定期评估肺功能和症状。',
  followUpDefaultFrequency: 30,
}

// ============================================================
// 导出
// ============================================================

export const diseaseConfigMap: Record<string, DiseaseConfig> = {
  DIABETES,
  HYPERTENSION,
  CHD,
  STROKE,
  COPD,
}

export function getDiseaseConfig(code: string): DiseaseConfig | undefined {
  return diseaseConfigMap[code]
}

export function getDiseaseColor(code: string): string {
  return diseaseConfigMap[code]?.color ?? '#9CA3AF'
}

export function getDiseaseEmoji(code: string): string {
  return diseaseConfigMap[code]?.emoji ?? '\u{1FA7A}'
}

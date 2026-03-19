/**
 * 高血压专病相关类型定义
 * @description 血压监测组件的数据类型定义
 */

/**
 * 血压记录接口
 */
export interface BloodPressureRecord {
  /** 记录ID */
  id: string
  /** 患者ID */
  patientId?: number
  /** 收缩压（mmHg） */
  systolicPressure: number
  /** 舒张压（mmHg） */
  diastolicPressure: number
  /** 心率（次/分） */
  heartRate?: number
  /** 测量时间 */
  measurementTime: string
  /** 测量位置 */
  measurementPosition?: MeasurementPosition
  /** 测量手臂 */
  measurementArm?: 'left' | 'right'
  /** 测量状态 */
  measurementState?: MeasurementState
  /** 备注 */
  notes?: string
  /** 是否异常 */
  isAbnormal?: boolean
  /** 血压等级 */
  bpLevel?: BloodPressureLevel
  /** 创建时间 */
  createdAt: string
  /** 更新时间 */
  updatedAt: string
}

/**
 * 血压表单数据接口
 */
export interface BloodPressureFormData {
  /** 收缩压（mmHg） */
  systolicPressure: number | null
  /** 舒张压（mmHg） */
  diastolicPressure: number | null
  /** 心率（次/分） */
  heartRate?: number | null
  /** 测量时间 */
  measurementTime: string
  /** 测量位置 */
  measurementPosition?: MeasurementPosition
  /** 测量手臂 */
  measurementArm?: 'left' | 'right'
  /** 测量状态 */
  measurementState?: MeasurementState
  /** 备注 */
  notes?: string
}

/**
 * 血压统计数据接口
 */
export interface BloodPressureStats {
  /** 平均收缩压 */
  avgSystolic: number
  /** 平均舒张压 */
  avgDiastolic: number
  /** 平均心率 */
  avgHeartRate?: number
  /** 最高收缩压 */
  maxSystolic: number
  /** 最低收缩压 */
  minSystolic: number
  /** 最高舒张压 */
  maxDiastolic: number
  /** 最低舒张压 */
  minDiastolic: number
  /** 记录总数 */
  totalRecords: number
  /** 异常记录数 */
  abnormalCount: number
  /** 正常记录数 */
  normalCount: number
  /** 异常率（百分比） */
  abnormalRate: number
  /** 最近7天平均 */
  weeklyAvg?: {
    systolic: number
    diastolic: number
    heartRate?: number
  }
  /** 最近30天平均 */
  monthlyAvg?: {
    systolic: number
    diastolic: number
    heartRate?: number
  }
  /** 血压趋势 */
  trend?: 'increasing' | 'decreasing' | 'stable'
  /** 控制率（百分比） */
  controlRate?: number
}

/**
 * 测量位置枚举
 */
export enum MeasurementPosition {
  /** 家中 */
  HOME = 'home',
  /** 医院 */
  HOSPITAL = 'hospital',
  /** 社区卫生站 */
  COMMUNITY = 'community',
  /** 其他 */
  OTHER = 'other'
}

/**
 * 测量状态枚举
 */
export enum MeasurementState {
  /** 静息状态 */
  RESTING = 'resting',
  /** 运动后 */
  AFTER_EXERCISE = 'after_exercise',
  /** 餐后 */
  AFTER_MEAL = 'after_meal',
  /** 服药后 */
  AFTER_MEDICATION = 'after_medication',
  /** 晨起 */
  MORNING = 'morning',
  /** 睡前 */
  BEFORE_SLEEP = 'before_sleep'
}

/**
 * 血压等级枚举
 */
export enum BloodPressureLevel {
  /** 正常 */
  NORMAL = 'normal',
  /** 正常高值 */
  HIGH_NORMAL = 'high_normal',
  /** 1级高血压（轻度） */
  GRADE_1 = 'grade_1',
  /** 2级高血压（中度） */
  GRADE_2 = 'grade_2',
  /** 3级高血压（重度） */
  GRADE_3 = 'grade_3'
}

/**
 * 血压验证规则接口
 */
export interface BloodPressureValidationRules {
  /** 收缩压范围 */
  systolicRange: {
    min: number
    max: number
    message: string
  }
  /** 舒张压范围 */
  diastolicRange: {
    min: number
    max: number
    message: string
  }
  /** 心率范围 */
  heartRateRange?: {
    min: number
    max: number
    message: string
  }
}

/**
 * 血压图表数据接口
 */
export interface BloodPressureChartData {
  /** 日期标签 */
  dates: string[]
  /** 收缩压数据 */
  systolicData: number[]
  /** 舒张压数据 */
  diastolicData: number[]
  /** 心率数据 */
  heartRateData?: number[]
}

/**
 * 血压查询参数接口
 */
export interface BloodPressureQueryParams {
  /** 患者ID */
  patientId?: number
  /** 开始日期 */
  startDate?: string
  /** 结束日期 */
  endDate?: string
  /** 血压等级 */
  bpLevel?: BloodPressureLevel
  /** 是否异常 */
  isAbnormal?: boolean
  /** 测量位置 */
  measurementPosition?: MeasurementPosition
  /** 页码 */
  page?: number
  /** 每页数量 */
  pageSize?: number
}

/**
 * 血压报警阈值接口
 */
export interface BloodPressureThreshold {
  /** 收缩压高限 */
  systolicHigh: number
  /** 收缩压低限 */
  systolicLow: number
  /** 舒张压高限 */
  diastolicHigh: number
  /** 舒张压低限 */
  diastolicLow: number
  /** 心率高限 */
  heartRateHigh?: number
  /** 心率低限 */
  heartRateLow?: number
}

/**
 * 默认血压验证规则
 */
export const DEFAULT_BP_VALIDATION_RULES: BloodPressureValidationRules = {
  systolicRange: {
    min: 90,
    max: 200,
    message: '收缩压应在90-200 mmHg之间'
  },
  diastolicRange: {
    min: 60,
    max: 130,
    message: '舒张压应在60-130 mmHg之间'
  },
  heartRateRange: {
    min: 40,
    max: 150,
    message: '心率应在40-150次/分之间'
  }
}

/**
 * 默认血压阈值
 */
export const DEFAULT_BP_THRESHOLD: BloodPressureThreshold = {
  systolicHigh: 140,
  systolicLow: 90,
  diastolicHigh: 90,
  diastolicLow: 60,
  heartRateHigh: 100,
  heartRateLow: 60
}

/**
 * 测量位置选项
 */
export const MEASUREMENT_POSITION_OPTIONS = [
  { label: '家中', value: MeasurementPosition.HOME },
  { label: '医院', value: MeasurementPosition.HOSPITAL },
  { label: '社区卫生站', value: MeasurementPosition.COMMUNITY },
  { label: '其他', value: MeasurementPosition.OTHER }
]

/**
 * 测量状态选项
 */
export const MEASUREMENT_STATE_OPTIONS = [
  { label: '静息状态', value: MeasurementState.RESTING },
  { label: '运动后', value: MeasurementState.AFTER_EXERCISE },
  { label: '餐后', value: MeasurementState.AFTER_MEAL },
  { label: '服药后', value: MeasurementState.AFTER_MEDICATION },
  { label: '晨起', value: MeasurementState.MORNING },
  { label: '睡前', value: MeasurementState.BEFORE_SLEEP }
]

/**
 * 血压等级配置
 */
export const BP_LEVEL_CONFIG = {
  [BloodPressureLevel.NORMAL]: {
    label: '正常',
    color: '#67C23A',
    description: '收缩压<120且舒张压<80'
  },
  [BloodPressureLevel.HIGH_NORMAL]: {
    label: '正常高值',
    color: '#E6A23C',
    description: '收缩压120-139或舒张压80-89'
  },
  [BloodPressureLevel.GRADE_1]: {
    label: '1级高血压（轻度）',
    color: '#F56C6C',
    description: '收缩压140-159或舒张压90-99'
  },
  [BloodPressureLevel.GRADE_2]: {
    label: '2级高血压（中度）',
    color: '#F56C6C',
    description: '收缩压160-179或舒张压100-109'
  },
  [BloodPressureLevel.GRADE_3]: {
    label: '3级高血压（重度）',
    color: '#F56C6C',
    description: '收缩压≥180或舒张压≥110'
  }
}

/**
 * 降压药物分类枚举
 */
export enum AntihypertensiveDrugClass {
  /** 钙通道阻滞剂 */
  CCB = 'ccb',
  /** ACEI */
  ACEI = 'acei',
  /** ARB */
  ARB = 'arb',
  /** 利尿剂 */
  DIURETIC = 'diuretic',
  /** β受体阻滞剂 */
  BETA_BLOCKER = 'beta_blocker',
  /** α受体阻滞剂 */
  ALPHA_BLOCKER = 'alpha_blocker',
  /** 中枢作用药物 */
  CENTRAL = 'central'
}

/**
 * 药物分类中文名称
 */
export const DRUG_CLASS_NAMES: Record<AntihypertensiveDrugClass, string> = {
  [AntihypertensiveDrugClass.CCB]: '钙通道阻滞剂(CCB)',
  [AntihypertensiveDrugClass.ACEI]: 'ACEI',
  [AntihypertensiveDrugClass.ARB]: 'ARB',
  [AntihypertensiveDrugClass.DIURETIC]: '利尿剂',
  [AntihypertensiveDrugClass.BETA_BLOCKER]: 'β受体阻滞剂',
  [AntihypertensiveDrugClass.ALPHA_BLOCKER]: 'α受体阻滞剂',
  [AntihypertensiveDrugClass.CENTRAL]: '中枢作用药物'
}

/**
 * 降压药物接口
 */
export interface AntihypertensiveDrug {
  /** 药物ID */
  id: string
  /** 药物名称 */
  name: string
  /** 通用名 */
  genericName: string
  /** 药物分类 */
  drugClass: AntihypertensiveDrugClass
  /** 常用剂量范围 */
  dosageRange: {
    min: number
    max: number
    unit: string
  }
  /** 服药频率 */
  frequency: string
  /** 适应症 */
  indications: string[]
  /** 禁忌症 */
  contraindications: string[]
  /** 常见不良反应 */
  sideEffects: string[]
  /** 特殊人群注意事项 */
  specialPopulationNotes?: {
    elderly?: string      // 老年人
    diabetes?: string     // 糖尿病患者
    kidneyDisease?: string // 肾病患者
    pregnancy?: string    // 孕妇
  }
}

/**
 * 用药记录接口
 */
export interface MedicationRecord {
  /** 记录ID */
  id: string
  /** 患者ID */
  patientId?: number
  /** 药物信息 */
  drug: AntihypertensiveDrug
  /** 剂量 */
  dosage: number
  /** 剂量单位 */
  dosageUnit: string
  /** 服药频率 */
  frequency: string
  /** 开始时间 */
  startDate: string
  /** 结束时间（如已停药） */
  endDate?: string
  /** 是否正在使用 */
  isActive: boolean
  /** 服药时间点 */
  timingPoints: string[]  // 如：['早餐后', '睡前']
  /** 备注 */
  notes?: string
  /** 不良反应记录 */
  adverseReactions?: AdverseReaction[]
  /** 创建时间 */
  createdAt: string
  /** 更新时间 */
  updatedAt: string
}

/**
 * 不良反应记录接口
 */
export interface AdverseReaction {
  /** 不良反应ID */
  id: string
  /** 用药记录ID */
  medicationRecordId: string
  /** 反应描述 */
  description: string
  /** 严重程度 */
  severity: 'mild' | 'moderate' | 'severe'
  /** 发生时间 */
  occurredAt: string
  /** 处理措施 */
  action: string
  /** 是否停药 */
  stoppedMedication: boolean
  /** 记录时间 */
  recordedAt: string
}

/**
 * 药物相互作用接口
 */
export interface DrugInteraction {
  /** 药物1 */
  drug1: string
  /** 药物2 */
  drug2: string
  /** 相互作用等级 */
  severity: 'minor' | 'moderate' | 'major' | 'contraindicated'
  /** 相互作用描述 */
  description: string
  /** 临床建议 */
  recommendation: string
  /** 参考来源 */
  reference?: string
}

/**
 * 降压方案调整建议接口
 */
export interface TreatmentAdjustment {
  /** 建议ID */
  id: string
  /** 建议类型 */
  type: 'add' | 'remove' | 'adjust_dose' | 'change_drug' | 'monitoring'
  /** 建议标题 */
  title: string
  /** 建议内容 */
  content: string
  /** 依据 */
  rationale: string
  /** 优先级 */
  priority: 'high' | 'medium' | 'low'
  /** 相关药物 */
  relatedDrugs?: string[]
  /** 临床指南参考 */
  guidelineReference?: string
}

/**
 * 血压控制情况分析接口
 */
export interface BloodPressureControlAnalysis {
  /** 控制状态 */
  controlStatus: 'controlled' | 'partially_controlled' | 'uncontrolled'
  /** 平均收缩压 */
  avgSystolic: number
  /** 平均舒张压 */
  avgDiastolic: number
  /** 达标率 */
  achievementRate: number
  /** 分析时间范围 */
  analysisPeriod: {
    startDate: string
    endDate: string
  }
  /** 血压变异性 */
  variability?: {
    systolicSD: number  // 收缩压标准差
    diastolicSD: number // 舒张压标准差
  }
  /** 建议目标血压 */
  targetBP: {
    systolic: number
    diastolic: number
  }
  /** 调整建议 */
  adjustmentRecommendations: TreatmentAdjustment[]
}

/**
 * 常用降压药物数据库
 */
export const COMMON_ANTIHYPERTENSIVE_DRUGS: AntihypertensiveDrug[] = [
  // CCB类药物
  {
    id: 'drug_ccb_amlodipine',
    name: '氨氯地平',
    genericName: 'Amlodipine',
    drugClass: AntihypertensiveDrugClass.CCB,
    dosageRange: { min: 2.5, max: 10, unit: 'mg' },
    frequency: '每日1次',
    indications: ['高血压', '心绞痛'],
    contraindications: ['严重低血压', '心源性休克'],
    sideEffects: ['踝部水肿', '头痛', '面部潮红', '心悸'],
    specialPopulationNotes: {
      elderly: '老年人起始剂量2.5mg',
      diabetes: '可用于糖尿病患者',
      kidneyDisease: '肾功能不全无需调整剂量'
    }
  },
  {
    id: 'drug_ccb_nifedipine',
    name: '硝苯地平控释片',
    genericName: 'Nifedipine',
    drugClass: AntihypertensiveDrugClass.CCB,
    dosageRange: { min: 30, max: 60, unit: 'mg' },
    frequency: '每日1次',
    indications: ['高血压', '冠心病', '心绞痛'],
    contraindications: ['急性心肌梗死', '不稳定心绞痛'],
    sideEffects: ['头痛', '踝部水肿', '面部潮红', '心动过速'],
    specialPopulationNotes: {
      elderly: '老年人慎用',
      diabetes: '可用于糖尿病患者'
    }
  },
  // ACEI类药物
  {
    id: 'drug_acei_enalapril',
    name: '依那普利',
    genericName: 'Enalapril',
    drugClass: AntihypertensiveDrugClass.ACEI,
    dosageRange: { min: 5, max: 40, unit: 'mg' },
    frequency: '每日1-2次',
    indications: ['高血压', '心力衰竭', '心肌梗死后'],
    contraindications: ['妊娠', '双侧肾动脉狭窄', '血管神经性水肿史'],
    sideEffects: ['干咳', '高血钾', '血管神经性水肿', '肾功能损害'],
    specialPopulationNotes: {
      diabetes: '首选药物，有肾脏保护作用',
      kidneyDisease: '需监测肾功能和血钾',
      pregnancy: '禁用'
    }
  },
  {
    id: 'drug_acei_ramipril',
    name: '雷米普利',
    genericName: 'Ramipril',
    drugClass: AntihypertensiveDrugClass.ACEI,
    dosageRange: { min: 2.5, max: 10, unit: 'mg' },
    frequency: '每日1次',
    indications: ['高血压', '心力衰竭', '心血管风险预防'],
    contraindications: ['妊娠', '双侧肾动脉狭窄', '血管神经性水肿史'],
    sideEffects: ['干咳', '高血钾', '头晕', '乏力'],
    specialPopulationNotes: {
      diabetes: '首选药物',
      kidneyDisease: '需监测肾功能'
    }
  },
  // ARB类药物
  {
    id: 'drug_arb_losartan',
    name: '氯沙坦',
    genericName: 'Losartan',
    drugClass: AntihypertensiveDrugClass.ARB,
    dosageRange: { min: 25, max: 100, unit: 'mg' },
    frequency: '每日1次',
    indications: ['高血压', '糖尿病肾病', '心力衰竭'],
    contraindications: ['妊娠', '双侧肾动脉狭窄', '严重肝功能不全'],
    sideEffects: ['高血钾', '头晕', '乏力'],
    specialPopulationNotes: {
      diabetes: '首选药物，有肾脏保护作用',
      kidneyDisease: '需监测肾功能和血钾'
    }
  },
  {
    id: 'drug_arb_valsartan',
    name: '缬沙坦',
    genericName: 'Valsartan',
    drugClass: AntihypertensiveDrugClass.ARB,
    dosageRange: { min: 80, max: 320, unit: 'mg' },
    frequency: '每日1次',
    indications: ['高血压', '心力衰竭', '心肌梗死后'],
    contraindications: ['妊娠', '双侧肾动脉狭窄', '严重肝功能不全'],
    sideEffects: ['高血钾', '头晕', '乏力'],
    specialPopulationNotes: {
      diabetes: '首选药物',
      kidneyDisease: '需监测肾功能'
    }
  },
  // 利尿剂
  {
    id: 'drug_diuretic_hctz',
    name: '氢氯噻嗪',
    genericName: 'Hydrochlorothiazide',
    drugClass: AntihypertensiveDrugClass.DIURETIC,
    dosageRange: { min: 12.5, max: 25, unit: 'mg' },
    frequency: '每日1次',
    indications: ['高血压', '水肿'],
    contraindications: ['严重肾功能不全', '痛风', '低钾血症'],
    sideEffects: ['低血钾', '低血钠', '高尿酸血症', '血糖升高'],
    specialPopulationNotes: {
      diabetes: '可能影响血糖控制，需监测',
      kidneyDisease: '肾功能不全时效果减弱'
    }
  },
  {
    id: 'drug_diuretic_indapamide',
    name: '吲达帕胺',
    genericName: 'Indapamide',
    drugClass: AntihypertensiveDrugClass.DIURETIC,
    dosageRange: { min: 1.25, max: 2.5, unit: 'mg' },
    frequency: '每日1次',
    indications: ['高血压'],
    contraindications: ['严重肾功能不全', '肝性脑病', '低钾血症'],
    sideEffects: ['低血钾', '低血钠', '高尿酸血症'],
    specialPopulationNotes: {
      elderly: '老年人首选利尿剂',
      diabetes: '可能影响血糖'
    }
  },
  // β受体阻滞剂
  {
    id: 'drug_bb_metoprolol',
    name: '美托洛尔',
    genericName: 'Metoprolol',
    drugClass: AntihypertensiveDrugClass.BETA_BLOCKER,
    dosageRange: { min: 25, max: 200, unit: 'mg' },
    frequency: '每日1-2次',
    indications: ['高血压', '冠心病', '心力衰竭', '心律失常'],
    contraindications: ['严重心动过缓', 'II-III度房室传导阻滞', '严重哮喘'],
    sideEffects: ['心动过缓', '乏力', '头晕', '性功能障碍'],
    specialPopulationNotes: {
      diabetes: '可能掩盖低血糖症状',
      kidneyDisease: '可用于肾功能不全患者'
    }
  },
  {
    id: 'drug_bb_bisoprolol',
    name: '比索洛尔',
    genericName: 'Bisoprolol',
    drugClass: AntihypertensiveDrugClass.BETA_BLOCKER,
    dosageRange: { min: 2.5, max: 10, unit: 'mg' },
    frequency: '每日1次',
    indications: ['高血压', '冠心病', '心力衰竭'],
    contraindications: ['严重心动过缓', 'II-III度房室传导阻滞', '严重哮喘'],
    sideEffects: ['心动过缓', '乏力', '头晕'],
    specialPopulationNotes: {
      diabetes: '可能掩盖低血糖症状'
    }
  }
]

/**
 * 联合用药推荐方案
 */
export const COMBINATION_THERAPY_RECOMMENDATIONS = {
  /** A+C方案（ACEI/ARB + CCB） */
  'A+C': {
    drugs: [AntihypertensiveDrugClass.ACEI, AntihypertensiveDrugClass.ARB, AntihypertensiveDrugClass.CCB],
    description: 'ACEI/ARB + CCB是优选联合方案，适合大多数高血压患者',
    advantages: ['协同降压', '减少不良反应', '保护靶器官'],
    suitableFor: ['高血压伴糖尿病', '高血压伴肾病', '高血压伴冠心病']
  },
  /** A+D方案（ACEI/ARB + 利尿剂） */
  'A+D': {
    drugs: [AntihypertensiveDrugClass.ACEI, AntihypertensiveDrugClass.ARB, AntihypertensiveDrugClass.DIURETIC],
    description: 'ACEI/ARB + 利尿剂是优选联合方案，适合老年人和盐敏感性高血压',
    advantages: ['协同降压', '减少新发糖尿病风险', '适合老年人'],
    suitableFor: ['老年人高血压', '盐敏感性高血压', '高血压伴心力衰竭']
  },
  /** C+D方案（CCB + 利尿剂） */
  'C+D': {
    drugs: [AntihypertensiveDrugClass.CCB, AntihypertensiveDrugClass.DIURETIC],
    description: 'CCB + 利尿剂可用于不能耐受ACEI/ARB的患者',
    advantages: ['降压效果强', '代谢中性'],
    suitableFor: ['ACEI/ARB不耐受者', '单纯收缩期高血压']
  }
}

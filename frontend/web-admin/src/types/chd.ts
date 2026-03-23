/**
 * 冠心病专病系统类型定义
 * Coronary Heart Disease (CHD) Type Definitions
 */

/**
 * 心电图检查类型枚举
 * ECG Examination Type Enum
 */
export enum ECGExamType {
  RESTING = 'resting',
  HOLTER = 'dynamic',
  EXERCISE = 'exercise',
  STRESS_TEST = 'stress_test'
}

/**
 * ST段改变类型枚举
 */
export enum STSegmentChangeType {
  NORMAL = 'normal',
  MILD_DEPRESSION = 'mild_depression',
  MARKED_DEPRESSION = 'marked_depression',
  ELEVATION = 'elevation'
}

/**
 * T波改变类型枚举
 */
export enum TWaveChangeType {
  NORMAL = 'normal',
  FLAT = 'flat',
  INVERSION = 'inversion',
  TALL = 'tall'
}

/**
 * 心电图检查类型（类型别名）
 * ECG Examination Type
 */
export type ECGExamTypeValue = 'resting' | 'dynamic' | 'exercise' | 'stress_test';

/**
 * 异常类型
 * Abnormality Type
 */
export type AbnormalityType = 'ST_change' | 'T_wave' | 'arrhythmia' | 'other';

/**
 * 异常严重程度
 * Abnormality Severity
 */
export type AbnormalitySeverity = 'mild' | 'moderate' | 'severe';

/**
 * 心电图异常标记
 * ECG Abnormality Marker
 */
export interface ECGAbnormality {
  /** 异常类型 */
  type: AbnormalityType;
  /** 严重程度 */
  severity: AbnormalitySeverity;
  /** 异常描述 */
  description: string;
  /** 异常位置（如：导联I、II、III等） */
  location?: string;
}

/**
 * 心电图记录
 * ECG Record
 */
export interface ECGRecord {
  /** 记录ID */
  id: string;
  /** 患者ID */
  patientId: string;
  /** 检查日期 */
  examDate: Date;
  /** 检查类型 */
  examType: ECGExamType;
  /** 异常标记列表 */
  abnormalities: ECGAbnormality[];
  /** 心电图图片URL */
  image?: string;
  /** 检查报告 */
  report?: string;
  /** 医生备注 */
  notes?: string;
  /** 创建时间 */
  createdAt: Date;
  /** 更新时间 */
  updatedAt: Date;
}

/**
 * 心电图记录表单
 * ECG Record Form
 */
export interface ECGRecordForm {
  /** 患者ID */
  patientId: string;
  /** 检查日期 */
  examDate: Date;
  /** 检查类型 */
  examType: ECGExamType;
  /** 异常标记列表 */
  abnormalities: ECGAbnormality[];
  /** 心电图图片 */
  image?: string;
  /** 检查报告 */
  report?: string;
  /** 医生备注 */
  notes?: string;
}

/**
 * 心电图查询参数
 * ECG Query Parameters
 */
export interface ECGQueryParams {
  /** 患者ID */
  patientId?: string;
  /** 检查类型 */
  examType?: ECGExamType;
  /** 开始日期 */
  startDate?: Date;
  /** 结束日期 */
  endDate?: Date;
  /** 异常类型筛选 */
  abnormalityType?: AbnormalityType;
  /** 严重程度筛选 */
  severity?: AbnormalitySeverity;
  /** 搜索关键词 */
  keyword?: string;
  /** 页码 */
  page?: number;
  /** 每页条数 */
  pageSize?: number;
}

/**
 * 检查类型映射
 * Exam Type Mapping
 */
export const ECG_EXAM_TYPE_MAP: Record<ECGExamType, string> = {
  resting: '静息心电图',
  dynamic: '动态心电图',
  exercise: '运动心电图'
};

/**
 * 异常类型映射
 * Abnormality Type Mapping
 */
export const ABNORMALITY_TYPE_MAP: Record<AbnormalityType, string> = {
  ST_change: 'ST段改变',
  T_wave: 'T波改变',
  arrhythmia: '心律失常',
  other: '其他异常'
};

/**
 * 严重程度映射
 * Severity Mapping
 */
export const SEVERITY_MAP: Record<AbnormalitySeverity, string> = {
  mild: '轻度',
  moderate: '中度',
  severe: '重度'
};

/**
 * 严重程度颜色映射
 * Severity Color Mapping
 */
export const SEVERITY_COLOR_MAP: Record<AbnormalitySeverity, string> = {
  mild: '#67C23A',
  moderate: '#E6A23C',
  severe: '#F56C6C'
};

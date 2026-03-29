// Common types
export interface PaginationParams {
  skip?: number
  limit?: number
}

export interface ApiResponse<T> {
  data: T
  message?: string
}

export interface ApiError {
  detail: string
}

// Specialized disease types
export type {
  ComponentType,
  ComponentConfig,
  DiseaseInfo,
  SpecialDiseaseRecord,
  SpecialDiseaseType,
  IndicatorDefinition,
  FollowUpPlan,
  FollowUpItem,
  ReminderRule,
  SpecialDiseaseAssessment,
  SpecialDiseaseIndicator,
  RegistryStats,
  ComponentQueryParams
} from './specialized'

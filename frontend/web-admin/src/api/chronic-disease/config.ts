/**
 * 专病配置管理 API
 * 用于管理基于CDR的专病配置
 */
import apiClient from '../client'
import type {
  ChronicDiseaseConfigV2,
  DiseaseListItemV2,
  DiseaseDashboardDataV2,
  DiseaseConfigStatus,
  PaginationParams,
  PaginatedResponse,
  ApiResponse,
  OperationResult
} from './types'

// ==================== 类型定义 ====================

/** 配置搜索参数 */
export interface ConfigSearchParams extends PaginationParams {
  keyword?: string
  status?: DiseaseConfigStatus | 'all'
  hasCdrBinding?: boolean
}

/** 配置创建请求 */
export interface CreateConfigRequest {
  name: string
  code: string
  description: string
  icon: string
  color: string
  cdrBindings: ChronicDiseaseConfigV2['cdrBindings']
  indicators: ChronicDiseaseConfigV2['indicators']
  patientIdentification: ChronicDiseaseConfigV2['patientIdentification']
  riskStratification?: ChronicDiseaseConfigV2['riskStratification']
  components: ChronicDiseaseConfigV2['components']
}

/** 配置更新请求 */
export interface UpdateConfigRequest extends Partial<CreateConfigRequest> {
  version?: string
}

/** 版本历史 */
export interface ConfigVersion {
  version: string
  changes: string
  changedBy: string
  changedAt: string
  status: DiseaseConfigStatus
}

// ==================== API 接口 ====================

export const chronicDiseaseConfigApi = {
  // ========== 配置管理 ==========

  /**
   * 获取配置列表
   */
  list: (params?: ConfigSearchParams) =>
    apiClient.get<ApiResponse<PaginatedResponse<ChronicDiseaseConfigV2>>>(
      '/api/chronic-disease-config',
      { params }
    ),

  /**
   * 获取单个配置
   */
  get: (id: string) =>
    apiClient.get<ApiResponse<ChronicDiseaseConfigV2>>(
      `/api/chronic-disease-config/${id}`
    ),

  /**
   * 通过代码获取配置
   */
  getByCode: (code: string) =>
    apiClient.get<ApiResponse<ChronicDiseaseConfigV2>>(
      `/api/chronic-disease-config/code/${code}`
    ),

  /**
   * 创建配置
   */
  create: (data: CreateConfigRequest) =>
    apiClient.post<ApiResponse<ChronicDiseaseConfigV2>>(
      '/api/chronic-disease-config',
      data
    ),

  /**
   * 更新配置
   */
  update: (id: string, data: UpdateConfigRequest) =>
    apiClient.put<ApiResponse<ChronicDiseaseConfigV2>>(
      `/api/chronic-disease-config/${id}`,
      data
    ),

  /**
   * 删除配置
   */
  delete: (id: string) =>
    apiClient.delete<ApiResponse<void>>(
      `/api/chronic-disease-config/${id}`
    ),

  // ========== 状态管理 ==========

  /**
   * 发布配置
   */
  publish: (id: string) =>
    apiClient.post<ApiResponse<ChronicDiseaseConfigV2>>(
      `/api/chronic-disease-config/${id}/publish`
    ),

  /**
   * 归档配置
   */
  archive: (id: string) =>
    apiClient.post<ApiResponse<ChronicDiseaseConfigV2>>(
      `/api/chronic-disease-config/${id}/archive`
    ),

  /**
   * 复制配置
   */
  duplicate: (id: string, newName: string) =>
    apiClient.post<ApiResponse<ChronicDiseaseConfigV2>>(
      `/api/chronic-disease-config/${id}/duplicate`,
      { newName }
    ),

  // ========== 版本管理 ==========

  /**
   * 获取版本历史
   */
  getVersionHistory: (id: string) =>
    apiClient.get<ApiResponse<ConfigVersion[]>>(
      `/api/chronic-disease-config/${id}/versions`
    ),

  /**
   * 回滚到指定版本
   */
  rollback: (id: string, version: string) =>
    apiClient.post<ApiResponse<ChronicDiseaseConfigV2>>(
      `/api/chronic-disease-config/${id}/rollback`,
      { version }
    ),

  // ========== 专病列表（含患者统计） ==========

  /**
   * 获取专病列表（含患者数量）
   */
  getDiseaseList: () =>
    apiClient.get<ApiResponse<DiseaseListItemV2[]>>(
      '/api/chronic-disease-config/list'
    ),

  /**
   * 获取专病仪表盘数据
   */
  getDashboardData: (diseaseId: string) =>
    apiClient.get<ApiResponse<DiseaseDashboardDataV2>>(
      `/api/chronic-disease-config/${diseaseId}/dashboard`
    ),

  /**
   * 获取专病统计数据
   */
  getStatistics: (diseaseId: string, params?: { period?: string }) =>
    apiClient.get<ApiResponse<DiseaseDashboardDataV2['statistics']>>(
      `/api/chronic-disease-config/${diseaseId}/statistics`,
      { params }
    ),

  // ========== 验证 ==========

  /**
   * 验证配置代码唯一性
   */
  validateCode: (code: string, excludeId?: string) =>
    apiClient.get<ApiResponse<{ valid: boolean; message?: string }>>(
      '/api/chronic-disease-config/validate-code',
      { params: { code, excludeId } }
    ),

  /**
   * 验证ICD范围
   */
  validateIcdRanges: (icdRanges: string[]) =>
    apiClient.post<ApiResponse<{ valid: boolean; invalidCodes: string[] }>>(
      '/api/chronic-disease-config/validate-icd',
      { icdRanges }
    ),

  // ========== 导入导出 ==========

  /**
   * 导出配置
   */
  export: (id: string) =>
    apiClient.get<Blob>(
      `/api/chronic-disease-config/${id}/export`,
      { responseType: 'blob' }
    ),

  /**
   * 导入配置
   */
  import: (file: File) => {
    const formData = new FormData()
    formData.append('file', file)
    return apiClient.post<ApiResponse<ChronicDiseaseConfigV2>>(
      '/api/chronic-disease-config/import',
      formData,
      { headers: { 'Content-Type': 'multipart/form-data' } }
    )
  },

  // ========== 预览 ==========

  /**
   * 预览配置效果
   */
  preview: (data: CreateConfigRequest) =>
    apiClient.post<ApiResponse<DiseaseDashboardDataV2>>(
      '/api/chronic-disease-config/preview',
      data
    ),

  /**
   * 测试患者识别规则
   */
  testPatientIdentification: (diseaseId: string, sampleEmpi?: string) =>
    apiClient.post<ApiResponse<{
      matchedCount: number
      samplePatients: Array<{ empi: string; name: string; matchedCriteria: string[] }>
    }>>(
      `/api/chronic-disease-config/${diseaseId}/test-identification`,
      { sampleEmpi }
    ),
}

export default chronicDiseaseConfigApi

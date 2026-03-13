import apiClient from './client'

// ==================== 类型定义 ====================

/**
 * 表状态枚举
 */
export type TableStatus = 'draft' | 'published' | 'archived'

/**
 * 关系类型枚举
 */
export type RelationType = 'one_to_one' | 'one_to_many' | 'many_to_many' | 'many_to_one'

/**
 * 字段类型枚举
 */
export type FieldType =
  | 'String'
  | 'Integer'
  | 'Long'
  | 'Decimal'
  | 'DateTime'
  | 'Date'
  | 'Time'
  | 'Boolean'
  | 'Text'
  | 'JSON'
  | 'Enum'
  | 'Reference'

/**
 * 级联类型枚举
 */
export type CascadeType = 'none' | 'persist' | 'merge' | 'remove' | 'refresh'

/**
 * 抓取类型枚举
 */
export type FetchType = 'lazy' | 'eager'

/**
 * 元数据表实体
 */
export interface MetadataTable {
  id: number
  tableName: string
  tableCode: string
  tableComment: string
  moduleCode: string
  dbTableName: string
  status: TableStatus
  version: string
  isLogical: boolean
  parentTableId?: number
  extendsConfig?: string
  displayConfig?: string
  permissionConfig?: string
  createdBy?: string
  createdAt: string
  updatedAt: string
  updatedBy?: string
  publishedBy?: string
  publishedAt?: string
  isDeleted: boolean
  fields?: MetadataField[]
  fieldCount?: number
}

/**
 * 元数据字段实体
 */
export interface MetadataField {
  id: number
  tableId: number
  fieldName: string
  fieldCode: string
  fieldType: FieldType
  dbType: string
  dbLength?: number
  decimalScale?: number
  isNullable: boolean
  isPrimaryKey: boolean
  isUnique: boolean
  defaultValue?: string
  validationRule?: string
  displayConfig?: string
  inputType?: string
  dictType?: string
  sortOrder: number
  isSystem: boolean
  createdAt: string
  updatedAt: string
  // 关联信息
  metadataTable?: MetadataTable
}

/**
 * 元数据关系实体
 */
export interface MetadataRelation {
  id: number
  relationName: string
  relationCode: string
  relationType: RelationType
  sourceTableId: number
  sourceFieldId?: number
  targetTableId: number
  targetFieldId?: number
  joinTableId?: number
  cascadeType: CascadeType
  fetchType: FetchType
  isBidirectional: boolean
  mappedByField?: string
  description?: string
  isActive: boolean
  createdAt: string
  updatedAt: string
  // 关联信息
  sourceTable?: MetadataTable
  targetTable?: MetadataTable
}

/**
 * 表统计信息
 */
export interface TableStatistics {
  total: number
  draft: number
  published: number
  archived: number
  byModule: Record<string, number>
}

/**
 * 表查询参数
 */
export interface TableQuery {
  keyword?: string
  moduleCode?: string
  status?: TableStatus
  page?: number
  size?: number
}

/**
 * 字段创建/更新请求
 */
export interface FieldFormData {
  tableId: number
  fieldName: string
  fieldCode: string
  fieldType: FieldType
  dbLength?: number
  decimalScale?: number
  isNullable: boolean
  isPrimaryKey: boolean
  isUnique: boolean
  defaultValue?: string
  inputType?: string
  dictType?: string
  sortOrder?: number
}

/**
 * 关系创建/更新请求
 */
export interface RelationFormData {
  relationName: string
  relationCode: string
  relationType: RelationType
  sourceTableId: number
  targetTableId: number
  cascadeType: CascadeType
  fetchType: FetchType
  isBidirectional: boolean
  mappedByField?: string
  description?: string
}

/**
 * 版本对比结果
 */
export interface VersionCompareResult {
  currentVersion: string
  compareVersion: string
  addedFields: MetadataField[]
  removedFields: MetadataField[]
  modifiedFields: Array<{
    field: MetadataField
    changes: string[]
  }>
}

/**
 * 代码生成配置
 */
export interface CodegenConfig {
  // 后端代码
  generateEntity: boolean
  generateRepository: boolean
  generateService: boolean
  generateController: boolean
  // 前端代码
  generateTypes: boolean
  generateApi: boolean
  generateListPage: boolean
  generateFormPage: boolean
  // 包名配置
  packageName?: string
  moduleName?: string
}

/**
 * 代码预览结果
 */
export interface CodePreviewResult {
  entityCode?: string
  repositoryCode?: string
  serviceCode?: string
  controllerCode?: string
  typesCode?: string
  apiCode?: string
  listPageCode?: string
  formPageCode?: string
}

// ==================== API 接口 ====================

/**
 * 表结构管理 API
 */
export const metadataApi = {
  // ==================== 表管理 ====================

  /**
   * 获取表列表（分页）
   */
  getTables: (params: TableQuery) =>
    apiClient.get('/metadata/tables', { params }),

  /**
   * 获取表详情
   */
  getTable: (id: number) =>
    apiClient.get<MetadataTable>(`/metadata/tables/${id}`),

  /**
   * 创建表
   */
  createTable: (data: Omit<MetadataTable, 'id' | 'createdAt' | 'updatedAt' | 'fieldCount'>) =>
    apiClient.post<MetadataTable>('/metadata/tables', data),

  /**
   * 更新表
   */
  updateTable: (id: number, data: Partial<MetadataTable>) =>
    apiClient.put<MetadataTable>(`/metadata/tables/${id}`, data),

  /**
   * 删除表
   */
  deleteTable: (id: number) =>
    apiClient.delete(`/metadata/tables/${id}`),

  /**
   * 获取表统计
   */
  getStatistics: () =>
    apiClient.get<TableStatistics>('/metadata/stats'),

  /**
   * 同步到数据库
   */
  syncToDatabase: (id: number) =>
    apiClient.post<{ sql: string; message: string }>(`/metadata/tables/${id}/sync`),

  /**
   * 克隆表版本
   */
  cloneTable: (id: number, newVersion?: string) =>
    apiClient.post<MetadataTable>(`/metadata/tables/${id}/clone`, null, {
      params: { newVersion }
    }),

  /**
   * 发布表
   */
  publishTable: (id: number) =>
    apiClient.put<MetadataTable>(`/metadata/tables/${id}/publish`),

  /**
   * 归档表
   */
  archiveTable: (id: number) =>
    apiClient.put<MetadataTable>(`/metadata/tables/${id}/archive`),

  /**
   * 获取版本历史
   */
  getVersions: (id: number) =>
    apiClient.get<MetadataTable[]>(`/metadata/tables/${id}/versions`),

  /**
   * 获取表的版本列表
   */
  getTableVersions: (tableId: number) =>
    apiClient.get<Array<{ id: number; version: string; status: string; changeLog: string; createdAt: string; createdBy: string }>>(`/metadata/tables/${tableId}/versions`),

  /**
   * 恢复版本
   */
  restoreVersion: (tableId: number, versionId: number) =>
    apiClient.post(`/metadata/tables/${tableId}/restore`, { versionId }),

  /**
   * 版本对比
   */
  compareVersions: (id: number, compareVersionId: number) =>
    apiClient.post<VersionCompareResult>(`/metadata/tables/${id}/diff`, {
      compareVersionId
    }),

  // ==================== 字段管理 ====================

  /**
   * 获取表的所有字段
   */
  getFields: (tableId: number) =>
    apiClient.get<MetadataField[]>(`/metadata/tables/${tableId}/fields`),

  /**
   * 创建字段
   */
  createField: (data: FieldFormData) =>
    apiClient.post<MetadataField>('/metadata/fields', data),

  /**
   * 更新字段
   */
  updateField: (id: number, data: Partial<FieldFormData>) =>
    apiClient.put<MetadataField>(`/metadata/fields/${id}`, data),

  /**
   * 删除字段
   */
  deleteField: (id: number) =>
    apiClient.delete(`/metadata/fields/${id}`),

  /**
   * 批量更新字段（排序）
   */
  batchUpdateFields: (fields: Array<{ id: number; sortOrder: number }>) =>
    apiClient.put('/metadata/fields/batch', fields),

  /**
   * 批量导入字段
   */
  importFields: (tableId: number, fields: FieldFormData[]) =>
    apiClient.post(`/metadata/tables/${tableId}/fields/import`, fields),

  // ==================== 关系管理 ====================

  /**
   * 获取所有关系
   */
  getRelations: () =>
    apiClient.get<MetadataRelation[]>('/metadata/relations'),

  /**
   * 获取表的所有关系
   */
  getTableRelations: (tableId: number) =>
    apiClient.get<MetadataRelation[]>(`/metadata/tables/${tableId}/relations`),

  /**
   * 获取关系详情
   */
  getRelation: (id: number) =>
    apiClient.get<MetadataRelation>(`/metadata/relations/${id}`),

  /**
   * 创建关系
   */
  createRelation: (data: RelationFormData) =>
    apiClient.post<MetadataRelation>('/metadata/relations', data),

  /**
   * 更新关系
   */
  updateRelation: (id: number, data: Partial<RelationFormData>) =>
    apiClient.put<MetadataRelation>(`/metadata/relations/${id}`, data),

  /**
   * 删除关系
   */
  deleteRelation: (id: number) =>
    apiClient.delete(`/metadata/relations/${id}`),

  /**
   * 获取关系图数据
   */
  getRelationGraph: (tableId?: number) =>
    apiClient.get<{ nodes: any[]; edges: any[] }>('/metadata/relations/graph', {
      params: { tableId }
    }),

  // ==================== 代码生成 ====================

  /**
   * 预览生成代码
   */
  previewCode: (tableId: number, config: CodegenConfig) =>
    apiClient.post<CodePreviewResult>('/metadata/codegen/preview', {
      tableId,
      config
    }),

  /**
   * 生成并下载代码
   */
  generateCodePackage: (tableId: number, config: CodegenConfig) =>
    apiClient.post<Blob>('/metadata/codegen/generate', {
      tableId,
      config
    }, { responseType: 'blob' }),

  /**
   * 生成单个语言的代码
   */
  generateCode: (tableId: number, options: { language: string; tableCode: string }) =>
    apiClient.post<{ content: string; fileName: string }>(`/metadata/tables/${tableId}/codegen/${options.language}`, {
      tableCode: options.tableCode
    }),

  /**
   * 下载单个代码文件
   */
  downloadCode: (tableId: number, language: string) =>
    apiClient.get<Blob>(`/metadata/tables/${tableId}/codegen/${language}/download`, { responseType: 'blob' }),

  /**
   * 下载所有代码文件
   */
  downloadAllCode: (tableId: number) =>
    apiClient.get<Blob>(`/metadata/tables/${tableId}/codegen/download`, { responseType: 'blob' }),

  /**
   * 获取字段类型映射配置
   */
  getFieldTypeMappings: () =>
    apiClient.get<Array<{ fieldType: FieldType; dbType: string; javaType: string; tsType: string }>>('/metadata/field-type-mappings'),

  // ==================== 数据库表导入 ====================

  /**
   * 获取数据库中的所有表
   */
  getDatabaseTables: () =>
    apiClient.get<Array<{ tableName: string; tableComment: string; columnCount: number }>>('/metadata/database/tables'),

  /**
   * 获取表的列信息
   */
  getTableColumns: (tableName: string) =>
    apiClient.get<Array<{
      columnName: string
      dataType: string
      columnType: string
      isNullable: string
      columnKey: string
      columnDefault: string | null
      extra: string
      columnComment: string
    }>>(`/metadata/database/tables/${tableName}/columns`),

  /**
   * 导入数据库表到元数据管理
   */
  importDatabaseTable: (tableName: string) =>
    apiClient.post<MetadataTable>('/metadata/database/import', { tableName }),

  /**
   * 批量导入数据库表
   */
  batchImportTables: (tableNames: string[]) =>
    apiClient.post<MetadataTable[]>('/metadata/database/batch-import', { tableNames })
}

export default metadataApi

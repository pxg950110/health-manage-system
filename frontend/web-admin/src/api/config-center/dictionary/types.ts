/**
 * Data Dictionary Type Definitions
 */

/**
 * Dictionary type enumeration
 */
export type DictionaryType = 'STANDARD' | 'BUSINESS' | 'DISEASE' | 'CUSTOM'

/**
 * Dictionary status enumeration
 */
export type DictionaryStatus = 'DRAFT' | 'PUBLISHED' | 'DEPRECATED'

/**
 * Dictionary interface
 */
export interface Dictionary {
  /** Unique identifier */
  id: number
  /** Dictionary code (unique) */
  code: string
  /** Dictionary name */
  name: string
  /** Dictionary type */
  type: DictionaryType
  /** Description */
  description?: string
  /** Parent dictionary code for hierarchical dictionaries */
  parentCode?: string
  /** Tenant ID for multi-tenant support */
  tenantId?: number
  /** Current status */
  status: DictionaryStatus
  /** Current version string */
  currentVersion?: string
  /** Dictionary settings configuration */
  settings?: Record<string, any>
  /** Number of entries in the dictionary */
  entryCount?: number
  /** Creation timestamp */
  createdAt: string
  /** Last update timestamp */
  updatedAt: string
  /** Creator username */
  createdBy?: string
  /** Last updater username */
  updatedBy?: string
}

/**
 * Dictionary entry interface
 */
export interface DictionaryEntry {
  /** Unique identifier */
  id: number
  /** Dictionary code this entry belongs to */
  dictionaryCode: string
  /** Entry code (unique within dictionary) */
  code: string
  /** Entry name/display text */
  name: string
  /** Parent entry code for hierarchical entries */
  parentCode?: string
  /** Sort order for display */
  sortOrder: number
  /** Whether the entry is enabled */
  isEnabled: boolean
  /** Whether the entry is a standard/official entry */
  isStandard: boolean
  /** Additional attributes as key-value pairs */
  attributes?: Record<string, any>
  /** Entry version string */
  version: string
  /** Tenant ID for multi-tenant support */
  tenantId?: number
  /** Creation timestamp */
  createdAt: string
  /** Last update timestamp */
  updatedAt: string
  /** Child entries for hierarchical structure */
  children?: DictionaryEntry[]
}

/**
 * Dictionary version interface
 */
export interface DictionaryVersion {
  /** Unique identifier */
  id: number
  /** Dictionary code */
  dictionaryCode: string
  /** Version string (e.g., "v1.0.0") */
  version: string
  /** Version status */
  status: DictionaryStatus
  /** Change log for this version */
  changeLog?: string
  /** URL to version snapshot file */
  snapshotUrl?: string
  /** Checksum for data integrity */
  checksum?: string
  /** Number of entries in this version */
  entryCount: number
  /** Publication timestamp */
  publishedAt?: string
  /** Publisher username */
  publishedBy?: string
  /** Creation timestamp */
  createdAt: string
}

/**
 * Dictionary query request parameters
 */
export interface DictionaryQueryRequest {
  /** Search keyword (matches code or name) */
  keyword?: string
  /** Filter by dictionary type */
  type?: DictionaryType
  /** Filter by status */
  status?: DictionaryStatus
  /** Filter by tenant ID */
  tenantId?: number
  /** Page number (1-based) */
  pageNum?: number
  /** Page size */
  pageSize?: number
}

/**
 * Entry query request parameters
 */
export interface EntryQueryRequest {
  /** Search keyword (matches code or name) */
  keyword?: string
  /** Filter by version */
  version?: string
  /** Filter by enabled status */
  isEnabled?: boolean
  /** Filter by parent entry code */
  parentCode?: string
  /** Page number (1-based) */
  pageNum?: number
  /** Page size */
  pageSize?: number
}

/**
 * Batch operation request
 */
export interface BatchOperationRequest {
  /** Entry IDs to operate on */
  entryIds: number[]
  /** Operation action */
  action: 'enable' | 'disable' | 'delete'
}

/**
 * Create/Update dictionary DTO
 */
export interface DictionaryDTO {
  /** Dictionary code (required for create) */
  code: string
  /** Dictionary name */
  name: string
  /** Dictionary type */
  type: DictionaryType
  /** Description */
  description?: string
  /** Parent dictionary code */
  parentCode?: string
  /** Dictionary settings */
  settings?: Record<string, any>
}

/**
 * Create/Update entry DTO
 */
export interface DictionaryEntryDTO {
  /** Entry code (required for create) */
  code: string
  /** Entry name/display text */
  name: string
  /** Parent entry code for hierarchical entries */
  parentCode?: string
  /** Sort order for display */
  sortOrder?: number
  /** Whether the entry is enabled */
  isEnabled?: boolean
  /** Additional attributes */
  attributes?: Record<string, any>
}

/**
 * Paginated result wrapper
 */
export interface PageResult<T> {
  /** List of items */
  list: T[]
  /** Total count */
  total: number
  /** Current page number */
  pageNum?: number
  /** Page size */
  pageSize?: number
}

/**
 * Import result interface
 */
export interface ImportResult {
  /** Number of successfully imported entries */
  imported: number
  /** List of error messages */
  errors?: string[]
}

/**
 * Dictionary with system flag
 */
export interface DictionaryWithSystem extends Dictionary {
  /** Whether this is a system dictionary */
  isSystem?: boolean
  /** Version display string */
  version?: string
}

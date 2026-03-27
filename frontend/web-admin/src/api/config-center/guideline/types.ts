/**
 * Guideline Document Type Definitions
 */

/**
 * Guideline type enumeration
 */
export type GuidelineType = 'CLINICAL_GUIDELINE' | 'OPERATION_MANUAL' | 'POLICY'

/**
 * Guideline status enumeration
 */
export type GuidelineStatus = 'DRAFT' | 'REVIEWING' | 'PUBLISHED' | 'ARCHIVED'

/**
 * Guideline document interface
 */
export interface GuidelineDocument {
  /** Unique identifier */
  id: number
  /** Document title */
  title: string
  /** Document type */
  type: GuidelineType
  /** Category */
  category?: string
  /** Sub-category */
  subCategory?: string
  /** Markdown content */
  content?: string
  /** Related diseases */
  relatedDiseases?: string[]
  /** Current version string */
  currentVersion?: string
  /** Document status */
  status: GuidelineStatus
  /** Author username */
  author?: string
  /** Reviewer username */
  reviewer?: string
  /** Review timestamp */
  reviewedAt?: string
  /** Publication timestamp */
  publishedAt?: string
  /** Creation timestamp */
  createdAt: string
  /** Last update timestamp */
  updatedAt: string
}

/**
 * Guideline version interface
 */
export interface GuidelineVersion {
  /** Unique identifier */
  id: number
  /** Guideline document ID */
  guidelineId: number
  /** Version string (e.g., "v1.0.0") */
  version: string
  /** Version status */
  status: GuidelineStatus
  /** Change log for this version */
  changeLog?: string
  /** Content snapshot URL */
  snapshotUrl?: string
  /** Checksum for data integrity */
  checksum?: string
  /** Publisher username */
  publishedBy?: string
  /** Publication timestamp */
  publishedAt?: string
  /** Creation timestamp */
  createdAt: string
}

/**
 * Guideline query request parameters
 */
export interface GuidelineQueryRequest {
  /** Search keyword (matches title) */
  keyword?: string
  /** Filter by document type */
  type?: GuidelineType
  /** Filter by category */
  category?: string
  /** Filter by sub-category */
  subCategory?: string
  /** Filter by status */
  status?: GuidelineStatus
  /** Filter by related disease */
  disease?: string
  /** Page number (1-based) */
  pageNum?: number
  /** Page size */
  pageSize?: number
}

/**
 * Create/Update guideline DTO
 */
export interface GuidelineDTO {
  /** Document title */
  title: string
  /** Document type */
  type: GuidelineType
  /** Category */
  category?: string
  /** Sub-category */
  subCategory?: string
  /** Markdown content */
  content?: string
  /** Related diseases */
  relatedDiseases?: string[]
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
 * Category information
 */
export interface CategoryInfo {
  /** Category code */
  code: string
  /** Category name */
  name: string
  /** Sub-categories */
  children?: CategoryInfo[]
}

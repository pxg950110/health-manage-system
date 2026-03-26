/**
 * Configuration Center Type Definitions
 */

import type { Component } from 'vue'

/**
 * Dashboard statistics
 */
export interface DashboardStats {
  /** Total number of dictionaries */
  dictionaryCount: number
  /** Total number of guideline documents */
  guidelineCount: number
  /** Total number of chronic disease configurations */
  chronicDiseaseCount: number
  /** Number of pending reviews */
  pendingReviewCount: number
  /** Dictionary count change this month */
  dictionaryChange?: number
  /** Guideline count change this month */
  guidelineChange?: number
  /** Chronic disease config status */
  chronicDiseaseStatus?: 'published' | 'draft' | 'mixed'
  /** Pending items description */
  pendingDescription?: string
}

/**
 * Recent change record
 */
export interface RecentChange {
  /** Unique identifier */
  id: number | string
  /** Change type */
  type: 'dictionary' | 'guideline' | 'chronic-disease' | 'cdr-model' | 'ai-model'
  /** Type label for display */
  typeLabel: string
  /** Item name */
  name: string
  /** Action performed */
  action: 'create' | 'update' | 'delete' | 'publish' | 'draft'
  /** Action description */
  actionLabel: string
  /** Version info if applicable */
  version?: string
  /** Timestamp of the change */
  timestamp: string
  /** Relative time display */
  timeAgo: string
  /** User who made the change */
  user?: string
}

/**
 * Quick action item
 */
export interface QuickAction {
  /** Action identifier */
  id: string
  /** Action label */
  label: string
  /** Icon component */
  icon: Component
  /** Route path */
  path: string
  /** Button type */
  type?: 'primary' | 'success' | 'warning' | 'info' | 'danger'
}

/**
 * Dashboard API response wrapper
 */
export interface DashboardResponse<T> {
  code: number
  message: string
  data: T
  timestamp: number
}

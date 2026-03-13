/**
 * Status Helper Utilities
 * Shared status type mapping and utilities for metadata components
 */

import type { TagProps } from 'element-plus'

/**
 * Table status type
 */
export type TableStatus = 'draft' | 'published' | 'archived'

/**
 * Get Element Plus tag type for status
 */
export function getStatusType(status: string): TagProps['type'] {
  const map: Record<string, TagProps['type']> = {
    draft: 'info',
    published: 'success',
    archived: 'warning'
  }
  return map[status] || 'info'
}

/**
 * Get status badge color (for custom styling)
 */
export function getStatusColor(status: string): string {
  const map: Record<string, string> = {
    draft: '#909399',
    published: '#67c23a',
    archived: '#e6a23c'
  }
  return map[status] || '#909399'
}

/**
 * Get status gradient (for statistics cards)
 */
export function getStatusGradient(status: string): string {
  const map: Record<string, { start: string; end: string }> = {
    draft: { start: '#ffecd2', end: '#fcb69f' },
    published: { start: '#84fab0', end: '#8fd3f4' },
    archived: { start: '#e0c3fc', end: '#8ec5fc' }
  }
  const gradient = map[status]
  return gradient ? `linear-gradient(135deg, ${gradient.start} 0%, ${gradient.end} 100%)` : ''
}

/**
 * Status options for dropdowns
 */
export function getStatusOptions(t: (key: string) => string) {
  return [
    { label: t('common.all'), value: undefined },
    { label: t('tableStructure.statusDraft'), value: 'draft' },
    { label: t('tableStructure.statusPublished'), value: 'published' },
    { label: t('tableStructure.statusArchived'), value: 'archived' }
  ]
}

/**
 * Get status label in Chinese
 */
export function getStatusLabel(status: string): string {
  const map: Record<string, string> = {
    draft: '草稿',
    published: '已发布',
    archived: '已归档'
  }
  return map[status] || status
}

/**
 * Check if status allows editing
 */
export function canEditStatus(status: string): boolean {
  return status === 'draft'
}

/**
 * Check if status allows publishing
 */
export function canPublishStatus(status: string): boolean {
  return status === 'draft'
}

/**
 * Check if status allows archiving
 */
export function canArchiveStatus(status: string): boolean {
  return status === 'published'
}

/**
 * Check if status allows deletion
 */
export function canDeleteStatus(status: string): boolean {
  return status === 'draft' || status === 'archived'
}

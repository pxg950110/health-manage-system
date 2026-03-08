-- =============================================
-- Performance Optimization - Additional Indexes
-- Database: PostgreSQL
-- Version: V1.0.1
-- Date: 2026-03-08
-- Description: Add composite indexes for common query patterns
-- =============================================

-- =============================================
-- 1. Composite Indexes for sys_metadata_table
-- =============================================

-- Query: Get active tables by module (filtered by status and deleted)
-- Used in: MetadataTableService.getTablesByModule()
CREATE INDEX IF NOT EXISTS idx_metadata_table_module_status_deleted
    ON sys_metadata_table(module_code, status, is_deleted)
    WHERE is_deleted = false;

-- Query: Get published tables by module
-- Used in: MetadataTableController.getPublishedTables()
CREATE INDEX IF NOT EXISTS idx_metadata_table_published_module
    ON sys_metadata_table(module_code, status)
    WHERE status = 'published' AND is_deleted = false;

-- Query: Search tables by name with status filter
-- Used in: MetadataTableService.searchTables()
CREATE INDEX IF NOT EXISTS idx_metadata_table_name_status
    ON sys_metadata_table(table_name, status)
    WHERE is_deleted = false;

-- Query: Get tables by database table name
-- Used in: MetadataTableService.findByDbTableName()
CREATE INDEX IF NOT EXISTS idx_metadata_table_db_name_deleted
    ON sys_metadata_table(db_table_name, is_deleted)
    WHERE is_deleted = false;

-- Query: Tables created/updated recently (for dashboard)
CREATE INDEX IF NOT EXISTS idx_metadata_table_created_at
    ON sys_metadata_table(created_at DESC)
    WHERE is_deleted = false;

-- Query: Tables by published date
CREATE INDEX IF NOT EXISTS idx_metadata_table_published_at
    ON sys_metadata_table(published_at DESC)
    WHERE published_at IS NOT NULL;

-- =============================================
-- 2. Full-Text Search Indexes
-- =============================================

-- Enable pg_trgm extension for text search
CREATE EXTENSION IF NOT EXISTS pg_trgm;

-- Full-text search on table name and comment
CREATE INDEX IF NOT EXISTS idx_metadata_table_name_trgm
    ON sys_metadata_table USING gin(table_name gin_trgm_ops);

CREATE INDEX IF NOT EXISTS idx_metadata_table_comment_trgm
    ON sys_metadata_table USING gin(table_comment gin_trgm_ops);

-- Full-text search on field name and comment
CREATE INDEX IF NOT EXISTS idx_metadata_field_name_trgm
    ON sys_metadata_field USING gin(field_name gin_trgm_ops);

CREATE INDEX IF NOT EXISTS idx_metadata_field_comment_trgm
    ON sys_metadata_field USING gin(field_code gin_trgm_ops);

-- =============================================
-- 3. Composite Indexes for sys_metadata_field
-- =============================================

-- Query: Get fields for table with ordering
-- Used in: MetadataTableService.getTableById()
CREATE INDEX IF NOT EXISTS idx_metadata_field_table_order
    ON sys_metadata_field(table_id, sort_order ASC);

-- Query: Get primary key fields for table
-- Used in: MetadataFieldService.getPrimaryKeyFields()
CREATE INDEX IF NOT EXISTS idx_metadata_field_table_pk
    ON sys_metadata_field(table_id, is_primary_key)
    WHERE is_primary_key = true;

-- Query: Get fields by type for table
-- Used in: MetadataFieldService.getFieldsByType()
CREATE INDEX IF NOT EXISTS idx_metadata_field_table_type
    ON sys_metadata_field(table_id, field_type);

-- Query: Get system fields
CREATE INDEX IF NOT EXISTS idx_metadata_field_system
    ON sys_metadata_field(is_system);

-- Query: Get non-system fields for editing
CREATE INDEX IF NOT EXISTS idx_metadata_field_table_non_system
    ON sys_metadata_field(table_id, is_system, sort_order)
    WHERE is_system = false;

-- =============================================
-- 4. JSONB Indexes for Configuration Fields
-- =============================================

-- Index for display_config queries
-- Used when filtering by display properties
CREATE INDEX IF NOT EXISTS idx_metadata_table_display_config
    ON sys_metadata_table USING gin(display_config);

CREATE INDEX IF NOT EXISTS idx_metadata_field_display_config
    ON sys_metadata_field USING gin(display_config);

-- Index for permission_config queries
-- Used when checking field-level permissions
CREATE INDEX IF NOT EXISTS idx_metadata_table_permission_config
    ON sys_metadata_table USING gin(permission_config);

-- Index for validation_rule queries
-- Used when validating field constraints
CREATE INDEX IF NOT EXISTS idx_metadata_field_validation_rule
    ON sys_metadata_field USING gin(validation_rule);

-- =============================================
-- 5. Composite Indexes for sys_metadata_relation
-- =============================================

-- Query: Get relations by source and target table
-- Used in: MetadataRelationService.getTableRelations()
CREATE INDEX IF NOT EXISTS idx_metadata_relation_source_target
    ON sys_metadata_relation(source_table_id, target_table_id, is_active);

-- Query: Get active relations by source table
CREATE INDEX IF NOT EXISTS idx_metadata_relation_source_active
    ON sys_metadata_relation(source_table_id, is_active)
    WHERE is_active = true;

-- Query: Get active relations by target table (reverse relations)
CREATE INDEX IF NOT EXISTS idx_metadata_relation_target_active
    ON sys_metadata_relation(target_table_id, is_active)
    WHERE is_active = true;

-- Query: Get relations by type
CREATE INDEX IF NOT EXISTS idx_metadata_relation_type
    ON sys_metadata_relation(relation_type, is_active)
    WHERE is_active = true;

-- Query: Get bidirectional relations
CREATE INDEX IF NOT EXISTS idx_metadata_relation_bidirectional
    ON sys_metadata_relation(is_bidirectional, is_active)
    WHERE is_bidirectional = true AND is_active = true;

-- =============================================
-- 6. Partial Indexes for Common Filters
-- =============================================

-- Query: Count active tables (for statistics)
CREATE INDEX IF NOT EXISTS idx_metadata_table_active_count
    ON sys_metadata_table(id)
    WHERE is_deleted = false;

-- Query: Count tables by status (for statistics)
CREATE INDEX IF NOT EXISTS idx_metadata_table_status_count
    ON sys_metadata_table(status, id)
    WHERE is_deleted = false;

-- Query: Count draft tables
CREATE INDEX IF NOT EXISTS idx_metadata_table_draft
    ON sys_metadata_table(id)
    WHERE status = 'draft' AND is_deleted = false;

-- Query: Count published tables
CREATE INDEX IF NOT EXISTS idx_metadata_table_published
    ON sys_metadata_table(id)
    WHERE status = 'published' AND is_deleted = false;

-- Query: Count archived tables
CREATE INDEX IF NOT EXISTS idx_metadata_table_archived
    ON sys_metadata_table(id)
    WHERE status = 'archived' AND is_deleted = false;

-- =============================================
-- 7. Covering Indexes for Hot Queries
-- =============================================

-- Query: Get table list with basic info (id, code, name, status)
CREATE INDEX IF NOT EXISTS idx_metadata_table_list_covering
    ON sys_metadata_table(module_code, status)
    INCLUDE (table_code, table_name, created_at)
    WHERE is_deleted = false;

-- Query: Get field list with basic info (id, code, name, type)
CREATE INDEX IF NOT EXISTS idx_metadata_field_list_covering
    ON sys_metadata_field(table_id, sort_order)
    INCLUDE (field_code, field_name, field_type, is_nullable);

-- =============================================
-- 8. Index for Concurrent Edit Detection
-- =============================================

-- Index for version-based optimistic locking
-- Add version column if not exists (will be added in entity update)
-- CREATE INDEX IF NOT EXISTS idx_metadata_table_version
--     ON sys_metadata_table(id, version);

-- =============================================
-- 9. Statistics Update
-- =============================================

-- Update table statistics for query optimizer
ANALYZE sys_metadata_table;
ANALYZE sys_metadata_field;
ANALYZE sys_metadata_relation;

-- =============================================
-- 10. Comments for Documentation
-- =============================================

COMMENT ON INDEX idx_metadata_table_module_status_deleted IS
    'Composite index for querying active tables by module and status';

COMMENT ON INDEX idx_metadata_field_table_order IS
    'Covering index for fetching fields in sort order';

COMMENT ON INDEX idx_metadata_relation_source_target IS
    'Composite index for relation lookups between tables';

-- =============================================
-- Complete
-- =============================================

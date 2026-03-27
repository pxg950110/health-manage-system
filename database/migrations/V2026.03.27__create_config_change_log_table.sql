-- =====================================================
-- 统一配置中心 - 审计日志表
-- 版本: V2026.03.27
-- 日期: 2026-03-27
-- 描述: 创建配置变更审计日志表
-- =====================================================

-- -----------------------------------------------------
-- 表 sys_config_change_log - 配置变更日志表
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS sys_config_change_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    module VARCHAR(32) NOT NULL COMMENT '模块: DICTIONARY/GUIDELINE/CHRONIC_DISEASE/CDR_MODEL/TABLE_MODEL/AI_MODEL',
    entity_type VARCHAR(32) NOT NULL COMMENT '实体类型',
    entity_id VARCHAR(64) NOT NULL COMMENT '实体ID',
    action VARCHAR(16) NOT NULL COMMENT '操作: CREATE/UPDATE/DELETE/PUBLISH/ARCHIVE/SUBMIT_REVIEW',
    old_value JSON COMMENT '旧值',
    new_value JSON COMMENT '新值',
    change_summary VARCHAR(512) COMMENT '变更摘要',
    operator VARCHAR(64) COMMENT '操作人',
    operator_ip VARCHAR(64) COMMENT '操作IP',
    operated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    tenant_id BIGINT COMMENT '租户ID',
    INDEX idx_module (module),
    INDEX idx_entity (entity_type, entity_id),
    INDEX idx_operator (operator),
    INDEX idx_operated_at (operated_at),
    INDEX idx_tenant (tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='配置变更日志表';

-- -----------------------------------------------------
-- 表 sys_config_change_log_detail - 变更明细表（可选）
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS sys_config_change_log_detail (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    log_id BIGINT NOT NULL COMMENT '日志ID',
    field_name VARCHAR(64) NOT NULL COMMENT '字段名',
    field_path VARCHAR(256) COMMENT '字段路径（支持嵌套）',
    old_value TEXT COMMENT '旧值',
    new_value TEXT COMMENT '新值',
    change_type VARCHAR(16) COMMENT '变更类型: ADD/MODIFY/DELETE',
    CONSTRAINT fk_detail_log FOREIGN KEY (log_id) REFERENCES sys_config_change_log(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='配置变更明细表';

-- 创建索引
CREATE INDEX idx_detail_log ON sys_config_change_log_detail(log_id);

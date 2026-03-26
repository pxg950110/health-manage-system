-- ============================================================
-- 指南文件管理系统 - 数据库迁移脚本
-- 版本: V2026.03.26.02
-- 描述: 创建指南文件相关的核心表结构
-- 作者: System
-- 创建时间: 2026-03-26
-- ============================================================

-- ------------------------------------------------------------
-- 1. 指南文档表
-- 用途: 存储指南文件的基本信息，支持版本管理、审核流程
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS sys_guideline_document (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    title VARCHAR(256) NOT NULL COMMENT '标题',
    type VARCHAR(32) NOT NULL COMMENT '类型：CLINICAL_GUIDELINE-临床指南/OPERATION_MANUAL-操作手册/POLICY-政策文件',
    category VARCHAR(64) COMMENT '分类',
    sub_category VARCHAR(64) COMMENT '子分类',
    content LONGTEXT COMMENT '内容（Markdown格式）',
    related_diseases JSON COMMENT '关联专病代码列表',
    current_version VARCHAR(32) COMMENT '当前版本',
    status VARCHAR(16) DEFAULT 'DRAFT' COMMENT '状态：DRAFT-草稿/REVIEWING-审核中/PUBLISHED-已发布/ARCHIVED-已归档',
    author VARCHAR(64) COMMENT '作者',
    reviewer VARCHAR(64) COMMENT '审核人',
    reviewed_at TIMESTAMP NULL COMMENT '审核时间',
    published_at TIMESTAMP NULL COMMENT '发布时间',
    tenant_id BIGINT COMMENT '租户ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by VARCHAR(64) COMMENT '创建人',
    updated_by VARCHAR(64) COMMENT '更新人',
    INDEX idx_type (type),
    INDEX idx_category (category),
    INDEX idx_status (status),
    INDEX idx_tenant_id (tenant_id),
    INDEX idx_author (author),
    INDEX idx_published_at (published_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='指南文档表';

-- ------------------------------------------------------------
-- 2. 指南版本表
-- 用途: 管理指南文件的版本历史，支持版本回溯和审计
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS sys_guideline_version (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    document_id BIGINT NOT NULL COMMENT '文档ID',
    version VARCHAR(32) NOT NULL COMMENT '版本号，遵循语义化版本规范',
    content LONGTEXT COMMENT '内容快照（Markdown格式）',
    change_log TEXT COMMENT '变更说明，记录本次版本的主要变更内容',
    status VARCHAR(16) DEFAULT 'DRAFT' COMMENT '状态：DRAFT-草稿/REVIEWING-审核中/PUBLISHED-已发布/ARCHIVED-已归档',
    created_by VARCHAR(64) COMMENT '创建人',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_doc_version (document_id, version),
    INDEX idx_document_id (document_id),
    INDEX idx_version (version),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at),
    FOREIGN KEY (document_id) REFERENCES sys_guideline_document(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='指南版本表';

-- ------------------------------------------------------------
-- 初始化数据：插入示例指南文档
-- ------------------------------------------------------------
-- 注意：以下为示例数据，实际使用时根据业务需求调整

-- 插入临床指南示例
-- INSERT INTO sys_guideline_document (title, type, category, sub_category, content, status, author, created_by)
-- VALUES ('高血压诊疗指南', 'CLINICAL_GUIDELINE', '心血管疾病', '高血压', '# 高血压诊疗指南\n\n## 概述\n...', 'DRAFT', '张医生', 'admin');

-- ============================================================
-- 迁移脚本结束
-- ============================================================

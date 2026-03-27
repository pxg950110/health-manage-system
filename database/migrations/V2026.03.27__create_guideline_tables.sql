-- =====================================================
-- 统一配置中心 - 指南文件管理模块数据库迁移脚本
-- 版本: V2026.03.27
-- 日期: 2026-03-27
-- 描述: 创建指南文档和版本管理相关表
-- =====================================================

-- -----------------------------------------------------
-- 表 sys_guideline_document - 指南文档主表
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS sys_guideline_document (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    title VARCHAR(256) NOT NULL COMMENT '文档标题',
    type VARCHAR(32) NOT NULL COMMENT '文档类型: CLINICAL_GUIDELINE(临床指南)/OPERATION_MANUAL(操作手册)/POLICY(政策文件)',
    category VARCHAR(64) COMMENT '分类',
    sub_category VARCHAR(64) COMMENT '子分类',
    content LONGTEXT COMMENT '文档内容(Markdown格式)',
    related_diseases JSON COMMENT '关联专病代码列表',
    current_version VARCHAR(32) DEFAULT '1.0.0' COMMENT '当前版本号',
    status VARCHAR(16) DEFAULT 'DRAFT' COMMENT '状态: DRAFT(草稿)/REVIEWING(审核中)/PUBLISHED(已发布)/ARCHIVED(已归档)',
    author VARCHAR(64) COMMENT '作者',
    reviewer VARCHAR(64) COMMENT '审核人',
    reviewed_at TIMESTAMP NULL COMMENT '审核时间',
    published_at TIMESTAMP NULL COMMENT '发布时间',
    tenant_id BIGINT COMMENT '租户ID(多租户支持)',
    is_deleted BOOLEAN DEFAULT FALSE COMMENT '是否逻辑删除',
    created_by VARCHAR(64) COMMENT '创建人',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_by VARCHAR(64) COMMENT '更新人',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='指南文档表';

-- 创建索引
CREATE INDEX idx_guideline_doc_type ON sys_guideline_document(type);
CREATE INDEX idx_guideline_doc_category ON sys_guideline_document(category);
CREATE INDEX idx_guideline_doc_status ON sys_guideline_document(status);
CREATE INDEX idx_guideline_doc_tenant ON sys_guideline_document(tenant_id);
CREATE INDEX idx_guideline_doc_created_at ON sys_guideline_document(created_at);
CREATE INDEX idx_guideline_doc_is_deleted ON sys_guideline_document(is_deleted);

-- 全文索引(用于标题搜索)
CREATE FULLTEXT INDEX idx_guideline_doc_title_ft ON sys_guideline_document(title);

-- -----------------------------------------------------
-- 表 sys_guideline_version - 指南文档版本历史表
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS sys_guideline_version (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    document_id BIGINT NOT NULL COMMENT '文档ID',
    version VARCHAR(32) NOT NULL COMMENT '版本号',
    content LONGTEXT COMMENT '内容快照(Markdown)',
    change_log TEXT COMMENT '变更说明',
    status VARCHAR(16) DEFAULT 'DRAFT' COMMENT '版本状态: DRAFT/PUBLISHED/ARCHIVED',
    created_by VARCHAR(64) COMMENT '创建人',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_doc_version (document_id, version),
    CONSTRAINT fk_version_document FOREIGN KEY (document_id) REFERENCES sys_guideline_document(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='指南文档版本表';

-- 创建索引
CREATE INDEX idx_guideline_ver_doc ON sys_guideline_version(document_id);
CREATE INDEX idx_guideline_ver_status ON sys_guideline_version(status);
CREATE INDEX idx_guideline_ver_created_at ON sys_guideline_version(created_at);

-- -----------------------------------------------------
-- 表 sys_guideline_attachment - 指南文档附件表(扩展功能)
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS sys_guideline_attachment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    document_id BIGINT NOT NULL COMMENT '文档ID',
    file_name VARCHAR(256) NOT NULL COMMENT '文件名',
    file_path VARCHAR(512) NOT NULL COMMENT '文件存储路径',
    file_size BIGINT COMMENT '文件大小(字节)',
    file_type VARCHAR(64) COMMENT '文件MIME类型',
    description VARCHAR(512) COMMENT '文件描述',
    created_by VARCHAR(64) COMMENT '上传人',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    CONSTRAINT fk_attachment_document FOREIGN KEY (document_id) REFERENCES sys_guideline_document(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='指南文档附件表';

-- 创建索引
CREATE INDEX idx_guideline_att_doc ON sys_guideline_attachment(document_id);

-- -----------------------------------------------------
-- 初始化示例数据(可选)
-- -----------------------------------------------------
-- INSERT INTO sys_guideline_document (title, type, category, sub_category, content, status, author, created_by)
-- VALUES
--     ('COPD诊疗指南', 'CLINICAL_GUIDELINE', '诊疗规范', '呼吸系统', '# COPD诊疗指南\n\n## 概述\n...', 'DRAFT', 'admin', 'admin'),
--     ('系统操作手册', 'OPERATION_MANUAL', '系统操作', '基础操作', '# 系统操作手册\n\n## 登录\n...', 'DRAFT', 'admin', 'admin');

-- 患者批量导入功能迁移脚本
-- 创建 patient_import_tasks 表存储导入任务记录
-- 版本: V1.0.14
-- 日期: 2024-03-23

-- 创建患者导入任务表
CREATE TABLE IF NOT EXISTS patient_import_tasks (
    id BIGSERIAL PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    task_id VARCHAR(64) NOT NULL UNIQUE,    status VARCHAR(20) NOT NULL DEFAULT 'pending',    total INTEGER DEFAULT 0,    processed INTEGER DEFAULT 1,    success_count INTEGER DEFAULT 1,    failed_count INTEGER DEFAULT 1,    percentage INTEGER DEFAULT 1,    file_name VARCHAR(255),    file_type VARCHAR(20),    match_field VARCHAR(50),    skip_errors BOOLEAN DEFAULT TRUE,    update_existing BOOLEAN DEFAULT FALSE,    dry_run BOOLEAN DEFAULT FALSE,    start_time TIMESTAMP,    end_time TIMESTAMP,    created_by VARCHAR(100),    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建患者导入错误详情表
CREATE TABLE IF NOT EXISTS patient_import_errors (
    id BIGSERIAL PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    task_id VARCHAR(64) NOT NULL,    row_number INTEGER NOT NULL,    field_name VARCHAR(100),    error_message TEXT,    raw_value VARCHAR(500),    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_patient_import_errors_task FOREIGN KEY (task_id) REFERENCES patient_import_tasks(task_id)
)

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_patient_import_tasks_task_id ON patient_import_tasks(task_id);
CREATE INDEX IF NOT EXISTS idx_patient_import_tasks_status ON patient_import_tasks(status);
CREATE INDEX IF NOT EXISTS idx_patient_import_tasks_created_at ON patient_import_tasks(created_at);

-- 添加表注释
COMMENT ON TABLE patient_import_tasks IS '患者批量导入任务表';
COMMENT ON TABLE patient_import_errors IS '患者批量导入错误详情表';

COMMENT ON COLUMN patient_import_tasks.task_id IS '任务唯一标识'
COMMENT ON COLUMN patient_import_tasks.status IS '任务状态: pending/processing/completed/failed'
COMMENT ON COLUMN patient_import_tasks.total IS '总记录数'
COMMENT ON COLUMN patient_import_tasks.processed IS '已处理数'
COMMENT ON COLUMN patient_import_tasks.success_count IS '成功数'
COMMENT ON COLUMN patient_import_tasks.failed_count IS '失败数'
COMMENT ON COLUMN patient_import_tasks.percentage IS '完成百分比'
COMMENT ON COLUMN patient_import_tasks.start_time IS '开始时间'
COMMENT ON COLUMN patient_import_tasks.end_time IS '结束时间'


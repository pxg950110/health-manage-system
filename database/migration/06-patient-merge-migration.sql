-- 患者合并功能迁移脚本
-- 创建 patient_merge_logs 表存储合并日志
-- 版本: V1.0.15
-- 日期: 2024-03-23

-- 创建患者合并日志表
CREATE TABLE IF NOT EXISTS patient_merge_logs (
    id BIGSERIAL PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    master_patient_id BIGINT NOT NULL,
    merged_patient_ids JSON,
    merge_reason TEXT,
    merge_strategy VARCHAR(30) DEFAULT 'MASTER_WINS',
    affected_records JSON,
    snapshot_before JSONB,
    merged_by BIGINT,
    merged_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_rolled_back BOOLEAN DEFAULT FALSE,
    rollback_time TIMESTAMP,
    rolled_back_by BIGINT,
    rollback_reason TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_patient_merge_logs_master FOREIGN KEY (master_patient_id) REFERENCES patients(id)
)

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_patient_merge_logs_master ON patient_merge_logs(master_patient_id);
CREATE INDEX IF NOT EXISTS idx_patient_merge_logs_merged_at ON patient_merge_logs(merged_at);
CREATE INDEX IF NOT EXISTS idx_patient_merge_logs_is_rolled_back ON patient_merge_logs(is_rolled_back);

-- 为患者表添加合并相关字段
ALTER TABLE patients ADD COLUMN IF NOT EXISTS master_id BIGINT;
ALTER TABLE patients ADD COLUMN IF NOT EXISTS merged_at TIMESTAMP;
ALTER TABLE patients ADD COLUMN IF NOT EXISTS merge_status VARCHAR(20) DEFAULT 'active';

-- 添加外键约束
ALTER TABLE patients ADD CONSTRAINT fk_patients_master FOREIGN KEY (master_id) REFERENCES patients(id);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_patients_master_id ON patients(master_id);
CREATE INDEX IF NOT EXISTS idx_patients_merge_status ON patients(merge_status);

-- 添加表注释
COMMENT ON TABLE patient_merge_logs IS '患者合并日志表';
COMMENT ON COLUMN patient_merge_logs.master_patient_id IS '主患者ID（保留的患者）'
COMMENT ON COLUMN patient_merge_logs.merged_patient_ids IS '被合并的患者ID列表（JSON格式）'
COMMENT ON COLUMN patient_merge_logs.merge_strategy IS '合并策略: MASTER_WINS, NEWEST_WINS, MOST_COMPLETE'
COMMENT ON COLUMN patient_merge_logs.snapshot_before IS '合并前的患者数据快照（用于回滚）'
COMMENT ON COLUMN patient_merge_logs.is_rolled_back IS '是否已回滚'

COMMENT ON COLUMN patients.master_id IS '合并后的主患者ID（如果此患者已被合并）'
COMMENT ON COLUMN patients.merge_status IS '合并状态: active, merged, master'


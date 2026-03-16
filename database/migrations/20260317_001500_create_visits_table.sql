-- =====================================================
-- 患者详情页重新设计 - 数据库迁移（简化版）
-- 创建时间: 2026-03-17 00:25
-- 说明: 分离患者属性和就诊属性
-- =====================================================

-- 1. 检查并删除已存在的visits表（开发环境）
DROP TABLE IF EXISTS visits CASCADE;

-- 2. 创建就诊记录表 (visits)
CREATE TABLE visits (
  id SERIAL PRIMARY KEY,
  patient_id INTEGER NOT NULL REFERENCES patients(id) ON DELETE CASCADE,
  
  -- 就诊基本信息
  visit_no VARCHAR(50) UNIQUE,
  visit_type VARCHAR(20) NOT NULL,
  visit_date DATE NOT NULL,
  discharge_date DATE,
  
  -- 科室和医护人员
  department_id INTEGER,
  department_name VARCHAR(100),
  doctor_id INTEGER,
  doctor_name VARCHAR(100),
  nurse_id INTEGER,
  nurse_name VARCHAR(100),
  
  -- 就诊状态和风险
  status VARCHAR(20) NOT NULL DEFAULT 'active',
  risk_level VARCHAR(20) NOT NULL DEFAULT 'low',
  
  -- 诊断信息
  diagnosis TEXT,
  chief_complaint TEXT,
  
  -- 备注
  notes TEXT,
  
  -- 时间戳
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. 创建索引
CREATE INDEX idx_visits_patient_id ON visits(patient_id);
CREATE INDEX idx_visits_status ON visits(status);
CREATE INDEX idx_visits_visit_date ON visits(visit_date);
CREATE INDEX idx_visits_visit_type ON visits(visit_type);

-- 4. 添加表注释
COMMENT ON TABLE visits IS '患者就诊记录表';

-- 5. 为每个患者创建一个就诊记录（迁移status和risk_level）
INSERT INTO visits (
  patient_id,
  visit_no,
  visit_type,
  visit_date,
  status,
  risk_level,
  created_at
)
SELECT 
  id as patient_id,
  'V' || LPAD(id::TEXT, 8, '0') as visit_no,
  'outpatient' as visit_type,
  COALESCE(created_at::DATE, CURRENT_DATE) as visit_date,
  COALESCE(status, 'active') as status,
  COALESCE(risk_level, 'low') as risk_level,
  created_at
FROM patients;

-- 6. 创建更新触发器
CREATE OR REPLACE FUNCTION update_visits_updated_at()
RETURNS TRIGGER AS $$
BEGIN
  NEW.updated_at = CURRENT_TIMESTAMP;
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trigger_visits_updated_at ON visits;
CREATE TRIGGER trigger_visits_updated_at
  BEFORE UPDATE ON visits
  FOR EACH ROW
  EXECUTE FUNCTION update_visits_updated_at();

-- 7. 验证迁移结果
SELECT 
  'visits表记录数' as description,
  COUNT(*) as count
FROM visits

UNION ALL

SELECT 
  'patients表记录数' as description,
  COUNT(*) as count
FROM patients;

-- 8. 查看迁移的数据样本
SELECT 
  v.id,
  v.visit_no,
  v.visit_type,
  v.visit_date,
  v.status,
  v.risk_level,
  p.patient_no,
  p.name as patient_name
FROM visits v
JOIN patients p ON v.patient_id = p.id
ORDER BY v.visit_date DESC
LIMIT 10;

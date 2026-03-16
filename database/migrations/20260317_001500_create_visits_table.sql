-- =====================================================
-- 患者详情页重新设计 - 数据库迁移
-- 创建时间: 2026-03-17 00:15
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
CREATE INDEX idx_visits_department_id ON visits(department_id);

-- 4. 添加表注释
COMMENT ON TABLE visits IS '患者就诊记录表';
COMMENT ON COLUMN visits.id IS '就诊记录ID';
COMMENT ON COLUMN visits.patient_id IS '患者ID';
COMMENT ON COLUMN visits.visit_no IS '就诊号（唯一）';
COMMENT ON COLUMN visits.visit_type IS '就诊类型：outpatient-门诊，inpatient-住院';
COMMENT ON COLUMN visits.visit_date IS '就诊日期';
COMMENT ON COLUMN visits.discharge_date IS '出院日期（仅住院患者）';
COMMENT ON COLUMN visits.department_id IS '科室ID';
COMMENT ON COLUMN visits.department_name IS '科室名称';
COMMENT ON COLUMN visits.doctor_id IS '主治医生ID';
COMMENT ON COLUMN visits.doctor_name IS '主治医生姓名';
COMMENT ON COLUMN visits.nurse_id IS '责任护士ID';
COMMENT ON COLUMN visits.nurse_name IS '责任护士姓名';
COMMENT ON COLUMN visits.status IS '就诊状态：active-进行中，hospitalized-住院中，discharged-已出院，archived-已归档';
COMMENT ON COLUMN visits.risk_level IS '风险等级：low-低风险，medium-中风险，high-高风险，critical-危重';
COMMENT ON COLUMN visits.diagnosis IS '诊断信息';
COMMENT ON COLUMN visits.chief_complaint IS '主诉';
COMMENT ON COLUMN visits.notes IS '备注信息';
COMMENT ON COLUMN visits.created_at IS '创建时间';
COMMENT ON COLUMN visits.updated_at IS '更新时间';

-- 5. 迁移现有数据（从patients表）
INSERT INTO visits (
  patient_id,
  visit_no,
  visit_type,
  visit_date,
  department_id,
  department_name,
  doctor_id,
  doctor_name,
  nurse_id,
  nurse_name,
  status,
  risk_level,
  created_at
)
SELECT 
  id,
  'V' || LPAD(id::TEXT, 8, '0') as visit_no,
  CASE 
    WHEN status = 'hospitalized' THEN 'inpatient'
    ELSE 'outpatient'
  END as visit_type,
  COALESCE(created_at::DATE, CURRENT_DATE) as visit_date,
  department_id,
  department_name,
  doctor_id,
  (SELECT name FROM users WHERE id = p.doctor_id LIMIT 1) as doctor_name,
  nurse_id,
  (SELECT name FROM users WHERE id = p.nurse_id LIMIT 1) as nurse_name,
  COALESCE(status, 'active') as status,
  COALESCE(risk_level, 'low') as risk_level,
  created_at
FROM patients p
WHERE department_id IS NOT NULL 
   OR doctor_id IS NOT NULL 
   OR nurse_id IS NOT NULL
   OR status IS NOT NULL
   OR risk_level IS NOT NULL;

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
  v.department_name,
  v.doctor_name,
  v.status,
  v.risk_level,
  p.patient_no,
  p.name as patient_name
FROM visits v
JOIN patients p ON v.patient_id = p.id
ORDER BY v.visit_date DESC
LIMIT 10;

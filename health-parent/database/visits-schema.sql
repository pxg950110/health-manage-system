-- ============================================
-- 就诊记录表 (visits)
-- ============================================
-- 说明：患者就诊记录，支持患者有多次就诊记录
-- 状态流程：active → hospitalized → discharged → archived

DROP TABLE IF EXISTS visits CASCADE;

CREATE TABLE visits (
    id SERIAL PRIMARY KEY,

    -- 患者信息
    patient_id INTEGER NOT NULL REFERENCES patients(id) ON DELETE CASCADE,

    -- 就诊信息
    visit_no VARCHAR(50) UNIQUE NOT NULL,    -- 就诊号：V + 年月日 + 4位序号
    visit_type VARCHAR(20) NOT NULL,         -- 就诊类型：outpatient（门诊）/ inpatient（住院）
    visit_date DATE NOT NULL,                -- 就诊日期
    discharge_date DATE,                     -- 出院日期（住院类型时使用）

    -- 科室和医护人员
    department_id INTEGER,                   -- 科室ID
    department_name VARCHAR(100),            -- 科室名称（冗余字段，便于查询）
    doctor_id INTEGER,                       -- 医生ID
    doctor_name VARCHAR(100),                -- 医生姓名（冗余字段，便于查询）
    nurse_id INTEGER,                        -- 护士ID
    nurse_name VARCHAR(100),                 -- 护士姓名（冗余字段，便于查询）

    -- 状态和风险
    status VARCHAR(20) NOT NULL DEFAULT 'active',  -- 就诊状态：active（进行中）, hospitalized（住院中）, discharged（已出院）, archived（已归档）
    risk_level VARCHAR(20) DEFAULT 'low',     -- 风险等级：low（低）, medium（中）, high（高）, critical（危急）

    -- 医疗信息
    diagnosis TEXT,                          -- 诊断信息
    chief_complaint TEXT,                     -- 主诉
    notes TEXT,                              -- 备注信息

    -- 时间戳
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,

    -- 约束
    CONSTRAINT valid_visit_type CHECK (visit_type IN ('outpatient', 'inpatient')),
    CONSTRAINT valid_status CHECK (status IN ('active', 'hospitalized', 'discharged', 'archived')),
    CONSTRAINT valid_risk_level CHECK (risk_level IN ('low', 'medium', 'high', 'critical'))
);

-- 创建索引
CREATE INDEX idx_visits_patient_id ON visits(patient_id);
CREATE INDEX idx_visits_visit_no ON visits(visit_no);
CREATE INDEX idx_visits_visit_date ON visits(visit_date DESC);
CREATE INDEX idx_visits_status ON visits(status);
CREATE INDEX idx_visits_department_id ON visits(department_id);
CREATE INDEX idx_visits_doctor_id ON visits(doctor_id);
CREATE INDEX idx_visits_risk_level ON visits(risk_level);

-- 添加注释
COMMENT ON TABLE visits IS '患者就诊记录表';
COMMENT ON COLUMN visits.visit_no IS '就诊号：V + 年月日 + 4位序号';
COMMENT ON COLUMN visits.visit_type IS '就诊类型：outpatient（门诊）/ inpatient（住院）';
COMMENT ON COLUMN visits.status IS '就诊状态：active（进行中）, hospitalized（住院中）, discharged（已出院）, archived（已归档）';
COMMENT ON COLUMN visits.risk_level IS '风险等级：low（低）, medium（中）, high（高）, critical（危急）';
COMMENT ON COLUMN visits.discharge_date IS '出院日期，仅住院类型时使用';

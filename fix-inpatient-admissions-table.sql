-- 修复住院表缺失问题
-- 创建 inpatient_admissions 表

-- 连接到health_management数据库
\c health_management;

-- 创建住院表
CREATE TABLE IF NOT EXISTS inpatient_admissions (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    admission_no VARCHAR(50),
    admission_date TIMESTAMP,
    discharge_date TIMESTAMP,
    dept_code VARCHAR(50),
    dept_name VARCHAR(100),
    ward_code VARCHAR(50),
    bed_no VARCHAR(20),
    attending_doctor_id BIGINT,
    attending_doctor_name VARCHAR(100),
    admission_diagnosis TEXT,
    discharge_diagnosis TEXT,
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_inpatient_patient_id ON inpatient_admissions(patient_id);
CREATE INDEX IF NOT EXISTS idx_inpatient_admission_date ON inpatient_admissions(admission_date);
CREATE INDEX IF NOT EXISTS idx_inpatient_status ON inpatient_admissions(status);

-- 授权
GRANT ALL PRIVILEGES ON TABLE inpatient_admissions TO health_management_user;

-- 插入测试数据（可选）
INSERT INTO inpatient_admissions (patient_id, admission_no, admission_date, dept_code, dept_name, status)
VALUES 
(1, 'ADM20240308001', NOW(), 'DEPT001', '内科', 'ACTIVE'),
(2, 'ADM20240308002', NOW(), 'DEPT002', '外科', 'ACTIVE')
ON CONFLICT (patient_id) DO NOTHING;

-- 验证表创建成功
SELECT 'inpatient_admissions table created successfully' AS result;

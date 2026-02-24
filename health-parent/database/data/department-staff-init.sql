-- 科室和员工字典表初始化脚本
-- PostgreSQL

-- ============================================================================
-- 1. 科室表 (sys_department)
-- ============================================================================
CREATE TABLE IF NOT EXISTS sys_department (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    parent_id BIGINT,
    type VARCHAR(30),
    description VARCHAR(500),
    sort_order INTEGER DEFAULT 0,
    is_enabled INTEGER DEFAULT 1,
    is_system INTEGER DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT fk_department_parent FOREIGN KEY (parent_id) REFERENCES sys_department(id) ON DELETE SET NULL
);

COMMENT ON TABLE sys_department IS '科室字典表';
COMMENT ON COLUMN sys_department.name IS '科室名称';
COMMENT ON COLUMN sys_department.code IS '科室编码';
COMMENT ON COLUMN sys_department.parent_id IS '父科室ID';
COMMENT ON COLUMN sys_department.type IS '科室类型: clinical(临床), medical_tech(医技), administrative(行政), support(后勤)';
COMMENT ON COLUMN sys_department.sort_order IS '排序';
COMMENT ON COLUMN sys_department.is_enabled IS '状态: 1-启用, 0-禁用';
COMMENT ON COLUMN sys_department.is_system IS '是否系统内置: 1-是, 0-否';

CREATE INDEX IF NOT EXISTS idx_department_name ON sys_department(name);
CREATE INDEX IF NOT EXISTS idx_department_code ON sys_department(code);
CREATE INDEX IF NOT EXISTS idx_department_parent_id ON sys_department(parent_id);
CREATE INDEX IF NOT EXISTS idx_department_type ON sys_department(type);
CREATE INDEX IF NOT EXISTS idx_department_is_enabled ON sys_department(is_enabled);

-- ============================================================================
-- 2. 员工表 (sys_staff)
-- ============================================================================
CREATE TABLE IF NOT EXISTS sys_staff (
    id BIGSERIAL PRIMARY KEY,
    employee_no VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(50) NOT NULL,
    department_id BIGINT,
    position VARCHAR(50),
    title VARCHAR(50),
    phone VARCHAR(20),
    email VARCHAR(100),
    gender VARCHAR(1),
    is_active INTEGER DEFAULT 1,
    is_system INTEGER DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT fk_staff_department FOREIGN KEY (department_id) REFERENCES sys_department(id) ON DELETE SET NULL
);

COMMENT ON TABLE sys_staff IS '员工字典表';
COMMENT ON COLUMN sys_staff.employee_no IS '工号';
COMMENT ON COLUMN sys_staff.name IS '姓名';
COMMENT ON COLUMN sys_staff.department_id IS '所属科室ID';
COMMENT ON COLUMN sys_staff.position IS '职位';
COMMENT ON COLUMN sys_staff.title IS '职称';
COMMENT ON COLUMN sys_staff.phone IS '联系电话';
COMMENT ON COLUMN sys_staff.email IS '邮箱';
COMMENT ON COLUMN sys_staff.gender IS '性别: M-男, F-女';
COMMENT ON COLUMN sys_staff.is_active IS '状态: 1-在职, 0-离职';
COMMENT ON COLUMN sys_staff.is_system IS '是否系统内置: 1-是, 0-否';

CREATE INDEX IF NOT EXISTS idx_staff_employee_no ON sys_staff(employee_no);
CREATE INDEX IF NOT EXISTS idx_staff_name ON sys_staff(name);
CREATE INDEX IF NOT EXISTS idx_staff_department_id ON sys_staff(department_id);
CREATE INDEX IF NOT EXISTS idx_staff_is_active ON sys_staff(is_active);

-- ============================================================================
-- 3. 插入初始科室数据
-- ============================================================================
INSERT INTO sys_department (name, code, parent_id, type, description, sort_order, is_enabled, is_system) VALUES
-- 一级科室
('内科', 'DEPT_INTERNAL', NULL, 'clinical', '内科科室', 1, 1, 1),
('外科', 'DEPT_SURGERY', NULL, 'clinical', '外科科室', 2, 1, 1),
('妇产科', 'DEPT_OB_GYN', NULL, 'clinical', '妇产科科室', 3, 1, 1),
('儿科', 'DEPT_PEDIATRICS', NULL, 'clinical', '儿科科室', 4, 1, 1),
('医技科', 'DEPT_MEDICAL_TECH', NULL, 'medical_tech', '医技科室', 5, 1, 1),
('行政部', 'DEPT_ADMIN', NULL, 'administrative', '行政部门', 6, 1, 1),
('后勤部', 'DEPT_SUPPORT', NULL, 'support', '后勤部门', 7, 1, 1);

-- 获取一级科室ID并插入二级科室
INSERT INTO sys_department (name, code, parent_id, type, description, sort_order, is_enabled, is_system)
SELECT '心血管内科', 'DEPT_CARDIOLOGY', id, 'clinical', '心血管内科', 1, 1, 1
FROM sys_department WHERE code = 'DEPT_INTERNAL';

INSERT INTO sys_department (name, code, parent_id, type, description, sort_order, is_enabled, is_system)
SELECT '呼吸内科', 'DEPT_RESPIRATORY', id, 'clinical', '呼吸内科', 2, 1, 1
FROM sys_department WHERE code = 'DEPT_INTERNAL';

INSERT INTO sys_department (name, code, parent_id, type, description, sort_order, is_enabled, is_system)
SELECT '消化内科', 'DEPT_GASTROENTEROLOGY', id, 'clinical', '消化内科', 3, 1, 1
FROM sys_department WHERE code = 'DEPT_INTERNAL';

INSERT INTO sys_department (name, code, parent_id, type, description, sort_order, is_enabled, is_system)
SELECT '神经内科', 'DEPT_NEUROLOGY', id, 'clinical', '神经内科', 4, 1, 1
FROM sys_department WHERE code = 'DEPT_INTERNAL';

INSERT INTO sys_department (name, code, parent_id, type, description, sort_order, is_enabled, is_system)
SELECT '内分泌科', 'DEPT_ENDOCRINOLOGY', id, 'clinical', '内分泌科', 5, 1, 1
FROM sys_department WHERE code = 'DEPT_INTERNAL';

INSERT INTO sys_department (name, code, parent_id, type, description, sort_order, is_enabled, is_system)
SELECT '普通外科', 'DEPT_GENERAL_SURGERY', id, 'clinical', '普通外科', 1, 1, 1
FROM sys_department WHERE code = 'DEPT_SURGERY';

INSERT INTO sys_department (name, code, parent_id, type, description, sort_order, is_enabled, is_system)
SELECT '骨科', 'DEPT_ORTHOPEDICS', id, 'clinical', '骨科', 2, 1, 1
FROM sys_department WHERE code = 'DEPT_SURGERY';

INSERT INTO sys_department (name, code, parent_id, type, description, sort_order, is_enabled, is_system)
SELECT '泌尿外科', 'DEPT_UROLOGY', id, 'clinical', '泌尿外科', 3, 1, 1
FROM sys_department WHERE code = 'DEPT_SURGERY';

INSERT INTO sys_department (name, code, parent_id, type, description, sort_order, is_enabled, is_system)
SELECT '检验科', 'DEPT_LABORATORY', id, 'medical_tech', '检验科', 1, 1, 1
FROM sys_department WHERE code = 'DEPT_MEDICAL_TECH';

INSERT INTO sys_department (name, code, parent_id, type, description, sort_order, is_enabled, is_system)
SELECT '放射科', 'DEPT_RADIOLOGY', id, 'medical_tech', '放射科', 2, 1, 1
FROM sys_department WHERE code = 'DEPT_MEDICAL_TECH';

INSERT INTO sys_department (name, code, parent_id, type, description, sort_order, is_enabled, is_system)
SELECT '药剂科', 'DEPT_PHARMACY', id, 'medical_tech', '药剂科', 3, 1, 1
FROM sys_department WHERE code = 'DEPT_MEDICAL_TECH';

-- ============================================================================
-- 4. 插入初始员工数据
-- ============================================================================
INSERT INTO sys_staff (employee_no, name, department_id, position, title, phone, email, gender, is_active, is_system)
SELECT 'EMP001', '张三', id, '主任医师', '主任医师', '13800138001', 'zhangsan@hospital.com', 'M', 1, 1
FROM sys_department WHERE code = 'DEPT_CARDIOLOGY';

INSERT INTO sys_staff (employee_no, name, department_id, position, title, phone, email, gender, is_active, is_system)
SELECT 'EMP002', '李四', id, '副主任医师', '副主任医师', '13800138002', 'lisi@hospital.com', 'M', 1, 1
FROM sys_department WHERE code = 'DEPT_CARDIOLOGY';

INSERT INTO sys_staff (employee_no, name, department_id, position, title, phone, email, gender, is_active, is_system)
SELECT 'EMP003', '王五', id, '主治医师', '主治医师', '13800138003', 'wangwu@hospital.com', 'M', 1, 1
FROM sys_department WHERE code = 'DEPT_RESPIRATORY';

INSERT INTO sys_staff (employee_no, name, department_id, position, title, phone, email, gender, is_active, is_system)
SELECT 'EMP004', '赵六', id, '住院医师', '住院医师', '13800138004', 'zhaoliu@hospital.com', 'F', 1, 1
FROM sys_department WHERE code = 'DEPT_GASTROENTEROLOGY';

INSERT INTO sys_staff (employee_no, name, department_id, position, title, phone, email, gender, is_active, is_system)
SELECT 'EMP005', '钱七', id, '主任医师', '主任医师', '13800138005', 'qianqi@hospital.com', 'M', 1, 1
FROM sys_department WHERE code = 'DEPT_NEUROLOGY';

INSERT INTO sys_staff (employee_no, name, department_id, position, title, phone, email, gender, is_active, is_system)
SELECT 'EMP006', '孙八', id, '副主任医师', '副主任医师', '13800138006', 'sunba@hospital.com', 'F', 1, 1
FROM sys_department WHERE code = 'DEPT_ENDOCRINOLOGY';

INSERT INTO sys_staff (employee_no, name, department_id, position, title, phone, email, gender, is_active, is_system)
SELECT 'EMP007', '周九', id, '主治医师', '主治医师', '13800138007', 'zhoujiu@hospital.com', 'M', 1, 1
FROM sys_department WHERE code = 'DEPT_GENERAL_SURGERY';

INSERT INTO sys_staff (employee_no, name, department_id, position, title, phone, email, gender, is_active, is_system)
SELECT 'EMP008', '吴十', id, '住院医师', '住院医师', '13800138008', 'wushi@hospital.com', 'F', 1, 1
FROM sys_department WHERE code = 'DEPT_ORTHOPEDICS';

INSERT INTO sys_staff (employee_no, name, department_id, position, title, phone, email, gender, is_active, is_system)
SELECT 'EMP009', '郑十一', id, '主管技师', '副主任技师', '13800138009', 'zhengshiyi@hospital.com', 'M', 1, 1
FROM sys_department WHERE code = 'DEPT_LABORATORY';

INSERT INTO sys_staff (employee_no, name, department_id, position, title, phone, email, gender, is_active, is_system)
SELECT 'EMP010', '王十二', id, '主管药师', '副主任药师', '13800138010', 'wangshier@hospital.com', 'F', 1, 1
FROM sys_department WHERE code = 'DEPT_PHARMACY';

-- ============================================================================
-- 5. 创建触发器自动更新updated_at字段
-- ============================================================================
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_sys_department_updated_at BEFORE UPDATE ON sys_department
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_sys_staff_updated_at BEFORE UPDATE ON sys_staff
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- ============================================================================
-- 完成
-- ============================================================================
SELECT 'Department and Staff tables created successfully!' as status;

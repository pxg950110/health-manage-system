-- ============================================================================
-- 完整测试数据脚本
-- 包含：用户、科室、员工、标签、患者、慢病、随访、问卷、体检、CDR数据
-- ============================================================================

-- 清理旧数据（可选，谨慎使用）
-- TRUNCATE TABLE users, dict_department, dict_staff, dict_tag_category, dict_tag, 
-- patients, chronic_disease_records, follow_up_records, questionnaire_templates, 
-- questionnaire_questions, user_questionnaires, health_exam CASCADE;

-- ============================================================================
-- 1. 用户数据
-- ============================================================================
INSERT INTO users (username, email, hashed_password, full_name, role, is_active, created_at) VALUES
('admin', 'admin@health.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.iW8jTpXl4Qh8VQlB2C', '系统管理员', 'admin', true, CURRENT_TIMESTAMP),
('doctor_wang', 'wang@health.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.iW8jTpXl4Qh8VQlB2C', '王明医生', 'doctor', true, CURRENT_TIMESTAMP),
('doctor_li', 'li@health.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.iW8jTpXl4Qh8VQlB2C', '李华医生', 'doctor', true, CURRENT_TIMESTAMP),
('doctor_zhang', 'zhang@health.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.iW8jTpXl4Qh8VQlB2C', '张伟医生', 'doctor', true, CURRENT_TIMESTAMP),
('nurse_chen', 'chen@health.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.iW8jTpXl4Qh8VQlB2C', '陈小红护士', 'nurse', true, CURRENT_TIMESTAMP),
('nurse_liu', 'liu@health.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.iW8jTpXl4Qh8VQlB2C', '刘芳护士', 'nurse', true, CURRENT_TIMESTAMP),
('operator_zhao', 'zhao@health.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.iW8jTpXl4Qh8VQlB2C', '赵敏操作员', 'operator', true, CURRENT_TIMESTAMP)
ON CONFLICT (username) DO NOTHING;

-- ============================================================================
-- 2. 科室数据
-- ============================================================================
INSERT INTO dict_department (dept_code, dept_name, dept_alias, dept_type, sort_order, created_at) VALUES
('NEIKE', '内科', '内一科', 'clinical', 1, CURRENT_TIMESTAMP),
('WAIKE', '外科', '外一科', 'clinical', 2, CURRENT_TIMESTAMP),
('XINNEI', '心内科', '心血管内科', 'clinical', 3, CURRENT_TIMESTAMP),
('NEIFENMI', '内分泌科', '内分泌', 'clinical', 4, CURRENT_TIMESTAMP),
('SHENNEI', '肾内科', '肾脏内科', 'clinical', 5, CURRENT_TIMESTAMP),
('XIAOHUA', '消化内科', '消化科', 'clinical', 6, CURRENT_TIMESTAMP),
('HUXI', '呼吸内科', '呼吸科', 'clinical', 7, CURRENT_TIMESTAMP),
('SHENJING', '神经内科', '神经科', 'clinical', 8, CURRENT_TIMESTAMP),
('GUKE', '骨科', '骨科', 'clinical', 9, CURRENT_TIMESTAMP),
('FUCHAN', '妇产科', '妇产', 'clinical', 10, CURRENT_TIMESTAMP),
('ERKE', '儿科', '儿科', 'clinical', 11, CURRENT_TIMESTAMP),
('YANKE', '眼科', '眼科', 'clinical', 12, CURRENT_TIMESTAMP),
('ERBIHOU', '耳鼻喉科', '五官科', 'clinical', 13, CURRENT_TIMESTAMP),
('PIFU', '皮肤科', '皮肤', 'clinical', 14, CURRENT_TIMESTAMP),
('JIZHEN', '急诊科', '急诊', 'clinical', 15, CURRENT_TIMESTAMP),
('TIJIAN', '体检中心', '体检', 'clinical', 16, CURRENT_TIMESTAMP),
('MENZHEN', '门诊部', '门诊', 'admin', 17, CURRENT_TIMESTAMP),
('ZHUYUAN', '住院部', '住院', 'admin', 18, CURRENT_TIMESTAMP)
ON CONFLICT (dept_code) DO NOTHING;

-- ============================================================================
-- 3. 员工数据
-- ============================================================================
INSERT INTO dict_staff (staff_code, staff_name, gender, dept_code, title, phone, created_at) VALUES
('S001', '王明', '男', 'XINNEI', '主任医师', '13800138001', CURRENT_TIMESTAMP),
('S002', '李华', '男', 'NEIFENMI', '副主任医师', '13800138002', CURRENT_TIMESTAMP),
('S003', '张伟', '男', 'SHENNEI', '主治医师', '13800138003', CURRENT_TIMESTAMP),
('S004', '陈小红', '女', 'XINNEI', '主管护师', '13800138004', CURRENT_TIMESTAMP),
('S005', '刘芳', '女', 'NEIFENMI', '护师', '13800138005', CURRENT_TIMESTAMP),
('S006', '赵强', '男', 'HUXI', '主任医师', '13800138006', CURRENT_TIMESTAMP),
('S007', '孙丽', '女', 'XIAOHUA', '副主任医师', '13800138007', CURRENT_TIMESTAMP),
('S008', '周杰', '男', 'GUKE', '主治医师', '13800138008', CURRENT_TIMESTAMP),
('S009', '吴敏', '女', 'TIJIAN', '主治医师', '13800138009', CURRENT_TIMESTAMP),
('S010', '郑伟', '男', 'JIZHEN', '副主任医师', '13800138010', CURRENT_TIMESTAMP)
ON CONFLICT (staff_code) DO NOTHING;

-- ============================================================================
-- 4. 标签分类和标签
-- ============================================================================
-- 标签分类
INSERT INTO dict_tag_category (category_code, category_name, description, sort_order) VALUES
('RISK', '风险等级', '患者风险等级评估标签', 1),
('CHRONIC', '慢性病', '慢性病类型标签', 2),
('BEHAVIOR', '行为特征', '患者行为特征标签', 3),
('CARE', '护理需求', '特殊护理需求标签', 4),
('SOCIAL', '社会因素', '社会经济因素标签', 5)
ON CONFLICT (category_code) DO NOTHING;

-- 标签
INSERT INTO dict_tag (tag_code, tag_name, category_id, color, icon, description, is_system, is_active, created_at) VALUES
-- 风险等级标签
('RISK_HIGH', '高风险', 1, '#f56c6c', 'warning', '高风险患者，需重点关注', true, true, CURRENT_TIMESTAMP),
('RISK_MEDIUM', '中风险', 1, '#e6a23c', 'info', '中等风险患者', true, true, CURRENT_TIMESTAMP),
('RISK_LOW', '低风险', 1, '#67c23a', 'success', '低风险患者', true, true, CURRENT_TIMESTAMP),
('RISK_CRITICAL', '危急', 1, '#c45656', 'error', '危急患者，需紧急处理', true, true, CURRENT_TIMESTAMP),
-- 慢性病标签
('CHRONIC_HTN', '高血压', 2, '#409eff', 'first-aid-kit', '高血压患者', true, true, CURRENT_TIMESTAMP),
('CHRONIC_DM', '糖尿病', 2, '#00d4aa', 'first-aid-kit', '糖尿病患者', true, true, CURRENT_TIMESTAMP),
('CHRONIC_CHD', '冠心病', 2, '#f093fb', 'first-aid-kit', '冠心病患者', true, true, CURRENT_TIMESTAMP),
('CHRONIC_COPD', '慢阻肺', 2, '#667eea', 'first-aid-kit', '慢性阻塞性肺疾病', true, true, CURRENT_TIMESTAMP),
('CHRONIC_STROKE', '脑卒中', 2, '#fa709a', 'first-aid-kit', '脑卒中患者', true, true, CURRENT_TIMESTAMP),
('CHRONIC_CKD', '慢性肾病', 2, '#a855f7', 'first-aid-kit', '慢性肾病患者', true, true, CURRENT_TIMESTAMP),
-- 行为特征标签
('BEHAVIOR_SMOKING', '吸烟', 3, '#909399', 'cigarette', '有吸烟史', true, true, CURRENT_TIMESTAMP),
('BEHAVIOR_DRINKING', '饮酒', 3, '#c0c4cc', 'goblet', '有饮酒史', true, true, CURRENT_TIMESTAMP),
('BEHAVIOR_EXERCISE', '规律运动', 3, '#67c23a', 'trophy', '有规律运动习惯', true, true, CURRENT_TIMESTAMP),
-- 护理需求标签
('CARE_OLDER', '高龄护理', 4, '#e6a23c', 'user', '65岁以上需特殊护理', true, true, CURRENT_TIMESTAMP),
('CARE_DISABILITY', '行动不便', 4, '#f56c6c', 'disabled', '行动不便需协助', true, true, CURRENT_TIMESTAMP),
-- 社会因素标签
('SOCIAL_INSURANCE', '医保', 5, '#409eff', 'card', '有医保', true, true, CURRENT_TIMESTAMP),
('SOCIAL_POVERTY', '低保', 5, '#fa709a', 'money', '低保户', true, true, CURRENT_TIMESTAMP)
ON CONFLICT (tag_code) DO NOTHING;

-- ============================================================================
-- 5. 患者数据 (50条)
-- ============================================================================
INSERT INTO patients (patient_no, name, gender, birth_date, id_card, phone, emergency_contact, emergency_phone, province, city, district, address, blood_type, allergies, medical_history, family_history, primary_doctor_id, primary_nurse_id, department_id, status, risk_level, tags, created_at, updated_at) VALUES
('P20240001', '张三', '男', '1965-03-15', '310101196503150011', '13900001001', '张四', '13900001002', '上海市', '浦东新区', '张江镇', '张江路100号', 'A', '["青霉素"]', '["高血压", "糖尿病"]', '["高血压"]', 1, 4, 3, 'active', 'high', '["高血压", "糖尿病", "吸烟"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240002', '李四', '女', '1978-07-22', '310101197807220022', '13900001003', '李五', '13900001004', '上海市', '徐汇区', '漕河泾', '漕河泾路50号', 'B', '[]', '["冠心病"]', '["糖尿病"]', 1, 4, 3, 'active', 'medium', '["冠心病", "饮酒"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240003', '王五', '男', '1955-11-08', '310101195511080033', '13900001005', '王六', '13900001006', '上海市', '黄浦区', '南京东路', '南京东路200号', 'O', '["磺胺类"]', '["脑卒中", "高血压"]', '["脑卒中", "高血压"]', 3, 5, 8, 'active', 'critical', '["脑卒中", "高血压", "高龄"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240004', '赵六', '女', '1982-05-30', '310101198205300044', '13900001007', '赵七', '13900001008', '上海市', '静安区', '静安寺', '南京西路100号', 'AB', '[]', '["糖尿病"]', '[]', 2, 5, 4, 'active', 'low', '["糖尿病"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240005', '钱七', '男', '1970-09-12', '310101197009120055', '13900001009', '钱八', '13900001010', '上海市', '长宁区', '中山公园', '长宁路300号', 'A', '[]', '["慢阻肺"]', '[]', 6, 4, 7, 'active', 'medium', '["慢阻肺", "吸烟"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240006', '孙八', '女', '1968-12-25', '310101196812250066', '13900001011', '孙九', '13900001012', '上海市', '普陀区', '长寿路', '长寿路150号', 'B', '["海鲜"]', '["高血压", "高血脂"]', '["高血压"]', 1, 4, 3, 'hospitalized', 'high', '["高血压", "高龄"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240007', '周九', '男', '1988-02-14', '310101198802140077', '13900001013', '周十', '13900001014', '上海市', '虹口区', '四川北路', '四川北路80号', 'O', '[]', '["肾病"]', '[]', 3, 5, 5, 'active', 'medium', '["慢性肾病"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240008', '吴十', '女', '1975-06-18', '310101197506180088', '13900001015', '吴一', '13900001016', '上海市', '杨浦区', '五角场', '邯郸路220号', 'A', '[]', '["糖尿病", "视网膜病变"]', '["糖尿病"]', 2, 5, 4, 'active', 'high', '["糖尿病", "饮酒"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240009', '郑一', '男', '1960-10-05', '310101196010050099', '13900001017', '郑二', '13900001018', '上海市', '闵行区', '莘庄镇', '莘建路100号', 'B', '["阿司匹林"]', '["冠心病", "高血压"]', '["冠心病"]', 1, 4, 3, 'discharged', 'medium', '["冠心病", "高血压", "高龄"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240010', '王小明', '女', '1990-04-22', '310101199004220010', '13900001019', '王大明', '13900001020', '上海市', '宝山区', '友谊路', '友谊路60号', 'O', '[]', '[]', '[]', NULL, NULL, NULL, 'active', 'low', '[]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240011', '李小红', '女', '1958-08-30', '310101195808300021', '13900001021', '李大强', '13900001022', '上海市', '嘉定区', '嘉定镇', '城中路50号', 'AB', '[]', '["高血压", "糖尿病", "冠心病"]', '["高血压", "糖尿病"]', 1, 4, 3, 'active', 'critical', '["高血压", "糖尿病", "冠心病", "高龄"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240012', '张文华', '男', '1972-01-17', '310101197201170032', '13900001023', '张文明', '13900001024', '上海市', '浦东新区', '陆家嘴', '东方路100号', 'A', '[]', '["痛风"]', '[]', NULL, NULL, NULL, 'active', 'low', '[]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240013', '刘建军', '男', '1963-05-09', '310101196305090043', '13900001025', '刘建民', '13900001026', '上海市', '松江区', '岳阳街道', '中山二路30号', 'B', '["花粉"]', '["高血压"]', '["高血压"]', 1, 4, 3, 'active', 'medium', '["高血压", "吸烟"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240014', '陈美丽', '女', '1985-11-28', '310101198511280054', '13900001027', '陈美华', '13900001028', '上海市', '青浦区', '夏阳街道', '公园路80号', 'O', '[]', '[]', '[]', NULL, NULL, NULL, 'active', 'low', '["规律运动"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240015', '杨志强', '男', '1950-03-06', '310101195003060065', '13900001029', '杨志明', '13900001030', '上海市', '奉贤区', '南桥镇', '人民中路120号', 'A', '[]', '["脑卒中", "高血压", "糖尿病"]', '["高血压", "糖尿病"]', 3, 5, 8, 'hospitalized', 'critical', '["脑卒中", "高血压", "糖尿病", "高龄", "行动不便"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240016', '黄丽娟', '女', '1976-07-14', '310101197607140076', '13900001031', '黄丽华', '13900001032', '上海市', '崇明区', '城桥镇', '八一路60号', 'B', '[]', '["甲状腺功能亢进"]', '[]', 2, 5, 4, 'active', 'low', '[]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240017', '赵国强', '男', '1967-12-03', '310101196712030087', '13900001033', '赵国民', '13900001034', '上海市', '金山区', '石化街道', '卫零路200号', 'O', '[]', '["冠心病", "高血压"]', '["冠心病"]', 1, 4, 3, 'active', 'high', '["冠心病", "高血压", "吸烟", "饮酒"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240018', '孙晓明', '男', '1983-09-20', '310101198309200098', '13900001035', '孙晓华', '13900001036', '上海市', '徐汇区', '田林街道', '田林路130号', 'AB', '[]', '[]', '[]', NULL, NULL, NULL, 'active', 'low', '["规律运动"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240019', '周丽萍', '女', '1961-04-11', '310101196104110109', '13900001037', '周丽华', '13900001038', '上海市', '长宁区', '虹桥街道', '虹桥路180号', 'A', '["牛奶"]', '["糖尿病", "高血压"]', '["糖尿病"]', 2, 5, 4, 'active', 'medium', '["糖尿病", "高血压"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240020', '吴建国', '男', '1953-08-27', '310101195308270110', '13900001039', '吴建民', '13900001040', '上海市', '普陀区', '真如镇', '真华路90号', 'B', '[]', '["慢阻肺", "肺心病"]', '[]', 6, 4, 7, 'active', 'high', '["慢阻肺", "吸烟", "高龄"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240021', '郑秀英', '女', '1970-02-08', '310101197002080121', '13900001041', '郑秀华', '13900001042', '上海市', '虹口区', '嘉兴路', '天宝路70号', 'O', '[]', '["高血压"]', '[]', 1, 4, 3, 'active', 'low', '["高血压"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240022', '王建华', '男', '1965-06-25', '310101196506250132', '13900001043', '王建民', '13900001044', '上海市', '杨浦区', '控江路', '控江路150号', 'A', '[]', '["糖尿病", "高血压", "高血脂"]', '["糖尿病"]', 2, 5, 4, 'active', 'high', '["糖尿病", "高血压", "饮酒"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240023', '李国华', '男', '1957-10-13', '310101195710130143', '13900001045', '李国民', '13900001046', '上海市', '闵行区', '七宝镇', '七莘路200号', 'B', '["碘造影剂"]', '["冠心病"]', '["冠心病"]', 1, 4, 3, 'discharged', 'medium', '["冠心病"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240024', '张秀兰', '女', '1980-01-30', '310101198001300154', '13900001047', '张秀华', '13900001048', '上海市', '宝山区', '淞宝路', '淞宝路100号', 'O', '[]', '[]', '[]', NULL, NULL, NULL, 'active', 'low', '[]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240025', '刘志刚', '男', '1952-05-17', '310101195205170165', '13900001049', '刘志明', '13900001050', '上海市', '嘉定区', '安亭镇', '墨玉路80号', 'AB', '[]', '["脑卒中", "高血压", "糖尿病", "冠心病"]', '["高血压", "糖尿病"]', 3, 5, 8, 'hospitalized', 'critical', '["脑卒中", "高血压", "糖尿病", "冠心病", "高龄", "行动不便"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240026', '陈国庆', '男', '1969-09-04', '310101196909040176', '13900001051', '陈国民', '13900001052', '上海市', '松江区', '九亭镇', '九新公路50号', 'A', '[]', '["高血压"]', '[]', 1, 4, 3, 'active', 'low', '["高血压"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240027', '杨秀芬', '女', '1974-12-21', '310101197412210187', '13900001053', '杨秀华', '13900001054', '上海市', '青浦区', '赵巷镇', '赵兴路30号', 'B', '[]', '["甲状腺功能减退"]', '[]', 2, 5, 4, 'active', 'low', '[]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240028', '黄国强', '男', '1962-04-08', '310101196204080198', '13900001055', '黄国民', '13900001056', '上海市', '奉贤区', '奉城镇', '城中路120号', 'O', '[]', '["高血压", "糖尿病"]', '["高血压"]', 1, 4, 3, 'active', 'medium', '["高血压", "糖尿病", "吸烟"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240029', '赵美玲', '女', '1987-08-15', '310101198708150209', '13900001057', '赵美华', '13900001058', '上海市', '崇明区', '堡镇', '堡镇路60号', 'A', '[]', '[]', '[]', NULL, NULL, NULL, 'active', 'low', '["规律运动"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240030', '孙志伟', '男', '1959-11-02', '310101195911020210', '13900001059', '孙志明', '13900001060', '上海市', '金山区', '朱泾镇', '人民路180号', 'B', '[]', '["冠心病", "高血压", "糖尿病"]', '["冠心病", "高血压"]', 1, 4, 3, 'active', 'high', '["冠心病", "高血压", "糖尿病", "高龄"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240031', '周文静', '女', '1992-03-28', '310101199203280221', '13900001061', '周文明', '13900001062', '上海市', '浦东新区', '三林镇', '三林路150号', 'O', '[]', '[]', '[]', NULL, NULL, NULL, 'active', 'low', '[]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240032', '吴志强', '男', '1966-07-14', '310101196607140232', '13900001063', '吴志明', '13900001064', '上海市', '徐汇区', '龙华街道', '龙华路100号', 'AB', '[]', '["慢阻肺", "高血压"]', '[]', 6, 4, 7, 'active', 'medium', '["慢阻肺", "高血压", "吸烟"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240033', '郑小红', '女', '1979-10-31', '310101197910310243', '13900001065', '郑小华', '13900001066', '上海市', '长宁区', '周家桥', '长宁路200号', 'A', '[]', '["糖尿病"]', '[]', 2, 5, 4, 'active', 'low', '["糖尿病"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240034', '王国华', '男', '1954-02-18', '310101195402180254', '13900001067', '王国明', '13900001068', '上海市', '普陀区', '长征镇', '真光路80号', 'B', '[]', '["脑卒中", "高血压"]', '["高血压"]', 3, 5, 8, 'discharged', 'high', '["脑卒中", "高血压", "高龄"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240035', '李美华', '女', '1971-06-05', '310101197106050265', '13900001069', '李美丽', '13900001070', '上海市', '虹口区', '广中路', '广中路120号', 'O', '[]', '[]', '[]', NULL, NULL, NULL, 'active', 'low', '[]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240036', '张建国', '男', '1964-09-22', '310101196409220276', '13900001071', '张建民', '13900001072', '上海市', '杨浦区', '殷行街道', '殷行路60号', 'A', '[]', '["高血压", "冠心病"]', '[]', 1, 4, 3, 'active', 'medium', '["高血压", "冠心病"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240037', '刘美丽', '女', '1956-01-09', '310101195601090287', '13900001073', '刘美华', '13900001074', '上海市', '闵行区', '梅陇镇', '虹梅路180号', 'B', '[]', '["糖尿病", "高血压", "肾病"]', '["糖尿病"]', 3, 5, 5, 'active', 'high', '["糖尿病", "高血压", "慢性肾病", "高龄"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240038', '陈志明', '男', '1981-05-26', '310101198105260298', '13900001075', '陈志强', '13900001076', '上海市', '宝山区', '大场镇', '沪太路100号', 'O', '[]', '[]', '[]', NULL, NULL, NULL, 'active', 'low', '[]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240039', '杨建英', '女', '1968-08-13', '310101196808130309', '13900001077', '杨建华', '13900001078', '上海市', '嘉定区', '南翔镇', '古猗园路50号', 'AB', '[]', '["高血压"]', '[]', 1, 4, 3, 'active', 'low', '["高血压"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240040', '黄志强', '男', '1960-12-30', '310101196012300310', '13900001079', '黄志明', '13900001080', '上海市', '松江区', '新桥镇', '新镇街80号', 'A', '[]', '["冠心病", "高血压", "糖尿病"]', '["冠心病"]', 1, 4, 3, 'active', 'high', '["冠心病", "高血压", "糖尿病", "高龄"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240041', '赵秀英', '女', '1975-04-16', '310101197504160321', '13900001081', '赵秀华', '13900001082', '上海市', '青浦区', '盈浦街道', '城中西路120号', 'B', '[]', '[]', '[]', NULL, NULL, NULL, 'active', 'low', '[]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240042', '孙国庆', '男', '1951-08-03', '310101195108030332', '13900001083', '孙国民', '13900001084', '上海市', '奉贤区', '海湾镇', '海农公路60号', 'O', '[]', '["脑卒中", "高血压", "糖尿病", "慢阻肺"]', '["高血压"]', 3, 5, 8, 'hospitalized', 'critical', '["脑卒中", "高血压", "糖尿病", "慢阻肺", "高龄", "行动不便"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240043', '周美玲', '女', '1984-11-20', '310101198411200343', '13900001085', '周美华', '13900001086', '上海市', '崇明区', '新海镇', '北沿公路200号', 'A', '[]', '[]', '[]', NULL, NULL, NULL, 'active', 'low', '["规律运动"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240044', '吴建华', '男', '1967-03-07', '310101196703070354', '13900001087', '吴建民', '13900001088', '上海市', '金山区', '枫泾镇', '枫泾路100号', 'B', '[]', '["高血压", "糖尿病"]', '["高血压"]', 1, 4, 3, 'active', 'medium', '["高血压", "糖尿病", "吸烟"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240045', '郑国强', '男', '1958-06-24', '310101195806240365', '13900001089', '郑国民', '13900001090', '上海市', '浦东新区', '高桥镇', '张杨北路80号', 'O', '[]', '["冠心病", "高血压"]', '["冠心病"]', 1, 4, 3, 'active', 'medium', '["冠心病", "高血压"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240046', '王丽萍', '女', '1973-10-11', '310101197310110376', '13900001091', '王丽华', '13900001092', '上海市', '徐汇区', '康健街道', '虹漕南路120号', 'AB', '[]', '["糖尿病"]', '[]', 2, 5, 4, 'active', 'low', '["糖尿病"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240047', '李志刚', '男', '1952-01-28', '310101195201280387', '13900001093', '李志明', '13900001094', '上海市', '长宁区', '新华路', '新华路60号', 'A', '[]', '["高血压", "冠心病", "脑卒中"]', '["高血压", "冠心病"]', 3, 5, 8, 'discharged', 'high', '["高血压", "冠心病", "脑卒中", "高龄"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240048', '张国庆', '男', '1978-05-15', '310101197805150398', '13900001095', '张国民', '13900001096', '上海市', '普陀区', '宜川路', '宜川路180号', 'B', '[]', '[]', '[]', NULL, NULL, NULL, 'active', 'low', '[]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240049', '刘秀芬', '女', '1963-09-02', '310101196309020409', '13900001097', '刘秀华', '13900001098', '上海市', '虹口区', '曲阳路', '曲阳路100号', 'O', '[]', '["高血压", "糖尿病"]', '["高血压"]', 1, 4, 3, 'active', 'medium', '["高血压", "糖尿病"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('P20240050', '陈建英', '女', '1955-12-19', '310101195512190410', '13900001099', '陈建华', '13900001100', '上海市', '杨浦区', '平凉路', '平凉路80号', 'A', '[]', '["冠心病", "高血压", "糖尿病", "肾病"]', '["冠心病", "高血压"]', 1, 4, 3, 'active', 'critical', '["冠心病", "高血压", "糖尿病", "慢性肾病", "高龄"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (patient_no) DO NOTHING;

-- ============================================================================
-- 6. 慢病记录数据
-- ============================================================================
INSERT INTO chronic_disease_records (patient_id, patient_name, patient_no, disease_type_id, disease_name, disease_category, diagnosis_date, diagnosis_hospital, icd_code, severity, stage, management_plan, follow_up_frequency, next_follow_up, status, last_follow_up_date, follow_up_count, risk_score, created_at, updated_at)
SELECT 
    p.id,
    p.name,
    p.patient_no,
    CASE 
        WHEN p.medical_history::text LIKE '%高血压%' THEN 1
        WHEN p.medical_history::text LIKE '%糖尿病%' THEN 2
        WHEN p.medical_history::text LIKE '%冠心病%' THEN 3
        WHEN p.medical_history::text LIKE '%脑卒中%' THEN 4
        ELSE 1
    END,
    CASE 
        WHEN p.medical_history::text LIKE '%高血压%' THEN '高血压'
        WHEN p.medical_history::text LIKE '%糖尿病%' THEN '2型糖尿病'
        WHEN p.medical_history::text LIKE '%冠心病%' THEN '冠心病'
        WHEN p.medical_history::text LIKE '%脑卒中%' THEN '脑梗死'
        ELSE '高血压'
    END,
    CASE 
        WHEN p.medical_history::text LIKE '%高血压%' THEN '心血管'
        WHEN p.medical_history::text LIKE '%糖尿病%' THEN '内分泌'
        WHEN p.medical_history::text LIKE '%冠心病%' THEN '心血管'
        WHEN p.medical_history::text LIKE '%脑卒中%' THEN '神经系统'
        ELSE '心血管'
    END,
    CURRENT_DATE - (random() * 365 * 5)::integer,
    '上海市第一人民医院',
    CASE 
        WHEN p.medical_history::text LIKE '%高血压%' THEN 'I10'
        WHEN p.medical_history::text LIKE '%糖尿病%' THEN 'E11.9'
        WHEN p.medical_history::text LIKE '%冠心病%' THEN 'I25.1'
        WHEN p.medical_history::text LIKE '%脑卒中%' THEN 'I63.9'
        ELSE 'I10'
    END,
    CASE 
        WHEN p.risk_level = 'critical' THEN '重度'
        WHEN p.risk_level = 'high' THEN '中度'
        ELSE '轻度'
    END,
    CASE 
        WHEN p.medical_history::text LIKE '%高血压%' THEN 'I期'
        WHEN p.medical_history::text LIKE '%糖尿病%' THEN 'II期'
        ELSE '稳定期'
    END,
    '定期随访，规律用药，控制饮食，适量运动',
    30,
    CURRENT_DATE + 14,
    'active',
    CURRENT_DATE - (random() * 30)::integer,
    (random() * 10)::integer,
    CASE 
        WHEN p.risk_level = 'critical' THEN 90
        WHEN p.risk_level = 'high' THEN 70
        WHEN p.risk_level = 'medium' THEN 50
        ELSE 30
    END,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM patients p
WHERE p.medical_history::text != '[]' AND p.medical_history IS NOT NULL
LIMIT 80;

-- ============================================================================
-- 7. 随访记录数据
-- ============================================================================
INSERT INTO follow_up_records (chronic_record_id, patient_id, follow_up_type, follow_up_date, symptoms, vital_signs, medication_compliance, lifestyle, condition_assessment, intervention, next_plan, created_at)
SELECT 
    cdr.id,
    cdr.patient_id,
    (ARRAY['门诊随访', '电话随访', '家庭随访', '视频随访'])[floor(random() * 4 + 1)],
    CURRENT_DATE - (random() * 90)::integer,
    (ARRAY['无明显症状', '头晕乏力', '血糖控制不佳', '血压波动', '胸闷气短'])[floor(random() * 5 + 1)],
    jsonb_build_object(
        'bloodPressure', jsonb_build_array(floor(random() * 40 + 100), floor(random() * 20 + 70)),
        'bloodSugar', round(random() * 5 + 5, 1),
        'heartRate', floor(random() * 30 + 70),
        'weight', round(random() * 30 + 50, 1),
        'temperature', 36.5
    ),
    (ARRAY['规律服药', '偶尔漏服', '经常漏服', '自行停药'])[floor(random() * 4 + 1)],
    jsonb_build_object(
        'diet', (ARRAY['规律', '不规律', '控制饮食', '无特殊'])[floor(random() * 4 + 1)],
        'exercise', (ARRAY['每天运动', '每周2-3次', '偶尔运动', '不运动'])[floor(random() * 4 + 1)],
        'smoking', floor(random() * 2) = 1,
        'drinking', floor(random() * 2) = 1
    ),
    (ARRAY['病情稳定', '病情好转', '病情加重', '需进一步观察'])[floor(random() * 4 + 1)],
    (ARRAY['调整用药方案', '加强饮食控制', '建议住院治疗', '继续当前治疗方案', '预约专家会诊'])[floor(random() * 5 + 1)],
    '2周后复诊，监测相关指标',
    CURRENT_TIMESTAMP
FROM chronic_disease_records cdr
LIMIT 100;

-- ============================================================================
-- 8. 问卷模板数据
-- ============================================================================
INSERT INTO questionnaire_templates (title, description, disease_type, category, version, questions, is_active, created_by, created_at, updated_at) VALUES
('高血压患者随访问卷', '用于高血压患者定期随访评估', '高血压', 'chronic', '1.0', '[{"id":1,"questionText":"您最近的血压测量值是多少？","questionType":"text","required":true,"orderNum":1},{"id":2,"questionText":"您是否按时服用降压药物？","questionType":"single","options":"[{\"label\":\"每天按时服用\",\"score\":10},{\"label\":\"偶尔漏服\",\"score\":5},{\"label\":\"经常漏服\",\"score\":2}]","required":true,"orderNum":2},{"id":3,"questionText":"您最近一周的饮食情况如何？","questionType":"single","options":"[{\"label\":\"清淡饮食\",\"score\":10},{\"label\":\"一般\",\"score\":5},{\"label\":\"偏咸\",\"score\":2}]","required":true,"orderNum":3},{"id":4,"questionText":"您最近是否有头晕、头痛等症状？","questionType":"single","options":"[{\"label\":\"无\",\"score\":10},{\"label\":\"偶尔\",\"score\":5},{\"label\":\"经常\",\"score\":2}]","required":true,"orderNum":4},{"id":5,"questionText":"您的运动频率是多少？","questionType":"single","options":"[{\"label\":\"每天运动\",\"score\":10},{\"label\":\"每周2-3次\",\"score\":7},{\"label\":\"偶尔运动\",\"score\":4},{\"label\":\"不运动\",\"score\":1}]","required":true,"orderNum":5}]', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('糖尿病患者血糖监测问卷', '用于糖尿病患者血糖控制情况评估', '2型糖尿病', 'chronic', '1.0', '[{"id":1,"questionText":"您最近一周的空腹血糖平均值是多少？","questionType":"number","options":"{\"min\":3,\"max\":20,\"unit\":\"mmol/L\"}","required":true,"orderNum":1},{"id":2,"questionText":"您最近一周的餐后2小时血糖平均值是多少？","questionType":"number","options":"{\"min\":3,\"max\":25,\"unit\":\"mmol/L\"}","required":true,"orderNum":2},{"id":3,"questionText":"您是否按时使用降糖药物或胰岛素？","questionType":"single","options":"[{\"label\":\"严格按医嘱\",\"score\":10},{\"label\":\"偶尔漏用\",\"score\":5},{\"label\":\"经常漏用\",\"score\":2}]","required":true,"orderNum":3},{"id":4,"questionText":"您最近是否有低血糖症状？","questionType":"single","options":"[{\"label\":\"无\",\"score\":10},{\"label\":\"偶尔\",\"score\":5},{\"label\":\"经常\",\"score\":2}]","required":true,"orderNum":4},{"id":5,"questionText":"您的饮食控制情况如何？","questionType":"scale","options":"{\"min\":0,\"max\":10,\"minLabel\":\"控制很差\",\"maxLabel\":\"控制很好\"}","required":true,"orderNum":5}]', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('冠心病患者生活质量问卷', '用于冠心病患者生活质量评估', '冠心病', 'chronic', '1.0', '[{"id":1,"questionText":"您最近是否有胸闷、胸痛症状？","questionType":"single","options":"[{\"label\":\"无\",\"score\":10},{\"label\":\"偶尔轻微\",\"score\":6},{\"label\":\"经常明显\",\"score\":2}]","required":true,"orderNum":1},{"id":2,"questionText":"您能进行多大强度的体力活动？","questionType":"single","options":"[{\"label\":\"正常体力活动\",\"score\":10},{\"label\":\"中度活动后气促\",\"score\":6},{\"label\":\"轻度活动后气促\",\"score\":3},{\"label\":\"休息时也有症状\",\"score\":1}]","required":true,"orderNum":2},{"id":3,"questionText":"您的睡眠质量如何？","questionType":"scale","options":"{\"min\":0,\"max\":10,\"minLabel\":\"很差\",\"maxLabel\":\"很好\"}","required":true,"orderNum":3},{"id":4,"questionText":"您是否按时服用心脏相关药物？","questionType":"single","options":"[{\"label\":\"严格按医嘱\",\"score\":10},{\"label\":\"偶尔漏服\",\"score\":5},{\"label\":\"经常漏服\",\"score\":2}]","required":true,"orderNum":4}]', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('脑卒中康复评估问卷', '用于脑卒中患者康复情况评估', '脑卒中', 'rehabilitation', '1.0', '[{"id":1,"questionText":"您的肢体活动能力如何？","questionType":"single","options":"[{\"label\":\"正常\",\"score\":10},{\"label\":\"轻微受限\",\"score\":7},{\"label\":\"中度受限\",\"score\":4},{\"label\":\"严重受限\",\"score\":1}]","required":true,"orderNum":1},{"id":2,"questionText":"您的语言表达能力如何？","questionType":"single","options":"[{\"label\":\"正常\",\"score\":10},{\"label\":\"轻微困难\",\"score\":7},{\"label\":\"中度困难\",\"score\":4},{\"label\":\"严重困难\",\"score\":1}]","required":true,"orderNum":2},{"id":3,"questionText":"您的日常生活自理能力如何？","questionType":"scale","options":"{\"min\":0,\"max\":10,\"minLabel\":\"完全依赖\",\"maxLabel\":\"完全自理\"}","required":true,"orderNum":3},{"id":4,"questionText":"您是否按时进行康复训练？","questionType":"single","options":"[{\"label\":\"每天坚持\",\"score\":10},{\"label\":\"每周3-5次\",\"score\":7},{\"label\":\"偶尔\",\"score\":3},{\"label\":\"从不\",\"score\":0}]","required":true,"orderNum":4}]', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('患者满意度调查问卷', '用于评估患者对医疗服务的满意度', NULL, 'satisfaction', '1.0', '[{"id":1,"questionText":"您对就诊环境的满意度？","questionType":"scale","options":"{\"min\":1,\"max\":5,\"minLabel\":\"非常不满意\",\"maxLabel\":\"非常满意\"}","required":true,"orderNum":1},{"id":2,"questionText":"您对医生服务态度的满意度？","questionType":"scale","options":"{\"min\":1,\"max\":5,\"minLabel\":\"非常不满意\",\"maxLabel\":\"非常满意\"}","required":true,"orderNum":2},{"id":3,"questionText":"您对护士服务态度的满意度？","questionType":"scale","options":"{\"min\":1,\"max\":5,\"minLabel\":\"非常不满意\",\"maxLabel\":\"非常满意\"}","required":true,"orderNum":3},{"id":4,"questionText":"您对就医流程的满意度？","questionType":"scale","options":"{\"min\":1,\"max\":5,\"minLabel\":\"非常不满意\",\"maxLabel\":\"非常满意\"}","required":true,"orderNum":4},{"id":5,"questionText":"您的总体满意度？","questionType":"scale","options":"{\"min\":1,\"max\":5,\"minLabel\":\"非常不满意\",\"maxLabel\":\"非常满意\"}","required":true,"orderNum":5}]', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT DO NOTHING;

-- ============================================================================
-- 9. 体检数据
-- ============================================================================
INSERT INTO health_exam (patient_id, exam_no, exam_date, exam_type, exam_org, conclusion, suggestion, created_at)
SELECT 
    p.id,
    'E' || to_char(CURRENT_DATE - (random() * 365)::integer, 'YYYYMMDD') || LPAD(p.id::text, 4, '0'),
    CURRENT_DATE - (random() * 365)::integer,
    (ARRAY['入职体检', '年度体检', '专项体检', '健康体检'])[floor(random() * 4 + 1)],
    '上海市第一人民医院体检中心',
    (ARRAY[
        '血压偏高，建议定期监测血压，必要时就医。',
        '血糖偏高，建议控制饮食，定期复查血糖。',
        '血脂偏高，建议低脂饮食，适量运动。',
        '各项指标基本正常。',
        '肝功能轻度异常，建议复查。',
        '肾功能轻度异常，建议定期监测。'
    ])[floor(random() * 6 + 1)],
    '建议保持健康生活方式，定期体检。',
    CURRENT_TIMESTAMP
FROM patients p
LIMIT 80;

-- ============================================================================
-- 10. 问卷问题数据（关联模板）
-- ============================================================================
INSERT INTO questionnaire_questions (template_id, question_text, question_type, options, required, order_num, created_at)
SELECT 
    qt.id,
    q->>'questionText',
    q->>'questionType',
    q->>'options',
    (q->>'required')::boolean,
    (q->>'orderNum')::integer,
    CURRENT_TIMESTAMP
FROM questionnaire_templates qt,
LATERAL jsonb_array_elements(qt.questions::jsonb) AS q
WHERE qt.questions IS NOT NULL;

-- ============================================================================
-- 输出统计
-- ============================================================================
SELECT '用户' as type, COUNT(*) as count FROM users
UNION ALL
SELECT '科室', COUNT(*) FROM dict_department
UNION ALL
SELECT '员工', COUNT(*) FROM dict_staff
UNION ALL
SELECT '标签分类', COUNT(*) FROM dict_tag_category
UNION ALL
SELECT '标签', COUNT(*) FROM dict_tag
UNION ALL
SELECT '患者', COUNT(*) FROM patients
UNION ALL
SELECT '慢病记录', COUNT(*) FROM chronic_disease_records
UNION ALL
SELECT '随访记录', COUNT(*) FROM follow_up_records
UNION ALL
SELECT '问卷模板', COUNT(*) FROM questionnaire_templates
UNION ALL
SELECT '体检记录', COUNT(*) FROM health_exam;

\echo '================================================'
\echo '测试数据创建完成！'
\echo '================================================'

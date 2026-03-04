-- ============================================================================
-- 健康管理系统 - 测试数据: 员工数据
-- ============================================================================
-- 文件: 05_staff.sql
-- 说明: 创建员工测试数据
-- 数据量: 100名员工
-- ============================================================================

-- 清理现有测试数据
DELETE FROM sys_staff WHERE id BETWEEN 4000 AND 4999;

-- 重置自增ID
ALTER TABLE sys_staff AUTO_INCREMENT = 4000;

-- 插入员工数据
INSERT INTO sys_staff (id, employee_no, name, department_id, position, title, phone, email, gender, is_active, is_system, created_at, updated_at) VALUES

-- ==================== 管理层 (5人) ====================
-- 管理员
(4001, 'ADMIN001', '王建国', 1020, '系统管理员', '高级工程师', '13800000001', 'wangjianguo@hospital.com', 'M', 1, 1, NOW(), NOW()),
(4002, 'ADMIN002', '李美玲', 1020, '信息科长', '高级工程师', '13800000002', 'meiling.li@hospital.com', 'F', 1, 1, NOW(), NOW()),

-- 科室主任
(4003, 'DIR001', '张中华', 1001, '科主任', '主任医师', '13900001001', 'zhangzhonghua@hospital.com', 'M', 1, 1, NOW(), NOW()),
(4004, 'DIR002', '刘晓华', 1002, '科主任', '主任医师', '13900001002', 'liuxiaohua@hospital.com', 'F', 1, 1, NOW(), NOW()),
(4005, 'DIR003', '陈明远', 1017, '科主任', '主任技师', '13900001003', 'chenmingyuan@hospital.com', 'M', 1, 1, NOW(), NOW()),

-- ==================== 心血管内科 (12人) ====================
(4010, 'CARD001', '赵伟', 1001, '医生', '主任医师', '13900002001', 'zhaowei@hospital.com', 'M', 1, 0, NOW(), NOW()),
(4011, 'CARD002', '孙丽', 1001, '医生', '副主任医师', '13900002002', 'sunli@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4012, 'CARD003', '周强', 1001, '医生', '主治医师', '13900002003', 'zhouqiang@hospital.com', 'M', 1, 0, NOW(), NOW()),
(4013, 'CARD004', '吴敏', 1001, '医生', '主治医师', '13900002004', 'wumin@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4014, 'CARD005', '郑杰', 1001, '医生', '住院医师', '13900002005', 'zhengjie@hospital.com', 'M', 1, 0, NOW(), NOW()),
(4015, 'CARD006', '王芳', 1001, '医生', '住院医师', '13900002006', 'wangfang@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4016, 'CARD007', '冯秀兰', 1001, '护士长', '主管护师', '13900002007', 'fengxiulan@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4017, 'CARD008', '陈红', 1001, '护士', '护师', '13900002008', 'chenhong@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4018, 'CARD009', '刘萍', 1001, '护士', '护师', '13900002009', 'liuping@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4019, 'CARD010', '张静', 1001, '护士', '护士', '13900002010', 'zhangjing@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4020, 'CARD011', '李娜', 1001, '护士', '护士', '13900002011', 'lina@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4021, 'CARD012', '赵丽', 1001, '护士', '护士', '13900002012', 'zhaoli@hospital.com', 'F', 1, 0, NOW(), NOW()),

-- ==================== 内分泌科 (10人) ====================
(4030, 'ENDO001', '黄建国', 1002, '医生', '主任医师', '13900003001', 'huangjianguo@hospital.com', 'M', 1, 0, NOW(), NOW()),
(4031, 'ENDO002', '林晓梅', 1002, '医生', '副主任医师', '13900003002', 'linxiaomei@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4032, 'ENDO003', '马超', 1002, '医生', '主治医师', '13900003003', 'machao@hospital.com', 'M', 1, 0, NOW(), NOW()),
(4033, 'ENDO004', '韩雪', 1002, '医生', '住院医师', '13900003004', 'hanxue@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4034, 'ENDO005', '董伟', 1002, '医生', '住院医师', '13900003005', 'dongwei@hospital.com', 'M', 1, 0, NOW(), NOW()),
(4035, 'ENDO006', '梁秀芬', 1002, '护士长', '主管护师', '13900003006', 'liangxiufen@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4036, 'ENDO007', '于红', 1002, '护士', '护师', '13900003007', 'yuhong@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4037, 'ENDO008', '蒋丽', 1002, '护士', '护士', '13900003008', 'jiangli@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4038, 'ENDO009', '袁娜', 1002, '护士', '护士', '13900003009', 'yuanna@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4039, 'ENDO010', '许平', 1002, '护士', '护士', '13900003010', 'xuping@hospital.com', 'F', 1, 0, NOW(), NOW()),

-- ==================== 呼吸内科 (8人) ====================
(4050, 'RESP001', '杨军', 1003, '医生', '主任医师', '13900004001', 'yangjun@hospital.com', 'M', 1, 0, NOW(), NOW()),
(4051, 'RESP002', '曹敏', 1003, '医生', '副主任医师', '13900004002', 'caomin@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4052, 'RESP003', '潘强', 1003, '医生', '主治医师', '13900004003', 'panqiang@hospital.com', 'M', 1, 0, NOW(), NOW()),
(4053, 'RESP004', '魏丽', 1003, '医生', '住院医师', '13900004004', 'weili@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4054, 'RESP005', '苏红梅', 1003, '护士长', '主管护师', '13900004005', 'suhongmei@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4055, 'RESP006', '叶静', 1003, '护士', '护师', '13900004006', 'yejing@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4056, 'RESP007', '吕萍', 1003, '护士', '护士', '13900004007', 'lvping@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4057, 'RESP008', '丁娜', 1003, '护士', '护士', '13900004008', 'dingna@hospital.com', 'F', 1, 0, NOW(), NOW()),

-- ==================== 其他内科 (8人) ====================
(4060, 'GI001', '钱建国', 1004, '医生', '主任医师', '13900005001', 'qianjianguo@hospital.com', 'M', 1, 0, NOW(), NOW()),
(4061, 'NEURO001', '沈明', 1005, '医生', '主任医师', '13900005002', 'shenming@hospital.com', 'M', 1, 0, NOW(), NOW()),
(4062, 'NEPH001', '曾华', 1006, '医生', '副主任医师', '13900005003', 'zenghua@hospital.com', 'M', 1, 0, NOW(), NOW()),
(4063, 'HEMA001', '彭丽', 1007, '医生', '主治医师', '13900005004', 'pengli@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4064, 'GERI001', '鲁强', 1008, '医生', '主任医师', '13900005005', 'luqiang@hospital.com', 'M', 1, 0, NOW(), NOW()),
(4065, 'GI002', '韩梅', 1004, '护士长', '主管护师', '13900005006', 'hanmei@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4066, 'NEURO002', '周秀兰', 1005, '护士长', '主管护师', '13900005007', 'zhouxiulan@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4067, 'NURSE001', '吴芳', 1008, '护士', '护师', '13900005008', 'wufang@hospital.com', 'F', 1, 0, NOW(), NOW()),

-- ==================== 外科科室 (15人) ====================
(4080, 'GSURG001', '徐建国', 1009, '医生', '主任医师', '13900006001', 'xujianguo@hospital.com', 'M', 1, 0, NOW(), NOW()),
(4081, 'GSURG002', '孙美玲', 1009, '医生', '副主任医师', '13900006002', 'sunmeiling@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4082, 'GSURG003', '马强', 1009, '医生', '主治医师', '13900006003', 'maqiang@hospital.com', 'M', 1, 0, NOW(), NOW()),
(4083, 'ORTH001', '郭明', 1010, '医生', '主任医师', '13900006004', 'guoming@hospital.com', 'M', 1, 0, NOW(), NOW()),
(4084, 'ORTH002', '林敏', 1010, '医生', '副主任医师', '13900006005', 'linmin@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4085, 'NEUROSURG001', '高伟', 1011, '医生', '主任医师', '13900006006', 'gaowei@hospital.com', 'M', 1, 0, NOW(), NOW()),
(4086, 'URO001', '何强', 1012, '医生', '副主任医师', '13900006007', 'heqiang@hospital.com', 'M', 1, 0, NOW(), NOW()),
(4087, 'GSURG004', '罗秀兰', 1009, '护士长', '主管护师', '13900006008', 'luoxiulan@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4088, 'ORTH003', '梁红', 1010, '护士长', '主管护师', '13900006009', 'lianghong@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4089, 'SURGN01', '于静', 1009, '护士', '护师', '13900006010', 'yujing@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4090, 'SURGN02', '袁萍', 1009, '护士', '护师', '13900006011', 'yuanping@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4091, 'SURGN03', '许娜', 1010, '护士', '护士', '13900006012', 'xuna@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4092, 'SURGN04', '邓丽', 1011, '护士', '护士', '13900006013', 'dengli@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4093, 'SURGN05', '韩芳', 1012, '护士', '护士', '13900006014', 'hanfang@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4094, 'SURGN06', '曹红', 1009, '护士', '护士', '13900006015', 'caohong@hospital.com', 'F', 1, 0, NOW(), NOW()),

-- ==================== 妇产科 (8人) ====================
(4100, 'OBGYN001', '赵美玲', 1013, '医生', '主任医师', '13900007001', 'zhaomeiling@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4101, 'OBGYN002', '孙丽华', 1013, '医生', '副主任医师', '13900007002', 'sunlihua@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4102, 'OBGYN003', '周敏', 1013, '医生', '主治医师', '13900007003', 'zhoumin@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4103, 'OBGYN004', '吴静', 1013, '护士长', '主管护师', '13900007004', 'wujing@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4104, 'OBGYN005', '郑红', 1013, '护士', '护师', '13900007005', 'zhenghong@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4105, 'OBGYN006', '王芳', 1013, '护士', '护士', '13900007006', 'wangfang@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4106, 'OBGYN007', '冯娜', 1013, '护士', '护士', '13900007007', 'fengna@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4107, 'OBGYN008', '陈丽', 1013, '护士', '护士', '13900007008', 'chenli@hospital.com', 'F', 1, 0, NOW(), NOW()),

-- ==================== 儿科 (6人) ====================
(4120, 'PEDS001', '李建国', 1014, '医生', '主任医师', '13900008001', 'lijianguo@hospital.com', 'M', 1, 0, NOW(), NOW()),
(4121, 'PEDS002', '张美玲', 1014, '医生', '副主任医师', '13900008002', 'zhangmeiling@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4122, 'PEDS003', '刘强', 1014, '医生', '主治医师', '13900008003', 'liuqiang@hospital.com', 'M', 1, 0, NOW(), NOW()),
(4123, 'PEDS004', '黄秀兰', 1014, '护士长', '主管护师', '13900008004', 'huangxiulan@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4124, 'PEDS005', '赵红', 1014, '护士', '护师', '13900008005', 'zhaohong@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4125, 'PEDS006', '孙静', 1014, '护士', '护士', '13900008006', 'sunjing@hospital.com', 'F', 1, 0, NOW(), NOW()),

-- ==================== 医技科室 (18人) ====================
-- 检验科
(4140, 'LAB001', '周伟', 1017, '检验师', '主任技师', '13900009001', 'zhouwei@hospital.com', 'M', 1, 0, NOW(), NOW()),
(4141, 'LAB002', '吴敏', 1017, '检验师', '副主任技师', '13900009002', 'wumin@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4142, 'LAB003', '郑强', 1017, '检验师', '主管技师', '13900009003', 'zhengqiang@hospital.com', 'M', 1, 0, NOW(), NOW()),
(4143, 'LAB004', '冯丽', 1017, '检验师', '技师', '13900009004', 'fengli@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4144, 'LAB005', '陈静', 1017, '检验师', '技师', '13900009005', 'chenjing@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4145, 'LAB006', '王芳', 1017, '检验士', '技士', '13900009006', 'wangfang@hospital.com', 'F', 1, 0, NOW(), NOW()),

-- 放射科
(4150, 'RAD001', '何建国', 1018, '放射科医生', '主任医师', '13900010001', 'hejianguo@hospital.com', 'M', 1, 0, NOW(), NOW()),
(4151, 'RAD002', '高美玲', 1018, '放射科医生', '副主任医师', '13900010002', 'gaomeiling@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4152, 'RAD003', '罗强', 1018, '技师', '主管技师', '13900010003', 'luoqiang@hospital.com', 'M', 1, 0, NOW(), NOW()),
(4153, 'RAD004', '林敏', 1018, '技师', '技师', '13900010004', 'linmin@hospital.com', 'F', 1, 0, NOW(), NOW()),

-- 药剂科
(4160, 'PHARM001', '徐伟', 1019, '药师', '主任药师', '13900011001', 'xuwei@hospital.com', 'M', 1, 0, NOW(), NOW()),
(4161, 'PHARM002', '马丽', 1019, '药师', '副主任药师', '13900011002', 'mali@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4162, 'PHARM003', '曹强', 1019, '药师', '主管药师', '13900011003', 'caoqiang@hospital.com', 'M', 1, 0, NOW(), NOW()),
(4163, 'PHARM004', '袁静', 1019, '药师', '药师', '13900011004', 'yuanjing@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4164, 'PHARM005', '苏芳', 1019, '药师', '药师', '13900011005', 'sufang@hospital.com', 'F', 1, 0, NOW(), NOW()),
(4165, 'PHARM006', '叶红', 1019, '药师', '药士', '13900011006', 'yehong@hospital.com', 'F', 1, 0, NOW(), NOW());

-- 验证插入结果
SELECT
    d.name as department,
    COUNT(s.id) as staff_count
FROM sys_department d
LEFT JOIN sys_staff s ON d.id = s.department_id AND s.id BETWEEN 4000 AND 4999
WHERE d.id BETWEEN 1000 AND 1999
GROUP BY d.id, d.name
ORDER BY d.id;

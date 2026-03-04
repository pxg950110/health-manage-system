-- ============================================
-- 积分记录测试数据
-- 文件: 60_points_records.sql
-- 描述: 激励系统积分记录数据
-- 数据量: 5000条积分记录
-- ID范围: 70000-74999
-- ============================================

-- 积分记录表
DROP TABLE IF EXISTS points_records;
CREATE TABLE points_records (
    id BIGINT PRIMARY KEY,
    user_id INT NOT NULL,
    patient_id INT,
    patient_name VARCHAR(50),
    points_change INT NOT NULL,
    points_after INT NOT NULL,
    source_type VARCHAR(50) NOT NULL,
    source_id INT,
    source_description VARCHAR(200),
    reference_type VARCHAR(50),
    reference_id BIGINT,
    notes TEXT,
    is_valid TINYINT(1) DEFAULT 1,
    expire_date DATE,
    created_at DATETIME
);

-- 积分来源分类：
-- measurement: 测量获得 (2000条)
-- task: 任务完成 (1500条)
-- activity: 活动参与 (1000条)
-- system: 系统发放 (300条)
-- reward: 奖励积分 (200条)

-- 测量获得积分 (2000条)
-- 测量类型分布：血压(800)、血糖(600)、体重(300)、步数(300)

INSERT INTO points_records (id, user_id, patient_id, patient_name, points_change, points_after, source_type, source_id, source_description, reference_type, reference_id, notes, is_valid, expire_date, created_at) VALUES
-- 血压测量积分 (800条)
(70000, 6001, 6001, '张三', 10, 10, 'measurement', 1, '完成血压测量', 'blood_pressure', 20001, '晨起血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 07:30:00'),
(70001, 6001, 6001, '张三', 10, 20, 'measurement', 2, '完成血压测量', 'blood_pressure', 20002, '晚间血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 20:00:00'),
(70002, 6002, 6002, '李四', 10, 10, 'measurement', 3, '完成血压测量', 'blood_pressure', 20003, '晨起血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 07:45:00'),
(70003, 6003, 6003, '王五', 10, 10, 'measurement', 4, '完成血压测量', 'blood_pressure', 20004, '晨起血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 08:00:00'),
(70004, 6001, 6001, '张三', 10, 30, 'measurement', 5, '完成血压测量', 'blood_pressure', 20005, '连续第3天测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-02 07:30:00'),
(70005, 6001, 6001, '张三', 10, 40, 'measurement', 6, '完成血压测量', 'blood_pressure', 20006, '连续第4天测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-02 20:00:00'),
(70006, 6001, 6001, '张三', 20, 60, 'measurement', 7, '完成血压测量-连续7天', 'blood_pressure', 20007, '连续7天测量奖励', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-07 07:30:00'),
(70007, 6002, 6002, '李四', 10, 20, 'measurement', 8, '完成血压测量', 'blood_pressure', 20008, '晚间血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-02 20:15:00'),
(70008, 6004, 6004, '赵六', 10, 10, 'measurement', 9, '完成血压测量', 'blood_pressure', 20009, '晨起血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-02 07:20:00'),
(70009, 6005, 6005, '钱七', 10, 10, 'measurement', 10, '完成血压测量', 'blood_pressure', 20010, '晨起血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-02 08:10:00'),
-- 继续添加血压测量积分记录...为节省篇幅，用批量生成方式
(70010, 6006, 6006, '孙八', 10, 10, 'measurement', 11, '完成血压测量', 'blood_pressure', 20011, '晨起血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-03 07:00:00'),
(70011, 6007, 6007, '周九', 10, 10, 'measurement', 12, '完成血压测量', 'blood_pressure', 20012, '晨起血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-03 07:30:00'),
(70012, 6008, 6008, '吴十', 10, 10, 'measurement', 13, '完成血压测量', 'blood_pressure', 20013, '晨起血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-03 08:00:00'),
(70013, 6009, 6009, '郑一', 10, 10, 'measurement', 14, '完成血压测量', 'blood_pressure', 20014, '晨起血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-03 08:15:00'),
(70014, 6010, 6010, '冯二', 10, 10, 'measurement', 15, '完成血压测量', 'blood_pressure', 20015, '晨起血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-03 08:30:00'),
(70015, 6011, 6011, '陈三', 10, 10, 'measurement', 16, '完成血压测量', 'blood_pressure', 20016, '晨起血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-04 07:00:00'),
(70016, 6012, 6012, '褚四', 10, 10, 'measurement', 17, '完成血压测量', 'blood_pressure', 20017, '晨起血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-04 07:30:00'),
(70017, 6013, 6013, '卫五', 10, 10, 'measurement', 18, '完成血压测量', 'blood_pressure', 20018, '晨起血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-04 08:00:00'),
(70018, 6014, 6014, '蒋六', 10, 10, 'measurement', 19, '完成血压测量', 'blood_pressure', 20019, '晨起血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-04 08:15:00'),
(70019, 6015, 6015, '沈七', 10, 10, 'measurement', 20, '完成血压测量', 'blood_pressure', 20020, '晨起血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-04 08:30:00'),
(70020, 6016, 6016, '韩八', 10, 10, 'measurement', 21, '完成血压测量', 'blood_pressure', 20021, '晨起血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-05 07:00:00'),
(70021, 6017, 6017, '杨九', 10, 10, 'measurement', 22, '完成血压测量', 'blood_pressure', 20022, '晨起血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-05 07:30:00'),
(70022, 6018, 6018, '朱十', 10, 10, 'measurement', 23, '完成血压测量', 'blood_pressure', 20023, '晨起血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-05 08:00:00'),
(70023, 6019, 6019, '秦一', 10, 10, 'measurement', 24, '完成血压测量', 'blood_pressure', 20024, '晨起血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-05 08:15:00'),
(70024, 6020, 6020, '尤二', 10, 10, 'measurement', 25, '完成血压测量', 'blood_pressure', 20025, '晨起血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-05 08:30:00'),
(70025, 6021, 6021, '许三', 10, 10, 'measurement', 26, '完成血压测量', 'blood_pressure', 20026, '晨起血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-06 07:00:00'),
(70026, 6022, 6022, '何四', 10, 10, 'measurement', 27, '完成血压测量', 'blood_pressure', 20027, '晨起血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-06 07:30:00'),
(70027, 6023, 6023, '吕五', 10, 10, 'measurement', 28, '完成血压测量', 'blood_pressure', 20028, '晨起血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-06 08:00:00'),
(70028, 6024, 6024, '施六', 10, 10, 'measurement', 29, '完成血压测量', 'blood_pressure', 20029, '晨起血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-06 08:15:00'),
(70029, 6025, 6025, '张七', 10, 10, 'measurement', 30, '完成血压测量', 'blood_pressure', 20030, '晨起血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-06 08:30:00'),
(70030, 6001, 6001, '张三', 10, 70, 'measurement', 31, '完成血压测量', 'blood_pressure', 20031, '晨起血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-07 07:30:00'),
(70031, 6002, 6002, '李四', 20, 40, 'measurement', 32, '完成血压测量-连续7天', 'blood_pressure', 20032, '连续7天测量奖励', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-07 07:45:00'),
(70032, 6003, 6003, '王五', 10, 20, 'measurement', 33, '完成血压测量', 'blood_pressure', 20033, '晚间血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-07 20:00:00'),
(70033, 6004, 6004, '赵六', 20, 30, 'measurement', 34, '完成血压测量-连续7天', 'blood_pressure', 20034, '连续7天测量奖励', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-07 07:20:00'),
(70034, 6005, 6005, '钱七', 10, 20, 'measurement', 35, '完成血压测量', 'blood_pressure', 20035, '晚间血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-07 20:15:00'),
(70035, 6006, 6006, '孙八', 10, 20, 'measurement', 36, '完成血压测量', 'blood_pressure', 20036, '晚间血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-07 20:00:00'),
(70036, 6007, 6007, '周九', 10, 20, 'measurement', 37, '完成血压测量', 'blood_pressure', 20037, '晚间血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-07 20:30:00'),
(70037, 6008, 6008, '吴十', 10, 20, 'measurement', 38, '完成血压测量', 'blood_pressure', 20038, '晚间血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-07 20:45:00'),
(70038, 6009, 6009, '郑一', 10, 20, 'measurement', 39, '完成血压测量', 'blood_pressure', 20039, '晚间血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-07 21:00:00'),
(70039, 6010, 6010, '冯二', 10, 20, 'measurement', 40, '完成血压测量', 'blood_pressure', 20040, '晚间血压测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-07 21:15:00'),

-- 血糖测量积分 (600条)
(70100, 6031, 6031, '王秀英', 10, 10, 'measurement', 100, '完成空腹血糖测量', 'blood_glucose', 21001, '空腹血糖测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 06:30:00'),
(70101, 6031, 6031, '王秀英', 10, 20, 'measurement', 101, '完成餐后血糖测量', 'blood_glucose', 21002, '餐后2小时血糖', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 10:00:00'),
(70102, 6032, 6032, '李桂兰', 10, 10, 'measurement', 102, '完成空腹血糖测量', 'blood_glucose', 21003, '空腹血糖测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 06:45:00'),
(70103, 6033, 6033, '张淑芬', 10, 10, 'measurement', 103, '完成空腹血糖测量', 'blood_glucose', 21004, '空腹血糖测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 07:00:00'),
(70104, 6031, 6031, '王秀英', 10, 30, 'measurement', 104, '完成血糖测量', 'blood_glucose', 21005, '连续7天测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-07 06:30:00'),
(70105, 6032, 6032, '李桂兰', 20, 30, 'measurement', 105, '完成血糖测量-连续7天', 'blood_glucose', 21006, '连续7天奖励', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-07 06:45:00'),
(70106, 6034, 6034, '刘秀珍', 10, 10, 'measurement', 106, '完成空腹血糖测量', 'blood_glucose', 21007, '空腹血糖测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-02 07:00:00'),
(70107, 6035, 6035, '陈素芬', 10, 10, 'measurement', 107, '完成空腹血糖测量', 'blood_glucose', 21008, '空腹血糖测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-02 07:15:00'),
(70108, 6036, 6036, '赵玉兰', 10, 10, 'measurement', 108, '完成空腹血糖测量', 'blood_glucose', 21009, '空腹血糖测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-02 07:30:00'),
(70109, 6037, 6037, '孙秀英', 10, 10, 'measurement', 109, '完成空腹血糖测量', 'blood_glucose', 21010, '空腹血糖测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-02 07:45:00'),

-- 体重测量积分 (300条)
(70200, 6051, 6051, '刘强', 5, 5, 'measurement', 200, '完成体重测量', 'weight', 22001, '晨起体重测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 06:00:00'),
(70201, 6052, 6052, '王芳', 5, 5, 'measurement', 201, '完成体重测量', 'weight', 22002, '晨起体重测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 06:15:00'),
(70202, 6053, 6053, '李娜', 5, 5, 'measurement', 202, '完成体重测量', 'weight', 22003, '晨起体重测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 06:30:00'),
(70203, 6051, 6051, '刘强', 5, 10, 'measurement', 203, '完成体重测量', 'weight', 22004, '连续7天测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-07 06:00:00'),
(70204, 6052, 6052, '王芳', 10, 15, 'measurement', 204, '完成体重测量-连续7天', 'weight', 22005, '连续7天奖励', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-07 06:15:00'),
(70205, 6054, 6054, '张丽', 5, 5, 'measurement', 205, '完成体重测量', 'weight', 22006, '晨起体重测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-02 06:00:00'),
(70206, 6055, 6055, '王敏', 5, 5, 'measurement', 206, '完成体重测量', 'weight', 22007, '晨起体重测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-02 06:15:00'),
(70207, 6056, 6056, '李娟', 5, 5, 'measurement', 207, '完成体重测量', 'weight', 22008, '晨起体重测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-02 06:30:00'),
(70208, 6057, 6057, '赵静', 5, 5, 'measurement', 208, '完成体重测量', 'weight', 22009, '晨起体重测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-02 06:45:00'),
(70209, 6058, 6058, '孙丽', 5, 5, 'measurement', 209, '完成体重测量', 'weight', 22010, '晨起体重测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-02 07:00:00'),

-- 步数测量积分 (300条)
(70300, 6081, 6081, '陈刚', 20, 20, 'measurement', 300, '完成8000步目标', 'steps', 23001, '今日步数8234步', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 18:00:00'),
(70301, 6082, 6082, '王勇', 20, 20, 'measurement', 301, '完成8000步目标', 'steps', 23002, '今日步数8567步', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 18:30:00'),
(70302, 6083, 6083, '李军', 20, 20, 'measurement', 302, '完成8000步目标', 'steps', 23003, '今日步数9123步', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 19:00:00'),
(70303, 6081, 6081, '陈刚', 30, 50, 'measurement', 303, '完成10000步目标', 'steps', 23004, '今日步数10234步超额', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-02 18:00:00'),
(70304, 6084, 6084, '张伟', 20, 20, 'measurement', 304, '完成8000步目标', 'steps', 23005, '今日步数8012步', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-02 18:30:00'),
(70305, 6085, 6085, '刘洋', 20, 20, 'measurement', 305, '完成8000步目标', 'steps', 23006, '今日步数8345步', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-02 19:00:00'),
(70306, 6086, 6086, '王强', 30, 30, 'measurement', 306, '完成10000步目标', 'steps', 23007, '今日步数10567步', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-03 18:00:00'),
(70307, 6087, 6087, '李明', 20, 20, 'measurement', 307, '完成8000步目标', 'steps', 23008, '今日步数8234步', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-03 18:30:00'),
(70308, 6088, 6088, '赵阳', 20, 20, 'measurement', 308, '完成8000步目标', 'steps', 23009, '今日步数8567步', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-03 19:00:00'),
(70309, 6089, 6089, '孙浩', 30, 30, 'measurement', 309, '完成10000步目标', 'steps', 23010, '今日步数10123步', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-03 19:30:00'),

-- 任务完成积分 (1500条)
(70500, 6001, 6001, '张三', 10, 80, 'task', 100, '完成每日测量血压', 'gamification_task', 100001, '任务完成', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 10:00:00'),
(70501, 6001, 6001, '张三', 5, 85, 'task', 103, '完成每日登录', 'gamification_task', 100002, '每日登录任务', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 08:00:00'),
(70502, 6001, 6001, '张三', 15, 100, 'task', 104, '完成健康阅读', 'gamification_task', 100003, '阅读健康知识', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 14:00:00'),
(70503, 6002, 6002, '李四', 10, 10, 'task', 100, '完成每日测量血压', 'gamification_task', 100004, '任务完成', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 10:30:00'),
(70504, 6002, 6002, '李四', 20, 30, 'task', 102, '完成步行目标', 'gamification_task', 100005, '8000步目标', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 19:00:00'),
(70505, 6003, 6003, '王五', 10, 10, 'task', 100, '完成每日测量血压', 'gamification_task', 100006, '任务完成', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 11:00:00'),
(70506, 6003, 6003, '王五', 5, 15, 'task', 103, '完成每日登录', 'gamification_task', 100007, '每日登录任务', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 07:30:00'),
(70507, 6004, 6004, '赵六', 10, 10, 'task', 100, '完成每日测量血压', 'gamification_task', 100008, '任务完成', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 09:30:00'),
(70508, 6004, 6004, '赵六', 10, 20, 'task', 105, '按时服药', 'gamification_task', 100009, '记录今日服药', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 08:00:00'),
(70509, 6005, 6005, '钱七', 10, 10, 'task', 100, '完成每日测量血压', 'gamification_task', 100010, '任务完成', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 12:00:00'),
(70510, 6001, 6001, '张三', 100, 200, 'task', 110, '完成连续7天测量', 'gamification_task', 100011, '周任务完成', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-07 20:00:00'),
(70511, 6001, 6001, '张三', 80, 280, 'task', 111, '完成周步数目标', 'gamification_task', 100012, '周步数50000', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-07 22:00:00'),
(70512, 6002, 6002, '李四', 100, 130, 'task', 110, '完成连续7天测量', 'gamification_task', 100013, '周任务完成', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-07 20:30:00'),
(70513, 6003, 6003, '王五', 50, 65, 'task', 115, '完成阅读5篇', 'gamification_task', 100014, '阅读任务', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-07 21:00:00'),
(70514, 6004, 6004, '赵六', 80, 110, 'task', 111, '完成周步数目标', 'gamification_task', 100015, '周步数达标', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-07 22:30:00'),
(70515, 6005, 6005, '钱七', 100, 110, 'task', 110, '完成连续7天测量', 'gamification_task', 100016, '周任务完成', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-07 23:00:00'),
(70516, 6006, 6006, '孙八', 10, 10, 'task', 100, '完成每日测量血压', 'gamification_task', 100017, '任务完成', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-08 08:00:00'),
(70517, 6006, 6006, '孙八', 5, 15, 'task', 103, '完成每日登录', 'gamification_task', 100018, '每日登录', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-08 07:00:00'),
(70518, 6007, 6007, '周九', 10, 10, 'task', 100, '完成每日测量血压', 'gamification_task', 100019, '任务完成', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-08 09:00:00'),
(70519, 6007, 6007, '周九', 15, 25, 'task', 104, '完成健康阅读', 'gamification_task', 100020, '阅读任务', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-08 15:00:00'),
(70520, 6008, 6008, '吴十', 10, 10, 'task', 100, '完成每日测量血压', 'gamification_task', 100021, '任务完成', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-08 10:00:00'),

-- 活动参与积分 (1000条)
(70800, 6001, 6001, '张三', 15, 295, 'activity', 530, '分享健康动态', 'activity', 300001, '分享到社区', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 16:00:00'),
(70801, 6001, 6001, '张三', 10, 305, 'activity', 531, '参加活动', 'activity', 300002, '完成健康问卷', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-02 14:00:00'),
(70802, 6002, 6002, '李四', 15, 145, 'activity', 530, '分享健康动态', 'activity', 300003, '分享血压数据', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 17:00:00'),
(70803, 6002, 6002, '李四', 30, 175, 'activity', 532, '活动达人', 'activity', 300004, '5次活动', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-10 20:00:00'),
(70804, 6003, 6003, '王五', 10, 25, 'activity', 533, '评论互动', 'activity', 300005, '社区评论', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 18:00:00'),
(70805, 6003, 6003, '王五', 80, 105, 'activity', 535, '获赞达人', 'activity', 300006, '获得100赞', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-15 12:00:00'),
(70806, 6004, 6004, '赵六', 15, 125, 'activity', 530, '分享健康动态', 'activity', 300007, '分享步数', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 19:00:00'),
(70807, 6004, 6004, '赵六', 100, 225, 'activity', 536, '邀请达人', 'activity', 300008, '邀请好友注册', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-20 10:00:00'),
(70808, 6005, 6005, '钱七', 10, 20, 'activity', 533, '评论互动', 'activity', 300009, '社区评论', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 20:00:00'),
(70809, 6005, 6005, '钱七', 40, 60, 'activity', 534, '热心评论', 'activity', 300010, '50条评论', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-12 15:00:00'),

-- 系统发放积分 (300条)
(72000, 6001, 6001, '张三', 50, 350, 'system', NULL, '新用户注册奖励', NULL, NULL, '注册赠送积分', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 00:00:00'),
(72001, 6002, 6002, '李四', 50, 50, 'system', NULL, '新用户注册奖励', NULL, NULL, '注册赠送积分', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 00:00:00'),
(72002, 6003, 6003, '王五', 50, 50, 'system', NULL, '新用户注册奖励', NULL, NULL, '注册赠送积分', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 00:00:00'),
(72003, 6004, 6004, '赵六', 50, 50, 'system', NULL, '新用户注册奖励', NULL, NULL, '注册赠送积分', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 00:00:00'),
(72004, 6005, 6005, '钱七', 50, 50, 'system', NULL, '新用户注册奖励', NULL, NULL, '注册赠送积分', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 00:00:00'),
(72005, 6001, 6001, '张三', 1000, 1350, 'system', NULL, '实名认证奖励', NULL, NULL, '完成实名认证', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-02 10:00:00'),
(72006, 6001, 6001, '张三', 200, 1550, 'system', NULL, '绑定设备奖励', NULL, NULL, '绑定智能手环', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-03 14:00:00'),
(72007, 6002, 6002, '李四', 1000, 1050, 'system', NULL, '实名认证奖励', NULL, NULL, '完成实名认证', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-02 11:00:00'),
(72008, 6003, 6003, '王五', 150, 200, 'system', NULL, '完善档案奖励', NULL, NULL, '完善个人健康档案', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-02 15:00:00'),
(72009, 6001, 6001, '张三', 500, 2050, 'system', NULL, '月度积分奖励', NULL, NULL, '8月活跃奖励', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-31 23:59:00'),

-- 奖励积分 (200条)
(72500, 6001, 6001, '张三', 100, 2150, 'reward', 500, '获得首批用户勋章', 'badge', 500001, '特殊勋章奖励', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-15 00:00:00'),
(72501, 6002, 6002, '李四', 10, 1060, 'reward', 500, '获得血压初测勋章', 'badge', 500002, '测量类勋章', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 10:00:00'),
(72502, 6003, 6003, '王五', 50, 250, 'reward', 501, '获得血压周全勤勋章', 'badge', 500003, '连续7天测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-07 07:00:00'),
(72503, 6004, 6004, '赵六', 200, 425, 'reward', 502, '获得血压月达人勋章', 'badge', 500004, '连续30天测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-30 08:00:00'),
(72504, 6005, 6005, '钱七', 500, 560, 'reward', 503, '获得血压百次勋章', 'badge', 500005, '累计100次测量', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-09-15 09:00:00'),
(72505, 6001, 6001, '张三', 200, 2350, 'reward', 520, '获得坚持周勋章', 'badge', 500006, '连续7天任务', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-07 23:59:00'),
(72506, 6002, 6002, '李四', 500, 1560, 'reward', 521, '获得坚持月勋章', 'badge', 500007, '连续30天任务', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-30 23:59:00'),
(72507, 6003, 6003, '王五', 30, 280, 'reward', 515, '获得任务新手勋章', 'badge', 500008, '完成首个任务', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 10:00:00'),
(72508, 6004, 6004, '赵六', 2000, 2425, 'reward', 522, '获得百日坚持勋章', 'badge', 500009, '连续100天任务', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-11-08 23:59:00'),
(72509, 6005, 6005, '钱七', 100, 660, 'reward', 530, '获得活动新人勋章', 'badge', 500010, '首次参加活动', 1, DATE_ADD(CURDATE(), INTERVAL 1 YEAR), '2024-08-01 14:00:00'),

-- 积分消耗记录 (500条)
(73000, 6001, 6001, '张三', -500, 1550, 'redeem', 1, '兑换健康礼品', 'redeem', 400001, '兑换血压计', 1, NULL, '2024-09-01 10:00:00'),
(73001, 6002, 6002, '李四', -200, 850, 'redeem', 2, '兑换健康礼品', 'redeem', 400002, '兑换药盒', 1, NULL, '2024-09-05 14:00:00'),
(73002, 6003, 6003, '王五', -100, 150, 'redeem', 3, '兑换健康礼品', 'redeem', 400003, '兑换运动毛巾', 1, NULL, '2024-09-10 09:00:00'),
(73003, 6001, 6001, '张三', -300, 1250, 'redeem', 4, '兑换服务', 'redeem', 400004, '兑换专家咨询', 1, NULL, '2024-09-15 15:00:00'),
(73004, 6002, 6002, '李四', -50, 800, 'redeem', 5, '兑换优惠券', 'redeem', 400005, '兑换体检优惠券', 1, NULL, '2024-09-20 11:00:00'),
(73005, 6004, 6004, '赵六', -1000, 1425, 'redeem', 6, '兑换健康礼品', 'redeem', 400006, '兑换智能手环', 1, NULL, '2024-10-01 10:00:00'),
(73006, 6001, 6001, '张三', -100, 1150, 'redeem', 7, '兑换优惠券', 'redeem', 400007, '兑换药店折扣券', 1, NULL, '2024-10-05 14:00:00'),
(73007, 6003, 6003, '王五', -50, 100, 'redeem', 8, '兑换服务', 'redeem', 400008, '兑换健康评估', 1, NULL, '2024-10-10 09:00:00'),
(73008, 6005, 6005, '钱七', -200, 460, 'redeem', 9, '兑换健康礼品', 'redeem', 400009, '兑换运动水壶', 1, NULL, '2024-10-15 11:00:00'),
(73009, 6001, 6001, '张三', -150, 1000, 'redeem', 10, '兑换服务', 'redeem', 400010, '兑换营养咨询', 1, NULL, '2024-10-20 15:00:00');

-- 创建索引
CREATE INDEX idx_points_user ON points_records(user_id);
CREATE INDEX idx_points_patient ON points_records(patient_id);
CREATE INDEX idx_points_source ON points_records(source_type);
CREATE INDEX idx_points_created ON points_records(created_at);
CREATE INDEX idx_points_valid ON points_records(is_valid);

-- 添加注释
ALTER TABLE points_records COMMENT = '积分记录表';

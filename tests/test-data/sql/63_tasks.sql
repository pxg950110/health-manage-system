-- ============================================
-- 任务测试数据
-- 文件: 63_tasks.sql
-- 描述: 激励系统任务数据
-- 数据量: 30个任务
-- ID范围: 100-129
-- ============================================

-- 任务表
DROP TABLE IF EXISTS gamification_tasks;
CREATE TABLE gamification_tasks (
    id INT PRIMARY KEY,
    task_code VARCHAR(50) UNIQUE,
    task_name VARCHAR(100) NOT NULL,
    task_type VARCHAR(50) NOT NULL,
    task_category VARCHAR(50),
    description TEXT,
    instruction TEXT,
    points_reward INT NOT NULL,
    level_requirement INT DEFAULT 0,
    max_completions INT DEFAULT NULL,
    cooldown_hours INT DEFAULT 0,
    start_date DATE,
    end_date DATE,
    start_time TIME,
    end_time TIME,
    days_available JSON,
    is_active TINYINT(1) DEFAULT 1,
    sort_order INT DEFAULT 0,
    created_at DATETIME,
    updated_at DATETIME
);

-- 任务类型：
-- daily: 每日任务 (10个)
-- weekly: 每周任务 (10个)
-- monthly: 每月任务 (5个)
-- achievement: 成就任务 (5个)

INSERT INTO gamification_tasks (id, task_code, task_name, task_type, task_category, description, instruction, points_reward, level_requirement, max_completions, cooldown_hours, start_date, end_date, start_time, end_time, days_available, is_active, sort_order, created_at, updated_at) VALUES
-- 每日任务 (10个)
(100, 'DAILY_MEAS_BP', '测量血压', 'daily', 'health', '完成一次血压测量', '在上午6-10点之间测量血压并记录', 10, 1, 1, 0, NULL, NULL, '06:00:00', '10:00:00', '["Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday"]', 1, 1, NOW(), NOW()),
(101, 'DAILY_MEAS_BG', '测量血糖', 'daily', 'health', '完成一次血糖测量', '测量空腹或餐后血糖并记录', 10, 1, 2, 4, NULL, NULL, NULL, NULL, '["Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday"]', 1, 2, NOW(), NOW()),
(102, 'DAILY_STEPS', '步行目标', 'daily', 'exercise', '完成8000步', '今日步数达到8000步', 20, 1, 1, 0, NULL, NULL, NULL, NULL, '["Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday"]', 1, 3, NOW(), NOW()),
(103, 'DAILY_LOGIN', '每日登录', 'daily', 'basic', '登录健康管理系统', '打开APP或网站并登录', 5, 1, 1, 0, NULL, NULL, NULL, NULL, '["Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday"]', 1, 4, NOW(), NOW()),
(104, 'DAILY_READ', '健康阅读', 'daily', 'education', '阅读一篇健康知识', '阅读并浏览完一篇健康知识文章', 15, 1, 1, 0, NULL, NULL, NULL, NULL, '["Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday"]', 1, 5, NOW(), NOW()),
(105, 'DAILY_MEDICATION', '按时服药', 'daily', 'health', '记录今日服药', '在系统中记录今日的服药情况', 10, 1, 1, 0, NULL, NULL, NULL, NULL, '["Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday"]', 1, 6, NOW(), NOW()),
(106, 'DAILY_WATER', '饮水达标', 'daily', 'health', '饮水8杯', '今日饮水量达到8杯(约2000ml)', 10, 1, 1, 0, NULL, NULL, NULL, NULL, '["Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday"]', 1, 7, NOW(), NOW()),
(107, 'DAILY_SHARE', '健康分享', 'daily', 'social', '分享健康动态', '分享今日的健康数据或状态到社区', 15, 1, 1, 0, NULL, NULL, NULL, NULL, '["Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday"]', 1, 8, NOW(), NOW()),
(108, 'DAILY_WEIGHT', '记录体重', 'daily', 'health', '测量并记录体重', '测量体重并上传到系统', 5, 1, 1, 0, NULL, NULL, NULL, NULL, '["Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday"]', 1, 9, NOW(), NOW()),
(109, 'DAILY_COMMENT', '互动评论', 'daily', 'social', '评论一次', '对社区内容进行评论互动', 10, 1, 3, 0, NULL, NULL, NULL, NULL, '["Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday"]', 1, 10, NOW(), NOW()),

-- 每周任务 (10个)
(110, 'WEEKLY_MEAS_7', '测量全勤', 'weekly', 'health', '连续7天测量血压', '连续7天每天至少测量一次血压', 100, 1, 1, 168, NULL, NULL, NULL, NULL, NULL, 1, 11, NOW(), NOW()),
(111, 'WEEKLY_STEPS_50K', '周步数目标', 'weekly', 'exercise', '本周步数达到50000步', '本周累计步数达到50000步', 80, 1, 1, 168, NULL, NULL, NULL, NULL, NULL, 1, 12, NOW(), NOW()),
(112, 'WEEKLY_READ_5', '健康学习', 'weekly', 'education', '阅读5篇健康知识', '本周累计阅读5篇健康知识文章', 50, 1, 1, 168, NULL, NULL, NULL, NULL, NULL, 1, 13, NOW(), NOW()),
(113, 'WEEKLY_MEDICATION_7', '服药达标', 'weekly', 'health', '连续7天记录服药', '连续7天每天记录服药情况', 80, 1, 1, 168, NULL, NULL, NULL, NULL, NULL, 1, 14, NOW(), NOW()),
(114, 'WEEKLY_REPORT', '周报回顾', 'weekly', 'basic', '查看健康周报', '查看并了解本周健康报告', 30, 1, 1, 168, NULL, NULL, NULL, NULL, NULL, 1, 15, NOW(), NOW()),
(115, 'WEEKLY_EXERCISE_3', '运动达标', 'weekly', 'exercise', '运动3次', '本周完成至少3次运动(每次30分钟以上)', 60, 1, 1, 168, NULL, NULL, NULL, NULL, NULL, 1, 16, NOW(), NOW()),
(116, 'WEEKLY_WEIGHT', '体重管理', 'weekly', 'health', '记录体重3次', '本周至少记录3次体重', 30, 1, 1, 168, NULL, NULL, NULL, NULL, NULL, 1, 17, NOW(), NOW()),
(117, 'WEEKLY_SQUARE', '广场签到', 'weekly', 'social', '打卡健康广场', '在健康广场发布动态或评论5次', 50, 1, 1, 168, NULL, NULL, NULL, NULL, NULL, 1, 18, NOW(), NOW()),
(118, 'WEEKLY_INVITE', '邀请好友', 'weekly', 'social', '邀请一位好友', '邀请好友加入健康管理系统', 200, 1, 3, 168, NULL, NULL, NULL, NULL, NULL, 1, 19, NOW(), NOW()),
(119, 'WEEKLY_QUIZ', '健康问答', 'weekly', 'education', '完成健康问答', '正确回答5道健康知识问题', 70, 1, 1, 168, NULL, NULL, NULL, NULL, NULL, 1, 20, NOW(), NOW()),

-- 每月任务 (5个)
(120, 'MONTHLY_MEAS_20', '月度测量达人', 'monthly', 'health', '本月测量20天', '本月累计测量血压20天以上', 300, 1, 1, 720, NULL, NULL, NULL, NULL, NULL, 1, 21, NOW(), NOW()),
(121, 'MONTHLY_STEPS_200K', '月步数目标', 'monthly', 'exercise', '本月步数达到200000步', '本月累计步数达到200000步', 250, 1, 1, 720, NULL, NULL, NULL, NULL, NULL, 1, 22, NOW(), NOW()),
(122, 'MONTHLY_READ_20', '月度学习', 'monthly', 'education', '阅读20篇健康知识', '本月累计阅读20篇健康知识文章', 200, 1, 1, 720, NULL, NULL, NULL, NULL, NULL, 1, 23, NOW(), NOW()),
(123, 'MONTHLY_REPORT', '月报回顾', 'monthly', 'basic', '查看健康月报', '查看并了解本月健康报告', 100, 1, 1, 720, NULL, NULL, NULL, NULL, NULL, 1, 24, NOW(), NOW()),
(124, 'MONTHLY_GOAL', '月度目标', 'monthly', 'achievement', '完成月度健康目标', '达成设定的月度健康目标', 500, 5, 1, 720, NULL, NULL, NULL, NULL, NULL, 1, 25, NOW(), NOW()),

-- 成就任务 (5个)
(125, 'ACH_FIRST_BP', '首次测量', 'achievement', 'health', '完成首次血压测量', '在系统中记录第一次血压数据', 50, 1, 1, NULL, NULL, NULL, NULL, NULL, NULL, 1, 26, NOW(), NOW()),
(126, 'ACH_FIRST_BG', '首次测糖', 'achievement', 'health', '完成首次血糖测量', '在系统中记录第一次血糖数据', 50, 1, 1, NULL, NULL, NULL, NULL, NULL, NULL, 1, 27, NOW(), NOW()),
(127, 'ACH_PROFILE', '完善资料', 'achievement', 'basic', '完善个人健康档案', '完善个人健康档案信息', 100, 1, 1, NULL, NULL, NULL, NULL, NULL, NULL, 1, 28, NOW(), NOW()),
(128, 'ACH_BINDING', '设备绑定', 'achievement', 'health', '绑定智能设备', '绑定智能手环或血压计等设备', 150, 1, 1, NULL, NULL, NULL, NULL, NULL, NULL, 1, 29, NOW(), NOW()),
(129, 'ACH_VERIFIED', '实名认证', 'achievement', 'basic', '完成实名认证', '完成实名身份认证', 200, 1, 1, NULL, NULL, NULL, NULL, NULL, NULL, 1, 30, NOW(), NOW());

-- 创建索引
CREATE INDEX idx_task_type ON gamification_tasks(task_type);
CREATE INDEX idx_task_category ON gamification_tasks(task_category);
CREATE INDEX idx_task_active ON gamification_tasks(is_active);
CREATE INDEX idx_task_dates ON gamification_tasks(start_date, end_date);

-- 添加注释
ALTER TABLE gamification_tasks COMMENT = '激励任务表';

-- ============================================
-- 勋章测试数据
-- 文件: 61_badges.sql
-- 描述: 激励系统勋章数据
-- 数据量: 50个勋章
-- ID范围: 500-549
-- ============================================

-- 勋章表
DROP TABLE IF EXISTS badges;
CREATE TABLE badges (
    id INT PRIMARY KEY,
    badge_code VARCHAR(50) UNIQUE,
    badge_name VARCHAR(100) NOT NULL,
    badge_type VARCHAR(50) NOT NULL,
    description TEXT,
    icon_url VARCHAR(500),
    level INT DEFAULT 1,
    points_reward INT DEFAULT 0,
    rarity VARCHAR(20),
    unlock_condition JSON,
    is_active TINYINT(1) DEFAULT 1,
    sort_order INT DEFAULT 0,
    created_at DATETIME,
    updated_at DATETIME
);

-- 勋章类型：
-- measurement: 测量类勋章 (15个)
-- task: 任务类勋章 (15个)
-- activity: 活动类勋章 (10个)
-- special: 特殊勋章 (10个)

INSERT INTO badges (id, badge_code, badge_name, badge_type, description, icon_url, level, points_reward, rarity, unlock_condition, is_active, sort_order, created_at, updated_at) VALUES
-- 测量类勋章 (15个)
(500, 'MEAS_FIRST_BP', '血压初测', 'measurement', '完成第一次血压测量', '/badges/meas_first_bp.png', 1, 10, 'common', '{"type":"first_measurement","measurement":"bp"}', 1, 1, NOW(), NOW()),
(501, 'MEAS_BP_7', '血压周全勤', 'measurement', '连续7天测量血压', '/badges/meas_bp_7.png', 2, 50, 'common', '{"type":"consecutive_days","measurement":"bp","days":7}', 1, 2, NOW(), NOW()),
(502, 'MEAS_BP_30', '血压月达人', 'measurement', '连续30天测量血压', '/badges/meas_bp_30.png', 3, 200, 'uncommon', '{"type":"consecutive_days","measurement":"bp","days":30}', 1, 3, NOW(), NOW()),
(503, 'MEAS_BP_100', '血压百次勋章', 'measurement', '累计测量血压100次', '/badges/meas_bp_100.png', 4, 500, 'rare', '{"type":"total_count","measurement":"bp","count":100}', 1, 4, NOW(), NOW()),
(504, 'MEAS_FIRST_BG', '血糖初测', 'measurement', '完成第一次血糖测量', '/badges/meas_first_bg.png', 1, 10, 'common', '{"type":"first_measurement","measurement":"bg"}', 1, 5, NOW(), NOW()),
(505, 'MEAS_BG_7', '血糖周全勤', 'measurement', '连续7天测量血糖', '/badges/meas_bg_7.png', 2, 50, 'common', '{"type":"consecutive_days","measurement":"bg","days":7}', 1, 6, NOW(), NOW()),
(506, 'MEAS_BG_30', '血糖月达人', 'measurement', '连续30天测量血糖', '/badges/meas_bg_30.png', 3, 200, 'uncommon', '{"type":"consecutive_days","measurement":"bg","days":30}', 1, 7, NOW(), NOW()),
(507, 'MEAS_HBA1C', '糖化达人', 'measurement', '完成糖化血红蛋白检测', '/badges/meas_hba1c.png', 2, 30, 'common', '{"type":"specific_measurement","measurement":"hba1c"}', 1, 8, NOW(), NOW()),
(508, 'MEAS_WEIGHT', '体重管理', 'measurement', '记录体重变化', '/badges/meas_weight.png', 1, 20, 'common', '{"type":"first_measurement","measurement":"weight"}', 1, 9, NOW(), NOW()),
(509, 'MEAS_STEPS', '万步达人', 'measurement', '单日步数达到10000步', '/badges/meas_steps.png', 2, 30, 'common', '{"type":"single_day","steps":10000}', 1, 10, NOW(), NOW()),
(510, 'MEAS_STEPS_WEEK', '健走之星', 'measurement', '连续7天达到8000步', '/badges/meas_steps_week.png', 3, 100, 'uncommon', '{"type":"consecutive_days","steps":8000,"days":7}', 1, 11, NOW(), NOW()),
(511, 'MEAS_EARLY', '早鸟勋章', 'measurement', '早晨6-8点完成测量', '/badges/meas_early.png', 2, 20, 'common', '{"type":"time_range","start":"06:00","end":"08:00"}', 1, 12, NOW(), NOW()),
(512, 'MEAS_NIGHT', '夜猫勋章', 'measurement', '晚上20-22点完成测量', '/badges/meas_night.png', 2, 20, 'common', '{"type":"time_range","start":"20:00","end":"22:00"}', 1, 13, NOW(), NOW()),
(513, 'MEAS_WEEKEND', '周末战士', 'measurement', '周末完成测量', '/badges/meas_weekend.png', 1, 15, 'common', '{"type":"day_of_week","days":["Saturday","Sunday"]}', 1, 14, NOW(), NOW()),
(514, 'MEAS_ALL_DAY', '全天达人', 'measurement', '早中晚各测量一次', '/badges/meas_all_day.png', 3, 80, 'uncommon', '{"type":"multiple_times","times":3,"period":"day"}', 1, 15, NOW(), NOW()),

-- 任务类勋章 (15个)
(515, 'TASK_FIRST', '任务新手', 'task', '完成第一个任务', '/badges/task_first.png', 1, 10, 'common', '{"type":"first_task"}', 1, 16, NOW(), NOW()),
(516, 'TASK_DAILY_7', '周任务达人', 'task', '完成7个每日任务', '/badges/task_daily_7.png', 2, 50, 'common', '{"type":"daily_task_count","count":7}', 1, 17, NOW(), NOW()),
(517, 'TASK_DAILY_30', '月任务达人', 'task', '完成30个每日任务', '/badges/task_daily_30.png', 3, 200, 'uncommon', '{"type":"daily_task_count","count":30}', 1, 18, NOW(), NOW()),
(518, 'TASK_WEEKLY', '周全完成', 'task', '完成一个每周任务', '/badges/task_weekly.png', 2, 30, 'common', '{"type":"weekly_task"}', 1, 19, NOW(), NOW()),
(519, 'TASK_MONTHLY', '月度目标', 'task', '完成一个月度任务', '/badges/task_monthly.png', 3, 100, 'uncommon', '{"type":"monthly_task"}', 1, 20, NOW(), NOW()),
(520, 'TASK_STREAK_7', '坚持周', 'task', '连续7天完成每日任务', '/badges/task_streak_7.png', 2, 70, 'common', '{"type":"consecutive_days","days":7}', 1, 21, NOW(), NOW()),
(521, 'TASK_STREAK_30', '坚持月', 'task', '连续30天完成每日任务', '/badges/task_streak_30.png', 4, 500, 'rare', '{"type":"consecutive_days","days":30}', 1, 22, NOW(), NOW()),
(522, 'TASK_STREAK_100', '百日坚持', 'task', '连续100天完成每日任务', '/badges/task_streak_100.png', 5, 2000, 'legendary', '{"type":"consecutive_days","days":100}', 1, 23, NOW(), NOW()),
(523, 'TASK_PERFECT', '完美主义', 'task', '单日完成所有可用任务', '/badges/task_perfect.png', 3, 150, 'uncommon', '{"type":"all_tasks_in_day"}', 1, 24, NOW(), NOW()),
(524, 'TASK_OVERACHIEVE', '超越自我', 'task', '单日完成超额任务', '/badges/task_overachieve.png', 3, 100, 'uncommon', '{"type":"extra_tasks"}', 1, 25, NOW(), NOW()),
(525, 'TASK_SCHOLAR', '学习达人', 'task', '完成阅读类任务', '/badges/task_scholar.png', 2, 40, 'common', '{"type":"task_category","category":"reading"}', 1, 26, NOW(), NOW()),
(526, 'TASK_SOCIAL', '社交达人', 'task', '完成分享互动任务', '/badges/task_social.png', 2, 40, 'common', '{"type":"task_category","category":"social"}', 1, 27, NOW(), NOW()),
(527, 'TASK_HEALTH', '健康达人', 'task', '完成健康监测任务', '/badges/task_health.png', 2, 40, 'common', '{"type":"task_category","category":"health"}', 1, 28, NOW(), NOW()),
(528, 'TASK_MORNING', '晨间任务', 'task', '上午完成每日任务', '/badges/task_morning.png', 1, 20, 'common', '{"type":"task_time","before":"12:00"}', 1, 29, NOW(), NOW()),
(529, 'TASK_ALL_TYPES', '全能选手', 'task', '完成所有类型的任务', '/badges/task_all_types.png', 4, 300, 'rare', '{"type":"all_task_types"}', 1, 30, NOW(), NOW()),

-- 活动类勋章 (10个)
(530, 'ACT_FIRST', '活动新人', 'activity', '参加第一次活动', '/badges/act_first.png', 1, 10, 'common', '{"type":"first_activity"}', 1, 31, NOW(), NOW()),
(531, 'ACT_5', '活跃之星', 'activity', '参加5次活动', '/badges/act_5.png', 2, 50, 'common', '{"type":"activity_count","count":5}', 1, 32, NOW(), NOW()),
(532, 'ACT_20', '活动达人', 'activity', '参加20次活动', '/badges/act_20.png', 3, 200, 'uncommon', '{"type":"activity_count","count":20}', 1, 33, NOW(), NOW()),
(533, 'ACT_SHARE', '分享达人', 'activity', '分享内容达到10次', '/badges/act_share.png', 2, 30, 'common', '{"type":"share_count","count":10}', 1, 34, NOW(), NOW()),
(534, 'ACT_COMMENT', '热心评论', 'activity', '评论达到50条', '/badges/act_comment.png', 2, 30, 'common', '{"type":"comment_count","count":50}', 1, 35, NOW(), NOW()),
(535, 'ACT_LIKE', '获赞达人', 'activity', '获得100个点赞', '/badges/act_like.png', 3, 80, 'uncommon', '{"type":"like_received","count":100}', 1, 36, NOW(), NOW()),
(536, 'ACT_INVITE', '邀请达人', 'activity', '邀请5位好友', '/badges/act_invite.png', 3, 100, 'uncommon', '{"type":"invite_count","count":5}', 1, 37, NOW(), NOW()),
(537, 'ACT_FEEDBACK', '反馈之星', 'activity', '提交有效反馈', '/badges/act_feedback.png', 2, 40, 'common', '{"type":"feedback"}', 1, 38, NOW(), NOW()),
(538, 'ACT_SURVEY', '问卷达人', 'activity', '完成5份问卷', '/badges/act_survey.png', 2, 40, 'common', '{"type":"survey_count","count":5}', 1, 39, NOW(), NOW()),
(539, 'ACT_COMMUNITY', '社区贡献', 'activity', '社区积分达到1000', '/badges/act_community.png', 4, 200, 'rare', '{"type":"community_points","points":1000}', 1, 40, NOW(), NOW()),

-- 特殊勋章 (10个)
(540, 'SPEC_EARLY_ADOPTER', '首批用户', 'special', '系统首批注册用户', '/badges/spec_early_adopter.png', 5, 1000, 'legendary', '{"type":"registration","before":"2024-01-01"}', 1, 41, NOW(), NOW()),
(541, 'SPEC_VERIFIED', '实名认证', 'special', '完成实名认证', '/badges/spec_verified.png', 2, 50, 'common', '{"type":"verification"}', 1, 42, NOW(), NOW()),
(542, 'SPEC_BIRTHDAY', '生日祝福', 'special', '注册满一年', '/badges/spec_birthday.png', 3, 100, 'uncommon', '{"type":"anniversary","years":1}', 1, 43, NOW(), NOW()),
(543, 'SPEC_BETA_TESTER', '内测用户', 'special', '参与Beta测试', '/badges/spec_beta_tester.png', 4, 500, 'rare', '{"type":"beta_tester"}', 1, 44, NOW(), NOW()),
(544, 'SPEC_AMBASSADOR', '健康大使', 'special', '推荐10人注册', '/badges/spec_ambassador.png', 4, 500, 'rare', '{"type":"referrals","count":10}', 1, 45, NOW(), NOW()),
(545, 'SPEC_EXPERT', '健康专家', 'special', '健康知识测试通过', '/badges/spec_expert.png', 3, 200, 'uncommon', '{"type":"knowledge_test","pass":true}', 1, 46, NOW(), NOW()),
(546, 'SPEC_VOLUNTEER', '志愿先锋', 'special', '参与健康志愿活动', '/badges/spec_volunteer.png', 3, 150, 'uncommon', '{"type":"volunteer"}', 1, 47, NOW(), NOW()),
(547, 'SPEC_MILESTONE', '里程碑', 'special', '积分达到10000', '/badges/spec_milestone.png', 5, 1000, 'legendary', '{"type":"points_milestone","points":10000}', 1, 48, NOW(), NOW()),
(548, 'SPEC_LEGEND', '传奇用户', 'special', '获得所有普通勋章', '/badges/spec_legend.png', 5, 5000, 'legendary', '{"type":"all_badges"}', 1, 49, NOW(), NOW()),
(549, 'SPEC_CUSTOM', '定制勋章', 'special', '特殊活动奖励', '/badges/spec_custom.png', 5, 500, 'rare', '{"type":"custom"}', 1, 50, NOW(), NOW());

-- 创建索引
CREATE INDEX idx_badge_type ON badges(badge_type);
CREATE INDEX idx_badge_rarity ON badges(rarity);
CREATE INDEX idx_badge_active ON badges(is_active);
CREATE INDEX idx_badge_level ON badges(level);

-- 添加注释
ALTER TABLE badges COMMENT = '勋章表';

-- ============================================================================
-- 健康管理系统 - 测试数据: 用户数据
-- ============================================================================
-- 文件: 06_users.sql
-- 说明: 创建用户测试数据 (与员工关联)
-- 数据量: 100名用户
-- 密码统一为: password123 (BCrypt加密后: $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy)
-- ============================================================================

-- 清理现有测试数据
DELETE FROM sys_user WHERE id BETWEEN 5000 AND 5999;

-- 重置自增ID
ALTER TABLE sys_user AUTO_INCREMENT = 5000;

-- 密码: password123
SET @password_hash = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy';

-- 插入用户数据 (与员工ID对应)
INSERT INTO sys_user (id, username, email, hashed_password, avatar_url, is_active, preferences, created_at, updated_at) VALUES

-- ==================== 管理员用户 (5人) ====================
(5001, 'admin', 'admin@hospital.com', @password_hash, '/avatar/admin.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5002, 'wangjianguo', 'wangjianguo@hospital.com', @password_hash, '/avatar/wangjianguo.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5003, 'meiling.li', 'meiling.li@hospital.com', @password_hash, '/avatar/meiling.png', 1, '{"theme":"dark","language":"zh-CN"}', NOW(), NOW()),
(5004, 'zhangzhonghua', 'zhangzhonghua@hospital.com', @password_hash, '/avatar/zhangzhonghua.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5005, 'liuxiaohua', 'liuxiaohua@hospital.com', @password_hash, '/avatar/liuxiaohua.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),

-- ==================== 心血管内科用户 (12人) ====================
(5010, 'zhaowei', 'zhaowei@hospital.com', @password_hash, '/avatar/zhaowei.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5011, 'sunli', 'sunli@hospital.com', @password_hash, '/avatar/sunli.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5012, 'zhouqiang', 'zhouqiang@hospital.com', @password_hash, '/avatar/zhouqiang.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5013, 'wumin', 'wumin@hospital.com', @password_hash, '/avatar/wumin.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5014, 'zhengjie', 'zhengjie@hospital.com', @password_hash, '/avatar/zhengjie.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5015, 'wangfang.card', 'wangfang@hospital.com', @password_hash, '/avatar/wangfang2.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5016, 'fengxiulan', 'fengxiulan@hospital.com', @password_hash, '/avatar/fengxiulan.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5017, 'chenhong', 'chenhong@hospital.com', @password_hash, '/avatar/chenhong.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5018, 'liuping', 'liuping@hospital.com', @password_hash, '/avatar/liuping.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5019, 'zhangjing', 'zhangjing@hospital.com', @password_hash, '/avatar/zhangjing.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5020, 'lina', 'lina@hospital.com', @password_hash, '/avatar/lina.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5021, 'zhaoli', 'zhaoli@hospital.com', @password_hash, '/avatar/zhaoli.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),

-- ==================== 内分泌科用户 (10人) ====================
(5030, 'huangjianguo', 'huangjianguo@hospital.com', @password_hash, '/avatar/huangjianguo.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5031, 'linxiaomei', 'linxiaomei@hospital.com', @password_hash, '/avatar/linxiaomei.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5032, 'machao', 'machao@hospital.com', @password_hash, '/avatar/machao.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5033, 'hanxue', 'hanxue@hospital.com', @password_hash, '/avatar/hanxue.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5034, 'dongwei', 'dongwei@hospital.com', @password_hash, '/avatar/dongwei.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5035, 'liangxiufen', 'liangxiufen@hospital.com', @password_hash, '/avatar/liangxiufen.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5036, 'yuhong', 'yuhong@hospital.com', @password_hash, '/avatar/yuhong.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5037, 'jiangli', 'jiangli@hospital.com', @password_hash, '/avatar/jiangli.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5038, 'yuanna', 'yuanna@hospital.com', @password_hash, '/avatar/yuanna.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5039, 'xuping', 'xuping@hospital.com', @password_hash, '/avatar/xuping.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),

-- ==================== 呼吸内科用户 (8人) ====================
(5050, 'yangjun', 'yangjun@hospital.com', @password_hash, '/avatar/yangjun.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5051, 'caomin', 'caomin@hospital.com', @password_hash, '/avatar/caomin.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5052, 'panqiang', 'panqiang@hospital.com', @password_hash, '/avatar/panqiang.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5053, 'weili', 'weili@hospital.com', @password_hash, '/avatar/weili.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5054, 'suhongmei', 'suhongmei@hospital.com', @password_hash, '/avatar/suhongmei.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5055, 'yejing', 'yejing@hospital.com', @password_hash, '/avatar/yejing.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5056, 'lvping', 'lvping@hospital.com', @password_hash, '/avatar/lvping.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5057, 'dingna', 'dingna@hospital.com', @password_hash, '/avatar/dingna.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),

-- ==================== 其他内科用户 (8人) ====================
(5060, 'qianjianguo', 'qianjianguo@hospital.com', @password_hash, '/avatar/qianjianguo.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5061, 'shenming', 'shenming@hospital.com', @password_hash, '/avatar/shenming.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5062, 'zenghua', 'zenghua@hospital.com', @password_hash, '/avatar/zenghua.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5063, 'pengli', 'pengli@hospital.com', @password_hash, '/avatar/pengli.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5064, 'luqiang', 'luqiang@hospital.com', @password_hash, '/avatar/luqiang.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5065, 'hanmei', 'hanmei@hospital.com', @password_hash, '/avatar/hanmei.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5066, 'zhouxiulan', 'zhouxiulan@hospital.com', @password_hash, '/avatar/zhouxiulan.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5067, 'wufang', 'wufang@hospital.com', @password_hash, '/avatar/wufang.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),

-- ==================== 外科用户 (15人) ====================
(5080, 'xujianguo', 'xujianguo@hospital.com', @password_hash, '/avatar/xujianguo.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5081, 'sunmeiling', 'sunmeiling@hospital.com', @password_hash, '/avatar/sunmeiling.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5082, 'maqiang', 'maqiang@hospital.com', @password_hash, '/avatar/maqiang.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5083, 'guoming', 'guoming@hospital.com', @password_hash, '/avatar/guoming.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5084, 'linmin', 'linmin@hospital.com', @password_hash, '/avatar/linmin.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5085, 'gaowei', 'gaowei@hospital.com', @password_hash, '/avatar/gaowei.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5086, 'heqiang', 'heqiang@hospital.com', @password_hash, '/avatar/heqiang.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5087, 'luoxiulan', 'luoxiulan@hospital.com', @password_hash, '/avatar/luoxiulan.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5088, 'lianghong', 'lianghong@hospital.com', @password_hash, '/avatar/lianghong.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5089, 'yujing', 'yujing@hospital.com', @password_hash, '/avatar/yujing.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5090, 'yuanping', 'yuanping@hospital.com', @password_hash, '/avatar/yuanping.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5091, 'xuna', 'xuna@hospital.com', @password_hash, '/avatar/xuna.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5092, 'dengli', 'dengli@hospital.com', @password_hash, '/avatar/dengli.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5093, 'hanfang', 'hanfang@hospital.com', @password_hash, '/avatar/hanfang.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5094, 'caohong', 'caohong@hospital.com', @password_hash, '/avatar/caohong.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),

-- ==================== 妇产科用户 (8人) ====================
(5100, 'zhaomeiling', 'zhaomeiling@hospital.com', @password_hash, '/avatar/zhaomeiling.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5101, 'sunlihua', 'sunlihua@hospital.com', @password_hash, '/avatar/sunlihua.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5102, 'zhoumin', 'zhoumin@hospital.com', @password_hash, '/avatar/zhoumin.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5103, 'wujing.ob', 'wujing@hospital.com', @password_hash, '/avatar/wujing.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5104, 'zhenghong', 'zhenghong@hospital.com', @password_hash, '/avatar/zhenghong.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5105, 'wangfang.ob', 'wangfang@hospital.com', @password_hash, '/avatar/wangfang3.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5106, 'fengna', 'fengna@hospital.com', @password_hash, '/avatar/fengna.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5107, 'chenli', 'chenli@hospital.com', @password_hash, '/avatar/chenli2.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),

-- ==================== 儿科用户 (6人) ====================
(5120, 'lijianguo', 'lijianguo@hospital.com', @password_hash, '/avatar/lijianguo.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5121, 'zhangmeiling', 'zhangmeiling@hospital.com', @password_hash, '/avatar/zhangmeiling.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5122, 'liuqiang', 'liuqiang@hospital.com', @password_hash, '/avatar/liuqiang.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5123, 'huangxiulan', 'huangxiulan@hospital.com', @password_hash, '/avatar/huangxiulan.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5124, 'zhaohong', 'zhaohong@hospital.com', @password_hash, '/avatar/zhaohong.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5125, 'sunjing', 'sunjing@hospital.com', @password_hash, '/avatar/sunjing.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),

-- ==================== 医技科室用户 (18人) ====================
-- 检验科
(5140, 'zhouwei', 'zhouwei@hospital.com', @password_hash, '/avatar/zhouwei.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5141, 'wumin.lab', 'wumin@hospital.com', @password_hash, '/avatar/wumin2.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5142, 'zhengqiang', 'zhengqiang@hospital.com', @password_hash, '/avatar/zhengqiang.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5143, 'fengli', 'fengli@hospital.com', @password_hash, '/avatar/fengli.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5144, 'chenjing', 'chenjing@hospital.com', @password_hash, '/avatar/chenjing.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5145, 'wangfang.lab', 'wangfang@hospital.com', @password_hash, '/avatar/wangfang4.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),

-- 放射科
(5150, 'hejianguo', 'hejianguo@hospital.com', @password_hash, '/avatar/hejianguo.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5151, 'gaomeiling', 'gaomeiling@hospital.com', @password_hash, '/avatar/gaomeiling.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5152, 'luoqiang', 'luoqiang@hospital.com', @password_hash, '/avatar/luoqiang.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5153, 'linmin.rad', 'linmin@hospital.com', @password_hash, '/avatar/linmin2.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),

-- 药剂科
(5160, 'xuwei', 'xuwei@hospital.com', @password_hash, '/avatar/xuwei.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5161, 'mali', 'mali@hospital.com', @password_hash, '/avatar/mali.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5162, 'caoqiang', 'caoqiang@hospital.com', @password_hash, '/avatar/caoqiang.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5163, 'yuanjing', 'yuanjing@hospital.com', @password_hash, '/avatar/yuanjing.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5164, 'sufang', 'sufang@hospital.com', @password_hash, '/avatar/sufang.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5165, 'yehong', 'yehong@hospital.com', @password_hash, '/avatar/yehong.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW());

-- 验证插入结果
SELECT
    '用户数据' as data_type,
    COUNT(*) as count,
    '条记录已插入' as message
FROM sys_user
WHERE id BETWEEN 5000 AND 5999;

-- ============================================================================
-- 健康管理系统 - 测试数据: 权限数据
-- ============================================================================
-- 文件: 03_permissions.sql
-- 说明: 创建权限测试数据
-- 数据量: 约200条权限
-- ============================================================================

-- 清理现有测试数据
DELETE FROM sys_permission WHERE id BETWEEN 3000 AND 3999;

-- 重置自增ID
ALTER TABLE sys_permission AUTO_INCREMENT = 3000;

-- 插入权限数据
INSERT INTO sys_permission (id, name, code, resource, action, description, created_at, updated_at) VALUES

-- ==================== 患者管理权限 ====================
(3001, '查看患者列表', 'patient:list', 'patient', 'list', '查看患者列表信息', NOW(), NOW()),
(3002, '查看患者详情', 'patient:view', 'patient', 'view', '查看患者详细信息', NOW(), NOW()),
(3003, '创建患者档案', 'patient:create', 'patient', 'create', '创建新的患者档案', NOW(), NOW()),
(3004, '编辑患者档案', 'patient:edit', 'patient', 'edit', '编辑患者档案信息', NOW(), NOW()),
(3005, '删除患者档案', 'patient:delete', 'patient', 'delete', '删除患者档案', NOW(), NOW()),
(3006, '导出患者数据', 'patient:export', 'patient', 'export', '导出患者数据', NOW(), NOW()),
(3007, '导入患者数据', 'patient:import', 'patient', 'import', '导入患者数据', NOW(), NOW()),

-- ==================== 预警管理权限 ====================
(3010, '查看预警列表', 'alert:list', 'alert', 'list', '查看预警列表', NOW(), NOW()),
(3011, '查看预警详情', 'alert:view', 'alert', 'view', '查看预警详情', NOW(), NOW()),
(3012, '处理预警', 'alert:handle', 'alert', 'handle', '处理预警事件', NOW(), NOW()),
(3013, '创建预警规则', 'alert:create_rule', 'alert', 'create_rule', '创建预警规则', NOW(), NOW()),
(3014, '编辑预警规则', 'alert:edit_rule', 'alert', 'edit_rule', '编辑预警规则', NOW(), NOW()),
(3015, '删除预警规则', 'alert:delete_rule', 'alert', 'delete_rule', '删除预警规则', NOW(), NOW()),
(3016, '配置预警通知', 'alert:config_notify', 'alert', 'config_notify', '配置预警通知方式', NOW(), NOW()),

-- ==================== 慢病管理权限 ====================
(3020, '查看慢病患者', 'chronic:list', 'chronic', 'list', '查看慢病患者列表', NOW(), NOW()),
(3021, '创建慢病记录', 'chronic:create', 'chronic', 'create', '创建慢病记录', NOW(), NOW()),
(3022, '编辑慢病记录', 'chronic:edit', 'chronic', 'edit', '编辑慢病记录', NOW(), NOW()),
(3023, '查看慢病详情', 'chronic:view', 'chronic', 'view', '查看慢病详情', NOW(), NOW()),
(3024, '删除慢病记录', 'chronic:delete', 'chronic', 'delete', '删除慢病记录', NOW(), NOW()),

-- ==================== 随访管理权限 ====================
(3030, '查看随访计划', 'followup:list', 'followup', 'list', '查看随访计划列表', NOW(), NOW()),
(3031, '创建随访计划', 'followup:create', 'followup', 'create', '创建随访计划', NOW(), NOW()),
(3032, '执行随访', 'followup:execute', 'followup', 'execute', '执行随访并记录', NOW(), NOW()),
(3033, '编辑随访记录', 'followup:edit', 'followup', 'edit', '编辑随访记录', NOW(), NOW()),
(3034, '随访提醒设置', 'followup:config_reminder', 'followup', 'config_reminder', '设置随访提醒', NOW(), NOW()),

-- ==================== 健康数据权限 ====================
(3040, '查看健康数据', 'health:view', 'health', 'view', '查看患者健康数据', NOW(), NOW()),
(3041, '录入健康数据', 'health:record', 'health', 'record', '录入健康监测数据', NOW(), NOW()),
(3042, '编辑健康数据', 'health:edit', 'health', 'edit', '编辑健康数据', NOW(), NOW()),
(3043, '删除健康数据', 'health:delete', 'health', 'delete', '删除健康数据', NOW(), NOW()),
(3044, '查看健康趋势', 'health:trend', 'health', 'trend', '查看健康趋势分析', NOW(), NOW()),
(3045, '导出健康报告', 'health:export', 'health', 'export', '导出健康报告', NOW(), NOW()),

-- ==================== CDR数据权限 ====================
(3050, '查看CDR患者', 'cdr:patient:view', 'cdr', 'patient_view', '查看CDR患者信息', NOW(), NOW()),
(3051, '查看门诊记录', 'cdr:outpatient:view', 'cdr', 'outpatient_view', '查看门诊就诊记录', NOW(), NOW()),
(3052, '查看住院记录', 'cdr:inpatient:view', 'cdr', 'inpatient_view', '查看住院记录', NOW(), NOW()),
(3053, '查看诊断记录', 'cdr:diagnosis:view', 'cdr', 'diagnosis_view', '查看诊断记录', NOW(), NOW()),
(3054, '查看检验报告', 'cdr:lab:view', 'cdr', 'lab_view', '查看检验报告', NOW(), NOW()),
(3055, '查看检查报告', 'cdr:exam:view', 'cdr', 'exam_view', '查看检查报告', NOW(), NOW()),
(3056, '查看处方记录', 'cdr:prescription:view', 'cdr', 'prescription_view', '查看处方记录', NOW(), NOW()),
(3057, 'CDR数据查询', 'cdr:query', 'cdr', 'query', 'CDR数据综合查询', NOW(), NOW()),

-- ==================== 检验检查权限 ====================
(3060, '申请检验', 'lab:request', 'lab', 'request', '申请检验项目', NOW(), NOW()),
(3061, '查看检验结果', 'lab:result:view', 'lab', 'result_view', '查看检验结果', NOW(), NOW()),
(3062, '审核检验报告', 'lab:review', 'lab', 'review', '审核检验报告', NOW(), NOW()),
(3063, '申请检查', 'exam:request', 'exam', 'request', '申请检查项目', NOW(), NOW()),
(3064, '查看检查结果', 'exam:result:view', 'exam', 'result_view', '查看检查结果', NOW(), NOW()),
(3065, '审核检查报告', 'exam:review', 'exam', 'review', '审核检查报告', NOW(), NOW()),

-- ==================== 处方管理权限 ====================
(3070, '开具处方', 'prescription:create', 'prescription', 'create', '开具处方', NOW(), NOW()),
(3071, '查看处方', 'prescription:view', 'prescription', 'view', '查看处方信息', NOW(), NOW()),
(3072, '编辑处方', 'prescription:edit', 'prescription', 'edit', '编辑处方', NOW(), NOW()),
(3073, '处方审核', 'prescription:review', 'prescription', 'review', '审核处方', NOW(), NOW()),

-- ==================== 问卷管理权限 ====================
(3080, '查看问卷模板', 'questionnaire:template:list', 'questionnaire', 'template_list', '查看问卷模板列表', NOW(), NOW()),
(3081, '创建问卷模板', 'questionnaire:template:create', 'questionnaire', 'template_create', '创建问卷模板', NOW(), NOW()),
(3082, '编辑问卷模板', 'questionnaire:template:edit', 'questionnaire', 'template_edit', '编辑问卷模板', NOW(), NOW()),
(3083, '删除问卷模板', 'questionnaire:template:delete', 'questionnaire', 'template_delete', '删除问卷模板', NOW(), NOW()),
(3084, '查看问卷回答', 'questionnaire:response:view', 'questionnaire', 'response_view', '查看问卷回答', NOW(), NOW()),
(3085, '导出问卷结果', 'questionnaire:response:export', 'questionnaire', 'response_export', '导出问卷结果', NOW(), NOW()),

-- ==================== 激励系统权限 ====================
(3090, '查看积分', 'gamification:points:view', 'gamification', 'points_view', '查看患者积分', NOW(), NOW()),
(3091, '积分调整', 'gamification:points:adjust', 'gamification', 'points_adjust', '手动调整积分', NOW(), NOW()),
(3092, '查看勋章', 'gamification:badge:view', 'gamification', 'badge_view', '查看患者勋章', NOW(), NOW()),
(3093, '颁发勋章', 'gamification:badge:award', 'gamification', 'badge_award', '手动颁发勋章', NOW(), NOW()),
(3094, '查看排行榜', 'gamification:leaderboard:view', 'gamification', 'leaderboard_view', '查看排行榜', NOW(), NOW()),

-- ==================== 知识库权限 ====================
(3100, '查看知识库', 'knowledge:view', 'knowledge', 'view', '查看知识库内容', NOW(), NOW()),
(3101, '搜索知识库', 'knowledge:search', 'knowledge', 'search', '搜索知识库', NOW(), NOW()),
(3102, '添加知识', 'knowledge:add', 'knowledge', 'add', '添加知识条目', NOW(), NOW()),
(3103, '编辑知识', 'knowledge:edit', 'knowledge', 'edit', '编辑知识条目', NOW(), NOW()),
(3104, '删除知识', 'knowledge:delete', 'knowledge', 'delete', '删除知识条目', NOW(), NOW()),

-- ==================== 系统管理权限 ====================
(3200, '用户管理', 'system:user:list', 'system', 'user_list', '查看用户列表', NOW(), NOW()),
(3201, '创建用户', 'system:user:create', 'system', 'user_create', '创建系统用户', NOW(), NOW()),
(3202, '编辑用户', 'system:user:edit', 'system', 'user_edit', '编辑用户信息', NOW(), NOW()),
(3203, '删除用户', 'system:user:delete', 'system', 'user_delete', '删除用户', NOW(), NOW()),
(3204, '角色管理', 'system:role:list', 'system', 'role_list', '查看角色列表', NOW(), NOW()),
(3205, '创建角色', 'system:role:create', 'system', 'role_create', '创建角色', NOW(), NOW()),
(3206, '编辑角色', 'system:role:edit', 'system', 'role_edit', '编辑角色', NOW(), NOW()),
(3207, '删除角色', 'system:role:delete', 'system', 'role_delete', '删除角色', NOW(), NOW()),
(3208, '权限分配', 'system:permission:assign', 'system', 'permission_assign', '分配权限', NOW(), NOW()),
(3209, '科室管理', 'system:dept:list', 'system', 'dept_list', '查看科室列表', NOW(), NOW()),
(3210, '创建科室', 'system:dept:create', 'system', 'dept_create', '创建科室', NOW(), NOW()),
(3211, '编辑科室', 'system:dept:edit', 'system', 'dept_edit', '编辑科室', NOW(), NOW()),
(3212, '员工管理', 'system:staff:list', 'system', 'staff_list', '查看员工列表', NOW(), NOW()),
(3213, '创建员工', 'system:staff:create', 'system', 'staff_create', '创建员工', NOW(), NOW()),
(3214, '编辑员工', 'system:staff:edit', 'system', 'staff_edit', '编辑员工', NOW(), NOW()),
(3215, '系统配置', 'system:config', 'system', 'config', '系统参数配置', NOW(), NOW()),
(3216, '查看日志', 'system:log:view', 'system', 'log_view', '查看系统日志', NOW(), NOW()),
(3217, '数据字典', 'system:dict', 'system', 'dict', '数据字典管理', NOW(), NOW()),

-- ==================== 统计报表权限 ====================
(3300, '患者统计', 'stats:patient', 'stats', 'patient', '患者数据统计', NOW(), NOW()),
(3301, '疾病统计', 'stats:disease', 'stats', 'disease', '疾病统计分析', NOW(), NOW()),
(3302, '预警统计', 'stats:alert', 'stats', 'alert', '预警数据统计', NOW(), NOW()),
(3303, '随访统计', 'stats:followup', 'stats', 'followup', '随访数据统计', NOW(), NOW()),
(3304, '工作报表', 'stats:work', 'stats', 'work', '工作量统计报表', NOW(), NOW()),
(3305, '导出报表', 'stats:export', 'stats', 'export', '导出统计报表', NOW(), NOW()),

-- ==================== AI功能权限 ====================
(3400, 'AI分析', 'ai:analyze', 'ai', 'analyze', '使用AI分析健康数据', NOW(), NOW()),
(3401, 'AI对话', 'ai:chat', 'ai', 'chat', '使用AI对话功能', NOW(), NOW()),
(3402, 'AI建议', 'ai:suggest', 'ai', 'suggest', '获取AI建议', NOW(), NOW());

-- 验证插入结果
SELECT
    '权限数据' as data_type,
    COUNT(*) as count,
    '条记录已插入' as message
FROM sys_permission
WHERE id BETWEEN 3000 AND 3999;

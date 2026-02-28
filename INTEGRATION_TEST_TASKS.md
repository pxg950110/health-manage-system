# 健康管理系统 - 集成测试任务列表

生成时间: 2026-02-28

## 测试任务进度

| ID | 状态 | 优先级 | 任务名称 |
|----|------|--------|----------|
| #1 | ✅ 已完成 | 关键 | 测试基础设施准备 |
| #2 | ⏳ 待执行 | 关键 | 认证服务集成测试 |
| #3 | ⏳ 待执行 | 高 | 用户服务集成测试 |
| #4 | ⏳ 待执行 | 高 | 健康数据服务集成测试 |
| #5 | ⏳ 待执行 | 中 | 问卷服务集成测试 |
| #6 | ⏳ 待执行 | 中 | AI服务集成测试 |
| #7 | ⏳ 待执行 | 高 | 管理服务集成测试 |
| #8 | ⏳ 待执行 | 关键 | API网关集成测试 |
| #9 | ⏳ 待执行 | 高 | 服务间调用测试 |
| #10 | ⏳ 待执行 | 中 | 前端集成测试 |
| #11 | ⏳ 待执行 | 高 | 数据库集成测试 |
| #12 | ⏳ 待执行 | 关键 | 安全测试 |
| #13 | ⏳ 待执行 | 中 | 性能测试 |
| #14 | ⏳ 待执行 | 高 | 端到端业务流程测试 |
| #15 | ⏳ 待执行 | 中 | 测试报告与问题汇总 |

---

## 详细任务说明

### 阶段一：基础设施准备 ✅
- [x] 确认 Docker 环境正常
- [x] 启动基础设施服务 (PostgreSQL, Redis, Nacos)
- [x] 验证数据库连接和表结构
- [x] 统一服务端口配置与README文档一致
- [x] 编译打包所有服务

**完成状态：**
- Auth Service (8081) ✅ 运行正常
- Management Service (8086) ✅ 运行正常
- 配置修改已提交并推送 (commit: 303da42)

### 阶段二：认证服务集成测试 (8081)
- [ ] 测试用户注册 API (POST /api/auth/register)
- [ ] 测试用户登录 API (POST /api/auth/login)
- [ ] 测试Token刷新 API (POST /api/auth/refresh)
- [ ] 测试Token验证 API (GET /api/auth/validate)
- [ ] 测试用户登出 API (POST /api/auth/logout)
- [ ] 测试邮件验证码 API
- [ ] 测试健康检查端点
- [ ] 验证JWT生成和解析

### 阶段三：用户服务集成测试 (8082)
- [ ] 测试用户信息获取 (GET /api/user/profile)
- [ ] 测试用户信息更新 (PUT /api/user/profile)
- [ ] 测试用户偏好设置 (PUT /api/user/preferences)
- [ ] 测试角色管理 API
- [ ] 测试权限管理 API
- [ ] 测试部门管理 API
- [ ] 测试员工管理 API
- [ ] 测试用户角色关联 API
- [ ] 测试文件上传功能

### 阶段四：健康数据服务集成测试 (8083)
- [ ] 测试健康记录 CRUD API
- [ ] 测试疾病类型管理 (DiseaseTypeController)
- [ ] 测试检验项目 API (LabTestController)
- [ ] 测试检验报告解读 (LabReportInterpretationController)
- [ ] 测试CDR检验同步 (CdrLabController)
- [ ] 测试CDR检查同步 (CdrExamController)
- [ ] 测试CDR诊断同步 (CdrDiagnosisController)
- [ ] 测试CDR处方同步 (CdrPrescriptionController)
- [ ] 测试患者疾病关联 (PatientDiseaseController)
- [ ] 测试健康统计 API (HealthStatisticsController)
- [ ] 测试告警 API (AlertController)
- [ ] 测试AI分析记录 (AIAnalysisController)

### 阶段五：问卷服务集成测试 (8084)
- [ ] 测试问卷模板列表获取 (GET /api/questionnaire/templates)
- [ ] 测试问卷模板详情获取 (GET /api/questionnaire/templates/{id})
- [ ] 测试问卷提交 (POST /api/questionnaire/submit)
- [ ] 测试用户问卷列表 (GET /api/questionnaire/user)
- [ ] 测试问卷答案分析 (POST /api/questionnaire/analyze/{id})
- [ ] 验证问卷与AI服务的集成

### 阶段六：AI服务集成测试 (8085)
- [ ] 测试健康风险评估 API (POST /api/ai/analyze/risk)
- [ ] 测试诊断建议 API (POST /api/ai/analyze/diagnosis)
- [ ] 测试问卷答案分析 API (POST /api/ai/analyze/questionnaire)
- [ ] 测试健康建议生成 API (POST /api/ai/analyze/health-advice)
- [ ] 测试智能搜索 API (smart_search)
- [ ] 测试对话服务 API (conversation)
- [ ] 测试提示词优化 API (prompt_optimize)
- [ ] 测试速率限制功能
- [ ] 验证与Claude API的集成
- [ ] 测试错误处理和降级

### 阶段七：管理服务集成测试 (8086)
- [ ] 测试患者管理 API (PatientController)
- [ ] 测试慢性病管理 API (ChronicDiseaseController)
- [ ] 测试慢性病自动创建 (ChronicDiseaseAutoCreateController)
- [ ] 测试随访管理 API (FollowUpController)
- [ ] 测试健康趋势 API (HealthTrendController)
- [ ] 测试体检数据 API (HealthExamController, HealthExamDataController)
- [ ] 测试字典管理 API (DictController)
- [ ] 测试术语管理 API (TerminologyController)
- [ ] 测试标签管理 API (TagController)
- [ ] 测试EMPI管理 API (EmpiController)
- [ ] 测试动态搜索 API (DynamicSearchController)
- [ ] 测试CDR费用 API (CdrCostController)
- [ ] 测试AI使用日志 (AIUsageLogController)
- [ ] 测试仪表盘 API (DashboardController)

### 阶段八：API网关集成测试 (8080)
- [ ] 测试路由转发功能
- [ ] 测试JWT认证过滤器
- [ ] 测试CORS配置
- [ ] 测试限流功能 (CustomRateLimiter)
- [ ] 测试熔断降级 (CircuitBreakerFilter)
- [ ] 测试服务发现与负载均衡
- [ ] 验证跨服务请求链路
- [ ] 测试网关健康检查

### 阶段九：服务间调用测试
- [ ] 测试 Auth Service → User Service 调用
- [ ] 测试 Gateway → 各服务的路由
- [ ] 测试 Questionnaire Service → AI Service 调用
- [ ] 测试 Management Service → Data Service 调用
- [ ] 测试 OpenFeign 客户端调用
- [ ] 测试服务间异常传播
- [ ] 测试分布式事务场景
- [ ] 验证Nacos服务发现
- [ ] 测试服务下线与上线

### 阶段十：前端集成测试
- [ ] 测试登录页面功能
- [ ] 测试注册页面功能
- [ ] 测试仪表盘页面
- [ ] 测试患者管理页面
- [ ] 测试问卷页面
- [ ] 测试AI分析页面
- [ ] 测试慢性病管理页面
- [ ] 测试随访管理页面
- [ ] 测试体检数据页面
- [ ] 测试CDR数据同步页面
- [ ] 测试标签管理页面
- [ ] 测试术语管理页面
- [ ] 测试字典管理页面
- [ ] 测试系统设置页面
- [ ] 测试国际化切换 (中英文)
- [ ] 测试路由守卫和权限控制

### 阶段十一：数据库集成测试
- [ ] 测试数据库连接池配置
- [ ] 测试事务管理 (ACID特性)
- [ ] 测试MyBatis-Plus CRUD操作
- [ ] 测试分页查询
- [ ] 测试复杂查询和联表查询
- [ ] 测试数据库索引性能
- [ ] 测试数据一致性
- [ ] 测试数据库初始化脚本
- [ ] 验证测试数据完整性

### 阶段十二：安全测试
- [ ] 测试JWT Token过期处理
- [ ] 测试非法Token拒绝
- [ ] 测试密码加密存储
- [ ] 测试SQL注入防护
- [ ] 测试XSS防护
- [ ] 测试CSRF防护
- [ ] 测试接口权限控制
- [ ] 测试敏感数据脱敏
- [ ] 测试限流和防暴力破解
- [ ] 测试CORS配置安全性

### 阶段十三：性能测试
- [ ] 测试接口响应时间
- [ ] 测试并发请求处理
- [ ] 测试数据库连接池性能
- [ ] 测试Redis缓存命中率
- [ ] 测试网关吞吐量
- [ ] 测试AI服务响应时间
- [ ] 测试大数量分页性能
- [ ] 测试复杂查询性能
- [ ] 识别性能瓶颈
- [ ] 生成性能测试报告

### 阶段十四：端到端业务流程测试
- [ ] 完整用户注册→登录→完善信息流程
- [ ] 完整患者创建→健康记录→AI分析流程
- [ ] 完整问卷填写→AI分析→建议生成流程
- [ ] 完整慢性病建档→随访管理流程
- [ ] 完整体检数据上传→报告解读流程
- [ ] 完整CDR数据同步→数据分析流程
- [ ] 完整标签创建→患者标签关联流程
- [ ] 跨服务完整业务链路测试

### 阶段十五：测试报告与问题汇总
- [ ] 汇总所有测试结果
- [ ] 生成测试覆盖率报告
- [ ] 记录发现的问题和Bug
- [ ] 生成测试总结报告
- [ ] 提出优化建议
- [ ] 创建问题跟踪清单

---

## 服务端口配置

| 服务 | 端口 | 状态 |
|------|------|------|
| API Gateway | 8080 | - |
| Auth Service | 8081 | ✅ 运行中 |
| User Service | 8082 | - |
| Health Data Service | 8083 | - |
| Questionnaire Service | 8084 | - |
| AI Service | 8085 | - |
| Management Service | 8086 | ✅ 运行中 |
| PostgreSQL | 5432 | ✅ 运行中 |
| Redis | 6379 | ✅ 运行中 |
| Nacos | 30848 | ✅ 运行中 |

---

## 最近提交

- `303da42` fix(config): unify service port configuration to match README
- `3e2adcd` feat: fix dashboard and frontend issues
- `0bf26eb` Merge branch 'master'

# 系统功能测试报告

## 测试信息

| 项目 | 内容 |
|------|------|
| 测试日期 | 2026-02-25 |
| 测试时间 | 21:15 |
| 测试环境 | 本地开发环境 |
| 测试类型 | 功能联调测试 |

---

## 一、服务状态

| 服务 | 端口 | 状态 |
|------|------|------|
| PostgreSQL | 5432 | ✅ 运行中 |
| Redis | 6379 | ✅ 运行中 |
| Nacos | 30848 | ✅ 运行中 |
| **Gateway** | 9100 | ✅ 运行中 |
| **Auth Service** | 9101 | ✅ 运行中 |
| **Data Service** | 9103 | ✅ 运行中 |
| **Questionnaire Service** | 9104 | ✅ 运行中 |
| **AI Service** | 9105 | ✅ 运行中 |
| **Management Service** | 9106 | ⏳ 启动中 |
| **Frontend** | 3000 | ✅ 运行中 |

---

## 二、功能测试结果

### 1. 认证服务 (Auth Service)

| 测试项 | 结果 | 说明 |
|--------|------|------|
| 健康检查 | ✅ 通过 | `/actuator/health` |
| 登录接口 | ✅ 通过 | POST `/api/auth/login` |
| Token 生成 | ✅ 通过 | JWT Token 正常 |

### 2. CDR 数据服务 (Data Service)

| 测试项 | 结果 | 说明 |
|--------|------|------|
| 健康检查 | ✅ 通过 | `/actuator/health` |
| 检验报告列表 | ✅ 通过 | GET `/api/cdr/lab-reports` |
| 检验结果详情 | ✅ 通过 | GET `/api/cdr/lab-results` |
| CDR 患者列表 | ✅ 通过 | GET `/api/cdr/patients` |
| 数据统计 | ✅ 通过 | 数据库连接正常 |

### 3. 问卷服务 (Questionnaire Service)

| 测试项 | 结果 | 说明 |
|--------|------|------|
| 健康检查 | ✅ 通过 | `/actuator/health` |
| 问卷模板列表 | ✅ 通过 | GET `/api/questionnaire/templates` |
| 问卷模板详情 | ✅ 通过 | GET `/api/questionnaire/templates/{id}` |

### 4. AI 服务 (AI Service)

| 测试项 | 结果 | 说明 |
|--------|------|------|
| 健康检查 | ✅ 通过 | GET `/health` |
| 风险评估 API | ✅ 通过 | POST `/api/ai/analyze/risk` |

### 5. 前端应用 (Frontend)

| 测试项 | 结果 | 说明 |
|--------|------|------|
| 首页访问 | ✅ 通过 | HTTP 200 |
| 登录页面 | ✅ 通过 | HTTP 200 |
| 静态资源 | ✅ 通过 | 正常加载 |

### 6. Management 服务

| 测试项 | 结果 | 说明 |
|--------|------|------|
| 服务状态 | ⏳ 启动中 | Repository 修复后重新启动 |

---

## 三、API 测试详情

### 检验报告 API

```bash
# 请求
GET http://localhost:9103/api/cdr/lab-reports?page=1&size=5

# 响应
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 442,
    "list": [...]
  }
}
```

### 问卷模板 API

```bash
# 请求
GET http://localhost:9104/api/questionnaire/templates

# 响应
[
  {
    "id": 1,
    "title": "高血压患者随访问卷",
    ...
  }
]
```

### AI 风险评估 API

```bash
# 请求
POST http://localhost:9105/api/ai/analyze/risk
Content-Type: application/json

{
  "userId": 1,
  "data": {
    "age": 45,
    "bloodPressure": [140, 90]
  }
}

# 响应
{
  "riskLevel": "medium",
  "score": 65,
  "suggestions": [...]
}
```

---

## 四、测试总结

### 通过率

| 模块 | 测试项数 | 通过数 | 通过率 |
|------|----------|--------|--------|
| 认证服务 | 3 | 3 | 100% |
| CDR 服务 | 5 | 5 | 100% |
| 问卷服务 | 3 | 3 | 100% |
| AI 服务 | 2 | 2 | 100% |
| 前端应用 | 3 | 3 | 100% |
| **总计** | **16** | **16** | **100%** |

### 结论

✅ **核心功能测试通过**

- 所有已启动服务的 API 接口均正常工作
- 数据库连接正常
- 前端页面可正常访问
- Nacos 服务注册正常

### 待完成

1. Management Service 启动验证
2. 完整业务流程测试
3. 前端与后端集成测试

---

## 五、访问地址

| 服务 | 地址 |
|------|------|
| 前端应用 | http://localhost:3000 |
| API 文档 | http://localhost:9100/swagger-ui.html |
| Nacos 控制台 | http://localhost:30848/nacos |
| PostgreSQL | localhost:5432 |
| Redis | localhost:6379 |

---

*测试完成时间: 2026-02-25 21:15*

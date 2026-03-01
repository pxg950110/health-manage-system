# Postman API 测试集合

## 概述

本目录包含健康管理系统的 Postman API 测试集合，用于测试后端服务的 RESTful API 接口。

## 文件说明

- `HealthAlertService.postman_collection.json` - Postman 测试集合文件
- `tests.js` - 自动化测试脚本

## 导入集合

1. 打开 Postman 应用
2. 点击 Import 按钮
3. 选择 `HealthAlertService.postman_collection.json` 文件
4. 点击导入

## 环境变量配置

在 Postman 中创建环境变量并设置以下变量：

| 变量名 | 初始值 | 说明 |
|--------|--------|------|
| baseUrl | http://localhost:8080 | API基础URL |
| token | | JWT认证令牌（登录后自动设置） |

## API端点分类

### 认证服务 (Auth)
- POST `/auth/login` - 用户登录
- POST `/auth/register` - 用户注册
- POST `/auth/refresh` - 刷新令牌

### 预警服务 (Alert Service)
- GET `/alerts` - 获取预警列表
- GET `/alerts/:id` - 获取预警详情
- POST `/alerts` - 创建预警
- PUT `/alerts/:id` - 更新预警
- DELETE `/alerts/:id` - 删除预警
- PUT `/alerts/batch/status` - 批量更新状态
- GET `/alerts/statistics` - 获取统计数据
- GET `/alerts/trend` - 获取趋势数据

### 预警规则 (Alert Rules)
- GET `/alerts/rules` - 获取规则列表
- POST `/alerts/rules` - 创建规则
- PUT `/alerts/rules/:id` - 更新规则
- DELETE `/alerts/rules/:id` - 删除规则
- PUT `/alerts/rules/:id/toggle` - 启用/禁用规则

### 预警处理 (Alert Handlings)
- GET `/alerts/:id/handlings` - 获取处理记录
- POST `/alerts/handlings` - 添加处理记录

### 激励系统 (Gamification)
- GET `/gamification/points` - 获取用户积分
- GET `/gamification/badges` - 获取勋章列表
- GET `/gamification/tasks` - 获取任务列表
- POST `/gamification/tasks/:id/accept` - 接受任务
- POST `/gamification/tasks/:id/claim` - 领取任务奖励
- GET `/gamification/leaderboard` - 获取排行榜

### 智能问答 (AI Chat)
- POST `/ai/chat/send` - 发送消息
- GET `/ai/chat/sessions` - 获取会话列表
- GET `/ai/knowledge/articles` - 获取知识库文章
- GET `/ai/knowledge/search` - 搜索知识库

## 运行测试

### 单个请求测试
1. 选择要测试的请求
2. 确保环境变量已正确配置
3. 点击 Send 按钮发送请求

### 集合测试
1. 点击集合名称右侧的 "..." 菜单
2. 选择 "Run collection"
3. 选择要运行的请求或文件夹
4. 点击 "Run" 按钮开始测试

### 使用 Newman 命令行运行

```bash
# 安装 Newman
npm install -g newman

# 运行测试集合
newman run HealthAlertService.postman_collection.json \
  --environment <environment-file> \
  --export-reports test-report.html \
  --reporters cli,html
```

## 预期响应

所有API响应遵循以下格式：

### 成功响应
```json
{
  "code": 200,
  "message": "操作成功",
  "data": { ... },
  "timestamp": "2024-03-01T12:00:00Z"
}
```

### 分页响应
```json
{
  "code": 200,
  "data": {
    "records": [ ... ],
    "total": 100,
    "size": 10,
    "current": 1,
    "pages": 10
  }
}
```

### 错误响应
```json
{
  "code": 400,
  "message": "请求参数错误",
  "timestamp": "2024-03-01T12:00:00Z"
}
```

## 常见问题

### 401 Unauthorized
- 检查 token 是否正确设置
- 尝试重新登录获取新 token

### 404 Not Found
- 确认 API 地址是否正确
- 检查服务是否已启动

### 500 Internal Server Error
- 检查后端服务日志
- 确认数据库连接正常

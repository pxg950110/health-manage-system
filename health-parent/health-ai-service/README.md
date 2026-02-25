# AI 服务开发进度

## 概述

健康管理系统 AI 服务，基于 Python FastAPI + 智谱AI GLM 模型实现。

---

## 技术栈

| 组件 | 版本 | 说明 |
|------|------|------|
| Python | 3.11+ | 运行环境 |
| FastAPI | 0.109.2 | Web 框架 |
| Uvicorn | 0.27.1 | ASGI 服务器 |
| 智谱AI SDK | 2.0.0+ | GLM 模型调用 |
| Pydantic | 2.6.4 | 数据验证 |

---

## 服务端口

**AI 服务: 8085**

---

## 已完成功能

### API 路由

| 路由 | 方法 | 功能 | 状态 |
|------|------|------|------|
| `/api/ai/analyze/risk` | POST | 健康风险评估 | ✅ |
| `/api/ai/analyze/diagnosis` | POST | 诊断建议 | ✅ |
| `/api/ai/analyze/questionnaire` | POST | 问卷分析 | ✅ |
| `/api/ai/analyze/health-advice` | POST | 健康建议 | ✅ |
| `/api/chat/message` | POST | 对话咨询 | ✅ |
| `/api/chat/history/{session_id}` | GET | 获取对话历史 | ✅ |
| `/api/chat/sessions` | GET | 获取对话列表 | ✅ |
| `/api/chat/end` | POST | 结束对话 | ✅ |
| `/api/chat/feedback` | POST | 提交反馈 | ✅ |
| `/api/prompt/optimize` | POST | 提示词优化 | ✅ |
| `/api/rate-limit/*` | - | 速率限制管理 | ✅ |
| `/health` | GET | 健康检查 | ✅ |

### 核心服务

| 服务 | 文件 | 功能 | 状态 |
|------|------|------|------|
| GLM 服务 | `services/glm_service.py` | 智谱AI 调用 | ✅ |
| 对话服务 | `services/conversation_service.py` | 多轮对话管理 | ✅ |
| 提示词优化 | `services/prompt_optimizer.py` | 提示词优化 | ✅ |
| 速率限制 | `services/rate_limiter.py` | API 限流 | ✅ |

### 功能特性

- ✅ 风险评估分析
- ✅ 诊断建议生成
- ✅ 问卷结果分析
- ✅ 健康建议生成
- ✅ 多轮对话咨询
- ✅ 会话历史管理
- ✅ 用户反馈收集
- ✅ 提示词优化
- ✅ API 速率限制
- ✅ Nacos 服务注册
- ✅ Mock 模式（无 API Key 时可用）

---

## 文件结构

```
health-ai-service/
├── app/
│   ├── api/
│   │   ├── analysis.py         # AI 分析 API
│   │   ├── conversation.py     # 对话咨询 API
│   │   ├── prompt_optimize.py  # 提示词优化 API
│   │   └── rate_limit.py       # 速率限制 API
│   ├── schemas/
│   │   ├── analysis.py         # 分析相关 Schema
│   │   └── conversation.py     # 对话相关 Schema
│   ├── services/
│   │   ├── glm_service.py      # GLM AI 服务
│   │   ├── conversation_service.py  # 对话服务
│   │   ├── prompt_optimizer.py # 提示词优化
│   │   └── rate_limiter.py     # 速率限制
│   ├── config.py               # 配置管理
│   ├── main.py                 # 应用入口
│   └── nacos_client.py         # Nacos 注册
├── .env.example                # 环境变量示例
├── requirements.txt            # Python 依赖
├── Dockerfile                  # Docker 构建文件
└── README.md                   # 本文档
```

---

## 配置说明

### 环境变量

```bash
# 智谱AI API Key
ZHIPUAI_API_KEY=your_api_key_here

# 调试模式
DEBUG=false

# 服务端口 (默认 8085)
PORT=8085

# Nacos 配置
NACOS_SERVER_ADDRESSES=localhost:30848
NACOS_NAMESPACE=dev
NACOS_USERNAME=nacos
NACOS_PASSWORD=nacos
```

### 模型配置

| 参数 | 默认值 | 说明 |
|------|--------|------|
| DEFAULT_MODEL | glm-4.7 | 使用的模型 |
| MAX_TOKENS | 4096 | 最大 Token 数 |
| TEMPERATURE | 0.7 | 温度参数 |
| REQUEST_TIMEOUT | 60 | 请求超时(秒) |

---

## 启动方式

### 方式一：直接启动

```bash
cd health-parent/health-ai-service
pip install -r requirements.txt
python -m uvicorn app.main:app --host 0.0.0.0 --port 8085
```

### 方式二：使用启动脚本

```bash
scripts/start-ai-service.bat
```

### 方式三：Docker

```bash
docker build -t health-ai-service .
docker run -p 8085:8085 health-ai-service
```

---

## API 示例

### 风险评估

```bash
curl -X POST http://localhost:8085/api/ai/analyze/risk \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "data": {
      "age": 45,
      "bloodPressure": [140, 90],
      "bloodSugar": 7.5
    }
  }'
```

### 对话咨询

```bash
curl -X POST http://localhost:8085/api/chat/message \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "message": "我最近总是头晕，应该怎么办？",
    "context": {}
  }'
```

---

## 待完成工作

| 任务 | 优先级 | 状态 |
|------|--------|------|
| 单元测试 | P1 | ⏳ 待开发 |
| 性能优化 | P2 | ⏳ 待开发 |
| 日志完善 | P2 | ⏳ 待开发 |
| API 文档完善 | P3 | ⏳ 待开发 |

---

## 更新记录

- 2026-02-25: 创建进度文档
- 2026-02-25: 完成 AI 服务核心功能开发

---

*端口: 8085*
*状态: 开发完成*

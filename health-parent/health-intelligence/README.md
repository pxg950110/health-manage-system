# Health Intelligence Service

## 简介

Health Intelligence Service 是健康管理系统的智能中心，提供知识图谱、AI分析、智能搜索等功能。

## 架构

本服务采用**多语言混合架构**：

```
health-intelligence/
├── Java 服务 (Spring Boot)      # 知识图谱、Neo4j
│   ├── 端口: 8084
│   └── 路径: /src/main/java
│
└── Python 服务 (FastAPI)        # 智谱AI、智能分析
    ├── 端口: 8086
    └── 路径: /ai-service
```

## 功能模块

### Java 服务 (8084)

| 功能 | 描述 | 技术栈 |
|------|------|--------|
| 知识图谱 | 疾病、药物、症状关系图谱 | Neo4j |
| 疾病分析 | 基于图谱的疾病关联分析 | Spring Data Neo4j |
| 治疗推荐 | 智能治疗方案推荐 | 知识推理 |

### Python 服务 (8086)

| 功能 | 描述 | 技术栈 |
|------|------|--------|
| AI分析 | 健康数据智能分析 | 智谱AI API |
| 智能对话 | 健康咨询对话 | FastAPI |
| 提示优化 | AI提示词优化 | NLP |
| 智能搜索 | 语义化健康搜索 | 向量检索 |
| 模型推理 | 本地模型推理服务 | ML |

## 快速启动

### 方式一：使用启动脚本（推荐）

```powershell
cd health-parent/health-intelligence
./start-all.ps1
```

### 方式二：分别启动

#### 启动 Java 服务

```bash
cd health-parent/health-intelligence
mvn spring-boot:run
```

#### 启动 Python 服务

```bash
cd health-parent/health-intelligence/ai-service
pip install -r requirements.txt
python app/main.py
```

## 端口说明

| 服务 | 端口 | 用途 |
|------|------|------|
| Java 主服务 | 8084 | 知识图谱API |
| Python AI服务 | 8086 | 智谱AI API |

## API 访问

### Java 服务

- **健康检查**: http://localhost:8084/actuator/health
- **API文档**: http://localhost:8084/swagger-ui.html
- **知识图谱**: http://localhost:8084/api/knowledge/graph

### Python 服务

- **健康检查**: http://localhost:8086/health
- **API文档**: http://localhost:8086/docs
- **AI分析**: http://localhost:8086/api/analysis

## 依赖服务

- **PostgreSQL**: 主数据库
- **Neo4j**: 图数据库
- **Nacos**: 服务注册与发现
- **智谱AI**: AI模型服务

## 配置

### Java 服务配置

位置: `src/main/resources/application.yml`

### Python 服务配置

位置: `ai-service/.env`

```bash
# 智谱AI配置
ZHIPUAI_API_KEY=your_api_key
ZHIPUAI_API_URL=https://open.bigmodel.cn/api/paas/v4/chat

# 服务配置
PORT=8086
DEBUG=false
ENABLE_NACOS=true
```

## 开发指南

### Java 服务开发

```bash
# 编译
mvn clean install

# 运行测试
mvn test

# 本地运行
mvn spring-boot:run
```

### Python 服务开发

```bash
cd ai-service

# 安装依赖
pip install -r requirements.txt

# 运行
python app/main.py

# 运行测试
pytest
```

## 部署

### Docker 部署

```bash
# 构建镜像
docker-compose build

# 启动服务
docker-compose up -d
```

### K8s 部署

```bash
kubectl apply -f k8s/
```

## 监控

- **Java服务**: http://localhost:8084/actuator/metrics
- **Python服务**: http://localhost:8086/metrics

## 故障排查

### Java 服务启动失败

```bash
# 检查日志
tail -f logs/health-intelligence.log

# 检查端口占用
netstat -ano | findstr 8084
```

### Python 服务启动失败

```bash
# 检查日志
tail -f ai-service/logs/ai-service.log

# 检查端口占用
netstat -ano | findstr 8086
```

## 版本历史

- **v2.0.0** (2026-03-13): 合并 Python AI 服务
- **v1.0.0** (2026-03-11): 初始版本，知识图谱服务

## 联系方式

- **服务负责人**: AI团队
- **技术支持**: devops

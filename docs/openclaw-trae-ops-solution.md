# OpenClaw + Trae 自动化运维方案

## 目录

1. [概述](#1-概述)
2. [技术架构](#2-技术架构)
3. [环境准备](#3-环境准备)
4. [OpenClaw 部署配置](#4-openclaw-部署配置)
5. [Trae IDE 集成](#5-trae-ide-集成)
6. [自动化运维场景](#6-自动化运维场景)
7. [监控与告警](#7-监控与告警)
8. [安全最佳实践](#8-安全最佳实践)
9. [故障排查指南](#9-故障排查指南)
10. [附录](#10-附录)

---

## 1. 概述

### 1.1 方案背景

随着 AI 技术的快速发展，传统的运维方式正在向智能化、自动化方向演进。OpenClaw 作为开源的 AI 代理平台，结合 Trae AI IDE 的全流程自动化能力，为企业提供了一套完整的智能运维解决方案。

### 1.2 核心价值

| 特性 | 描述 |
|------|------|
| **自主执行** | AI 代理能够自主感知环境、做出决策并执行任务 |
| **全链路自动化** | 从代码开发到部署运维的全流程自动化 |
| **本地优先** | 数据存储在本地，确保隐私安全 |
| **多渠道集成** | 支持 Telegram、Discord、Slack 等多种通讯平台 |
| **可扩展技能** | 通过技能商店扩展运维能力 |

### 1.3 适用场景

- 微服务架构的日常运维
- CI/CD 流水线自动化
- 服务器监控与告警处理
- 日志分析与故障诊断
- 自动化测试与部署
- 文档生成与知识管理

---

## 2. 技术架构

### 2.1 整体架构图

```
┌─────────────────────────────────────────────────────────────────┐
│                        用户交互层                                │
│  ┌─────────┐  ┌─────────┐  ┌─────────┐  ┌─────────┐           │
│  │Telegram │  │Discord  │  │ Slack   │  │ Web UI  │           │
│  └────┬────┘  └────┬────┘  └────┬────┘  └────┬────┘           │
└───────┼────────────┼────────────┼────────────┼─────────────────┘
        │            │            │            │
        └────────────┴─────┬──────┴────────────┘
                          │
┌─────────────────────────▼─────────────────────────────────────┐
│                     OpenClaw 网关层                            │
│  ┌─────────────────────────────────────────────────────────┐  │
│  │  消息路由 │ 权限验证 │ 速率限制 │ 协议转换              │  │
│  └─────────────────────────────────────────────────────────┘  │
└─────────────────────────┬─────────────────────────────────────┘
                          │
┌─────────────────────────▼─────────────────────────────────────┐
│                     智能体运行时层                             │
│  ┌───────────┐  ┌───────────┐  ┌───────────┐                 │
│  │ 推理引擎  │  │ 任务调度  │  │ 上下文管理│                 │
│  └───────────┘  └───────────┘  └───────────┘                 │
│  ┌───────────────────────────────────────────────────────┐   │
│  │  LLM 接口: Claude / GPT-4 / 本地模型 / 国产大模型      │   │
│  └───────────────────────────────────────────────────────┘   │
└─────────────────────────┬─────────────────────────────────────┘
                          │
┌─────────────────────────▼─────────────────────────────────────┐
│                       技能层                                   │
│  ┌─────────┐  ┌─────────┐  ┌─────────┐  ┌─────────┐         │
│  │终端执行 │  │文件操作 │  │API调用  │  │数据库   │         │
│  └─────────┘  └─────────┘  └─────────┘  └─────────┘         │
│  ┌─────────┐  ┌─────────┐  ┌─────────┐  ┌─────────┐         │
│  │Docker   │  │K8s管理  │  │监控集成 │  │日志分析 │         │
│  └─────────┘  └─────────┘  └─────────┘  └─────────┘         │
└─────────────────────────┬─────────────────────────────────────┘
                          │
┌─────────────────────────▼─────────────────────────────────────┐
│                       记忆层                                   │
│  ┌───────────┐  ┌───────────┐  ┌───────────┐                 │
│  │ 对话历史 │  │ 用户偏好 │  │ 任务状态 │                 │
│  └───────────┘  └───────────┘  └───────────┘                 │
│  ┌───────────────────────────────────────────────────────┐   │
│  │  存储后端: SQLite / PostgreSQL / 向量数据库            │   │
│  └───────────────────────────────────────────────────────┘   │
└───────────────────────────────────────────────────────────────┘
                          │
┌─────────────────────────▼─────────────────────────────────────┐
│                    Trae IDE 集成层                             │
│  ┌───────────┐  ┌───────────┐  ┌───────────┐                 │
│  │ 代码生成 │  │ 项目构建 │  │ 自动部署 │                 │
│  └───────────┘  └───────────┘  └───────────┘                 │
│  ┌───────────┐  ┌───────────┐  ┌───────────┐                 │
│  │ 文档生成 │  │ 测试自动化│  │ 配置管理 │                 │
│  └───────────┘  └───────────┘  └───────────┘                 │
└───────────────────────────────────────────────────────────────┘
```

### 2.2 组件说明

| 组件 | 职责 | 技术栈 |
|------|------|--------|
| **网关层** | 消息路由、权限验证、协议转换 | Go/Rust |
| **运行时层** | 任务调度、推理执行、上下文管理 | Python/Node.js |
| **技能层** | 具体任务执行能力 | 插件化架构 |
| **记忆层** | 数据持久化、知识检索 | SQLite/PostgreSQL |
| **Trae 集成** | 开发运维一体化 | AI IDE |

---

## 3. 环境准备

### 3.1 系统要求

```yaml
# 最低配置
cpu: 4核
memory: 8GB
storage: 50GB SSD
os: Ubuntu 22.04 / macOS 12+ / Windows 11

# 推荐配置
cpu: 8核
memory: 16GB
storage: 100GB SSD
gpu: 可选（本地模型推理）
```

### 3.2 依赖安装

```bash
# Ubuntu/Debian
sudo apt update && sudo apt install -y \
    docker.io \
    docker-compose-plugin \
    git \
    curl \
    jq \
    python3 \
    python3-pip \
    nodejs \
    npm

# macOS
brew install docker docker-compose git curl jq python3 node npm

# 验证安装
docker --version
node --version
python3 --version
```

### 3.3 LLM API 配置

```bash
# 配置环境变量
export ANTHROPIC_API_KEY="your-claude-api-key"
export OPENAI_API_KEY="your-openai-api-key"

# 或使用国产大模型
export DASHSCOPE_API_KEY="your-qwen-api-key"
export ZHIPU_API_KEY="your-glm-api-key"
```

---

## 4. OpenClaw 部署配置

### 4.1 快速部署

```bash
# 克隆仓库
git clone https://github.com/openclaw/openclaw.git
cd openclaw

# 使用 Docker Compose 启动
docker compose up -d

# 查看日志
docker compose logs -f
```

### 4.2 配置文件

```yaml
# config.yaml
server:
  host: 0.0.0.0
  port: 8080

gateway:
  telegram:
    enabled: true
    bot_token: "${TELEGRAM_BOT_TOKEN}"
  discord:
    enabled: true
    bot_token: "${DISCORD_BOT_TOKEN}"
  slack:
    enabled: false

agent:
  model: "claude-3-5-sonnet-20241022"
  temperature: 0.7
  max_tokens: 4096
  
memory:
  backend: "sqlite"
  path: "./data/memory.db"
  
skills:
  - name: "terminal"
    enabled: true
    allowed_commands:
      - "docker"
      - "kubectl"
      - "git"
      - "npm"
      - "mvn"
  - name: "file_operations"
    enabled: true
    allowed_paths:
      - "/home/user/projects"
      - "/var/log"
  - name: "http_client"
    enabled: true
    allowed_hosts:
      - "api.github.com"
      - "*.internal.company.com"

security:
  auth_required: true
  rate_limit:
    requests_per_minute: 60
  allowed_users:
    - "user_id_1"
    - "user_id_2"
```

### 4.3 运维技能配置

```yaml
# skills/ops-skill/config.yaml
name: "devops-assistant"
version: "1.0.0"
description: "DevOps 自动化运维技能"

capabilities:
  - id: "server_monitor"
    description: "服务器状态监控"
    triggers:
      - "检查服务器状态"
      - "服务器健康检查"
    actions:
      - type: "shell"
        command: "docker ps --format 'table {{.Names}}\t{{.Status}}'"
      - type: "shell"
        command: "kubectl get pods -A | grep -v Running"

  - id: "log_analysis"
    description: "日志分析"
    triggers:
      - "分析日志"
      - "查看错误日志"
    actions:
      - type: "shell"
        command: "docker logs --tail 100 ${container_name} 2>&1 | grep -i error"

  - id: "deploy_service"
    description: "服务部署"
    triggers:
      - "部署服务"
      - "发布应用"
    actions:
      - type: "shell"
        command: "cd ${project_path} && docker compose pull && docker compose up -d"

  - id: "scale_service"
    description: "服务扩缩容"
    triggers:
      - "扩容服务"
      - "缩容服务"
    actions:
      - type: "shell"
        command: "kubectl scale deployment ${deployment} --replicas=${replicas}"

  - id: "backup_database"
    description: "数据库备份"
    triggers:
      - "备份数据库"
      - "数据库备份"
    actions:
      - type: "shell"
        command: "pg_dump ${database} > /backup/${database}_$(date +%Y%m%d).sql"
```

---

## 5. Trae IDE 集成

### 5.1 Trae 安装

```bash
# 下载 Trae IDE
# macOS
brew install --cask trae

# Windows
winget install ByteDance.Trae

# Linux
curl -fsSL https://trae.dev/install.sh | sh
```

### 5.2 项目配置

```json
// .trae/config.json
{
  "project": {
    "name": "health-manager-system",
    "type": "spring-boot",
    "language": "java"
  },
  "automation": {
    "build": {
      "command": "mvn clean package -DskipTests",
      "watch": ["pom.xml", "src/**/*.java"]
    },
    "test": {
      "command": "mvn test",
      "coverage": true
    },
    "deploy": {
      "stages": ["dev", "staging", "production"],
      "strategy": "blue-green"
    }
  },
  "openclaw": {
    "endpoint": "http://localhost:8080",
    "skills": ["terminal", "file_operations", "http_client"]
  }
}
```

### 5.3 Builder 模式配置

```yaml
# .trae/builder.yaml
templates:
  - name: "microservice"
    description: "Spring Boot 微服务模板"
    files:
      - "src/main/java/{{package}}/Application.java"
      - "src/main/resources/application.yml"
      - "Dockerfile"
      - "docker-compose.yml"
    prompts:
      - "创建一个新的微服务，名称为 ${service_name}"
      
  - name: "api-endpoint"
    description: "REST API 端点模板"
    files:
      - "src/main/java/{{package}}/controller/{{name}}Controller.java"
      - "src/main/java/{{package}}/service/{{name}}Service.java"
      - "src/main/java/{{package}}/repository/{{name}}Repository.java"
    prompts:
      - "为 ${entity} 创建 CRUD API"

workflows:
  - name: "full-stack-feature"
    steps:
      - action: "generate"
        prompt: "创建 ${feature} 功能的前后端代码"
      - action: "test"
        command: "mvn test"
      - action: "review"
        prompt: "检查代码质量"
      - action: "deploy"
        target: "dev"
```

---

## 6. 自动化运维场景

### 6.1 日常巡检

```python
# skills/daily-check/main.py
"""
每日自动巡检技能
"""

async def daily_health_check():
    """执行每日健康检查"""
    results = {}
    
    # 检查 Docker 容器状态
    containers = await shell("docker ps --format '{{.Names}}: {{.Status}}'")
    results["containers"] = parse_container_status(containers)
    
    # 检查 Kubernetes Pod 状态
    pods = await shell("kubectl get pods -A -o json")
    results["pods"] = analyze_pod_status(pods)
    
    # 检查磁盘空间
    disk = await shell("df -h | grep -E '^/dev'")
    results["disk"] = parse_disk_usage(disk)
    
    # 检查内存使用
    memory = await shell("free -h")
    results["memory"] = parse_memory_usage(memory)
    
    # 生成报告
    report = generate_report(results)
    
    # 发送通知
    await send_notification(
        channel="slack",
        message=f"📅 每日巡检报告\n\n{report}"
    )
    
    return results

# 定时任务配置
schedule:
  cron: "0 9 * * *"  # 每天早上9点
  task: daily_health_check
```

### 6.2 故障自愈

```python
# skills/auto-heal/main.py
"""
故障自动修复技能
"""

HEAL_STRATEGIES = {
    "container_down": {
        "check": "docker ps -a | grep Exited",
        "action": "docker start {container_id}",
        "max_retries": 3
    },
    "pod_crash": {
        "check": "kubectl get pods -A --field-selector=status.phase=Failed",
        "action": "kubectl delete pod {pod_name} -n {namespace}",
        "max_retries": 1
    },
    "high_memory": {
        "check": "free | awk '/Mem:/ {print int($3/$2*100)}'",
        "threshold": 90,
        "action": "sync && echo 3 > /proc/sys/vm/drop_caches",
        "max_retries": 1
    },
    "disk_full": {
        "check": "df -h / | tail -1 | awk '{print int($5)}'",
        "threshold": 85,
        "action": "docker system prune -af && journalctl --vacuum-time=3d",
        "max_retries": 1
    }
}

async def auto_heal():
    """自动检测并修复故障"""
    alerts = []
    
    for issue, strategy in HEAL_STRATEGIES.items():
        result = await check_issue(strategy)
        
        if result.needs_healing:
            for attempt in range(strategy["max_retries"]):
                try:
                    await execute_heal(strategy, result)
                    alerts.append(f"✅ 已自动修复: {issue}")
                    break
                except Exception as e:
                    if attempt == strategy["max_retries"] - 1:
                        alerts.append(f"❌ 修复失败: {issue} - {str(e)}")
    
    if alerts:
        await send_alert(alerts)
```

### 6.3 CI/CD 集成

```yaml
# .github/workflows/ai-ops.yml
name: AI Ops Pipeline

on:
  push:
    branches: [main, develop]
  pull_request:
    branches: [main]

jobs:
  ai-analysis:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      
      - name: Trae Code Review
        run: |
          trae review --diff HEAD~1 --output review.md
          
      - name: OpenClaw Security Scan
        run: |
          curl -X POST ${{ secrets.OPENCLAW_ENDPOINT }}/api/scan \
            -H "Authorization: Bearer ${{ secrets.OPENCLAW_TOKEN }}" \
            -d '{"path": ".", "type": "security"}'
          
      - name: Auto-fix Issues
        if: steps.scan.outputs.issues > 0
        run: |
          trae fix --issues review.md --auto-commit
          
  deploy:
    needs: ai-analysis
    runs-on: ubuntu-latest
    steps:
      - name: Deploy with AI Monitor
        run: |
          # 部署服务
          docker compose up -d
          
          # 通知 OpenClaw 开始监控
          curl -X POST ${{ secrets.OPENCLAW_ENDPOINT }}/api/monitor \
            -d '{"service": "health-manager", "action": "start"}'
```

### 6.4 智能告警

```python
# skills/smart-alert/main.py
"""
智能告警处理技能
"""

ALERT_RULES = {
    "service_down": {
        "severity": "critical",
        "auto_action": "restart_service",
        "notification": ["slack", "telegram", "email"]
    },
    "high_latency": {
        "severity": "warning",
        "threshold_ms": 1000,
        "auto_action": "scale_up",
        "notification": ["slack"]
    },
    "error_rate_spike": {
        "severity": "warning",
        "threshold_percent": 5,
        "auto_action": "analyze_logs",
        "notification": ["slack", "email"]
    }
}

async def handle_alert(alert):
    """智能处理告警"""
    rule = ALERT_RULES.get(alert.type)
    
    if not rule:
        return
    
    # AI 分析告警原因
    analysis = await analyze_with_llm(
        prompt=f"""
        分析以下告警并提供可能的原因和建议：
        告警类型: {alert.type}
        告警详情: {alert.details}
        历史数据: {await get_history(alert)}
        """
    )
    
    # 执行自动修复
    if rule["auto_action"]:
        action_result = await execute_action(rule["auto_action"], alert)
        analysis += f"\n\n🔧 自动修复结果: {action_result}"
    
    # 发送通知
    for channel in rule["notification"]:
        await send_notification(
            channel=channel,
            title=f"[{rule['severity'].upper()}] {alert.type}",
            message=analysis
        )
```

---

## 7. 监控与告警

### 7.1 监控架构

```
┌─────────────────────────────────────────────────────────────┐
│                    监控数据采集层                            │
│  ┌─────────┐  ┌─────────┐  ┌─────────┐  ┌─────────┐       │
│  │Prometheus│  │Grafana │  │ELK Stack│  │Jaeger  │       │
│  └────┬────┘  └────┬────┘  └────┬────┘  └────┬────┘       │
└───────┼────────────┼────────────┼────────────┼─────────────┘
        │            │            │            │
        └────────────┴─────┬──────┴────────────┘
                          │
┌─────────────────────────▼───────────────────────────────────┐
│                    OpenClaw 分析层                           │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  AI 驱动的异常检测 │ 根因分析 │ 预测性维护           │   │
│  └─────────────────────────────────────────────────────┘   │
└─────────────────────────┬───────────────────────────────────┘
                          │
┌─────────────────────────▼───────────────────────────────────┐
│                    告警通知层                                │
│  ┌─────────┐  ┌─────────┐  ┌─────────┐  ┌─────────┐       │
│  │ Slack   │  │Telegram │  │  Email  │  │  SMS   │       │
│  └─────────┘  └─────────┘  └─────────┘  └─────────┘       │
└─────────────────────────────────────────────────────────────┘
```

### 7.2 监控配置

```yaml
# monitoring/prometheus/rules.yml
groups:
  - name: openclaw_alerts
    rules:
      - alert: ServiceDown
        expr: up == 0
        for: 1m
        labels:
          severity: critical
        annotations:
          summary: "服务 {{ $labels.job }} 已下线"
          
      - alert: HighMemoryUsage
        expr: (node_memory_MemTotal_bytes - node_memory_MemAvailable_bytes) / node_memory_MemTotal_bytes > 0.9
        for: 5m
        labels:
          severity: warning
        annotations:
          summary: "内存使用率超过 90%"
          
      - alert: HighErrorRate
        expr: rate(http_requests_total{status=~"5.."}[5m]) / rate(http_requests_total[5m]) > 0.05
        for: 2m
        labels:
          severity: warning
        annotations:
          summary: "错误率超过 5%"
```

### 7.3 Grafana Dashboard

```json
{
  "dashboard": {
    "title": "OpenClaw + Trae Ops Dashboard",
    "panels": [
      {
        "title": "服务健康状态",
        "type": "stat",
        "targets": [
          {
            "expr": "sum(up) / count(up)",
            "legendFormat": "健康率"
          }
        ]
      },
      {
        "title": "AI 任务执行统计",
        "type": "graph",
        "targets": [
          {
            "expr": "rate(openclaw_tasks_total[5m])",
            "legendFormat": "任务/秒"
          },
          {
            "expr": "rate(openclaw_tasks_success_total[5m])",
            "legendFormat": "成功/秒"
          }
        ]
      },
      {
        "title": "Trae 自动化统计",
        "type": "graph",
        "targets": [
          {
            "expr": "rate(trae_builds_total[1h])",
            "legendFormat": "构建/小时"
          },
          {
            "expr": "rate(trae_deploys_total[1h])",
            "legendFormat": "部署/小时"
          }
        ]
      }
    ]
  }
}
```

---

## 8. 安全最佳实践

### 8.1 权限控制

```yaml
# security/rbac.yaml
roles:
  - name: "ops-viewer"
    permissions:
      - "read:logs"
      - "read:metrics"
      - "read:status"
      
  - name: "ops-operator"
    permissions:
      - "read:*"
      - "execute:restart"
      - "execute:scale"
      - "execute:deploy"
      
  - name: "ops-admin"
    permissions:
      - "*"

users:
  - id: "user_001"
    name: "运维工程师"
    roles: ["ops-operator"]
    
  - id: "user_002"
    name: "运维主管"
    roles: ["ops-admin"]
```

### 8.2 敏感信息管理

```bash
# 使用 Vault 或 Kubernetes Secrets
# 不要在配置文件中硬编码敏感信息

# 环境变量注入
export DB_PASSWORD="$(vault read -field=password secret/database)"
export API_KEY="$(kubectl get secret api-key -o jsonpath='{.data.key}' | base64 -d)"

# OpenClaw 配置引用
# config.yaml
database:
  password: "${DB_PASSWORD}"
api:
  key: "${API_KEY}"
```

### 8.3 审计日志

```python
# skills/audit/main.py
"""
审计日志技能
"""

async def log_action(user, action, resource, result):
    """记录所有操作"""
    audit_entry = {
        "timestamp": datetime.utcnow().isoformat(),
        "user": user,
        "action": action,
        "resource": resource,
        "result": result,
        "ip": get_client_ip(),
        "user_agent": get_user_agent()
    }
    
    await db.insert("audit_logs", audit_entry)
    
    # 敏感操作实时告警
    if action in SENSITIVE_ACTIONS:
        await send_alert(
            level="warning",
            message=f"敏感操作: {user} 执行了 {action} on {resource}"
        )
```

---

## 9. 故障排查指南

### 9.1 常见问题

| 问题 | 可能原因 | 解决方案 |
|------|----------|----------|
| OpenClaw 无法启动 | 端口被占用 | `lsof -i :8080` 查找并终止占用进程 |
| LLM 响应超时 | API 限流 | 检查 API 配额，考虑使用本地模型 |
| 技能执行失败 | 权限不足 | 检查技能配置中的权限设置 |
| 记忆丢失 | 数据库连接问题 | 检查数据库连接配置 |
| Trae 构建失败 | 依赖问题 | 清理依赖缓存重新安装 |

### 9.2 诊断命令

```bash
# OpenClaw 诊断
docker compose logs openclaw --tail 100
curl http://localhost:8080/health

# Trae 诊断
trae doctor
trae logs --tail 50

# 系统诊断
docker ps -a
kubectl get pods -A
journalctl -u openclaw -f
```

### 9.3 日志分析

```python
# skills/log-analyzer/main.py
"""
AI 日志分析技能
"""

async def analyze_error_logs(service, time_range="1h"):
    """使用 AI 分析错误日志"""
    # 收集日志
    logs = await collect_logs(service, time_range, level="error")
    
    # AI 分析
    analysis = await llm.analyze(
        prompt=f"""
        分析以下错误日志，找出：
        1. 主要错误类型
        2. 可能的根本原因
        3. 建议的解决方案
        
        日志内容：
        {logs}
        """
    )
    
    return analysis
```

---

## 10. 附录

### 10.1 命令速查表

```bash
# OpenClaw 命令
openclaw start              # 启动服务
openclaw stop               # 停止服务
openclaw status             # 查看状态
openclaw skill list         # 列出技能
openclaw skill install <name>  # 安装技能

# Trae 命令
trae new <project>          # 创建新项目
trae build                  # 构建项目
trae deploy <env>           # 部署到环境
trae review                 # AI 代码审查
trae fix                    # AI 自动修复

# 运维命令
docker compose ps           # 查看容器状态
kubectl get all             # 查看 K8s 资源
curl http://localhost:8080/api/health  # 健康检查
```

### 10.2 配置模板

```yaml
# 完整配置模板
# openclaw-config.yaml

server:
  host: 0.0.0.0
  port: 8080
  
gateway:
  telegram:
    enabled: true
    bot_token: "${TELEGRAM_BOT_TOKEN}"
  discord:
    enabled: false
  slack:
    enabled: true
    bot_token: "${SLACK_BOT_TOKEN}"
    
agent:
  model: "claude-3-5-sonnet-20241022"
  fallback_model: "gpt-4-turbo"
  temperature: 0.7
  max_tokens: 4096
  
memory:
  backend: "postgresql"
  host: "${DB_HOST}"
  port: 5432
  database: "openclaw"
  user: "${DB_USER}"
  password: "${DB_PASSWORD}"
  
skills:
  - terminal
  - file_operations
  - http_client
  - database
  - docker
  - kubernetes
  
security:
  auth_required: true
  rate_limit: 60
  audit_log: true
  
monitoring:
  enabled: true
  prometheus:
    endpoint: "http://prometheus:9090"
  grafana:
    endpoint: "http://grafana:3000"
    
trae:
  endpoint: "http://localhost:3001"
  auto_sync: true
```

### 10.3 参考资源

- [OpenClaw 官方文档](https://docs.openclaw.ai)
- [Trae IDE 文档](https://docs.trae.dev)
- [Claude API 文档](https://docs.anthropic.com)
- [Docker 官方文档](https://docs.docker.com)
- [Kubernetes 官方文档](https://kubernetes.io/docs)

---

## 版本历史

| 版本 | 日期 | 更新内容 |
|------|------|----------|
| v1.0.0 | 2026-02-23 | 初始版本 |

---

**文档维护**: DevOps Team  
**最后更新**: 2026-02-23

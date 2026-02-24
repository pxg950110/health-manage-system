# OpenClaw + Trae 自动化开发任务执行方案
## 飞书/微信远程操作指南

## 目录

1. [方案概述](#1-方案概述)
2. [系统架构](#2-系统架构)
3. [飞书机器人集成](#3-飞书机器人集成)
4. [微信/企业微信集成](#4-微信企业微信集成)
5. [OpenClaw 任务执行引擎](#5-openclaw-任务执行引擎)
6. [Trae IDE 自动化开发](#6-trae-ide-自动化开发)
7. [实战场景](#7-实战场景)
8. [部署指南](#8-部署指南)
9. [安全与权限](#9-安全与权限)
10. [故障排查](#10-故障排查)

---

## 1. 方案概述

### 1.1 核心能力

通过飞书或微信发送指令，远程控制 OpenClaw + Trae 执行开发任务：

```
用户 → 飞书/微信 → OpenClaw → Trae IDE → 执行任务 → 结果反馈
```

### 1.2 支持的任务类型

| 任务类型 | 描述 | 示例指令 |
|----------|------|----------|
| **代码生成** | 生成新功能代码 | "创建用户登录API" |
| **代码审查** | AI 代码审查 | "审查 PR #123" |
| **Bug 修复** | 自动定位修复 | "修复登录页面的报错" |
| **项目构建** | 编译打包 | "构建并部署到测试环境" |
| **测试执行** | 运行测试用例 | "运行所有单元测试" |
| **文档生成** | 自动生成文档 | "生成 API 文档" |
| **数据库操作** | 数据库管理 | "执行数据库迁移" |
| **服务部署** | 部署服务 | "部署 v1.2.0 到生产" |

### 1.3 技术栈

```
┌─────────────────────────────────────────────────────────────┐
│                      通讯层                                  │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐         │
│  │  飞书机器人  │  │ 企业微信机器人│  │ 微信个人号  │         │
│  └──────┬──────┘  └──────┬──────┘  └──────┬──────┘         │
└─────────┼────────────────┼────────────────┼─────────────────┘
          │                │                │
          └────────────────┼────────────────┘
                           │
┌──────────────────────────▼──────────────────────────────────┐
│                    OpenClaw 网关                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  消息路由 │ 权限验证 │ 指令解析 │ 会话管理           │   │
│  └─────────────────────────────────────────────────────┘   │
└──────────────────────────┬──────────────────────────────────┘
                           │
┌──────────────────────────▼──────────────────────────────────┐
│                    任务执行层                                │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐         │
│  │  Trae IDE   │  │  Git 操作   │  │  Docker/K8s │         │
│  └─────────────┘  └─────────────┘  └─────────────┘         │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐         │
│  │  代码生成   │  │  测试执行   │  │  部署发布   │         │
│  └─────────────┘  └─────────────┘  └─────────────┘         │
└─────────────────────────────────────────────────────────────┘
```

---

## 2. 系统架构

### 2.1 整体架构图

```
                              ┌─────────────────┐
                              │   开发者用户    │
                              └────────┬────────┘
                                       │
              ┌────────────────────────┼────────────────────────┐
              │                        │                        │
              ▼                        ▼                        ▼
     ┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
     │    飞书 App     │    │   企业微信 App   │    │    微信 App     │
     └────────┬────────┘    └────────┬────────┘    └────────┬────────┘
              │                      │                      │
              ▼                      ▼                      ▼
     ┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
     │  飞书开放平台    │    │  企业微信API    │    │  Mojo-Weixin    │
     │  Webhook/API    │    │    Webhook      │    │    协议层       │
     └────────┬────────┘    └────────┬────────┘    └────────┬────────┘
              │                      │                      │
              └──────────────────────┼──────────────────────┘
                                     │
                                     ▼
                     ┌───────────────────────────────┐
                     │      OpenClaw Gateway         │
                     │  ┌─────────────────────────┐  │
                     │  │ 消息队列 (Redis/RabbitMQ)│  │
                     │  └─────────────────────────┘  │
                     │  ┌─────────────────────────┐  │
                     │  │ 会话管理 & 上下文存储   │  │
                     │  └─────────────────────────┘  │
                     └───────────────┬───────────────┘
                                     │
                     ┌───────────────┼───────────────┐
                     │               │               │
                     ▼               ▼               ▼
            ┌──────────────┐ ┌──────────────┐ ┌──────────────┐
            │  LLM 推理层   │ │  技能执行层   │ │  Trae 集成   │
            │  (Claude/GPT) │ │  (插件系统)   │ │  (IDE API)   │
            └──────────────┘ └──────────────┘ └──────────────┘
                                     │
                                     ▼
                     ┌───────────────────────────────┐
                     │       开发环境 / CI/CD        │
                     │  ┌───────┐ ┌───────┐ ┌─────┐ │
                     │  │  Git  │ │ Docker│ │ K8s │ │
                     │  └───────┘ └───────┘ └─────┘ │
                     └───────────────────────────────┘
```

### 2.2 数据流

```
1. 用户发送指令
   用户: "@DevBot 创建一个用户注册API"

2. 消息路由
   飞书/微信 → OpenClaw Gateway → 消息队列

3. 指令解析
   OpenClaw → LLM 解析意图 → 确定执行计划

4. 任务执行
   OpenClaw → Trae IDE API → 生成代码

5. 结果反馈
   Trae → OpenClaw → 飞书/微信 → 用户
```

---

## 3. 飞书机器人集成

### 3.1 创建飞书应用

```bash
# 1. 访问飞书开放平台
# https://open.feishu.cn

# 2. 创建企业自建应用
# - 应用名称: DevOps Assistant
# - 应用类型: 企业自建应用

# 3. 获取凭证
App ID: cli_xxxxxxxxxxxx
App Secret: xxxxxxxxxxxxxxxxxxxxxxxx
```

### 3.2 配置权限

```json
{
  "permissions": [
    "im:message",
    "im:message:send_as_bot",
    "im:chat",
    "im:chat:readonly",
    "im:chat.member:readonly",
    "contact:user.base:readonly",
    "contact:user.id:readonly"
  ]
}
```

### 3.3 飞书机器人服务端代码

```python
# feishu_bot/server.py
"""
飞书机器人服务端
"""

from fastapi import FastAPI, Request, Response
from fastapi.responses import JSONResponse
import hashlib
import json
import asyncio
from typing import Optional

app = FastAPI()

class FeishuBot:
    def __init__(self, app_id: str, app_secret: str):
        self.app_id = app_id
        self.app_secret = app_secret
        self.tenant_access_token = None
        self.openclaw_endpoint = "http://localhost:8080/api/execute"
        
    async def get_tenant_access_token(self) -> str:
        """获取租户访问令牌"""
        import httpx
        async with httpx.AsyncClient() as client:
            response = await client.post(
                "https://open.feishu.cn/open-apis/auth/v3/tenant_access_token/internal",
                json={
                    "app_id": self.app_id,
                    "app_secret": self.app_secret
                }
            )
            data = response.json()
            self.tenant_access_token = data.get("tenant_access_token")
            return self.tenant_access_token
    
    async def send_message(self, receive_id: str, msg_type: str, content: dict):
        """发送消息"""
        import httpx
        if not self.tenant_access_token:
            await self.get_tenant_access_token()
            
        async with httpx.AsyncClient() as client:
            await client.post(
                "https://open.feishu.cn/open-apis/im/v1/messages",
                headers={
                    "Authorization": f"Bearer {self.tenant_access_token}",
                    "Content-Type": "application/json"
                },
                json={
                    "receive_id": receive_id,
                    "msg_type": msg_type,
                    "content": json.dumps(content)
                }
            )
    
    async def send_card_message(self, receive_id: str, title: str, content: str, buttons: list = None):
        """发送卡片消息"""
        card = {
            "type": "template",
            "data": {
                "template_id": "AAqkzJ8MQ",  # 官方模板
                "template_variable": {
                    "title": title,
                    "content": content
                }
            }
        }
        
        if buttons:
            card["data"]["template_variable"]["buttons"] = buttons
            
        await self.send_message(receive_id, "interactive", card)

bot = FeishuBot(
    app_id="cli_xxxxxxxxxxxx",
    app_secret="your_app_secret"
)

@app.post("/feishu/webhook")
async def handle_webhook(request: Request):
    """处理飞书事件回调"""
    body = await request.body()
    headers = request.headers
    
    # 验证签名
    timestamp = headers.get("X-Lark-Request-Timestamp")
    nonce = headers.get("X-Lark-Request-Nonce")
    signature = headers.get("X-Lark-Signature")
    
    # URL 验证
    data = json.loads(body)
    if data.get("type") == "url_verification":
        return JSONResponse({"challenge": data.get("challenge")})
    
    # 处理消息事件
    event = data.get("event", {})
    message = event.get("message", {})
    
    if message.get("message_type") == "text":
        content = json.loads(message.get("content", "{}"))
        text = content.get("text", "")
        
        # 获取发送者信息
        sender = event.get("sender", {})
        sender_id = sender.get("sender_id", {}).get("user_id")
        
        # 调用 OpenClaw 处理
        result = await process_with_openclaw(text, sender_id)
        
        # 发送回复
        await bot.send_message(
            receive_id=message.get("chat_id"),
            msg_type="text",
            content={"text": result}
        )
    
    return JSONResponse({"code": 0})

async def process_with_openclaw(command: str, user_id: str) -> str:
    """调用 OpenClaw 处理指令"""
    import httpx
    
    async with httpx.AsyncClient() as client:
        response = await client.post(
            "http://localhost:8080/api/execute",
            json={
                "command": command,
                "user_id": user_id,
                "source": "feishu"
            },
            timeout=300.0
        )
        return response.json().get("result", "执行完成")

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)
```

### 3.4 飞书卡片消息模板

```json
{
  "config": {
    "wide_screen_mode": true
  },
  "elements": [
    {
      "tag": "div",
      "text": {
        "content": "**🤖 DevOps Assistant**\n任务执行结果",
        "tag": "lark_md"
      }
    },
    {
      "tag": "hr"
    },
    {
      "tag": "div",
      "fields": [
        {
          "is_short": true,
          "text": {
            "content": "**任务类型**\n代码生成",
            "tag": "lark_md"
          }
        },
        {
          "is_short": true,
          "text": {
            "content": "**执行状态**\n✅ 成功",
            "tag": "lark_md"
          }
        }
      ]
    },
    {
      "tag": "div",
      "text": {
        "content": "**执行详情**\n已创建 UserController.java\n已创建 UserService.java\n已创建 UserRepository.java",
        "tag": "lark_md"
      }
    },
    {
      "tag": "action",
      "actions": [
        {
          "tag": "button",
          "text": {
            "content": "查看代码",
            "tag": "plain_text"
          },
          "type": "primary",
          "url": "https://github.com/xxx/pull/123"
        },
        {
          "tag": "button",
          "text": {
            "content": "部署测试",
            "tag": "plain_text"
          },
          "type": "default",
          "value": {
            "action": "deploy",
            "env": "test"
          }
        }
      ]
    }
  ]
}
```

---

## 4. 微信/企业微信集成

### 4.1 企业微信机器人

```python
# wechat_work/bot.py
"""
企业微信机器人
"""

import hashlib
import httpx
from fastapi import FastAPI, Request
from fastapi.responses import JSONResponse
import json
import base64
import asyncio

app = FastAPI()

class WeChatWorkBot:
    def __init__(self, webhook_url: str):
        self.webhook_url = webhook_url
        self.openclaw_endpoint = "http://localhost:8080/api/execute"
    
    async def send_text(self, content: str, mentioned_list: list = None):
        """发送文本消息"""
        data = {
            "msgtype": "text",
            "text": {
                "content": content
            }
        }
        if mentioned_list:
            data["text"]["mentioned_list"] = mentioned_list
            
        async with httpx.AsyncClient() as client:
            await client.post(self.webhook_url, json=data)
    
    async def send_markdown(self, content: str):
        """发送 Markdown 消息"""
        async with httpx.AsyncClient() as client:
            await client.post(
                self.webhook_url,
                json={
                    "msgtype": "markdown",
                    "markdown": {
                        "content": content
                    }
                }
            )
    
    async def send_card(self, title: str, content: str, buttons: list = None):
        """发送卡片消息"""
        card_content = f"### {title}\n{content}"
        
        if buttons:
            card_content += "\n\n"
            for btn in buttons:
                card_content += f"[{btn['text']}]({btn['url']})  "
        
        await self.send_markdown(card_content)

bot = WeChatWorkBot(
    webhook_url="https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx"
)

@app.post("/wechat/work/callback")
async def handle_callback(request: Request):
    """处理企业微信回调"""
    body = await request.body()
    data = json.loads(body)
    
    # 处理消息
    if data.get("MsgType") == "text":
        content = data.get("Content")
        from_user = data.get("FromUserName")
        
        # 调用 OpenClaw
        result = await process_command(content, from_user)
        
        # 发送回复
        await bot.send_text(result)
    
    return JSONResponse({"code": 0, "msg": "success"})

async def process_command(command: str, user_id: str) -> str:
    """处理指令"""
    async with httpx.AsyncClient() as client:
        response = await client.post(
            "http://localhost:8080/api/execute",
            json={
                "command": command,
                "user_id": user_id,
                "source": "wechat_work"
            },
            timeout=300.0
        )
        return response.json().get("result", "执行完成")
```

### 4.2 微信个人号机器人 (Mojo-Weixin)

```perl
# wechat_personal/bot.pl
#!/usr/bin/env perl
use Mojo::Weixin;
use Mojo::JSON qw(encode_json decode_json);
use Mojo::UserAgent;

my $ua = Mojo::UserAgent->new;
my $openclaw_endpoint = "http://localhost:8080/api/execute";

my $client = Mojo::Weixin->new(
    log_level   => "info",
    http_debug  => 0,
);

# 加载插件
$client->load("ShowMsg");
$client->load("Openwx", listen => [{host=>"0.0.0.0",port=>9000}]);

# 好友消息处理
$client->on(receive_message=>sub{
    my($client,$msg)=@_;
    
    # 只处理文本消息
    return if $msg->type ne "txt_message";
    
    # 调用 OpenClaw
    my $tx = $ua->post(
        $openclaw_endpoint => json => {
            command  => $msg->content,
            user_id  => $msg->sender->id,
            source   => "wechat_personal"
        }
    );
    
    my $result = $tx->res->json->{result} // "执行完成";
    $msg->reply($result);
});

# 群消息处理
$client->on(receive_group_message=>sub{
    my($client,$msg)=@_;
    
    return if $msg->type ne "txt_message";
    
    # 检查是否 @机器人
    my $bot_name = "DevBot";
    if ($msg->content =~ /\@$bot_name/) {
        # 提取指令
        my $command = $msg->content;
        $command =~ s/\@$bot_name//g;
        $command =~ s/^\s+|\s+$//g;
        
        # 调用 OpenClaw
        my $tx = $ua->post(
            $openclaw_endpoint => json => {
                command  => $command,
                user_id  => $msg->sender->id,
                group_id => $msg->group->id,
                source   => "wechat_personal"
            }
        );
        
        my $result = $tx->res->json->{result} // "执行完成";
        $msg->reply($result);
    }
});

$client->run();
```

---

## 5. OpenClaw 任务执行引擎

### 5.1 指令解析技能

```python
# openclaw/skills/dev_command/config.yaml
name: "dev-command-processor"
version: "1.0.0"
description: "开发任务指令处理技能"

capabilities:
  - id: "create_api"
    description: "创建 API 接口"
    triggers:
      - "创建.*API"
      - "新建.*接口"
      - "添加.*API"
    actions:
      - type: "trae"
        command: "generate"
        params:
          template: "api-endpoint"
          
  - id: "create_entity"
    description: "创建实体类"
    triggers:
      - "创建.*实体"
      - "新建.*Entity"
      - "添加.*模型"
    actions:
      - type: "trae"
        command: "generate"
        params:
          template: "jpa-entity"
          
  - id: "create_service"
    description: "创建服务类"
    triggers:
      - "创建.*服务"
      - "新建.*Service"
    actions:
      - type: "trae"
        command: "generate"
        params:
          template: "service-class"
          
  - id: "run_tests"
    description: "运行测试"
    triggers:
      - "运行.*测试"
      - "执行.*测试"
      - "跑.*测试"
    actions:
      - type: "shell"
        command: "cd ${project_path} && mvn test"
        
  - id: "build_project"
    description: "构建项目"
    triggers:
      - "构建项目"
      - "编译项目"
      - "打包"
    actions:
      - type: "shell"
        command: "cd ${project_path} && mvn clean package -DskipTests"
        
  - id: "deploy_service"
    description: "部署服务"
    triggers:
      - "部署.*到"
      - "发布.*到"
    actions:
      - type: "shell"
        command: "cd ${project_path} && docker compose -f docker-compose.${env}.yml up -d"
        
  - id: "code_review"
    description: "代码审查"
    triggers:
      - "审查.*代码"
      - "检查.*代码"
      - "review"
    actions:
      - type: "trae"
        command: "review"
        
  - id: "fix_bug"
    description: "修复 Bug"
    triggers:
      - "修复.*bug"
      - "修复.*错误"
      - "解决.*问题"
    actions:
      - type: "trae"
        command: "fix"
```

### 5.2 任务执行器

```python
# openclaw/executor/task_executor.py
"""
任务执行器
"""

import asyncio
import httpx
from typing import Dict, Any, Optional
from dataclasses import dataclass
from enum import Enum
import re

class TaskStatus(Enum):
    PENDING = "pending"
    RUNNING = "running"
    SUCCESS = "success"
    FAILED = "failed"

@dataclass
class Task:
    id: str
    command: str
    user_id: str
    source: str
    status: TaskStatus = TaskStatus.PENDING
    result: Optional[str] = None
    error: Optional[str] = None

class TaskExecutor:
    def __init__(self, trae_endpoint: str, project_path: str):
        self.trae_endpoint = trae_endpoint
        self.project_path = project_path
        self.tasks: Dict[str, Task] = {}
        
    async def parse_command(self, command: str) -> Dict[str, Any]:
        """使用 LLM 解析指令"""
        prompt = f"""
        解析以下开发指令，返回 JSON 格式的执行计划：
        
        指令: {command}
        
        返回格式:
        {{
            "task_type": "create_api|create_entity|run_tests|build|deploy|...",
            "params": {{
                "name": "...",
                "fields": [...],
                "env": "dev|test|prod",
                ...
            }},
            "confidence": 0.0-1.0
        }}
        """
        
        async with httpx.AsyncClient() as client:
            response = await client.post(
                "http://localhost:8080/api/llm/complete",
                json={"prompt": prompt, "max_tokens": 500}
            )
            return response.json()
    
    async def execute_via_trae(self, task_type: str, params: Dict) -> Dict:
        """通过 Trae IDE 执行任务"""
        async with httpx.AsyncClient(timeout=300.0) as client:
            response = await client.post(
                f"{self.trae_endpoint}/api/execute",
                json={
                    "action": task_type,
                    "params": params,
                    "project_path": self.project_path
                }
            )
            return response.json()
    
    async def execute_shell(self, command: str) -> Dict:
        """执行 Shell 命令"""
        import subprocess
        
        try:
            result = subprocess.run(
                command,
                shell=True,
                capture_output=True,
                text=True,
                timeout=300
            )
            return {
                "success": result.returncode == 0,
                "output": result.stdout,
                "error": result.stderr
            }
        except subprocess.TimeoutExpired:
            return {"success": False, "error": "命令执行超时"}
        except Exception as e:
            return {"success": False, "error": str(e)}
    
    async def execute(self, task: Task) -> Task:
        """执行任务"""
        task.status = TaskStatus.RUNNING
        
        try:
            # 解析指令
            parsed = await self.parse_command(task.command)
            task_type = parsed.get("task_type")
            params = parsed.get("params", {})
            
            # 根据任务类型执行
            if task_type in ["create_api", "create_entity", "create_service", "code_review", "fix_bug"]:
                result = await self.execute_via_trae(task_type, params)
            elif task_type in ["run_tests", "build_project", "deploy_service"]:
                result = await self.execute_shell(
                    self._build_shell_command(task_type, params)
                )
            else:
                # 尝试通过 Trae 处理
                result = await self.execute_via_trae("general", {"command": task.command})
            
            if result.get("success"):
                task.status = TaskStatus.SUCCESS
                task.result = result.get("output", "执行成功")
            else:
                task.status = TaskStatus.FAILED
                task.error = result.get("error", "执行失败")
                
        except Exception as e:
            task.status = TaskStatus.FAILED
            task.error = str(e)
        
        return task
    
    def _build_shell_command(self, task_type: str, params: Dict) -> str:
        """构建 Shell 命令"""
        commands = {
            "run_tests": f"cd {self.project_path} && mvn test",
            "build_project": f"cd {self.project_path} && mvn clean package -DskipTests",
            "deploy_service": f"cd {self.project_path} && docker compose -f docker-compose.{params.get('env', 'dev')}.yml up -d"
        }
        return commands.get(task_type, "")

# FastAPI 服务
from fastapi import FastAPI, HTTPException
import uuid

app = FastAPI()
executor = TaskExecutor(
    trae_endpoint="http://localhost:3001",
    project_path="/home/user/projects/health-manager-system"
)

@app.post("/api/execute")
async def execute_task(command: str, user_id: str, source: str):
    """执行开发任务"""
    task = Task(
        id=str(uuid.uuid4()),
        command=command,
        user_id=user_id,
        source=source
    )
    
    result = await executor.execute(task)
    
    return {
        "task_id": task.id,
        "status": task.status.value,
        "result": task.result,
        "error": task.error
    }

@app.get("/api/tasks/{task_id}")
async def get_task_status(task_id: str):
    """获取任务状态"""
    if task_id not in executor.tasks:
        raise HTTPException(status_code=404, detail="任务不存在")
    return executor.tasks[task_id]
```

---

## 6. Trae IDE 自动化开发

### 6.1 Trae API 服务

```python
# trae_api/server.py
"""
Trae IDE API 服务
"""

from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from typing import Dict, List, Optional
import subprocess
import os
import json
import httpx

app = FastAPI(title="Trae IDE API")

class ExecuteRequest(BaseModel):
    action: str
    params: Dict
    project_path: str

class GenerateRequest(BaseModel):
    template: str
    name: str
    fields: Optional[List[Dict]] = None
    options: Optional[Dict] = None

class ReviewRequest(BaseModel):
    files: Optional[List[str]] = None
    diff: Optional[str] = None
    pr_number: Optional[int] = None

class FixRequest(BaseModel):
    description: str
    files: Optional[List[str]] = None
    auto_commit: bool = False

@app.post("/api/execute")
async def execute(request: ExecuteRequest):
    """执行开发任务"""
    action_handlers = {
        "generate": handle_generate,
        "review": handle_review,
        "fix": handle_fix,
        "refactor": handle_refactor,
        "test": handle_test,
        "document": handle_document,
        "general": handle_general
    }
    
    handler = action_handlers.get(request.action)
    if not handler:
        raise HTTPException(status_code=400, detail=f"未知操作: {request.action}")
    
    result = await handler(request.params, request.project_path)
    return {"success": True, "output": result}

async def handle_generate(params: Dict, project_path: str) -> str:
    """生成代码"""
    template = params.get("template")
    name = params.get("name")
    fields = params.get("fields", [])
    
    # 调用 Trae Builder 模式
    prompt = f"""
    在项目 {project_path} 中创建 {template}:
    - 名称: {name}
    - 字段: {json.dumps(fields, ensure_ascii=False)}
    
    请生成完整的代码文件。
    """
    
    # 模拟调用 Trae CLI
    result = subprocess.run(
        ["trae", "generate", "--template", template, "--name", name, "--project", project_path],
        capture_output=True,
        text=True
    )
    
    return result.stdout or f"已创建 {template}: {name}"

async def handle_review(params: Dict, project_path: str) -> str:
    """代码审查"""
    files = params.get("files", [])
    
    # 调用 Trae Review
    result = subprocess.run(
        ["trae", "review", "--project", project_path] + (["--files", ",".join(files)] if files else []),
        capture_output=True,
        text=True
    )
    
    return result.stdout

async def handle_fix(params: Dict, project_path: str) -> str:
    """修复 Bug"""
    description = params.get("description")
    auto_commit = params.get("auto_commit", False)
    
    # 调用 Trae Fix
    cmd = ["trae", "fix", "--description", description, "--project", project_path]
    if auto_commit:
        cmd.append("--auto-commit")
    
    result = subprocess.run(cmd, capture_output=True, text=True)
    return result.stdout

async def handle_refactor(params: Dict, project_path: str) -> str:
    """重构代码"""
    target = params.get("target")
    strategy = params.get("strategy", "optimize")
    
    result = subprocess.run(
        ["trae", "refactor", "--target", target, "--strategy", strategy, "--project", project_path],
        capture_output=True,
        text=True
    )
    return result.stdout

async def handle_test(params: Dict, project_path: str) -> str:
    """生成测试"""
    target = params.get("target")
    coverage = params.get("coverage", True)
    
    result = subprocess.run(
        ["trae", "test", "--target", target, "--project", project_path] + (["--coverage"] if coverage else []),
        capture_output=True,
        text=True
    )
    return result.stdout

async def handle_document(params: Dict, project_path: str) -> str:
    """生成文档"""
    doc_type = params.get("type", "api")
    output_format = params.get("format", "markdown")
    
    result = subprocess.run(
        ["trae", "document", "--type", doc_type, "--format", output_format, "--project", project_path],
        capture_output=True,
        text=True
    )
    return result.stdout

async def handle_general(params: Dict, project_path: str) -> str:
    """通用任务处理"""
    command = params.get("command")
    
    # 使用 LLM 理解并执行
    result = subprocess.run(
        ["trae", "ask", command, "--project", project_path],
        capture_output=True,
        text=True
    )
    return result.stdout

# 健康检查
@app.get("/health")
async def health():
    return {"status": "healthy"}

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=3001)
```

### 6.2 代码生成模板

```yaml
# .trae/templates.yaml
templates:
  - id: "api-endpoint"
    name: "REST API 端点"
    description: "创建完整的 REST API 端点"
    files:
      - source: "templates/controller.java.j2"
        target: "src/main/java/{{package}}/controller/{{name}}Controller.java"
      - source: "templates/service.java.j2"
        target: "src/main/java/{{package}}/service/{{name}}Service.java"
      - source: "templates/service-impl.java.j2"
        target: "src/main/java/{{package}}/service/impl/{{name}}ServiceImpl.java"
      - source: "templates/repository.java.j2"
        target: "src/main/java/{{package}}/repository/{{name}}Repository.java"
      - source: "templates/dto.java.j2"
        target: "src/main/java/{{package}}/dto/{{name}}DTO.java"
    prompts:
      - "创建 {{name}} 的 CRUD API"
      - "为 {{name}} 添加 REST 接口"

  - id: "jpa-entity"
    name: "JPA 实体类"
    description: "创建 JPA 实体类"
    files:
      - source: "templates/entity.java.j2"
        target: "src/main/java/{{package}}/entity/{{name}}.java"
    prompts:
      - "创建 {{name}} 实体"
      - "新建 {{name}} 数据模型"

  - id: "service-class"
    name: "服务类"
    description: "创建服务层类"
    files:
      - source: "templates/service.java.j2"
        target: "src/main/java/{{package}}/service/{{name}}Service.java"
      - source: "templates/service-impl.java.j2"
        target: "src/main/java/{{package}}/service/impl/{{name}}ServiceImpl.java"
    prompts:
      - "创建 {{name}} 服务"
      - "新建 {{name}} 业务逻辑"

  - id: "react-component"
    name: "React 组件"
    description: "创建 React 组件"
    files:
      - source: "templates/component.tsx.j2"
        target: "src/components/{{name}}/{{name}}.tsx"
      - source: "templates/styles.ts.j2"
        target: "src/components/{{name}}/styles.ts"
      - source: "templates/index.ts.j2"
        target: "src/components/{{name}}/index.ts"
    prompts:
      - "创建 {{name}} 组件"
      - "新建 {{name}} 页面"
```

---

## 7. 实战场景

### 7.1 场景一：创建新 API

```
用户: @DevBot 创建一个用户登录API，包含用户名和密码字段

执行流程:
1. OpenClaw 解析指令 → task_type: create_api, params: {name: "UserLogin", fields: [...]}
2. Trae 生成代码:
   - UserController.java
   - UserService.java
   - UserRepository.java
   - LoginRequestDTO.java
   - LoginResponseDTO.java
3. 返回结果:
   ✅ 已创建用户登录 API
   - UserController: src/main/java/.../controller/UserController.java
   - UserService: src/main/java/.../service/UserService.java
   - 相关文件已创建完成
   
   [查看代码] [运行测试] [部署测试环境]
```

### 7.2 场景二：Bug 修复

```
用户: @DevBot 修复登录页面的报错，用户点击登录按钮没有反应

执行流程:
1. OpenClaw 分析问题
2. Trae 扫描相关代码
3. AI 定位问题: LoginButton onClick 事件未绑定
4. 自动修复代码
5. 返回结果:
   ✅ 已修复问题
   
   问题: LoginButton 组件的 onClick 事件未正确绑定
   修复: 已在 src/pages/Login.tsx 中添加事件处理
   
   修改文件:
   - src/pages/Login.tsx (修改 3 行)
   
   [查看修改] [运行测试] [提交代码]
```

### 7.3 场景三：代码审查

```
用户: @DevBot 审查今天的代码提交

执行流程:
1. OpenClaw 获取今日提交记录
2. Trae 分析代码变更
3. AI 生成审查报告
4. 返回结果:
   📋 代码审查报告
   
   审查范围: 今日提交 (5 commits, 12 files)
   
   ⚠️ 发现问题:
   1. [中等] UserService.java:45 - 缺少空值检查
   2. [低] Login.tsx:23 - 未使用的导入
   
   💡 建议:
   1. 添加参数验证
   2. 清理未使用的代码
   
   ✅ 亮点:
   - 良好的错误处理
   - 完善的单元测试覆盖
   
   [查看详情] [自动修复]
```

### 7.4 场景四：部署发布

```
用户: @DevBot 部署 v1.2.0 到测试环境

执行流程:
1. OpenClaw 解析部署指令
2. 执行部署流程:
   - 拉取最新代码
   - 构建项目
   - 构建 Docker 镜像
   - 推送镜像仓库
   - 更新 K8s 部署
3. 返回结果:
   🚀 部署完成
   
   版本: v1.2.0
   环境: 测试环境
   状态: ✅ 运行中
   
   服务状态:
   - health-gateway: ✅ Running (2/2)
   - health-auth-service: ✅ Running (2/2)
   - health-user-service: ✅ Running (2/2)
   - health-data-service: ✅ Running (2/2)
   
   访问地址: https://test.health.example.com
   
   [查看日志] [监控面板] [回滚]
```

---

## 8. 部署指南

### 8.1 Docker Compose 部署

```yaml
# docker-compose.yml
version: '3.8'

services:
  openclaw:
    image: openclaw/openclaw:latest
    ports:
      - "8080:8080"
    environment:
      - ANTHROPIC_API_KEY=${ANTHROPIC_API_KEY}
      - DATABASE_URL=postgresql://postgres:5432/openclaw
    volumes:
      - ./config:/app/config
      - ./skills:/app/skills
      - ./data:/app/data
    depends_on:
      - postgres
      - redis
    
  trae-api:
    build: ./trae_api
    ports:
      - "3001:3001"
    volumes:
      - ./projects:/projects
    environment:
      - TRAE_PROJECT_PATH=/projects/health-manager-system
    
  feishu-bot:
    build: ./feishu_bot
    ports:
      - "8000:8000"
    environment:
      - FEISHU_APP_ID=${FEISHU_APP_ID}
      - FEISHU_APP_SECRET=${FEISHU_APP_SECRET}
      - OPENCLAW_ENDPOINT=http://openclaw:8080
    
  wechat-work-bot:
    build: ./wechat_work
    ports:
      - "8001:8001"
    environment:
      - WECHAT_WEBHOOK_URL=${WECHAT_WEBHOOK_URL}
      - OPENCLAW_ENDPOINT=http://openclaw:8080
    
  postgres:
    image: postgres:15
    environment:
      - POSTGRES_DB=openclaw
      - POSTGRES_USER=postgres
      - POSTGRES_PASSWORD=postgres
    volumes:
      - postgres_data:/var/lib/postgresql/data
    
  redis:
    image: redis:7
    volumes:
      - redis_data:/data

volumes:
  postgres_data:
  redis_data:
```

### 8.2 Kubernetes 部署

```yaml
# k8s/deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: openclaw-devops
  namespace: devops
spec:
  replicas: 2
  selector:
    matchLabels:
      app: openclaw-devops
  template:
    metadata:
      labels:
        app: openclaw-devops
    spec:
      containers:
        - name: openclaw
          image: openclaw/openclaw:latest
          ports:
            - containerPort: 8080
          envFrom:
            - secretRef:
                name: openclaw-secrets
          volumeMounts:
            - name: config
              mountPath: /app/config
            - name: skills
              mountPath: /app/skills
        
        - name: trae-api
          image: trae/api:latest
          ports:
            - containerPort: 3001
          volumeMounts:
            - name: projects
              mountPath: /projects
        
        - name: feishu-bot
          image: devops/feishu-bot:latest
          ports:
            - containerPort: 8000
          envFrom:
            - secretRef:
                name: feishu-secrets
      
      volumes:
        - name: config
          configMap:
            name: openclaw-config
        - name: skills
          configMap:
            name: openclaw-skills
        - name: projects
          persistentVolumeClaim:
            claimName: projects-pvc
```

---

## 9. 安全与权限

### 9.1 权限控制

```yaml
# security/permissions.yaml
roles:
  - name: "developer"
    permissions:
      - "code:read"
      - "code:write"
      - "build:execute"
      - "test:execute"
    allowed_commands:
      - "创建.*"
      - "修改.*"
      - "运行.*测试"
      - "构建"
      
  - name: "reviewer"
    permissions:
      - "code:read"
      - "review:execute"
    allowed_commands:
      - "审查.*"
      - "检查.*"
      
  - name: "deployer"
    permissions:
      - "deploy:test"
      - "deploy:staging"
    allowed_commands:
      - "部署.*测试"
      - "部署.*staging"
      
  - name: "admin"
    permissions:
      - "*"
    allowed_commands:
      - ".*"

users:
  - id: "ou_xxxx"
    name: "张三"
    role: "developer"
    platforms: ["feishu", "wechat_work"]
    
  - id: "ou_yyyy"
    name: "李四"
    role: "deployer"
    platforms: ["feishu"]
```

### 9.2 敏感操作审批

```python
# security/approval.py
"""
敏感操作审批流程
"""

SENSITIVE_OPERATIONS = [
    "deploy:production",
    "database:migration",
    "user:delete",
    "config:change"
]

async def check_approval_required(operation: str, user_id: str) -> bool:
    """检查是否需要审批"""
    if operation in SENSITIVE_OPERATIONS:
        # 检查用户是否有免审批权限
        user = await get_user(user_id)
        if user.role == "admin":
            return False
        return True
    return False

async def request_approval(operation: str, user_id: str, details: dict):
    """发起审批请求"""
    approval = {
        "id": str(uuid.uuid4()),
        "operation": operation,
        "requester": user_id,
        "details": details,
        "status": "pending",
        "created_at": datetime.utcnow()
    }
    
    # 通知审批人
    approvers = await get_approvers(operation)
    for approver in approvers:
        await send_notification(
            user_id=approver.id,
            message=f"""
            🔔 审批请求
            
            操作: {operation}
            申请人: {user_id}
            详情: {json.dumps(details, ensure_ascii=False)}
            
            [批准] [拒绝]
            """
        )
    
    return approval

async def handle_approval_response(approval_id: str, approver_id: str, approved: bool):
    """处理审批响应"""
    approval = await get_approval(approval_id)
    
    if approved:
        approval.status = "approved"
        # 执行操作
        await execute_sensitive_operation(approval.operation, approval.details)
        # 通知申请人
        await send_notification(
            user_id=approval.requester,
            message=f"✅ 您的审批请求已通过，操作已执行"
        )
    else:
        approval.status = "rejected"
        await send_notification(
            user_id=approval.requester,
            message=f"❌ 您的审批请求已被拒绝"
        )
```

---

## 10. 故障排查

### 10.1 常见问题

| 问题 | 可能原因 | 解决方案 |
|------|----------|----------|
| 飞书消息无响应 | Webhook 配置错误 | 检查回调地址和签名验证 |
| 微信机器人掉线 | 登录状态失效 | 重新扫码登录 |
| 任务执行超时 | 任务复杂度高 | 增加超时时间或分步执行 |
| 代码生成失败 | 模板不存在 | 检查模板配置 |
| 部署失败 | 环境配置问题 | 检查 K8s 配置和镜像 |

### 10.2 日志查看

```bash
# 查看服务日志
docker compose logs -f openclaw
docker compose logs -f feishu-bot
docker compose logs -f trae-api

# 查看任务执行日志
curl http://localhost:8080/api/tasks/{task_id}/logs

# 查看审计日志
curl http://localhost:8080/api/audit/logs?date=2026-02-23
```

### 10.3 监控告警

```yaml
# monitoring/alerts.yaml
groups:
  - name: devops-bot-alerts
    rules:
      - alert: BotOffline
        expr: up{job="devops-bot"} == 0
        for: 1m
        labels:
          severity: critical
        annotations:
          summary: "DevOps 机器人离线"
          
      - alert: TaskExecutionFailed
        expr: rate(task_execution_failed_total[5m]) > 0.1
        for: 2m
        labels:
          severity: warning
        annotations:
          summary: "任务执行失败率过高"
```

---

## 附录

### A. 指令速查表

| 指令 | 描述 | 示例 |
|------|------|------|
| 创建 API | 创建 REST API | `创建用户注册API` |
| 创建实体 | 创建数据实体 | `创建订单实体，包含订单号、金额、状态` |
| 运行测试 | 执行测试 | `运行所有单元测试` |
| 构建项目 | 编译打包 | `构建项目` |
| 部署服务 | 部署到环境 | `部署到测试环境` |
| 代码审查 | AI 审查代码 | `审查今天的代码提交` |
| 修复 Bug | 自动修复问题 | `修复登录页面的报错` |
| 生成文档 | 生成 API 文档 | `生成 API 文档` |
| 查看日志 | 查看服务日志 | `查看 auth-service 日志` |
| 查看状态 | 查看服务状态 | `查看所有服务状态` |

### B. 参考资源

- [飞书开放平台](https://open.feishu.cn/document/)
- [企业微信 API](https://developer.work.weixin.qq.com/document/)
- [OpenClaw 文档](https://docs.openclaw.ai)
- [Trae IDE 文档](https://docs.trae.dev)

---

**文档版本**: v1.0.0  
**最后更新**: 2026-02-23  
**维护团队**: DevOps Team

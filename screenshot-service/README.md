# 页面截图生成服务

一个基于 Node.js + Puppeteer 的高性能页面截图生成服务。

## 快速开始

### 1. 本地运行

```bash
# 安装依赖
npm install

# 启动服务
npm start

# 开发模式
npm run dev
```

服务将在 http://localhost:3001 启动

### 2. Docker 运行

```bash
# 构建镜像
docker build -t screenshot-service:1.0.0 .

# 运行容器
docker run -d \
  --name screenshot-service \
  -p 3001:3001 \
  -v $(pwd)/screenshots:/app/screenshots \
  -e BASE_URL=http://your-frontend-url \
  screenshot-service:1.0.0
```

### 3. Docker Compose

```yaml
version: '3.8'

services:
  screenshot-service:
    build: .
    container_name: screenshot-service
    ports:
      - "3001:3001"
    environment:
      - PORT=3001
      - BASE_URL=http://localhost:3000
      - MAX_CONCURRENT=5
      - TIMEOUT=30000
    volumes:
      - ./screenshots:/app/screenshots
    restart: unless-stopped
```

## API 文档

### 健康检查

```http
GET /health
```

**响应示例:**
```json
{
  "status": "ok",
  "activeScreenshots": 0,
  "queueLength": 0,
  "timestamp": "2026-03-01T10:30:00.000Z"
}
```

### 单页面截图

```http
POST /api/screenshot/capture
Content-Type: application/json

{
  "url": "/dashboard",
  "name": "dashboard",
  "fullPage": true,
  "format": "png",
  "quality": 90,
  "viewport": {
    "width": 1920,
    "height": 1080
  },
  "waitFor": "#app",
  "waitTime": 1000
}
```

**参数说明:**

| 参数 | 类型 | 必需 | 默认值 | 说明 |
|------|------|------|--------|------|
| url | string | ✅ | - | 页面 URL（相对路径或完整 URL） |
| name | string | ❌ | screenshot | 截图名称 |
| fullPage | boolean | ❌ | true | 是否全页面截图 |
| format | string | ❌ | png | 图片格式 (png/jpeg) |
| quality | number | ❌ | 90 | 图片质量 (1-100) |
| viewport | object | ❌ | 1920x1080 | 视口大小 |
| waitFor | string | ❌ | - | 等待的 CSS 选择器 |
| waitTime | number | ❌ | 1000 | 额外等待时间(ms) |
| cookies | array | ❌ | - | Cookie 列表 |
| headers | object | ❌ | - | 自定义请求头 |

**响应示例:**
```json
{
  "success": true,
  "filename": "dashboard_2026-03-01T10-30-00-000Z.png",
  "filepath": "/app/screenshots/dashboard_2026-03-01T10-30-00-000Z.png",
  "size": 245678,
  "timestamp": "2026-03-01T10:30:02.000Z"
}
```

### 批量截图

```http
POST /api/screenshot/batch
Content-Type: application/json

{
  "pages": [
    {
      "url": "/dashboard",
      "name": "dashboard"
    },
    {
      "url": "/patients",
      "name": "patient-list"
    },
    {
      "url": "/questionnaires",
      "name": "questionnaire-list"
    }
  ]
}
```

**响应示例:**
```json
{
  "success": true,
  "total": 3,
  "succeeded": 3,
  "failed": 0,
  "results": [
    {
      "success": true,
      "page": "dashboard",
      "filename": "dashboard_2026-03-01T10-30-00-000Z.png",
      "filepath": "/app/screenshots/dashboard_2026-03-01T10-30-00-000Z.png",
      "size": 245678
    }
  ],
  "timestamp": "2026-03-01T10:30:05.000Z"
}
```

### 获取截图列表

```http
GET /api/screenshot/list
```

### 下载截图

```http
GET /api/screenshot/download/:filename
```

### 删除截图

```http
DELETE /api/screenshot/:filename
```

## 使用示例

### cURL

```bash
# 单页面截图
curl -X POST http://localhost:3001/api/screenshot/capture \
  -H "Content-Type: application/json" \
  -d '{
    "url": "/dashboard",
    "name": "dashboard",
    "fullPage": true
  }'

# 批量截图
curl -X POST http://localhost:3001/api/screenshot/batch \
  -H "Content-Type: application/json" \
  -d '{
    "pages": [
      {"url": "/dashboard", "name": "dashboard"},
      {"url": "/patients", "name": "patients"}
    ]
  }'
```

### JavaScript

```javascript
// 单页面截图
async function captureScreenshot() {
  const response = await fetch('http://localhost:3001/api/screenshot/capture', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({
      url: '/dashboard',
      name: 'dashboard',
      fullPage: true,
      viewport: {
        width: 1920,
        height: 1080
      }
    })
  });
  
  const result = await response.json();
  console.log('截图完成:', result.filename);
}

// 批量截图
async function batchCapture() {
  const response = await fetch('http://localhost:3001/api/screenshot/batch', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({
      pages: [
        { url: '/dashboard', name: 'dashboard' },
        { url: '/patients', name: 'patients' },
        { url: '/questionnaires', name: 'questionnaires' }
      ]
    })
  });
  
  const result = await response.json();
  console.log(`成功: ${result.succeeded}, 失败: ${result.failed}`);
}
```

### Python

```python
import requests
import json

# 单页面截图
def capture_screenshot():
    response = requests.post(
        'http://localhost:3001/api/screenshot/capture',
        json={
            'url': '/dashboard',
            'name': 'dashboard',
            'fullPage': True,
            'viewport': {
                'width': 1920,
                'height': 1080
            }
        }
    )
    
    result = response.json()
    print(f"截图完成: {result['filename']}")
    return result

# 批量截图
def batch_capture():
    response = requests.post(
        'http://localhost:3001/api/screenshot/batch',
        json={
            'pages': [
                {'url': '/dashboard', 'name': 'dashboard'},
                {'url': '/patients', 'name': 'patients'}
            ]
        }
    )
    
    result = response.json()
    print(f"成功: {result['succeeded']}, 失败: {result['failed']}")
    return result
```

## 环境变量

| 变量名 | 默认值 | 说明 |
|--------|--------|------|
| PORT | 3001 | 服务端口 |
| SCREENSHOT_DIR | ./screenshots | 截图保存目录 |
| MAX_CONCURRENT | 5 | 最大并发截图数 |
| TIMEOUT | 30000 | 截图超时时间(ms) |
| BASE_URL | http://localhost:3000 | 前端基础 URL |

## 高级功能

### 1. 移动端视图截图

```json
{
  "url": "/dashboard",
  "name": "dashboard-mobile",
  "viewport": {
    "width": 375,
    "height": 667,
    "isMobile": true
  }
}
```

### 2. 需要认证的页面

```json
{
  "url": "/admin/dashboard",
  "cookies": [
    {
      "name": "token",
      "value": "your-jwt-token",
      "domain": "localhost"
    }
  ]
}
```

### 3. 等待特定元素

```json
{
  "url": "/dashboard",
  "waitFor": "#charts-loaded",
  "waitTime": 2000
}
```

## 性能优化

### 1. 并发控制
- 默认最多 5 个并发截图
- 超过限制会返回 429 状态码

### 2. 图片压缩
- PNG: 使用 compressionLevel 9
- JPEG: 可自定义质量 (1-100)

### 3. 缓存
- 考虑对相同 URL 的截图进行缓存
- 使用 Redis 存储缓存元数据

## 故障排查

### 截图空白
```bash
# 检查页面加载
curl -I http://your-frontend-url

# 增加等待时间
{
  "waitTime": 3000,
  "waitFor": "#app"
}
```

### 中文乱码
```bash
# Docker 中安装中文字体
RUN apk add font-noto-cjk
```

### 超时问题
```bash
# 增加超时时间
ENV TIMEOUT=60000
```

## 监控

查看日志:
```bash
# Docker 日志
docker logs screenshot-service

# 文件日志
tail -f screenshot.log
```

## License

MIT

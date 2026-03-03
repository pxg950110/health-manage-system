# 页面截图生成系统 - 快速启动指南

## 🎯 系统介绍

页面截图生成系统是一个独立的微服务，用于自动化生成健康管理系统的页面截图，支持：
- ✅ 全页面/区域截图
- ✅ 批量截图
- ✅ 移动端视图
- ✅ 需要认证的页面
- ✅ 自定义视口大小

## 🚀 5分钟快速启动

### 方式一：本地运行

```bash
# 1. 进入服务目录
cd E:\appData\health-manager-system\screenshot-service

# 2. 安装依赖
npm install

# 3. 启动服务
npm start

# 4. 验证服务
curl http://localhost:3001/health
```

### 方式二：Docker 运行

```bash
# 1. 构建镜像
cd E:\appData\health-manager-system\screenshot-service
docker build -t screenshot-service:1.0.0 .

# 2. 运行容器
docker run -d \
  --name screenshot-service \
  -p 3001:3001 \
  -v $(pwd)/screenshots:/app/screenshots \
  screenshot-service:1.0.0

# 3. 查看日志
docker logs -f screenshot-service
```

### 方式三：Docker Compose（推荐）

```bash
# 1. 启动服务
cd E:\appData\health-manager-system\screenshot-service
docker-compose up -d

# 2. 查看状态
docker-compose ps

# 3. 查看日志
docker-compose logs -f
```

## 📸 第一个截图

### 使用 cURL

```bash
# 截取仪表盘页面
curl -X POST http://localhost:3001/api/screenshot/capture \
  -H "Content-Type: application/json" \
  -d '{
    "url": "/dashboard",
    "name": "my-first-screenshot",
    "fullPage": true
  }'
```

### 使用浏览器

打开 Postman 或浏览器，访问：

```
POST http://localhost:3001/api/screenshot/capture

Body (JSON):
{
  "url": "/dashboard",
  "name": "dashboard",
  "fullPage": true,
  "viewport": {
    "width": 1920,
    "height": 1080
  }
}
```

### 使用 JavaScript

```javascript
async function takeScreenshot() {
  const response = await fetch('http://localhost:3001/api/screenshot/capture', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({
      url: '/dashboard',
      name: 'dashboard',
      fullPage: true
    })
  });
  
  const result = await response.json();
  console.log('截图完成:', result.filename);
}

takeScreenshot();
```

## 🎨 常用场景

### 1. 批量截取所有页面

```bash
curl -X POST http://localhost:3001/api/screenshot/batch \
  -H "Content-Type: application/json" \
  -d '{
    "pages": [
      {"url": "/dashboard", "name": "dashboard"},
      {"url": "/patients", "name": "patients"},
      {"url": "/questionnaires", "name": "questionnaires"}
    ]
  }'
```

### 2. 移动端视图

```bash
curl -X POST http://localhost:3001/api/screenshot/capture \
  -H "Content-Type: application/json" \
  -d '{
    "url": "/dashboard",
    "name": "dashboard-mobile",
    "viewport": {
      "width": 375,
      "height": 667,
      "isMobile": true
    }
  }'
```

### 3. 需要登录的页面

```bash
curl -X POST http://localhost:3001/api/screenshot/capture \
  -H "Content-Type: application/json" \
  -d '{
    "url": "/admin/dashboard",
    "name": "admin-dashboard",
    "cookies": [
      {
        "name": "token",
        "value": "your-jwt-token-here",
        "domain": "localhost"
      }
    ]
  }'
```

## 📂 查看和管理截图

### 查看所有截图

```bash
curl http://localhost:3001/api/screenshot/list
```

### 下载截图

```bash
# 浏览器访问
http://localhost:3001/api/screenshot/download/dashboard_2026-03-01T10-30-00-000Z.png

# 或使用 cURL
curl -O http://localhost:3001/api/screenshot/download/dashboard_2026-03-01T10-30-00-000Z.png
```

### 删除截图

```bash
curl -X DELETE http://localhost:3001/api/screenshot/dashboard_2026-03-01T10-30-00-000Z.png
```

## 🔧 配置调整

### 环境变量

创建 `.env` 文件：

```bash
PORT=3001
BASE_URL=http://localhost:3000
MAX_CONCURRENT=5
TIMEOUT=30000
SCREENSHOT_DIR=./screenshots
```

### 修改 Docker Compose

编辑 `docker-compose.yml`：

```yaml
environment:
  - PORT=3001
  - BASE_URL=http://your-frontend-url  # 修改为你的前端地址
  - MAX_CONCURRENT=10  # 增加并发数
  - TIMEOUT=60000      # 增加超时时间
```

## 🐛 故障排查

### 问题 1: 服务无法启动

```bash
# 检查端口是否被占用
netstat -ano | findstr :3001

# 检查依赖是否安装
npm list puppeteer
```

### 问题 2: 截图空白

```bash
# 检查前端服务是否运行
curl http://localhost:3000

# 增加等待时间
{
  "url": "/dashboard",
  "waitTime": 3000,
  "waitFor": "#app"
}
```

### 问题 3: 中文乱码（Docker）

已在 Dockerfile 中安装中文字体，如果仍然乱码：

```bash
# 进入容器
docker exec -it screenshot-service sh

# 检查字体
fc-list :lang=zh

# 安装额外字体（如果需要）
apk add font-wqy-zenhei
```

## 📊 性能监控

### 查看服务状态

```bash
curl http://localhost:3001/health
```

响应示例：
```json
{
  "status": "ok",
  "activeScreenshots": 2,
  "queueLength": 5,
  "timestamp": "2026-03-01T10:30:00.000Z"
}
```

### 日志查看

```bash
# Docker 日志
docker logs -f screenshot-service

# 文件日志
tail -f screenshot.log
```

## 🔗 集成到项目

### 在 Java 后端调用

```java
@Service
public class ScreenshotClient {
    
    private final RestTemplate restTemplate;
    
    public ScreenshotResult capturePage(String url) {
        String screenshotServiceUrl = "http://localhost:3001/api/screenshot/capture";
        
        Map<String, Object> request = new HashMap<>();
        request.put("url", url);
        request.put("fullPage", true);
        
        return restTemplate.postForObject(
            screenshotServiceUrl, 
            request, 
            ScreenshotResult.class
        );
    }
}
```

### 在前端调用

```typescript
// src/utils/screenshot.ts
export async function captureScreenshot(pageUrl: string) {
  const response = await fetch('http://localhost:3001/api/screenshot/capture', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({
      url: pageUrl,
      fullPage: true
    })
  });
  
  return response.json();
}

// 使用
const result = await captureScreenshot('/dashboard');
console.log('截图完成:', result.filename);
```

## 📚 更多资源

- 📖 [完整文档](./README.md)
- 📘 [设计文档](../docs/screenshot-system-guide.md)
- 💡 [使用示例](./examples.js)
- 🔧 [配置说明](./docker-compose.yml)

## 💬 常见问题

**Q: 截图保存到哪里？**  
A: 默认保存在 `./screenshots` 目录，可通过环境变量修改。

**Q: 如何截取 HTTPS 页面？**  
A: 直接使用完整 URL 即可，如 `"url": "https://example.com/page"`

**Q: 支持哪些图片格式？**  
A: 支持 PNG 和 JPEG，通过 `format` 参数指定。

**Q: 最大并发数是多少？**  
A: 默认 5 个，可通过 `MAX_CONCURRENT` 环境变量调整。

**Q: 如何清理旧截图？**  
A: 使用 DELETE API 或直接删除 `screenshots` 目录中的文件。

---

**祝使用愉快！** 🎉

如有问题，请查看日志或联系开发团队。

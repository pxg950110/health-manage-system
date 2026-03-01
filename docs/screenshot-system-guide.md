# 页面截图生成系统 - 设计文档

## 系统概述

页面截图生成系统是健康管理系统的辅助工具，用于自动化生成各功能页面的截图，用于文档、测试报告和演示。

## 功能特性

### 1. 自动化截图
- ✅ 支持全页面截图
- ✅ 支持指定区域截图
- ✅ 支持移动端视图截图
- ✅ 支持不同分辨率截图

### 2. 截图场景
- 📊 仪表盘页面
- 👤 用户管理页面
- 🏥 患者管理页面
- 📋 问卷管理页面
- 🤖 AI分析页面
- 📈 健康趋势页面
- ⚕️ 慢性病管理页面
- 📞 随访管理页面

### 3. 截图触发方式
- 手动触发
- 定时自动截图
- CI/CD 集成
- API 调用

## 技术架构

### 后端实现

#### 技术栈
- **Puppeteer**: Node.js 无头浏览器
- **Playwright**: 跨浏览器自动化
- **Sharp**: 图像处理
- **AWS S3/MinIO**: 截图存储

#### 核心组件

```java
// 截图服务接口
public interface ScreenshotService {
    /**
     * 生成页面截图
     * @param request 截图请求
     * @return 截图URL
     */
    ScreenshotResult capturePage(ScreenshotRequest request);
    
    /**
     * 批量截图
     * @param requests 截图请求列表
     * @return 截图结果列表
     */
    List<ScreenshotResult> batchCapture(List<ScreenshotRequest> requests);
}
```

### 前端集成

#### React 组件示例
```tsx
import { ScreenshotButton } from '@/components/Screenshot';

// 页面中添加截图按钮
<ScreenshotButton 
  pageName="dashboard"
  options={{
    fullPage: true,
    format: 'png',
    quality: 90
  }}
/>
```

## 使用指南

### 1. 环境准备

```bash
# 安装依赖
npm install puppeteer playwright sharp

# 或使用 Docker
docker run -d --name screenshot-service \
  -p 3001:3001 \
  -v /screenshots:/app/screenshots \
  screenshot-service:latest
```

### 2. 配置文件

```yaml
# screenshot-config.yml
screenshot:
  service:
    url: http://localhost:3001
    timeout: 30000
  
  storage:
    type: minio  # local | s3 | minio
    endpoint: http://localhost:9000
    bucket: screenshots
    accessKey: admin
    secretKey: admin123
  
  defaults:
    format: png
    quality: 90
    fullPage: true
    viewport:
      width: 1920
      height: 1080
  
  pages:
    - name: dashboard
      url: /dashboard
      description: 仪表盘页面
    - name: patient-list
      url: /patients
      description: 患者列表页面
```

### 3. API 使用

#### 单页面截图
```bash
curl -X POST http://localhost:8080/api/screenshot/capture \
  -H "Content-Type: application/json" \
  -d '{
    "pageUrl": "/dashboard",
    "options": {
      "fullPage": true,
      "format": "png",
      "viewport": {
        "width": 1920,
        "height": 1080
      }
    }
  }'
```

#### 批量截图
```bash
curl -X POST http://localhost:8080/api/screenshot/batch \
  -H "Content-Type: application/json" \
  -d '{
    "pages": [
      {"pageUrl": "/dashboard", "name": "dashboard"},
      {"pageUrl": "/patients", "name": "patient-list"},
      {"pageUrl": "/questionnaires", "name": "questionnaire-list"}
    ]
  }'
```

## 实现方案

### 方案一：后端服务（推荐）

#### 优点
- ✅ 统一管理
- ✅ 安全可控
- ✅ 支持认证
- ✅ 易于集成

#### 实现步骤

1. **创建 Screenshot Service**
```java
@Service
public class ScreenshotServiceImpl implements ScreenshotService {
    
    @Autowired
    private MinioClient minioClient;
    
    @Override
    public ScreenshotResult capturePage(ScreenshotRequest request) {
        // 1. 使用 Playwright/Puppeteer 截图
        // 2. 上传到 MinIO
        // 3. 返回 URL
    }
}
```

2. **创建 Controller**
```java
@RestController
@RequestMapping("/api/screenshot")
public class ScreenshotController {
    
    @PostMapping("/capture")
    public Result<ScreenshotResult> capture(@RequestBody ScreenshotRequest request) {
        return Result.success(screenshotService.capturePage(request));
    }
}
```

### 方案二：前端插件

#### 优点
- ✅ 实时预览
- ✅ 用户友好
- ✅ 无需后端支持

#### 实现
```javascript
// 使用 html2canvas
import html2canvas from 'html2canvas';

async function captureElement(elementId) {
  const element = document.getElementById(elementId);
  const canvas = await html2canvas(element);
  return canvas.toDataURL('image/png');
}
```

### 方案三：独立服务

#### 优点
- ✅ 服务解耦
- ✅ 独立扩展
- ✅ 跨项目复用

#### Docker 部署
```dockerfile
FROM node:18-alpine

WORKDIR /app
COPY package*.json ./
RUN npm ci --only=production

COPY . .

EXPOSE 3001
CMD ["node", "server.js"]
```

## 高级功能

### 1. 定时截图
```java
@Scheduled(cron = "0 0 2 * * ?")  // 每天凌晨2点
public void scheduledScreenshot() {
    List<ScreenshotRequest> pages = config.getPages();
    screenshotService.batchCapture(pages);
}
```

### 2. 对比截图
```java
public class ScreenshotDiffService {
    public DiffResult compareScreenshots(String baselineUrl, String currentUrl) {
        // 使用 resemble.js 对比图片
        // 返回差异百分比和标注图
    }
}
```

### 3. 截图标注
```java
public class ScreenshotAnnotationService {
    public byte[] addAnnotation(byte[] image, List<Annotation> annotations) {
        // 添加箭头、文本、高亮等标注
    }
}
```

## 最佳实践

### 1. 命名规范
```
{pageName}_{timestamp}_{viewport}.png

示例:
dashboard_20260301_1920x1080.png
patient-list_20260301_mobile.png
```

### 2. 存储策略
- 📁 按日期分目录: `/screenshots/2026/03/01/`
- 🗂️ 按页面分类: `/screenshots/dashboard/`
- 🔄 保留策略: 30天自动清理

### 3. 性能优化
- ⚡ 使用连接池
- 🎯 并发控制（最多5个并发）
- 💾 缓存机制
- 📦 图片压缩

## 监控与告警

### 1. 监控指标
```yaml
metrics:
  - screenshot.total_count
  - screenshot.success_rate
  - screenshot.avg_duration
  - screenshot.storage_size
```

### 2. 告警规则
```yaml
alerts:
  - name: 截图失败率过高
    condition: success_rate < 0.9
    severity: warning
  
  - name: 截图耗时过长
    condition: avg_duration > 10000
    severity: info
```

## 安全考虑

### 1. 访问控制
- ✅ JWT 认证
- ✅ 角色权限
- ✅ IP 白名单

### 2. 数据安全
- 🔒 敏感信息脱敏
- 🚫 禁止截取敏感页面
- 📝 操作日志记录

## 故障排查

### 常见问题

#### 1. 截图超时
```bash
# 检查网络
curl -I http://target-page-url

# 增加超时时间
screenshot.timeout=60000
```

#### 2. 截图空白
```bash
# 检查页面加载完成
# 添加等待时间
await page.waitForSelector('#app');
```

#### 3. 中文乱码
```bash
# 安装中文字体
apt-get install fonts-wqy-zenhei
```

## 示例代码

### 完整的截图服务
```javascript
const puppeteer = require('puppeteer');
const sharp = require('sharp');

class ScreenshotService {
  constructor(config) {
    this.config = config;
  }
  
  async capture(options) {
    const browser = await puppeteer.launch({
      headless: 'new',
      args: ['--no-sandbox', '--disable-setuid-sandbox']
    });
    
    try {
      const page = await browser.newPage();
      
      // 设置视口
      await page.setViewport({
        width: options.width || 1920,
        height: options.height || 1080
      });
      
      // 导航到页面
      await page.goto(options.url, {
        waitUntil: 'networkidle2',
        timeout: 30000
      });
      
      // 等待特定元素
      if (options.waitFor) {
        await page.waitForSelector(options.waitFor);
      }
      
      // 截图
      const screenshot = await page.screenshot({
        fullPage: options.fullPage || false,
        type: options.format || 'png'
      });
      
      // 优化图片
      if (options.optimize) {
        return await sharp(screenshot)
          .png({ quality: options.quality || 90 })
          .toBuffer();
      }
      
      return screenshot;
      
    } finally {
      await browser.close();
    }
  }
}

module.exports = ScreenshotService;
```

## 参考资源

- [Puppeteer 文档](https://pptr.dev/)
- [Playwright 文档](https://playwright.dev/)
- [Sharp 图像处理](https://sharp.pixelplumbing.com/)
- [html2canvas](https://html2canvas.hertzen.com/)

---

**文档版本**: v1.0  
**更新时间**: 2026-03-01  
**维护者**: 开发团队

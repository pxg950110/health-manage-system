const express = require('express');
const puppeteer = require('puppeteer');
const sharp = require('sharp');
const cors = require('cors');
const helmet = require('helmet');
const winston = require('winston');
const path = require('path');
const fs = require('fs').promises;

// 日志配置
const logger = winston.createLogger({
  level: 'info',
  format: winston.format.combine(
    winston.format.timestamp(),
    winston.format.json()
  ),
  transports: [
    new winston.transports.Console(),
    new winston.transports.File({ filename: 'screenshot.log' })
  ]
});

const app = express();

// 中间件
app.use(helmet());
app.use(cors());
app.use(express.json());

// 配置
const config = {
  port: process.env.PORT || 3001,
  screenshotDir: process.env.SCREENSHOT_DIR || './screenshots',
  maxConcurrent: parseInt(process.env.MAX_CONCURRENT) || 5,
  timeout: parseInt(process.env.TIMEOUT) || 30000,
  baseUrl: process.env.BASE_URL || 'http://localhost:3000'
};

// 确保截图目录存在
async function ensureScreenshotDir() {
  try {
    await fs.mkdir(config.screenshotDir, { recursive: true });
  } catch (error) {
    logger.error('创建截图目录失败:', error);
  }
}

ensureScreenshotDir();

// 截图队列
let activeScreenshots = 0;
const queue = [];

/**
 * 截图服务类
 */
class ScreenshotService {
  /**
   * 执行页面截图
   */
  async capture(options) {
    const {
      url,
      fullPage = true,
      format = 'png',
      quality = 90,
      viewport = { width: 1920, height: 1080 },
      waitFor,
      waitTime = 1000,
      cookies,
      headers
    } = options;

    const browser = await puppeteer.launch({
      headless: 'new',
      args: [
        '--no-sandbox',
        '--disable-setuid-sandbox',
        '--disable-dev-shm-usage',
        '--disable-gpu',
        '--font-render-hinting=none'
      ]
    });

    try {
      const page = await browser.newPage();

      // 设置视口
      await page.setViewport(viewport);

      // 设置请求头
      if (headers) {
        await page.setExtraHTTPHeaders(headers);
      }

      // 设置 Cookie
      if (cookies) {
        await page.setCookie(...cookies);
      }

      // 构建完整 URL
      const fullUrl = url.startsWith('http') ? url : `${config.baseUrl}${url}`;

      logger.info(`开始截图: ${fullUrl}`);

      // 导航到页面
      await page.goto(fullUrl, {
        waitUntil: 'networkidle2',
        timeout: config.timeout
      });

      // 等待特定元素
      if (waitFor) {
        await page.waitForSelector(waitFor, { timeout: 10000 });
      }

      // 额外等待时间
      await page.waitForTimeout(waitTime);

      // 执行截图
      const screenshot = await page.screenshot({
        fullPage,
        type: format
      });

      logger.info(`截图完成: ${fullUrl}`);

      // 优化图片
      if (format === 'png') {
        return await sharp(screenshot)
          .png({ quality, compressionLevel: 9 })
          .toBuffer();
      } else if (format === 'jpeg') {
        return await sharp(screenshot)
          .jpeg({ quality })
          .toBuffer();
      }

      return screenshot;

    } finally {
      await browser.close();
    }
  }

  /**
   * 保存截图到本地
   */
  async saveScreenshot(buffer, filename) {
    const filepath = path.join(config.screenshotDir, filename);
    await fs.writeFile(filepath, buffer);
    logger.info(`截图已保存: ${filepath}`);
    return filepath;
  }
}

const screenshotService = new ScreenshotService();

/**
 * API: 健康检查
 */
app.get('/health', (req, res) => {
  res.json({
    status: 'ok',
    activeScreenshots,
    queueLength: queue.length,
    timestamp: new Date().toISOString()
  });
});

/**
 * API: 单页面截图
 */
app.post('/api/screenshot/capture', async (req, res) => {
  try {
    const options = req.body;

    // 验证必需参数
    if (!options.url) {
      return res.status(400).json({
        error: '缺少必需参数: url'
      });
    }

    // 检查并发限制
    if (activeScreenshots >= config.maxConcurrent) {
      return res.status(429).json({
        error: '截图服务繁忙，请稍后重试',
        queueLength: queue.length
      });
    }

    activeScreenshots++;

    // 执行截图
    const buffer = await screenshotService.capture(options);

    // 生成文件名
    const timestamp = new Date().toISOString().replace(/[:.]/g, '-');
    const pageName = options.name || 'screenshot';
    const filename = `${pageName}_${timestamp}.${options.format || 'png'}`;

    // 保存截图
    const filepath = await screenshotService.saveScreenshot(buffer, filename);

    activeScreenshots--;

    res.json({
      success: true,
      filename,
      filepath,
      size: buffer.length,
      timestamp: new Date().toISOString()
    });

  } catch (error) {
    activeScreenshots--;
    logger.error('截图失败:', error);
    res.status(500).json({
      error: error.message,
      timestamp: new Date().toISOString()
    });
  }
});

/**
 * API: 批量截图
 */
app.post('/api/screenshot/batch', async (req, res) => {
  try {
    const { pages } = req.body;

    if (!pages || !Array.isArray(pages) || pages.length === 0) {
      return res.status(400).json({
        error: '缺少必需参数: pages (数组)'
      });
    }

    const results = [];

    for (const page of pages) {
      try {
        if (activeScreenshots >= config.maxConcurrent) {
          // 等待队列
          await new Promise(resolve => {
            const checkQueue = setInterval(() => {
              if (activeScreenshots < config.maxConcurrent) {
                clearInterval(checkQueue);
                resolve();
              }
            }, 1000);
          });
        }

        activeScreenshots++;
        const buffer = await screenshotService.capture(page);
        
        const timestamp = new Date().toISOString().replace(/[:.]/g, '-');
        const filename = `${page.name || 'screenshot'}_${timestamp}.${page.format || 'png'}`;
        const filepath = await screenshotService.saveScreenshot(buffer, filename);

        results.push({
          success: true,
          page: page.name || page.url,
          filename,
          filepath,
          size: buffer.length
        });

        activeScreenshots--;

      } catch (error) {
        activeScreenshots--;
        logger.error(`批量截图失败 (${page.name || page.url}):`, error);
        results.push({
          success: false,
          page: page.name || page.url,
          error: error.message
        });
      }
    }

    res.json({
      success: true,
      total: pages.length,
      succeeded: results.filter(r => r.success).length,
      failed: results.filter(r => !r.success).length,
      results,
      timestamp: new Date().toISOString()
    });

  } catch (error) {
    logger.error('批量截图失败:', error);
    res.status(500).json({
      error: error.message,
      timestamp: new Date().toISOString()
    });
  }
});

/**
 * API: 获取截图列表
 */
app.get('/api/screenshot/list', async (req, res) => {
  try {
    const files = await fs.readdir(config.screenshotDir);
    const screenshots = [];

    for (const file of files) {
      const filepath = path.join(config.screenshotDir, file);
      const stats = await fs.stat(filepath);
      
      screenshots.push({
        filename: file,
        size: stats.size,
        created: stats.birthtime,
        modified: stats.mtime
      });
    }

    res.json({
      success: true,
      total: screenshots.length,
      screenshots: screenshots.sort((a, b) => b.created - a.created)
    });

  } catch (error) {
    logger.error('获取截图列表失败:', error);
    res.status(500).json({
      error: error.message
    });
  }
});

/**
 * API: 下载截图
 */
app.get('/api/screenshot/download/:filename', async (req, res) => {
  try {
    const { filename } = req.params;
    const filepath = path.join(config.screenshotDir, filename);

    // 检查文件是否存在
    await fs.access(filepath);

    res.download(filepath);

  } catch (error) {
    res.status(404).json({
      error: '文件不存在'
    });
  }
});

/**
 * API: 删除截图
 */
app.delete('/api/screenshot/:filename', async (req, res) => {
  try {
    const { filename } = req.params;
    const filepath = path.join(config.screenshotDir, filename);

    await fs.unlink(filepath);

    res.json({
      success: true,
      message: '截图已删除'
    });

  } catch (error) {
    logger.error('删除截图失败:', error);
    res.status(500).json({
      error: error.message
    });
  }
});

// 错误处理中间件
app.use((err, req, res, next) => {
  logger.error('服务器错误:', err);
  res.status(500).json({
    error: '服务器内部错误',
    timestamp: new Date().toISOString()
  });
});

// 启动服务器
app.listen(config.port, () => {
  logger.info(`截图服务已启动: http://localhost:${config.port}`);
  logger.info(`配置: ${JSON.stringify(config, null, 2)}`);
});

// 优雅关闭
process.on('SIGTERM', () => {
  logger.info('收到 SIGTERM 信号，准备关闭服务器');
  process.exit(0);
});

process.on('SIGINT', () => {
  logger.info('收到 SIGINT 信号，准备关闭服务器');
  process.exit(0);
});

module.exports = app;

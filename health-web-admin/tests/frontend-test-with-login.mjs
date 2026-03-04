/**
 * 前端自动化测试脚本 (带登录)
 * 使用 Puppeteer 测试各个页面并收集问题
 */

import puppeteer from 'puppeteer';
import fs from 'fs';
import path from 'path';

const BASE_URL = 'http://localhost:3004';
const TEST_USER = { username: 'admin', password: 'admin123' };
const ISSUES = [];
const SCREENSHOT_DIR = './test-screenshots';

// 确保截图目录存在
if (!fs.existsSync(SCREENSHOT_DIR)) {
  fs.mkdirSync(SCREENSHOT_DIR, { recursive: true });
}

// 记录问题
function logIssue(page, severity, category, description, details = {}) {
  const issue = {
    timestamp: new Date().toISOString(),
    page: page,
    severity: severity,
    category: category,
    description: description,
    ...details
  };
  ISSUES.push(issue);
  const icon = { critical: '🔴', high: '🟠', medium: '🟡', low: '🟢' }[severity] || '⚪';
  console.log(`${icon} [${severity.toUpperCase()}] ${page}: ${description}`);
}

// 截图
async function takeScreenshot(page, name) {
  const filepath = path.join(SCREENSHOT_DIR, `${name}.png`);
  await page.screenshot({ path: filepath, fullPage: true });
  return filepath;
}

// 等待页面稳定
async function waitForPageStable(page, timeout = 5000) {
  try {
    await page.waitForNetworkIdle({ timeout });
  } catch (e) {}
}

// 设置控制台监控
function setupConsoleMonitoring(page) {
  const pageUrl = () => page.url();
  
  page.on('console', msg => {
    if (msg.type() === 'error') {
      const text = msg.text();
      // 忽略一些非关键错误
      if (!text.includes('favicon') && !text.includes('manifest')) {
        logIssue(pageUrl(), 'high', 'console', `Console error: ${text}`);
      }
    }
  });
  
  page.on('pageerror', error => {
    logIssue(pageUrl(), 'critical', 'javascript', `Page error: ${error.message}`);
  });
}

// 登录函数
async function login(page) {
  console.log('\n🔐 正在登录...');
  
  await page.goto(`${BASE_URL}/login`, { waitUntil: 'networkidle2' });
  await waitForPageStable(page);
  
  // 填写登录表单
  await page.waitForSelector('input[placeholder*="用户名"], input[placeholder*="username"], input[type="text"]', { timeout: 10000 });
  
  const usernameInput = await page.$('input[placeholder*="用户名"], input[placeholder*="username"], input[type="text"]');
  const passwordInput = await page.$('input[type="password"]');
  
  if (!usernameInput || !passwordInput) {
    logIssue('Login', 'critical', 'auth', '找不到登录表单输入框');
    return false;
  }
  
  await usernameInput.click({ clickCount: 3 });
  await usernameInput.type(TEST_USER.username);
  await passwordInput.click({ clickCount: 3 });
  await passwordInput.type(TEST_USER.password);
  
  // 点击登录按钮
  const loginBtn = await page.$('button[type="button"], button.el-button--primary');
  if (loginBtn) {
    await loginBtn.click();
  } else {
    await page.keyboard.press('Enter');
  }
  
  // 等待登录结果
  try {
    await page.waitForNavigation({ waitUntil: 'networkidle2', timeout: 15000 });
  } catch (e) {
    // 可能已经跳转
  }
  
  await waitForPageStable(page);
  
  // 检查是否登录成功
  const currentUrl = page.url();
  if (currentUrl.includes('/login')) {
    logIssue('Login', 'critical', 'auth', '登录失败，可能用户名或密码错误，或后端服务未启动');
    await takeScreenshot(page, 'login-failed');
    return false;
  }
  
  console.log('✅ 登录成功！');
  await takeScreenshot(page, 'after-login');
  return true;
}

// 测试页面
async function testPage(browser, url, pageName, isLoggedIn = false) {
  const page = await browser.newPage();
  setupConsoleMonitoring(page);
  
  try {
    console.log(`\n📄 测试: ${pageName}`);
    
    await page.setViewport({ width: 1920, height: 1080 });
    
    const response = await page.goto(url, { 
      waitUntil: 'networkidle2',
      timeout: 30000 
    });
    
    if (!response) {
      logIssue(pageName, 'critical', 'navigation', `无法访问页面`);
      return false;
    }
    
    if (!response.ok()) {
      logIssue(pageName, 'critical', 'network', `HTTP ${response.status()}: ${response.statusText()}`, { url });
    }
    
    await waitForPageStable(page);
    await takeScreenshot(page, pageName.replace(/[/\\]/g, '-'));
    
    // 检查是否被重定向到登录页
    if (isLoggedIn && page.url().includes('/login')) {
      logIssue(pageName, 'high', 'auth', '会话已过期，需要重新登录');
      return false;
    }
    
    // 检查页面标题
    const title = await page.title();
    console.log(`   标题: ${title}`);
    
    // 检查错误提示
    const errorElements = await page.$$('[class*="error"], [class*="Error"], .el-message--error');
    if (errorElements.length > 0) {
      const errorTexts = [];
      for (const el of errorElements) {
        const text = await el.evaluate(e => e.textContent);
        if (text && text.trim()) errorTexts.push(text.trim());
      }
      if (errorTexts.length > 0) {
        logIssue(pageName, 'high', 'ui', `发现错误提示: ${errorTexts.join('; ')}`);
      }
    }
    
    // 检查空白页面
    const bodyText = await page.evaluate(() => document.body.innerText);
    const hasContent = bodyText.trim().length > 100;
    if (!hasContent && !page.url().includes('/login')) {
      logIssue(pageName, 'medium', 'content', '页面内容过少，可能是空白页');
    }
    
    // 检查加载状态
    await page.waitForTimeout(2000);
    const loadingElements = await page.$$('[class*="loading"], [class*="Loading"], .el-loading-mask');
    if (loadingElements.length > 0) {
      logIssue(pageName, 'medium', 'performance', '页面持续显示加载状态');
    }
    
    // 检查 API 错误
    const apiErrors = await page.evaluate(() => {
      const errors = [];
      document.querySelectorAll('.el-message--error').forEach(el => {
        errors.push(el.textContent);
      });
      return errors;
    });
    apiErrors.forEach(err => {
      if (err && err.includes('404')) {
        logIssue(pageName, 'high', 'api', `API 请求失败: ${err}`);
      }
    });
    
    return true;
  } catch (error) {
    logIssue(pageName, 'critical', 'navigation', `访问失败: ${error.message}`, { url });
    return false;
  } finally {
    await page.close();
  }
}

// 主测试流程
async function runTests() {
  console.log('🚀 开始前端自动化测试 (带登录)');
  console.log(`📍 目标地址: ${BASE_URL}`);
  console.log(`👤 测试账号: ${TEST_USER.username}\n`);
  
  const browser = await puppeteer.launch({
    headless: 'new',
    args: ['--no-sandbox', '--disable-setuid-sandbox']
  });
  
  let loginSuccess = false;
  
  try {
    // 创建页面并登录
    const loginPage = await browser.newPage();
    setupConsoleMonitoring(loginPage);
    
    loginSuccess = await login(loginPage);
    await loginPage.close();
    
    if (!loginSuccess) {
      console.log('\n⚠️ 登录失败，仅测试公开页面');
    }
    
    // 公开页面
    const publicPages = [
      { url: `${BASE_URL}/login`, name: 'Login-登录页' },
      { url: `${BASE_URL}/register`, name: 'Register-注册页' },
    ];
    
    // 需要认证的页面
    const authPages = [
      { url: `${BASE_URL}/`, name: 'Dashboard-首页' },
      { url: `${BASE_URL}/patient`, name: 'Patient-患者管理' },
      { url: `${BASE_URL}/chronic`, name: 'Chronic-慢病管理' },
      { url: `${BASE_URL}/followup`, name: 'FollowUp-随访管理' },
      { url: `${BASE_URL}/questionnaire`, name: 'Questionnaire-问卷管理' },
      { url: `${BASE_URL}/gamification`, name: 'Gamification-激励系统' },
      { url: `${BASE_URL}/cdr`, name: 'CDR-数据中心' },
      { url: `${BASE_URL}/settings/terminology`, name: 'Settings-Terminology' },
      { url: `${BASE_URL}/settings/tag-management`, name: 'Settings-TagManagement' },
      { url: `${BASE_URL}/settings/department-management`, name: 'Settings-Department' },
      { url: `${BASE_URL}/settings/staff-management`, name: 'Settings-Staff' },
      { url: `${BASE_URL}/settings/diagnosis-dictionary`, name: 'Settings-Diagnosis' },
      { url: `${BASE_URL}/settings/operation-dictionary`, name: 'Settings-Operation' },
      { url: `${BASE_URL}/settings/empi-management`, name: 'Settings-EMPI' },
      { url: `${BASE_URL}/settings/statistics`, name: 'Settings-Statistics' },
      { url: `${BASE_URL}/settings/system-settings`, name: 'Settings-System' },
    ];
    
    console.log('\n📋 测试公开页面...');
    for (const p of publicPages) {
      await testPage(browser, p.url, p.name, false);
    }
    
    if (loginSuccess) {
      console.log('\n📋 测试认证页面 (已登录)...');
      
      // 创建一个保持登录状态的页面
      const context = browser.defaultBrowserContext();
      
      for (const p of authPages) {
        const page = await browser.newPage();
        
        // 复制登录后的 cookies
        const pages = await browser.pages();
        
        setupConsoleMonitoring(page);
        
        try {
          console.log(`\n📄 测试: ${p.name}`);
          
          await page.setViewport({ width: 1920, height: 1080 });
          
          const response = await page.goto(p.url, { 
            waitUntil: 'networkidle2',
            timeout: 30000 
          });
          
          await waitForPageStable(page);
          await takeScreenshot(page, p.name.replace(/[/\\]/g, '-'));
          
          // 检查是否被重定向到登录页
          if (page.url().includes('/login')) {
            logIssue(p.name, 'medium', 'auth', '需要重新登录');
          }
          
          // 检查错误
          const errorElements = await page.$$('[class*="error"], .el-message--error');
          if (errorElements.length > 0) {
            for (const el of errorElements) {
              const text = await el.evaluate(e => e.textContent);
              if (text && text.trim() && !text.includes('加载')) {
                logIssue(p.name, 'medium', 'ui', `错误提示: ${text.trim()}`);
              }
            }
          }
          
          // 检查 API 404
          const bodyText = await page.evaluate(() => document.body.innerText);
          if (bodyText.includes('404') || bodyText.includes('Not Found')) {
            logIssue(p.name, 'high', 'api', 'API 返回 404');
          }
          
        } catch (error) {
          logIssue(p.name, 'high', 'navigation', `访问失败: ${error.message}`);
        } finally {
          await page.close();
        }
      }
    } else {
      console.log('\n📋 测试认证页面 (未登录状态)...');
      for (const p of authPages) {
        await testPage(browser, p.url, p.name, false);
      }
    }
    
    console.log('\n✅ 测试完成!');
    
  } finally {
    await browser.close();
  }
  
  return ISSUES;
}

// 生成报告
function generateReport(issues) {
  const reportDate = new Date().toLocaleString('zh-CN');
  
  const bySeverity = {
    critical: issues.filter(i => i.severity === 'critical'),
    high: issues.filter(i => i.severity === 'high'),
    medium: issues.filter(i => i.severity === 'medium'),
    low: issues.filter(i => i.severity === 'low')
  };
  
  let markdown = `# 前端测试报告

**测试时间:** ${reportDate}  
**测试地址:** ${BASE_URL}  
**测试账号:** ${TEST_USER.username}  
**发现问题:** ${issues.length} 个

---

## 📊 问题统计

| 严重程度 | 数量 |
|---------|------|
| 🔴 Critical | ${bySeverity.critical.length} |
| 🟠 High | ${bySeverity.high.length} |
| 🟡 Medium | ${bySeverity.medium.length} |
| 🟢 Low | ${bySeverity.low.length} |

---

## 🔴 Critical 问题 (${bySeverity.critical.length})

`;
  
  if (bySeverity.critical.length === 0) {
    markdown += `*无严重问题* ✅\n\n`;
  } else {
    bySeverity.critical.forEach((issue, i) => {
      markdown += `### ${i + 1}. ${issue.description}
- **页面:** ${issue.page}
- **类别:** ${issue.category}
- **时间:** ${issue.timestamp}

`;
    });
  }
  
  markdown += `---

## 🟠 High 问题 (${bySeverity.high.length})

`;
  
  if (bySeverity.high.length === 0) {
    markdown += `*无高优先级问题* ✅\n\n`;
  } else {
    bySeverity.high.forEach((issue, i) => {
      markdown += `### ${i + 1}. ${issue.description}
- **页面:** ${issue.page}
- **类别:** ${issue.category}

`;
    });
  }
  
  markdown += `---

## 🟡 Medium 问题 (${bySeverity.medium.length})

`;
  
  if (bySeverity.medium.length === 0) {
    markdown += `*无中等问题* ✅\n\n`;
  } else {
    bySeverity.medium.forEach((issue, i) => {
      markdown += `${i + 1}. **${issue.page}**: ${issue.description}\n`;
    });
  }
  
  markdown += `

---

## 📝 待解决问题清单

`;
  
  issues.forEach((issue, i) => {
    markdown += `- [ ] [${issue.severity.toUpperCase()}] ${issue.page}: ${issue.description}\n`;
  });
  
  markdown += `

---

*报告由自动化测试脚本生成*
`;
  
  return markdown;
}

// 运行测试
runTests()
  .then(issues => {
    console.log(`\n📝 发现 ${issues.length} 个问题`);
    
    const report = generateReport(issues);
    fs.writeFileSync('../tasks/frontend-test-report.md', report, 'utf-8');
    console.log(`📄 报告: tasks/frontend-test-report.md`);
    
    fs.writeFileSync('../tasks/frontend-test-issues.json', JSON.stringify(issues, null, 2), 'utf-8');
    console.log(`📊 JSON: tasks/frontend-test-issues.json`);
  })
  .catch(err => {
    console.error('❌ 测试失败:', err);
    process.exit(1);
  });

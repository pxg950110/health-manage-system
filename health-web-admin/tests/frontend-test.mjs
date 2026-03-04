/**
 * 前端自动化测试脚本
 * 使用 Puppeteer 测试各个页面并收集问题
 */

import puppeteer from 'puppeteer';
import fs from 'fs';
import path from 'path';

const BASE_URL = 'http://localhost:3004';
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
    severity: severity, // critical, high, medium, low
    category: category, // ui, functional, performance, accessibility
    description: description,
    ...details
  };
  ISSUES.push(issue);
  console.log(`[${severity.toUpperCase()}] ${page}: ${description}`);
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
  } catch (e) {
    // 网络可能还在活动，继续
  }
}

// 检查控制台错误
function setupConsoleMonitoring(page) {
  page.on('console', msg => {
    if (msg.type() === 'error') {
      logIssue(page.url(), 'high', 'console', `Console error: ${msg.text()}`);
    }
  });
  
  page.on('pageerror', error => {
    logIssue(page.url(), 'critical', 'javascript', `Page error: ${error.message}`);
  });
}

// 测试页面
async function testPage(browser, url, pageName, requiresAuth = false) {
  const page = await browser.newPage();
  setupConsoleMonitoring(page);
  
  try {
    console.log(`\n📄 Testing: ${pageName} (${url})`);
    
    // 设置视口
    await page.setViewport({ width: 1920, height: 1080 });
    
    // 访问页面
    const response = await page.goto(url, { 
      waitUntil: 'networkidle2',
      timeout: 30000 
    });
    
    // 检查响应状态
    if (!response.ok()) {
      logIssue(pageName, 'critical', 'network', `HTTP ${response.status()}: ${response.statusText()}`, { url });
    }
    
    await waitForPageStable(page);
    
    // 截图
    await takeScreenshot(page, pageName.replace(/[/\\]/g, '-'));
    
    // 检查是否有登录重定向
    if (requiresAuth && page.url().includes('/login')) {
      logIssue(pageName, 'medium', 'auth', '需要登录才能访问此页面');
    }
    
    // 检查页面标题
    const title = await page.title();
    console.log(`  Title: ${title}`);
    
    // 检查是否有明显错误元素
    const errorElements = await page.$$('[class*="error"], [class*="Error"], .el-message--error');
    if (errorElements.length > 0) {
      const errorTexts = await Promise.all(errorElements.map(el => el.textContent()));
      logIssue(pageName, 'high', 'ui', `发现错误提示元素: ${errorTexts.join(', ')}`);
    }
    
    // 检查空白页面
    const bodyText = await page.evaluate(() => document.body.innerText);
    if (bodyText.trim().length < 50 && !page.url().includes('/login')) {
      logIssue(pageName, 'medium', 'content', '页面内容过少，可能是空白页');
    }
    
    // 检查404
    if (bodyText.includes('404') || bodyText.includes('Not Found')) {
      logIssue(pageName, 'high', 'navigation', '可能显示404错误');
    }
    
    // 检查加载状态卡住
    const loadingElements = await page.$$('[class*="loading"], [class*="Loading"]');
    if (loadingElements.length > 0) {
      await page.waitForTimeout(3000);
      const stillLoading = await page.$$('[class*="loading"], [class*="Loading"]');
      if (stillLoading.length > 0) {
        logIssue(pageName, 'medium', 'performance', '页面持续显示加载状态');
      }
    }
    
    // 检查可访问性基础
    const headings = await page.$$('h1, h2, h3');
    if (headings.length === 0 && !page.url().includes('/login')) {
      logIssue(pageName, 'low', 'accessibility', '页面缺少标题元素(h1-h3)');
    }
    
    // 检查表单标签
    const inputs = await page.$$('input:not([type="hidden"])');
    for (const input of inputs) {
      const hasLabel = await page.evaluate((el) => {
        const id = el.id;
        if (id && document.querySelector(`label[for="${id}"]`)) return true;
        if (el.closest('label') || el.getAttribute('aria-label') || el.getAttribute('placeholder')) return true;
        return false;
      }, input);
      if (!hasLabel) {
        logIssue(pageName, 'low', 'accessibility', '表单输入缺少关联标签');
        break;
      }
    }
    
    return true;
  } catch (error) {
    logIssue(pageName, 'critical', 'navigation', `无法访问页面: ${error.message}`, { url });
    return false;
  } finally {
    await page.close();
  }
}

// 主测试流程
async function runTests() {
  console.log('🚀 开始前端自动化测试...\n');
  console.log(`📍 目标地址: ${BASE_URL}\n`);
  
  const browser = await puppeteer.launch({
    headless: 'new',
    args: ['--no-sandbox', '--disable-setuid-sandbox']
  });
  
  try {
    // 公开页面测试
    const publicPages = [
      { url: `${BASE_URL}/`, name: '首页/Dashboard', requiresAuth: true },
      { url: `${BASE_URL}/login`, name: 'Login-登录页', requiresAuth: false },
      { url: `${BASE_URL}/register`, name: 'Register-注册页', requiresAuth: false },
    ];
    
    // 需要认证的页面
    const authPages = [
      { url: `${BASE_URL}/patient`, name: 'Patient-患者管理' },
      { url: `${BASE_URL}/chronic`, name: 'Chronic-慢病管理' },
      { url: `${BASE_URL}/followup`, name: 'FollowUp-随访管理' },
      { url: `${BASE_URL}/questionnaire`, name: 'Questionnaire-问卷管理' },
      { url: `${BASE_URL}/gamification`, name: 'Gamification-激励系统' },
      { url: `${BASE_URL}/cdr`, name: 'CDR-数据中心' },
      { url: `${BASE_URL}/settings/terminology`, name: 'Settings-Terminology术语管理' },
      { url: `${BASE_URL}/settings/tag-management`, name: 'Settings-Tag标签管理' },
      { url: `${BASE_URL}/settings/department-management`, name: 'Settings-Department部门管理' },
      { url: `${BASE_URL}/settings/staff-management`, name: 'Settings-Staff员工管理' },
      { url: `${BASE_URL}/settings/diagnosis-dictionary`, name: 'Settings-Diagnosis诊断字典' },
      { url: `${BASE_URL}/settings/operation-dictionary`, name: 'Settings-Operation手术字典' },
      { url: `${BASE_URL}/settings/empi-management`, name: 'Settings-EMPI管理' },
      { url: `${BASE_URL}/settings/statistics`, name: 'Settings-Statistics统计' },
      { url: `${BASE_URL}/settings/system-settings`, name: 'Settings-System系统设置' },
    ];
    
    // 测试公开页面
    console.log('📋 测试公开页面...');
    for (const pageInfo of publicPages) {
      await testPage(browser, pageInfo.url, pageInfo.name, pageInfo.requiresAuth);
    }
    
    // 测试需要认证的页面（未登录状态）
    console.log('\n📋 测试需要认证的页面（未登录状态）...');
    for (const pageInfo of authPages) {
      await testPage(browser, pageInfo.url, pageInfo.name, true);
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
  
  // 按严重程度分类
  const bySeverity = {
    critical: issues.filter(i => i.severity === 'critical'),
    high: issues.filter(i => i.severity === 'high'),
    medium: issues.filter(i => i.severity === 'medium'),
    low: issues.filter(i => i.severity === 'low')
  };
  
  // 按类别分类
  const byCategory = {};
  issues.forEach(issue => {
    if (!byCategory[issue.category]) byCategory[issue.category] = [];
    byCategory[issue.category].push(issue);
  });
  
  let markdown = `# 前端测试报告

**测试时间:** ${reportDate}  
**测试地址:** ${BASE_URL}  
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
    markdown += `*无严重问题*\n\n`;
  } else {
    bySeverity.critical.forEach((issue, i) => {
      markdown += `### ${i + 1}. ${issue.description}
- **页面:** ${issue.page}
- **类别:** ${issue.category}
- **时间:** ${issue.timestamp}
${issue.url ? `- **URL:** ${issue.url}` : ''}

`;
    });
  }
  
  markdown += `---

## 🟠 High 问题 (${bySeverity.high.length})

`;
  
  if (bySeverity.high.length === 0) {
    markdown += `*无高优先级问题*\n\n`;
  } else {
    bySeverity.high.forEach((issue, i) => {
      markdown += `### ${i + 1}. ${issue.description}
- **页面:** ${issue.page}
- **类别:** ${issue.category}
- **时间:** ${issue.timestamp}

`;
    });
  }
  
  markdown += `---

## 🟡 Medium 问题 (${bySeverity.medium.length})

`;
  
  if (bySeverity.medium.length === 0) {
    markdown += `*无中等问题*\n\n`;
  } else {
    bySeverity.medium.forEach((issue, i) => {
      markdown += `${i + 1}. **${issue.page}**: ${issue.description}
`;
    });
  }
  
  markdown += `---

## 🟢 Low 问题 (${bySeverity.low.length})

`;
  
  if (bySeverity.low.length === 0) {
    markdown += `*无低优先级问题*\n\n`;
  } else {
    bySeverity.low.forEach((issue, i) => {
      markdown += `${i + 1}. **${issue.page}**: ${issue.description}
`;
    });
  }
  
  markdown += `---

## 📂 按类别分类

`;
  
  Object.entries(byCategory).forEach(([category, categoryIssues]) => {
    markdown += `### ${category} (${categoryIssues.length} 个)
`;
    categoryIssues.forEach(issue => {
      markdown += `- [${issue.severity.toUpperCase()}] ${issue.page}: ${issue.description}
`;
    });
    markdown += `\n`;
  });
  
  markdown += `---

## 📝 待解决问题清单

`;
  
  issues.forEach((issue, i) => {
    markdown += `- [ ] [${issue.severity.toUpperCase()}] ${issue.page}: ${issue.description}
`;
  });
  
  markdown += `

---

## 📸 截图

截图保存在 \`${SCREENSHOT_DIR}\` 目录中。

---

*报告由自动化测试脚本生成*
`;
  
  return markdown;
}

// 运行测试
runTests()
  .then(issues => {
    console.log(`\n📝 发现 ${issues.length} 个问题`);
    
    // 生成报告
    const report = generateReport(issues);
    const reportPath = '../tasks/frontend-test-report.md';
    fs.writeFileSync(reportPath, report, 'utf-8');
    console.log(`\n📄 报告已保存到: ${reportPath}`);
    
    // 保存 JSON 格式
    const jsonPath = '../tasks/frontend-test-issues.json';
    fs.writeFileSync(jsonPath, JSON.stringify(issues, null, 2), 'utf-8');
    console.log(`📊 JSON 数据已保存到: ${jsonPath}`);
  })
  .catch(err => {
    console.error('测试失败:', err);
    process.exit(1);
  });

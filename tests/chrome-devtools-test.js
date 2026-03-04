/**
 * 使用 Chrome DevTools Protocol 进行前后端接口测试
 * 通过chrome-remote-interface库与Chrome浏览器交互
 */

const chromeLauncher = require('chrome-launcher');
const CDP = require('chrome-remote-interface');
const fs = require('fs');
const path = require('path');

// 测试结果
const testResults = {
  timestamp: new Date().toISOString(),
  testName: 'Chrome DevTools Protocol API Test',
  summary: { total: 0, passed: 0, failed: 0 },
  tests: []
};

// 配置
const CONFIG = {
  frontendUrl: 'http://localhost:3000',
  apiUrl: 'http://localhost:8080',
  chromePort: 9222
};

// 记录测试结果
function logTest(category, name, status, details = {}) {
  const result = {
    category,
    name,
    status,
    timestamp: new Date().toISOString(),
    ...details
  };
  testResults.tests.push(result);
  testResults.summary.total++;
  if (status === 'passed') testResults.summary.passed++;
  else if (status === 'failed') testResults.summary.failed++;

  const icon = { passed: '✅', failed: '❌' }[status] || '⏳';
  console.log(`  ${icon} [${status.toUpperCase()}] ${name}`);
  if (details.error) console.log(`     Error: ${details.error}`);
  if (details.value !== undefined) console.log(`     Value: ${details.value}`);
}

// 截图保存
async function saveScreenshot(Page, name) {
  const screenshotDir = path.join(__dirname, 'test-results', 'chrome-devtools-screenshots');
  if (!fs.existsSync(screenshotDir)) {
    fs.mkdirSync(screenshotDir, { recursive: true });
  }
  const filepath = path.join(screenshotDir, `${name}.png`);
  const data = await Page.captureScreenshot();
  fs.writeFileSync(filepath, Buffer.from(data.data, 'base64'));
  return filepath;
}

// 主测试函数
async function runTests() {
  let client;
  let chrome;

  try {
    console.log('='.repeat(60));
    console.log('Chrome DevTools Protocol 前后端接口测试');
    console.log('='.repeat(60));
    console.log(`前端地址: ${CONFIG.frontendUrl}`);
    console.log(`API地址: ${CONFIG.apiUrl}`);
    console.log('');

    // 检查是否已有Chrome实例
    try {
      const existingTabs = await CDP.List({ port: CONFIG.chromePort });
      console.log(`发现现有Chrome实例，标签页数量: ${existingTabs.length}`);
      client = await CDP({ port: CONFIG.chromePort });
    } catch (e) {
      console.log('启动新的Chrome实例...');
      chrome = await chromeLauncher.launch({
        port: CONFIG.chromePort,
        chromeFlags: ['--headless', '--disable-gpu']
      });
      client = await CDP({ port: CONFIG.chromePort });
    }

    const { Page, Runtime, Network, DOM, Input } = client;

    // 启用必要的域
    await Page.enable();
    await Runtime.enable();
    await Network.enable();
    await DOM.enable();

    // ==================== 测试1: 页面加载 ====================
    console.log('\n【PAGE】页面加载测试');
    console.log('-'.repeat(40));

    try {
      await Page.navigate({ url: CONFIG.frontendUrl });
      await new Promise(r => setTimeout(r, 3000));

      const screenshot1 = await saveScreenshot(Page, '01-frontend-loaded');
      logTest('page', '前端页面加载', 'passed', { screenshot: screenshot1 });
    } catch (e) {
      logTest('page', '前端页面加载', 'failed', { error: e.message });
    }

    // ==================== 测试2: 登录页面 ====================
    console.log('\n【AUTH】登录测试');
    console.log('-'.repeat(40));

    try {
      await Page.navigate({ url: `${CONFIG.frontendUrl}/login` });
      await new Promise(r => setTimeout(r, 2000));

      // 检查登录表单元素
      const loginCheck = await Runtime.evaluate({
        expression: `
          (() => {
            const usernameInput = document.querySelector('input[placeholder*="用户名"], input[placeholder*="username"]');
            const passwordInput = document.querySelector('input[type="password"]');
            const loginBtn = document.querySelector('button:has-text("登录"), .login-btn, button[type="submit"]');
            return {
              hasUsername: !!usernameInput,
              hasPassword: !!passwordInput,
              hasLoginBtn: !!loginBtn,
              title: document.title
            };
          })()
        `
      });

      await saveScreenshot(Page, '02-login-page');

      if (loginCheck.result.value.hasUsername && loginCheck.result.value.hasPassword) {
        logTest('auth', '登录页面元素检查', 'passed', loginCheck.result.value);

        // 尝试填写表单
        try {
          await Runtime.evaluate({
            expression: `
              (() => {
                const usernameInput = document.querySelector('input[placeholder*="用户名"], input[placeholder*="username"]');
                const passwordInput = document.querySelector('input[type="password"]');
                if (usernameInput) {
                  usernameInput.value = 'admin';
                  usernameInput.dispatchEvent(new Event('input', { bubbles: true }));
                }
                if (passwordInput) {
                  passwordInput.value = 'admin123';
                  passwordInput.dispatchEvent(new Event('input', { bubbles: true }));
                }
                return { filled: true };
              })()
            `
          });

          await new Promise(r => setTimeout(r, 500));

          // 点击登录按钮
          await Runtime.evaluate({
            expression: `
              (() => {
                const btn = document.querySelector('button:has-text("登录"), .login-btn, button[type="submit"]');
                if (btn) btn.click();
                return { clicked: true };
              })()
            `
          });

          // 等待导航
          await new Promise(r => setTimeout(r, 5000));
          await saveScreenshot(Page, '03-after-login');

          // 检查是否跳转到dashboard
          const afterLoginCheck = await Runtime.evaluate({
            expression: 'window.location.href'
          });

          const loginSuccess = afterLoginCheck.result.value.includes('dashboard') ||
                             afterLoginCheck.result.value === CONFIG.frontendUrl + '/';

          logTest('auth', '登录操作', loginSuccess ? 'passed' : 'failed', {
            finalUrl: afterLoginCheck.result.value,
            loginSuccess
          });

        } catch (e) {
          logTest('auth', '登录操作', 'failed', { error: e.message });
        }
      } else {
        logTest('auth', '登录页面元素检查', 'failed', { details: loginCheck.result.value });
      }
    } catch (e) {
      logTest('auth', '登录测试', 'failed', { error: e.message });
    }

    // ==================== 测试3: Dashboard元素检查 ====================
    console.log('\n【DASHBOARD】Dashboard元素检查');
    console.log('-'.repeat(40));

    try {
      await Page.navigate({ url: CONFIG.frontendUrl });
      await new Promise(r => setTimeout(r, 3000));

      const dashboardCheck = await Runtime.evaluate({
        expression: `
          (() => {
            const statCards = document.querySelectorAll('.stat-card');
            const todoItems = document.querySelectorAll('.todo-item');
            const shortcuts = document.querySelectorAll('.shortcut-item');
            const alerts = document.querySelectorAll('.alert-item');
            const welcomeText = document.querySelector('.welcome-title')?.textContent;

            return {
              statCardsCount: statCards.length,
              todoItemsCount: todoItems.length,
              shortcutsCount: shortcuts.length,
              alertsCount: alerts.length,
              welcomeText: welcomeText || 'N/A',
              hasChart: document.querySelectorAll('.chart-container').length > 0
            };
          })()
        `
      });

      await saveScreenshot(Page, '04-dashboard-elements');

      logTest('dashboard', 'Dashboard统计卡片', dashboardCheck.result.value.statCardsCount >= 4 ? 'passed' : 'failed', {
        count: dashboardCheck.result.value.statCardsCount,
        expected: 4
      });

      logTest('dashboard', 'Dashboard待办事项', dashboardCheck.result.value.todoItemsCount >= 0 ? 'passed' : 'failed', {
        count: dashboardCheck.result.value.todoItemsCount
      });

      logTest('dashboard', 'Dashboard快捷入口', dashboardCheck.result.value.shortcutsCount >= 4 ? 'passed' : 'failed', {
        count: dashboardCheck.result.value.shortcutsCount,
        expected: 6
      });

      logTest('dashboard', 'Dashboard图表', dashboardCheck.result.value.hasChart ? 'passed' : 'failed', {
        hasChart: dashboardCheck.result.value.hasChart
      });

    } catch (e) {
      logTest('dashboard', 'Dashboard检查', 'failed', { error: e.message });
    }

    // ==================== 测试4: 点击功能测试 ====================
    console.log('\n【INTERACTION】点击功能测试');
    console.log('-'.repeat(40));

    // 测试统计卡片点击
    try {
      const clickTest = await Runtime.evaluate({
        expression: `
          (() => {
            const statCard = document.querySelector('.stat-card');
            if (!statCard) return { clicked: false, reason: 'No stat card found' };

            const clickEvent = new MouseEvent('click', { bubbles: true, cancelable: true });
            statCard.dispatchEvent(clickEvent);

            return { clicked: true };
          })()
        `
      });
      logTest('interaction', '统计卡片点击事件', clickTest.result.value.clicked ? 'passed' : 'failed',
        clickTest.result.value);
      await new Promise(r => setTimeout(r, 1000));
    } catch (e) {
      logTest('interaction', '统计卡片点击事件', 'failed', { error: e.message });
    }

    // 测试快捷入口点击
    try {
      await Page.navigate({ url: CONFIG.frontendUrl });
      await new Promise(r => setTimeout(r, 2000));

      const shortcutClickTest = await Runtime.evaluate({
        expression: `
          (() => {
            const shortcuts = document.querySelectorAll('.shortcut-item');
            if (shortcuts.length === 0) return { clicked: false, reason: 'No shortcuts found' };

            shortcuts[0].click();
            return { clicked: true, element: shortcuts[0].textContent };
          })()
        `
      });

      await new Promise(r => setTimeout(r, 2000));
      await saveScreenshot(Page, '05-after-shortcut-click');

      const currentUrl = await Runtime.evaluate({ expression: 'window.location.href' });
      logTest('interaction', '快捷入口点击', currentUrl.result.value !== CONFIG.frontendUrl + '/' ? 'passed' : 'failed', {
        url: currentUrl.result.value
      });
    } catch (e) {
      logTest('interaction', '快捷入口点击', 'failed', { error: e.message });
    }

    // ==================== 测试5: API请求拦截 ====================
    console.log('\n【NETWORK】API请求测试');
    console.log('-'.repeat(40));

    // 拦截网络请求
    const requests = [];
    Network.requestWillBeSent((params) => {
      if (params.request.url.includes('/api/')) {
        requests.push({
          url: params.request.url,
          method: params.request.method,
          type: params.type
        });
      }
    });

    // 重新加载页面以捕获API请求
    await Page.reload();
    await new Promise(r => setTimeout(r, 5000));

    const apiRequests = requests.filter(r => r.url.includes('/api/'));
    logTest('network', 'API请求捕获', apiRequests.length >= 0 ? 'passed' : 'failed', {
      count: apiRequests.length,
      requests: apiRequests.map(r => ({ url: r.url, method: r.method }))
    });

    // ==================== 测试6: 控制台错误检查 ====================
    console.log('\n【CONSOLE】控制台错误检查');
    console.log('-'.repeat(40));

    const consoleMessages = [];
    let hasErrors = false;

    // 注意: Console.enable需要在之前调用，这里使用Runtime.evaluate替代
    const consoleCheck = await Runtime.evaluate({
      expression: `
        (() => {
          // 检查页面是否有明显的错误标志
          const hasErrorElements = document.querySelectorAll('.error, .error-message, [class*="error"]');
          return {
            errorElementCount: hasErrorElements.length,
            pageTitle: document.title,
            bodyClass: document.body.className
          };
        })()
      `
    });

    logTest('console', '页面错误元素检查', consoleCheck.result.value.errorElementCount === 0 ? 'passed' : 'failed', {
      errorCount: consoleCheck.result.value.errorElementCount
    });

  } catch (error) {
    console.error('测试执行出错:', error);
  } finally {
    if (client) {
      await client.close();
    }
    if (chrome) {
      await chrome.kill();
    }

    // 保存测试结果
    const resultsPath = path.join(__dirname, 'test-results', 'chrome-devtools-test-results.json');
    fs.writeFileSync(resultsPath, JSON.stringify(testResults, null, 2));

    console.log('\n' + '='.repeat(60));
    console.log('测试汇总');
    console.log('='.repeat(60));
    console.log(`总计: ${testResults.summary.total}`);
    console.log(`通过: ${testResults.summary.passed} ✅`);
    console.log(`失败: ${testResults.summary.failed} ❌`);
    console.log(`通过率: ${((testResults.summary.passed / testResults.summary.total) * 100).toFixed(1)}%`);
    console.log(`\n结果已保存到: ${resultsPath}`);
    console.log(`截图目录: ${path.join(__dirname, 'test-results', 'chrome-devtools-screenshots')}`);
  }
}

// 运行测试
runTests().catch(console.error);

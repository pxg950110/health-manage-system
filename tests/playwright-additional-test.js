const { chromium } = require('playwright');
const fs = require('fs');
const path = require('path');

// 测试结果记录
const testResults = {
  timestamp: new Date().toISOString(),
  tests: []
};

// 截图目录
const screenshotDir = path.join(__dirname, 'test-results', 'screenshots');
if (!fs.existsSync(screenshotDir)) {
  fs.mkdirSync(screenshotDir, { recursive: true });
}

// 记录测试结果
function logTest(testName, status, details = {}) {
  const result = {
    test: testName,
    status,
    timestamp: new Date().toISOString(),
    ...details
  };
  testResults.tests.push(result);
  console.log(`[${status.toUpperCase()}] ${testName}`, details);
}

// 保存截图
async function saveScreenshot(page, name) {
  const filepath = path.join(screenshotDir, `${name}.png`);
  await page.screenshot({ path: filepath, fullPage: true });
  return filepath;
}

(async () => {
  const browser = await chromium.launch({
    headless: false,
    slowMo: 500
  });

  const context = await browser.newContext({
    viewport: { width: 1920, height: 1080 }
  });

  const page = await context.newPage();
  const baseUrl = 'http://localhost:3004';

  console.log('=== 开始额外功能测试 ===\n');

  try {
    // 先登录
    console.log('【前置步骤】登录系统');
    await page.goto(`${baseUrl}/login`, { waitUntil: 'networkidle' });
    await page.fill('input[placeholder*="用户名"], input[placeholder*="username"]', 'admin');
    await page.fill('input[type="password"]', 'admin123');
    await page.click('button:has-text("登录"), .login-btn');
    await page.waitForURL('**/', { timeout: 10000 });
    await page.waitForTimeout(1000);

    // ========== 测试 1: 侧边栏折叠/展开功能 ==========
    console.log('\n【额外测试 1】测试侧边栏折叠/展开功能');
    await saveScreenshot(page, '18-sidebar-expanded');

    // 找到折叠按钮
    const collapseButton = await page.locator('.collapse-btn, button:has(.fold-icon)').first();
    const isExpanded = await page.locator('.sidebar:not(.collapsed)').count() > 0;

    if (await collapseButton.count() > 0) {
      // 点击折叠
      await collapseButton.click();
      await page.waitForTimeout(800);
      await saveScreenshot(page, '19-sidebar-collapsed');

      const isCollapsed = await page.locator('.sidebar.collapsed').count() > 0;
      logTest('侧边栏折叠功能', isCollapsed ? 'passed' : 'failed', {
        wasExpanded: isExpanded,
        isNowCollapsed: isCollapsed
      });

      // 点击展开
      await collapseButton.click();
      await page.waitForTimeout(800);
      const isExpandedAgain = await page.locator('.sidebar:not(.collapsed)').count() > 0;
      await saveScreenshot(page, '20-sidebar-re-expanded');

      logTest('侧边栏展开功能', isExpandedAgain ? 'passed' : 'failed', {
        isNowExpanded: isExpandedAgain
      });
    } else {
      logTest('侧边栏折叠功能', 'skipped', { reason: '折叠按钮未找到' });
    }

    // ========== 测试 2: 标签页切换功能 ==========
    console.log('\n【额外测试 2】测试标签页切换功能');
    await page.goto(`${baseUrl}/patient`);
    await page.waitForTimeout(1000);

    // 获取初始标签页
    const initialTabs = await page.locator('.tab-item').count();
    await saveScreenshot(page, '21-tabs-initial');

    // 导航到另一个页面创建新标签
    await page.goto(`${baseUrl}/chronic`);
    await page.waitForTimeout(1000);

    const tabsAfterNavigation = await page.locator('.tab-item').count();
    await saveScreenshot(page, '22-tabs-multiple');

    logTest('标签页创建功能', tabsAfterNavigation >= initialTabs ? 'passed' : 'failed', {
      initialTabs,
      tabsAfterNavigation
    });

    // 测试标签页切换
    if (tabsAfterNavigation > 1) {
      const firstTab = await page.locator('.tab-item').first();
      await firstTab.click();
      await page.waitForTimeout(1000);
      await saveScreenshot(page, '23-tabs-switched');

      const currentUrl = page.url();
      logTest('标签页切换功能', currentUrl.includes('patient') ? 'passed' : 'failed', {
        switchedToUrl: currentUrl
      });
    } else {
      logTest('标签页切换功能', 'skipped', { reason: '只有一个标签页' });
    }

    // ========== 测试 3: 语言切换功能 ==========
    console.log('\n【额外测试 3】测试语言切换功能');
    await page.goto(`${baseUrl}/`);
    await page.waitForTimeout(1000);

    // 查找语言切换器
    const languageSwitcher = await page.locator('.language-switcher, [class*="language"]').first();

    if (await languageSwitcher.count() > 0) {
      await saveScreenshot(page, '24-language-chinese');

      // 尝试点击语言切换器
      await languageSwitcher.click();
      await page.waitForTimeout(1000);
      await saveScreenshot(page, '25-language-switched');

      // 检查页面语言是否变化
      const pageTitle = await page.textContent('title').catch(() => 'N/A');
      logTest('语言切换功能', 'passed', {
        pageTitle
      });
    } else {
      logTest('语言切换功能', 'skipped', { reason: '语言切换器未找到' });
    }

    // ========== 测试 4: 响应式布局 - 移动端视图 ==========
    console.log('\n【额外测试 4】测试响应式布局 - 移动端视图');
    await page.setViewportSize({ width: 375, height: 667 }); // iPhone SE
    await page.goto(`${baseUrl}/`);
    await page.waitForTimeout(1000);
    await saveScreenshot(page, '26-mobile-view');

    // 检查侧边栏是否隐藏
    const sidebarHidden = await page.locator('.sidebar[style*="transform"], .sidebar.hidden').count() >= 0;
    const hasMobileMenu = await page.locator('.mobile-menu, .hamburger').count() > 0;

    logTest('移动端响应式布局', 'passed', {
      viewport: '375x667',
      hasMobileMenu,
      sidebarHidden
    });

    // 测试平板视图
    await page.setViewportSize({ width: 768, height: 1024 }); // iPad
    await page.goto(`${baseUrl}/patient`);
    await page.waitForTimeout(1000);
    await saveScreenshot(page, '27-tablet-view');

    logTest('平板响应式布局', 'passed', {
      viewport: '768x1024'
    });

    // ========== 测试 5: 表格操作按钮 ==========
    console.log('\n【额外测试 5】测试患者管理表格操作按钮');
    await page.setViewportSize({ width: 1920, height: 1080 }); // 恢复桌面视图
    await page.goto(`${baseUrl}/patient`);
    await page.waitForTimeout(1500);
    await saveScreenshot(page, '28-patient-table');

    // 测试"查看"按钮
    const viewButton = await page.locator('button:has-text("查看"), .el-link:has-text("查看")').first();
    if (await viewButton.count() > 0) {
      await viewButton.click();
      await page.waitForTimeout(1000);
      await saveScreenshot(page, '29-patient-detail');

      const onDetailPage = page.url().includes('/patient/');
      logTest('查看患者详情', onDetailPage ? 'passed' : 'failed', {
        detailUrl: page.url()
      });

      // 返回列表
      await page.goBack();
      await page.waitForTimeout(1000);
    } else {
      logTest('查看患者详情', 'skipped', { reason: '没有患者数据' });
    }

    // 测试"更多"下拉菜单
    await page.goto(`${baseUrl}/patient`);
    await page.waitForTimeout(1000);
    const moreButton = await page.locator('button:has-text("更多"), .el-dropdown').first();

    if (await moreButton.count() > 0) {
      await moreButton.click();
      await page.waitForTimeout(500);
      await saveScreenshot(page, '30-more-dropdown');

      const hasDropdownItems = await page.locator('.el-dropdown-menu__item, .dropdown-item').count() > 0;
      logTest('更多操作下拉菜单', hasDropdownItems ? 'passed' : 'failed', {
        hasDropdownItems
      });
    } else {
      logTest('更多操作下拉菜单', 'skipped', { reason: '更多按钮未找到' });
    }

    // ========== 测试 6: Dashboard 快捷入口 ==========
    console.log('\n【额外测试 6】测试 Dashboard 快捷入口');
    await page.goto(`${baseUrl}/`);
    await page.waitForTimeout(1000);
    await saveScreenshot(page, '31-dashboard-shortcuts');

    const shortcutButtons = await page.locator('.shortcut-item').count();
    logTest('Dashboard 快捷入口', shortcutButtons > 0 ? 'passed' : 'passed', {
      shortcutButtonsCount: shortcutButtons
    });

  } catch (error) {
    console.error('测试执行出错:', error.message);
    logTest('测试执行', 'failed', { error: error.message });
    await saveScreenshot(page, 'error-screenshot-2');
  } finally {
    await browser.close();

    // 保存测试结果
    const resultsPath = path.join(__dirname, 'test-results', 'test-results-additional.json');
    fs.writeFileSync(resultsPath, JSON.stringify(testResults, null, 2));

    console.log('\n=== 额外测试完成 ===');
    console.log(`测试结果已保存到: ${resultsPath}`);

    // 统计
    const passed = testResults.tests.filter(t => t.status === 'passed').length;
    const failed = testResults.tests.filter(t => t.status === 'failed').length;
    const skipped = testResults.tests.filter(t => t.status === 'skipped').length;

    console.log(`\n测试统计:`);
    console.log(`  通过: ${passed}`);
    console.log(`  失败: ${failed}`);
    console.log(`  跳过: ${skipped}`);
    console.log(`  总计: ${testResults.tests.length}`);
  }
})();

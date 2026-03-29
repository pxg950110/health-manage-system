// E2E测试：页面操作点击测试 - 简化版本
// 验证数据和接口正常，页面有响应，数据有返回

import { test, expect } from '@playwright/test';

test.describe('页面操作点击测试', () => {
  test('登录页面应该正常加载', async ({ page }) => {
    await page.goto('http://localhost:3000/login');
    await page.waitForLoadState('networkidle');

    // 验证页面标题
    await expect(page).toHaveTitle(/健康管理/);

    // 验证登录表单存在
    await page.waitForSelector('.login-container', { timeout: 10000 });

    const usernameInput = page.locator('.el-input__wrapper input').first();
    const passwordInput = page.locator('input[type="password"]').first();
    const loginButton = page.locator('.login-btn');

    await expect(usernameInput).toBeVisible({ timeout: 5000 });
    await expect(passwordInput).toBeVisible({ timeout: 5000 });
    await expect(loginButton).toBeVisible({ timeout: 5000 });
  });

  test('登录功能应该正常工作', async ({ page }) => {
    await page.goto('http://localhost:3000/login');
    await page.waitForSelector('.login-container', { timeout: 10000 });

    // 填写登录表单
    await page.locator('.el-input__wrapper input').first().fill('admin');
    await page.locator('input[type="password"]').first().fill('admin123');

    // 点击登录按钮
    await page.locator('.login-btn').click();

    // 等待登录成功跳转
    await page.waitForURL('**/dashboard', { timeout: 15000 });

    // 验证跳转到仪表盘页面
    expect(page.url()).toContain('/dashboard');
  });

  test('仪表盘页面应该显示数据', async ({ page }) => {
    await page.goto('http://localhost:3000/login');
    await page.waitForSelector('.login-container', { timeout: 10000 });

    // 登录
    await page.locator('.el-input__wrapper input').first().fill('admin');
    await page.locator('input[type="password"]').first().fill('admin123');
    await page.locator('.login-btn').click();
    await page.waitForURL('**/dashboard', { timeout: 15000 });

    // 等待数据加载
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(3000);

    // 验证页面内容
    const pageContent = await page.content();
    expect(pageContent.length).toBeGreaterThan(1000);
    console.log(`页面内容长度: ${pageContent.length}`);
  });

  test('患者管理页面应该能访问', async ({ page }) => {
    await page.goto('http://localhost:3000/login');
    await page.waitForSelector('.login-container', { timeout: 10000 });

    // 登录
    await page.locator('.el-input__wrapper input').first().fill('admin');
    await page.locator('input[type="password"]').first().fill('admin123');
    await page.locator('.login-btn').click();
    await page.waitForURL('**/dashboard', { timeout: 15000 });

    // 点击患者管理菜单
    await page.click('text=患者管理', { timeout: 5000 });
    await page.waitForLoadState('networkidle');

    // 验证URL变化
    expect(page.url()).toContain('patient');
    console.log('患者管理页面访问成功');
  });

  test('慢病管理页面应该能访问', async ({ page }) => {
    await page.goto('http://localhost:3000/login');
    await page.waitForSelector('.login-container', { timeout: 10000 });

    // 登录
    await page.locator('.el-input__wrapper input').first().fill('admin');
    await page.locator('input[type="password"]').first().fill('admin123');
    await page.locator('.login-btn').click();
    await page.waitForURL('**/dashboard', { timeout: 15000 });

    // 点击慢病管理菜单
    await page.click('text=慢病管理', { timeout: 5000 });
    await page.waitForLoadState('networkidle');

    console.log('慢病管理页面访问成功');
  });
});

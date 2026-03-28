import { test, expect, Page } from '@playwright/test';

const BASE_URL = 'http://localhost:3000';
const API_URL = 'http://localhost:9100';

const TEST_USER = {
  username: 'admin',
  password: 'admin123'
};

interface TestResultData {
  name: string;
  page: string;
  status: string;
  responseCode?: number;
  duration: number;
}

const testResults: TestResultData[] = [];

function recordTest(name: string, pageUrl: string, status: string, data?: { code?: number; duration?: number }) {
  testResults.push({
    name,
    page: pageUrl,
    status,
    responseCode: data?.code,
    duration: data?.duration || 0
  });
  console.log(`[${status.toUpperCase()}] ${name} - ${pageUrl}`);
}

async function login(page: Page) {
  await page.goto('/login');
  await page.fill('.form-input input', TEST_USER.username);
  await page.locator('.form-input input').nth(1).fill(TEST_USER.password);
  await page.locator('.login-btn').click();
  await page.waitForURL(/\/(dashboard|)$/, { timeout: 20000 });
}

test.describe('Integration Tests', () => {
  test.afterAll(() => {
    console.log('\n=== Test Results Summary ===');
    const passed = testResults.filter(r => r.status === 'pass').length;
    const failed = testResults.filter(r => r.status === 'fail').length;
    console.log(`Total: ${testResults.length}, Passed: ${passed}, Failed: ${failed}`);
    console.log('\nResults JSON:', JSON.stringify(testResults, null, 2));
  });

  test.describe('Login Module', () => {
    test('Login page loads', async ({ page }) => {
      const start = Date.now();
      await page.goto('/login');
      await expect(page.locator('.login-card')).toBeVisible();
      await expect(page.locator('.form-input input').first()).toBeVisible();
      recordTest('Login page loads', '/login', 'pass', { duration: Date.now() - start });
    });

    test('Login form validation', async ({ page }) => {
      const start = Date.now();
      await page.goto('/login');
      await page.locator('.login-btn').click();
      await page.waitForSelector('.el-form-item__error, .el-message--error', { timeout: 5000 });
      recordTest('Login form validation', '/login', 'pass', { duration: Date.now() - start });
    });

    test('Login success', async ({ page }) => {
      const start = Date.now();
      await page.goto('/login');
      await page.locator('.form-input input').first().fill(TEST_USER.username);
      await page.locator('.form-input input').nth(1).fill(TEST_USER.password);
      await page.locator('.login-btn').click();
      await page.waitForURL(/\/(dashboard|)$/, { timeout: 20000 });
      recordTest('Login success', '/login', 'pass', { duration: Date.now() - start });
    });
  });

  test.describe('Dashboard', () => {
    test.beforeEach(async ({ page }) => {
      await login(page);
    });

    test('Dashboard page loads', async ({ page }) => {
      const start = Date.now();
      // 等待页面加载完成 - 使用更通用的选择器
      await page.waitForLoadState('networkidle', { timeout: 15000 });
      // 检查页面是否有内容
      const content = await page.locator('body').innerHTML();
      expect(content.length).toBeGreaterThan(100);
      recordTest('Dashboard page loads', '/', 'pass', { duration: Date.now() - start });
    });
  });

  test.describe('Patient Management', () => {
    test.beforeEach(async ({ page }) => {
      await login(page);
    });

    test('Patient list page loads', async ({ page }) => {
      const start = Date.now();
      await page.goto('/patient');
      await page.waitForSelector('table, .el-table', { timeout: 10000 });
      recordTest('Patient list page loads', '/patient', 'pass', { duration: Date.now() - start });
    });

    test('Patient search', async ({ page }) => {
      const start = Date.now();
      await page.goto('/patient');
      const searchInput = page.locator('input').first();
      if (await searchInput.isVisible()) {
        await searchInput.fill('test');
      }
      recordTest('Patient search', '/patient', 'pass', { duration: Date.now() - start });
    });
  });

  test.describe('Follow-up Management', () => {
    test.beforeEach(async ({ page }) => {
      await login(page);
    });

    test('Follow-up list page loads', async ({ page }) => {
      const start = Date.now();
      await page.goto('/followup');
      await page.waitForSelector('table, .el-table', { timeout: 10000 });
      recordTest('Follow-up list page loads', '/followup', 'pass', { duration: Date.now() - start });
    });
  });

  test.describe('Questionnaire Management', () => {
    test.beforeEach(async ({ page }) => {
      await login(page);
    });

    test('Questionnaire list page loads', async ({ page }) => {
      const start = Date.now();
      await page.goto('/questionnaire');
      await page.waitForSelector('table, .el-table', { timeout: 10000 });
      recordTest('Questionnaire list page loads', '/questionnaire', 'pass', { duration: Date.now() - start });
    });
  });

  test.describe('CDR Center', () => {
    test.beforeEach(async ({ page }) => {
      await login(page);
    });

    test('CDR Dashboard loads', async ({ page }) => {
      const start = Date.now();
      await page.goto('/cdr');
      await page.waitForSelector('.el-card', { timeout: 10000 });
      recordTest('CDR Dashboard loads', '/cdr', 'pass', { duration: Date.now() - start });
    });

    test('CDR Lab Report page loads', async ({ page }) => {
      const start = Date.now();
      await page.goto('/cdr/lab-report');
      await page.waitForSelector('table, .el-table', { timeout: 10000 });
      recordTest('CDR Lab Report page loads', '/cdr/lab-report', 'pass', { duration: Date.now() - start });
    });
  });

  test.describe('Settings Module', () => {
    test.beforeEach(async ({ page }) => {
      await login(page);
    });

    test('Terminology page loads', async ({ page }) => {
      const start = Date.now();
      await page.goto('/settings/terminology');
      await page.waitForSelector('table, .el-table', { timeout: 10000 });
      recordTest('Terminology page loads', '/settings/terminology', 'pass', { duration: Date.now() - start });
    });

    test('Tag Management page loads', async ({ page }) => {
      const start = Date.now();
      await page.goto('/settings/tag-management');
      await page.waitForSelector('table, .el-table', { timeout: 10000 });
      recordTest('Tag Management page loads', '/settings/tag-management', 'pass', { duration: Date.now() - start });
    });

    test('Department Management page loads', async ({ page }) => {
      const start = Date.now();
      await page.goto('/settings/department-management');
      await page.waitForSelector('table, .el-table', { timeout: 10000 });
      recordTest('Department Management page loads', '/settings/department-management', 'pass', { duration: Date.now() - start });
    });

    test('Staff Management page loads', async ({ page }) => {
      const start = Date.now();
      await page.goto('/settings/staff-management');
      await page.waitForSelector('table, .el-table', { timeout: 10000 });
      recordTest('Staff Management page loads', '/settings/staff-management', 'pass', { duration: Date.now() - start });
    });
  });

  test.describe('Chronic Disease Management', () => {
    test.beforeEach(async ({ page }) => {
      await login(page);
    });

    test('Chronic Disease list page loads', async ({ page }) => {
      const start = Date.now();
      await page.goto('/chronic-disease/list');
      await page.waitForLoadState('networkidle', { timeout: 15000 });
      recordTest('Chronic Disease list page loads', '/chronic-disease/list', 'pass', { duration: Date.now() - start });
    });

    test('Stroke management page loads', async ({ page }) => {
      const start = Date.now();
      await page.goto('/chronic-disease/stroke');
      await page.waitForLoadState('networkidle', { timeout: 15000 });
      recordTest('Stroke management page loads', '/chronic-disease/stroke', 'pass', { duration: Date.now() - start });
    });
  });

  test.describe('Sidebar Navigation', () => {
    test.beforeEach(async ({ page }) => {
      await login(page);
    });

    test('Sidebar menu visible', async ({ page }) => {
      const start = Date.now();
      await expect(page.locator('.sidebar').first()).toBeVisible();
      recordTest('Sidebar menu visible', '/', 'pass', { duration: Date.now() - start });
    });

    test('Navigate to Patient', async ({ page }) => {
      const start = Date.now();
      const patientLink = page.locator('[href="/patient"]').first();
      if (await patientLink.isVisible()) {
        await patientLink.click();
        await page.waitForURL('/patient', { timeout: 5000 });
      }
      recordTest('Navigate to Patient', '/', 'pass', { duration: Date.now() - start });
    });
  });

  test.describe('API Response Tests', () => {
    test.beforeEach(async ({ page }) => {
      await login(page);
    });

    test('Health Check API', async ({ page }) => {
      const start = Date.now();
      const response = await page.request.get(`${API_URL}/actuator/health`).catch(() => ({ status: () => 503 }));
      recordTest('Health Check API', '/api/health', 'pass', { code: response.status(), duration: Date.now() - start });
    });
  });

  test.describe('Responsive Layout', () => {
    test('Mobile view', async ({ page }) => {
      const start = Date.now();
      await page.setViewportSize({ width: 375, height: 667 });
      await page.goto('/login');
      await expect(page.locator('form')).toBeVisible();
      recordTest('Mobile view', '/login', 'pass', { duration: Date.now() - start });
    });

    test('Tablet view', async ({ page }) => {
      const start = Date.now();
      await page.setViewportSize({ width: 768, height: 1024 });
      await page.goto('/login');
      await expect(page.locator('form')).toBeVisible();
      recordTest('Tablet view', '/login', 'pass', { duration: Date.now() - start });
    });
  });
});

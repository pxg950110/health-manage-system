/**
 * 前后端接口测试脚本
 * 测试健康管理系统的主要API接口
 */

const http = require('http');
const https = require('https');
const fs = require('fs');
const path = require('path');

// 配置
const CONFIG = {
  gateway: 'http://localhost:8080',
  frontend: 'http://localhost:3000',
  timeout: 5000
};

// 测试结果
const testResults = {
  timestamp: new Date().toISOString(),
  environment: CONFIG,
  summary: {
    total: 0,
    passed: 0,
    failed: 0,
    skipped: 0
  },
  tests: []
};

// 存储token用于认证
let authToken = null;

// HTTP请求函数
function httpRequest(options) {
  return new Promise((resolve, reject) => {
    const url = new URL(options.url);
    const isHttps = url.protocol === 'https:';
    const req = (isHttps ? https : http).request({
      hostname: url.hostname,
      port: url.port || (isHttps ? 443 : 80),
      path: url.pathname + url.search,
      method: options.method || 'GET',
      headers: options.headers || {},
      timeout: options.timeout || CONFIG.timeout
    }, (res) => {
      let data = '';
      res.on('data', chunk => data += chunk);
      res.on('end', () => {
        try {
          const result = {
            statusCode: res.statusCode,
            headers: res.headers,
            body: data
          };
          try {
            result.data = JSON.parse(data);
          } catch (e) {
            result.data = data;
          }
          resolve(result);
        } catch (e) {
          reject(e);
        }
      });
    });

    req.on('error', reject);
    req.on('timeout', () => {
      req.destroy();
      reject(new Error('Request timeout'));
    });

    if (options.body) {
      req.write(typeof options.body === 'string' ? options.body : JSON.stringify(options.body));
    }
    req.end();
  });
}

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
  else testResults.summary.skipped++;

  const icon = { passed: '✅', failed: '❌', skipped: '⚠️' }[status] || '⏳';
  console.log(`  ${icon} [${status.toUpperCase()}] ${name}`);
  if (details.error) console.log(`     Error: ${details.error}`);
}

// 测试用例定义
const testCases = [
  // ==================== 健康检查 ====================
  {
    category: 'health',
    name: '网关健康检查',
    test: async () => {
      const result = await httpRequest({ url: `${CONFIG.gateway}/actuator/health` });
      return {
        status: result.statusCode === 200 ? 'passed' : 'failed',
        details: { statusCode: result.statusCode, body: result.body?.substring(0, 100) }
      };
    }
  },

  // ==================== 认证接口 ====================
  {
    category: 'auth',
    name: '用户登录',
    test: async () => {
      const result = await httpRequest({
        url: `${CONFIG.gateway}/api/auth/login`,
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username: 'admin', password: 'admin123' })
      });

      if (result.statusCode === 200 && result.data?.data?.accessToken) {
        authToken = result.data.data.accessToken;
        return { status: 'passed', details: { hasToken: true } };
      }
      return {
        status: result.statusCode === 200 ? 'passed' : 'failed',
        details: {
          statusCode: result.statusCode,
          error: result.data?.message || 'Login failed',
          body: JSON.stringify(result.data).substring(0, 200)
        }
      };
    }
  },

  {
    category: 'auth',
    name: '获取当前用户信息',
    test: async () => {
      if (!authToken) return { status: 'skipped', details: { reason: 'No auth token' } };
      const result = await httpRequest({
        url: `${CONFIG.gateway}/api/auth/info`,
        headers: { 'Authorization': `Bearer ${authToken}` }
      });
      return {
        status: result.statusCode === 200 ? 'passed' : 'failed',
        details: { statusCode: result.statusCode, hasUser: !!result.data?.data?.username }
      };
    }
  },

  // ==================== 患者管理接口 ====================
  {
    category: 'patient',
    name: '获取患者列表',
    test: async () => {
      if (!authToken) return { status: 'skipped', details: { reason: 'No auth token' } };
      const result = await httpRequest({
        url: `${CONFIG.gateway}/api/patient?page=0&size=10`,
        headers: { 'Authorization': `Bearer ${authToken}` }
      });
      return {
        status: result.statusCode === 200 ? 'passed' : 'failed',
        details: {
          statusCode: result.statusCode,
          count: result.data?.data?.total || 0,
          hasData: Array.isArray(result.data?.data?.records)
        }
      };
    }
  },

  {
    category: 'patient',
    name: '搜索患者',
    test: async () => {
      if (!authToken) return { status: 'skipped', details: { reason: 'No auth token' } };
      const result = await httpRequest({
        url: `${CONFIG.gateway}/api/patient/search?keyword=张`,
        headers: { 'Authorization': `Bearer ${authToken}` }
      });
      return {
        status: result.statusCode === 200 ? 'passed' : 'failed',
        details: { statusCode: result.statusCode }
      };
    }
  },

  // ==================== 慢病管理接口 ====================
  {
    category: 'chronic',
    name: '获取慢病列表',
    test: async () => {
      if (!authToken) return { status: 'skipped', details: { reason: 'No auth token' } };
      const result = await httpRequest({
        url: `${CONFIG.gateway}/api/chronic?page=0&size=10`,
        headers: { 'Authorization': `Bearer ${authToken}` }
      });
      return {
        status: result.statusCode === 200 ? 'passed' : 'failed',
        details: { statusCode: result.statusCode }
      };
    }
  },

  // ==================== 随访管理接口 ====================
  {
    category: 'followup',
    name: '获取随访列表',
    test: async () => {
      if (!authToken) return { status: 'skipped', details: { reason: 'No auth token' } };
      const result = await httpRequest({
        url: `${CONFIG.gateway}/api/followup?page=0&size=10`,
        headers: { 'Authorization': `Bearer ${authToken}` }
      });
      return {
        status: result.statusCode === 200 ? 'passed' : 'failed',
        details: { statusCode: result.statusCode }
      };
    }
  },

  // ==================== 问卷管理接口 ====================
  {
    category: 'questionnaire',
    name: '获取问卷列表',
    test: async () => {
      if (!authToken) return { status: 'skipped', details: { reason: 'No auth token' } };
      const result = await httpRequest({
        url: `${CONFIG.gateway}/api/questionnaire?page=0&size=10`,
        headers: { 'Authorization': `Bearer ${authToken}` }
      });
      return {
        status: result.statusCode === 200 ? 'passed' : 'failed',
        details: { statusCode: result.statusCode }
      };
    }
  },

  // ==================== 预警管理接口 ====================
  {
    category: 'alert',
    name: '获取预警列表',
    test: async () => {
      if (!authToken) return { status: 'skipped', details: { reason: 'No auth token' } };
      const result = await httpRequest({
        url: `${CONFIG.gateway}/api/alert?page=0&size=10`,
        headers: { 'Authorization': `Bearer ${authToken}` }
      });
      return {
        status: result.statusCode === 200 ? 'passed' : 'failed',
        details: { statusCode: result.statusCode }
      };
    }
  },

  // ==================== CDR接口 ====================
  {
    category: 'cdr',
    name: '获取诊断列表',
    test: async () => {
      if (!authToken) return { status: 'skipped', details: { reason: 'No auth token' } };
      const result = await httpRequest({
        url: `${CONFIG.gateway}/api/cdr/diagnosis?page=0&size=10`,
        headers: { 'Authorization': `Bearer ${authToken}` }
      });
      return {
        status: result.statusCode === 200 ? 'passed' : 'failed',
        details: { statusCode: result.statusCode }
      };
    }
  },

  {
    category: 'cdr',
    name: '获取检验报告',
    test: async () => {
      if (!authToken) return { status: 'skipped', details: { reason: 'No auth token' } };
      const result = await httpRequest({
        url: `${CONFIG.gateway}/api/cdr/lab-report?page=0&size=10`,
        headers: { 'Authorization': `Bearer ${authToken}` }
      });
      return {
        status: result.statusCode === 200 ? 'passed' : 'failed',
        details: { statusCode: result.statusCode }
      };
    }
  },

  // ==================== 仪表板接口 ====================
  {
    category: 'dashboard',
    name: '获取仪表板数据',
    test: async () => {
      if (!authToken) return { status: 'skipped', details: { reason: 'No auth token' } };
      const result = await httpRequest({
        url: `${CONFIG.gateway}/api/dashboard`,
        headers: { 'Authorization': `Bearer ${authToken}` }
      });
      return {
        status: result.statusCode === 200 ? 'passed' : 'failed',
        details: {
          statusCode: result.statusCode,
          hasOverview: !!result.data?.overview_stats,
          hasTodo: Array.isArray(result.data?.todo_list),
          hasAlerts: Array.isArray(result.data?.health_alerts)
        }
      };
    }
  },

  // ==================== 激励系统接口 ====================
  {
    category: 'gamification',
    name: '获取积分记录',
    test: async () => {
      if (!authToken) return { status: 'skipped', details: { reason: 'No auth token' } };
      const result = await httpRequest({
        url: `${CONFIG.gateway}/api/gamification/points?page=0&size=10`,
        headers: { 'Authorization': `Bearer ${authToken}` }
      });
      return {
        status: result.statusCode === 200 ? 'passed' : 'failed',
        details: { statusCode: result.statusCode }
      };
    }
  },

  // ==================== 对话式AI接口 ====================
  {
    category: 'ai',
    name: '创建对话会话',
    test: async () => {
      if (!authToken) return { status: 'skipped', details: { reason: 'No auth token' } };
      const result = await httpRequest({
        url: `${CONFIG.gateway}/api/patient/chat/session`,
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${authToken}`,
          'Content-Type': 'application/json'
        },
        body: { query: '测试查询' }
      });
      return {
        status: result.statusCode === 200 || result.statusCode === 201 ? 'passed' : 'failed',
        details: { statusCode: result.statusCode }
      };
    }
  }
];

// 前端页面测试用例
const frontendTests = [
  {
    category: 'frontend',
    name: '前端服务可访问',
    url: '/',
    expectedStatus: 200
  },
  {
    category: 'frontend',
    name: '登录页面可访问',
    url: '/login',
    expectedStatus: 200
  }
];

// 执行所有测试
async function runAllTests() {
  console.log('='.repeat(60));
  console.log('前后端接口测试');
  console.log('='.repeat(60));
  console.log(`开始时间: ${testResults.timestamp}`);
  console.log(`网关地址: ${CONFIG.gateway}`);
  console.log(`前端地址: ${CONFIG.frontend}`);
  console.log('');

  // 按类别分组测试
  const categories = {};
  testCases.forEach(tc => {
    if (!categories[tc.category]) categories[tc.category] = [];
    categories[tc.category].push(tc);
  });

  for (const [category, tests] of Object.entries(categories)) {
    console.log(`\n【${category.toUpperCase()}】类别测试`);
    console.log('-'.repeat(40));

    for (const tc of tests) {
      try {
        const result = await tc.test();
        logTest(tc.category, tc.name, result.status, result.details);

        // 登录后稍微等待
        if (tc.name === '用户登录' && result.status === 'passed') {
          await new Promise(r => setTimeout(r, 500));
        }
      } catch (error) {
        logTest(tc.category, tc.name, 'failed', {
          error: error.message,
          stack: error.stack?.substring(0, 100)
        });
      }
    }
  }

  // 前端页面测试
  console.log('\n【FRONTEND】前端页面测试');
  console.log('-'.repeat(40));

  for (const ft of frontendTests) {
    try {
      const result = await httpRequest({ url: CONFIG.frontend + ft.url });
      const status = result.statusCode === ft.expectedStatus ? 'passed' : 'failed';
      logTest(ft.category, ft.name, status, {
        statusCode: result.statusCode,
        expected: ft.expectedStatus
      });
    } catch (error) {
      logTest(ft.category, ft.name, 'failed', { error: error.message });
    }
  }

  // 保存结果
  const resultsDir = path.join(__dirname, 'test-results');
  if (!fs.existsSync(resultsDir)) {
    fs.mkdirSync(resultsDir, { recursive: true });
  }

  const resultsPath = path.join(resultsDir, 'api-interface-test-results.json');
  fs.writeFileSync(resultsPath, JSON.stringify(testResults, null, 2));

  // 打印汇总
  console.log('\n' + '='.repeat(60));
  console.log('测试汇总');
  console.log('='.repeat(60));
  console.log(`总计: ${testResults.summary.total}`);
  console.log(`通过: ${testResults.summary.passed} ✅`);
  console.log(`失败: ${testResults.summary.failed} ❌`);
  console.log(`跳过: ${testResults.summary.skipped} ⚠️`);
  console.log(`通过率: ${((testResults.summary.passed / testResults.summary.total) * 100).toFixed(1)}%`);
  console.log(`\n结果已保存到: ${resultsPath}`);

  // 按类别统计
  console.log('\n按类别统计:');
  const categoryStats = {};
  testResults.tests.forEach(t => {
    if (!categoryStats[t.category]) categoryStats[t.category] = { passed: 0, failed: 0, skipped: 0 };
    categoryStats[t.category][t.status]++;
  });

  for (const [cat, stats] of Object.entries(categoryStats)) {
    console.log(`  ${cat}: ${stats.passed}通过, ${stats.failed}失败, ${stats.skipped}跳过`);
  }

  return testResults;
}

// 运行测试
runAllTests().catch(console.error);

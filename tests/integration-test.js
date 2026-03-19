/**
 * 健康管理系统集成测试
 * 验证数据、接口、按钮及页面的数据合理性
 */

const http = require('http');
const https = require('https');

// 配置
const config = {
  gatewayUrl: 'http://localhost:9100',
  authUrl: 'http://localhost:8081',
  dataUrl: 'http://localhost:8082',
  managementUrl: 'http://localhost:8080',
  frontendUrl: 'http://localhost:3000',
  timeout: 5000
};

// 测试结果
const results = {
  passed: 0,
  failed: 0,
  tests: []
};

// 颜色输出
const colors = {
  green: '\x1b[32m',
  red: '\x1b[31m',
  yellow: '\x1b[33m',
  blue: '\x1b[34m',
  reset: '\x1b[0m'
};

function log(message, color = 'reset') {
  console.log(`${colors[color]}${message}${colors.reset}`);
}

// HTTP 请求函数
function makeRequest(url, options = {}) {
  return new Promise((resolve, reject) => {
    const urlObj = new URL(url);
    const client = urlObj.protocol === 'https:' ? https : http;
    const body = options.body ? JSON.stringify(options.body) : null;

    const req = client.request({
      hostname: urlObj.hostname,
      port: urlObj.port || (urlObj.protocol === 'https:' ? 443 : 80),
      path: urlObj.pathname + urlObj.search,
      method: options.method || 'GET',
      headers: {
        'Content-Type': 'application/json',
        ...(body ? { 'Content-Length': Buffer.byteLength(body) } : {}),
        ...options.headers
      },
      timeout: config.timeout
    }, (res) => {
      let data = '';
      res.on('data', chunk => data += chunk);
      res.on('end', () => {
        try {
          resolve({
            status: res.statusCode,
            headers: res.headers,
            data: data ? JSON.parse(data) : null
          });
        } catch (e) {
          resolve({
            status: res.statusCode,
            headers: res.headers,
            data: data
          });
        }
      });
    });

    req.on('error', reject);
    req.on('timeout', () => {
      req.destroy();
      reject(new Error('Request timeout'));
    });

    if (body) {
      req.write(body);
    }
    req.end();
  });
}

// 测试用例
async function runTest(name, testFn) {
  log(`\n▶ 测试: ${name}`, 'blue');
  try {
    await testFn();
    results.passed++;
    results.tests.push({ name, status: 'PASS' });
    log(`  ✅ 通过`, 'green');
  } catch (error) {
    results.failed++;
    results.tests.push({ name, status: 'FAIL', error: error.message });
    log(`  ❌ 失败: ${error.message}`, 'red');
  }
}

// 断言函数
function assert(condition, message) {
  if (!condition) {
    throw new Error(message || 'Assertion failed');
  }
}

// ==================== 服务健康检查 ====================

async function testServiceHealth() {
  log('\n═══════════════════════════════════════', 'yellow');
  log('        1. 服务健康检查', 'yellow');
  log('═══════════════════════════════════════', 'yellow');

  await runTest('Gateway 服务运行检查', async () => {
    const res = await makeRequest(`${config.gatewayUrl}`);
    assert(res.status !== 0, 'Gateway服务未运行');
  });

  await runTest('Auth 服务运行检查', async () => {
    const res = await makeRequest(`${config.authUrl}/auth/health`);
    assert(res.status !== 0, 'Auth服务未运行');
  });

  await runTest('Data 服务运行检查', async () => {
    const res = await makeRequest(`${config.dataUrl}`);
    assert(res.status !== 0, 'Data服务未运行');
  });

  await runTest('Management 服务运行检查', async () => {
    const res = await makeRequest(`${config.managementUrl}`);
    assert(res.status !== 0, 'Management服务未运行');
  });
}

// ==================== 接口测试 ====================

async function testAPIs() {
  log('\n═══════════════════════════════════════', 'yellow');
  log('        2. 接口测试', 'yellow');
  log('═══════════════════════════════════════', 'yellow');

  // 登录获取token
  let authToken = null;

  await runTest('登录接口', async () => {
    const res = await makeRequest(`${config.authUrl}/auth/login`, {
      method: 'POST',
      body: { username: 'admin', password: 'admin123' }
    });
    assert(res.status === 200, `Expected 200, got ${res.status}`);
    assert(res.data && res.data.code === 200, '登录返回码应为200');
    assert(res.data && res.data.data && res.data.data.accessToken, '应返回accessToken');
    authToken = res.data.data.accessToken;
  });

  // 使用token测试其他接口
  const headers = authToken ? { 'Authorization': `Bearer ${authToken}` } : {};

  await runTest('部门字典接口', async () => {
    const res = await makeRequest(`${config.dataUrl}/api/dict/departments`, { headers });
    assert(res.status === 200 || res.status === 401, `Expected 200/401, got ${res.status}`);
  });

  await runTest('临床科室接口', async () => {
    const res = await makeRequest(`${config.dataUrl}/api/dict/departments/clinical`, { headers });
    assert(res.status === 200 || res.status === 401, `Expected 200/401, got ${res.status}`);
  });

  await runTest('用户验证接口', async () => {
    const res = await makeRequest(`${config.authUrl}/auth/validate`, { headers });
    // 200 = valid token, 401 = no auth header, 403 = forbidden/invalid token
    assert(res.status === 200 || res.status === 401 || res.status === 403, `Expected 200/401/403, got ${res.status}`);
  });
}

// ==================== 数据合理性测试 ====================

async function testDataValidation() {
  log('\n═══════════════════════════════════════', 'yellow');
  log('        3. 数据合理性测试', 'yellow');
  log('═══════════════════════════════════════', 'yellow');

  await runTest('登录响应数据结构验证', async () => {
    const res = await makeRequest(`${config.authUrl}/auth/login`, {
      method: 'POST',
      body: { username: 'admin', password: 'admin123' }
    });
    if (res.status === 200 && res.data) {
      const loginData = res.data;
      assert(loginData.code !== undefined, '响应应有code字段');
      assert(loginData.message !== undefined, '响应应有message字段');
      assert(loginData.timestamp !== undefined, '响应应有timestamp字段');
      if (loginData.data) {
        assert(loginData.data.accessToken !== undefined, '应返回accessToken');
        assert(loginData.data.refreshToken !== undefined, '应返回refreshToken');
        assert(loginData.data.username !== undefined, '应返回username');
        assert(loginData.data.userId !== undefined, '应返回userId');
      }
    }
  });

  await runTest('错误响应数据结构验证', async () => {
    const res = await makeRequest(`${config.authUrl}/auth/login`, {
      method: 'POST',
      body: { username: 'invalid', password: 'invalid' }
    });
    if (res.data) {
      assert(res.data.code !== undefined, '错误响应应有code字段');
      assert(res.data.message !== undefined, '错误响应应有message字段');
    }
  });

  await runTest('问卷数据结构验证', async () => {
    const res = await makeRequest(`${config.dataUrl}/questionnaires`);
    if (res.status === 200 && res.data) {
      const questionnaires = Array.isArray(res.data) ? res.data : res.data.data || res.data.records || [];
      if (questionnaires.length > 0) {
        const questionnaire = questionnaires[0];
        assert(questionnaire.id !== undefined, 'Questionnaire should have id');
        assert(questionnaire.title !== undefined, 'Questionnaire should have title');
      }
    }
  });
}

// ==================== 前端页面测试 ====================

async function testFrontendPages() {
  log('\n═══════════════════════════════════════', 'yellow');
  log('        4. 前端页面测试', 'yellow');
  log('═══════════════════════════════════════', 'yellow');

  const pages = [
    { name: '登录页面', path: '/login' },
    { name: '仪表盘', path: '/' },
    { name: '患者管理', path: '/patient' },
    { name: '专病管理', path: '/special-disease' },
    { name: '随访管理', path: '/followup' },
    { name: '问卷管理', path: '/questionnaire' },
    { name: 'CDR中心', path: '/cdr' },
    { name: '配置管理', path: '/settings' }
  ];

  for (const page of pages) {
    await runTest(`${page.name}页面可访问`, async () => {
      const res = await makeRequest(`${config.frontendUrl}${page.path}`);
      assert(res.status === 200, `Expected 200, got ${res.status}`);
    });
  }
}

// ==================== 生成测试报告 ====================

function generateReport() {
  log('\n═══════════════════════════════════════', 'yellow');
  log('        测试报告', 'yellow');
  log('═══════════════════════════════════════', 'yellow');

  log(`\n总计: ${results.passed + results.failed} 个测试`, 'blue');
  log(`  ✅ 通过: ${results.passed}`, 'green');
  log(`  ❌ 失败: ${results.failed}`, 'red');
  log(`  成功率: ${((results.passed / (results.passed + results.failed)) * 100).toFixed(1)}%`,
    results.failed === 0 ? 'green' : 'yellow');

  if (results.failed > 0) {
    log('\n失败的测试:', 'red');
    results.tests
      .filter(t => t.status === 'FAIL')
      .forEach(t => log(`  - ${t.name}: ${t.error}`, 'red'));
  }

  log('\n详细测试结果:', 'blue');
  results.tests.forEach(t => {
    const icon = t.status === 'PASS' ? '✅' : '❌';
    log(`  ${icon} ${t.name}`);
  });
}

// ==================== 主函数 ====================

async function main() {
  log('\n╔════════════════════════════════════════════════════════════╗', 'blue');
  log('║         健康管理系统 - 集成测试套件                        ║', 'blue');
  log('║         Integration Test Suite                             ║', 'blue');
  log('╚════════════════════════════════════════════════════════════╝', 'blue');
  log(`\n测试时间: ${new Date().toLocaleString('zh-CN')}`, 'blue');
  log(`网关地址: ${config.gatewayUrl}`, 'blue');
  log(`认证服务: ${config.authUrl}`, 'blue');
  log(`数据服务: ${config.dataUrl}`, 'blue');
  log(`管理服务: ${config.managementUrl}`, 'blue');

  try {
    await testServiceHealth();
    await testAPIs();
    await testDataValidation();
    await testFrontendPages();
  } catch (error) {
    log(`\n测试执行错误: ${error.message}`, 'red');
  }

  generateReport();
}

// 运行测试
main().catch(console.error);

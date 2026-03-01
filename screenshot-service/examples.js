/**
 * 截图服务使用示例
 */

const BASE_URL = 'http://localhost:3001';

/**
 * 示例 1: 单页面截图
 */
async function example1() {
  console.log('\n=== 示例 1: 单页面截图 ===\n');
  
  const response = await fetch(`${BASE_URL}/api/screenshot/capture`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({
      url: '/dashboard',
      name: 'dashboard',
      fullPage: true,
      viewport: {
        width: 1920,
        height: 1080
      }
    })
  });
  
  const result = await response.json();
  console.log('截图结果:', JSON.stringify(result, null, 2));
}

/**
 * 示例 2: 批量截图
 */
async function example2() {
  console.log('\n=== 示例 2: 批量截图 ===\n');
  
  const pages = [
    { url: '/dashboard', name: 'dashboard' },
    { url: '/patients', name: 'patient-list' },
    { url: '/questionnaires', name: 'questionnaire-list' },
    { url: '/profile', name: 'user-profile' }
  ];
  
  const response = await fetch(`${BASE_URL}/api/screenshot/batch`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ pages })
  });
  
  const result = await response.json();
  console.log(`总计: ${result.total}, 成功: ${result.succeeded}, 失败: ${result.failed}`);
  console.log('详细结果:', JSON.stringify(result.results, null, 2));
}

/**
 * 示例 3: 移动端视图截图
 */
async function example3() {
  console.log('\n=== 示例 3: 移动端视图截图 ===\n');
  
  const response = await fetch(`${BASE_URL}/api/screenshot/capture`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({
      url: '/dashboard',
      name: 'dashboard-mobile',
      viewport: {
        width: 375,
        height: 667,
        isMobile: true,
        hasTouch: true
      }
    })
  });
  
  const result = await response.json();
  console.log('移动端截图:', JSON.stringify(result, null, 2));
}

/**
 * 示例 4: 带认证的页面截图
 */
async function example4() {
  console.log('\n=== 示例 4: 带认证的页面截图 ===\n');
  
  const response = await fetch(`${BASE_URL}/api/screenshot/capture`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({
      url: '/admin/dashboard',
      name: 'admin-dashboard',
      cookies: [
        {
          name: 'token',
          value: 'eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...',
          domain: 'localhost'
        }
      ],
      headers: {
        'Authorization': 'Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...'
      }
    })
  });
  
  const result = await response.json();
  console.log('认证页面截图:', JSON.stringify(result, null, 2));
}

/**
 * 示例 5: 等待特定元素加载
 */
async function example5() {
  console.log('\n=== 示例 5: 等待特定元素加载 ===\n');
  
  const response = await fetch(`${BASE_URL}/api/screenshot/capture`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({
      url: '/dashboard',
      name: 'dashboard-loaded',
      waitFor: '#charts-container',
      waitTime: 2000
    })
  });
  
  const result = await response.json();
  console.log('元素加载后截图:', JSON.stringify(result, null, 2));
}

/**
 * 示例 6: 获取截图列表
 */
async function example6() {
  console.log('\n=== 示例 6: 获取截图列表 ===\n');
  
  const response = await fetch(`${BASE_URL}/api/screenshot/list`);
  const result = await response.json();
  
  console.log(`总计: ${result.total} 个截图`);
  result.screenshots.slice(0, 5).forEach((screenshot, index) => {
    console.log(`${index + 1}. ${screenshot.filename} (${(screenshot.size / 1024).toFixed(2)} KB)`);
  });
}

/**
 * 示例 7: 下载截图
 */
async function example7(filename) {
  console.log('\n=== 示例 7: 下载截图 ===\n');
  
  const response = await fetch(`${BASE_URL}/api/screenshot/download/${filename}`);
  
  if (response.ok) {
    const buffer = await response.buffer();
    const fs = require('fs');
    fs.writeFileSync(`downloaded-${filename}`, buffer);
    console.log(`截图已下载: downloaded-${filename} (${buffer.length} bytes)`);
  } else {
    console.log('下载失败:', response.status, response.statusText);
  }
}

/**
 * 示例 8: 删除截图
 */
async function example8(filename) {
  console.log('\n=== 示例 8: 删除截图 ===\n');
  
  const response = await fetch(`${BASE_URL}/api/screenshot/${filename}`, {
    method: 'DELETE'
  });
  
  const result = await response.json();
  console.log('删除结果:', JSON.stringify(result, null, 2));
}

/**
 * 运行所有示例
 */
async function runAllExamples() {
  try {
    // 检查服务状态
    const health = await fetch(`${BASE_URL}/health`);
    const healthData = await health.json();
    console.log('服务状态:', JSON.stringify(healthData, null, 2));
    
    // 运行示例
    await example1();
    await example2();
    await example3();
    await example4();
    await example5();
    await example6();
    
    console.log('\n✅ 所有示例运行完成！\n');
    
  } catch (error) {
    console.error('❌ 运行示例失败:', error.message);
    console.log('\n请确保截图服务正在运行:');
    console.log('  npm start');
    console.log('  或');
    console.log('  docker run -p 3001:3001 screenshot-service:1.0.0\n');
  }
}

// 运行示例
if (require.main === module) {
  runAllExamples();
}

module.exports = {
  example1,
  example2,
  example3,
  example4,
  example5,
  example6,
  example7,
  example8
};

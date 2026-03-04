/**
 * 使用 Chrome DevTools Protocol 生成测试任务列表
 * 通过分析前端应用自动生成测试用例
 */

const CDP = require('chrome-remote-interface');
const fs = require('fs');
const path = require('path');

// 配置
const CONFIG = {
  chromePort: 9222,
  frontendUrl: 'http://localhost:3000',
  apiUrl: 'http://localhost:8080',
  testUser: {
    username: 'admin',
    password: 'admin123'
  }
};

// 测试任务列表
const testTasks = {
  metadata: {
    generatedAt: new Date().toISOString(),
    appName: 'Health Management System',
    version: '1.0.0',
    environment: 'development'
  },
  categories: []
};

// 元素分析器 - 识别可测试元素
class ElementAnalyzer {
  constructor(Runtime) {
    this.Runtime = Runtime;
  }

  async executeScript(code) {
    try {
      const result = await this.Runtime.evaluate({
        expression: code,
        returnByValue: true
      });
      return result.result.value;
    } catch (e) {
      return null;
    }
  }

  async analyzePageStructure() {
    const script = `
      (() => {
        const analysis = {
          url: window.location.href,
          title: document.title,
          forms: [],
          buttons: [],
          links: [],
          inputs: [],
          tables: [],
          cards: [],
          dropdowns: [],
          modals: []
        };

        // 分析表单
        document.querySelectorAll('form').forEach((form, idx) => {
          const inputs = Array.from(form.querySelectorAll('input, select, textarea'));
          const buttons = Array.from(form.querySelectorAll('button, input[type="submit"]'));
          analysis.forms.push({
            id: form.id || \`form-\${idx}\`,
            action: form.action,
            method: form.method,
            inputCount: inputs.length,
            buttonCount: buttons.length,
            inputs: inputs.map(i => ({
              type: i.type,
              name: i.name,
              id: i.id,
              placeholder: i.placeholder,
              required: i.required
            }))
          });
        });

        // 分析按钮
        document.querySelectorAll('button, .btn, .el-button').forEach(btn => {
          const text = btn.textContent.trim().substring(0, 50);
          if (text && text.length > 0) {
            analysis.buttons.push({
              text: text,
              tag: btn.tagName,
              type: btn.type || btn.getAttribute('type'),
              className: btn.className,
              disabled: btn.disabled
            });
          }
        });

        // 分析链接
        document.querySelectorAll('a, .link, [role="link"]').forEach(link => {
          analysis.links.push({
            text: link.textContent.trim().substring(0, 50),
            href: link.href,
            target: link.target
          });
        });

        // 分析输入框
        document.querySelectorAll('input:not([type="hidden"]), textarea, select').forEach(input => {
          analysis.inputs.push({
            type: input.type,
            name: input.name,
            id: input.id,
            placeholder: input.placeholder,
            required: input.required,
            visible: input.offsetParent !== null
          });
        });

        // 分析表格
        document.querySelectorAll('table, .el-table').forEach(table => {
          const rows = table.querySelectorAll('tbody tr, .el-table__row');
          analysis.tables.push({
            rowCount: rows.length,
            hasHeader: table.querySelector('thead') !== null
          });
        });

        // 分析卡片
        document.querySelectorAll('.card, .el-card, .stat-card, [class*="card"]').forEach(card => {
          const title = card.querySelector('.title, .card-title, h1, h2, h3, h4, h5, h6');
          const clickable = card.onclick !== null || card.style.cursor === 'pointer';
          analysis.cards.push({
            title: title ? title.textContent.trim().substring(0, 50) : 'Untitled',
            clickable: clickable,
            hasButton: card.querySelector('button') !== null
          });
        });

        // 分析下拉菜单
        document.querySelectorAll('select, .el-select, .dropdown').forEach(dropdown => {
          analysis.dropdowns.push({
            tag: dropdown.tagName,
            className: dropdown.className
          });
        });

        // 分析模态框
        document.querySelectorAll('.modal, .el-dialog, .dialog').forEach(modal => {
          analysis.modals.push({
            id: modal.id,
            className: modal.className,
            visible: modal.offsetParent !== null
          });
        });

        return analysis;
      })()
    `;

    return await this.executeScript(script);
  }

  async getMenuItems() {
    const script = `
      (() => {
        const menuItems = [];
        // 尝试多种菜单选择器
        const selectors = [
          '.nav-item',
          '.menu-item',
          '.el-menu-item',
          '[role="menuitem"]',
          '.sidebar a',
          '.navigation a'
        ];

        selectors.forEach(selector => {
          document.querySelectorAll(selector).forEach(item => {
            const text = item.textContent.trim();
            const href = item.href || item.getAttribute('route') || item.getAttribute('to');
            if (text && text.length > 0 && text.length < 50) {
              if (!menuItems.find(m => m.text === text)) {
                menuItems.push({ text, href, selector });
              }
            }
          });
        });

        return menuItems;
      })()
    `;
    return await this.executeScript(script);
  }

  async getClickableElements() {
    const script = `
      (() => {
        const clickables = [];
        const allElements = document.querySelectorAll('*');

        allElements.forEach(el => {
          // 检查是否可点击
          const hasClickHandler = el.onclick !== null;
          const isButton = el.tagName === 'BUTTON';
          const isLink = el.tagName === 'A';
          const hasPointerCursor = window.getComputedStyle(el).cursor === 'pointer';
          const hasClickClass = /click|button|btn/i.test(el.className);

          if (hasClickHandler || isButton || isLink || hasClickClass || hasPointerCursor) {
            const text = el.textContent.trim().substring(0, 50);
            if (text && text.length > 0 && text.length < 100) {
              const rect = el.getBoundingClientRect();
              if (rect.width > 0 && rect.height > 0) {
                clickables.push({
                  tag: el.tagName,
                  text: text,
                  className: el.className,
                  id: el.id,
                  x: Math.round(rect.x),
                  y: Math.round(rect.y),
                  width: Math.round(rect.width),
                  height: Math.round(rect.height)
                });
              }
            }
          }
        });

        // 去重
        const unique = [];
        const seen = new Set();
        clickables.forEach(c => {
          const key = c.text + c.className;
          if (!seen.has(key)) {
            seen.add(key);
            unique.push(c);
          }
        });

        return unique.slice(0, 50); // 限制数量
      })()
    `;
    return await this.executeScript(script);
  }

  async getVueComponents() {
    const script = `
      (() => {
        if (!window.__VUE__ || !window.__VUE__.devtools) {
          return { available: false };
        }

        // 尝试获取Vue组件信息
        const app = document.querySelector('#app').__vueParentComponent;
        return {
          available: true,
          componentName: app?.$options?.name || 'Root',
          route: app?.$route?.path
        };
      })()
    `;
    return await this.executeScript(script);
  }

  async getAPIEndpoints() {
    const script = `
      (() => {
        // 从拦截的请求中获取API端点
        if (window.performance && window.performance.getEntriesByType) {
          const resources = window.performance.getEntriesByType('resource');
          const apiCalls = resources
            .filter(r => r.name.includes('/api/'))
            .map(r => ({
              url: r.name,
              method: 'GET',
              duration: Math.round(r.duration)
            }));
          return apiCalls;
        }
        return [];
      })()
    `;
    return await this.executeScript(script);
  }
}

// 测试任务生成器
class TestTaskGenerator {
  constructor() {
    this.tasks = [];
  }

  generateLoginTasks(analysis) {
    const tasks = [];

    // 登录表单测试
    if (analysis.forms.length > 0) {
      const loginForm = analysis.forms.find(f =>
        f.inputs.some(i => i.placeholder?.includes('用户') || i.name?.includes('user'))
      ) || analysis.forms[0];

      tasks.push({
        id: 'AUTH-001',
        category: 'Authentication',
        priority: 'P0',
        name: '用户登录 - 正常流程',
        description: '使用正确的用户名和密码登录系统',
        preconditions: '用户已注册',
        steps: [
          '打开登录页面',
          '输入用户名: ' + CONFIG.testUser.username,
          '输入密码: ********',
          '点击登录按钮'
        ],
        expectedResult: '登录成功，跳转到Dashboard页面',
        apiEndpoint: '/api/auth/login',
        method: 'POST'
      });

      tasks.push({
        id: 'AUTH-002',
        category: 'Authentication',
        priority: 'P1',
        name: '用户登录 - 错误密码',
        description: '使用错误的密码登录',
        steps: [
          '打开登录页面',
          '输入用户名: ' + CONFIG.testUser.username,
          '输入错误密码',
          '点击登录按钮'
        ],
        expectedResult: '显示"用户名或密码错误"提示'
      });
    }

    return tasks;
  }

  generateMenuTasks(menuItems) {
    const tasks = [];

    menuItems.forEach((item, index) => {
      if (item.href && item.text) {
        tasks.push({
          id: `NAV-${String(index + 1).padStart(3, '0')}`,
          category: 'Navigation',
          priority: 'P1',
          name: `菜单导航 - ${item.text}`,
          description: `点击${item.text}菜单项`,
          steps: [
            '登录系统',
            `点击"${item.text}"菜单`
          ],
          expectedResult: `成功跳转到${item.text}页面`,
          targetUrl: item.href
        });
      }
    });

    return tasks;
  }

  generateButtonTasks(buttons) {
    const tasks = [];
    const uniqueButtons = [];

    // 去重
    buttons.forEach(btn => {
      if (!uniqueButtons.find(b => b.text === btn.text)) {
        uniqueButtons.push(btn);
      }
    });

    uniqueButtons.slice(0, 20).forEach((btn, index) => {
      if (btn.text && !btn.disabled) {
        tasks.push({
          id: `BTN-${String(index + 1).padStart(3, '0')}`,
          category: 'Interaction',
          priority: 'P2',
          name: `按钮点击 - ${btn.text}`,
          description: `点击"${btn.text}"按钮`,
          steps: [
            `定位"${btn.text}"按钮`,
            '点击按钮'
          ],
          expectedResult: '按钮响应正常'
        });
      }
    });

    return tasks;
  }

  generateFormTasks(forms) {
    const tasks = [];

    forms.forEach((form, index) => {
      tasks.push({
        id: `FORM-${String(index + 1).padStart(3, '0')}`,
        category: 'Form',
        priority: 'P1',
        name: `表单提交 - ${form.id}`,
        description: `测试表单${form.id}的提交功能`,
        inputCount: form.inputCount,
        steps: [
          `打开包含${form.id}的页面`,
          ...form.inputs.map(i => `填写${i.type || i.name}字段`),
          '提交表单'
        ],
        expectedResult: '表单提交成功或显示验证错误'
      });
    });

    return tasks;
  }

  generateDashboardTasks(analysis) {
    const tasks = [];

    // 统计卡片测试
    if (analysis.cards.some(c => c.title.includes('总数') || c.title.includes('患者') || c.title.includes('今日'))) {
      tasks.push({
        id: 'DASH-001',
        category: 'Dashboard',
        priority: 'P1',
        name: '统计卡片显示测试',
        description: '验证Dashboard统计卡片正确显示',
        steps: [
          '登录系统',
          '查看Dashboard页面'
        ],
        expectedResult: '所有统计卡片显示正确的数据'
      });
    }

    // 图表测试
    tasks.push({
      id: 'DASH-002',
      category: 'Dashboard',
      priority: 'P2',
      name: '图表渲染测试',
      description: '验证Dashboard图表正确渲染',
      steps: [
        '登录系统',
        '查看图表组件'
      ],
      expectedResult: '图表正常显示，数据可视化正确'
    });

    return tasks;
  }

  generateAPITasks(endpoints) {
    const tasks = [];

    const apiCategories = {
      '/api/auth': '认证',
      '/api/patient': '患者管理',
      '/api/management': '管理服务',
      '/api/questionnaire': '问卷服务',
      '/api/dashboard': '仪表板'
    };

    endpoints.forEach(ep => {
      const category = Object.keys(apiCategories).find(key => ep.url.includes(key));
      tasks.push({
        id: `API-${String(tasks.length + 1).padStart(3, '0')}`,
        category: 'API',
        priority: 'P1',
        name: `API测试 - ${ep.url}`,
        description: `测试${category || ep.url}接口`,
        apiEndpoint: ep.url,
        method: ep.method,
        expectedResult: '返回正确的HTTP状态码和数据'
      });
    });

    return tasks;
  }

  generateResponsiveTasks() {
    return [
      {
        id: 'RESP-001',
        category: 'Responsive',
        priority: 'P2',
        name: '桌面端显示测试 (1920x1080)',
        description: '验证应用在桌面分辨率下正常显示',
        viewport: { width: 1920, height: 1080 },
        expectedResult: '布局正常，无横向滚动条'
      },
      {
        id: 'RESP-002',
        category: 'Responsive',
        priority: 'P2',
        name: '平板端显示测试 (768x1024)',
        description: '验证应用在平板分辨率下正常显示',
        viewport: { width: 768, height: 1024 },
        expectedResult: '布局自适应正常'
      },
      {
        id: 'RESP-003',
        category: 'Responsive',
        priority: 'P2',
        name: '移动端显示测试 (375x667)',
        description: '验证应用在移动端分辨率下正常显示',
        viewport: { width: 375, height: 667 },
        expectedResult: '移动端布局正确，可正常操作'
      }
    ];
  }

  generatePerformanceTasks() {
    return [
      {
        id: 'PERF-001',
        category: 'Performance',
        priority: 'P2',
        name: '页面加载性能测试',
        description: '验证首页加载时间在可接受范围内',
        metric: 'FCP (First Contentful Paint)',
        threshold: '< 2s',
        expectedResult: '首次内容绘制时间小于2秒'
      },
      {
        id: 'PERF-002',
        category: 'Performance',
        priority: 'P2',
        name: 'API响应时间测试',
        description: '验证API响应时间在可接受范围内',
        metric: 'API Response Time',
        threshold: '< 500ms',
        expectedResult: '主要API响应时间小于500ms'
      }
    ];
  }

  generateAccessibilityTasks() {
    return [
      {
        id: 'A11Y-001',
        category: 'Accessibility',
        priority: 'P3',
        name: '键盘导航测试',
        description: '验证可以使用Tab键导航主要功能',
        steps: [
          '使用Tab键在页面元素间导航',
          '使用Enter键激活焦点元素'
        ],
        expectedResult: '所有交互元素可通过键盘访问'
      },
      {
        id: 'A11Y-002',
        category: 'Accessibility',
        priority: 'P3',
        name: '屏幕阅读器兼容性测试',
        description: '验证页面对屏幕阅读器友好',
        expectedResult: '正确设置aria标签和alt属性'
      }
    ];
  }

  generateErrorHandlingTasks() {
    return [
      {
        id: 'ERROR-001',
        category: 'ErrorHandling',
        priority: 'P1',
        name: '网络错误处理测试',
        description: '模拟网络断开时的行为',
        steps: [
          '断开网络连接',
          '执行需要API的操作'
        ],
        expectedResult: '显示友好的错误提示'
      },
      {
        id: 'ERROR-002',
        category: 'ErrorHandling',
        priority: 'P1',
        name: '服务器错误处理测试',
        description: '模拟服务器500错误',
        steps: [
          '使API返回500错误',
          '观察错误处理'
        ],
        expectedResult: '正确处理并显示错误信息'
      }
    ];
  }
}

// 主执行函数
async function generateTestTasks() {
  let client;

  try {
    console.log('='.repeat(60));
    console.log('使用 Chrome DevTools Protocol 生成测试任务');
    console.log('='.repeat(60));

    // 连接到Chrome
    client = await CDP({ port: CONFIG.chromePort });

    const { Page, Runtime, Network, DOM } = client;

    // 启用必要的域
    await Page.enable();
    await Runtime.enable();
    await Network.enable();
    await DOM.enable();

    const analyzer = new ElementAnalyzer(Runtime);
    const generator = new TestTaskGenerator();

    // 1. 分析登录页面
    console.log('\n【1/5】分析登录页面...');
    await Page.navigate({ url: `${CONFIG.frontendUrl}/login` });
    await new Promise(r => setTimeout(r, 3000));

    const loginAnalysis = await analyzer.analyzePageStructure();
    console.log(`  发现 ${loginAnalysis.forms.length} 个表单`);
    console.log(`  发现 ${loginAnalysis.buttons.length} 个按钮`);
    console.log(`  发现 ${loginAnalysis.inputs.length} 个输入框`);

    const loginTasks = generator.generateLoginTasks(loginAnalysis);
    testTasks.categories.push({
      name: 'Authentication',
      tasks: loginTasks
    });

    // 2. 登录并分析Dashboard
    console.log('\n【2/5】登录并分析Dashboard...');
    await Runtime.evaluate({
      expression: `
        (() => {
          const userInput = document.querySelector('input[placeholder*="用户名"], input[placeholder*="username"], input[name="username"]');
          const passInput = document.querySelector('input[type="password"]');
          const loginBtn = document.querySelector('button:has-text("登录"), .login-btn, button[type="submit"]');

          if (userInput) {
            userInput.value = '${CONFIG.testUser.username}';
            userInput.dispatchEvent(new Event('input', { bubbles: true }));
          }
          if (passInput) {
            passInput.value = '${CONFIG.testUser.password}';
            passInput.dispatchEvent(new Event('input', { bubbles: true }));
          }
          if (loginBtn) {
            loginBtn.click();
          }
          return { clicked: true };
        })()
      `
    });

    await new Promise(r => setTimeout(r, 5000));

    // 3. 分析主页面
    console.log('\n【3/5】分析主页面结构...');
    const mainAnalysis = await analyzer.analyzePageStructure();
    console.log(`  当前URL: ${mainAnalysis.url}`);
    console.log(`  发现 ${mainAnalysis.cards.length} 个卡片`);
    console.log(`  发现 ${mainAnalysis.tables.length} 个表格`);
    console.log(`  发现 ${mainAnalysis.buttons.length} 个按钮`);

    // 获取菜单项
    const menuItems = await analyzer.getMenuItems();
    console.log(`  发现 ${menuItems.length} 个菜单项`);

    // 生成各类测试任务
    testTasks.categories.push({
      name: 'Navigation',
      tasks: generator.generateMenuTasks(menuItems)
    });

    testTasks.categories.push({
      name: 'Dashboard',
      tasks: generator.generateDashboardTasks(mainAnalysis)
    });

    // 4. 分析可点击元素
    console.log('\n【4/5】分析可交互元素...');
    const clickables = await analyzer.getClickableElements();
    console.log(`  发现 ${clickables.length} 个可点击元素`);

    testTasks.categories.push({
      name: 'Interaction',
      tasks: generator.generateButtonTasks(mainAnalysis.buttons)
    });

    // 5. 生成其他类别任务
    console.log('\n【5/5】生成其他测试类别...');

    testTasks.categories.push({
      name: 'Responsive',
      tasks: generator.generateResponsiveTasks()
    });

    testTasks.categories.push({
      name: 'Performance',
      tasks: generator.generatePerformanceTasks()
    });

    testTasks.categories.push({
      name: 'Accessibility',
      tasks: generator.generateAccessibilityTasks()
    });

    testTasks.categories.push({
      name: 'ErrorHandling',
      tasks: generator.generateErrorHandlingTasks()
    });

    // 统计任务数量
    const totalTasks = testTasks.categories.reduce((sum, cat) => sum + cat.tasks.length, 0);
    const priorityStats = { P0: 0, P1: 0, P2: 0, P3: 0 };

    testTasks.categories.forEach(cat => {
      cat.tasks.forEach(task => {
        if (priorityStats[task.priority] !== undefined) {
          priorityStats[task.priority]++;
        }
      });
    });

    // 保存结果 - 所有任务保存到tasks文件夹
    const tasksDir = __dirname; // tasks文件夹
    if (!fs.existsSync(tasksDir)) {
      fs.mkdirSync(tasksDir, { recursive: true });
    }

    const outputPath = path.join(tasksDir, 'test-tasks-generated.json');
    fs.writeFileSync(outputPath, JSON.stringify(testTasks, null, 2));

    // 生成Markdown报告
    const markdownPath = path.join(tasksDir, 'test-tasks-generated-report.md');
    fs.writeFileSync(markdownPath, generateMarkdownReport(testTasks, totalTasks, priorityStats, {
      login: loginAnalysis,
      main: mainAnalysis,
      menuItems: menuItems
    }));

    console.log('\n' + '='.repeat(60));
    console.log('测试任务生成完成');
    console.log('='.repeat(60));
    console.log(`总任务数: ${totalTasks}`);
    console.log(`  P0 (高优先级): ${priorityStats.P0}`);
    console.log(`  P1 (重要): ${priorityStats.P1}`);
    console.log(`  P2 (中等): ${priorityStats.P2}`);
    console.log(`  P3 (低): ${priorityStats.P3}`);
    console.log(`\n结果已保存:`);
    console.log(`  JSON: ${outputPath}`);
    console.log(`  Markdown: ${markdownPath}`);

    return testTasks;

  } catch (error) {
    console.error('生成测试任务时出错:', error.message);
    throw error;
  } finally {
    if (client) {
      await client.close();
    }
  }
}

// 生成Markdown报告
function generateMarkdownReport(testTasks, totalTasks, priorityStats, analysisData) {
  let md = `# 健康管理系统 - 自动化测试任务列表

**生成时间**: ${testTasks.metadata.generatedAt}
**应用名称**: ${testTasks.metadata.appName}
**总任务数**: ${totalTasks}

## 任务优先级分布

| 优先级 | 数量 | 说明 |
|--------|------|------|
| P0 | ${priorityStats.P0} | 核心功能，必须测试 |
| P1 | ${priorityStats.P1} | 重要功能，应该测试 |
| P2 | ${priorityStats.P2} | 一般功能，建议测试 |
| P3 | ${priorityStats.P3} | 可选功能 |

## 应用分析结果

### 登录页面
- 表单数量: ${analysisData.login.forms.length}
- 按钮数量: ${analysisData.login.buttons.length}
- 输入框数量: ${analysisData.login.inputs.length}

### 主页面
- 当前URL: ${analysisData.main.url}
- 卡片数量: ${analysisData.main.cards.length}
- 表格数量: ${analysisData.main.tables.length}
- 按钮数量: ${analysisData.main.buttons.length}

### 菜单项 (${analysisData.menuItems.length})
`;

  analysisData.menuItems.slice(0, 10).forEach((item, i) => {
    md += `${i + 1}. ${item.text} → ${item.href || 'N/A'}\n`;
  });

  md += `\n## 测试任务明细\n\n`;

  testTasks.categories.forEach(category => {
    md += `### ${category.name} (${category.tasks.length}个任务)\n\n`;

    category.tasks.forEach(task => {
      md += `#### ${task.id}: ${task.name}\n`;
      md += `- **优先级**: ${task.priority}\n`;
      md += `- **描述**: ${task.description}\n`;

      if (task.steps && task.steps.length > 0) {
        md += `- **测试步骤**:\n`;
        task.steps.forEach(step => {
          md += `  1. ${step}\n`;
        });
      }

      if (task.expectedResult) {
        md += `- **预期结果**: ${task.expectedResult}\n`;
      }

      if (task.apiEndpoint) {
        md += `- **API端点**: \`${task.method || 'GET'} ${task.apiEndpoint}\`\n`;
      }

      if (task.viewport) {
        md += `- **视口**: ${task.viewport.width}x${task.viewport.height}\n`;
      }

      md += `\n`;
    });

    md += `\n---\n\n`;
  });

  md += `## 测试执行建议

### 第一阶段 (P0)
1. 执行所有P0优先级任务
2. 重点验证用户认证和核心业务流程

### 第二阶段 (P1)
1. 执行所有P1优先级任务
2. 验证各模块主要功能

### 第三阶段 (P2)
1. 执行P2优先级任务
2. 验证响应式设计和性能

### 第四阶段 (P3)
1. 执行P3优先级任务
2. 验证可访问性等非功能需求

## 自动化测试覆盖建议

以下任务建议优先实现自动化：

1. **认证测试**: 用户登录流程
2. **导航测试**: 各菜单项跳转
3. **表单测试**: 关键表单提交
4. **API测试**: 主要API端点验证
`;

  return md;
}

// 运行
generateTestTasks().catch(console.error);

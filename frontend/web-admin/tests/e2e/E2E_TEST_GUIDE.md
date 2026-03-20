# E2E测试文档

## 概述

本项目的端到端（E2E）测试使用Playwright框架，覆盖以下测试场景：

- 用户认证流程
- 专病管理流程
- 数据CRUD操作
- 表单验证
- 页面导航

## 测试结构

```
tests/e2e/
├── auth/                           # 认证测试
│   ├── login.spec.ts               # 登录测试
│   ├── register.spec.ts            # 注册测试
│   ├── change-password.spec.ts     # 修改密码测试
│   └── auth-flow.spec.ts           # 完整认证流程测试
├── chronic-disease/                # 慢性病/专病测试
│   ├── chronic-disease-list.spec.ts # 专病列表测试
│   └── chronic-disease-crud.spec.ts # 专病CRUD测试
├── forms/                          # 表单验证测试
│   └── form-validation.spec.ts     # 表单验证测试
├── navigation/                     # 导航测试
│   └── navigation.spec.ts          # 页面导航测试
├── patients/                       # 患者管理测试
│   └── patient-management.spec.ts  # 患者管理测试
├── pages/                          # 页面对象模型(POM)
│   ├── BasePage.ts                 # 基础页面
│   ├── LoginPage.ts                # 登录页
│   ├── RegisterPage.ts             # 注册页
│   ├── ChangePasswordPage.ts       # 修改密码页
│   ├── DashboardPage.ts            # 仪表盘页
│   ├── ChronicDiseasePage.ts       # 专病页
│   └── index.ts                    # 导出文件
└── utils/                          # 工具函数
    ├── helpers.ts                  # 辅助函数
    └── test-constants.ts           # 测试常量
```

## 运行测试

### 前置条件

1. 安装依赖：
```bash
npm install
```

2. 安装Playwright浏览器：
```bash
npx playwright install
```

3. 启动开发服务器：
```bash
npm run dev
```

### 运行所有E2E测试

```bash
npm run test:e2e
```

### 运行特定测试

```bash
# 运行认证测试
npm run test:e2e:auth

# 运行慢性病测试
npm run test:e2e:chronic

# 运行表单验证测试
npm run test:e2e:forms

# 运行导航测试
npm run test:e2e:navigation
```

### 运行特定文件

```bash
npx playwright test tests/e2e/auth/login.spec.ts
```

### 运行模式

```bash
# UI模式
npm run test:e2e:ui

# 调试模式
npm run test:e2e:debug

# 有头模式（显示浏览器）
npm run test:e2e:headed
```

### 查看测试报告

```bash
npm run test:e2e:report
```

## 测试覆盖范围

### 1. 用户认证流程

| 测试场景 | 文件 | 状态 |
|---------|------|------|
| 登录表单显示 | login.spec.ts | ✅ |
| 空表单验证 | login.spec.ts | ✅ |
| 错误凭据验证 | login.spec.ts | ✅ |
| 成功登录 | login.spec.ts | ✅ |
| 记住密码 | login.spec.ts | ✅ |
| 退出登录 | login.spec.ts | ✅ |
| 注册表单 | register.spec.ts | ✅ |
| 密码修改 | change-password.spec.ts | ✅ |
| 认证流程 | auth-flow.spec.ts | ✅ |

### 2. 专病管理流程

| 测试场景 | 文件 | 状态 |
|---------|------|------|
| 专病配置列表 | chronic-disease-list.spec.ts | ✅ |
| 组件库管理 | chronic-disease-list.spec.ts | ✅ |
| 13种专病页面 | chronic-disease-list.spec.ts | ✅ |
| 专病CRUD | chronic-disease-crud.spec.ts | ✅ |
| 批量操作 | chronic-disease-crud.spec.ts | ✅ |

### 3. 数据CRUD操作

| 测试场景 | 文件 | 状态 |
|---------|------|------|
| 数据查询 | chronic-disease-crud.spec.ts | ✅ |
| 数据新增 | chronic-disease-crud.spec.ts | ✅ |
| 数据更新 | chronic-disease-crud.spec.ts | ✅ |
| 数据删除 | chronic-disease-crud.spec.ts | ✅ |
| 患者管理 | patient-management.spec.ts | ✅ |

### 4. 表单验证

| 测试场景 | 文件 | 状态 |
|---------|------|------|
| 必填字段验证 | form-validation.spec.ts | ✅ |
| 身份证格式验证 | form-validation.spec.ts | ✅ |
| 手机号格式验证 | form-validation.spec.ts | ✅ |
| 邮箱格式验证 | form-validation.spec.ts | ✅ |
| 边界条件测试 | form-validation.spec.ts | ✅ |
| 错误提示显示 | form-validation.spec.ts | ✅ |

## Page Object Model (POM)

本项目使用Page Object Model设计模式，提高测试的可维护性和可读性。

### 示例：LoginPage

```typescript
import { LoginPage } from '../pages/LoginPage'

test('登录测试', async ({ page }) => {
  const loginPage = new LoginPage(page)
  await loginPage.goto()
  await loginPage.loginAndWait('admin', 'admin123')
})
```

## 测试常量

测试常量定义在 `utils/test-constants.ts`：

```typescript
// 测试账号
export const TEST_ACCOUNTS = {
  admin: { username: 'admin', password: 'admin123' },
  // ...
}

// 13种专病
export const CHRONIC_DISEASES = [
  { code: 'stroke', name: '脑卒中', path: '/chronic-disease/stroke' },
  // ...
]
```

## CI/CD集成

### GitHub Actions示例

```yaml
name: E2E Tests
on: [push, pull_request]
jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - uses: actions/setup-node@v3
        with:
          node-version: '18'
      - run: npm ci
      - run: npx playwright install --with-deps
      - run: npm run build
      - run: npm run test:e2e
      - uses: actions/upload-artifact@v3
        if: always()
        with:
          name: playwright-report
          path: test-results/
```

## 最佳实践

1. **使用POM模式**：将页面逻辑封装在Page Object中
2. **独立测试**：每个测试应该独立，不依赖其他测试
3. **清晰的断言**：使用明确的断言描述预期结果
4. **适当的等待**：使用Playwright的自动等待机制
5. **测试数据管理**：使用工具函数生成测试数据
6. **错误处理**：处理可能出现的异常情况

## 故障排除

### 测试超时

增加超时时间：
```typescript
test('测试', async ({ page }) => {
  // ...
}, { timeout: 60000 })
```

### 元素找不到

1. 检查选择器是否正确
2. 等待元素出现：`await page.waitForSelector('.element')`
3. 使用更具体的选择器

### 测试不稳定

1. 添加适当的等待
2. 使用`test.slow()`标记慢测试
3. 检查网络请求

## 维护指南

1. **新增页面**：创建对应的Page Object
2. **新增功能**：添加对应的测试用例
3. **修改功能**：更新相关测试
4. **定期清理**：删除过时的测试

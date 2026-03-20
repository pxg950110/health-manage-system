/**
 * E2E测试全局配置
 */
import { test as base } from '@playwright/test'

// 扩展测试配置
export const test = base.extend({
  // 自定义测试夹具
  page: async ({ page }, use) => {
    // 设置默认超时
    page.setDefaultTimeout(10000)
    page.setDefaultNavigationTimeout(30000)
    
    // 添加控制台日志监听
    page.on('console', msg => {
      if (msg.type() === 'error') {
        console.log(`Browser console error: ${msg.text()}`)
      }
    })
    
    // 添加页面错误监听
    page.on('pageerror', error => {
      console.log(`Page error: ${error.message}`)
    })
    
    await use(page)
  }
})

export { expect } from '@playwright/test'

// 测试数据生成器
export const TestDataGenerator = {
  /**
   * 生成随机患者数据
   */
  generatePatient() {
    const timestamp = Date.now()
    const random = Math.floor(Math.random() * 10000)
    return {
      name: `测试患者${timestamp}`,
      idCard: `110101${new Date().toISOString().slice(0, 10).replace(/-/g, '')}${random.toString().padStart(4, '0')}`,
      phone: `138${random.toString().padStart(8, '0')}`,
      gender: Math.random() > 0.5 ? '男' : '女',
      age: Math.floor(Math.random() * 60) + 18
    }
  },

  /**
   * 生成随机用户数据
   */
  generateUser() {
    const timestamp = Date.now()
    return {
      username: `testuser_${timestamp}`,
      password: 'Test123456!',
      realName: `测试用户${timestamp}`,
      email: `test${timestamp}@example.com`,
      phone: `139${Math.floor(Math.random() * 100000000).toString().padStart(8, '0')}`
    }
  },

  /**
   * 生成随机随访数据
   */
  generateFollowUp() {
    const today = new Date()
    return {
      date: today.toISOString().slice(0, 10),
      type: ['门诊随访', '电话随访', '家庭随访'][Math.floor(Math.random() * 3)],
      content: `随访内容_${Date.now()}`,
      nextDate: new Date(today.getTime() + 30 * 24 * 60 * 60 * 1000).toISOString().slice(0, 10)
    }
  }
}

// 测试工具函数
export const TestUtils = {
  /**
   * 等待API响应
   */
  async waitForAPI(page: any, urlPattern: string | RegExp, timeout = 10000) {
    return page.waitForResponse(
      (response: any) => response.url().match(urlPattern) !== null,
      { timeout }
    )
  },

  /**
   * 模拟API响应
   */
  async mockAPI(page: any, urlPattern: string | RegExp, response: any, status = 200) {
    await page.route(urlPattern, (route: any) => {
      route.fulfill({
        status,
        contentType: 'application/json',
        body: JSON.stringify(response)
      })
    })
  },

  /**
   * 清除所有Mock
   */
  async clearMocks(page: any) {
    await page.unrouteAll({ behavior: 'ignoreErrors' })
  },

  /**
   * 获取元素文本
   */
  async getElementText(page: any, selector: string) {
    const element = page.locator(selector)
    if (await element.isVisible()) {
      return element.textContent()
    }
    return null
  },

  /**
   * 检查元素是否存在
   */
  async elementExists(page: any, selector: string) {
    const count = await page.locator(selector).count()
    return count > 0
  },

  /**
   * 等待Toast消息
   */
  async waitForToast(page: any, type: 'success' | 'error' | 'warning' | 'info' = 'success', timeout = 5000) {
    return page.locator(`.el-message--${type}`).waitFor({ state: 'visible', timeout })
  },

  /**
   * 关闭所有对话框
   */
  async closeAllDialogs(page: any) {
    const dialogs = page.locator('.el-dialog, .el-drawer')
    const count = await dialogs.count()
    
    for (let i = 0; i < count; i++) {
      const closeButton = page.locator('.el-dialog__close, .el-drawer__close-btn').first()
      if (await closeButton.isVisible()) {
        await closeButton.click()
        await page.waitForTimeout(300)
      }
    }
  }
}

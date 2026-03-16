/**
 * i18n 配置
 */
import { createI18n } from 'vue-i18n'
import zhCN from './zh-CN'
import zhCNPatch from './zh-CN-patch'
import enUS from './en-US'

// 合并中文语言包和补丁
const zhCNMerged = {
  ...zhCN,
  ...zhCNPatch
}

// 支持的语言列表
export const supportLanguages = [
  { label: '简体中文', value: 'zh-CN' },
  { label: 'English', value: 'en-US' },
]

// 获取浏览器语言或默认语言
function getBrowserLanguage(): string {
  const savedLang = localStorage.getItem('language')
  if (savedLang && supportLanguages.some(lang => lang.value === savedLang)) {
    return savedLang
  }

  const browserLang = navigator.language
  if (browserLang.startsWith('zh')) {
    return 'zh-CN'
  }
  return 'en-US'
}

// 创建 i18n 实例
const i18n = createI18n({
  legacy: false, // 使用 Composition API 模式
  locale: getBrowserLanguage(),
  fallbackLocale: 'en-US',
  messages: {
    'zh-CN': zhCNMerged,
    'en-US': enUS,
    'en': enUS, // 添加 en 别名以消除警告
  },
})

// 切换语言
export function setLanguage(locale: string) {
  if (supportLanguages.some(lang => lang.value === locale)) {
    i18n.global.locale.value = locale
    localStorage.setItem('language', locale)
    document.documentElement.lang = locale
  }
}

// 获取当前语言
export function getLanguage(): string {
  return i18n.global.locale.value
}

// 导出 i18n 实例
export default i18n

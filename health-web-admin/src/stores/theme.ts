import { defineStore } from 'pinia'
import { ref, watch, computed } from 'vue'

export type ThemeMode = 'light' | 'dark' | 'auto'

export const useThemeStore = defineStore('theme', () => {
  // 当前主题模式
  const mode = ref<ThemeMode>((localStorage.getItem('theme-mode') as ThemeMode) || 'auto')

  // 实际应用的主题（auto模式下根据系统设置决定）
  const currentTheme = ref<'light' | 'dark'>('light')

  // 颜色配置 - 亮色主题
  const lightColors = {
    // 主色调 - 医疗绿
    primary: '#10B981',
    primaryLight: '#34D399',
    primaryDark: '#059669',
    primaryBg: '#D1FAE5',

    // 中性色
    bgPage: '#F8FAFC',
    bgPrimary: '#FFFFFF',
    bgSecondary: '#F8FAFC',
    bgTertiary: '#F1F5F9',
    bgElevated: '#FFFFFF',

    // Layout 特定
    sidebarBg: 'linear-gradient(180deg, #1a1f36 0%, #252d4a 100%)',
    headerBg: 'rgba(255, 255, 255, 0.95)',
    popoverBg: '#252d4a',

    // 文字颜色
    textPrimary: '#0F172A',
    textSecondary: '#475569',
    textTertiary: '#94A3B8',
    textDisabled: '#CBD5E1',

    // 边框
    borderLight: '#E2E8F0',
    borderMedium: '#CBD5E1',

    // 功能色
    success: '#10B981',
    warning: '#F59E0B',
    danger: '#EF4444',
    info: '#3B82F6',
  }

  // 颜色配置 - 暗色主题
  const darkColors = {
    // 主色调 - 医疗绿
    primary: '#10B981',
    primaryLight: '#34D399',
    primaryDark: '#059669',
    primaryBg: 'rgba(16, 185, 129, 0.15)',

    // 中性色
    bgPage: '#0F172A',
    bgPrimary: '#0F172A',
    bgSecondary: '#1E293B',
    bgTertiary: '#334155',
    bgElevated: '#1E293B',

    // Layout 特定
    sidebarBg: 'linear-gradient(180deg, #0f172a 0%, #1e293b 100%)',
    headerBg: 'rgba(15, 23, 42, 0.95)',
    popoverBg: '#1e293b',

    // 文字颜色
    textPrimary: '#F1F5F9',
    textSecondary: '#CBD5E1',
    textTertiary: '#64748B',
    textDisabled: '#475569',

    // 边框
    borderLight: 'rgba(255, 255, 255, 0.1)',
    borderMedium: 'rgba(255, 255, 255, 0.15)',

    // 功能色
    success: '#10B981',
    warning: '#F59E0B',
    danger: '#EF4444',
    info: '#3B82F6',
  }

  // 获取当前颜色配置
  const colors = computed(() => currentTheme.value === 'dark' ? darkColors : lightColors)

  // 检测系统主题偏好
  const getSystemTheme = (): 'light' | 'dark' => {
    if (window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches) {
      return 'dark'
    }
    return 'light'
  }

  // 更新实际应用的主题
  const updateCurrentTheme = () => {
    if (mode.value === 'auto') {
      currentTheme.value = getSystemTheme()
    } else {
      currentTheme.value = mode.value
    }
    applyTheme()
  }

  // 应用主题到DOM
  const applyTheme = () => {
    const root = document.documentElement
    const c = currentTheme.value === 'dark' ? darkColors : lightColors

    // 设置CSS变量
    root.style.setProperty('--color-primary', c.primary)
    root.style.setProperty('--color-primary-light', c.primaryLight)
    root.style.setProperty('--color-primary-dark', c.primaryDark)
    root.style.setProperty('--color-primary-bg', c.primaryBg)

    root.style.setProperty('--color-bg-page', c.bgPage)
    root.style.setProperty('--color-bg-primary', c.bgPrimary)
    root.style.setProperty('--color-bg-secondary', c.bgSecondary)
    root.style.setProperty('--color-bg-tertiary', c.bgTertiary)
    root.style.setProperty('--color-bg-elevated', c.bgElevated)

    root.style.setProperty('--color-text-primary', c.textPrimary)
    root.style.setProperty('--color-text-secondary', c.textSecondary)
    root.style.setProperty('--color-text-tertiary', c.textTertiary)
    root.style.setProperty('--color-text-disabled', c.textDisabled)

    root.style.setProperty('--color-border-light', c.borderLight)
    root.style.setProperty('--color-border-medium', c.borderMedium)

    root.style.setProperty('--color-success', c.success)
    root.style.setProperty('--color-warning', c.warning)
    root.style.setProperty('--color-danger', c.danger)
    root.style.setProperty('--color-info', c.info)

    // Layout 特定变量
    root.style.setProperty('--sidebar-bg', c.sidebarBg)
    root.style.setProperty('--header-bg', c.headerBg)
    root.style.setProperty('--popover-bg', c.popoverBg)

    // 设置data-theme属性用于CSS选择器
    root.setAttribute('data-theme', currentTheme.value)

    // 更新Element Plus主题
    updateElementPlusTheme()
  }

  // 更新Element Plus主题变量
  const updateElementPlusTheme = () => {
    const isDark = currentTheme.value === 'dark'

    // Element Plus CSS变量
    const root = document.documentElement
    if (isDark) {
      root.style.setProperty('--el-bg-color', '#1E293B')
      root.style.setProperty('--el-bg-color-page', '#0F172A')
      root.style.setProperty('--el-bg-color-overlay', '#1E293B')
      root.style.setProperty('--el-text-color-primary', '#F1F5F9')
      root.style.setProperty('--el-text-color-regular', '#CBD5E1')
      root.style.setProperty('--el-text-color-secondary', '#94A3B8')
      root.style.setProperty('--el-text-color-placeholder', '#64748B')
      root.style.setProperty('--el-text-color-disabled', '#475569')
      root.style.setProperty('--el-border-color', 'rgba(255, 255, 255, 0.1)')
      root.style.setProperty('--el-border-color-light', 'rgba(255, 255, 255, 0.08)')
      root.style.setProperty('--el-border-color-lighter', 'rgba(255, 255, 255, 0.05)')
      root.style.setProperty('--el-border-color-extra-light', 'rgba(255, 255, 255, 0.03)')
      root.style.setProperty('--el-border-color-dark', 'rgba(255, 255, 255, 0.15)')
      root.style.setProperty('--el-border-color-darker', 'rgba(255, 255, 255, 0.2)')
      root.style.setProperty('--el-fill-color', 'rgba(255, 255, 255, 0.08)')
      root.style.setProperty('--el-fill-color-light', 'rgba(255, 255, 255, 0.05)')
      root.style.setProperty('--el-fill-color-lighter', 'rgba(255, 255, 255, 0.03)')
      root.style.setProperty('--el-fill-color-extra-light', 'rgba(255, 255, 255, 0.01)')
      root.style.setProperty('--el-fill-color-dark', 'rgba(0, 0, 0, 0.2)')
      root.style.setProperty('--el-fill-color-darker', 'rgba(0, 0, 0, 0.3)')
      root.style.setProperty('--el-box-shadow', '0 12px 32px 4px rgba(0, 0, 0, 0.36)')
      root.style.setProperty('--el-box-shadow-light', '0 0 12px rgba(0, 0, 0, 0.72)')
      root.style.setProperty('--el-box-shadow-lighter', '0 0 6px rgba(0, 0, 0, 0.54)')
      root.style.setProperty('--el-box-shadow-dark', '0 16px 48px 16px rgba(0, 0, 0, 0.72)')
      root.style.setProperty('--el-bg-color-dark', '#1E293B')
    } else {
      root.style.setProperty('--el-bg-color', '#FFFFFF')
      root.style.setProperty('--el-bg-color-page', '#F8FAFC')
      root.style.setProperty('--el-bg-color-overlay', '#FFFFFF')
      root.style.setProperty('--el-text-color-primary', '#0F172A')
      root.style.setProperty('--el-text-color-regular', '#475569')
      root.style.setProperty('--el-text-color-secondary', '#94A3B8')
      root.style.setProperty('--el-text-color-placeholder', '#CBD5E1')
      root.style.setProperty('--el-text-color-disabled', '#E2E8F0')
      root.style.setProperty('--el-border-color', '#E2E8F0')
      root.style.setProperty('--el-border-color-light', '#E2E8F0')
      root.style.setProperty('--el-border-color-lighter', '#EDF2F7')
      root.style.setProperty('--el-border-color-extra-light', '#F1F5F9')
      root.style.setProperty('--el-border-color-dark', '#CBD5E1')
      root.style.setProperty('--el-border-color-darker', '#94A3B8')
      root.style.setProperty('--el-fill-color', '#F8FAFC')
      root.style.setProperty('--el-fill-color-light', '#F1F5F9')
      root.style.setProperty('--el-fill-color-lighter', '#F8FAFC')
      root.style.setProperty('--el-fill-color-extra-light', '#F8FAFC')
      root.style.setProperty('--el-fill-color-dark', '#E2E8F0')
      root.style.setProperty('--el-fill-color-darker', '#CBD5E1')
      root.style.setProperty('--el-box-shadow', '0 12px 32px 4px rgba(0, 0, 0, 0.08)')
      root.style.setProperty('--el-box-shadow-light', '0 0 12px rgba(0, 0, 0, 0.12)')
      root.style.setProperty('--el-box-shadow-lighter', '0 0 6px rgba(0, 0, 0, 0.08)')
      root.style.setProperty('--el-box-shadow-dark', '0 16px 48px 16px rgba(0, 0, 0, 0.16)')
      root.style.setProperty('--el-bg-color-dark', '#F8FAFC')
    }
  }

  // 切换主题模式
  const setTheme = (newMode: ThemeMode) => {
    mode.value = newMode
    localStorage.setItem('theme-mode', newMode)
    updateCurrentTheme()
  }

  // 切换到下一个主题
  const toggleTheme = () => {
    const modes: ThemeMode[] = ['light', 'dark', 'auto']
    const currentIndex = modes.indexOf(mode.value)
    const nextIndex = (currentIndex + 1) % modes.length
    setTheme(modes[nextIndex])
  }

  // 初始化
  const init = () => {
    // 监听系统主题变化
    const mediaQuery = window.matchMedia('(prefers-color-scheme: dark)')
    mediaQuery.addEventListener('change', () => {
      if (mode.value === 'auto') {
        updateCurrentTheme()
      }
    })

    // 应用初始主题
    updateCurrentTheme()
  }

  return {
    mode,
    currentTheme,
    colors,
    setTheme,
    toggleTheme,
    init
  }
}, {
  persist: {
    key: 'health-theme',
    paths: ['mode']
  }
})

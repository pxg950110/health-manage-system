import { defineStore } from 'pinia'
import { ref } from 'vue'

export interface AppSettings {
  theme: 'light' | 'dark'
  sidebarCollapsed: boolean
  showTagsView: boolean
  showBreadcrumb: boolean
  language: 'zh-CN' | 'en-US'
}

export const useAppStore = defineStore('app', () => {
  const settings = ref<AppSettings>({
    theme: 'light',
    sidebarCollapsed: false,
    showTagsView: true,
    showBreadcrumb: true,
    language: 'zh-CN'
  })

  function toggleSidebar() {
    settings.value.sidebarCollapsed = !settings.value.sidebarCollapsed
  }

  function setTheme(theme: 'light' | 'dark') {
    settings.value.theme = theme
    document.documentElement.className = theme
  }

  function setLanguage(lang: 'zh-CN' | 'en-US') {
    settings.value.language = lang
  }

  return {
    settings,
    toggleSidebar,
    setTheme,
    setLanguage
  }
})

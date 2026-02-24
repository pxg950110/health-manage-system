import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { RouteLocationNormalized } from 'vue-router'

export interface TabItem {
  path: string
  name: string
  title: string
  icon?: string
  closable: boolean
  query?: Record<string, string>
}

export const useTabsStore = defineStore('tabs', () => {
  const tabs = ref<TabItem[]>([])
  const activeTabPath = ref<string>('/')

  const homeTab: TabItem = {
    path: '/',
    name: 'Dashboard',
    title: 'nav.dashboard',
    icon: 'HomeFilled',
    closable: false
  }

  const currentTab = computed(() => {
    return tabs.value.find(tab => tab.path === activeTabPath.value) || homeTab
  })

  function initTabs() {
    if (tabs.value.length === 0) {
      tabs.value = [homeTab]
      activeTabPath.value = '/'
    }
  }

  function addTab(route: RouteLocationNormalized, title: string, icon?: string) {
    const path = route.path
    const existingTab = tabs.value.find(tab => tab.path === path)
    
    if (existingTab) {
      activeTabPath.value = path
      return
    }

    const newTab: TabItem = {
      path,
      name: route.name as string,
      title,
      icon,
      closable: path !== '/',
      query: route.query as Record<string, string>
    }

    tabs.value.push(newTab)
    activeTabPath.value = path
  }

  function closeTab(path: string) {
    const index = tabs.value.findIndex(tab => tab.path === path)
    if (index === -1) return null

    const tab = tabs.value[index]
    if (!tab.closable) return null

    tabs.value.splice(index, 1)

    if (activeTabPath.value === path) {
      const newActiveIndex = Math.min(index, tabs.value.length - 1)
      activeTabPath.value = tabs.value[newActiveIndex]?.path || '/'
    }

    return activeTabPath.value
  }

  function closeOtherTabs(path: string) {
    tabs.value = tabs.value.filter(tab => tab.path === path || !tab.closable)
    activeTabPath.value = path
  }

  function closeAllTabs() {
    tabs.value = [homeTab]
    activeTabPath.value = '/'
    return '/'
  }

  function closeRightTabs(path: string) {
    const index = tabs.value.findIndex(tab => tab.path === path)
    if (index === -1) return

    tabs.value = tabs.value.filter((tab, i) => i <= index || !tab.closable)
  }

  function setActiveTab(path: string) {
    activeTabPath.value = path
  }

  function updateTabTitle(path: string, title: string) {
    const tab = tabs.value.find(t => t.path === path)
    if (tab) {
      tab.title = title
    }
  }

  return {
    tabs,
    activeTabPath,
    currentTab,
    initTabs,
    addTab,
    closeTab,
    closeOtherTabs,
    closeAllTabs,
    closeRightTabs,
    setActiveTab,
    updateTabTitle
  }
}, {
  persist: {
    key: 'health-tabs',
    storage: localStorage,
    pick: ['tabs', 'activeTabPath']
  }
})

import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { RouteLocationNormalized } from 'vue-router'

export interface TabItem {
  path: string
  name: string
  title: string
  icon?: string
  closable: boolean
  pinned: boolean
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
    closable: false,
    pinned: true
  }

  const currentTab = computed(() => {
    return tabs.value.find(tab => tab.path === activeTabPath.value) || homeTab
  })

  async function initTabs() {
    const MAX_TABS = 15

    // 每次初始化时清除旧标签，只保留首页，防止堆积
    if (tabs.value.length === 0 || tabs.value.some(t => t.title === 'common.appName' || t.title === 'nav.dashboard')) {
      tabs.value = [homeTab]
      activeTabPath.value = '/'
    } else {
      // Limit max tab count
      if (tabs.value.length > MAX_TABS) {
        const nonClosable = tabs.value.filter(t => !t.closable)
        const closable = tabs.value.filter(t => t.closable)
        const keepClosable = closable.slice(-(MAX_TABS - nonClosable.length))
        tabs.value = [...nonClosable, ...keepClosable]
      }

      // 检查activeTabPath是否指向有效的tab
      const activeExists = tabs.value.find(t => t.path === activeTabPath.value)
      if (!activeExists) {
        activeTabPath.value = tabs.value[0]?.path || '/'
      }

      // Ensure backward compat: each tab has pinned field
      tabs.value = tabs.value.map(tab => ({
        ...tab,
        pinned: tab.pinned ?? (tab.path === '/')
      }))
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
      pinned: false,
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

  function togglePin(path: string) {
    const tab = tabs.value.find(t => t.path === path)
    if (!tab) return
    tab.pinned = !tab.pinned
    tab.closable = !tab.pinned && tab.path !== '/'
    // Move pinned tabs to the front
    const pinned = tabs.value.filter(t => t.pinned)
    const unpinned = tabs.value.filter(t => !t.pinned)
    tabs.value = [...pinned, ...unpinned]
  }

  function reorderTabs(fromIndex: number, toIndex: number) {
    const pinnedCount = tabs.value.filter(t => t.pinned).length
    if (toIndex < pinnedCount) return
    if (tabs.value[fromIndex].pinned) return
    const [moved] = tabs.value.splice(fromIndex, 1)
    tabs.value.splice(toIndex, 0, moved)
  }

  function closeLeftTabs(path: string) {
    const index = tabs.value.findIndex(tab => tab.path === path)
    if (index === -1) return
    tabs.value = tabs.value.filter((tab, i) => i >= index || !tab.closable)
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
    updateTabTitle,
    togglePin,
    reorderTabs,
    closeLeftTabs
  }
}, {
  persist: {
    key: 'health-tabs',
    storage: localStorage,
    pick: ['tabs', 'activeTabPath']
  }
})

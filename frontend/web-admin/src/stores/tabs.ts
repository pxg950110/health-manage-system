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

  async function initTabs() {
    const MAX_TABS = 20

    // 确保状态一致性：如果tabs为空但activeTabPath有值，或tabs不为空但activeTabPath无效
    if (tabs.value.length === 0) {
      tabs.value = [homeTab]
      activeTabPath.value = '/'
    } else {
      // Remove stale tabs whose routes no longer exist
      try {
        const { default: router } = await import('@/router')
        const validPaths = router.getRoutes().map(r => r.path)
        // Keep parametric routes: strip dynamic segments for prefix matching
        const staticPaths = new Set(validPaths.filter(p => !p.includes(':')))
        // Also keep paths that match a static route or whose prefix matches a parametric route
        const isRouteValid = (path: string) => {
          if (staticPaths.has(path) || path === '/') return true
          // Check if path matches any parametric route pattern
          return validPaths.some(routePath => {
            if (!routePath.includes(':')) return false
            const pattern = routePath.replace(/:[^/]+/g, '[^/]+')
            try {
              return new RegExp(`^${pattern}$`).test(path)
            } catch {
              return false
            }
          })
        }
        tabs.value = tabs.value.filter(tab => !tab.closable || isRouteValid(tab.path))
      } catch {
        // If router is not available, skip stale tab removal
      }

      // Limit max tab count: keep all non-closable tabs + most recent closable tabs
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

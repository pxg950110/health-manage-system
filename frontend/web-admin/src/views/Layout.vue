<template>
  <div class="app-layout">
    <aside class="sidebar" :class="{ collapsed: sidebarCollapsed }">
      <div class="sidebar-header">
        <div class="logo">
          <div class="logo-icon">
            <svg viewBox="0 0 24 24" fill="currentColor"><path d="M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-7 3c1.93 0 3.5 1.57 3.5 3.5S13.93 13 12 13s-3.5-1.57-3.5-3.5S10.07 6 12 6zm7 13H5v-.23c0-.62.28-1.2.76-1.58C7.47 15.82 9.64 15 12 15s4.53.82 6.24 2.19c.48.38.76.97.76 1.58V19z"/></svg>
          </div>
          <Transition name="fade">
            <span v-if="!sidebarCollapsed" class="logo-text">HealthManager</span>
          </Transition>
        </div>
      </div>

      <SidebarSearch :menu-items="menuItems" :collapsed="sidebarCollapsed" @select="handleMenuClick" />

      <nav class="sidebar-nav">
        <div class="nav-section">
          <span v-if="!sidebarCollapsed" class="nav-section-title">{{ $t('nav.mainMenu') }}</span>
          <ul class="nav-list">
            <template v-for="item in menuItems" :key="item.path">
              <li
                v-if="!item.children"
                class="nav-item"
                :class="{ active: isActiveMenu(item.path) }"
                @click="handleMenuClick(item)"
              >
                <el-tooltip 
                  v-if="sidebarCollapsed" 
                  :content="$t(item.title)" 
                  placement="right"
                  :show-after="300"
                >
                  <el-icon class="nav-icon"><component :is="resolveIcon(item.icon)" /></el-icon>
                </el-tooltip>
                <template v-else>
                  <el-icon class="nav-icon"><component :is="resolveIcon(item.icon)" /></el-icon>
                  <Transition name="fade">
                    <span class="nav-text">{{ $t(item.title) }}</span>
                  </Transition>
                  <span v-if="item.badge" class="nav-badge">{{ item.badge }}</span>
                </template>
              </li>
              
              <!-- 有子菜单的项目 -->
              <li v-else class="nav-group" :class="{ expanded: expandedMenus.includes(item.path) }">
                <!-- 折叠状态：使用 el-popover 显示子菜单 -->
                <el-popover
                  v-if="sidebarCollapsed"
                  placement="right-start"
                  :width="200"
                  trigger="hover"
                  :show-after="200"
                  popper-class="submenu-popover"
                >
                  <template #reference>
                    <div 
                      class="nav-item nav-parent"
                      :class="{ active: isGroupActive(item) }"
                    >
                      <el-icon class="nav-icon"><component :is="resolveIcon(item.icon)" /></el-icon>
                    </div>
                  </template>
                  <div class="popover-submenu">
                    <div class="popover-submenu-title">{{ $t(item.title) }}</div>
                    <div
                      v-for="child in item.children"
                      :key="child.path"
                      class="popover-submenu-item"
                      :class="{ active: isActiveMenu(child.path) }"
                      @click="handleMenuClick(child)"
                    >
                      <el-icon class="nav-icon"><component :is="resolveIcon(child.icon)" /></el-icon>
                      <span class="nav-text">{{ $t(child.title) }}</span>
                    </div>
                  </div>
                </el-popover>
                
                <!-- 展开状态：正常的子菜单 -->
                <template v-else>
                  <div 
                    class="nav-item nav-parent"
                    :class="{ active: isGroupActive(item) }"
                    @click="toggleSubMenu(item)"
                  >
                    <el-icon class="nav-icon"><component :is="resolveIcon(item.icon)" /></el-icon>
                    <Transition name="fade">
                      <span class="nav-text">{{ $t(item.title) }}</span>
                    </Transition>
                    <el-icon class="nav-arrow">
                      <ArrowRight />
                    </el-icon>
                  </div>
                  <Transition name="submenu">
                    <ul v-if="expandedMenus.includes(item.path)" class="nav-submenu">
                      <li
                        v-for="child in item.children"
                        :key="child.path"
                        class="nav-item nav-sub-item"
                        :class="{ active: isActiveMenu(child.path) }"
                        @click="handleMenuClick(child)"
                      >
                        <el-icon class="nav-icon"><component :is="resolveIcon(child.icon)" /></el-icon>
                        <span class="nav-text">{{ $t(child.title) }}</span>
                      </li>
                    </ul>
                  </Transition>
                </template>
              </li>
            </template>
          </ul>
        </div>
      </nav>

      <!-- 折叠按钮移到底部 -->
      <div class="sidebar-footer">
        <button class="collapse-btn" @click="sidebarCollapsed = !sidebarCollapsed">
          <el-icon><Fold v-if="!sidebarCollapsed" /><Expand v-else /></el-icon>
          <Transition name="fade">
            <span v-if="!sidebarCollapsed" class="collapse-text">{{ $t('common.collapse') }}</span>
          </Transition>
        </button>
      </div>
    </aside>

    <div class="main-container">
      <header class="app-header">
        <div class="header-left">
          <button class="mobile-menu-btn" @click="sidebarCollapsed = !sidebarCollapsed">
            <el-icon :size="20"><Menu /></el-icon>
          </button>
          <div class="breadcrumb">
            <el-icon class="breadcrumb-icon"><Location /></el-icon>
            <span>{{ $t(pageTitle) }}</span>
          </div>
        </div>

        <!-- Tab页签区域整合到Header -->
        <div class="header-tabs">
          <div class="tabs-wrapper">
            <draggable
              v-model="tabsStore.tabs"
              item-key="path"
              :animation="200"
              ghost-class="tab-ghost"
              @end="handleTabDragEnd"
              class="tabs-draggable"
            >
              <template #item="{ element: tab }">
                <div
                  class="tab-item"
                  :class="{ active: tab.path === tabsStore.activeTabPath }"
                  @click="handleTabClick(tab)"
                  @dblclick="handleTabDblClick(tab)"
                  @contextmenu.prevent="showContextMenu($event, tab)"
                  @mousedown.middle.prevent="handleTabMiddleClick(tab)"
                >
                  <el-icon v-if="tab.icon" class="tab-icon"><component :is="resolveIcon(tab.icon)" /></el-icon>
                  <span class="tab-title">{{ $t(tab.title) }}</span>
                  <el-icon v-if="tab.pinned" class="tab-pin-icon"><component :is="getIconComponent('PushPin')" /></el-icon>
                  <button
                    v-if="tab.closable && !tab.pinned"
                    class="tab-close"
                    @click.stop="handleTabClose(tab)"
                  >
                    <el-icon><Close /></el-icon>
                  </button>
                </div>
              </template>
            </draggable>
          </div>
          <el-dropdown trigger="click" @command="handleTabsCommand" class="tabs-dropdown">
            <button class="tabs-more-btn">
              <el-icon><ArrowDown /></el-icon>
            </button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="refresh">
                  <el-icon><Refresh /></el-icon>
                  {{ $t('tabs.refresh') }}
                </el-dropdown-item>
                <el-dropdown-item command="closeOther">
                  <el-icon><Close /></el-icon>
                  {{ $t('tabs.closeOther') }}
                </el-dropdown-item>
                <el-dropdown-item command="closeRight">
                  <el-icon><DArrowRight /></el-icon>
                  {{ $t('tabs.closeRight') }}
                </el-dropdown-item>
                <el-dropdown-item divided command="closeAll">
                  <el-icon><CircleClose /></el-icon>
                  {{ $t('tabs.closeAll') }}
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>

        <div class="header-right">
          <NotificationBell />
          <button class="header-action-btn" @click="toggleFullscreen" :title="isFullscreen ? $t('common.exitFullscreen') : $t('common.fullscreen')">
            <el-icon :size="18">
              <FullScreen />
            </el-icon>
          </button>
          <SidebarThemeSelector />
          <ThemeToggle />
          <LanguageSwitcher />
          <el-dropdown trigger="click" @command="handleUserCommand">
            <button class="user-dropdown-btn">
              <el-avatar :size="24">
                {{ authStore.user?.username?.[0]?.toUpperCase() }}
              </el-avatar>
              <el-icon class="dropdown-arrow"><ArrowDown /></el-icon>
            </button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  {{ $t('common.profile') }}
                </el-dropdown-item>
                <el-dropdown-item command="settings">
                  <el-icon><Setting /></el-icon>
                  {{ $t('common.settings') }}
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon class="logout-icon"><SwitchButton /></el-icon>
                  {{ $t('common.logout') }}
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="app-main">
        <router-view v-slot="{ Component, route }">
          <Transition name="page" mode="out-in">
            <keep-alive :include="cachedViews">
              <component :is="Component" :key="route.path" />
            </keep-alive>
          </Transition>
        </router-view>
      </main>
    </div>

    <Teleport to="body">
      <div
        v-if="contextMenuVisible"
        class="context-menu"
        :style="contextMenuStyle"
      >
        <div class="context-menu-item" @click="handleContextAction('refresh')">
          <el-icon><Refresh /></el-icon>
          {{ $t('tabs.refresh') }}
        </div>
        <div class="context-menu-item" @click="handleContextAction('pin')">
          <el-icon><component :is="getIconComponent('PushPin')" /></el-icon>
          {{ selectedTab?.pinned ? t('tabs.unpin') : t('tabs.pin') }}
        </div>
        <div class="context-menu-item" @click="handleContextAction('close')">
          <el-icon><Close /></el-icon>
          {{ $t('tabs.close') }}
        </div>
        <div class="context-menu-item" @click="handleContextAction('closeOther')">
          <el-icon><FolderOpened /></el-icon>
          {{ $t('tabs.closeOther') }}
        </div>
        <div class="context-menu-item" @click="handleContextAction('closeRight')">
          <el-icon><DArrowRight /></el-icon>
          {{ $t('tabs.closeRight') }}
        </div>
        <div class="context-menu-item" @click="handleContextAction('closeLeft')">
          <el-icon><DArrowLeft /></el-icon>
          {{ $t('tabs.closeLeft') }}
        </div>
      </div>
    </Teleport>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted, onUnmounted } from 'vue'
import { Menu, FullScreen } from '@element-plus/icons-vue'
import draggable from 'vuedraggable'
import { useRouter, useRoute, RouteLocationNormalized } from 'vue-router'
import { getIconComponent } from '@/composables/useIcon'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { useTabsStore, TabItem } from '@/stores/tabs'
import { cancelAllRequests } from '@/api/client'
import { getMenuRoutes, getRouteMetaMaps } from '@/router'
import ThemeToggle from '@/components/ThemeToggle.vue'
import LanguageSwitcher from '@/components/LanguageSwitcher.vue'
import SidebarThemeSelector from '@/components/SidebarThemeSelector.vue'
import SidebarSearch from '@/components/SidebarSearch.vue'
import NotificationBell from '@/components/NotificationBell.vue'

interface MenuItem {
  path: string
  title: string
  icon: string
  badge?: string
  children?: MenuItem[]
}

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const tabsStore = useTabsStore()
const { t } = useI18n()

const sidebarCollapsed = ref(false)
const cachedViews = ref<string[]>([])
const contextMenuVisible = ref(false)
const contextMenuStyle = ref<Record<string, string>>({})
const selectedTab = ref<TabItem | null>(null)
const expandedMenus = ref<string[]>(['/settings'])
const isFullscreen = ref(false)

function toggleFullscreen() {
  if (!document.fullscreenElement) {
    document.documentElement.requestFullscreen()
  } else {
    document.exitFullscreen()
  }
}

function onFullscreenChange() {
  isFullscreen.value = !!document.fullscreenElement
}

const menuItems: MenuItem[] = getMenuRoutes()
const { titleMap: routeTitleMap, iconMap: routeIconMap } = getRouteMetaMaps()

const pageTitle = computed(() => {
  const basePath = '/' + route.path.split('/')[1]
  return routeTitleMap[route.path] || routeTitleMap[basePath] || 'common.appName'
})

// 解析图标组件
function resolveIcon(iconName: string) {
  return getIconComponent(iconName) || Menu
}

function isActiveMenu(path: string) {
  if (path === '/') {
    return route.path === '/'
  }
  return route.path.startsWith(path)
}

function isGroupActive(item: MenuItem) {
  if (item.children) {
    return item.children.some(child => route.path.startsWith(child.path))
  }
  return false
}

function toggleSubMenu(item: MenuItem) {
  if (sidebarCollapsed.value) return

  const index = expandedMenus.value.indexOf(item.path)
  if (index > -1) {
    expandedMenus.value.splice(index, 1)
  } else {
    expandedMenus.value.push(item.path)
  }
}

function handleMenuClick(item: MenuItem) {
  if (route.path !== item.path) {
    router.push(item.path)
  }
}

function handleTabClick(tab: TabItem) {
  if (tab.path !== route.path) {
    tabsStore.setActiveTab(tab.path)
    router.push(tab.path)
  }
}

function handleTabClose(tab: TabItem) {
  const newPath = tabsStore.closeTab(tab.path)
  if (newPath && newPath !== route.path) {
    router.push(newPath)
  }
}

function handleTabDblClick(tab: TabItem) {
  if (tab.closable && !tab.pinned) {
    handleTabClose(tab)
  }
}

function handleTabMiddleClick(tab: TabItem) {
  if (tab.closable && !tab.pinned) {
    handleTabClose(tab)
  }
}

function handleTabDragEnd(evt: { oldIndex: number; newIndex: number }) {
  tabsStore.reorderTabs(evt.oldIndex, evt.newIndex)
}

function handleTabsCommand(command: string) {
  switch (command) {
    case 'refresh':
      router.go(0)
      break
    case 'closeOther':
      tabsStore.closeOtherTabs(tabsStore.activeTabPath)
      break
    case 'closeRight':
      tabsStore.closeRightTabs(tabsStore.activeTabPath)
      break
    case 'closeAll':
      const path = tabsStore.closeAllTabs()
      if (path !== route.path) {
        router.push(path)
      }
      break
  }
}

function showContextMenu(event: MouseEvent, tab: TabItem) {
  selectedTab.value = tab
  contextMenuStyle.value = {
    left: `${event.clientX}px`,
    top: `${event.clientY}px`
  }
  contextMenuVisible.value = true
}

function hideContextMenu() {
  contextMenuVisible.value = false
  selectedTab.value = null
}

function handleContextAction(action: string) {
  if (!selectedTab.value) return

  switch (action) {
    case 'refresh':
      if (selectedTab.value.path === route.path) {
        router.go(0)
      }
      break
    case 'pin':
      tabsStore.togglePin(selectedTab.value.path)
      break
    case 'close':
      if (selectedTab.value.closable) {
        const newPath = tabsStore.closeTab(selectedTab.value.path)
        if (newPath && newPath !== route.path) {
          router.push(newPath)
        }
      }
      break
    case 'closeOther':
      tabsStore.closeOtherTabs(selectedTab.value.path)
      if (route.path !== selectedTab.value.path) {
        router.push(selectedTab.value.path)
      }
      break
    case 'closeRight':
      tabsStore.closeRightTabs(selectedTab.value.path)
      break
    case 'closeLeft':
      tabsStore.closeLeftTabs(selectedTab.value.path)
      break
  }
  hideContextMenu()
}

async function handleUserCommand(command: string) {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'settings':
      router.push('/profile')
      break
    case 'logout':
      try {
        await ElMessageBox.confirm(t('messages.confirmLogout'), t('common.confirm'), {
          type: 'warning',
          confirmButtonText: t('common.confirm'),
          cancelButtonText: t('common.cancel')
        })
        await authStore.logout()
        ElMessage.success(t('auth.logoutSuccess'))
        router.push('/login')
      } catch (error: any) {
        if (error !== 'cancel' && error?.action !== 'cancel') {
          console.error('Logout error:', error)
        }
      }
      break
  }
}

function addRouteTab(currentRoute: RouteLocationNormalized) {
  const basePath = '/' + currentRoute.path.split('/')[1]
  const title = routeTitleMap[currentRoute.path] || routeTitleMap[basePath] || 'common.appName'
  const icon = routeIconMap[currentRoute.path] || routeIconMap[basePath]
  tabsStore.addTab(currentRoute, title, icon)
}

watch(route, (newRoute) => {
  cancelAllRequests()
  addRouteTab(newRoute)

  for (const item of menuItems) {
    if (item.children) {
      const hasActiveChild = item.children.some(child => newRoute.path.startsWith(child.path))
      if (hasActiveChild && !expandedMenus.value.includes(item.path)) {
        expandedMenus.value.push(item.path)
      }
    }
  }
}, { immediate: true })

onMounted(() => {
  tabsStore.initTabs()
  document.addEventListener('click', hideContextMenu)
  document.addEventListener('fullscreenchange', onFullscreenChange)
})

onUnmounted(() => {
  document.removeEventListener('click', hideContextMenu)
  document.removeEventListener('fullscreenchange', onFullscreenChange)
})
</script>

<style scoped lang="scss">
@import url('https://fonts.googleapis.com/css2?family=Space+Grotesk:wght@400;500;600;700&family=DM+Sans:opsz,wght@9..40,300;9..40,400;9..40,500;9..40,600;9..40,700&display=swap');

.app-layout {
  display: flex;
  min-height: 100vh;
  background: var(--color-bg-page);
  font-family: 'DM Sans', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
}

.sidebar {
  width: 240px;
  background: var(--sidebar-bg);
  display: flex;
  flex-direction: column;
  transition: width 0.3s cubic-bezier(0.4, 0, 0.2, 1), background-color 0.3s ease;
  position: relative;
  z-index: 100;
  height: 100vh;
  flex-shrink: 0;
}

.sidebar.collapsed {
  width: 56px;
}

.sidebar.collapsed .sidebar-header {
  justify-content: center;
  padding: 0 8px;
}

.sidebar-header {
  height: 56px;
  padding: 0 16px;
  display: flex;
  align-items: center;
  border-bottom: 1px solid var(--sidebar-border);
  flex-shrink: 0;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
}

.logo-icon {
  width: 32px;
  height: 32px;
  background: linear-gradient(135deg, #3B82F6 0%, #60A5FA 100%);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.logo-icon svg {
  width: 100%;
  height: 100%;
}

.logo-text {
  font-family: 'Space Grotesk', sans-serif;
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  white-space: nowrap;
}

.collapse-btn {
  width: 100%;
  height: 40px;
  border: none;
  background: transparent;
  color: var(--sidebar-text-muted);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  transition: all 0.2s;
  border-radius: 0;
}

.collapse-btn:hover {
  background: rgba(255, 255, 255, 0.06);
  color: var(--sidebar-text);
}

.collapse-text {
  font-size: 14px;
  font-weight: 500;
}

.sidebar-nav {
  flex: 1;
  padding: 16px 12px;
  overflow-y: auto;
  overflow-x: hidden;
}

.sidebar-nav::-webkit-scrollbar {
  width: 4px;
}

.sidebar-nav::-webkit-scrollbar-thumb {
  background: var(--sidebar-scrollbar-thumb);
  border-radius: 2px;
}

.sidebar-nav::-webkit-scrollbar-thumb:hover {
  background: var(--sidebar-scrollbar-thumb-hover);
}

.nav-section-title {
  font-size: 11px;
  font-weight: 600;
  color: var(--sidebar-text-muted);
  text-transform: uppercase;
  letter-spacing: 0.5px;
  padding: 8px 12px 4px;
  margin-bottom: 4px;
  display: block;
}

.nav-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 12px;
  height: 40px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  margin-bottom: 4px;
  color: var(--sidebar-text);
  position: relative;
}

.sidebar.collapsed .nav-item {
  justify-content: center;
  padding: 0;
}

.nav-item:hover {
  background: rgba(255, 255, 255, 0.06);
  color: var(--sidebar-text);
}

.nav-item.active {
  background: linear-gradient(135deg, #3B82F6 0%, #60A5FA 100%);
  color: #fff;
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.3);
}

.nav-item.active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 20px;
  background: #fff;
  border-radius: 0 4px 4px 0;
}

.nav-icon {
  font-size: 20px;
  flex-shrink: 0;
  opacity: 0.8;
}

.nav-item.active .nav-icon {
  opacity: 1;
}

// 自定义 SVG 图标样式
.custom-svg-icon {
  width: 1em;
  height: 1em;
  fill: currentColor;
}

.nav-text {
  font-size: 14px;
  font-weight: 500;
  white-space: nowrap;
  opacity: 0.8;
}

.nav-item.active .nav-text {
  opacity: 1;
}

.nav-badge {
  margin-left: auto;
  background: #ff6b6b;
  color: #fff;
  font-size: 11px;
  font-weight: 600;
  padding: 2px 8px;
  border-radius: 10px;
}

.nav-group {
  margin-bottom: 4px;
}

.nav-parent {
  position: relative;
}

.nav-arrow {
  margin-left: auto;
  font-size: 14px;
  transition: transform 0.3s;
  color: var(--sidebar-text-muted);
}

.nav-group.expanded .nav-arrow {
  transform: rotate(90deg);
}

.nav-submenu {
  list-style: none;
  padding: 4px 0 4px 12px;
  margin: 0;
  border-left: 2px solid rgba(255, 255, 255, 0.2);
  margin-left: 18px;
}

.nav-sub-item {
  padding: 0 12px;
  height: 36px;
  font-size: 13px;
}

.nav-sub-item .nav-icon {
  font-size: 18px;
}

/* 底部折叠按钮区域 */
.sidebar-footer {
  padding: 8px 12px;
  border-top: 1px solid var(--sidebar-border);
}

.sidebar.collapsed .sidebar-footer {
  padding: 8px 4px;
}

.sidebar.collapsed .collapse-btn {
  justify-content: center;
}

/* 主内容区域 */
.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
  height: 100vh;
  overflow: hidden;
}

.app-header {
  height: 48px;
  background: var(--header-bg);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid var(--color-border-light);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  flex-shrink: 0;
  z-index: 50;
  transition: background-color 0.3s ease, border-color 0.3s ease;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.mobile-menu-btn {
  display: none;
  width: 40px;
  height: 40px;
  border: none;
  background: transparent;
  color: var(--color-text-secondary);
  cursor: pointer;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  transition: all 0.2s;
}

.mobile-menu-btn:hover {
  background: var(--color-bg-secondary);
  color: var(--color-primary);
}

.breadcrumb {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.breadcrumb-icon {
  color: var(--color-primary);
  font-size: 18px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 4px;
}

.header-action-btn {
  width: 36px;
  height: 36px;
  border: none;
  background: transparent;
  border-radius: 8px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-text-secondary);
  transition: all 0.2s;

  &:hover {
    background: var(--hover-overlay);
    color: var(--color-primary);
  }
}

.user-dropdown-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 4px 8px 4px 4px;
  border: none;
  background: transparent;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.2s;
}

.user-dropdown-btn:hover {
  background: var(--hover-overlay);
}

.dropdown-arrow {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.logout-icon {
  color: #ff6b6b;
}

// Header内的Tab样式
.header-tabs {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 0 16px;
  overflow: hidden;

  .tabs-wrapper {
    display: flex;
    align-items: center;
    gap: 4px;
    flex: 1;
    overflow-x: auto;
    padding: 2px 0;

    &::-webkit-scrollbar {
      height: 4px;
    }

    &::-webkit-scrollbar-thumb {
      background: var(--color-border-light);
      border-radius: 2px;
    }
  }

  .tab-item {
    display: flex;
    align-items: center;
    gap: 4px;
    padding: 0 10px;
    background: var(--color-bg-secondary);
    border-radius: 6px;
    cursor: pointer;
    transition: all 0.2s;
    white-space: nowrap;
    height: 28px;
    color: var(--color-text-secondary);
    font-size: 13px;

    &:hover {
      background: var(--color-bg-tertiary);
    }

    &.active {
      background: linear-gradient(135deg, #3B82F6 0%, #60A5FA 100%);
      color: #fff;
      box-shadow: 0 2px 8px rgba(59, 130, 246, 0.25);
    }
  }

  .tab-icon {
    font-size: 12px;
  }

  .tab-title {
    font-size: 12px;
    font-weight: 500;
    max-width: 100px;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .tab-close {
    width: 14px;
    height: 14px;
    border: none;
    background: transparent;
    border-radius: 3px;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    color: inherit;
    opacity: 0.6;
    transition: all 0.2s;

    &:hover {
      opacity: 1;
      background: var(--hover-overlay);
    }
  }

  .tab-item.active .tab-close:hover {
    background: rgba(255, 255, 255, 0.2);
  }

  .tabs-dropdown {
    flex-shrink: 0;
  }

  .tabs-more-btn {
    width: 24px;
    height: 24px;
    border: none;
    background: transparent;
    border-radius: 6px;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    color: var(--color-text-secondary);
    transition: all 0.2s;

    &:hover {
      background: var(--color-bg-secondary);
      color: var(--color-text-primary);
    }
  }
}

.tabs-draggable {
  display: flex;
  align-items: center;
  gap: 4px;
}

:deep(.tab-ghost) {
  opacity: 0.4;
  background: var(--color-primary-light) !important;
  border-radius: 6px;
}

.tab-pin-icon {
  font-size: 11px;
  color: inherit;
  opacity: 0.7;
}

// 移动端隐藏header-tabs
@media (max-width: 768px) {
  .header-tabs {
    display: none;
  }
}

.app-main {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
  background: var(--color-bg-page);
}

.context-menu {
  position: fixed;
  background: var(--color-bg-elevated);
  border: 1px solid var(--color-border-light);
  border-radius: 10px;
  box-shadow: var(--shadow-lg);
  padding: 6px;
  z-index: 9999;
  min-width: 140px;
}

.context-menu-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 14px;
  border-radius: 6px;
  cursor: pointer;
  font-size: 13px;
  color: var(--color-text-primary);
  transition: all 0.15s;
}

.context-menu-item:hover {
  background: var(--color-bg-secondary);
  color: var(--color-primary);
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.submenu-enter-active,
.submenu-leave-active {
  transition: all 0.3s ease;
  overflow: hidden;
}

.submenu-enter-from,
.submenu-leave-to {
  opacity: 0;
  max-height: 0;
  padding-top: 0;
  padding-bottom: 0;
}

.submenu-enter-to,
.submenu-leave-from {
  max-height: 200px;
}

.page-enter-active,
.page-leave-active {
  transition: all 0.25s ease-out;
}

.page-enter-from {
  opacity: 0;
  transform: translateY(10px);
}

.page-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

:deep(.el-dropdown-menu__item) {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  font-size: 14px;
}

:deep(.el-dropdown-menu__item .el-icon) {
  font-size: 16px;
}

/* 移动端响应式样式 */
@media (max-width: 768px) {
  .mobile-menu-btn {
    display: flex;
  }

  .breadcrumb {
    font-size: 14px;
  }

  .breadcrumb span {
    max-width: 150px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .app-header {
    height: 48px;
    padding: 0 12px;
  }

  .header-right {
    gap: 8px;
  }
}
</style>

<!-- 全局样式：折叠后的子菜单弹出层 -->
<style>
.submenu-popover {
  background: var(--popover-bg) !important;
  border: 1px solid var(--color-border-light) !important;
  border-radius: 12px !important;
  padding: 8px !important;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15) !important;
}

.submenu-popover .popover-submenu {
  min-width: 160px;
}

.submenu-popover .popover-submenu-title {
  font-size: 12px;
  font-weight: 600;
  color: var(--sidebar-text-muted);
  text-transform: uppercase;
  letter-spacing: 0.5px;
  padding: 8px 12px 12px;
  border-bottom: 1px solid var(--color-border-light);
  margin-bottom: 8px;
}

.submenu-popover .popover-submenu-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: 8px;
  cursor: pointer;
  color: var(--sidebar-text);
  transition: all 0.2s;
  font-size: 14px;
}

.submenu-popover .popover-submenu-item:hover {
  background: var(--sidebar-item-hover);
  color: var(--sidebar-text);
}

.submenu-popover .popover-submenu-item.active {
  background: var(--color-primary);
  color: #fff;
}

.submenu-popover .popover-submenu-item .nav-icon {
  font-size: 18px;
}

.notification-popover {
  padding: 16px !important;
  border-radius: 12px !important;
}
</style>

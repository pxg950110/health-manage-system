<template>
  <div class="config-center-layout">
    <!-- Sidebar -->
    <aside class="sidebar" :class="{ collapsed: sidebarCollapsed }">
      <SidebarMenu :collapsed="sidebarCollapsed" @toggle="sidebarCollapsed = !sidebarCollapsed" />
    </aside>

    <!-- Main Content -->
    <div class="main-container">
      <!-- Breadcrumb Header -->
      <header class="config-header">
        <div class="header-left">
          <button class="mobile-menu-btn" @click="sidebarCollapsed = !sidebarCollapsed">
            <el-icon :size="20"><Menu /></el-icon>
          </button>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/config-center' }">
              {{ $t('configCenter.title') }}
            </el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentMenuItem">
              {{ $t(currentMenuItem.title) }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <ThemeToggle />
          <LanguageSwitcher />
        </div>
      </header>

      <!-- Main Content Area -->
      <main class="config-main">
        <router-view v-slot="{ Component, route }">
          <Transition name="page" mode="out-in">
            <keep-alive>
              <component :is="Component" :key="route.path" />
            </keep-alive>
          </Transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { useRoute } from 'vue-router'
import { Menu } from '@element-plus/icons-vue'
import SidebarMenu from './components/SidebarMenu.vue'
import ThemeToggle from '@/components/ThemeToggle.vue'
import LanguageSwitcher from '@/components/LanguageSwitcher.vue'
import { menuItems, MenuItem } from './menu-config'

const route = useRoute()
const sidebarCollapsed = ref(false)

// Get current menu item based on route
const currentMenuItem = computed(() => {
  const currentPath = route.path
  for (const group of menuItems) {
    for (const item of group.items) {
      if (currentPath === item.path || currentPath.startsWith(item.path + '/')) {
        return item
      }
    }
  }
  return null
})

// Watch route changes to update sidebar state on mobile
watch(() => route.path, () => {
  // Auto collapse sidebar on mobile when route changes
  if (window.innerWidth < 768) {
    sidebarCollapsed.value = true
  }
})
</script>

<style scoped lang="scss">
.config-center-layout {
  display: flex;
  min-height: 100vh;
  background: var(--color-bg-page);
}

.sidebar {
  width: 240px;
  background: var(--sidebar-bg);
  border-right: 1px solid var(--sidebar-border);
  transition: width 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  z-index: 100;
  flex-shrink: 0;
  overflow: hidden;
}

.sidebar.collapsed {
  width: 64px;
}

.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
  height: 100vh;
  overflow: hidden;
}

.config-header {
  height: 56px;
  background: var(--header-bg);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid var(--color-border-light);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  flex-shrink: 0;
  z-index: 50;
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

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.config-main {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
  background: var(--color-bg-page);
}

// Page transition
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

// Mobile responsive
@media (max-width: 768px) {
  .mobile-menu-btn {
    display: flex;
  }

  .sidebar {
    position: fixed;
    left: 0;
    top: 0;
    height: 100vh;
    z-index: 200;
    box-shadow: 2px 0 8px rgba(0, 0, 0, 0.1);
  }

  .sidebar.collapsed {
    transform: translateX(-100%);
    width: 240px;
  }

  .config-header {
    padding: 0 16px;
  }

  .config-main {
    padding: 16px;
  }

  .header-right {
    gap: 8px;
  }
}
</style>

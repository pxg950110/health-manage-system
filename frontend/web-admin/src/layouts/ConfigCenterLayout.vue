<template>
  <div class="config-center-layout">
    <!-- 左侧固定侧边栏 -->
    <aside class="config-sidebar">
      <div class="sidebar-header">
        <el-icon class="header-icon"><Setting /></el-icon>
        <span class="header-title">{{ $t('configCenter.title') }}</span>
      </div>

      <nav class="sidebar-nav">
        <SidebarMenu :menu-items="menuItems" :active-path="activePath" @select="handleMenuSelect" />
      </nav>
    </aside>

    <!-- 右侧主内容区 -->
    <div class="config-main">
      <!-- 顶部面包屑导航 -->
      <header class="config-header">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/config-center/dashboard' }">
            {{ $t('configCenter.title') }}
          </el-breadcrumb-item>
          <el-breadcrumb-item v-if="currentModule">
            {{ $t(currentModule.title) }}
          </el-breadcrumb-item>
          <el-breadcrumb-item v-if="currentSubModule">
            {{ $t(currentSubModule.title) }}
          </el-breadcrumb-item>
        </el-breadcrumb>
      </header>

      <!-- 主内容区域 -->
      <main class="config-content">
        <router-view v-slot="{ Component, route }">
          <Transition name="fade" mode="out-in">
            <component :is="Component" :key="route.path" />
          </Transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Setting } from '@element-plus/icons-vue'
import SidebarMenu from '@/components/config-center/SidebarMenu.vue'

interface MenuItem {
  path: string
  title: string
  icon: string
  children?: MenuItem[]
}

const router = useRouter()
const route = useRoute()

// 配置中心菜单项
const menuItems: MenuItem[] = [
  {
    path: '/config-center/dashboard',
    title: 'configCenter.dashboard',
    icon: 'DataBoard'
  },
  {
    path: '/config-center/dictionary',
    title: 'configCenter.dictionary',
    icon: 'Collection',
    children: [
      {
        path: '/config-center/dictionary/list',
        title: 'configCenter.dictionaryList',
        icon: 'List'
      }
    ]
  },
  {
    path: '/config-center/guideline',
    title: 'configCenter.guideline',
    icon: 'Notebook',
    children: [
      {
        path: '/config-center/guideline/list',
        title: 'configCenter.guidelineList',
        icon: 'List'
      }
    ]
  },
  {
    path: '/config-center/chronic-disease',
    title: 'configCenter.chronicDisease',
    icon: 'FirstAidKit'
  },
  {
    path: '/config-center/cdr-model',
    title: 'configCenter.cdrModel',
    icon: 'Database'
  },
  {
    path: '/config-center/table-model',
    title: 'configCenter.tableModel',
    icon: 'Grid'
  },
  {
    path: '/config-center/ai-model',
    title: 'configCenter.aiModel',
    icon: 'Cpu'
  },
  {
    path: '/config-center/settings',
    title: 'configCenter.settings',
    icon: 'Tools'
  }
]

const activePath = computed(() => route.path)

// 当前激活的模块
const currentModule = computed(() => {
  const pathParts = route.path.split('/').filter(Boolean)
  if (pathParts.length >= 2 && pathParts[0] === 'config-center') {
    const modulePath = `/config-center/${pathParts[1]}`
    return menuItems.find(item => item.path === modulePath || item.path.startsWith(modulePath))
  }
  return null
})

// 当前激活的子模块
const currentSubModule = computed(() => {
  if (currentModule.value?.children) {
    return currentModule.value.children.find(child => route.path.startsWith(child.path))
  }
  return null
})

function handleMenuSelect(path: string) {
  if (route.path !== path) {
    router.push(path)
  }
}
</script>

<style scoped lang="scss">
.config-center-layout {
  display: flex;
  min-height: calc(100vh - 120px);
  background: var(--color-bg-page);
  margin: -24px;
}

.config-sidebar {
  width: 240px;
  background: var(--color-bg-elevated);
  border-right: 1px solid var(--color-border-light);
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
}

.sidebar-header {
  padding: 20px 16px;
  display: flex;
  align-items: center;
  gap: 12px;
  border-bottom: 1px solid var(--color-border-light);
}

.header-icon {
  font-size: 24px;
  color: var(--color-primary);
}

.header-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.sidebar-nav {
  flex: 1;
  padding: 16px 12px;
  overflow-y: auto;
}

.config-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
  overflow: hidden;
}

.config-header {
  padding: 16px 24px;
  background: var(--color-bg-elevated);
  border-bottom: 1px solid var(--color-border-light);
}

.config-content {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
  background: var(--color-bg-page);
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>

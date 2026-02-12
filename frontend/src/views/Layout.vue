<template>
  <el-container class="layout-container">
    <el-aside width="250px">
      <div class="logo">
        <el-icon><Monitor /></el-icon>
        <span>{{ $t('common.appName') }}</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        class="sidebar-menu"
      >
        <el-menu-item index="/">
          <el-icon><HomeFilled /></el-icon>
          <span>{{ $t('nav.dashboard') }}</span>
        </el-menu-item>
        <el-menu-item index="/questionnaires">
          <el-icon><Document /></el-icon>
          <span>{{ $t('nav.questionnaires') }}</span>
        </el-menu-item>
        <el-menu-item index="/health-records">
          <el-icon><Files /></el-icon>
          <span>{{ $t('nav.healthRecords') }}</span>
        </el-menu-item>
        <el-menu-item index="/ai-analysis">
          <el-icon><MagicStick /></el-icon>
          <span>{{ $t('nav.aiAnalysis') }}</span>
        </el-menu-item>
        <el-menu-item index="/profile">
          <el-icon><User /></el-icon>
          <span>{{ $t('nav.userCenter') }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header>
        <div class="header-content">
          <h2>{{ pageTitle }}</h2>
          <div class="user-section">
            <LanguageSwitcher />
            <span>{{ authStore.user?.username }}</span>
            <el-dropdown @command="handleCommand">
              <el-avatar :size="32" :src="userAvatarUrl" style="cursor: pointer">
                {{ authStore.user?.username?.[0].toUpperCase() }}
              </el-avatar>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    <el-icon><User /></el-icon>
                    {{ $t('common.profile') }}
                  </el-dropdown-item>
                  <el-dropdown-item command="logout" divided>
                    <el-icon><SwitchButton /></el-icon>
                    {{ $t('common.logout') }}
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </el-header>

      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { cancelAllRequests } from '@/api/client'
import LanguageSwitcher from '@/components/LanguageSwitcher.vue'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const { t } = useI18n()

const activeMenu = computed(() => route.path)

// 监听路由变化，取消未完成的请求
watch(route, () => {
  cancelAllRequests()
})

const pageTitle = computed(() => {
  const titles: Record<string, string> = {
    '/': t('nav.dashboard'),
    '/questionnaires': t('nav.questionnaires'),
    '/health-records': t('nav.healthRecords'),
    '/ai-analysis': t('nav.aiAnalysis'),
    '/profile': t('nav.userCenter')
  }
  return titles[route.path] || t('common.appName')
})

// 获取用户头像URL
const userAvatarUrl = computed(() => {
  const user = authStore.user as any
  return user?.avatar_url || ''
})

async function handleCommand(command: string) {
  if (command === 'logout') {
    try {
      await ElMessageBox.confirm(t('messages.confirmLogout'), t('common.confirm'), {
        type: 'warning'
      })
      await authStore.logout()
      ElMessage.success(t('auth.logoutSuccess'))
      router.push('/login')
    } catch (error) {
      // User canceled
    }
  } else if (command === 'profile') {
    router.push('/profile')
  }
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.el-aside {
  background-color: #304156;
  color: #fff;
}

.logo {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  font-size: 18px;
  font-weight: bold;
  color: #fff;
  gap: 8px;
}

.sidebar-menu {
  border-right: none;
  background-color: #304156;
}

.sidebar-menu .el-menu-item {
  color: #bfcbd9;
}

.sidebar-menu .el-menu-item:hover,
.sidebar-menu .el-menu-item.is-active {
  background-color: #263445;
  color: #409eff;
}

.el-header {
  background-color: #fff;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  align-items: center;
  padding: 0 24px;
}

.header-content {
  width: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-content h2 {
  margin: 0;
  color: #303133;
}

.user-section {
  display: flex;
  align-items: center;
  gap: 16px;
}

.el-main {
  background-color: #f5f7fa;
  padding: 24px;
}
</style>

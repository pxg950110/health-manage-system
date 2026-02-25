<template>
  <el-container class="layout-container">
    <el-aside width="250px">
      <div class="logo">
        <el-icon><Monitor /></el-icon>
        <span>Health System</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        class="sidebar-menu"
      >
        <el-menu-item index="/">
          <el-icon><HomeFilled /></el-icon>
          <span>Dashboard</span>
        </el-menu-item>
        <el-menu-item index="/questionnaires">
          <el-icon><Document /></el-icon>
          <span>Questionnaires</span>
        </el-menu-item>
        <el-menu-item index="/health-records">
          <el-icon><Files /></el-icon>
          <span>Health Records</span>
        </el-menu-item>
        <el-menu-item index="/ai-analysis">
          <el-icon><MagicStick /></el-icon>
          <span>AI Analysis</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header>
        <div class="header-content">
          <h2>{{ pageTitle }}</h2>
          <div class="user-section">
            <span>{{ authStore.user?.username }}</span>
            <el-dropdown @command="handleCommand">
              <el-avatar :size="32" style="cursor: pointer">
                {{ authStore.user?.username?.[0].toUpperCase() }}
              </el-avatar>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="logout">
                    <el-icon><SwitchButton /></el-icon>
                    Logout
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
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const activeMenu = computed(() => route.path)

const pageTitle = computed(() => {
  const titles: Record<string, string> = {
    '/': 'Dashboard',
    '/questionnaires': 'Questionnaires',
    '/health-records': 'Health Records',
    '/ai-analysis': 'AI Analysis'
  }
  return titles[route.path] || 'Health Management System'
})

async function handleCommand(command: string) {
  if (command === 'logout') {
    try {
      await ElMessageBox.confirm('Are you sure you want to logout?', 'Confirm', {
        type: 'warning'
      })
      await authStore.logout()
      ElMessage.success('Logged out successfully')
      router.push('/login')
    } catch (error) {
      // User canceled
    }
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

<template>
  <el-dropdown trigger="click" @command="handleThemeChange">
    <button class="sidebar-theme-btn" :title="$t('common.sidebarTheme')">
      <el-icon><Brush /></el-icon>
    </button>
    <template #dropdown>
      <el-dropdown-menu class="sidebar-theme-menu">
        <el-dropdown-item
          v-for="(config, key) in SIDEBAR_THEMES"
          :key="key"
          :command="key"
          :class="{ active: sidebarTheme === key }"
        >
          <span
            class="theme-color-dot"
            :style="{
              background: key === 'light'
                ? '#ffffff'
                : `linear-gradient(135deg, ${config.primary} 0%, ${config.secondary} 100%)`,
              border: key === 'light' ? '1px solid #e2e8f0' : 'none'
            }"
          ></span>
          <span class="theme-label">{{ $t(`sidebarTheme.${key}`) }}</span>
          <el-icon v-if="sidebarTheme === key" class="check-icon"><Check /></el-icon>
        </el-dropdown-item>
      </el-dropdown-menu>
    </template>
  </el-dropdown>
</template>

<script setup lang="ts">
import { Brush, Check } from '@element-plus/icons-vue'
import { useThemeStore, SIDEBAR_THEMES, type SidebarTheme } from '@/stores/theme'
import { computed } from 'vue'

const themeStore = useThemeStore()
const sidebarTheme = computed(() => themeStore.sidebarTheme)

const handleThemeChange = (theme: SidebarTheme) => {
  themeStore.setSidebarTheme(theme)
}
</script>

<style scoped>
.sidebar-theme-btn {
  width: 32px;
  height: 32px;
  border: none;
  background: transparent;
  border-radius: 8px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-text-secondary);
  transition: all 0.2s;
}

.sidebar-theme-btn:hover {
  background: var(--hover-overlay);
  color: var(--color-primary);
}

.theme-color-dot {
  width: 18px;
  height: 18px;
  border-radius: 50%;
  margin-right: 10px;
  flex-shrink: 0;
}

.theme-label {
  flex: 1;
}

.check-icon {
  color: var(--color-primary);
  margin-left: 8px;
}
</style>

<style>
.sidebar-theme-menu .el-dropdown-menu__item {
  display: flex;
  align-items: center;
  padding: 10px 16px;
}

.sidebar-theme-menu .el-dropdown-menu__item.active {
  background: var(--color-primary-bg);
  color: var(--color-primary);
}
</style>

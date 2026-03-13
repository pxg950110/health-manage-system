<template>
  <el-dropdown @command="handleCommand" trigger="click">
    <div class="theme-toggle">
      <el-icon :size="20">
        <component :is="themeIcon" />
      </el-icon>
    </div>
    <template #dropdown>
      <el-dropdown-menu>
        <el-dropdown-item command="light">
          <div class="theme-option">
            <el-icon><Sunny /></el-icon>
            <span>浅色模式</span>
            <el-icon v-if="themeStore.mode === 'light'" class="check-icon"><Check /></el-icon>
          </div>
        </el-dropdown-item>
        <el-dropdown-item command="dark">
          <div class="theme-option">
            <el-icon><Moon /></el-icon>
            <span>深色模式</span>
            <el-icon v-if="themeStore.mode === 'dark'" class="check-icon"><Check /></el-icon>
          </div>
        </el-dropdown-item>
        <el-dropdown-item command="auto">
          <div class="theme-option">
            <el-icon><Monitor /></el-icon>
            <span>跟随系统</span>
            <el-icon v-if="themeStore.mode === 'auto'" class="check-icon"><Check /></el-icon>
          </div>
        </el-dropdown-item>
      </el-dropdown-menu>
    </template>
  </el-dropdown>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useThemeStore } from '@/stores/theme'
import { Sunny, Moon, Monitor, Check } from '@element-plus/icons-vue'

const themeStore = useThemeStore()

const themeIcon = computed(() => {
  switch (themeStore.mode) {
    case 'light':
      return Sunny
    case 'dark':
      return Moon
    default:
      return Monitor
  }
})

const handleCommand = (command: 'light' | 'dark' | 'auto') => {
  themeStore.setTheme(command)
}
</script>

<style scoped>
.theme-toggle {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s;
  color: var(--color-text-secondary);
}

.theme-toggle:hover {
  background: var(--color-bg-tertiary);
  color: var(--color-primary);
}

.theme-option {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 140px;
  position: relative;
}

.theme-option .el-icon {
  font-size: 18px;
}

.check-icon {
  margin-left: auto;
  color: var(--color-primary);
}

:deep(.el-dropdown-menu__item) {
  padding: 8px 16px;
}
</style>

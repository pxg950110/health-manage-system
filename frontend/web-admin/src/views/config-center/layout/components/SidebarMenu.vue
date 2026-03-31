<template>
  <div class="sub-nav-container">
    <div
      v-for="item in subNavItems"
      :key="item.path"
      class="sub-nav-item"
      :class="{ active: isActive(item.path) }"
      @click="navigateTo(item.path)"
    >
      <el-icon class="sub-nav-icon"><component :is="resolveIcon(item.icon)" /></el-icon>
      <span class="sub-nav-label">{{ $t(item.title) }}</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter, useRoute } from 'vue-router'
import { getIconComponent } from '@/composables/useIcon'
import { subNavItems } from '../menu-config'
import { Setting } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

function isActive(path: string) {
  return route.path === path || route.path.startsWith(path + '/')
}

function resolveIcon(iconName: string) {
  return getIconComponent(iconName) || Setting
}

function navigateTo(path: string) {
  if (route.path !== path) {
    router.push(path)
  }
}
</script>

<style scoped>
.sub-nav-container {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 20px 0;
  height: 100%;
  overflow-y: auto;
}

.sub-nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 20px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  color: #6B7280;
  white-space: nowrap;
}

.sub-nav-item:hover {
  background: #F3F4F6;
}

.sub-nav-item.active {
  background: #EFF6FF;
  color: #3B82F6;
}

.sub-nav-icon {
  font-size: 18px;
  flex-shrink: 0;
}

.sub-nav-item.active .sub-nav-icon {
  color: #3B82F6;
}

.sub-nav-label {
  font-size: 14px;
  font-weight: 500;
  color: inherit;
}
</style>

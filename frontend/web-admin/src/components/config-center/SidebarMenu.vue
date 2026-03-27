<template>
  <div class="sidebar-menu">
    <template v-for="item in menuItems" :key="item.path">
      <!-- 有子菜单的项目 -->
      <div v-if="item.children && item.children.length > 0" class="menu-group">
        <div
          class="menu-item menu-parent"
          :class="{ active: isGroupActive(item), expanded: expandedGroups.includes(item.path) }"
          @click="toggleGroup(item)"
        >
          <el-icon class="menu-icon">
            <component :is="resolveIcon(item.icon)" />
          </el-icon>
          <span class="menu-text">{{ $t(item.title) }}</span>
          <el-icon class="menu-arrow" :class="{ rotated: expandedGroups.includes(item.path) }">
            <ArrowRight />
          </el-icon>
        </div>
        <Transition name="submenu">
          <div v-if="expandedGroups.includes(item.path)" class="menu-children">
            <div
              v-for="child in item.children"
              :key="child.path"
              class="menu-item menu-child"
              :class="{ active: activePath === child.path || activePath.startsWith(child.path + '/') }"
              @click="handleSelect(child.path)"
            >
              <el-icon class="menu-icon">
                <component :is="resolveIcon(child.icon)" />
              </el-icon>
              <span class="menu-text">{{ $t(child.title) }}</span>
            </div>
          </div>
        </Transition>
      </div>

      <!-- 无子菜单的项目 -->
      <div
        v-else
        class="menu-item"
        :class="{ active: activePath === item.path || activePath.startsWith(item.path + '/') }"
        @click="handleSelect(item.path)"
      >
        <el-icon class="menu-icon">
          <component :is="resolveIcon(item.icon)" />
        </el-icon>
        <span class="menu-text">{{ $t(item.title) }}</span>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'
import { ArrowRight } from '@element-plus/icons-vue'
import { getIconComponent } from '@/composables/useIcon'

interface MenuItem {
  path: string
  title: string
  icon: string
  children?: MenuItem[]
}

interface Props {
  menuItems: MenuItem[]
  activePath: string
}

const props = defineProps<Props>()
const emit = defineEmits<{
  select: [path: string]
}>()

const expandedGroups = ref<string[]>([])

function resolveIcon(iconName: string) {
  return getIconComponent(iconName) || ArrowRight
}

function isGroupActive(item: MenuItem) {
  if (item.children) {
    return item.children.some(child =>
      props.activePath === child.path || props.activePath.startsWith(child.path + '/')
    )
  }
  return false
}

function toggleGroup(item: MenuItem) {
  const index = expandedGroups.value.indexOf(item.path)
  if (index > -1) {
    expandedGroups.value.splice(index, 1)
  } else {
    expandedGroups.value.push(item.path)
  }
}

function handleSelect(path: string) {
  emit('select', path)
}

// 自动展开包含当前激活路径的菜单组
function expandActiveGroup() {
  for (const item of props.menuItems) {
    if (item.children && isGroupActive(item)) {
      if (!expandedGroups.value.includes(item.path)) {
        expandedGroups.value.push(item.path)
      }
    }
  }
}

watch(() => props.activePath, expandActiveGroup, { immediate: true })

onMounted(expandActiveGroup)
</script>

<style scoped lang="scss">
.sidebar-menu {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
  color: var(--color-text-secondary);
  user-select: none;
}

.menu-item:hover {
  background: var(--color-bg-secondary);
  color: var(--color-text-primary);
}

.menu-item.active {
  background: var(--color-primary-light-9);
  color: var(--color-primary);
}

.menu-item.active .menu-icon {
  color: var(--color-primary);
}

.menu-icon {
  font-size: 18px;
  flex-shrink: 0;
}

.menu-text {
  font-size: 14px;
  font-weight: 500;
  flex: 1;
  white-space: nowrap;
}

.menu-arrow {
  font-size: 14px;
  color: var(--color-text-tertiary);
  transition: transform 0.3s ease;
}

.menu-arrow.rotated {
  transform: rotate(90deg);
}

.menu-group {
  display: flex;
  flex-direction: column;
}

.menu-parent {
  position: relative;
}

.menu-children {
  display: flex;
  flex-direction: column;
  gap: 2px;
  padding-left: 20px;
  margin-top: 4px;
  border-left: 2px solid var(--color-border-light);
  margin-left: 20px;
}

.menu-child {
  padding: 8px 12px;
  font-size: 13px;
}

.menu-child .menu-icon {
  font-size: 16px;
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
}

.submenu-enter-to,
.submenu-leave-from {
  max-height: 200px;
}
</style>

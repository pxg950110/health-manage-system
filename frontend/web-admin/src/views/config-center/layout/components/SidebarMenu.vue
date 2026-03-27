<template>
  <div class="sidebar-menu">
    <!-- Logo Area -->
    <div class="sidebar-header">
      <div class="logo">
        <el-icon class="logo-icon" :size="24"><Setting /></el-icon>
        <Transition name="fade">
          <span v-if="!collapsed" class="logo-text">{{ $t('configCenter.title') }}</span>
        </Transition>
      </div>
    </div>

    <!-- Menu Content -->
    <el-scrollbar class="menu-scrollbar">
      <el-menu
        :default-active="activeMenu"
        :collapse="collapsed"
        :collapse-transition="false"
        :unique-opened="false"
        class="config-menu"
        @select="handleMenuSelect"
      >
        <template v-for="group in menuItems" :key="group.title">
          <!-- Menu Group Title -->
          <div v-if="!collapsed && group.title" class="menu-group-title">
            {{ $t(group.title) }}
          </div>

          <!-- Menu Items -->
          <template v-for="item in group.items" :key="item.path">
            <!-- Single Menu Item -->
            <el-menu-item
              v-if="!item.children"
              :index="item.path"
            >
              <el-tooltip
                v-if="collapsed"
                :content="$t(item.title)"
                placement="right"
                :show-after="300"
              >
                <el-icon><component :is="resolveIcon(item.icon)" /></el-icon>
              </el-tooltip>
              <template v-else>
                <el-icon><component :is="resolveIcon(item.icon)" /></el-icon>
                <span>{{ $t(item.title) }}</span>
              </template>
            </el-menu-item>

            <!-- Sub Menu -->
            <el-sub-menu v-else :index="item.path">
              <template #title>
                <el-icon><component :is="resolveIcon(item.icon)" /></el-icon>
                <span>{{ $t(item.title) }}</span>
              </template>
              <el-menu-item
                v-for="child in item.children"
                :key="child.path"
                :index="child.path"
              >
                <el-icon><component :is="resolveIcon(child.icon)" /></el-icon>
                <span>{{ $t(child.title) }}</span>
              </el-menu-item>
            </el-sub-menu>
          </template>

          <!-- Menu Divider -->
          <div v-if="!collapsed && group.title" class="menu-divider"></div>
        </template>
      </el-menu>
    </el-scrollbar>

    <!-- Collapse Toggle Button -->
    <div class="sidebar-footer">
      <button class="collapse-btn" @click="$emit('toggle')">
        <el-icon>
          <Fold v-if="!collapsed" />
          <Expand v-else />
        </el-icon>
        <Transition name="fade">
          <span v-if="!collapsed" class="collapse-text">{{ $t('common.collapse') }}</span>
        </Transition>
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Setting, Fold, Expand } from '@element-plus/icons-vue'
import { getIconComponent } from '@/composables/useIcon'
import { menuItems } from '../menu-config'

defineProps<{
  collapsed: boolean
}>()

defineEmits<{
  toggle: []
}>()

const router = useRouter()
const route = useRoute()

// Get active menu path
const activeMenu = computed(() => {
  return route.path
})

// Resolve icon component
function resolveIcon(iconName: string) {
  return getIconComponent(iconName) || Setting
}

// Handle menu selection
function handleMenuSelect(path: string) {
  if (route.path !== path) {
    router.push(path)
  }
}
</script>

<style scoped lang="scss">
.sidebar-menu {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: var(--sidebar-bg);
}

.sidebar-header {
  padding: 16px;
  border-bottom: 1px solid var(--sidebar-border);
  display: flex;
  align-items: center;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
}

.logo-icon {
  color: var(--color-primary);
  flex-shrink: 0;
}

.logo-text {
  font-size: 16px;
  font-weight: 600;
  color: var(--sidebar-text);
  white-space: nowrap;
  overflow: hidden;
}

.menu-scrollbar {
  flex: 1;
  overflow: hidden;
}

.config-menu {
  border-right: none;
  background: transparent;

  :deep(.el-menu-item) {
    height: 44px;
    line-height: 44px;
    margin: 4px 8px;
    border-radius: 8px;
    color: var(--sidebar-text);

    &:hover {
      background: var(--sidebar-item-hover);
    }

    &.is-active {
      background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-light) 100%);
      color: #fff;

      .el-icon {
        color: #fff;
      }
    }

    .el-icon {
      color: var(--sidebar-text);
      font-size: 18px;
    }
  }

  :deep(.el-sub-menu) {
    .el-sub-menu__title {
      height: 44px;
      line-height: 44px;
      margin: 4px 8px;
      border-radius: 8px;
      color: var(--sidebar-text);

      &:hover {
        background: var(--sidebar-item-hover);
      }

      .el-icon {
        color: var(--sidebar-text);
        font-size: 18px;
      }
    }

    &.is-active > .el-sub-menu__title {
      color: var(--color-primary);

      .el-icon {
        color: var(--color-primary);
      }
    }
  }

  // Collapsed state
  &.el-menu--collapse {
    :deep(.el-menu-item),
    :deep(.el-sub-menu__title) {
      margin: 4px;
      justify-content: center;
    }
  }
}

.menu-group-title {
  padding: 12px 16px 8px;
  font-size: 12px;
  font-weight: 600;
  color: var(--sidebar-text-muted);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.menu-divider {
  height: 1px;
  margin: 8px 16px;
  background: var(--sidebar-border);
}

.sidebar-footer {
  padding: 12px;
  border-top: 1px solid var(--sidebar-border);
}

.collapse-btn {
  width: 100%;
  height: 40px;
  border: none;
  background: var(--sidebar-item-hover);
  color: var(--sidebar-text-muted);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  border-radius: 8px;
  transition: all 0.2s;

  &:hover {
    background: var(--sidebar-item-active);
    color: var(--sidebar-text);
  }
}

.collapse-text {
  font-size: 14px;
  font-weight: 500;
}

// Fade transition
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

// Mobile styles
@media (max-width: 768px) {
  .sidebar-header {
    padding: 12px;
  }

  .logo-text {
    font-size: 14px;
  }
}
</style>

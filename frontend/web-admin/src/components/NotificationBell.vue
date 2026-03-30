<template>
  <el-popover
    placement="bottom-end"
    :width="380"
    trigger="click"
    :show-after="0"
    :hide-after="0"
    popper-class="notification-popover"
    @show="handlePopoverShow"
  >
    <template #reference>
      <button class="header-action-btn notif-btn" :title="$t('common.notifications')">
        <el-icon :size="18"><Bell /></el-icon>
        <span v-if="notificationStore.unreadCount > 0" class="notif-badge">
          {{ notificationStore.unreadCount > 9 ? '9+' : notificationStore.unreadCount }}
        </span>
      </button>
    </template>

    <div class="notif-popover">
      <div class="notif-header">
        <span class="notif-title">{{ $t('notifications.title') }}</span>
        <button class="notif-mark-all" @click="handleMarkAllRead">
          {{ $t('notifications.markAllRead') }}
        </button>
      </div>

      <div class="notif-filters">
        <button
          v-for="f in filters"
          :key="f.key"
          class="notif-filter-btn"
          :class="{ active: notificationStore.activeFilter === f.key }"
          @click="handleFilterChange(f.key)"
        >
          {{ $t(f.label) }}
          <span v-if="f.key === 'unread' && notificationStore.unreadCount > 0" class="filter-badge">
            {{ notificationStore.unreadCount }}
          </span>
        </button>
      </div>

      <div class="notif-list">
        <div v-if="notificationStore.loading" class="notif-loading">
          <el-icon class="is-loading" :size="24"><Loading /></el-icon>
        </div>
        <div v-else-if="notificationStore.filteredNotifications.length === 0" class="notif-empty">
          <el-icon :size="32"><Bell /></el-icon>
          <span>{{ $t('notifications.empty') }}</span>
        </div>
        <template v-else>
          <div
            v-for="item in notificationStore.filteredNotifications"
            :key="item.id"
            class="notif-item"
            :class="{ unread: !item.isRead }"
            @click="handleItemClick(item)"
          >
            <span class="notif-dot" :class="{ active: !item.isRead }"></span>
            <div class="notif-content">
              <div class="notif-item-title" :class="{ bold: !item.isRead }">{{ item.title }}</div>
              <div class="notif-item-desc">{{ item.content }}</div>
              <div class="notif-item-time">{{ formatTime(item.createdAt) }}</div>
            </div>
          </div>
        </template>
      </div>

      <div class="notif-footer">
        <button class="notif-view-all">{{ $t('notifications.viewAll') }}</button>
      </div>
    </div>
  </el-popover>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { Bell, Loading } from '@element-plus/icons-vue'
import { useNotificationStore } from '@/stores/notification'
import type { Notification } from '@/api/notification'

const notificationStore = useNotificationStore()

const filters = [
  { key: 'all' as const, label: 'notifications.filterAll' },
  { key: 'unread' as const, label: 'notifications.filterUnread' },
  { key: 'system' as const, label: 'notifications.filterSystem' }
]

function handlePopoverShow() {
  notificationStore.fetchNotifications()
}

function handleFilterChange(key: 'all' | 'unread' | 'system') {
  notificationStore.setFilter(key)
  notificationStore.fetchNotifications()
}

function handleMarkAllRead() {
  notificationStore.markAllRead()
}

function handleItemClick(item: Notification) {
  if (!item.isRead) {
    notificationStore.markAsRead(item.id)
  }
}

function formatTime(dateStr: string): string {
  const date = new Date(dateStr)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const minutes = Math.floor(diff / 60000)
  if (minutes < 1) return 'Just now'
  if (minutes < 60) return `${minutes} min ago`
  const hours = Math.floor(minutes / 60)
  if (hours < 24) return `${hours} hour${hours > 1 ? 's' : ''} ago`
  const days = Math.floor(hours / 24)
  if (days < 7) return `${days} day${days > 1 ? 's' : ''} ago`
  return date.toLocaleDateString()
}

onMounted(() => {
  notificationStore.fetchUnreadCount()
})
</script>

<style scoped lang="scss">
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
  position: relative;

  &:hover {
    background: var(--hover-overlay);
    color: var(--color-primary);
  }
}

.notif-badge {
  position: absolute;
  top: 4px;
  right: 4px;
  min-width: 16px;
  height: 16px;
  background: #EF4444;
  color: #fff;
  font-size: 10px;
  font-weight: 600;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 4px;
  line-height: 1;
}

.notif-popover {
  display: flex;
  flex-direction: column;
  max-height: 480px;
}

.notif-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--color-border-light);
}

.notif-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.notif-mark-all {
  border: none;
  background: transparent;
  color: var(--color-primary);
  font-size: 12px;
  font-weight: 500;
  cursor: pointer;
  &:hover { text-decoration: underline; }
}

.notif-filters {
  display: flex;
  gap: 4px;
  padding: 12px 0;
  border-bottom: 1px solid var(--color-border-light);
}

.notif-filter-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  height: 28px;
  padding: 0 14px;
  border: 1px solid var(--color-border-light);
  background: var(--color-bg-secondary);
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  color: var(--color-text-secondary);
  cursor: pointer;
  transition: all 0.2s;

  &.active {
    background: var(--color-primary);
    color: #fff;
    border-color: var(--color-primary);
  }
}

.filter-badge {
  min-width: 18px;
  height: 18px;
  background: var(--color-primary);
  color: #fff;
  font-size: 11px;
  font-weight: 600;
  border-radius: 9px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 6px;
}

.active .filter-badge {
  background: rgba(255, 255, 255, 0.3);
}

.notif-list {
  flex: 1;
  overflow-y: auto;
  max-height: 340px;
}

.notif-loading,
.notif-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 32px 0;
  color: var(--color-text-muted);
  font-size: 13px;
}

.notif-item {
  display: flex;
  gap: 12px;
  padding: 14px 0;
  border-bottom: 1px solid var(--color-border-light);
  cursor: pointer;
  transition: background 0.15s;

  &:last-child { border-bottom: none; }

  &.unread {
    background: var(--color-primary-light, #EFF6FF);
    margin: 0 -16px;
    padding: 14px 16px;
  }
}

.notif-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--color-border-medium);
  flex-shrink: 0;
  margin-top: 5px;
  &.active { background: var(--color-primary); }
}

.notif-content { flex: 1; min-width: 0; }

.notif-item-title {
  font-size: 13px;
  font-weight: 500;
  color: var(--color-text-primary);
  margin-bottom: 2px;
  &.bold { font-weight: 600; }
}

.notif-item-desc {
  font-size: 12px;
  color: var(--color-text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notif-item-time {
  font-size: 11px;
  color: var(--color-text-muted);
  margin-top: 4px;
}

.notif-footer {
  padding-top: 12px;
  border-top: 1px solid var(--color-border-light);
  text-align: center;
}

.notif-view-all {
  border: none;
  background: transparent;
  color: var(--color-primary);
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  &:hover { text-decoration: underline; }
}
</style>

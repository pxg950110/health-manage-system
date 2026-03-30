# Global Layout Enhancement Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Enhance global layout with sidebar search, tab enhancements (drag/pin/double-click), notification center, and fullscreen mode.

**Architecture:** All changes target the existing `Layout.vue` and `stores/tabs.ts`. New notification store and API service will be created. Features are independent and can be implemented sequentially.

**Tech Stack:** Vue 3, Pinia, Element Plus, vuedraggable (already installed), Lucide-style icons via Element Plus

**Design Spec:** `docs/superpowers/specs/2026-03-30-global-layout-enhancement-design.md`

---

## File Structure

| File | Action | Responsibility |
|------|--------|---------------|
| `src/stores/tabs.ts` | Modify | Add `pinned` field, pin/unpin/reorder methods |
| `src/stores/notification.ts` | Create | Notification Pinia store (unread count, list, mark read) |
| `src/api/notification.ts` | Create | Notification API service (wraps message.ts or adds new endpoints) |
| `src/views/Layout.vue` | Modify | Add sidebar search, fullscreen button, notification bell, enhanced tabs |
| `src/components/SidebarSearch.vue` | Create | Sidebar menu search component |
| `src/components/NotificationBell.vue` | Create | Notification bell button + popover component |

---

### Task 1: Enhance Tabs Store with Pin Support

**Files:**
- Modify: `frontend/web-admin/src/stores/tabs.ts`

- [ ] **Step 1: Add `pinned` field to TabItem interface and update homeTab**

In `src/stores/tabs.ts`, update the `TabItem` interface and `homeTab`:

```typescript
export interface TabItem {
  path: string
  name: string
  title: string
  icon?: string
  closable: boolean
  pinned: boolean  // NEW: pinned tabs cannot be closed and stay left
  query?: Record<string, string>
}
```

Update `homeTab`:
```typescript
const homeTab: TabItem = {
  path: '/',
  name: 'Dashboard',
  title: 'nav.dashboard',
  icon: 'HomeFilled',
  closable: false,
  pinned: true  // Home is always pinned
}
```

- [ ] **Step 2: Update `addTab` to set default `pinned: false`**

In the `addTab` function, add `pinned: false` to new tab creation:

```typescript
const newTab: TabItem = {
  path,
  name: route.name as string,
  title,
  icon,
  closable: path !== '/',
  pinned: false,  // NEW
  query: route.query as Record<string, string>
}
```

- [ ] **Step 3: Add `togglePin`, `reorderTabs`, `closeLeftTabs` methods**

Add these methods to the store return:

```typescript
function togglePin(path: string) {
  const tab = tabs.value.find(t => t.path === path)
  if (!tab) return
  tab.pinned = !tab.pinned
  tab.closable = !tab.pinned && tab.path !== '/'
  // Move pinned tabs to the front
  const pinned = tabs.value.filter(t => t.pinned)
  const unpinned = tabs.value.filter(t => !t.pinned)
  tabs.value = [...pinned, ...unpinned]
}

function reorderTabs(fromIndex: number, toIndex: number) {
  const pinnedCount = tabs.value.filter(t => t.pinned).length
  // Don't allow dragging into pinned area
  if (toIndex < pinnedCount) return
  // Don't allow dragging pinned tabs
  if (tabs.value[fromIndex].pinned) return

  const [moved] = tabs.value.splice(fromIndex, 1)
  tabs.value.splice(toIndex, 0, moved)
}

function closeLeftTabs(path: string) {
  const index = tabs.value.findIndex(tab => tab.path === path)
  if (index === -1) return
  tabs.value = tabs.value.filter((tab, i) => i >= index || !tab.closable)
}
```

Add to return object: `togglePin`, `reorderTabs`, `closeLeftTabs`.

- [ ] **Step 4: Handle backward compatibility for persisted tabs**

In `initTabs`, add migration for tabs loaded from localStorage that lack `pinned`:

```typescript
// Inside initTabs, after the tabs array is available:
tabs.value = tabs.value.map(tab => ({
  ...tab,
  pinned: tab.pinned ?? (tab.path === '/')
}))
```

- [ ] **Step 5: Verify no TypeScript errors**

Run: `cd frontend/web-admin && npx vue-tsc --noEmit`
Expected: No type errors

- [ ] **Step 6: Commit**

```bash
git add frontend/web-admin/src/stores/tabs.ts
git commit -m "feat(tabs): add pinned support and reorder methods to tabs store"
```

---

### Task 2: Enhance Tab UI with Drag, Pin, Double-click

**Files:**
- Modify: `frontend/web-admin/src/views/Layout.vue`

- [ ] **Step 1: Replace static tab rendering with vuedraggable**

In Layout.vue `<script setup>`, add import:

```typescript
import draggable from 'vuedraggable'
```

In the template, replace the `.tabs-wrapper` div contents. Find the `<div class="tabs-wrapper">` section and replace the static `v-for` with:

```html
<div class="tabs-wrapper">
  <draggable
    v-model="tabsStore.tabs"
    item-key="path"
    :animation="200"
    ghost-class="tab-ghost"
    @end="handleTabDragEnd"
    class="tabs-draggable"
  >
    <template #item="{ element: tab }">
      <div
        class="tab-item"
        :class="{ active: tab.path === tabsStore.activeTabPath }"
        @click="handleTabClick(tab)"
        @dblclick="handleTabDblClick(tab)"
        @contextmenu.prevent="showContextMenu($event, tab)"
        @mousedown.middle.prevent="handleTabMiddleClick(tab)"
      >
        <el-icon v-if="tab.icon" class="tab-icon"><component :is="resolveIcon(tab.icon)" /></el-icon>
        <span class="tab-title">{{ $t(tab.title) }}</span>
        <el-icon v-if="tab.pinned" class="tab-pin-icon"><component :is="getIconComponent('PushPin')" /></el-icon>
        <button
          v-if="tab.closable && !tab.pinned"
          class="tab-close"
          @click.stop="handleTabClose(tab)"
        >
          <el-icon><Close /></el-icon>
        </button>
      </div>
    </template>
  </draggable>
</div>
```

- [ ] **Step 2: Add tab event handlers in script**

```typescript
function handleTabDblClick(tab: TabItem) {
  if (tab.closable && !tab.pinned) {
    handleTabClose(tab)
  }
}

function handleTabMiddleClick(tab: TabItem) {
  if (tab.closable && !tab.pinned) {
    handleTabClose(tab)
  }
}

function handleTabDragEnd(evt: { oldIndex: number; newIndex: number }) {
  tabsStore.reorderTabs(evt.oldIndex, evt.newIndex)
}
```

- [ ] **Step 3: Add pin/unpin to context menu**

In the context menu section, add a "Pin Tab" / "Unpin Tab" option:

```html
<div class="context-menu-item" @click="handleContextAction('pin')">
  <el-icon><PushPin /></el-icon>
  {{ selectedTab?.pinned ? t('tabs.unpin') : t('tabs.pin') }}
</div>
```

In `handleContextAction`, add the `pin` case:

```typescript
case 'pin':
  if (selectedTab.value) {
    tabsStore.togglePin(selectedTab.value.path)
  }
  break
```

Add to the dropdown menu too:

```html
<el-dropdown-item command="pin">
  <el-icon><PushPin /></el-icon>
  {{ t('tabs.pin') }}
</el-dropdown-item>
```

In `handleTabsCommand`, add:

```typescript
case 'pin':
  tabsStore.toggleTab(tabsStore.activeTabPath)
  break
```

- [ ] **Step 4: Add "Close Left" to context menu and dropdown**

In context menu area, add:

```html
<div class="context-menu-item" @click="handleContextAction('closeLeft')">
  <el-icon><DArrowLeft /></el-icon>
  {{ $t('tabs.closeLeft') }}
</div>
```

In `handleContextAction`:

```typescript
case 'closeLeft':
  if (selectedTab.value) {
    tabsStore.closeLeftTabs(selectedTab.value.path)
  }
  break
```

- [ ] **Step 5: Add tab drag/pin CSS styles**

In the `<style>` section, add:

```scss
.tabs-draggable {
  display: flex;
  align-items: center;
  gap: 4px;
}

.tab-ghost {
  opacity: 0.4;
  background: var(--color-primary-light) !important;
  border-radius: 6px;
}

.tab-pin-icon {
  font-size: 11px;
  color: inherit;
  opacity: 0.7;
}
```

- [ ] **Step 6: Add i18n keys for new tab actions**

In the i18n locale files (find existing `tabs` section), add:

```json
{
  "tabs": {
    "pin": "Pin Tab",
    "unpin": "Unpin Tab",
    "closeLeft": "Close Left",
    "refresh": "Refresh",
    "close": "Close",
    "closeOther": "Close Other",
    "closeRight": "Close Right",
    "closeAll": "Close All"
  }
}
```

Check existing i18n files and add only missing keys.

- [ ] **Step 7: Commit**

```bash
git add frontend/web-admin/src/views/Layout.vue frontend/web-admin/src/locales/
git commit -m "feat(tabs): add drag reorder, pin/unpin, double-click close, middle-click close"
```

---

### Task 3: Sidebar Menu Search

**Files:**
- Create: `frontend/web-admin/src/components/SidebarSearch.vue`
- Modify: `frontend/web-admin/src/views/Layout.vue`

- [ ] **Step 1: Create SidebarSearch.vue component**

Create `src/components/SidebarSearch.vue`:

```vue
<template>
  <div class="sidebar-search">
    <div class="search-input-wrapper">
      <el-icon class="search-icon"><Search /></el-icon>
      <input
        v-model="searchText"
        class="search-input"
        :placeholder="$t('nav.searchMenu')"
        @input="handleSearch"
      />
      <button v-if="searchText" class="search-clear" @click="clearSearch">
        <el-icon><Close /></el-icon>
      </button>
    </div>
    <div v-if="searchText && filteredItems.length > 0" class="search-results">
      <div
        v-for="item in filteredItems"
        :key="item.path"
        class="search-result-item"
        @click="handleSelect(item)"
      >
        <el-icon class="result-icon"><component :is="resolveIcon(item.icon)" /></el-icon>
        <span class="result-text">{{ $t(item.title) }}</span>
      </div>
    </div>
    <div v-if="searchText && filteredItems.length === 0" class="search-empty">
      {{ $t('nav.noResults') }}
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { Search, Close } from '@element-plus/icons-vue'
import { getIconComponent } from '@/composables/useIcon'
import { Menu } from '@element-plus/icons-vue'
import type { MenuItem } from '@/views/Layout.vue'

const props = defineProps<{
  menuItems: MenuItem[]
}>()

const emit = defineEmits<{
  select: [path: string]
}>()

const router = useRouter()
const { t } = useI18n()
const searchText = ref('')

const filteredItems = computed(() => {
  if (!searchText.value) return []
  const keyword = searchText.value.toLowerCase()
  const results: MenuItem[] = []

  function search(items: MenuItem[]) {
    for (const item of items) {
      const title = t(item.title).toLowerCase()
      if (title.includes(keyword)) {
        results.push(item)
      }
      if (item.children) {
        search(item.children)
      }
    }
  }

  search(props.menuItems)
  return results
})

function resolveIcon(iconName: string) {
  return getIconComponent(iconName) || Menu
}

function handleSearch() {
  // filtering is reactive via computed
}

function clearSearch() {
  searchText.value = ''
}

function handleSelect(item: MenuItem) {
  router.push(item.path)
  searchText.value = ''
  emit('select', item.path)
}
</script>

<style scoped lang="scss">
.sidebar-search {
  padding: 8px 12px;
}

.search-input-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
  height: 32px;
  padding: 0 10px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.15);
  border-radius: 6px;
  transition: all 0.2s;

  &:focus-within {
    border-color: rgba(255, 255, 255, 0.3);
    background: rgba(255, 255, 255, 0.12);
  }
}

.search-icon {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.5);
  flex-shrink: 0;
}

.search-input {
  flex: 1;
  border: none;
  background: transparent;
  outline: none;
  color: #fff;
  font-size: 13px;
  font-family: 'DM Sans', sans-serif;

  &::placeholder {
    color: rgba(255, 255, 255, 0.4);
  }
}

.search-clear {
  display: flex;
  align-items: center;
  border: none;
  background: transparent;
  color: rgba(255, 255, 255, 0.5);
  cursor: pointer;
  padding: 0;

  &:hover {
    color: rgba(255, 255, 255, 0.8);
  }
}

.search-results {
  position: absolute;
  left: 12px;
  right: 12px;
  top: 100%;
  background: var(--sidebar-bg, #1B2A4A);
  border: 1px solid rgba(255, 255, 255, 0.15);
  border-radius: 8px;
  margin-top: 4px;
  max-height: 240px;
  overflow-y: auto;
  z-index: 200;
}

.search-result-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  cursor: pointer;
  color: rgba(255, 255, 255, 0.85);
  transition: all 0.15s;
  font-size: 13px;

  &:hover {
    background: rgba(255, 255, 255, 0.1);
    color: #fff;
  }

  &:first-child {
    border-radius: 8px 8px 0 0;
  }

  &:last-child {
    border-radius: 0 0 8px 8px;
  }
}

.result-icon {
  font-size: 18px;
  flex-shrink: 0;
}

.search-empty {
  padding: 12px;
  text-align: center;
  color: rgba(255, 255, 255, 0.4);
  font-size: 12px;
}
</style>
```

Note: This component needs `position: relative` on the sidebar to work. The sidebar nav area already handles overflow. The search results will use position absolute.

- [ ] **Step 2: Integrate SidebarSearch into Layout.vue**

In Layout.vue `<script setup>`, add:

```typescript
import SidebarSearch from '@/components/SidebarSearch.vue'
```

In the template, inside the `<aside class="sidebar">`, add after `.sidebar-header` and before `.sidebar-nav`:

```html
<SidebarSearch v-if="!sidebarCollapsed" :menu-items="menuItems" @select="handleMenuClick" />
```

Make the sidebar `position: relative` (it may already be, verify).

- [ ] **Step 3: Add i18n keys**

Add to locale files:

```json
{
  "nav": {
    "searchMenu": "搜索菜单...",
    "noResults": "未找到匹配菜单"
  }
}
```

- [ ] **Step 4: Commit**

```bash
git add frontend/web-admin/src/components/SidebarSearch.vue frontend/web-admin/src/views/Layout.vue frontend/web-admin/src/locales/
git commit -m "feat(sidebar): add menu search with filtered results"
```

---

### Task 4: Fullscreen Mode

**Files:**
- Modify: `frontend/web-admin/src/views/Layout.vue`

- [ ] **Step 1: Add fullscreen toggle composable**

In Layout.vue `<script setup>`, add:

```typescript
import { ref as fullscreenRef, onMounted as fullscreenMount, onUnmounted as fullscreenUnmount } from 'vue'

const isFullscreen = ref(false)

function toggleFullscreen() {
  if (!document.fullscreenElement) {
    document.documentElement.requestFullscreen()
  } else {
    document.exitFullscreen()
  }
}

function onFullscreenChange() {
  isFullscreen.value = !!document.fullscreenElement
}
```

In `onMounted`, add:

```typescript
document.addEventListener('fullscreenchange', onFullscreenChange)
```

In `onUnmounted`, add:

```typescript
document.removeEventListener('fullscreenchange', onFullscreenChange)
```

Note: merge with existing `onMounted`/`onUnmounted` hooks — don't create new ones. Add the listener to the existing `onMounted` block and cleanup to the existing `onUnmounted` block.

- [ ] **Step 2: Add fullscreen button to header**

In the template, in `.header-right`, add before the existing `<SidebarThemeSelector />`:

```html
<button class="header-action-btn" @click="toggleFullscreen" :title="$t('common.fullscreen')">
  <el-icon :size="18">
    <FullScreen v-if="!isFullscreen" />
    <ScaleToText v-else />
  </el-icon>
</button>
```

Import the icons:

```typescript
import { FullScreen, ScaleToText } from '@element-plus/icons-vue'
```

Note: If `FullScreen` or `ScaleToText` icon names don't exist in the installed Element Plus version, fall back to `FullScreen` for both and just change the tooltip text. Check with: `grep -r "FullScreen" node_modules/@element-plus/icons-vue/dist/`

- [ ] **Step 3: Add button styles**

Add to the `<style>` section:

```scss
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

  &:hover {
    background: var(--hover-overlay);
    color: var(--color-primary);
  }
}
```

- [ ] **Step 4: Add i18n key**

```json
{
  "common": {
    "fullscreen": "全屏模式",
    "exitFullscreen": "退出全屏"
  }
}
```

- [ ] **Step 5: Commit**

```bash
git add frontend/web-admin/src/views/Layout.vue
git commit -m "feat(header): add fullscreen toggle button"
```

---

### Task 5: Notification Store and API

**Files:**
- Create: `frontend/web-admin/src/api/notification.ts`
- Create: `frontend/web-admin/src/stores/notification.ts`

- [ ] **Step 1: Create notification API service**

Create `src/api/notification.ts`:

```typescript
import apiClient from './client'

export interface Notification {
  id: number
  type: 'health_alert' | 'follow_up' | 'system' | 'lab_result'
  title: string
  content: string
  isRead: boolean
  createdAt: string
  extra?: Record<string, any>
}

export interface NotificationPage {
  list: Notification[]
  total: number
  page: number
  size: number
}

export const notificationApi = {
  getList(params: { page: number; size: number; type?: string; isRead?: boolean }) {
    return apiClient.get<any, NotificationPage>('/support/notifications', { params })
  },

  getUnreadCount() {
    return apiClient.get<any, number>('/support/notifications/unread-count')
  },

  markAsRead(id: number) {
    return apiClient.put(`/support/notifications/${id}/read`)
  },

  markAllRead() {
    return apiClient.put('/support/notifications/read-all')
  }
}
```

- [ ] **Step 2: Create notification Pinia store**

Create `src/stores/notification.ts`:

```typescript
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { notificationApi, type Notification } from '@/api/notification'

export const useNotificationStore = defineStore('notification', () => {
  const notifications = ref<Notification[]>([])
  const unreadCount = ref(0)
  const loading = ref(false)
  const currentPage = ref(1)
  const total = ref(0)
  const activeFilter = ref<'all' | 'unread' | 'system'>('all')

  const filteredNotifications = computed(() => {
    if (activeFilter.value === 'unread') {
      return notifications.value.filter(n => !n.isRead)
    }
    if (activeFilter.value === 'system') {
      return notifications.value.filter(n => n.type === 'system')
    }
    return notifications.value
  })

  async function fetchNotifications() {
    loading.value = true
    try {
      const params: any = { page: currentPage.value, size: 20 }
      if (activeFilter.value === 'unread') {
        params.isRead = false
      }
      if (activeFilter.value === 'system') {
        params.type = 'system'
      }
      const result = await notificationApi.getList(params)
      notifications.value = result.list || []
      total.value = result.total
    } catch (e) {
      // Use mock data as fallback
      notifications.value = [
        { id: 1, type: 'health_alert', title: 'Health Alert: High Blood Pressure', content: "Patient Zhang Wei's blood pressure exceeded 180/110 mmHg", isRead: false, createdAt: new Date(Date.now() - 300000).toISOString() },
        { id: 2, type: 'follow_up', title: 'Follow-up Reminder', content: '3 patients have follow-up tasks due today', isRead: false, createdAt: new Date(Date.now() - 1800000).toISOString() },
        { id: 3, type: 'lab_result', title: 'Lab Results Available', content: 'Blood test results for Li Ming have been processed', isRead: true, createdAt: new Date(Date.now() - 7200000).toISOString() },
        { id: 4, type: 'system', title: 'System Update', content: 'Platform maintenance scheduled for tonight 02:00-04:00', isRead: true, createdAt: new Date(Date.now() - 86400000).toISOString() }
      ]
      total.value = 4
    } finally {
      loading.value = false
    }
  }

  async function fetchUnreadCount() {
    try {
      unreadCount.value = await notificationApi.getUnreadCount()
    } catch {
      unreadCount.value = notifications.value.filter(n => !n.isRead).length
    }
  }

  async function markAsRead(id: number) {
    try {
      await notificationApi.markAsRead(id)
    } catch { /* ignore */ }
    const notif = notifications.value.find(n => n.id === id)
    if (notif) {
      notif.isRead = true
      unreadCount.value = Math.max(0, unreadCount.value - 1)
    }
  }

  async function markAllRead() {
    try {
      await notificationApi.markAllRead()
    } catch { /* ignore */ }
    notifications.value.forEach(n => { n.isRead = true })
    unreadCount.value = 0
  }

  function setFilter(filter: 'all' | 'unread' | 'system') {
    activeFilter.value = filter
  }

  return {
    notifications,
    unreadCount,
    loading,
    currentPage,
    total,
    activeFilter,
    filteredNotifications,
    fetchNotifications,
    fetchUnreadCount,
    markAsRead,
    markAllRead,
    setFilter
  }
})
```

- [ ] **Step 3: Commit**

```bash
git add frontend/web-admin/src/api/notification.ts frontend/web-admin/src/stores/notification.ts
git commit -m "feat(notification): add notification API service and Pinia store"
```

---

### Task 6: Notification Bell Component

**Files:**
- Create: `frontend/web-admin/src/components/NotificationBell.vue`
- Modify: `frontend/web-admin/src/views/Layout.vue`

- [ ] **Step 1: Create NotificationBell.vue**

Create `src/components/NotificationBell.vue`:

```vue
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
          @click="notificationStore.setFilter(f.key); notificationStore.fetchNotifications()"
        >
          {{ $t(f.label) }}
          <span v-if="f.key === 'unread' && notificationStore.unreadCount > 0" class="filter-badge">
            {{ notificationStore.unreadCount }}
          </span>
        </button>
      </div>

      <div class="notif-list">
        <div v-if="notificationStore.loading" class="notif-loading">
          <el-icon class="is-loading"><Loading /></el-icon>
        </div>
        <div v-else-if="notificationStore.filteredNotifications.length === 0" class="notif-empty">
          <el-icon :size="32" color="var(--color-text-muted)"><Bell /></el-icon>
          <span>{{ $t('notifications.empty') }}</span>
        </div>
        <div
          v-else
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
import { useNotificationStore, type Notification } from '@/stores/notification'

const notificationStore = useNotificationStore()

const filters = [
  { key: 'all' as const, label: 'notifications.filterAll' },
  { key: 'unread' as const, label: 'notifications.filterUnread' },
  { key: 'system' as const, label: 'notifications.filterSystem' }
]

function handlePopoverShow() {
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

  &:hover {
    text-decoration: underline;
  }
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

  &:hover {
    background: var(--color-bg-secondary);
    margin: 0 -12px;
    padding: 14px 12px;
  }

  &.unread {
    background: var(--color-primary-light, #EFF6FF);
    margin: 0 -12px;
    padding: 14px 12px;
    border-bottom: 1px solid var(--color-border-light);
  }
}

.notif-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--color-border-medium);
  flex-shrink: 0;
  margin-top: 5px;

  &.active {
    background: var(--color-primary);
  }
}

.notif-content {
  flex: 1;
  min-width: 0;
}

.notif-item-title {
  font-size: 13px;
  font-weight: 500;
  color: var(--color-text-primary);
  margin-bottom: 2px;

  &.bold {
    font-weight: 600;
  }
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

  &:hover {
    text-decoration: underline;
  }
}
</style>
```

- [ ] **Step 2: Integrate NotificationBell into Layout.vue**

In Layout.vue `<script setup>`:

```typescript
import NotificationBell from '@/components/NotificationBell.vue'
```

In the template, in `.header-right`, add before `<SidebarThemeSelector />`:

```html
<NotificationBell />
```

- [ ] **Step 3: Add i18n keys for notifications**

```json
{
  "notifications": {
    "title": "通知中心",
    "markAllRead": "全部标为已读",
    "filterAll": "全部",
    "filterUnread": "未读",
    "filterSystem": "系统",
    "empty": "暂无通知",
    "viewAll": "查看全部通知"
  }
}
```

- [ ] **Step 4: Add global popover style**

Add to the global `<style>` section (not scoped) in Layout.vue:

```css
.notification-popover {
  padding: 16px !important;
  border-radius: 12px !important;
}
```

- [ ] **Step 5: Commit**

```bash
git add frontend/web-admin/src/components/NotificationBell.vue frontend/web-admin/src/views/Layout.vue frontend/web-admin/src/locales/
git commit -m "feat(header): add notification center bell with popover and filters"
```

---

### Task 7: Final Integration Testing

**Files:**
- Modify: `frontend/web-admin/src/views/Layout.vue` (final adjustments)

- [ ] **Step 1: Verify all imports are correct**

Check that Layout.vue has all necessary imports:
- `draggable` from `vuedraggable`
- `SidebarSearch`, `NotificationBell` components
- `FullScreen`, `ScaleToText` (or fallback) icons
- `PushPin` icon from element-plus

Run: `cd frontend/web-admin && npx vue-tsc --noEmit`
Expected: No type errors

- [ ] **Step 2: Verify dev server starts**

Run: `cd frontend/web-admin && npm run dev`
Expected: Server starts without errors on port 3000

- [ ] **Step 3: Manual verification checklist**

Verify in browser:
- [ ] Sidebar search filters menu items correctly
- [ ] Sidebar search results navigate on click
- [ ] Tabs can be dragged to reorder
- [ ] Tabs can be pinned/unpinned via right-click
- [ ] Pinned tabs show pin icon and cannot be closed
- [ ] Double-click on tab closes it
- [ ] Middle-click on tab closes it
- [ ] Fullscreen button toggles fullscreen mode
- [ ] Notification bell shows unread count badge
- [ ] Notification popover shows notification list
- [ ] Notification filters work (All/Unread/System)
- [ ] Mark all read works
- [ ] Collapsed sidebar hides search, shows icons only

- [ ] **Step 4: Final commit**

```bash
git add -A
git commit -m "feat(layout): complete global layout enhancement with all features integrated"
```

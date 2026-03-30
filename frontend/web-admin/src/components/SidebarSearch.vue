<template>
  <div v-if="!collapsed" class="sidebar-search">
    <div class="search-input-wrapper" :class="{ focused: isFocused }">
      <el-icon class="search-icon"><Search /></el-icon>
      <input
        v-model="searchText"
        class="search-input"
        :placeholder="$t('nav.searchMenu')"
        @focus="isFocused = true"
        @blur="handleBlur"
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
        @mousedown.prevent="handleSelect(item)"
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

interface MenuItem {
  path: string
  title: string
  icon: string
  badge?: string
  children?: MenuItem[]
}

const props = defineProps<{
  menuItems: MenuItem[]
  collapsed: boolean
}>()

const emit = defineEmits<{
  select: [path: string]
}>()

const router = useRouter()
const { t } = useI18n()
const searchText = ref('')
const isFocused = ref(false)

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

function handleBlur() {
  isFocused.value = false
  // Delay clear so click on results can fire
  setTimeout(() => {
    if (!isFocused.value) {
      searchText.value = ''
    }
  }, 200)
}

function clearSearch() {
  searchText.value = ''
}

function handleSelect(item: MenuItem) {
  router.push(item.path)
  searchText.value = ''
  isFocused.value = false
  emit('select', item.path)
}
</script>

<style scoped lang="scss">
.sidebar-search {
  padding: 8px 12px;
  position: relative;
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

  &.focused {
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
  top: 44px;
  background: #1B2A4A;
  border: 1px solid rgba(255, 255, 255, 0.15);
  border-radius: 8px;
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

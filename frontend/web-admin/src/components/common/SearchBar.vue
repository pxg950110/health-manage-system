<template>
  <div class="search-bar">
    <div class="search-input-wrapper">
      <el-icon class="search-input-icon"><Search /></el-icon>
      <input
        v-model="searchValue"
        :placeholder="placeholder || $t('common.search') + '...'"
        class="search-input"
        @keyup.enter="handleSearch"
      />
      <button v-if="searchValue" class="search-clear-btn" @click="handleClear" type="button">
        <el-icon><Close /></el-icon>
      </button>
    </div>
    <el-button type="primary" class="search-btn" @click="handleSearch">
      {{ $t('common.search') }}
    </el-button>
    <el-button v-if="showReset" @click="handleReset">
      {{ $t('common.reset') }}
    </el-button>
    <slot name="extra"></slot>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { Search, Close } from '@element-plus/icons-vue'

const props = defineProps<{
  modelValue?: string
  placeholder?: string
  showReset?: boolean
}>()

const emit = defineEmits<{
  (e: 'update:modelValue', value: string): void
  (e: 'search', value: string): void
  (e: 'reset'): void
}>()

const searchValue = ref(props.modelValue || '')

watch(() => props.modelValue, (val) => {
  searchValue.value = val || ''
})

watch(searchValue, (val) => {
  emit('update:modelValue', val)
})

const handleSearch = () => {
  emit('search', searchValue.value)
}

const handleClear = () => {
  searchValue.value = ''
  emit('update:modelValue', '')
}

const handleReset = () => {
  searchValue.value = ''
  emit('reset')
}
</script>

<style scoped>
.search-bar {
  display: flex;
  gap: 10px;
  align-items: center;
  margin-bottom: 16px;
}

.search-input-wrapper {
  position: relative;
  width: 300px;
}

.search-input-icon {
  position: absolute;
  left: 10px;
  top: 50%;
  transform: translateY(-50%);
  color: var(--color-text-tertiary);
  font-size: 16px;
  pointer-events: none;
  z-index: 1;
}

.search-input {
  width: 100%;
  height: 36px;
  padding: 0 32px 0 34px;
  border: 1px solid var(--color-border-light);
  border-radius: 8px;
  background: var(--color-bg-elevated);
  color: var(--color-text-primary);
  font-size: 14px;
  outline: none;
  transition: border-color var(--transition-fast), box-shadow var(--transition-fast);
  box-sizing: border-box;
}

.search-input::placeholder {
  color: var(--color-text-tertiary);
}

.search-input:focus {
  border-color: var(--color-primary);
  box-shadow: 0 0 0 3px var(--color-primary-bg);
}

.search-clear-btn {
  position: absolute;
  right: 6px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  padding: 4px;
  cursor: pointer;
  color: var(--color-text-tertiary);
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  transition: color var(--transition-fast), background var(--transition-fast);
}

.search-clear-btn:hover {
  color: var(--color-text-secondary);
  background: var(--color-bg-secondary);
}

.search-btn {
  border-radius: 8px;
}
</style>

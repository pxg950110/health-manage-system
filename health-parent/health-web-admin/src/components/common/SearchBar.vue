<template>
  <div class="search-bar">
    <el-input
      v-model="searchValue"
      :placeholder="placeholder"
      :prefix-icon="Search"
      clearable
      @keyup.enter="handleSearch"
      @clear="handleSearch"
      style="width: 300px"
    />
    <el-button type="primary" @click="handleSearch">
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
import { Search } from '@element-plus/icons-vue'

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
</style>

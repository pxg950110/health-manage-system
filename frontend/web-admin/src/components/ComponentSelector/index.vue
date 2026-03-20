<template>
  <div class="component-selector">
    <div class="selector-header">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索组件"
        :prefix-icon="Search"
        clearable
        style="width: 300px"
      />
      <el-select
        v-model="selectedCategory"
        placeholder="选择分类"
        clearable
        style="width: 200px"
      >
        <el-option label="全部" value="" />
        <el-option label="监测组件" value="monitor" />
        <el-option label="评估组件" value="assessment" />
        <el-option label="计划组件" value="plan" />
        <el-option label="其他组件" value="other" />
      </el-select>
    </div>

    <div class="selector-content">
      <!-- 分类标签页 -->
      <el-tabs v-model="activeCategory">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="监测组件" name="monitor" />
        <el-tab-pane label="评估组件" name="assessment" />
        <el-tab-pane label="计划组件" name="plan" />
        <el-tab-pane label="其他组件" name="other" />
      </el-tabs>

      <!-- 组件列表 -->
      <div class="components-grid">
        <div
          v-for="component in filteredComponents"
          :key="component.id"
          class="component-item"
          :class="{ selected: isSelected(component.id) }"
          @click="handleSelect(component)"
        >
          <div class="component-icon" :style="{ background: getCategoryColor(component.category) }">
            <el-icon :size="20">
              <component :is="component.icon" />
            </el-icon>
          </div>
          <div class="component-info">
            <h4>{{ component.name }}</h4>
            <p>{{ component.description }}</p>
          </div>
          <el-icon v-if="isSelected(component.id)" class="check-icon" :size="20">
            <CircleCheckFilled />
          </el-icon>
        </div>
      </div>

      <!-- 空状态 -->
      <el-empty
        v-if="filteredComponents.length === 0"
        description="暂无匹配的组件"
        :image-size="120"
      />
    </div>

    <!-- 已选择的组件 -->
    <div v-if="selectedComponents.length > 0" class="selected-section">
      <div class="selected-header">
        <h4>已选择 {{ selectedComponents.length }} 个组件</h4>
      </div>
      <div class="selected-list">
        <el-tag
          v-for="component in selectedComponents"
          :key="component.id"
          closable
          @close="handleRemove(component.id)"
          style="margin-right: 8px; margin-bottom: 8px"
        >
          {{ component.name }}
        </el-tag>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { Search, CircleCheckFilled } from '@element-plus/icons-vue'
import { useChronicDiseaseStore } from '@/stores/chronic-disease'
import type { ComponentLibrary } from '@/types/chronic-disease'

interface Props {
  modelValue?: string[] // 已选择的组件ID列表
  multiple?: boolean // 是否多选
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: () => [],
  multiple: true
})

const emit = defineEmits<{
  'update:modelValue': [value: string[]]
  'select': [component: ComponentLibrary]
  'remove': [componentId: string]
}>()

const store = useChronicDiseaseStore()

// 搜索和筛选
const searchKeyword = ref('')
const selectedCategory = ref('')
const activeCategory = ref('all')

// 本地选中的组件ID
const selectedIds = ref<string[]>([...props.modelValue])

// 监听外部变化
watch(
  () => props.modelValue,
  (newValue) => {
    selectedIds.value = [...newValue]
  }
)

// 计算属性：过滤后的组件列表
const filteredComponents = computed(() => {
  let components = store.componentLibraries

  // 按分类筛选
  if (activeCategory.value !== 'all') {
    components = components.filter(c => c.category === activeCategory.value)
  }

  if (selectedCategory.value) {
    components = components.filter(c => c.category === selectedCategory.value)
  }

  // 按关键词筛选
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    components = components.filter(c =>
      c.name.toLowerCase().includes(keyword) ||
      c.description.toLowerCase().includes(keyword)
    )
  }

  return components
})

// 已选择的组件详情
const selectedComponents = computed(() => {
  return selectedIds.value
    .map(id => store.getComponentById(id))
    .filter(Boolean) as ComponentLibrary[]
})

// 判断是否已选择
function isSelected(componentId: string): boolean {
  return selectedIds.value.includes(componentId)
}

// 选择组件
function handleSelect(component: ComponentLibrary) {
  if (props.multiple) {
    // 多选模式
    const index = selectedIds.value.indexOf(component.id)
    if (index > -1) {
      selectedIds.value.splice(index, 1)
    } else {
      selectedIds.value.push(component.id)
    }
  } else {
    // 单选模式
    selectedIds.value = [component.id]
  }

  emit('update:modelValue', [...selectedIds.value])
  emit('select', component)
}

// 移除组件
function handleRemove(componentId: string) {
  const index = selectedIds.value.indexOf(componentId)
  if (index > -1) {
    selectedIds.value.splice(index, 1)
    emit('update:modelValue', [...selectedIds.value])
    emit('remove', componentId)
  }
}

// 获取分类颜色
function getCategoryColor(category: string): string {
  const map: Record<string, string> = {
    monitor: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    assessment: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
    plan: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
    other: 'linear-gradient(135deg, #a8edea 0%, #fed6e3 100%)'
  }
  return map[category] || '#667eea'
}
</script>

<style scoped lang="scss">
.component-selector {
  .selector-header {
    display: flex;
    gap: 16px;
    margin-bottom: 16px;
  }

  .selector-content {
    .components-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
      gap: 16px;
      margin-top: 16px;
      max-height: 400px;
      overflow-y: auto;
      padding: 4px;
    }

    .component-item {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 12px;
      border: 2px solid var(--el-border-color);
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.3s ease;
      position: relative;

      &:hover {
        border-color: var(--el-color-primary);
        background: var(--el-color-primary-light-9);
      }

      &.selected {
        border-color: var(--el-color-primary);
        background: var(--el-color-primary-light-8);
      }

      .component-icon {
        width: 40px;
        height: 40px;
        border-radius: 8px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: white;
        flex-shrink: 0;
      }

      .component-info {
        flex: 1;
        min-width: 0;

        h4 {
          margin: 0 0 4px 0;
          font-size: 14px;
          font-weight: 600;
          color: var(--el-text-color-primary);
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }

        p {
          margin: 0;
          font-size: 12px;
          color: var(--el-text-color-secondary);
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }
      }

      .check-icon {
        color: var(--el-color-primary);
      }
    }
  }

  .selected-section {
    margin-top: 20px;
    padding-top: 20px;
    border-top: 1px solid var(--el-border-color-lighter);

    .selected-header {
      margin-bottom: 12px;

      h4 {
        margin: 0;
        font-size: 14px;
        font-weight: 600;
        color: var(--el-text-color-primary);
      }
    }
  }
}
</style>

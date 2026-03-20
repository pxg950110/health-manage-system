<template>
  <div class="dynamic-form">
    <el-form
      :label-width="labelWidth"
      :label-position="labelPosition"
    >
      <el-form-item
        v-for="schema in schema"
        :key="schema.name"
        :label="schema.label"
        :required="schema.validation?.required"
      >
        <!-- 字符串类型 -->
        <el-input
          v-if="schema.type === 'string'"
          :model-value="localValue[schema.name]"
          @update:model-value="updateValue(schema.name, $event)"
          :placeholder="`请输入${schema.label}`"
        />

        <!-- 数字类型 -->
        <el-input-number
          v-else-if="schema.type === 'number'"
          :model-value="localValue[schema.name]"
          @update:model-value="updateValue(schema.name, $event)"
          :min="schema.validation?.min"
          :max="schema.validation?.max"
          style="width: 100%"
        />

        <!-- 布尔类型 -->
        <el-switch
          v-else-if="schema.type === 'boolean'"
          :model-value="localValue[schema.name]"
          @update:model-value="updateValue(schema.name, $event)"
        />

        <!-- 选择类型 -->
        <el-select
          v-else-if="schema.type === 'select'"
          :model-value="localValue[schema.name]"
          @update:model-value="updateValue(schema.name, $event)"
          :placeholder="`请选择${schema.label}`"
          style="width: 100%"
        >
          <el-option
            v-for="option in schema.options"
            :key="option"
            :label="option"
            :value="option"
          />
        </el-select>

        <!-- 颜色类型 -->
        <div v-else-if="schema.type === 'color'" class="color-input">
          <el-input
            :model-value="localValue[schema.name]"
            @update:model-value="updateValue(schema.name, $event)"
            :placeholder="`请输入${schema.label}`"
            style="flex: 1"
          />
          <el-color-picker
            :model-value="localValue[schema.name]"
            @update:model-value="updateValue(schema.name, $event)"
          />
        </div>

        <!-- 描述文字 -->
        <div v-if="schema.description" class="field-description">
          {{ schema.description }}
        </div>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, computed } from 'vue'
import type { PropSchema } from '@/types/chronic-disease'

interface Props {
  schema: PropSchema[]
  modelValue?: Record<string, any>
  labelWidth?: string
  labelPosition?: 'left' | 'right' | 'top'
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: () => ({}),
  labelWidth: '120px',
  labelPosition: 'right'
})

const emit = defineEmits<{
  'update:modelValue': [value: Record<string, any>]
}>()

// 本地值
const localValue = ref<Record<string, any>>({})

// 初始化本地值
watch(
  () => props.modelValue,
  (newValue) => {
    localValue.value = { ...newValue }
  },
  { immediate: true, deep: true }
)

// 更新值
function updateValue(name: string, value: any) {
  localValue.value[name] = value
  emit('update:modelValue', { ...localValue.value })
}
</script>

<style scoped lang="scss">
.dynamic-form {
  .color-input {
    display: flex;
    gap: 8px;
    align-items: center;
  }

  .field-description {
    margin-top: 4px;
    font-size: 12px;
    color: var(--el-text-color-secondary);
    line-height: 1.5;
  }
}
</style>

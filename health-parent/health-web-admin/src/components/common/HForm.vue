<template>
  <el-form
    ref="formRef"
    :model="formData"
    :rules="rules"
    :label-width="labelWidth"
    :label-position="labelPosition"
    :disabled="disabled"
  >
    <el-row :gutter="gutter">
      <template v-for="item in formItems" :key="item.prop">
        <el-col :span="item.span || 24">
          <el-form-item :label="item.label" :prop="item.prop">
            <!-- 输入框 -->
            <el-input
              v-if="item.type === 'input'"
              v-model="formData[item.prop]"
              :placeholder="item.placeholder || `请输入${item.label}`"
              :clearable="item.clearable !== false"
              :disabled="item.disabled"
              :type="item.inputType || 'text'"
              :rows="item.rows"
              :maxlength="item.maxlength"
              :show-word-limit="item.showWordLimit"
            />

            <!-- 文本域 -->
            <el-input
              v-else-if="item.type === 'textarea'"
              v-model="formData[item.prop]"
              type="textarea"
              :placeholder="item.placeholder || `请输入${item.label}`"
              :rows="item.rows || 4"
              :maxlength="item.maxlength"
              :show-word-limit="item.showWordLimit"
            />

            <!-- 数字输入 -->
            <el-input-number
              v-else-if="item.type === 'number'"
              v-model="formData[item.prop]"
              :min="item.min"
              :max="item.max"
              :step="item.step"
              :precision="item.precision"
              :disabled="item.disabled"
              class="w-full"
            />

            <!-- 选择器 -->
            <el-select
              v-else-if="item.type === 'select'"
              v-model="formData[item.prop]"
              :placeholder="item.placeholder || `请选择${item.label}`"
              :clearable="item.clearable !== false"
              :disabled="item.disabled"
              :multiple="item.multiple"
              class="w-full"
            >
              <el-option
                v-for="opt in item.options"
                :key="opt.value"
                :label="opt.label"
                :value="opt.value"
              />
            </el-select>

            <!-- 日期选择 -->
            <el-date-picker
              v-else-if="item.type === 'date'"
              v-model="formData[item.prop]"
              type="date"
              :placeholder="item.placeholder || `请选择${item.label}`"
              :format="item.format || 'YYYY-MM-DD'"
              :value-format="item.valueFormat || 'YYYY-MM-DD'"
              class="w-full"
            />

            <!-- 日期范围 -->
            <el-date-picker
              v-else-if="item.type === 'daterange'"
              v-model="formData[item.prop]"
              type="daterange"
              range-separator="-"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              :format="item.format || 'YYYY-MM-DD'"
              :value-format="item.valueFormat || 'YYYY-MM-DD'"
              class="w-full"
            />

            <!-- 时间选择 -->
            <el-time-picker
              v-else-if="item.type === 'time'"
              v-model="formData[item.prop]"
              :placeholder="item.placeholder || `请选择${item.label}`"
              class="w-full"
            />

            <!-- 开关 -->
            <el-switch
              v-else-if="item.type === 'switch'"
              v-model="formData[item.prop]"
              :active-text="item.activeText"
              :inactive-text="item.inactiveText"
              :disabled="item.disabled"
            />

            <!-- 单选框 -->
            <el-radio-group
              v-else-if="item.type === 'radio'"
              v-model="formData[item.prop]"
              :disabled="item.disabled"
            >
              <el-radio
                v-for="opt in item.options"
                :key="opt.value"
                :label="opt.value"
              >
                {{ opt.label }}
              </el-radio>
            </el-radio-group>

            <!-- 复选框 -->
            <el-checkbox-group
              v-else-if="item.type === 'checkbox'"
              v-model="formData[item.prop]"
              :disabled="item.disabled"
            >
              <el-checkbox
                v-for="opt in item.options"
                :key="opt.value"
                :label="opt.value"
              >
                {{ opt.label }}
              </el-checkbox>
            </el-checkbox-group>

            <!-- 文件上传 -->
            <el-upload
              v-else-if="item.type === 'upload'"
              :action="item.action"
              :headers="item.headers"
              :list-type="item.listType || 'picture-card'"
              :limit="item.limit"
              :on-success="(res) => handleUploadSuccess(res, item.prop)"
              :on-remove="(file) => handleUploadRemove(file, item.prop)"
              :file-list="item.fileList"
            >
              <el-icon><Plus /></el-icon>
            </el-upload>

            <!-- 自定义插槽 -->
            <slot v-else-if="item.type === 'slot'" :name="item.prop" :item="item" />

            <!-- 默认显示 -->
            <span v-else>{{ formData[item.prop] }}</span>
          </el-form-item>
        </el-col>
      </template>
    </el-row>
  </el-form>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'

interface FormOption {
  label: string
  prop: string
  type: 'input' | 'textarea' | 'number' | 'select' | 'date' | 'daterange' | 'time' | 'switch' | 'radio' | 'checkbox' | 'upload' | 'slot'
  span?: number
  placeholder?: string
  clearable?: boolean
  disabled?: boolean
  inputType?: string
  rows?: number
  maxlength?: number
  showWordLimit?: boolean
  min?: number
  max?: number
  step?: number
  precision?: number
  options?: Array<{ label: string; value: any }>
  multiple?: boolean
  format?: string
  valueFormat?: string
  activeText?: string
  inactiveText?: string
  action?: string
  headers?: Record<string, string>
  listType?: 'text' | 'picture' | 'picture-card'
  limit?: number
  fileList?: any[]
}

interface Props {
  formItems: FormOption[]
  modelValue: Record<string, any>
  rules?: FormRules
  labelWidth?: string
  labelPosition?: 'left' | 'right' | 'top'
  disabled?: boolean
  gutter?: number
}

const props = withDefaults(defineProps<Props>(), {
  labelWidth: '100px',
  labelPosition: 'right',
  disabled: false,
  gutter: 20
})

const emit = defineEmits<{
  'update:modelValue': [value: Record<string, any>]
}>()

const formRef = ref<FormInstance>()
const formData = reactive<Record<string, any>>(props.modelValue)

function handleUploadSuccess(response: any, prop: string) {
  formData[prop] = response.data?.url || response.url
}

function handleUploadRemove(file: any, prop: string) {
  // 处理文件移除
}

async function validate() {
  return await formRef.value?.validate()
}

function resetFields() {
  formRef.value?.resetFields()
}

function clearValidate() {
  formRef.value?.clearValidate()
}

defineExpose({
  formRef,
  validate,
  resetFields,
  clearValidate
})
</script>

<style lang="scss" scoped>
.w-full {
  width: 100%;
}
</style>

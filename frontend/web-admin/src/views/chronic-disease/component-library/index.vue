<template>
  <div class="component-library">
    <el-page-header @back="goBack">
      <template #content>
        <div class="header-content">
          <h2>组件库管理</h2>
          <p>管理专病系统中可用的组件</p>
        </div>
      </template>
      <template #extra>
        <el-button type="primary" :icon="Plus" @click="handleCreate">
          新增组件
        </el-button>
      </template>
    </el-page-header>

    <div class="content-wrapper">
      <!-- 搜索和筛选 -->
      <div class="filter-section">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索组件名称"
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

      <!-- 分类展示组件 -->
      <div class="categories-container">
        <div
          v-for="(components, category) in filteredComponentsByCategory"
          :key="category"
          class="category-section"
        >
          <div class="category-header">
            <h3>
              <el-icon><component :is="getCategoryIcon(category)" /></el-icon>
              {{ getCategoryName(category) }}
            </h3>
            <el-tag>{{ components.length }} 个组件</el-tag>
          </div>

          <el-row :gutter="20">
            <el-col
              v-for="component in components"
              :key="component.id"
              :xs="24"
              :sm="12"
              :md="8"
              :lg="6"
            >
              <el-card class="component-card" shadow="hover">
                <div class="component-header">
                  <div class="component-icon" :style="{ background: getCategoryColor(category) }">
                    <el-icon :size="24">
                      <component :is="component.icon" />
                    </el-icon>
                  </div>
                  <div class="component-title">
                    <h4>{{ component.name }}</h4>
                    <el-tag size="small" :type="getCategoryType(category)">
                      {{ getCategoryName(category) }}
                    </el-tag>
                  </div>
                </div>

                <div class="component-description">
                  {{ component.description }}
                </div>

                <div class="component-props">
                  <el-tag
                    v-for="prop in component.propsSchema.slice(0, 3)"
                    :key="prop.name"
                    size="small"
                    type="info"
                    style="margin-right: 4px; margin-bottom: 4px"
                  >
                    {{ prop.label }}
                  </el-tag>
                  <el-tag
                    v-if="component.propsSchema.length > 3"
                    size="small"
                    type="info"
                    style="margin-bottom: 4px"
                  >
                    +{{ component.propsSchema.length - 3 }}
                  </el-tag>
                </div>

                <div class="component-actions">
                  <el-button
                    text
                    type="primary"
                    :icon="View"
                    @click="handleView(component)"
                  >
                    查看
                  </el-button>
                  <el-button
                    text
                    type="primary"
                    :icon="Edit"
                    @click="handleEdit(component)"
                  >
                    编辑
                  </el-button>
                  <el-popconfirm
                    title="确定要删除此组件吗？"
                    confirm-button-text="确定"
                    cancel-button-text="取消"
                    @confirm="handleDelete(component.id)"
                  >
                    <template #reference>
                      <el-button text type="danger" :icon="Delete">
                        删除
                      </el-button>
                    </template>
                  </el-popconfirm>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </div>

        <!-- 空状态 -->
        <el-empty
          v-if="Object.keys(filteredComponentsByCategory).length === 0"
          description="暂无组件数据"
        />
      </div>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="组件名称" prop="name">
              <el-input v-model="formData.name" placeholder="请输入组件名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="组件分类" prop="category">
              <el-select v-model="formData.category" placeholder="请选择分类">
                <el-option label="监测组件" value="monitor" />
                <el-option label="评估组件" value="assessment" />
                <el-option label="计划组件" value="plan" />
                <el-option label="其他组件" value="other" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="组件图标" prop="icon">
              <el-input v-model="formData.icon" placeholder="例如: Monitor">
                <template #prepend>
                  <el-icon><component :is="formData.icon || 'Document'" /></el-icon>
                </template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Vue组件名" prop="component">
              <el-input v-model="formData.component" placeholder="例如: VitalSignsMonitor" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="组件描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入组件描述"
          />
        </el-form-item>

        <el-form-item label="属性配置">
          <div class="props-schema-editor">
            <el-button
              type="primary"
              size="small"
              :icon="Plus"
              @click="addProp"
              style="margin-bottom: 12px"
            >
              添加属性
            </el-button>

            <el-table
              :data="formData.propsSchema"
              border
              size="small"
              style="width: 100%"
            >
              <el-table-column label="属性名" width="150">
                <template #default="{ row }">
                  <el-input v-model="row.name" size="small" placeholder="属性名" />
                </template>
              </el-table-column>
              <el-table-column label="标签" width="120">
                <template #default="{ row }">
                  <el-input v-model="row.label" size="small" placeholder="标签" />
                </template>
              </el-table-column>
              <el-table-column label="类型" width="120">
                <template #default="{ row }">
                  <el-select v-model="row.type" size="small">
                    <el-option label="字符串" value="string" />
                    <el-option label="数字" value="number" />
                    <el-option label="布尔" value="boolean" />
                    <el-option label="选择" value="select" />
                    <el-option label="颜色" value="color" />
                  </el-select>
                </template>
              </el-table-column>
              <el-table-column label="默认值" width="120">
                <template #default="{ row }">
                  <el-input v-model="row.default" size="small" placeholder="默认值" />
                </template>
              </el-table-column>
              <el-table-column label="操作" width="80">
                <template #default="{ $index }">
                  <el-button
                    type="danger"
                    :icon="Delete"
                    size="small"
                    text
                    @click="removeProp($index)"
                  />
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- 查看详情对话框 -->
    <el-dialog
      v-model="viewDialogVisible"
      title="组件详情"
      width="700px"
    >
      <div v-if="viewingComponent" class="component-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="组件名称">
            {{ viewingComponent.name }}
          </el-descriptions-item>
          <el-descriptions-item label="组件分类">
            <el-tag :type="getCategoryType(viewingComponent.category)">
              {{ getCategoryName(viewingComponent.category) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="组件图标">
            {{ viewingComponent.icon }}
          </el-descriptions-item>
          <el-descriptions-item label="Vue组件名">
            {{ viewingComponent.component }}
          </el-descriptions-item>
          <el-descriptions-item label="描述" :span="2">
            {{ viewingComponent.description }}
          </el-descriptions-item>
        </el-descriptions>

        <div class="props-preview">
          <h4>属性配置</h4>
          <DynamicForm
            v-if="viewingComponent.propsSchema.length > 0"
            :schema="viewingComponent.propsSchema"
            :model-value="previewProps"
            @update:model-value="previewProps = $event"
          />
          <el-empty v-else description="暂无属性配置" :image-size="80" />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import {
  Plus, Search, View, Edit, Delete,
  Monitor, TrendCharts, Calendar, Document
} from '@element-plus/icons-vue'
import { useChronicDiseaseStore } from '@/stores/chronic-disease'
import type { ComponentLibrary, PropSchema } from '@/types/chronic-disease'
import DynamicForm from '@/components/DynamicForm/index.vue'

const router = useRouter()
const store = useChronicDiseaseStore()

// 搜索和筛选
const searchKeyword = ref('')
const selectedCategory = ref('')

// 对话框
const dialogVisible = ref(false)
const viewDialogVisible = ref(false)
const dialogTitle = ref('新增组件')
const submitting = ref(false)
const formRef = ref<FormInstance>()

// 查看详情
const viewingComponent = ref<ComponentLibrary | null>(null)
const previewProps = ref<Record<string, any>>({})

// 表单数据
const formData = reactive<{
  name: string
  category: 'monitor' | 'assessment' | 'plan' | 'other'
  description: string
  icon: string
  component: string
  propsSchema: PropSchema[]
}>({
  name: '',
  category: 'monitor',
  description: '',
  icon: 'Document',
  component: '',
  propsSchema: []
})

// 编辑时的组件ID
const editingId = ref<string | null>(null)

// 表单验证规则
const formRules: FormRules = {
  name: [
    { required: true, message: '请输入组件名称', trigger: 'blur' }
  ],
  category: [
    { required: true, message: '请选择组件分类', trigger: 'change' }
  ],
  icon: [
    { required: true, message: '请输入组件图标', trigger: 'blur' }
  ],
  component: [
    { required: true, message: '请输入Vue组件名', trigger: 'blur' }
  ]
}

// 计算属性：按分类过滤后的组件
const filteredComponentsByCategory = computed(() => {
  const result: Record<string, ComponentLibrary[]> = {}
  
  Object.entries(store.componentsByCategory).forEach(([category, components]) => {
    let filtered = components
    
    // 按分类筛选
    if (selectedCategory.value && category !== selectedCategory.value) {
      return
    }
    
    // 按关键词筛选
    if (searchKeyword.value) {
      filtered = components.filter(c => 
        c.name.toLowerCase().includes(searchKeyword.value.toLowerCase()) ||
        c.description.toLowerCase().includes(searchKeyword.value.toLowerCase())
      )
    }
    
    if (filtered.length > 0) {
      result[category] = filtered
    }
  })
  
  return result
})

// 获取分类名称
function getCategoryName(category: string): string {
  const map: Record<string, string> = {
    monitor: '监测组件',
    assessment: '评估组件',
    plan: '计划组件',
    other: '其他组件'
  }
  return map[category] || category
}

// 获取分类图标
function getCategoryIcon(category: string) {
  const map: Record<string, any> = {
    monitor: Monitor,
    assessment: TrendCharts,
    plan: Calendar,
    other: Document
  }
  return map[category] || Document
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

// 获取分类标签类型
function getCategoryType(category: string): string {
  const map: Record<string, string> = {
    monitor: 'primary',
    assessment: 'danger',
    plan: 'success',
    other: 'info'
  }
  return map[category] || 'info'
}

// 返回上一页
function goBack() {
  router.push('/chronic-disease/list')
}

// 新增组件
function handleCreate() {
  dialogTitle.value = '新增组件'
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

// 查看组件
function handleView(component: ComponentLibrary) {
  viewingComponent.value = component
  // 设置预览props的默认值
  const defaultProps: Record<string, any> = {}
  component.propsSchema.forEach(schema => {
    defaultProps[schema.name] = schema.default
  })
  previewProps.value = defaultProps
  viewDialogVisible.value = true
}

// 编辑组件
function handleEdit(component: ComponentLibrary) {
  dialogTitle.value = '编辑组件'
  editingId.value = component.id
  Object.assign(formData, {
    name: component.name,
    category: component.category,
    description: component.description,
    icon: component.icon,
    component: component.component,
    propsSchema: JSON.parse(JSON.stringify(component.propsSchema))
  })
  dialogVisible.value = true
}

// 删除组件
async function handleDelete(id: string) {
  try {
    await store.deleteComponent(id)
    ElMessage.success('删除成功')
  } catch (error) {
    ElMessage.error('删除失败')
    console.error(error)
  }
}

// 添加属性
function addProp() {
  formData.propsSchema.push({
    name: '',
    type: 'string',
    label: '',
    default: undefined
  })
}

// 移除属性
function removeProp(index: number) {
  formData.propsSchema.splice(index, 1)
}

// 重置表单
function resetForm() {
  Object.assign(formData, {
    name: '',
    category: 'monitor',
    description: '',
    icon: 'Document',
    component: '',
    propsSchema: []
  })
  formRef.value?.clearValidate()
}

// 提交表单
async function handleSubmit() {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    submitting.value = true
    try {
      const data = {
        name: formData.name,
        category: formData.category,
        description: formData.description,
        icon: formData.icon,
        component: formData.component,
        propsSchema: formData.propsSchema.filter(p => p.name && p.label)
      }
      
      if (editingId.value) {
        await store.updateComponent(editingId.value, data)
        ElMessage.success('更新成功')
      } else {
        await store.createComponent(data)
        ElMessage.success('创建成功')
      }
      
      dialogVisible.value = false
    } catch (error) {
      ElMessage.error(editingId.value ? '更新失败' : '创建失败')
      console.error(error)
    } finally {
      submitting.value = false
    }
  })
}

// 初始化
onMounted(async () => {
  await store.fetchComponentLibraries()
})
</script>

<style scoped lang="scss">
.component-library {
  padding: 20px;
}

.header-content {
  h2 {
    margin: 0 0 8px 0;
    font-size: 24px;
    color: var(--el-text-color-primary);
  }

  p {
    margin: 0;
    font-size: 14px;
    color: var(--el-text-color-secondary);
  }
}

.content-wrapper {
  margin-top: 24px;
}

.filter-section {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
}

.categories-container {
  .category-section {
    margin-bottom: 32px;

    .category-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 16px;
      padding-bottom: 12px;
      border-bottom: 2px solid var(--el-border-color-lighter);

      h3 {
        display: flex;
        align-items: center;
        gap: 8px;
        margin: 0;
        font-size: 18px;
        color: var(--el-text-color-primary);
      }
    }
  }
}

.component-card {
  margin-bottom: 20px;
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-4px);
  }

  .component-header {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 12px;
  }

  .component-icon {
    width: 48px;
    height: 48px;
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: white;
    flex-shrink: 0;
  }

  .component-title {
    flex: 1;

    h4 {
      margin: 0 0 4px 0;
      font-size: 16px;
      font-weight: 600;
    }
  }

  .component-description {
    font-size: 13px;
    color: var(--el-text-color-secondary);
    line-height: 1.5;
    margin-bottom: 12px;
    min-height: 40px;
  }

  .component-props {
    min-height: 32px;
    margin-bottom: 12px;
  }

  .component-actions {
    display: flex;
    justify-content: flex-end;
    gap: 8px;
    padding-top: 12px;
    border-top: 1px solid var(--el-border-color-lighter);
  }
}

.props-schema-editor {
  width: 100%;
}

.component-detail {
  .props-preview {
    margin-top: 24px;
    padding-top: 24px;
    border-top: 1px solid var(--el-border-color-lighter);

    h4 {
      margin: 0 0 16px 0;
      font-size: 16px;
      font-weight: 600;
    }
  }
}
</style>

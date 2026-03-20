<template>
  <div class="chronic-disease-config">
    <el-page-header @back="goBack">
      <template #content>
        <div class="header-content">
          <h2>{{ isEdit ? '编辑专病配置' : '新增专病配置' }}</h2>
          <p>{{ isEdit ? '修改专病的配置信息' : '创建新的专病配置' }}</p>
        </div>
      </template>
      <template #extra>
        <el-button @click="handlePreview" :icon="View">
          预览
        </el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">
          保存
        </el-button>
      </template>
    </el-page-header>

    <div class="config-content">
      <el-row :gutter="24">
        <!-- 左侧：基本信息 -->
        <el-col :span="10">
          <el-card class="info-card" shadow="never">
            <template #header>
              <div class="card-header">
                <span>基本信息</span>
              </div>
            </template>

            <el-form
              ref="formRef"
              :model="formData"
              :rules="formRules"
              label-width="100px"
            >
              <el-form-item label="专病名称" prop="name">
                <el-input v-model="formData.name" placeholder="请输入专病名称" />
              </el-form-item>

              <el-form-item label="专病代码" prop="code">
                <el-input
                  v-model="formData.code"
                  placeholder="请输入专病代码（如：DIABETES）"
                  :disabled="isEdit"
                />
              </el-form-item>

              <el-form-item label="描述" prop="description">
                <el-input
                  v-model="formData.description"
                  type="textarea"
                  :rows="3"
                  placeholder="请输入专病描述"
                />
              </el-form-item>

              <el-form-item label="图标" prop="icon">
                <el-input v-model="formData.icon" placeholder="请输入图标名称">
                  <template #prepend>
                    <el-icon>
                      <component :is="formData.icon || 'Document'" />
                    </el-icon>
                  </template>
                </el-input>
              </el-form-item>

              <el-form-item label="主题色" prop="color">
                <div class="color-picker-wrapper">
                  <el-input v-model="formData.color" placeholder="#667eea">
                    <template #prepend>
                      <el-color-picker
                        v-model="formData.color"
                        :show-alpha="false"
                      />
                    </template>
                  </el-input>
                </div>
              </el-form-item>

              <el-form-item label="状态" prop="status">
                <el-radio-group v-model="formData.status">
                  <el-radio value="active">启用</el-radio>
                  <el-radio value="inactive">停用</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-form>
          </el-card>
        </el-col>

        <!-- 右侧：组件配置 -->
        <el-col :span="14">
          <el-card class="components-card" shadow="never">
            <template #header>
              <div class="card-header">
                <span>组件配置</span>
                <el-button
                  type="primary"
                  size="small"
                  :icon="Plus"
                  @click="showComponentSelector"
                >
                  添加组件
                </el-button>
              </div>
            </template>

            <div v-if="formData.components.length === 0" class="empty-state">
              <el-empty description="暂无组件，请点击上方按钮添加">
                <el-button type="primary" @click="showComponentSelector">
                  添加组件
                </el-button>
              </el-empty>
            </div>

            <div v-else class="components-list">
              <draggable
                v-model="formData.components"
                :animation="150"
                handle=".drag-handle"
                ghost-class="ghost"
                item-key="id"
                @end="handleDragEnd"
              >
                <template #item="{ element: component, index }">
                  <div class="component-item">
                    <div class="component-header">
                      <el-icon class="drag-handle" :size="18">
                        <Rank />
                      </el-icon>
                      <div class="component-icon" :style="{ background: getComponentColor(component.componentId) }">
                        <el-icon :size="16">
                          <component :is="getComponentIcon(component.componentId)" />
                        </el-icon>
                      </div>
                      <div class="component-title">
                        <h4>{{ component.name }}</h4>
                        <el-tag size="small" :type="getComponentTagType(component.componentId)">
                          {{ getComponentCategory(component.componentId) }}
                        </el-tag>
                      </div>
                      <div class="component-actions">
                        <el-switch
                          v-model="component.visible"
                          active-text="显示"
                          inactive-text="隐藏"
                        />
                        <el-button
                          text
                          type="primary"
                          :icon="Setting"
                          @click="editComponentProps(component)"
                        >
                          配置
                        </el-button>
                        <el-button
                          text
                          type="danger"
                          :icon="Delete"
                          @click="removeComponent(index)"
                        >
                          删除
                        </el-button>
                      </div>
                    </div>

                    <div v-if="!component.visible" class="component-hidden-mask">
                      <el-tag type="info">已隐藏</el-tag>
                    </div>
                  </div>
                </template>
              </draggable>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 组件选择器对话框 -->
    <el-dialog
      v-model="componentSelectorVisible"
      title="选择组件"
      width="900px"
      :close-on-click-modal="false"
    >
      <ComponentSelector
        v-model="selectedComponentIds"
        :multiple="true"
      />
      <template #footer>
        <el-button @click="componentSelectorVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmAddComponents">
          确定添加
        </el-button>
      </template>
    </el-dialog>

    <!-- 属性配置对话框 -->
    <el-dialog
      v-model="propsConfigVisible"
      title="配置组件属性"
      width="600px"
      :close-on-click-modal="false"
    >
      <div v-if="editingComponent" class="props-config">
        <el-form label-width="100px">
          <el-form-item label="显示名称">
            <el-input v-model="editingComponent.name" />
          </el-form-item>
        </el-form>

        <el-divider>组件属性</el-divider>

        <DynamicForm
          v-if="editingComponentSchema.length > 0"
          :schema="editingComponentSchema"
          v-model="editingComponent.props"
        />
        <el-empty v-else description="该组件暂无可配置属性" :image-size="80" />
      </div>
      <template #footer>
        <el-button @click="propsConfigVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmPropsConfig">
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- 预览对话框 -->
    <el-dialog
      v-model="previewVisible"
      title="预览专病详情"
      width="90%"
      top="5vh"
      :close-on-click-modal="false"
    >
      <div class="preview-container">
        <div class="preview-header" :style="{ background: formData.color }">
          <h2>{{ formData.name }}</h2>
          <p>{{ formData.description }}</p>
        </div>

        <el-tabs v-model="previewActiveTab" class="preview-tabs">
          <el-tab-pane
            v-for="component in visibleComponents"
            :key="component.id"
            :label="component.name"
            :name="component.id"
          />
        </el-tabs>

        <div class="preview-content">
          <div v-if="currentPreviewComponent" class="preview-component">
            <el-card shadow="never">
              <template #header>
                <h3>{{ currentPreviewComponent.name }}</h3>
              </template>
              <el-empty description="组件预览需要实际组件支持" :image-size="120">
                <el-descriptions :column="2" border>
                  <el-descriptions-item label="组件ID">
                    {{ currentPreviewComponent.componentId }}
                  </el-descriptions-item>
                  <el-descriptions-item label="显示名称">
                    {{ currentPreviewComponent.name }}
                  </el-descriptions-item>
                  <el-descriptions-item label="组件属性" :span="2">
                    <el-tag
                      v-for="(value, key) in currentPreviewComponent.props"
                      :key="key"
                      style="margin-right: 4px"
                    >
                      {{ key }}: {{ value }}
                    </el-tag>
                  </el-descriptions-item>
                </el-descriptions>
              </el-empty>
            </el-card>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, View, Rank, Setting, Delete } from '@element-plus/icons-vue'
import draggable from 'vuedraggable'
import { useChronicDiseaseStore } from '@/stores/chronic-disease'
import type { ChronicDiseaseConfigRequest, ComponentInstance, PropSchema } from '@/types/chronic-disease'
import ComponentSelector from '@/components/ComponentSelector/index.vue'
import DynamicForm from '@/components/DynamicForm/index.vue'

const router = useRouter()
const route = useRoute()
const store = useChronicDiseaseStore()

// 是否为编辑模式
const isEdit = computed(() => !!route.params.id)
const diseaseId = computed(() => route.params.id as string)

// 表单引用
const formRef = ref<FormInstance>()
const saving = ref(false)

// 表单数据
const formData = reactive<ChronicDiseaseConfigRequest>({
  name: '',
  code: '',
  description: '',
  icon: 'Document',
  color: '#667eea',
  status: 'active',
  components: []
})

// 表单验证规则
const formRules: FormRules = {
  name: [
    { required: true, message: '请输入专病名称', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入专病代码', trigger: 'blur' },
    { pattern: /^[A-Z_]+$/, message: '专病代码只能包含大写字母和下划线', trigger: 'blur' }
  ],
  icon: [
    { required: true, message: '请输入图标名称', trigger: 'blur' }
  ],
  color: [
    { required: true, message: '请选择主题色', trigger: 'blur' }
  ]
}

// 组件选择器
const componentSelectorVisible = ref(false)
const selectedComponentIds = ref<string[]>([])

// 属性配置
const propsConfigVisible = ref(false)
const editingComponent = ref<ComponentInstance | null>(null)
const editingComponentSchema = computed<PropSchema[]>(() => {
  if (!editingComponent.value) return []
  const component = store.getComponentById(editingComponent.value.componentId)
  return component?.propsSchema || []
})

// 预览
const previewVisible = ref(false)
const previewActiveTab = ref('')
const visibleComponents = computed(() => formData.components.filter(c => c.visible))
const currentPreviewComponent = computed(() =>
  formData.components.find(c => c.id === previewActiveTab.value)
)

// 返回列表
function goBack() {
  router.push('/chronic-disease/list')
}

// 显示组件选择器
function showComponentSelector() {
  selectedComponentIds.value = []
  componentSelectorVisible.value = true
}

// 确认添加组件
function confirmAddComponents() {
  selectedComponentIds.value.forEach(componentId => {
    const component = store.getComponentById(componentId)
    if (component) {
      const instance = store.createComponentInstance(componentId, component.name)
      instance.order = formData.components.length
      formData.components.push(instance)
    }
  })
  
  componentSelectorVisible.value = false
  ElMessage.success(`已添加 ${selectedComponentIds.value.length} 个组件`)
}

// 移除组件
async function removeComponent(index: number) {
  try {
    await ElMessageBox.confirm('确定要删除此组件吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    formData.components.splice(index, 1)
    // 重新排序
    formData.components.forEach((c, i) => {
      c.order = i
    })
  } catch {
    // 用户取消
  }
}

// 编辑组件属性
function editComponentProps(component: ComponentInstance) {
  editingComponent.value = JSON.parse(JSON.stringify(component))
  propsConfigVisible.value = true
}

// 确认属性配置
function confirmPropsConfig() {
  if (!editingComponent.value) return
  
  const index = formData.components.findIndex(c => c.id === editingComponent.value!.id)
  if (index > -1) {
    formData.components[index] = editingComponent.value
  }
  
  propsConfigVisible.value = false
  ElMessage.success('属性配置已更新')
}

// 拖拽结束
function handleDragEnd() {
  formData.components.forEach((c, i) => {
    c.order = i
  })
}

// 获取组件颜色
function getComponentColor(componentId: string): string {
  const component = store.getComponentById(componentId)
  if (!component) return '#667eea'
  
  const map: Record<string, string> = {
    monitor: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    assessment: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
    plan: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
    other: 'linear-gradient(135deg, #a8edea 0%, #fed6e3 100%)'
  }
  return map[component.category] || '#667eea'
}

// 获取组件图标
function getComponentIcon(componentId: string): string {
  const component = store.getComponentById(componentId)
  return component?.icon || 'Document'
}

// 获取组件分类名称
function getComponentCategory(componentId: string): string {
  const component = store.getComponentById(componentId)
  if (!component) return '其他'
  
  const map: Record<string, string> = {
    monitor: '监测',
    assessment: '评估',
    plan: '计划',
    other: '其他'
  }
  return map[component.category] || '其他'
}

// 获取组件标签类型
function getComponentTagType(componentId: string): string {
  const component = store.getComponentById(componentId)
  if (!component) return 'info'
  
  const map: Record<string, string> = {
    monitor: 'primary',
    assessment: 'danger',
    plan: 'success',
    other: 'info'
  }
  return map[component.category] || 'info'
}

// 预览
function handlePreview() {
  if (visibleComponents.value.length > 0) {
    previewActiveTab.value = visibleComponents.value[0].id
  }
  previewVisible.value = true
}

// 保存
async function handleSave() {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    saving.value = true
    try {
      if (isEdit.value) {
        await store.updateDisease(diseaseId.value, formData)
        ElMessage.success('更新成功')
      } else {
        await store.createDisease(formData)
        ElMessage.success('创建成功')
      }
      
      router.push('/chronic-disease/list')
    } catch (error) {
      ElMessage.error(isEdit.value ? '更新失败' : '创建失败')
      console.error(error)
    } finally {
      saving.value = false
    }
  })
}

// 加载数据
async function loadData() {
  await store.fetchComponentLibraries()
  
  if (isEdit.value) {
    await store.fetchChronicDisease(diseaseId.value)
    if (store.currentDisease) {
      Object.assign(formData, {
        name: store.currentDisease.name,
        code: store.currentDisease.code,
        description: store.currentDisease.description,
        icon: store.currentDisease.icon,
        color: store.currentDisease.color,
        status: store.currentDisease.status,
        components: JSON.parse(JSON.stringify(store.currentDisease.components))
      })
    }
  }
}

// 初始化
onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.chronic-disease-config {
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

.config-content {
  margin-top: 24px;
}

.info-card,
.components-card {
  height: calc(100vh - 200px);
  overflow-y: auto;

  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    font-weight: 600;
  }
}

.color-picker-wrapper {
  display: flex;
  align-items: center;
}

.empty-state {
  padding: 40px 0;
}

.components-list {
  .component-item {
    position: relative;
    padding: 16px;
    margin-bottom: 12px;
    border: 1px solid var(--el-border-color);
    border-radius: 8px;
    transition: all 0.3s ease;

    &:hover {
      border-color: var(--el-color-primary);
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
    }

    .component-header {
      display: flex;
      align-items: center;
      gap: 12px;
    }

    .drag-handle {
      cursor: move;
      color: var(--el-text-color-secondary);
      transition: color 0.3s;

      &:hover {
        color: var(--el-color-primary);
      }
    }

    .component-icon {
      width: 36px;
      height: 36px;
      border-radius: 6px;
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
        font-size: 14px;
        font-weight: 600;
      }
    }

    .component-actions {
      display: flex;
      align-items: center;
      gap: 8px;
    }

    .component-hidden-mask {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background: rgba(0, 0, 0, 0.05);
      display: flex;
      align-items: center;
      justify-content: center;
      border-radius: 8px;
    }
  }
}

.ghost {
  opacity: 0.5;
  background: #f0f9ff;
}

.props-config {
  max-height: 60vh;
  overflow-y: auto;
}

.preview-container {
  .preview-header {
    padding: 24px;
    border-radius: 8px;
    color: white;
    margin-bottom: 20px;

    h2 {
      margin: 0 0 8px 0;
      font-size: 28px;
    }

    p {
      margin: 0;
      opacity: 0.9;
    }
  }

  .preview-tabs {
    margin-bottom: 20px;
  }

  .preview-content {
    min-height: 400px;
    max-height: 60vh;
    overflow-y: auto;

    .preview-component {
      h3 {
        margin: 0;
        font-size: 18px;
      }
    }
  }
}
</style>

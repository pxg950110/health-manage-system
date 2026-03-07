<template>
  <div class="tag-management-page">
    <div class="page-header">
      <h1>{{ t('tag.title') }}</h1>
      <p class="subtitle">{{ t('tag.subtitle') }}</p>
    </div>

    <div class="content-layout">
      <div class="category-panel">
        <div class="panel-header">
          <h3>{{ t('tag.categories') }}</h3>
          <el-button type="primary" size="small" @click="handleAddCategory">
            <el-icon><Plus /></el-icon>
          </el-button>
        </div>
        <el-tree
          :data="categoryTree"
          :props="{ label: 'categoryName', children: 'children' }"
          node-key="id"
          highlight-current
          @node-click="handleCategoryClick"
        >
          <template #default="{ node, data }">
            <span class="category-node">
              <span>{{ node.label }}</span>
              <span class="category-count">({{ getCategoryTagCount(data.id) }})</span>
            </span>
          </template>
        </el-tree>
      </div>

      <div class="tag-panel">
        <div class="toolbar">
          <div class="search-area">
            <el-input
              v-model="searchKeyword"
              :placeholder="t('tag.searchPlaceholder')"
              prefix-icon="Search"
              clearable
              style="width: 250px"
              @input="handleSearch"
            />
          </div>
          <div class="action-area">
            <el-button type="primary" @click="handleAddTag">
              <el-icon><Plus /></el-icon>
              {{ t('tag.addTag') }}
            </el-button>
          </div>
        </div>

        <el-table :data="filteredTags" style="width: 100%" border v-loading="loading">
          <el-table-column prop="tagCode" :label="t('tag.tagCode')" width="120" />
          <el-table-column prop="tagName" :label="t('tag.tagName')" min-width="150" />
          <el-table-column prop="tagType" :label="t('tag.tagType')" width="100">
            <template #default="{ row }">
              <el-tag size="small">{{ getTagTypeLabel(row.tagType) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="valueType" :label="t('tag.valueType')" width="100">
            <template #default="{ row }">
              {{ getValueTypeLabel(row.valueType) }}
            </template>
          </el-table-column>
          <el-table-column prop="dataSource" :label="t('tag.dataSource')" width="100" />
          <el-table-column prop="isSystem" :label="t('tag.isSystem')" width="80" align="center">
            <template #default="{ row }">
              <el-tag v-if="row.isSystem" type="info" size="small">{{ t('common.yes') }}</el-tag>
              <el-tag v-else type="default" size="small">{{ t('common.no') }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="isActive" :label="t('common.status')" width="80" align="center">
            <template #default="{ row }">
              <el-switch v-model="row.isActive" @change="handleStatusChange(row)" />
            </template>
          </el-table-column>
          <el-table-column :label="t('common.actions')" width="150" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="handleEditTag(row)">
                {{ t('common.edit') }}
              </el-button>
              <el-button type="primary" link size="small" @click="handleManageValues(row)">
                {{ t('tag.manageValues') }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <el-dialog v-model="categoryDialogVisible" :title="isEditCategory ? t('tag.editCategory') : t('tag.addCategory')" width="500px">
      <el-form ref="categoryFormRef" :model="categoryForm" :rules="categoryRules" label-width="100px">
        <el-form-item :label="t('tag.categoryCode')" prop="categoryCode">
          <el-input v-model="categoryForm.categoryCode" :placeholder="t('tag.categoryCodePlaceholder')" />
        </el-form-item>
        <el-form-item :label="t('tag.categoryName')" prop="categoryName">
          <el-input v-model="categoryForm.categoryName" :placeholder="t('tag.categoryNamePlaceholder')" />
        </el-form-item>
        <el-form-item :label="t('tag.parentCategory')">
          <el-tree-select
            v-model="categoryForm.parentId"
            :data="categoryTree"
            :props="{ label: 'categoryName', value: 'id', children: 'children' }"
            :placeholder="t('tag.selectParent')"
            clearable
            check-strictly
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item :label="t('tag.categoryType')">
          <el-select v-model="categoryForm.categoryType" style="width: 100%">
            <el-option :label="t('tag.typePatient')" value="PATIENT" />
            <el-option :label="t('tag.typeHealth')" value="HEALTH" />
            <el-option :label="t('tag.typeBehavior')" value="BEHAVIOR" />
            <el-option :label="t('tag.typeRisk')" value="RISK" />
          </el-select>
        </el-form-item>
        <el-form-item :label="t('tag.color')">
          <el-color-picker v-model="categoryForm.color" />
        </el-form-item>
        <el-form-item :label="t('tag.sortOrder')">
          <el-input-number v-model="categoryForm.sortOrder" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="categoryDialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmitCategory">
          {{ t('common.confirm') }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="tagDialogVisible" :title="isEditTag ? t('tag.editTag') : t('tag.addTag')" width="600px">
      <el-form ref="tagFormRef" :model="tagForm" :rules="tagRules" label-width="100px">
        <el-form-item :label="t('tag.tagCode')" prop="tagCode">
          <el-input v-model="tagForm.tagCode" :placeholder="t('tag.tagCodePlaceholder')" />
        </el-form-item>
        <el-form-item :label="t('tag.tagName')" prop="tagName">
          <el-input v-model="tagForm.tagName" :placeholder="t('tag.tagNamePlaceholder')" />
        </el-form-item>
        <el-form-item :label="t('tag.category')" prop="categoryId">
          <el-tree-select
            v-model="tagForm.categoryId"
            :data="categoryTree"
            :props="{ label: 'categoryName', value: 'id', children: 'children' }"
            :placeholder="t('tag.selectCategory')"
            check-strictly
            style="width: 100%"
          />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="t('tag.tagType')">
              <el-select v-model="tagForm.tagType" style="width: 100%">
                <el-option :label="t('tag.typeSingle')" value="SINGLE" />
                <el-option :label="t('tag.typeMulti')" value="MULTI" />
                <el-option :label="t('tag.typeRange')" value="RANGE" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="t('tag.valueType')">
              <el-select v-model="tagForm.valueType" style="width: 100%">
                <el-option :label="t('tag.valueTypeEnum')" value="ENUM" />
                <el-option :label="t('tag.valueTypeNumber')" value="NUMBER" />
                <el-option :label="t('tag.valueTypeText')" value="TEXT" />
                <el-option :label="t('tag.valueTypeDate')" value="DATE" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="t('tag.dataSource')">
              <el-select v-model="tagForm.dataSource" style="width: 100%">
                <el-option :label="t('tag.sourceManual')" value="MANUAL" />
                <el-option :label="t('tag.sourceRule')" value="RULE" />
                <el-option :label="t('tag.sourceAI')" value="AI" />
                <el-option :label="t('tag.sourceSystem')" value="SYSTEM" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="t('tag.updateFrequency')">
              <el-select v-model="tagForm.updateFrequency" style="width: 100%">
                <el-option :label="t('tag.freqRealtime')" value="REALTIME" />
                <el-option :label="t('tag.freqDaily')" value="DAILY" />
                <el-option :label="t('tag.freqWeekly')" value="WEEKLY" />
                <el-option :label="t('tag.freqMonthly')" value="MONTHLY" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item :label="t('tag.description')">
          <el-input v-model="tagForm.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item :label="t('tag.isVisible')">
          <el-switch v-model="tagForm.isVisible" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="tagDialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmitTag">
          {{ t('common.confirm') }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="valueDialogVisible" :title="t('tag.manageValues')" width="700px">
      <div class="value-toolbar">
        <el-button type="primary" size="small" @click="handleAddValue">
          <el-icon><Plus /></el-icon>
          {{ t('tag.addValue') }}
        </el-button>
      </div>
      <el-table :data="tagValues" border size="small">
        <el-table-column prop="valueCode" :label="t('tag.valueCode')" width="120" />
        <el-table-column prop="valueName" :label="t('tag.valueName')" />
        <el-table-column prop="isDefault" :label="t('tag.isDefault')" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.isDefault" type="success" size="small">{{ t('common.yes') }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="t('common.actions')" width="100">
          <template #default="{ row }">
            <el-button type="danger" link size="small" @click="handleDeleteValue(row)">
              {{ t('common.delete') }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import { tagApi, type DictTagCategory, type DictTag, type DictTagValue, type CreateCategoryRequest, type CreateTagRequest } from '@/api/tag'

const { t } = useI18n()

const categories = ref<DictTagCategory[]>([])
const tags = ref<DictTag[]>([])
const tagValues = ref<DictTagValue[]>([])
const searchKeyword = ref('')
const selectedCategoryId = ref<number | null>(null)
const loading = ref(false)
const submitLoading = ref(false)

const categoryDialogVisible = ref(false)
const tagDialogVisible = ref(false)
const valueDialogVisible = ref(false)
const isEditCategory = ref(false)
const isEditTag = ref(false)
const currentTagId = ref<number | null>(null)

const categoryFormRef = ref<FormInstance>()
const tagFormRef = ref<FormInstance>()

const categoryForm = reactive<CreateCategoryRequest & { id?: number }>({
  categoryCode: '',
  categoryName: '',
  parentId: undefined,
  categoryType: 'PATIENT',
  color: '#409EFF',
  sortOrder: 0,
  isActive: true
})

const tagForm = reactive<CreateTagRequest & { id?: number }>({
  tagCode: '',
  tagName: '',
  categoryId: 0,
  tagType: 'SINGLE',
  valueType: 'ENUM',
  dataSource: 'MANUAL',
  updateFrequency: 'REALTIME',
  isVisible: true,
  isActive: true
})

const categoryRules: FormRules = {
  categoryCode: [{ required: true, message: t('tag.categoryCodeRequired'), trigger: 'blur' }],
  categoryName: [{ required: true, message: t('tag.categoryNameRequired'), trigger: 'blur' }]
}

const tagRules: FormRules = {
  tagCode: [{ required: true, message: t('tag.tagCodeRequired'), trigger: 'blur' }],
  tagName: [{ required: true, message: t('tag.tagNameRequired'), trigger: 'blur' }],
  categoryId: [{ required: true, message: t('tag.categoryRequired'), trigger: 'change' }]
}

const categoryTree = computed(() => {
  return buildTree(categories.value)
})

const filteredTags = computed(() => {
  let result = tags.value

  if (selectedCategoryId.value) {
    result = result.filter(t => t.categoryId === selectedCategoryId.value)
  }

  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(t =>
      t.tagCode.toLowerCase().includes(keyword) ||
      t.tagName.toLowerCase().includes(keyword)
    )
  }

  return result
})

function buildTree(items: DictTagCategory[]): DictTagCategory[] {
  const map = new Map<number, DictTagCategory>()
  const roots: DictTagCategory[] = []

  items.forEach(item => {
    map.set(item.id, { ...item, children: [] })
  })

  items.forEach(item => {
    const node = map.get(item.id)!
    if (!item.parentId) {
      roots.push(node)
    } else {
      const parent = map.get(item.parentId)
      if (parent) {
        parent.children = parent.children || []
        parent.children.push(node)
      }
    }
  })

  return roots
}

function getCategoryTagCount(categoryId: number): number {
  return tags.value.filter(t => t.categoryId === categoryId).length
}

function getTagTypeLabel(type?: string): string {
  const labels: Record<string, string> = {
    'SINGLE': t('tag.typeSingle'),
    'MULTI': t('tag.typeMulti'),
    'RANGE': t('tag.typeRange')
  }
  return labels[type || ''] || type || '-'
}

function getValueTypeLabel(type?: string): string {
  const labels: Record<string, string> = {
    'ENUM': t('tag.valueTypeEnum'),
    'NUMBER': t('tag.valueTypeNumber'),
    'TEXT': t('tag.valueTypeText'),
    'DATE': t('tag.valueTypeDate')
  }
  return labels[type || ''] || type || '-'
}

async function loadData() {
  loading.value = true
  try {
    const [categoryData, tagData] = await Promise.all([
      tagApi.getCategories(),
      tagApi.getTags()
    ])
    categories.value = categoryData
    tags.value = tagData
  } catch (error) {
    ElMessage.error(t('common.loadFailed'))
  } finally {
    loading.value = false
  }
}

function handleCategoryClick(data: DictTagCategory) {
  selectedCategoryId.value = data.id
}

function handleSearch() {
}

function resetCategoryForm() {
  categoryForm.id = undefined
  categoryForm.categoryCode = ''
  categoryForm.categoryName = ''
  categoryForm.parentId = undefined
  categoryForm.categoryType = 'PATIENT'
  categoryForm.color = '#409EFF'
  categoryForm.sortOrder = 0
  categoryForm.isActive = true
}

function handleAddCategory() {
  isEditCategory.value = false
  resetCategoryForm()
  categoryDialogVisible.value = true
}

async function handleSubmitCategory() {
  if (!categoryFormRef.value) return

  await categoryFormRef.value.validate(async (valid) => {
    if (!valid) return

    submitLoading.value = true
    try {
      await tagApi.createCategory(categoryForm)
      ElMessage.success(t('common.addSuccess'))
      categoryDialogVisible.value = false
      loadData()
    } catch (error: any) {
      ElMessage.error(error.response?.data?.message || t('common.operationFailed'))
    } finally {
      submitLoading.value = false
    }
  })
}

function resetTagForm() {
  tagForm.id = undefined
  tagForm.tagCode = ''
  tagForm.tagName = ''
  tagForm.categoryId = selectedCategoryId.value || 0
  tagForm.tagType = 'SINGLE'
  tagForm.valueType = 'ENUM'
  tagForm.dataSource = 'MANUAL'
  tagForm.updateFrequency = 'REALTIME'
  tagForm.description = ''
  tagForm.isVisible = true
  tagForm.isActive = true
}

function handleAddTag() {
  isEditTag.value = false
  resetTagForm()
  tagDialogVisible.value = true
}

function handleEditTag(row: DictTag) {
  isEditTag.value = true
  tagForm.id = row.id
  tagForm.tagCode = row.tagCode
  tagForm.tagName = row.tagName
  tagForm.categoryId = row.categoryId
  tagForm.tagType = row.tagType || 'SINGLE'
  tagForm.valueType = row.valueType || 'ENUM'
  tagForm.dataSource = row.dataSource || 'MANUAL'
  tagForm.updateFrequency = row.updateFrequency || 'REALTIME'
  tagForm.description = row.description || ''
  tagForm.isVisible = row.isVisible ?? true
  tagForm.isActive = row.isActive ?? true
  tagDialogVisible.value = true
}

async function handleSubmitTag() {
  if (!tagFormRef.value) return

  await tagFormRef.value.validate(async (valid) => {
    if (!valid) return

    submitLoading.value = true
    try {
      await tagApi.createTag(tagForm)
      ElMessage.success(t('common.addSuccess'))
      tagDialogVisible.value = false
      loadData()
    } catch (error: any) {
      ElMessage.error(error.response?.data?.message || t('common.operationFailed'))
    } finally {
      submitLoading.value = false
    }
  })
}

async function handleStatusChange(row: DictTag) {
  try {
    ElMessage.success(t('common.updateSuccess'))
  } catch (error) {
    row.isActive = !row.isActive
    ElMessage.error(t('common.updateFailed'))
  }
}

async function handleManageValues(row: DictTag) {
  currentTagId.value = row.id
  try {
    tagValues.value = await tagApi.getTagValues(row.id)
    valueDialogVisible.value = true
  } catch (error) {
    ElMessage.error(t('common.loadFailed'))
  }
}

function handleAddValue() {
  ElMessageBox.prompt(t('tag.valueNamePlaceholder'), t('tag.addValue'), {
    confirmButtonText: t('common.confirm'),
    cancelButtonText: t('common.cancel'),
    inputPattern: /\S+/,
    inputErrorMessage: t('tag.valueNameRequired')
  }).then(async ({ value }) => {
    if (!currentTagId.value) return
    try {
      await tagApi.createTagValue(currentTagId.value, {
        tagId: currentTagId.value,
        valueCode: value.toUpperCase().replace(/\s+/g, '_'),
        valueName: value,
        isActive: true
      })
      tagValues.value = await tagApi.getTagValues(currentTagId.value)
      ElMessage.success(t('common.addSuccess'))
    } catch (error) {
      ElMessage.error(t('common.operationFailed'))
    }
  }).catch(() => {})
}

async function handleDeleteValue(row: DictTagValue) {
  try {
    await ElMessageBox.confirm(t('tag.deleteValueConfirm'), t('common.confirmDelete'), { type: 'warning' })
    ElMessage.success(t('common.deleteSuccess'))
    tagValues.value = tagValues.value.filter(v => v.id !== row.id)
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(t('common.deleteFailed'))
    }
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.tag-management-page {
  padding: 24px;
  background: var(--color-bg-page);
}

.page-header {
  margin-bottom: 24px;
}

.page-header h1 {
  font-size: 24px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 8px 0;
}

.subtitle {
  color: var(--color-text-secondary);
  font-size: 14px;
  margin: 0;
}

.content-layout {
  display: flex;
  gap: 24px;
  min-height: 600px;
}

.category-panel {
  width: 280px;
  background: var(--color-bg-elevated);
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--color-border-light);
}

.panel-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.category-node {
  display: flex;
  align-items: center;
  gap: 8px;
}

.category-count {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.tag-panel {
  flex: 1;
  background: var(--color-bg-elevated);
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.search-area {
  display: flex;
  align-items: center;
}

.action-area {
  display: flex;
  gap: 12px;
}

.value-toolbar {
  margin-bottom: 16px;
}

@media (max-width: 1024px) {
  .content-layout {
    flex-direction: column;
  }

  .category-panel {
    width: 100%;
  }
}
</style>

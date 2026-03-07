<template>
  <div class="terminology-management">
    <div class="page-header">
      <h1>术语管理</h1>
      <p class="subtitle">医学术语分类和定义管理</p>
    </div>

    <div class="main-content">
      <div class="category-panel">
        <div class="panel-header">
          <span>术语分类</span>
          <el-button type="primary" size="small" @click="showCategoryDialog = true">
            <el-icon><Plus /></el-icon>
            新建分类
          </el-button>
        </div>
        <el-tree
          ref="treeRef"
          :data="categoryTree"
          :props="{ label: 'name', children: 'children' }"
          node-key="id"
          highlight-current
          default-expand-all
          @node-click="handleCategoryClick"
        >
          <template #default="{ node, data }">
            <div class="tree-node">
              <span class="node-label">{{ data.name }}</span>
              <span class="node-count">({{ data.terminologyCount || 0 }})</span>
            </div>
          </template>
        </el-tree>
      </div>

      <div class="terminology-panel">
        <div class="panel-header">
          <span>{{ currentCategory?.name || '全部术语' }}</span>
          <div class="header-actions">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索术语编码、名称..."
              prefix-icon="Search"
              clearable
              style="width: 250px"
              @input="handleSearch"
            />
            <el-button type="primary" @click="showTerminologyDialog = true">
              <el-icon><Plus /></el-icon>
              新建术语
            </el-button>
            <el-button @click="showImportDialog = true">
              <el-icon><Upload /></el-icon>
              批量导入
            </el-button>
          </div>
        </div>

        <el-table :data="terminologies" v-loading="loading" border stripe>
          <el-table-column prop="code" label="编码" width="120" />
          <el-table-column prop="name" label="名称" min-width="150" />
          <el-table-column prop="englishName" label="英文名称" min-width="120" show-overflow-tooltip />
          <el-table-column prop="abbreviation" label="缩写" width="80" />
          <el-table-column prop="icdCode" label="ICD编码" width="100" />
          <el-table-column prop="snomedCtId" label="SNOMED CT" width="120" show-overflow-tooltip />
          <el-table-column label="标准术语" width="80" align="center">
            <template #default="{ row }">
              <el-tag v-if="row.isStandard" type="success" size="small">是</el-tag>
              <el-tag v-else type="info" size="small">否</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="80" align="center">
            <template #default="{ row }">
              <el-tag :type="row.isActive ? 'success' : 'danger'" size="small">
                {{ row.isActive ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="handleViewDetail(row)">
                查看
              </el-button>
              <el-button type="primary" link size="small" @click="handleEditTerminology(row)">
                编辑
              </el-button>
              <el-button type="danger" link size="small" @click="handleDeleteTerminology(row)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-container">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="totalElements"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="loadTerminologies"
            @current-change="loadTerminologies"
          />
        </div>
      </div>
    </div>

    <el-dialog v-model="showCategoryDialog" :title="editingCategory ? '编辑分类' : '新建分类'" width="500px">
      <el-form :model="categoryForm" label-width="100px">
        <el-form-item label="分类名称" required>
          <el-input v-model="categoryForm.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="英文名称">
          <el-input v-model="categoryForm.englishName" placeholder="请输入英文名称" />
        </el-form-item>
        <el-form-item label="分类编码">
          <el-input v-model="categoryForm.code" placeholder="请输入分类编码" />
        </el-form-item>
        <el-form-item label="父级分类">
          <el-tree-select
            v-model="categoryForm.parentId"
            :data="categoryTree"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            placeholder="请选择父级分类"
            clearable
            check-strictly
          />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="categoryForm.description" type="textarea" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="排序号">
          <el-input-number v-model="categoryForm.sortOrder" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCategoryDialog = false">取消</el-button>
        <el-button type="primary" @click="saveCategory">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showTerminologyDialog" :title="editingTerminology ? '编辑术语' : '新建术语'" width="700px">
      <el-form :model="terminologyForm" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="术语编码" required>
              <el-input v-model="terminologyForm.code" placeholder="请输入术语编码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属分类" required>
              <el-tree-select
                v-model="terminologyForm.categoryId"
                :data="categoryTree"
                :props="{ label: 'name', value: 'id', children: 'children' }"
                placeholder="请选择分类"
                check-strictly
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="术语名称" required>
              <el-input v-model="terminologyForm.name" placeholder="请输入术语名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="英文名称">
              <el-input v-model="terminologyForm.englishName" placeholder="请输入英文名称" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="缩写">
              <el-input v-model="terminologyForm.abbreviation" placeholder="请输入缩写" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="标准术语">
              <el-switch v-model="terminologyForm.isStandard" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="定义">
          <el-input v-model="terminologyForm.definition" type="textarea" :rows="2" placeholder="请输入术语定义" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="terminologyForm.description" type="textarea" :rows="2" placeholder="请输入术语描述" />
        </el-form-item>
        <el-divider>标准编码映射</el-divider>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="ICD编码">
              <el-input v-model="terminologyForm.icdCode" placeholder="ICD-10编码" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="SNOMED CT">
              <el-input v-model="terminologyForm.snomedCtId" placeholder="SNOMED CT ID" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="LOINC编码">
              <el-input v-model="terminologyForm.loincCode" placeholder="LOINC编码" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="同义词">
          <el-input v-model="terminologyForm.synonyms" type="textarea" :rows="2" placeholder='JSON格式，如：["同义词1","同义词2"]' />
        </el-form-item>
        <el-form-item label="相关术语">
          <el-input v-model="terminologyForm.relatedTerms" type="textarea" :rows="2" placeholder='JSON格式，如：["相关术语1","相关术语2"]' />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showTerminologyDialog = false">取消</el-button>
        <el-button type="primary" @click="saveTerminology">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showDetailDialog" title="术语详情" width="700px">
      <el-descriptions v-if="currentTerminology" :column="2" border>
        <el-descriptions-item label="术语编码">{{ currentTerminology.code }}</el-descriptions-item>
        <el-descriptions-item label="所属分类">{{ getCategoryName(currentTerminology.categoryId) }}</el-descriptions-item>
        <el-descriptions-item label="术语名称" :span="2">{{ currentTerminology.name }}</el-descriptions-item>
        <el-descriptions-item label="英文名称" :span="2">{{ currentTerminology.englishName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="缩写">{{ currentTerminology.abbreviation || '-' }}</el-descriptions-item>
        <el-descriptions-item label="标准术语">
          <el-tag :type="currentTerminology.isStandard ? 'success' : 'info'" size="small">
            {{ currentTerminology.isStandard ? '是' : '否' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="定义" :span="2">{{ currentTerminology.definition || '-' }}</el-descriptions-item>
        <el-descriptions-item label="描述" :span="2">{{ currentTerminology.description || '-' }}</el-descriptions-item>
        <el-descriptions-item label="ICD编码">{{ currentTerminology.icdCode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="SNOMED CT">{{ currentTerminology.snomedCtId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="LOINC编码">{{ currentTerminology.loincCode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentTerminology.isActive ? 'success' : 'danger'" size="small">
            {{ currentTerminology.isActive ? '启用' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="同义词" :span="2">
          <template v-if="currentTerminology.synonyms">
            <el-tag v-for="(syn, idx) in parseJson(currentTerminology.synonyms)" :key="idx" style="margin-right: 5px">
              {{ syn }}
            </el-tag>
          </template>
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="相关术语" :span="2">
          <template v-if="currentTerminology.relatedTerms">
            <el-tag v-for="(term, idx) in parseJson(currentTerminology.relatedTerms)" :key="idx" type="info" style="margin-right: 5px">
              {{ term }}
            </el-tag>
          </template>
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDate(currentTerminology.createdAt) }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ formatDate(currentTerminology.updatedAt) }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <el-dialog v-model="showImportDialog" title="批量导入术语" width="600px">
      <el-alert type="info" :closable="false" style="margin-bottom: 20px">
        <template #title>
          导入格式说明
        </template>
        <p>请输入JSON数组格式的术语数据，每条术语包含：code, name, categoryId, englishName, abbreviation, definition, icdCode, snomedCtId, loincCode等字段</p>
      </el-alert>
      <el-input
        v-model="importJson"
        type="textarea"
        :rows="10"
        placeholder='[{"code":"T001","name":"高血压","categoryId":1,"icdCode":"I10"}]'
      />
      <template #footer>
        <el-button @click="showImportDialog = false">取消</el-button>
        <el-button type="primary" @click="handleImport" :loading="importing">导入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Upload } from '@element-plus/icons-vue'
import { terminologyApi, type TerminologyCategory, type Terminology } from '@/api/terminology'

const categoryTree = ref<TerminologyCategory[]>([])
const terminologies = ref<Terminology[]>([])
const currentCategory = ref<TerminologyCategory | null>(null)
const loading = ref(false)
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(20)
const totalElements = ref(0)

const showCategoryDialog = ref(false)
const showTerminologyDialog = ref(false)
const showDetailDialog = ref(false)
const showImportDialog = ref(false)

const editingCategory = ref<TerminologyCategory | null>(null)
const editingTerminology = ref<Terminology | null>(null)
const currentTerminology = ref<Terminology | null>(null)

const importJson = ref('')
const importing = ref(false)

const categoryForm = reactive<Partial<TerminologyCategory>>({
  name: '',
  englishName: '',
  code: '',
  parentId: undefined,
  description: '',
  sortOrder: 0
})

const terminologyForm = reactive<Partial<Terminology>>({
  code: '',
  name: '',
  categoryId: undefined,
  englishName: '',
  abbreviation: '',
  definition: '',
  description: '',
  icdCode: '',
  snomedCtId: '',
  loincCode: '',
  synonyms: '',
  relatedTerms: '',
  isStandard: false
})

onMounted(async () => {
  await loadCategoryTree()
  await loadTerminologies()
})

async function loadCategoryTree() {
  try {
    const res = await terminologyApi.getCategoryTree()
    categoryTree.value = res.data
  } catch (error) {
    ElMessage.error('加载分类树失败')
  }
}

async function loadTerminologies() {
  loading.value = true
  try {
    const res = await terminologyApi.searchTerminologies({
      categoryId: currentCategory.value?.id,
      keyword: searchKeyword.value || undefined,
      page: currentPage.value - 1,
      size: pageSize.value
    })
    terminologies.value = res.data.content
    totalElements.value = res.data.totalElements
  } catch (error) {
    ElMessage.error('加载术语列表失败')
  } finally {
    loading.value = false
  }
}

function handleCategoryClick(data: TerminologyCategory) {
  currentCategory.value = data
  currentPage.value = 1
  loadTerminologies()
}

function handleSearch() {
  currentPage.value = 1
  loadTerminologies()
}

function getCategoryName(categoryId: number): string {
  const findCategory = (categories: TerminologyCategory[]): string => {
    for (const cat of categories) {
      if (cat.id === categoryId) return cat.name
      if (cat.children) {
        const found = findCategory(cat.children)
        if (found) return found
      }
    }
    return ''
  }
  return findCategory(categoryTree.value) || '未知分类'
}

function parseJson(str?: string): string[] {
  if (!str) return []
  try {
    return JSON.parse(str)
  } catch {
    return []
  }
}

function formatDate(date?: string): string {
  if (!date) return '-'
  return new Date(date).toLocaleString()
}

function handleViewDetail(row: Terminology) {
  currentTerminology.value = row
  showDetailDialog.value = true
}

function handleEditTerminology(row: Terminology) {
  editingTerminology.value = row
  Object.assign(terminologyForm, row)
  showTerminologyDialog.value = true
}

async function handleDeleteTerminology(row: Terminology) {
  try {
    await ElMessageBox.confirm(`确定要删除术语"${row.name}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await terminologyApi.deleteTerminology(row.id)
    ElMessage.success('删除成功')
    await loadTerminologies()
    await loadCategoryTree()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data?.message || '删除失败')
    }
  }
}

async function saveCategory() {
  try {
    if (editingCategory.value) {
      await terminologyApi.updateCategory(editingCategory.value.id, categoryForm)
      ElMessage.success('分类更新成功')
    } else {
      await terminologyApi.createCategory(categoryForm)
      ElMessage.success('分类创建成功')
    }
    showCategoryDialog.value = false
    resetCategoryForm()
    await loadCategoryTree()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '保存失败')
  }
}

async function saveTerminology() {
  try {
    if (editingTerminology.value) {
      await terminologyApi.updateTerminology(editingTerminology.value.id, terminologyForm)
      ElMessage.success('术语更新成功')
    } else {
      await terminologyApi.createTerminology(terminologyForm)
      ElMessage.success('术语创建成功')
    }
    showTerminologyDialog.value = false
    resetTerminologyForm()
    await loadTerminologies()
    await loadCategoryTree()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '保存失败')
  }
}

async function handleImport() {
  if (!importJson.value.trim()) {
    ElMessage.warning('请输入导入数据')
    return
  }

  importing.value = true
  try {
    const data = JSON.parse(importJson.value)
    const res = await terminologyApi.batchImportTerminologies(data)
    ElMessage.success(`导入完成：成功${res.data.successCount}条，失败${res.data.failCount}条`)
    showImportDialog.value = false
    importJson.value = ''
    await loadTerminologies()
    await loadCategoryTree()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '导入失败，请检查数据格式')
  } finally {
    importing.value = false
  }
}

function resetCategoryForm() {
  editingCategory.value = null
  Object.assign(categoryForm, {
    name: '',
    englishName: '',
    code: '',
    parentId: undefined,
    description: '',
    sortOrder: 0
  })
}

function resetTerminologyForm() {
  editingTerminology.value = null
  Object.assign(terminologyForm, {
    code: '',
    name: '',
    categoryId: currentCategory.value?.id,
    englishName: '',
    abbreviation: '',
    definition: '',
    description: '',
    icdCode: '',
    snomedCtId: '',
    loincCode: '',
    synonyms: '',
    relatedTerms: '',
    isStandard: false
  })
}
</script>

<style scoped lang="scss">
.terminology-management {
  padding: 24px;
  height: 100%;
  display: flex;
  flex-direction: column;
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

.main-content {
  display: flex;
  gap: 20px;
  flex: 1;
  min-height: 0;
}

.category-panel {
  width: 280px;
  background: var(--color-bg-elevated);
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  display: flex;
  flex-direction: column;
}

.terminology-panel {
  flex: 1;
  background: var(--color-bg-elevated);
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.panel-header {
  padding: 16px 20px;
  border-bottom: 1px solid var(--color-border-light);
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  color: var(--color-text-primary);
}

.header-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}

.tree-node {
  display: flex;
  align-items: center;
  gap: 5px;
}

.node-label {
  font-size: 14px;
}

.node-count {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.el-tree {
  padding: 10px;
  flex: 1;
  overflow-y: auto;
}

.el-table {
  flex: 1;
}

.pagination-container {
  padding: 16px 20px;
  display: flex;
  justify-content: flex-end;
  border-top: 1px solid var(--color-border-light);
}
</style>

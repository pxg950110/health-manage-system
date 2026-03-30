<template>
  <div class="special-disease-types-page">
    <PageHeader
      :title="$t('specialDisease.types.title')"
      :subtitle="$t('specialDisease.types.subtitle')"
    >
      <template #extra>
        <el-button type="primary" @click="handleCreate">
          <el-icon><Plus /></el-icon>
          {{ $t('specialDisease.types.createType') }}
        </el-button>
      </template>
    </PageHeader>

    <!-- 预置专病类型展示 -->
    <div class="preset-section">
      <h3 class="section-title">{{ $t('specialDisease.types.presetTypes') }}</h3>
      <div class="types-grid">
        <div
          v-for="type in presetTypes"
          :key="type.diseaseCode"
          class="type-card"
          :style="{ '--type-color': type.color }"
          @click="handleViewType(type)"
        >
          <div class="type-header">
            <div class="type-icon" :style="{ background: type.gradient }">
              <span class="icon-emoji">{{ type.emoji }}</span>
            </div>
            <div class="type-badge" v-if="type.id">
              <el-tag type="success" size="small" effect="dark">
                {{ $t('specialDisease.types.installed') }}
              </el-tag>
            </div>
          </div>
          <div class="type-body">
            <h4 class="type-name">{{ type.diseaseName }}</h4>
            <p class="type-desc">{{ type.description }}</p>
            <div class="type-meta">
              <span class="meta-item">
                <el-icon><Document /></el-icon>
                {{ type.icd10Codes?.length || 0 }} {{ $t('specialDisease.types.icdCodes') }}
              </span>
              <span class="meta-item">
                <el-icon><DataAnalysis /></el-icon>
                {{ type.coreIndicators?.length || 0 }} {{ $t('specialDisease.types.indicators') }}
              </span>
            </div>
          </div>
          <div class="type-footer">
            <el-button type="primary" link @click.stop="handleViewType(type)">
              {{ $t('common.view') }}
            </el-button>
            <el-button type="primary" link @click.stop="handleEditType(type)">
              {{ $t('common.edit') }}
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 自定义专病类型 -->
    <div class="custom-section">
      <div class="section-header">
        <h3 class="section-title">{{ $t('specialDisease.types.customTypes') }}</h3>
        <el-button type="primary" size="small" @click="handleCreate">
          <el-icon><Plus /></el-icon>
          {{ $t('specialDisease.types.addCustomType') }}
        </el-button>
      </div>

      <el-card shadow="never" class="table-card">
        <el-table :data="customTypes" v-loading="loading" stripe>
          <el-table-column prop="diseaseCode" :label="$t('specialDisease.types.code')" width="150" />
          <el-table-column prop="diseaseName" :label="$t('specialDisease.types.name')" width="180" />
          <el-table-column prop="category" :label="$t('specialDisease.types.category')" width="120">
            <template #default="{ row }">
              <el-tag size="small">{{ getCategoryLabel(row.category) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="description" :label="$t('specialDisease.types.description')" show-overflow-tooltip />
          <el-table-column :label="$t('specialDisease.types.indicators')" width="100">
            <template #default="{ row }">
              {{ row.coreIndicators?.length || 0 }}
            </template>
          </el-table-column>
          <el-table-column :label="$t('specialDisease.types.status')" width="100">
            <template #default="{ row }">
              <el-switch
                v-model="row.status"
                active-value="active"
                inactive-value="inactive"
                @change="handleStatusChange(row)"
              />
            </template>
          </el-table-column>
          <el-table-column :label="$t('common.operation')" width="150" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="handleEditType(row)">
                {{ $t('common.edit') }}
              </el-button>
              <el-button type="danger" link size="small" @click="handleDeleteType(row)">
                {{ $t('common.delete') }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>

    <!-- 创建/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? $t('specialDisease.types.editType') : $t('specialDisease.types.createType')"
      width="800px"
      destroy-on-close
      class="type-dialog"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
        class="type-form"
      >
        <el-tabs v-model="formTab">
          <el-tab-pane name="basic" :label="$t('specialDisease.types.basicInfo')">
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item :label="$t('specialDisease.types.code')" prop="diseaseCode">
                  <el-input v-model="formData.diseaseCode" :placeholder="$t('specialDisease.types.enterCode')" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item :label="$t('specialDisease.types.name')" prop="diseaseName">
                  <el-input v-model="formData.diseaseName" :placeholder="$t('specialDisease.types.enterName')" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item :label="$t('specialDisease.types.category')" prop="category">
                  <el-select v-model="formData.category" style="width: 100%">
                    <el-option label="代谢性疾病" value="metabolic" />
                    <el-option label="心血管疾病" value="cardiovascular" />
                    <el-option label="脑血管疾病" value="cerebrovascular" />
                    <el-option label="呼吸系统疾病" value="respiratory" />
                    <el-option label="肿瘤" value="oncology" />
                    <el-option label="其他" value="other" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item :label="$t('specialDisease.types.status')">
                  <el-select v-model="formData.status" style="width: 100%">
                    <el-option label="启用" value="active" />
                    <el-option label="禁用" value="inactive" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item :label="$t('specialDisease.types.icdCodes')">
              <el-select
                v-model="icdCodesArray"
                multiple
                filterable
                allow-create
                :placeholder="$t('specialDisease.types.selectIcdCodes')"
                style="width: 100%"
              >
                <el-option v-for="code in commonIcdCodes" :key="code" :label="code" :value="code" />
              </el-select>
            </el-form-item>
            <el-form-item :label="$t('specialDisease.types.description')">
              <el-input v-model="formData.description" type="textarea" :rows="3" />
            </el-form-item>
            <el-form-item :label="$t('specialDisease.types.inclusionCriteria')">
              <el-input v-model="formData.inclusionCriteria" type="textarea" :rows="3" />
            </el-form-item>
            <el-form-item :label="$t('specialDisease.types.exclusionCriteria')">
              <el-input v-model="formData.exclusionCriteria" type="textarea" :rows="3" />
            </el-form-item>
          </el-tab-pane>

          <el-tab-pane name="indicators" :label="$t('specialDisease.types.indicatorConfig')">
            <div class="indicators-editor">
              <div class="editor-header">
                <span>{{ $t('specialDisease.types.coreIndicators') }}</span>
                <el-button type="primary" size="small" @click="addIndicator">
                  <el-icon><Plus /></el-icon>
                  {{ $t('specialDisease.types.addIndicator') }}
                </el-button>
              </div>
              <el-table :data="coreIndicatorsArray" stripe size="small">
                <el-table-column prop="code" :label="$t('specialDisease.types.indicatorCode')" width="120">
                  <template #default="{ row, $index }">
                    <el-input v-model="row.code" size="small" />
                  </template>
                </el-table-column>
                <el-table-column prop="name" :label="$t('specialDisease.types.indicatorName')" width="140">
                  <template #default="{ row }">
                    <el-input v-model="row.name" size="small" />
                  </template>
                </el-table-column>
                <el-table-column prop="unit" :label="$t('specialDisease.types.unit')" width="80">
                  <template #default="{ row }">
                    <el-input v-model="row.unit" size="small" />
                  </template>
                </el-table-column>
                <el-table-column prop="normalRange" :label="$t('specialDisease.types.normalRange')" width="120">
                  <template #default="{ row }">
                    <el-input v-model="row.normalRange" size="small" />
                  </template>
                </el-table-column>
                <el-table-column prop="targetRange" :label="$t('specialDisease.types.targetRange')" width="120">
                  <template #default="{ row }">
                    <el-input v-model="row.targetRange" size="small" />
                  </template>
                </el-table-column>
                <el-table-column :label="$t('common.operation')" width="80">
                  <template #default="{ $index }">
                    <el-button type="danger" link size="small" @click="removeIndicator($index)">
                      {{ $t('common.delete') }}
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </el-tab-pane>

          <el-tab-pane name="assessment" :label="$t('specialDisease.types.assessmentConfig')">
            <div class="assessment-editor">
              <div class="editor-header">
                <span>{{ $t('specialDisease.types.assessmentTemplate') }}</span>
                <el-button type="primary" size="small" @click="addAssessmentItem">
                  <el-icon><Plus /></el-icon>
                  {{ $t('specialDisease.types.addItem') }}
                </el-button>
              </div>
              <el-form-item :label="$t('specialDisease.types.templateName')">
                <el-input v-model="assessmentTemplateName" />
              </el-form-item>
              <div class="assessment-items">
                <div v-for="(item, index) in assessmentItems" :key="index" class="assessment-item">
                  <div class="item-header">
                    <span>{{ $t('specialDisease.types.item') }} {{ index + 1 }}</span>
                    <el-button type="danger" link size="small" @click="removeAssessmentItem(index)">
                      {{ $t('common.delete') }}
                    </el-button>
                  </div>
                  <el-row :gutter="12">
                    <el-col :span="12">
                      <el-input v-model="item.code" :placeholder="$t('specialDisease.types.itemCode')" size="small" />
                    </el-col>
                    <el-col :span="12">
                      <el-input v-model="item.name" :placeholder="$t('specialDisease.types.itemName')" size="small" />
                    </el-col>
                  </el-row>
                  <el-select v-model="item.type" :placeholder="$t('specialDisease.types.itemType')" size="small" style="width: 100%; margin-top: 8px">
                    <el-option label="单选" value="select" />
                    <el-option label="多选" value="multi" />
                    <el-option label="评分" value="scale" />
                    <el-option label="文本" value="text" />
                  </el-select>
                </div>
              </div>
            </div>
          </el-tab-pane>

          <el-tab-pane name="guidelines" :label="$t('specialDisease.types.managementGuidelines')">
            <el-form-item :label="$t('specialDisease.types.guidelines')">
              <el-input
                v-model="formData.managementGuidelines"
                type="textarea"
                :rows="10"
                :placeholder="$t('specialDisease.types.enterGuidelines')"
              />
            </el-form-item>
          </el-tab-pane>
        </el-tabs>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">{{ $t('common.cancel') }}</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          {{ $t('common.confirm') }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 类型详情抽屉 -->
    <el-drawer
      v-model="drawerVisible"
      :title="selectedType?.diseaseName"
      size="500px"
      class="type-drawer"
    >
      <template v-if="selectedType">
        <div class="drawer-content">
          <div class="type-hero" :style="{ background: getTypeGradient(selectedType.diseaseCode) }">
            <span class="hero-emoji">{{ getTypeEmoji(selectedType.diseaseCode) }}</span>
          </div>

          <el-descriptions :column="1" border class="type-descriptions">
            <el-descriptions-item :label="$t('specialDisease.types.code')">
              {{ selectedType.diseaseCode }}
            </el-descriptions-item>
            <el-descriptions-item :label="$t('specialDisease.types.category')">
              {{ getCategoryLabel(selectedType.category) }}
            </el-descriptions-item>
            <el-descriptions-item :label="$t('specialDisease.types.description')">
              {{ selectedType.description || '-' }}
            </el-descriptions-item>
            <el-descriptions-item :label="$t('specialDisease.types.inclusionCriteria')">
              <div class="criteria-content">{{ selectedType.inclusionCriteria || '-' }}</div>
            </el-descriptions-item>
          </el-descriptions>

          <div class="drawer-section" v-if="selectedType.coreIndicators?.length">
            <h4>{{ $t('specialDisease.types.coreIndicators') }}</h4>
            <div class="indicator-list">
              <div
                v-for="indicator in selectedType.coreIndicators"
                :key="indicator.code"
                class="indicator-item"
              >
                <span class="indicator-name">{{ indicator.name }}</span>
                <span class="indicator-unit">({{ indicator.unit }})</span>
                <span class="indicator-target">{{ indicator.targetRange }}</span>
              </div>
            </div>
          </div>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Document, DataAnalysis } from '@element-plus/icons-vue'
import PageHeader from '@/components/common/PageHeader.vue'
import {
  specialDiseaseTypeApi,
  type SpecialDiseaseType,
} from '@/api/special-disease'

const { t } = useI18n()

// 状态
const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const drawerVisible = ref(false)
const isEdit = ref(false)
const formTab = ref('basic')
const allTypes = ref<SpecialDiseaseType[]>([])
const selectedType = ref<SpecialDiseaseType | null>(null)

const formData = reactive<Partial<SpecialDiseaseType>>({
  diseaseCode: '',
  diseaseName: '',
  category: '',
  description: '',
  inclusionCriteria: '',
  exclusionCriteria: '',
  coreIndicators: [],
  assessmentTemplate: [],
  managementGuidelines: '',
  status: 'active'
})

const formRef = ref()
const formRules = {
  diseaseCode: [{ required: true, message: t('specialDisease.types.enterCode'), trigger: 'blur' }],
  diseaseName: [{ required: true, message: t('specialDisease.types.enterName'), trigger: 'blur' }],
  category: [{ required: true, message: t('specialDisease.types.selectCategory'), trigger: 'change' }]
}

// 预置专病类型配置
const presetTypeConfigs = [
  {
    diseaseCode: 'DIABETES',
    diseaseName: '2型糖尿病',
    category: 'metabolic',
    description: '2型糖尿病是一种慢性代谢性疾病，以高血糖为主要特征',
    color: '#EF4444',
    gradient: 'linear-gradient(135deg, #EF4444 0%, #DC2626 100%)',
    emoji: '🩺'
  },
  {
    diseaseCode: 'HYPERTENSION',
    diseaseName: '原发性高血压',
    category: 'cardiovascular',
    description: '原发性高血压是以血压升高为主要临床表现的综合征',
    color: '#3B82F6',
    gradient: 'linear-gradient(135deg, #3B82F6 0%, #2563EB 100%)',
    emoji: '💓'
  },
  {
    diseaseCode: 'CHD',
    diseaseName: '冠状动脉粥样硬化性心脏病',
    category: 'cardiovascular',
    description: '冠心病是由于冠状动脉粥样硬化使血管腔狭窄或阻塞',
    color: '#8B5CF6',
    gradient: 'linear-gradient(135deg, #8B5CF6 0%, #7C3AED 100%)',
    emoji: '❤️'
  },
  {
    diseaseCode: 'STROKE',
    diseaseName: '脑卒中',
    category: 'cerebrovascular',
    description: '脑卒中是由于脑血管突然破裂或阻塞导致脑组织损伤',
    color: '#EC4899',
    gradient: 'linear-gradient(135deg, #EC4899 0%, #DB2777 100%)',
    emoji: '🧠'
  },
  {
    diseaseCode: 'COPD',
    diseaseName: '慢性阻塞性肺疾病',
    category: 'respiratory',
    description: '慢阻肺是一种常见的、可预防和可治疗的疾病',
    color: '#F59E0B',
    gradient: 'linear-gradient(135deg, #F59E0B 0%, #D97706 100%)',
    emoji: '🫁'
  }
]

// 合并预置类型和数据库类型
const presetTypes = computed(() => {
  return presetTypeConfigs.map(config => {
    const dbType = allTypes.value.find(t => t.diseaseCode === config.diseaseCode)
    return { ...config, ...dbType }
  })
})

const customTypes = computed(() => {
  const presetCodes = presetTypeConfigs.map(c => c.diseaseCode)
  return allTypes.value.filter(t => !presetCodes.includes(t.diseaseCode || ''))
})

// ICD编码数组
const icdCodesArray = computed({
  get: () => {
    if (!formData.icd10Codes) return []
    try {
      return JSON.parse(formData.icd10Codes)
    } catch {
      return []
    }
  },
  set: (val) => {
    formData.icd10Codes = JSON.stringify(val)
  }
})

// 核心指标数组
const coreIndicatorsArray = computed({
  get: () => formData.coreIndicators || [],
  set: (val) => { formData.coreIndicators = val }
})

// 评估模板
const assessmentTemplateName = ref('')
const assessmentItems = ref<any[]>([])

// 常用ICD编码
const commonIcdCodes = [
  'E10', 'E11', 'E12', 'E13', 'E14',
  'I10', 'I11', 'I12', 'I13', 'I15',
  'I20', 'I21', 'I22', 'I23', 'I24', 'I25',
  'I60', 'I61', 'I62', 'I63', 'I64',
  'J41', 'J42', 'J43', 'J44'
]

// 辅助函数
function getCategoryLabel(category?: string) {
  const map: Record<string, string> = {
    metabolic: '代谢性疾病',
    cardiovascular: '心血管疾病',
    cerebrovascular: '脑血管疾病',
    respiratory: '呼吸系统疾病',
    oncology: '肿瘤',
    other: '其他'
  }
  return map[category || ''] || category
}

function getTypeGradient(code?: string) {
  const config = presetTypeConfigs.find(c => c.diseaseCode === code)
  return config?.gradient || 'linear-gradient(135deg, #3B82F6 0%, #2563EB 100%)'
}

function getTypeEmoji(code?: string) {
  const config = presetTypeConfigs.find(c => c.diseaseCode === code)
  return config?.emoji || '🏥'
}

// 加载数据
async function loadTypes() {
  loading.value = true
  try {
    const response = await specialDiseaseTypeApi.getTypes()
    allTypes.value = response.data || []
  } catch (error) {
    console.error('Failed to load types:', error)
  } finally {
    loading.value = false
  }
}

// 事件处理
function handleCreate() {
  isEdit.value = false
  formTab.value = 'basic'
  Object.assign(formData, {
    diseaseCode: '',
    diseaseName: '',
    category: '',
    description: '',
    inclusionCriteria: '',
    exclusionCriteria: '',
    coreIndicators: [],
    assessmentTemplate: [],
    managementGuidelines: '',
    status: 'active'
  })
  assessmentTemplateName.value = ''
  assessmentItems.value = []
  dialogVisible.value = true
}

function handleViewType(type: any) {
  selectedType.value = type
  drawerVisible.value = true
}

function handleEditType(type: any) {
  isEdit.value = true
  formTab.value = 'basic'
  Object.assign(formData, type)
  dialogVisible.value = true
}

async function handleDeleteType(type: SpecialDiseaseType) {
  try {
    await ElMessageBox.confirm(
      t('specialDisease.types.deleteConfirm'),
      t('common.warning'),
      { type: 'warning' }
    )
    await specialDiseaseTypeApi.deleteType(type.id!)
    ElMessage.success(t('messages.deleteSuccess'))
    loadTypes()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to delete type:', error)
      ElMessage.error(t('messages.deleteFailed'))
    }
  }
}

async function handleStatusChange(type: SpecialDiseaseType) {
  try {
    await specialDiseaseTypeApi.updateType(type.id!, { status: type.status })
    ElMessage.success(t('messages.updateSuccess'))
  } catch (error) {
    console.error('Failed to update status:', error)
    ElMessage.error(t('messages.saveFailed'))
  }
}

function addIndicator() {
  if (!formData.coreIndicators) {
    formData.coreIndicators = []
  }
  formData.coreIndicators.push({
    code: '',
    name: '',
    unit: '',
    normalRange: '',
    targetRange: ''
  })
}

function removeIndicator(index: number) {
  formData.coreIndicators?.splice(index, 1)
}

function addAssessmentItem() {
  assessmentItems.value.push({
    code: '',
    name: '',
    type: 'select'
  })
}

function removeAssessmentItem(index: number) {
  assessmentItems.value.splice(index, 1)
}

async function handleSubmit() {
  try {
    await formRef.value?.validate()
    submitting.value = true

    // 构建评估模板
    if (assessmentTemplateName.value && assessmentItems.value.length) {
      formData.assessmentTemplate = [{
        code: formData.diseaseCode + '_ASSESSMENT',
        name: assessmentTemplateName.value,
        items: assessmentItems.value
      }]
    }

    if (isEdit.value) {
      await specialDiseaseTypeApi.updateType(formData.id!, formData)
      ElMessage.success(t('messages.updateSuccess'))
    } else {
      await specialDiseaseTypeApi.createType(formData)
      ElMessage.success(t('messages.createSuccess'))
    }

    dialogVisible.value = false
    loadTypes()
  } catch (error) {
    console.error('Failed to save type:', error)
    ElMessage.error(t('messages.saveFailed'))
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadTypes()
})
</script>

<style scoped lang="scss">
.special-disease-types-page {
  padding: 0;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: 16px;
}

// 预置类型网格
.preset-section {
  margin-bottom: 32px;
}

.types-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 20px;
}

.type-card {
  background: var(--color-bg-elevated);
  border-radius: var(--radius-xl);
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid var(--color-border-light);
  box-shadow: var(--shadow-sm);

  &:hover {
    transform: translateY(-4px);
    border-color: var(--type-color);
    box-shadow: var(--shadow-lg);

    .type-footer {
      opacity: 1;
    }
  }
}

.type-header {
  position: relative;
  padding: 20px;
  display: flex;
  justify-content: center;
}

.type-icon {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.icon-emoji {
  font-size: 32px;
}

.type-badge {
  position: absolute;
  top: 12px;
  right: 12px;
}

.type-body {
  padding: 0 20px 20px;
  text-align: center;
}

.type-name {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 8px;
  color: var(--color-text-primary);
}

.type-desc {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin: 0 0 12px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.type-meta {
  display: flex;
  justify-content: center;
  gap: 16px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.type-footer {
  display: flex;
  justify-content: center;
  gap: 16px;
  padding: 12px 20px;
  background: var(--color-bg-secondary);
  opacity: 0;
  transition: opacity 0.3s ease;
}

// 自定义类型区域
.custom-section {
  margin-top: 32px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.table-card {
  border-radius: var(--radius-lg);
  border: 1px solid var(--color-border-light);
  box-shadow: var(--shadow-sm);
}

// 对话框
.type-dialog {
  :deep(.el-dialog__body) {
    padding-top: 0;
  }
}

.type-form {
  padding: 10px 0;
}

.indicators-editor,
.assessment-editor {
  .editor-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    font-weight: 500;
  }
}

.assessment-items {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.assessment-item {
  padding: 12px;
  background: var(--color-bg-secondary);
  border-radius: var(--radius-md);
  border: 1px solid var(--color-border-light);

  .item-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 8px;
    font-size: 13px;
    font-weight: 500;
    color: var(--color-text-primary);
  }
}

// 抽屉
.type-drawer {
  .type-hero {
    height: 120px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: -20px -20px 20px;
  }

  .hero-emoji {
    font-size: 48px;
  }
}

.type-descriptions {
  margin-bottom: 24px;
}

.criteria-content {
  white-space: pre-wrap;
  font-size: 13px;
}

.drawer-section {
  h4 {
    font-size: 14px;
    font-weight: 600;
    margin-bottom: 12px;
    color: var(--color-text-primary);
  }
}

.indicator-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.indicator-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  background: var(--color-bg-secondary);
  border-radius: var(--radius-md);
  font-size: 13px;
  border: 1px solid var(--color-border-light);
}

.indicator-name {
  font-weight: 500;
  color: var(--color-text-primary);
}

.indicator-unit {
  color: var(--color-text-secondary);
}

.indicator-target {
  margin-left: auto;
  color: var(--color-primary);
  font-weight: 500;
}

// 响应式
@media (max-width: 1400px) {
  .types-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 1000px) {
  .types-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 640px) {
  .types-grid {
    grid-template-columns: 1fr;
  }
}
</style>

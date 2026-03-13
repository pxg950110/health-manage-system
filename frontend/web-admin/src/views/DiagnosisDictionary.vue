<template>
  <div class="diagnosis-dictionary">
    <div class="page-header">
      <h1>{{ t('diagnosis.title') }}</h1>
      <p class="subtitle">{{ t('diagnosis.subtitle') }}</p>
    </div>

    <div class="stats-cards">
      <div class="stat-card">
        <div class="stat-icon total-icon">
          <el-icon><Document /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.total }}</div>
          <div class="stat-label">{{ t('diagnosis.totalDiagnosis') }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon chronic-icon">
          <el-icon><Timer /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.chronic }}</div>
          <div class="stat-label">{{ t('diagnosis.chronicDiagnosis') }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon infectious-icon">
          <el-icon><Warning /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.infectious }}</div>
          <div class="stat-label">{{ t('diagnosis.infectiousDiagnosis') }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon main-icon">
          <el-icon><Star /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.main }}</div>
          <div class="stat-label">{{ t('diagnosis.mainDiagnosis') }}</div>
        </div>
      </div>
    </div>

    <div class="content-card">
      <div class="toolbar">
        <div class="search-area">
          <el-input
            v-model="searchKeyword"
            :placeholder="t('diagnosis.searchPlaceholder')"
            prefix-icon="Search"
            clearable
            style="width: 300px"
            @input="handleSearch"
          />
          <el-select v-model="filterChapter" :placeholder="t('diagnosis.filterByChapter')" clearable style="width: 150px; margin-left: 12px" @change="handleFilter">
            <el-option v-for="chapter in chapters" :key="chapter.value" :label="chapter.label" :value="chapter.value" />
          </el-select>
          <el-checkbox v-model="showChronicOnly" style="margin-left: 12px" @change="handleFilter">
            {{ t('diagnosis.chronicOnly') }}
          </el-checkbox>
        </div>
        <div class="action-area">
          <el-button @click="loadChronicDiagnosis">
            <el-icon><Timer /></el-icon>
            {{ t('diagnosis.viewChronic') }}
          </el-button>
        </div>
      </div>

      <el-table :data="filteredDiagnosis" style="width: 100%" border v-loading="loading">
        <el-table-column prop="icdCode" :label="t('diagnosis.icdCode')" width="120" />
        <el-table-column prop="icdName" :label="t('diagnosis.icdName')" min-width="200" />
        <el-table-column prop="icdNameEn" :label="t('diagnosis.icdNameEn')" min-width="150" show-overflow-tooltip />
        <el-table-column prop="chapter" :label="t('diagnosis.chapter')" width="100" />
        <el-table-column prop="isChronic" :label="t('diagnosis.isChronic')" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.isChronic" type="warning" size="small">{{ t('common.yes') }}</el-tag>
            <el-tag v-else type="info" size="small">{{ t('common.no') }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isInfectious" :label="t('diagnosis.isInfectious')" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.isInfectious" type="danger" size="small">{{ t('common.yes') }}</el-tag>
            <el-tag v-else type="info" size="small">{{ t('common.no') }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isMain" :label="t('diagnosis.isMain')" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.isMain" type="success" size="small">{{ t('common.yes') }}</el-tag>
            <el-tag v-else type="info" size="small">{{ t('common.no') }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="t('common.actions')" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleViewDetail(row)">
              {{ t('common.view') }}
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
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </div>

    <el-dialog v-model="detailVisible" :title="t('diagnosis.detailTitle')" width="600px">
      <el-descriptions :column="2" border v-if="currentDiagnosis">
        <el-descriptions-item :label="t('diagnosis.icdCode')">{{ currentDiagnosis.icdCode }}</el-descriptions-item>
        <el-descriptions-item :label="t('diagnosis.chapter')">{{ currentDiagnosis.chapter }}</el-descriptions-item>
        <el-descriptions-item :label="t('diagnosis.icdName')" :span="2">{{ currentDiagnosis.icdName }}</el-descriptions-item>
        <el-descriptions-item :label="t('diagnosis.icdNameEn')" :span="2">{{ currentDiagnosis.icdNameEn || '-' }}</el-descriptions-item>
        <el-descriptions-item :label="t('diagnosis.block')">{{ currentDiagnosis.block || '-' }}</el-descriptions-item>
        <el-descriptions-item :label="t('diagnosis.category')">{{ currentDiagnosis.category || '-' }}</el-descriptions-item>
        <el-descriptions-item :label="t('diagnosis.isChronic')">
          <el-tag v-if="currentDiagnosis.isChronic" type="warning">{{ t('common.yes') }}</el-tag>
          <el-tag v-else type="info">{{ t('common.no') }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item :label="t('diagnosis.isInfectious')">
          <el-tag v-if="currentDiagnosis.isInfectious" type="danger">{{ t('common.yes') }}</el-tag>
          <el-tag v-else type="info">{{ t('common.no') }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item :label="t('diagnosis.genderSpecific')">{{ currentDiagnosis.genderSpecific || '-' }}</el-descriptions-item>
        <el-descriptions-item :label="t('diagnosis.ageRange')">{{ currentDiagnosis.ageRange || '-' }}</el-descriptions-item>
        <el-descriptions-item :label="t('diagnosis.description')" :span="2">{{ currentDiagnosis.description || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Document, Timer, Warning, Star } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import { diagnosisApi, type Diagnosis } from '@/api/diagnosis'

const { t } = useI18n()

const diagnosisList = ref<Diagnosis[]>([])
const searchKeyword = ref('')
const filterChapter = ref('')
const showChronicOnly = ref(false)
const loading = ref(false)
const detailVisible = ref(false)
const currentDiagnosis = ref<Diagnosis | null>(null)
const currentPage = ref(1)
const pageSize = ref(20)
const totalElements = ref(0)

const stats = reactive({
  total: 0,
  chronic: 0,
  infectious: 0,
  main: 0
})

const chapters = [
  { value: 'A', label: 'A - 传染病和寄生虫病' },
  { value: 'B', label: 'B - 传染病和寄生虫病' },
  { value: 'C', label: 'C - 肿瘤' },
  { value: 'D', label: 'D - 血液及造血器官疾病' },
  { value: 'E', label: 'E - 内分泌、营养和代谢疾病' },
  { value: 'F', label: 'F - 精神和行为障碍' },
  { value: 'G', label: 'G - 神经系统疾病' },
  { value: 'H', label: 'H - 眼和附器疾病' },
  { value: 'I', label: 'I - 循环系统疾病' },
  { value: 'J', label: 'J - 呼吸系统疾病' },
  { value: 'K', label: 'K - 消化系统疾病' },
  { value: 'L', label: 'L - 皮肤和皮下组织疾病' },
  { value: 'M', label: 'M - 肌肉骨骼系统和结缔组织疾病' },
  { value: 'N', label: 'N - 泌尿生殖系统疾病' },
  { value: 'O', label: 'O - 妊娠、分娩和产褥期' },
  { value: 'P', label: 'P - 起源于围生期的某些情况' },
  { value: 'Q', label: 'Q - 先天性畸形、变形和染色体异常' },
  { value: 'R', label: 'R - 症状、体征和临床与实验室异常所见' },
  { value: 'S', label: 'S - 损伤、中毒和外因的某些其他后果' },
  { value: 'T', label: 'T - 损伤、中毒和外因的某些其他后果' },
  { value: 'Z', label: 'Z - 影响健康状态的因素' }
]

const filteredDiagnosis = computed(() => {
  let result = diagnosisList.value

  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(d =>
      d.icdCode.toLowerCase().includes(keyword) ||
      d.icdName.toLowerCase().includes(keyword) ||
      (d.icdNameEn && d.icdNameEn.toLowerCase().includes(keyword))
    )
  }

  if (filterChapter.value) {
    result = result.filter(d => d.chapter === filterChapter.value)
  }

  if (showChronicOnly.value) {
    result = result.filter(d => d.isChronic)
  }

  totalElements.value = result.length
  const start = (currentPage.value - 1) * pageSize.value
  return result.slice(start, start + pageSize.value)
})

async function loadDiagnosis() {
  loading.value = true
  try {
    if (searchKeyword.value) {
      diagnosisList.value = await diagnosisApi.search(searchKeyword.value)
    } else {
      diagnosisList.value = await diagnosisApi.search('')
    }
    updateStats(diagnosisList.value)
  } catch (error) {
    ElMessage.error(t('common.loadFailed'))
  } finally {
    loading.value = false
  }
}

async function loadChronicDiagnosis() {
  loading.value = true
  try {
    diagnosisList.value = await diagnosisApi.getChronic()
    showChronicOnly.value = false
    updateStats(diagnosisList.value)
    ElMessage.success(t('common.success'))
  } catch (error) {
    ElMessage.error(t('common.loadFailed'))
  } finally {
    loading.value = false
  }
}

function updateStats(data: Diagnosis[]) {
  stats.total = data.length
  stats.chronic = data.filter(d => d.isChronic).length
  stats.infectious = data.filter(d => d.isInfectious).length
  stats.main = data.filter(d => d.isMain).length
}

function handleSearch() {
  currentPage.value = 1
  loadDiagnosis()
}

function handleFilter() {
  currentPage.value = 1
}

function handleSizeChange() {
  currentPage.value = 1
}

function handlePageChange() {
}

function handleViewDetail(row: Diagnosis) {
  currentDiagnosis.value = row
  detailVisible.value = true
}

onMounted(() => {
  loadDiagnosis()
})
</script>

<style scoped lang="scss">
.diagnosis-dictionary {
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

.stats-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  background: var(--color-bg-elevated);
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.total-icon {
  background: #eff6ff;
  color: #3b82f6;
}

.chronic-icon {
  background: #fef3c7;
  color: #f59e0b;
}

.infectious-icon {
  background: #fee2e2;
  color: #ef4444;
}

.main-icon {
  background: #f0fdf4;
  color: #22c55e;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.stat-label {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin-top: 4px;
}

.content-card {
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

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 1200px) {
  .stats-cards {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .stats-cards {
    grid-template-columns: 1fr;
  }

  .toolbar {
    flex-direction: column;
    gap: 12px;
    align-items: stretch;
  }

  .search-area {
    flex-wrap: wrap;
    gap: 8px;
  }

  .search-area .el-input,
  .search-area .el-select {
    width: 100% !important;
    margin-left: 0 !important;
  }
}
</style>

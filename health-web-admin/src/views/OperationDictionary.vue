<template>
  <div class="operation-dictionary">
    <div class="page-header">
      <h1>{{ t('operation.title') }}</h1>
      <p class="subtitle">{{ t('operation.subtitle') }}</p>
    </div>

    <div class="stats-cards">
      <div class="stat-card">
        <div class="stat-icon total-icon">
          <el-icon><Document /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.total }}</div>
          <div class="stat-label">{{ t('operation.totalOperations') }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon level1-icon">
          <el-icon><Star /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.level1 }}</div>
          <div class="stat-label">{{ t('operation.level1') }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon level2-icon">
          <el-icon><StarFilled /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.level2 }}</div>
          <div class="stat-label">{{ t('operation.level2') }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon level3-icon">
          <el-icon><Medal /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.level3 }}</div>
          <div class="stat-label">{{ t('operation.level3') }}</div>
        </div>
      </div>
    </div>

    <div class="content-card">
      <div class="toolbar">
        <div class="search-area">
          <el-input
            v-model="searchKeyword"
            :placeholder="t('operation.searchPlaceholder')"
            prefix-icon="Search"
            clearable
            style="width: 300px"
            @input="handleSearch"
          />
          <el-select v-model="filterLevel" :placeholder="t('operation.filterByLevel')" clearable style="width: 150px; margin-left: 12px" @change="handleFilter">
            <el-option :label="t('operation.level1')" value="1" />
            <el-option :label="t('operation.level2')" value="2" />
            <el-option :label="t('operation.level3')" value="3" />
            <el-option :label="t('operation.level4')" value="4" />
          </el-select>
        </div>
      </div>

      <el-table :data="filteredOperations" style="width: 100%" border v-loading="loading">
        <el-table-column prop="opCode" :label="t('operation.opCode')" width="120" />
        <el-table-column prop="opName" :label="t('operation.opName')" min-width="200" />
        <el-table-column prop="opNameEn" :label="t('operation.opNameEn')" min-width="150" show-overflow-tooltip />
        <el-table-column prop="opLevel" :label="t('operation.opLevel')" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getLevelTagType(row.opLevel)">
              {{ getLevelLabel(row.opLevel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="opType" :label="t('operation.opType')" width="120" />
        <el-table-column prop="riskLevel" :label="t('operation.riskLevel')" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getRiskTagType(row.riskLevel)" size="small">
              {{ row.riskLevel || '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="avgDuration" :label="t('operation.avgDuration')" width="100" align="center">
          <template #default="{ row }">
            {{ row.avgDuration ? `${row.avgDuration}${t('operation.minutes')}` : '-' }}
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

    <el-dialog v-model="detailVisible" :title="t('operation.detailTitle')" width="700px">
      <el-descriptions :column="2" border v-if="currentOperation">
        <el-descriptions-item :label="t('operation.opCode')">{{ currentOperation.opCode }}</el-descriptions-item>
        <el-descriptions-item :label="t('operation.opLevel')">
          <el-tag :type="getLevelTagType(currentOperation.opLevel)">
            {{ getLevelLabel(currentOperation.opLevel) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item :label="t('operation.opName')" :span="2">{{ currentOperation.opName }}</el-descriptions-item>
        <el-descriptions-item :label="t('operation.opNameEn')" :span="2">{{ currentOperation.opNameEn || '-' }}</el-descriptions-item>
        <el-descriptions-item :label="t('operation.opType')">{{ currentOperation.opType || '-' }}</el-descriptions-item>
        <el-descriptions-item :label="t('operation.riskLevel')">
          <el-tag :type="getRiskTagType(currentOperation.riskLevel)" size="small">
            {{ currentOperation.riskLevel || '-' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item :label="t('operation.anesthesiaType')">{{ currentOperation.anesthesiaType || '-' }}</el-descriptions-item>
        <el-descriptions-item :label="t('operation.incisionType')">{{ currentOperation.incisionType || '-' }}</el-descriptions-item>
        <el-descriptions-item :label="t('operation.avgDuration')">{{ currentOperation.avgDuration ? `${currentOperation.avgDuration}${t('operation.minutes')}` : '-' }}</el-descriptions-item>
        <el-descriptions-item :label="t('operation.requiredStaff')">{{ currentOperation.requiredStaff || '-' }}</el-descriptions-item>
        <el-descriptions-item :label="t('operation.indication')" :span="2">{{ currentOperation.indication || '-' }}</el-descriptions-item>
        <el-descriptions-item :label="t('operation.contraindication')" :span="2">{{ currentOperation.contraindication || '-' }}</el-descriptions-item>
        <el-descriptions-item :label="t('operation.preOpPreparation')" :span="2">{{ currentOperation.preOpPreparation || '-' }}</el-descriptions-item>
        <el-descriptions-item :label="t('operation.postOpCare')" :span="2">{{ currentOperation.postOpCare || '-' }}</el-descriptions-item>
        <el-descriptions-item :label="t('operation.description')" :span="2">{{ currentOperation.description || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Document, Star, StarFilled, Medal } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import { operationApi, type Operation } from '@/api/operation'

const { t } = useI18n()

const operationList = ref<Operation[]>([])
const searchKeyword = ref('')
const filterLevel = ref('')
const loading = ref(false)
const detailVisible = ref(false)
const currentOperation = ref<Operation | null>(null)
const currentPage = ref(1)
const pageSize = ref(20)
const totalElements = ref(0)

const stats = reactive({
  total: 0,
  level1: 0,
  level2: 0,
  level3: 0
})

const filteredOperations = computed(() => {
  let result = operationList.value

  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(o =>
      o.opCode.toLowerCase().includes(keyword) ||
      o.opName.toLowerCase().includes(keyword) ||
      (o.opNameEn && o.opNameEn.toLowerCase().includes(keyword))
    )
  }

  if (filterLevel.value) {
    result = result.filter(o => o.opLevel === filterLevel.value)
  }

  totalElements.value = result.length
  const start = (currentPage.value - 1) * pageSize.value
  return result.slice(start, start + pageSize.value)
})

function getLevelTagType(level?: string): string {
  const types: Record<string, string> = {
    '1': 'success',
    '2': 'primary',
    '3': 'warning',
    '4': 'danger'
  }
  return types[level || ''] || 'info'
}

function getLevelLabel(level?: string): string {
  const labels: Record<string, string> = {
    '1': t('operation.level1'),
    '2': t('operation.level2'),
    '3': t('operation.level3'),
    '4': t('operation.level4')
  }
  return labels[level || ''] || level || '-'
}

function getRiskTagType(risk?: string): string {
  const types: Record<string, string> = {
    '低': 'success',
    '中': 'warning',
    '高': 'danger'
  }
  return types[risk || ''] || 'info'
}

async function loadOperations() {
  loading.value = true
  try {
    if (searchKeyword.value) {
      operationList.value = await operationApi.search(searchKeyword.value)
    } else {
      operationList.value = await operationApi.search('')
    }
    updateStats(operationList.value)
  } catch (error) {
    ElMessage.error(t('common.loadFailed'))
  } finally {
    loading.value = false
  }
}

function updateStats(data: Operation[]) {
  stats.total = data.length
  stats.level1 = data.filter(o => o.opLevel === '1').length
  stats.level2 = data.filter(o => o.opLevel === '2').length
  stats.level3 = data.filter(o => o.opLevel === '3').length
}

function handleSearch() {
  currentPage.value = 1
  loadOperations()
}

function handleFilter() {
  currentPage.value = 1
}

function handleSizeChange() {
  currentPage.value = 1
}

function handlePageChange() {
}

function handleViewDetail(row: Operation) {
  currentOperation.value = row
  detailVisible.value = true
}

onMounted(() => {
  loadOperations()
})
</script>

<style scoped lang="scss">
.operation-dictionary {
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

.level1-icon {
  background: #f0fdf4;
  color: #22c55e;
}

.level2-icon {
  background: #fef3c7;
  color: #f59e0b;
}

.level3-icon {
  background: #fee2e2;
  color: #ef4444;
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

<template>
  <div class="patient-list-widget">
    <!-- 工具栏 -->
    <div class="widget-toolbar">
      <div class="search-box">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索患者姓名、病历号..."
          :prefix-icon="Search"
          clearable
          @input="handleSearch"
        />
      </div>
      <div class="toolbar-actions">
        <el-button @click="showFilters = !showFilters" :type="hasActiveFilters ? 'primary' : 'default'">
          <el-icon><Filter /></el-icon>
          筛选
          <el-badge v-if="activeFilterCount > 0" :value="activeFilterCount" />
        </el-button>
        <el-button @click="handleAddPatient">
          <el-icon><Plus /></el-icon>
          添加患者
        </el-button>
      </div>
    </div>

    <!-- 高级筛选面板 -->
    <Transition name="slide">
      <div v-if="showFilters" class="filter-panel">
        <el-form :model="filters" label-width="80px" inline>
          <el-form-item label="风险等级">
            <el-select v-model="filters.riskLevel" placeholder="全部" clearable>
              <el-option label="高危" value="high" />
              <el-option label="中危" value="medium" />
              <el-option label="低危" value="low" />
            </el-select>
          </el-form-item>
          <el-form-item label="控制状态">
            <el-select v-model="filters.controlStatus" placeholder="全部" clearable>
              <el-option label="达标" value="controlled" />
              <el-option label="部分达标" value="partial" />
              <el-option label="未达标" value="uncontrolled" />
            </el-select>
          </el-form-item>
          <el-form-item label="随访状态">
            <el-select v-model="filters.followUpStatus" placeholder="全部" clearable>
              <el-option label="待随访" value="pending" />
              <el-option label="已完成" value="completed" />
              <el-option label="逾期" value="overdue" />
            </el-select>
          </el-form-item>
          <el-form-item label="年龄范围">
            <el-input-number v-model="filters.ageMin" :min="0" :max="150" placeholder="最小" style="width: 100px" />
            <span style="margin: 0 8px">-</span>
            <el-input-number v-model="filters.ageMax" :min="0" :max="150" placeholder="最大" style="width: 100px" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="applyFilters">应用筛选</el-button>
            <el-button @click="resetFilters">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
    </Transition>

    <!-- 患者表格 -->
    <el-table
      :data="filteredPatients"
      style="width: 100%"
      stripe
      @row-click="handleRowClick"
      highlight-current-row
    >
      <el-table-column prop="name" label="姓名" width="100" fixed>
        <template #default="{ row }">
          <div class="patient-name-cell">
            <el-avatar :size="32">{{ row.name.charAt(0) }}</el-avatar>
            <span>{{ row.name }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="gender" label="性别" width="60">
        <template #default="{ row }">
          {{ row.gender === 'male' ? '男' : '女' }}
        </template>
      </el-table-column>
      <el-table-column prop="age" label="年龄" width="60" />
      <el-table-column prop="medicalRecordNo" label="病历号" width="120" />
      <el-table-column label="风险等级" width="100">
        <template #default="{ row }">
          <el-tag :type="getRiskTagType(row.riskLevel)" effect="plain" size="small">
            {{ getRiskLabel(row.riskLevel) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="控制状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getControlTagType(row.controlStatus)" size="small">
            {{ getControlLabel(row.controlStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="lastVisitDate" label="最近随访" width="110" />
      <el-table-column prop="nextFollowUpDate" label="下次随访" width="110">
        <template #default="{ row }">
          <span :class="{ 'text-warning': isOverdue(row.nextFollowUpDate) }">
            {{ row.nextFollowUpDate }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="快捷操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button-group size="small">
            <el-tooltip content="查看详情" placement="top">
              <el-button @click.stop="viewDetail(row)">
                <el-icon><View /></el-icon>
              </el-button>
            </el-tooltip>
            <el-tooltip content="随访记录" placement="top">
              <el-button @click.stop="addFollowUp(row)">
                <el-icon><ChatDotRound /></el-icon>
              </el-button>
            </el-tooltip>
            <el-tooltip content="健康档案" placement="top">
              <el-button @click.stop="viewHealthRecord(row)">
                <el-icon><Folder /></el-icon>
              </el-button>
            </el-tooltip>
            <el-dropdown trigger="click" @command="(cmd: string) => handleCommand(cmd, row)" @click.stop>
              <el-button>
                <el-icon><More /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="edit">编辑信息</el-dropdown-item>
                  <el-dropdown-item command="transfer">转诊</el-dropdown-item>
                  <el-dropdown-item command="archive">归档</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </el-button-group>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-wrapper">
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Search, Filter, Plus, View, ChatDotRound, Folder, More
} from '@element-plus/icons-vue'

interface Patient {
  id: string
  name: string
  gender: 'male' | 'female'
  age: number
  medicalRecordNo: string
  riskLevel: 'high' | 'medium' | 'low'
  controlStatus: 'controlled' | 'partial' | 'uncontrolled'
  lastVisitDate: string
  nextFollowUpDate: string
}

const props = defineProps<{
  diseaseType?: string
  config?: Record<string, any>
}>()

const emit = defineEmits<{
  (e: 'select-patient', patient: Patient): void
  (e: 'view-detail', patient: Patient): void
}>()

const router = useRouter()

const searchKeyword = ref('')
const showFilters = ref(false)

const filters = ref({
  riskLevel: '',
  controlStatus: '',
  followUpStatus: '',
  ageMin: undefined as number | undefined,
  ageMax: undefined as number | undefined
})

const pagination = ref({
  page: 1,
  pageSize: 20,
  total: 0
})

// 模拟患者数据
const patients = ref<Patient[]>([
  { id: '1', name: '张三', gender: 'male', age: 65, medicalRecordNo: 'P20230001', riskLevel: 'high', controlStatus: 'partial', lastVisitDate: '2026-03-10', nextFollowUpDate: '2026-03-25' },
  { id: '2', name: '李四', gender: 'female', age: 58, medicalRecordNo: 'P20230002', riskLevel: 'medium', controlStatus: 'controlled', lastVisitDate: '2026-03-08', nextFollowUpDate: '2026-04-08' },
  { id: '3', name: '王五', gender: 'male', age: 72, medicalRecordNo: 'P20230003', riskLevel: 'low', controlStatus: 'controlled', lastVisitDate: '2026-03-05', nextFollowUpDate: '2026-04-05' },
  { id: '4', name: '赵六', gender: 'female', age: 45, medicalRecordNo: 'P20230004', riskLevel: 'medium', controlStatus: 'uncontrolled', lastVisitDate: '2026-03-12', nextFollowUpDate: '2026-03-20' },
  { id: '5', name: '钱七', gender: 'male', age: 68, medicalRecordNo: 'P20230005', riskLevel: 'high', controlStatus: 'uncontrolled', lastVisitDate: '2026-02-28', nextFollowUpDate: '2026-03-15' }
])

const activeFilterCount = computed(() => {
  return Object.values(filters.value).filter(v => v !== '' && v !== undefined).length
})

const hasActiveFilters = computed(() => activeFilterCount.value > 0)

const filteredPatients = computed(() => {
  let result = patients.value

  // 搜索过滤
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(p =>
      p.name.toLowerCase().includes(keyword) ||
      p.medicalRecordNo.toLowerCase().includes(keyword)
    )
  }

  // 风险等级过滤
  if (filters.value.riskLevel) {
    result = result.filter(p => p.riskLevel === filters.value.riskLevel)
  }

  // 控制状态过滤
  if (filters.value.controlStatus) {
    result = result.filter(p => p.controlStatus === filters.value.controlStatus)
  }

  // 年龄过滤
  if (filters.value.ageMin !== undefined) {
    result = result.filter(p => p.age >= filters.value.ageMin!)
  }
  if (filters.value.ageMax !== undefined) {
    result = result.filter(p => p.age <= filters.value.ageMax!)
  }

  return result
})

const handleSearch = () => {
  pagination.value.page = 1
}

const applyFilters = () => {
  pagination.value.page = 1
  showFilters.value = false
}

const resetFilters = () => {
  filters.value = {
    riskLevel: '',
    controlStatus: '',
    followUpStatus: '',
    ageMin: undefined,
    ageMax: undefined
  }
  pagination.value.page = 1
}

const handleRowClick = (row: Patient) => {
  emit('select-patient', row)
}

const viewDetail = (patient: Patient) => {
  emit('view-detail', patient)
  router.push(`/chronic-disease/${props.diseaseType}/patient/${patient.id}`)
}

const addFollowUp = (patient: Patient) => {
  ElMessage.info(`为 ${patient.name} 添加随访记录`)
}

const viewHealthRecord = (patient: Patient) => {
  router.push(`/patient/${patient.id}/health-record`)
}

const handleCommand = (command: string, patient: Patient) => {
  switch (command) {
    case 'edit':
      ElMessage.info(`编辑 ${patient.name} 的信息`)
      break
    case 'transfer':
      ElMessage.info(`转诊 ${patient.name}`)
      break
    case 'archive':
      ElMessage.info(`归档 ${patient.name}`)
      break
  }
}

const handleAddPatient = () => {
  ElMessage.info('添加新患者')
}

const handleSizeChange = (size: number) => {
  pagination.value.pageSize = size
  pagination.value.page = 1
}

const handlePageChange = (page: number) => {
  pagination.value.page = page
}

const getRiskTagType = (level: string) => {
  const types: Record<string, string> = { high: 'danger', medium: 'warning', low: 'success' }
  return types[level] || 'info'
}

const getRiskLabel = (level: string) => {
  const labels: Record<string, string> = { high: '高危', medium: '中危', low: '低危' }
  return labels[level] || level
}

const getControlTagType = (status: string) => {
  const types: Record<string, string> = { controlled: 'success', partial: 'warning', uncontrolled: 'danger' }
  return types[status] || 'info'
}

const getControlLabel = (status: string) => {
  const labels: Record<string, string> = { controlled: '达标', partial: '部分达标', uncontrolled: '未达标' }
  return labels[status] || status
}

const isOverdue = (date: string) => {
  return new Date(date) < new Date()
}

onMounted(() => {
  pagination.value.total = patients.value.length
})
</script>

<style scoped lang="scss">
.patient-list-widget {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.widget-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.search-box {
  flex: 1;
  max-width: 320px;
}

.toolbar-actions {
  display: flex;
  gap: 8px;
}

.filter-panel {
  background: var(--color-bg-secondary);
  border: 1px solid var(--color-border-light);
  border-radius: var(--radius-md);
  padding: 16px;
  margin-bottom: 16px;

  .el-form-item {
    margin-bottom: 8px;
  }
}

.patient-name-cell {
  display: flex;
  align-items: center;
  gap: 8px;

  .el-avatar {
    background: var(--color-primary);
    color: white;
    font-size: 12px;
  }
}

.text-warning {
  color: var(--color-warning);
  font-weight: 600;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}

/* 过渡动画 */
.slide-enter-active,
.slide-leave-active {
  transition: all 0.3s ease;
}

.slide-enter-from,
.slide-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}
</style>

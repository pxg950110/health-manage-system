<template>
  <div class="disease-detail-page">
    <!-- 加载中 -->
    <el-skeleton v-if="loading" :rows="10" animated />

    <!-- 页面内容 -->
    <template v-else-if="diseaseConfig">
      <!-- 顶部导航 -->
      <el-page-header @back="goBack">
        <template #content>
          <div class="header-content">
            <div class="disease-title">
              <div
                class="disease-icon"
                :style="{ background: diseaseConfig.color }"
              >
                <el-icon :size="24">
                  <component :is="diseaseConfig.icon" />
                </el-icon>
              </div>
              <div>
                <h2>{{ diseaseConfig.name }}</h2>
                <p>{{ diseaseConfig.code }}</p>
              </div>
            </div>
          </div>
        </template>
        <template #extra>
          <el-button-group>
            <el-button :icon="Refresh" @click="handleRefresh">刷新数据</el-button>
            <el-button :icon="Download" @click="handleExport">导出</el-button>
            <el-button type="primary" :icon="Setting" @click="goToConfig">
              配置
            </el-button>
          </el-button-group>
        </template>
      </el-page-header>

      <!-- 统计卡片 -->
      <el-row :gutter="20" class="stats-row">
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <el-statistic title="管理患者" :value="statistics.totalPatients">
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-statistic>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <el-statistic title="本月新增" :value="statistics.newPatientsThisMonth">
              <template #prefix>
                <el-icon><Plus /></el-icon>
              </template>
            </el-statistic>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <el-statistic title="高风险患者" :value="statistics.highRiskCount">
              <template #prefix>
                <el-icon style="color: #f56c6c"><Warning /></el-icon>
              </template>
            </el-statistic>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <el-statistic title="待随访" :value="statistics.pendingFollowUp">
              <template #prefix>
                <el-icon style="color: #e6a23c"><Bell /></el-icon>
              </template>
            </el-statistic>
          </el-card>
        </el-col>
      </el-row>

      <!-- 风险分布 -->
      <el-row :gutter="20">
        <el-col :span="16">
          <el-card header="患者列表">
            <template #extra>
              <el-input
                v-model="patientSearch"
                placeholder="搜索患者"
                :prefix-icon="Search"
                clearable
                style="width: 200px"
              />
            </template>

            <el-table
              :data="filteredPatients"
              v-loading="patientsLoading"
              stripe
              @row-click="handleViewPatient"
            >
              <el-table-column label="患者信息" min-width="200">
                <template #default="{ row }">
                  <div class="patient-info">
                    <el-avatar :size="36">{{ row.patientName?.charAt(0) }}</el-avatar>
                    <div class="patient-detail">
                      <div class="name">{{ row.patientName }}</div>
                      <div class="meta">
                        {{ row.gender === 'male' ? '男' : row.gender === 'female' ? '女' : '未知' }}
                        · {{ calculateAge(row.birthDate) }}岁
                      </div>
                    </div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="诊断日期" prop="diagnosisDate" width="120" />
              <el-table-column label="风险等级" width="100" align="center">
                <template #default="{ row }">
                  <el-tag :type="getRiskTagType(row.riskLevel)" size="small">
                    {{ getRiskText(row.riskLevel) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="当前指标" min-width="200">
                <template #default="{ row }">
                  <div class="indicator-chips">
                    <el-tag
                      v-for="(value, code) in row.currentIndicators"
                      :key="code"
                      :type="getIndicatorTagType(value.status)"
                      size="small"
                      class="indicator-chip"
                    >
                      {{ value.name }}: {{ value.value }}
                    </el-tag>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="下次随访" width="120">
                <template #default="{ row }">
                  {{ row.followUpStatus?.nextFollowUpDate || '-' }}
                </template>
              </el-table-column>
              <el-table-column label="操作" width="100" fixed="right">
                <template #default="{ row }">
                  <el-button link type="primary" @click.stop="handleViewPatient(row)">
                    详情
                  </el-button>
                </template>
              </el-table-column>
            </el-table>

            <div class="pagination-wrapper">
              <el-pagination
                v-model:current-page="patientPage"
                v-model:page-size="patientPageSize"
                :total="patientTotal"
                :page-sizes="[10, 20, 50]"
                layout="total, sizes, prev, pager, next"
                @size-change="loadPatients"
                @current-change="loadPatients"
              />
            </div>
          </el-card>
        </el-col>

        <el-col :span="8">
          <!-- 风险分布图 -->
          <el-card header="风险分布" class="chart-card">
            <div ref="riskChartRef" style="height: 200px"></div>
          </el-card>

          <!-- 关键指标统计 -->
          <el-card header="关键指标" class="chart-card" style="margin-top: 20px;">
            <div v-for="(indicator, code) in indicatorStats" :key="code" class="indicator-stat">
              <div class="indicator-header">
                <span class="indicator-name">{{ indicator.name }}</span>
                <el-tag :type="indicator.trend === 'up' ? 'danger' : indicator.trend === 'down' ? 'success' : 'info'" size="small">
                  {{ indicator.trend === 'up' ? '↑' : indicator.trend === 'down' ? '↓' : '→' }}
                </el-tag>
              </div>
              <div class="indicator-value">
                <span class="value">{{ indicator.average?.toFixed(1) }}</span>
                <span class="unit">{{ indicator.unit }}</span>
              </div>
              <el-progress
                :percentage="indicator.abnormalRate"
                :color="indicator.abnormalRate > 30 ? '#f56c6c' : indicator.abnormalRate > 10 ? '#e6a23c' : '#67c23a'"
                :show-text="false"
              />
              <div class="indicator-footer">
                <span>异常率: {{ indicator.abnormalRate?.toFixed(1) }}%</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </template>

    <!-- 错误状态 -->
    <el-empty v-else-if="!loading" description="专病配置不存在">
      <el-button type="primary" @click="goBack">返回列表</el-button>
    </el-empty>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  User, Plus, Warning, Bell, Refresh, Download, Setting, Search
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { chronicDiseaseConfigApi } from '@/api/chronic-disease/config'
import { chronicDiseasePatientApi } from '@/api/chronic-disease/patient'
import type { ChronicDiseaseConfigV2, PatientDiseaseRecordV2 } from '@/api/chronic-disease/types'

const router = useRouter()
const route = useRoute()

// 状态
const loading = ref(true)
const patientsLoading = ref(false)
const diseaseConfig = ref<ChronicDiseaseConfigV2 | null>(null)
const patients = ref<PatientDiseaseRecordV2[]>([])
const patientSearch = ref('')
const patientPage = ref(1)
const patientPageSize = ref(20)
const patientTotal = ref(0)

// 统计数据
const statistics = ref({
  totalPatients: 0,
  newPatientsThisMonth: 0,
  highRiskCount: 0,
  pendingFollowUp: 0
})

// 指标统计
const indicatorStats = ref<Record<string, any>>({})

// 图表引用
const riskChartRef = ref<HTMLElement>()
let riskChart: echarts.ECharts | null = null

// 当前疾病代码
const diseaseCode = computed(() => route.params.code as string)

// 过滤后的患者列表
const filteredPatients = computed(() => {
  if (!patientSearch.value) return patients.value
  const keyword = patientSearch.value.toLowerCase()
  return patients.value.filter(p =>
    p.patientName.toLowerCase().includes(keyword) ||
    p.empi.toLowerCase().includes(keyword)
  )
})

// 加载疾病配置
async function loadDiseaseConfig() {
  try {
    const response = await chronicDiseaseConfigApi.getByCode(diseaseCode.value)
    diseaseConfig.value = response.data.data
  } catch (error) {
    console.error('加载疾病配置失败:', error)
    ElMessage.error('加载疾病配置失败')
  }
}

// 加载患者列表
async function loadPatients() {
  patientsLoading.value = true
  try {
    const response = await chronicDiseasePatientApi.list({
      diseaseId: diseaseCode.value,
      page: patientPage.value,
      pageSize: patientPageSize.value
    })
    patients.value = response.data.data?.content || []
    patientTotal.value = response.data.data?.totalElements || 0
  } catch (error) {
    console.error('加载患者列表失败:', error)
  } finally {
    patientsLoading.value = false
  }
}

// 加载统计数据
async function loadStatistics() {
  try {
    const response = await chronicDiseasePatientApi.getStatistics(diseaseCode.value)
    const data = response.data.data
    statistics.value = {
      totalPatients: data.totalPatients || 0,
      newPatientsThisMonth: data.newPatients || 0,
      highRiskCount: data.byRiskLevel?.HIGH || 0,
      pendingFollowUp: data.pendingFollowUp || 0
    }

    indicatorStats.value = data.indicatorStats || {}

    // 更新图表
    await nextTick()
    updateRiskChart(data.byRiskLevel)
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

// 更新风险分布图表
function updateRiskChart(riskDistribution: Record<string, number> = {}) {
  if (!riskChartRef.value) return

  if (!riskChart) {
    riskChart = echarts.init(riskChartRef.value)
  }

  const data = [
    { value: riskDistribution.HIGH || 0, name: '高风险', itemStyle: { color: '#f56c6c' } },
    { value: riskDistribution.MEDIUM || 0, name: '中风险', itemStyle: { color: '#e6a23c' } },
    { value: riskDistribution.LOW || 0, name: '低风险', itemStyle: { color: '#67c23a' } }
  ]

  riskChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    series: [{
      type: 'pie',
      radius: ['50%', '70%'],
      avoidLabelOverlap: false,
      label: { show: true, formatter: '{b}: {c}' },
      data
    }]
  })
}

// 刷新数据
async function handleRefresh() {
  loading.value = true
  try {
    await Promise.all([
      loadDiseaseConfig(),
      loadPatients(),
      loadStatistics()
    ])
    ElMessage.success('刷新成功')
  } finally {
    loading.value = false
  }
}

// 导出数据
function handleExport() {
  ElMessage.info('导出功能开发中')
}

// 查看患者详情
function handleViewPatient(patient: PatientDiseaseRecordV2) {
  router.push(`/chronic-disease/${diseaseCode.value}/patient/${patient.empi}`)
}

// 前往配置
function goToConfig() {
  if (diseaseConfig.value) {
    router.push(`/config/chronic-disease?id=${diseaseConfig.value.id}`)
  }
}

// 返回
function goBack() {
  router.push('/chronic-disease/list')
}

// 计算年龄
function calculateAge(birthDate: string): number {
  if (!birthDate) return 0
  const birth = new Date(birthDate)
  const today = new Date()
  let age = today.getFullYear() - birth.getFullYear()
  const monthDiff = today.getMonth() - birth.getMonth()
  if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birth.getDate())) {
    age--
  }
  return age
}

// 获取风险标签类型
function getRiskTagType(riskLevel: string): string {
  const map: Record<string, string> = {
    HIGH: 'danger',
    MEDIUM: 'warning',
    LOW: 'success'
  }
  return map[riskLevel] || 'info'
}

// 获取风险文本
function getRiskText(riskLevel: string): string {
  const map: Record<string, string> = {
    HIGH: '高',
    MEDIUM: '中',
    LOW: '低'
  }
  return map[riskLevel] || riskLevel
}

// 获取指标标签类型
function getIndicatorTagType(status: string): string {
  const map: Record<string, string> = {
    normal: 'success',
    warning: 'warning',
    critical: 'danger'
  }
  return map[status] || 'info'
}

// 监听路由变化
watch(diseaseCode, () => {
  if (diseaseCode.value) {
    handleRefresh()
  }
})

// 初始化
onMounted(() => {
  handleRefresh()
})
</script>

<style scoped lang="scss">
.disease-detail-page {
  padding: 20px;

  .header-content {
    .disease-title {
      display: flex;
      align-items: center;
      gap: 16px;

      .disease-icon {
        width: 48px;
        height: 48px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: white;
      }

      h2 {
        margin: 0;
        font-size: 20px;
      }

      p {
        margin: 4px 0 0 0;
        font-size: 14px;
        color: var(--el-text-color-secondary);
        font-family: monospace;
      }
    }
  }
}

.stats-row {
  margin: 24px 0;

  .stat-card {
    :deep(.el-statistic__head) {
      font-size: 14px;
    }
  }
}

.patient-info {
  display: flex;
  align-items: center;
  gap: 12px;

  .patient-detail {
    .name {
      font-weight: 500;
    }

    .meta {
      font-size: 12px;
      color: var(--el-text-color-secondary);
    }
  }
}

.indicator-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;

  .indicator-chip {
    max-width: 100px;
    overflow: hidden;
    text-overflow: ellipsis;
  }
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.chart-card {
  :deep(.el-card__header) {
    padding: 12px 16px;
    font-weight: 600;
  }
}

.indicator-stat {
  padding: 12px 0;
  border-bottom: 1px solid var(--el-border-color-lighter);

  &:last-child {
    border-bottom: none;
  }

  .indicator-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 8px;

    .indicator-name {
      font-weight: 500;
    }
  }

  .indicator-value {
    .value {
      font-size: 24px;
      font-weight: 600;
    }

    .unit {
      font-size: 14px;
      color: var(--el-text-color-secondary);
      margin-left: 4px;
    }
  }

  .indicator-footer {
    font-size: 12px;
    color: var(--el-text-color-secondary);
    margin-top: 8px;
  }
}
</style>

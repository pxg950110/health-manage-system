<template>
  <div class="patient-detail-page">
    <!-- 加载中 -->
    <el-skeleton v-if="loading" :rows="15" animated />

    <template v-else-if="patientRecord">
      <!-- 顶部导航 -->
      <el-page-header @back="goBack">
        <template #content>
          <div class="header-content">
            <el-avatar :size="48">{{ patientRecord.patientName?.charAt(0) }}</el-avatar>
            <div class="patient-info">
              <h2>{{ patientRecord.patientName }}</h2>
              <p>
                {{ patientRecord.gender === 'male' ? '男' : patientRecord.gender === 'female' ? '女' : '未知' }}
                · {{ calculateAge(patientRecord.birthDate) }}岁
                · EMPI: {{ patientRecord.empi }}
              </p>
            </div>
            <el-tag :type="getRiskTagType(patientRecord.riskLevel)" size="large">
              {{ getRiskText(patientRecord.riskLevel) }}风险
            </el-tag>
          </div>
        </template>
        <template #extra>
          <el-button-group>
            <el-button :icon="Refresh" @click="handleRefresh">刷新</el-button>
            <el-button :icon="Bell" @click="handleCreateFollowUp">新建随访</el-button>
            <el-button type="primary" :icon="Download" @click="handleExportReport">
              导出报告
            </el-button>
          </el-button-group>
        </template>
      </el-page-header>

      <!-- 快速信息卡片 -->
      <el-row :gutter="20" class="quick-info-row">
        <el-col :span="6">
          <el-card shadow="hover" class="info-card">
            <div class="info-item">
              <el-icon class="info-icon"><Phone /></el-icon>
              <div class="info-content">
                <span class="label">联系电话</span>
                <span class="value">{{ patientRecord.phone || '未登记' }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="info-card">
            <div class="info-item">
              <el-icon class="info-icon"><Calendar /></el-icon>
              <div class="info-content">
                <span class="label">诊断日期</span>
                <span class="value">{{ patientRecord.diagnosisDate || '-' }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="info-card">
            <div class="info-item">
              <el-icon class="info-icon"><Clock /></el-icon>
              <div class="info-content">
                <span class="label">上次随访</span>
                <span class="value">{{ patientRecord.followUpStatus?.lastFollowUpDate || '暂无' }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="info-card">
            <div class="info-item">
              <el-icon class="info-icon" :class="{ 'text-danger': isFollowUpOverdue }"><Bell /></el-icon>
              <div class="info-content">
                <span class="label">下次随访</span>
                <span class="value" :class="{ 'text-danger': isFollowUpOverdue }">
                  {{ patientRecord.followUpStatus?.nextFollowUpDate || '未安排' }}
                  <el-tag v-if="isFollowUpOverdue" type="danger" size="small">逾期</el-tag>
                </span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 标签页 -->
      <el-tabs v-model="activeTab" class="content-tabs" type="border-card">
        <!-- 指标概览 -->
        <el-tab-pane label="指标概览" name="indicators">
          <template #label>
            <span>
              <el-icon><DataAnalysis /></el-icon>
              指标概览
            </span>
          </template>
          <IndicatorsTab
            :empi="patientRecord.empi"
            :disease-code="diseaseCode"
          />
        </el-tab-pane>

        <!-- 病史记录 -->
        <el-tab-pane label="病史记录" name="history">
          <template #label>
            <span>
              <el-icon><Document /></el-icon>
              病史记录
            </span>
          </template>
          <HistoryTab
            :empi="patientRecord.empi"
            :disease-code="diseaseCode"
          />
        </el-tab-pane>

        <!-- 趋势分析 -->
        <el-tab-pane label="趋势分析" name="trends">
          <template #label>
            <span>
              <el-icon><TrendCharts /></el-icon>
              趋势分析
            </span>
          </template>
          <TrendsTab
            :empi="patientRecord.empi"
            :disease-code="diseaseCode"
          />
        </el-tab-pane>

        <!-- 随访记录 -->
        <el-tab-pane label="随访记录" name="followups">
          <template #label>
            <span>
              <el-icon><ChatLineRound /></el-icon>
              随访记录
              <el-badge v-if="followUpRecords.length" :value="followUpRecords.length" type="primary" />
            </span>
          </template>
          <el-card shadow="never">
            <template #header>
              <div class="card-header">
                <span>随访历史</span>
                <el-button type="primary" size="small" @click="handleCreateFollowUp">
                  <el-icon><Plus /></el-icon>
                  新建随访
                </el-button>
              </div>
            </template>

            <el-table :data="followUpRecords" v-loading="followUpsLoading" stripe>
              <el-table-column prop="followUpDate" label="随访日期" width="120" />
              <el-table-column prop="followUpType" label="随访方式" width="100">
                <template #default="{ row }">
                  <el-tag size="small">{{ getFollowUpTypeText(row.followUpType) }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="80">
                <template #default="{ row }">
                  <el-tag :type="row.status === 'completed' ? 'success' : 'warning'" size="small">
                    {{ row.status === 'completed' ? '已完成' : '待完成' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="summary" label="随访摘要" show-overflow-tooltip />
              <el-table-column prop="followUpBy" label="随访人" width="100" />
              <el-table-column prop="nextFollowUpDate" label="下次随访" width="120" />
              <el-table-column label="操作" width="120" fixed="right">
                <template #default="{ row }">
                  <el-button link type="primary" @click="viewFollowUpDetail(row)">
                    详情
                  </el-button>
                  <el-button link type="primary" @click="editFollowUp(row)">
                    编辑
                  </el-button>
                </template>
              </el-table-column>
            </el-table>

            <div class="pagination-wrapper">
              <el-pagination
                v-model:current-page="followUpPage"
                v-model:page-size="followUpPageSize"
                :total="followUpTotal"
                :page-sizes="[10, 20, 50]"
                layout="total, sizes, prev, pager, next"
                @size-change="loadFollowUpRecords"
                @current-change="loadFollowUpRecords"
              />
            </div>
          </el-card>
        </el-tab-pane>

        <!-- 患者档案 -->
        <el-tab-pane label="患者档案" name="profile">
          <template #label>
            <span>
              <el-icon><User /></el-icon>
              患者档案
            </span>
          </template>
          <el-card shadow="never">
            <el-descriptions title="基本信息" :column="2" border>
              <el-descriptions-item label="姓名">{{ patientRecord.patientName }}</el-descriptions-item>
              <el-descriptions-item label="性别">
                {{ patientRecord.gender === 'male' ? '男' : patientRecord.gender === 'female' ? '女' : '未知' }}
              </el-descriptions-item>
              <el-descriptions-item label="出生日期">{{ patientRecord.birthDate || '-' }}</el-descriptions-item>
              <el-descriptions-item label="年龄">{{ calculateAge(patientRecord.birthDate) }}岁</el-descriptions-item>
              <el-descriptions-item label="EMPI">{{ patientRecord.empi }}</el-descriptions-item>
              <el-descriptions-item label="身份证">{{ patientRecord.idCard || '-' }}</el-descriptions-item>
              <el-descriptions-item label="联系电话">{{ patientRecord.phone || '-' }}</el-descriptions-item>
              <el-descriptions-item label="管理状态">
                <el-tag :type="patientRecord.status === 'ACTIVE' ? 'success' : 'info'">
                  {{ patientRecord.status === 'ACTIVE' ? '在管' : '失访' }}
                </el-tag>
              </el-descriptions-item>
            </el-descriptions>

            <el-descriptions title="专病信息" :column="2" border style="margin-top: 20px;">
              <el-descriptions-item label="诊断日期">{{ patientRecord.diagnosisDate }}</el-descriptions-item>
              <el-descriptions-item label="风险等级">
                <el-tag :type="getRiskTagType(patientRecord.riskLevel)">
                  {{ getRiskText(patientRecord.riskLevel) }}风险
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="风险评分">{{ patientRecord.riskScore || '-' }}</el-descriptions-item>
              <el-descriptions-item label="入组日期">{{ patientRecord.createdAt?.substring(0, 10) }}</el-descriptions-item>
            </el-descriptions>

            <el-descriptions title="最新诊断" :column="1" border style="margin-top: 20px;" v-if="patientRecord.latestDiagnosis">
              <el-descriptions-item label="诊断代码">
                {{ patientRecord.latestDiagnosis.diagnosisCode }}
              </el-descriptions-item>
              <el-descriptions-item label="诊断名称">
                {{ patientRecord.latestDiagnosis.diagnosisName }}
              </el-descriptions-item>
              <el-descriptions-item label="诊断日期">
                {{ patientRecord.latestDiagnosis.diagnosisDate }}
              </el-descriptions-item>
              <el-descriptions-item label="诊断科室">
                {{ patientRecord.latestDiagnosis.department || '-' }}
              </el-descriptions-item>
              <el-descriptions-item label="诊断医生">
                {{ patientRecord.latestDiagnosis.doctor || '-' }}
              </el-descriptions-item>
            </el-descriptions>
          </el-card>
        </el-tab-pane>
      </el-tabs>
    </template>

    <!-- 错误状态 -->
    <el-empty v-else-if="!loading" description="患者记录不存在">
      <el-button type="primary" @click="goBack">返回列表</el-button>
    </el-empty>

    <!-- 随访对话框 -->
    <el-dialog
      v-model="followUpDialogVisible"
      :title="followUpDialogTitle"
      width="800px"
      destroy-on-close
    >
      <FollowUpForm
        v-if="followUpDialogVisible"
        :empi="patientRecord?.empi"
        :disease-code="diseaseCode"
        :follow-up-id="currentFollowUpId"
        @success="handleFollowUpSuccess"
        @cancel="followUpDialogVisible = false"
      />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Refresh, Bell, Download, Phone, Calendar, Clock,
  DataAnalysis, Document, TrendCharts, ChatLineRound, User, Plus
} from '@element-plus/icons-vue'
import { chronicDiseasePatientApi } from '@/api/chronic-disease/patient'
import type { PatientDiseaseRecordV2 } from '@/api/chronic-disease/types'

// 子组件
import IndicatorsTab from './IndicatorsTab.vue'
import HistoryTab from './HistoryTab.vue'
import TrendsTab from './TrendsTab.vue'
import FollowUpForm from './FollowUpForm.vue'

const router = useRouter()
const route = useRoute()

// 状态
const loading = ref(true)
const patientRecord = ref<PatientDiseaseRecordV2 | null>(null)
const activeTab = ref('indicators')

// 随访相关
const followUpsLoading = ref(false)
const followUpRecords = ref<any[]>([])
const followUpPage = ref(1)
const followUpPageSize = ref(10)
const followUpTotal = ref(0)
const followUpDialogVisible = ref(false)
const followUpDialogTitle = ref('新建随访')
const currentFollowUpId = ref<string | null>(null)

// 路由参数
const diseaseCode = computed(() => route.params.code as string)
const empi = computed(() => route.params.empi as string)

// 是否随访逾期
const isFollowUpOverdue = computed(() => {
  if (!patientRecord.value?.followUpStatus?.nextFollowUpDate) return false
  return new Date(patientRecord.value.followUpStatus.nextFollowUpDate) < new Date()
})

// 加载患者详情
async function loadPatientDetail() {
  try {
    const response = await chronicDiseasePatientApi.get(empi.value, diseaseCode.value)
    patientRecord.value = response.data.data
  } catch (error) {
    console.error('加载患者详情失败:', error)
    ElMessage.error('加载患者详情失败')
  }
}

// 加载随访记录
async function loadFollowUpRecords() {
  followUpsLoading.value = true
  try {
    const response = await chronicDiseasePatientApi.getFollowUps(empi.value, diseaseCode.value, {
      page: followUpPage.value,
      pageSize: followUpPageSize.value
    })
    followUpRecords.value = response.data.data?.content || []
    followUpTotal.value = response.data.data?.totalElements || 0
  } catch (error) {
    console.error('加载随访记录失败:', error)
  } finally {
    followUpsLoading.value = false
  }
}

// 刷新
async function handleRefresh() {
  loading.value = true
  try {
    await Promise.all([
      loadPatientDetail(),
      loadFollowUpRecords()
    ])
    ElMessage.success('刷新成功')
  } finally {
    loading.value = false
  }
}

// 新建随访
function handleCreateFollowUp() {
  currentFollowUpId.value = null
  followUpDialogTitle.value = '新建随访'
  followUpDialogVisible.value = true
}

// 查看随访详情
function viewFollowUpDetail(record: any) {
  currentFollowUpId.value = record.id
  followUpDialogTitle.value = '随访详情'
  followUpDialogVisible.value = true
}

// 编辑随访
function editFollowUp(record: any) {
  currentFollowUpId.value = record.id
  followUpDialogTitle.value = '编辑随访'
  followUpDialogVisible.value = true
}

// 随访成功回调
function handleFollowUpSuccess() {
  followUpDialogVisible.value = false
  loadFollowUpRecords()
  loadPatientDetail()
}

// 导出报告
function handleExportReport() {
  ElMessage.info('导出报告功能开发中')
}

// 返回
function goBack() {
  router.push(`/chronic-disease/${diseaseCode.value}`)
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
    high: 'danger',
    medium: 'warning',
    low: 'success'
  }
  return map[riskLevel] || 'info'
}

// 获取风险文本
function getRiskText(riskLevel: string): string {
  const map: Record<string, string> = {
    high: '高',
    medium: '中',
    low: '低'
  }
  return map[riskLevel] || riskLevel
}

// 获取随访方式文本
function getFollowUpTypeText(type: string): string {
  const map: Record<string, string> = {
    routine: '常规',
    phone: '电话',
    home_visit: '家访',
    outpatient: '门诊'
  }
  return map[type] || type
}

// 监听路由变化
watch(() => [route.params.code, route.params.empi], () => {
  if (route.params.code && route.params.empi) {
    handleRefresh()
  }
})

// 初始化
onMounted(() => {
  handleRefresh()
})
</script>

<style scoped lang="scss">
.patient-detail-page {
  padding: 20px;

  .header-content {
    display: flex;
    align-items: center;
    gap: 16px;

    .patient-info {
      flex: 1;

      h2 {
        margin: 0;
        font-size: 20px;
      }

      p {
        margin: 4px 0 0 0;
        font-size: 14px;
        color: var(--el-text-color-secondary);
      }
    }
  }
}

.quick-info-row {
  margin: 20px 0;

  .info-card {
    .info-item {
      display: flex;
      align-items: center;
      gap: 12px;

      .info-icon {
        font-size: 24px;
        color: var(--el-color-primary);

        &.text-danger {
          color: var(--el-color-danger);
        }
      }

      .info-content {
        .label {
          display: block;
          font-size: 12px;
          color: var(--el-text-color-secondary);
        }

        .value {
          font-size: 14px;
          font-weight: 500;

          &.text-danger {
            color: var(--el-color-danger);
          }
        }
      }
    }
  }
}

.content-tabs {
  :deep(.el-tabs__header) {
    margin-bottom: 0;
  }

  :deep(.el-tabs__item) {
    .el-icon {
      margin-right: 4px;
    }
  }
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>

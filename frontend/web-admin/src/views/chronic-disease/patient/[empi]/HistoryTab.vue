<template>
  <div class="history-tab">
    <!-- 筛选条件 -->
    <el-card shadow="never" class="filter-card">
      <el-form :inline="true" :model="filterForm">
        <el-form-item label="数据类型">
          <el-checkbox-group v-model="filterForm.types">
            <el-checkbox value="diagnosis">诊断</el-checkbox>
            <el-checkbox value="lab">检验</el-checkbox>
            <el-checkbox value="prescription">处方</el-checkbox>
            <el-checkbox value="exam">检查</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="filterForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadHistory" :loading="loading">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 时间线展示 -->
    <div class="history-timeline" v-loading="loading">
      <el-timeline v-if="mergedHistory.length">
        <el-timeline-item
          v-for="item in mergedHistory"
          :key="item.id"
          :timestamp="item.date"
          :type="getTimelineType(item.type)"
          placement="top"
        >
          <el-card shadow="hover" class="history-card">
            <div class="history-header">
              <el-tag :type="getTypeTagType(item.type)" size="small">
                {{ getTypeText(item.type) }}
              </el-tag>
              <span class="history-title">{{ item.title }}</span>
            </div>

            <!-- 诊断详情 -->
            <template v-if="item.type === 'diagnosis'">
              <div class="diagnosis-detail">
                <el-descriptions :column="2" size="small">
                  <el-descriptions-item label="诊断代码">
                    {{ item.data.diagnosisCode }}
                  </el-descriptions-item>
                  <el-descriptions-item label="诊断类型">
                    {{ item.data.diagnosisType === 'main' ? '主诊断' : '次诊断' }}
                  </el-descriptions-item>
                  <el-descriptions-item label="科室">
                    {{ item.data.department || '-' }}
                  </el-descriptions-item>
                  <el-descriptions-item label="医生">
                    {{ item.data.doctor || '-' }}
                  </el-descriptions-item>
                </el-descriptions>
              </div>
            </template>

            <!-- 检验详情 -->
            <template v-else-if="item.type === 'lab'">
              <div class="lab-detail">
                <div class="report-info">
                  <span>{{ item.data.examType }}</span>
                  <span class="report-no">{{ item.data.reportNo }}</span>
                </div>
                <el-table
                  :data="item.data.results"
                  size="small"
                  max-height="200"
                >
                  <el-table-column prop="itemName" label="项目" min-width="150" />
                  <el-table-column label="结果" width="120">
                    <template #default="{ row }">
                      <span :class="['result-value', getAbnormalClass(row.abnormalFlag)]">
                        {{ row.resultValue }}
                        <el-icon v-if="row.abnormalFlag === 'H'"><CaretTop /></el-icon>
                        <el-icon v-else-if="row.abnormalFlag === 'L'"><CaretBottom /></el-icon>
                      </span>
                    </template>
                  </el-table-column>
                  <el-table-column prop="resultUnit" label="单位" width="60" />
                  <el-table-column prop="referenceRange" label="参考范围" width="120" />
                  <el-table-column label="状态" width="60" align="center">
                    <template #default="{ row }">
                      <el-tag
                        v-if="row.abnormalFlag !== 'N'"
                        :type="row.abnormalFlag === 'HH' || row.abnormalFlag === 'LL' ? 'danger' : 'warning'"
                        size="small"
                      >
                        {{ getAbnormalText(row.abnormalFlag) }}
                      </el-tag>
                      <span v-else class="normal-text">正常</span>
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </template>

            <!-- 处方详情 -->
            <template v-else-if="item.type === 'prescription'">
              <div class="prescription-detail">
                <div class="prescription-info">
                  <span>{{ item.data.department || '-' }}</span>
                  <span>{{ item.data.doctor || '-' }}</span>
                </div>
                <el-table :data="item.data.items" size="small">
                  <el-table-column prop="drugName" label="药品名称" min-width="150" />
                  <el-table-column prop="specification" label="规格" width="80" />
                  <el-table-column label="用法" width="150">
                    <template #default="{ row }">
                      {{ row.dosage }} {{ row.frequency }}
                    </template>
                  </el-table-column>
                  <el-table-column prop="days" label="天数" width="60" />
                </el-table>
              </div>
            </template>

            <!-- 检查详情 -->
            <template v-else-if="item.type === 'exam'">
              <div class="exam-detail">
                <el-descriptions :column="2" size="small">
                  <el-descriptions-item label="检查类型">
                    {{ item.data.examType }}
                  </el-descriptions-item>
                  <el-descriptions-item label="检查部位">
                    {{ item.data.examPart || '-' }}
                  </el-descriptions-item>
                  <el-descriptions-item label="报告医生">
                    {{ item.data.reportDoctor || '-' }}
                  </el-descriptions-item>
                  <el-descriptions-item label="报告编号">
                    {{ item.data.reportNo }}
                  </el-descriptions-item>
                </el-descriptions>
                <div class="exam-conclusion" v-if="item.data.conclusion">
                  <div class="label">检查结论:</div>
                  <div class="content">{{ item.data.conclusion }}</div>
                </div>
                <div class="exam-images" v-if="item.data.imageUrls?.length">
                  <div class="label">检查影像:</div>
                  <el-image
                    v-for="(url, index) in item.data.imageUrls.slice(0, 3)"
                    :key="index"
                    :src="url"
                    :preview-src-list="item.data.imageUrls"
                    fit="cover"
                    class="exam-image"
                  />
                </div>
              </div>
            </template>
          </el-card>
        </el-timeline-item>
      </el-timeline>

      <el-empty v-else description="暂无历史记录" />

      <!-- 加载更多 -->
      <div class="load-more" v-if="hasMore && !loading">
        <el-button @click="loadMore" :loading="loadingMore">
          加载更多
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, CaretTop, CaretBottom } from '@element-plus/icons-vue'
import { chronicDiseasePatientApi } from '@/api/chronic-disease/patient'

const props = defineProps<{
  empi: string
  diseaseCode: string
}>()

// 状态
const loading = ref(false)
const loadingMore = ref(false)
const hasMore = ref(true)
const pageSize = ref(20)
const currentLimit = ref(20)

// 筛选条件
const filterForm = reactive({
  types: ['diagnosis', 'lab'] as string[],
  dateRange: [] as string[]
})

// 历史数据
const historyData = ref<any>({
  diagnoses: [],
  labReports: [],
  prescriptions: [],
  examReports: []
})

// 合并后的时间线数据
interface HistoryItem {
  id: string
  date: string
  type: string
  title: string
  data: any
}

const mergedHistory = computed<HistoryItem[]>(() => {
  const items: HistoryItem[] = []

  // 诊断
  if (filterForm.types.includes('diagnosis')) {
    historyData.value.diagnoses?.forEach((d: any) => {
      items.push({
        id: `diag-${d.diagnosisDate}-${d.diagnosisCode}`,
        date: d.diagnosisDate,
        type: 'diagnosis',
        title: d.diagnosisName,
        data: d
      })
    })
  }

  // 检验
  if (filterForm.types.includes('lab')) {
    historyData.value.labReports?.forEach((r: any) => {
      items.push({
        id: `lab-${r.reportId}`,
        date: r.reportDate,
        type: 'lab',
        title: r.examType,
        data: r
      })
    })
  }

  // 处方
  if (filterForm.types.includes('prescription')) {
    historyData.value.prescriptions?.forEach((p: any) => {
      items.push({
        id: `rx-${p.prescriptionId}`,
        date: p.prescriptionDate,
        type: 'prescription',
        title: `处方 (${p.items?.length || 0}种药品)`,
        data: p
      })
    })
  }

  // 检查
  if (filterForm.types.includes('exam')) {
    historyData.value.examReports?.forEach((e: any) => {
      items.push({
        id: `exam-${e.reportId}`,
        date: e.examDate,
        type: 'exam',
        title: `${e.examType}${e.examPart ? ' - ' + e.examPart : ''}`,
        data: e
      })
    })
  }

  // 按日期降序排序
  return items.sort((a, b) => new Date(b.date).getTime() - new Date(a.date).getTime())
})

// 加载历史数据
async function loadHistory() {
  loading.value = true
  try {
    const [startDate, endDate] = filterForm.dateRange || []
    const response = await chronicDiseasePatientApi.getHistory(
      props.empi,
      props.diseaseCode,
      filterForm.types,
      currentLimit.value
    )
    historyData.value = response.data.data || {
      diagnoses: [],
      labReports: [],
      prescriptions: [],
      examReports: []
    }
    hasMore.value = mergedHistory.value.length >= currentLimit.value
  } catch (error) {
    console.error('加载历史失败:', error)
    ElMessage.error('加载历史记录失败')
  } finally {
    loading.value = false
  }
}

// 加载更多
async function loadMore() {
  loadingMore.value = true
  currentLimit.value += pageSize.value
  await loadHistory()
  loadingMore.value = false
}

// 获取时间线类型
function getTimelineType(type: string): string {
  const map: Record<string, string> = {
    diagnosis: 'primary',
    lab: 'success',
    prescription: 'warning',
    exam: 'info'
  }
  return map[type] || 'info'
}

// 获取类型标签样式
function getTypeTagType(type: string): string {
  const map: Record<string, string> = {
    diagnosis: '',
    lab: 'success',
    prescription: 'warning',
    exam: 'info'
  }
  return map[type] || ''
}

// 获取类型文本
function getTypeText(type: string): string {
  const map: Record<string, string> = {
    diagnosis: '诊断',
    lab: '检验',
    prescription: '处方',
    exam: '检查'
  }
  return map[type] || type
}

// 获取异常样式
function getAbnormalClass(flag: string): string {
  if (flag === 'HH' || flag === 'LL') return 'critical'
  if (flag === 'H' || flag === 'L') return 'warning'
  return 'normal'
}

// 获取异常文本
function getAbnormalText(flag: string): string {
  const map: Record<string, string> = {
    H: '偏高',
    L: '偏低',
    HH: '极高',
    LL: '极低'
  }
  return map[flag] || flag
}

// 监听props变化
watch(() => [props.empi, props.diseaseCode], () => {
  loadHistory()
})

// 初始化
onMounted(() => {
  loadHistory()
})
</script>

<style scoped lang="scss">
.history-tab {
  .filter-card {
    margin-bottom: 20px;
  }

  .history-timeline {
    .history-card {
      .history-header {
        display: flex;
        align-items: center;
        gap: 12px;
        margin-bottom: 12px;

        .history-title {
          font-weight: 500;
          font-size: 15px;
        }
      }

      .diagnosis-detail,
      .lab-detail,
      .prescription-detail,
      .exam-detail {
        margin-top: 12px;
      }

      .lab-detail {
        .report-info {
          margin-bottom: 12px;
          color: var(--el-text-color-secondary);
          font-size: 13px;

          .report-no {
            margin-left: 12px;
            font-family: monospace;
          }
        }

        .result-value {
          display: inline-flex;
          align-items: center;
          gap: 2px;

          &.warning { color: #e6a23c; }
          &.critical { color: #f56c6c; }
        }

        .normal-text {
          color: var(--el-text-color-secondary);
          font-size: 12px;
        }
      }

      .prescription-detail {
        .prescription-info {
          margin-bottom: 12px;
          color: var(--el-text-color-secondary);
          font-size: 13px;

          span:not(:last-child)::after {
            content: ' · ';
          }
        }
      }

      .exam-detail {
        .exam-conclusion,
        .exam-images {
          margin-top: 12px;

          .label {
            font-size: 13px;
            color: var(--el-text-color-secondary);
            margin-bottom: 8px;
          }

          .content {
            font-size: 14px;
            line-height: 1.6;
          }
        }

        .exam-images {
          display: flex;
          gap: 8px;
          flex-wrap: wrap;

          .exam-image {
            width: 100px;
            height: 100px;
            border-radius: 4px;
          }
        }
      }
    }
  }

  .load-more {
    display: flex;
    justify-content: center;
    margin-top: 20px;
  }
}
</style>

<template>
  <div class="health-exam-detail" v-loading="loading">
    <el-page-header @back="goBack" title="返回">
      <template #content>
        <span class="page-title">体检详情 - {{ detail?.examNo }}</span>
      </template>
    </el-page-header>

    <div class="detail-content" v-if="detail">
      <!-- 基本信息 -->
      <el-card class="info-card">
        <template #header>
          <div class="card-header">
            <span>基本信息</span>
            <div>
              <el-button size="small" @click="handleExport">导出报告</el-button>
              <el-button size="small" @click="handlePrint">打印</el-button>
            </div>
          </div>
        </template>
        <el-descriptions :column="3" border>
          <el-descriptions-item label="体检编号">{{ detail.examNo }}</el-descriptions-item>
          <el-descriptions-item label="体检类型">{{ detail.examType }}</el-descriptions-item>
          <el-descriptions-item label="体检日期">{{ detail.examDate }}</el-descriptions-item>
          <el-descriptions-item label="体检机构">{{ detail.examOrg }}</el-descriptions-item>
          <el-descriptions-item label="检查医生">{{ detail.examiner }}</el-descriptions-item>
          <el-descriptions-item label="综合评分">
            <span :class="getScoreClass(detail.totalScore)">{{ detail.totalScore }}分</span>
          </el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- 健康评估 -->
      <el-card class="assessment-card" v-if="detail.healthAssessment">
        <template #header>健康评估</template>
        <div class="assessment-content">
          <p class="assessment-text">{{ detail.healthAssessment }}</p>
          <div class="suggestions" v-if="detail.suggestions">
            <h4>建议：</h4>
            <p>{{ detail.suggestions }}</p>
          </div>
        </div>
      </el-card>

      <!-- 检验结果和检查结果 -->
      <el-card class="result-card">
        <template #header>
          <el-tabs v-model="activeTab">
            <el-tab-pane label="检验结果" name="lab">
              <template #label>
                <span>
                  检验结果
                  <el-badge :value="detail.labResults?.length || 0" type="primary" />
                </span>
              </template>
            </el-tab-pane>
            <el-tab-pane label="检查结果" name="exam">
              <template #label>
                <span>
                  检查结果
                  <el-badge :value="detail.examResults?.length || 0" type="primary" />
                </span>
              </template>
            </el-tab-pane>
          </el-tabs>
        </template>

        <!-- 检验结果表格 -->
        <el-table
          v-if="activeTab === 'lab'"
          :data="detail.labResults"
          stripe
          style="width: 100%"
        >
          <el-table-column prop="labCategory" label="分类" width="100" />
          <el-table-column prop="labItemName" label="项目名称" min-width="150" />
          <el-table-column prop="resultValue" label="结果" width="100">
            <template #default="{ row }">
              <span :class="{ 'abnormal-value': row.isAbnormal }">
                {{ row.resultValue }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="resultUnit" label="单位" width="80" />
          <el-table-column prop="referenceRange" label="参考范围" width="120" />
          <el-table-column prop="abnormalFlag" label="状态" width="80">
            <template #default="{ row }">
              <el-tag v-if="row.isAbnormal" :type="getAbnormalType(row.abnormalFlag)" size="small">
                {{ getAbnormalText(row.abnormalFlag) }}
              </el-tag>
              <el-tag v-else type="success" size="small">正常</el-tag>
            </template>
          </el-table-column>
        </el-table>

        <!-- 检查结果表格 -->
        <el-table
          v-if="activeTab === 'exam'"
          :data="detail.examResults"
          stripe
          style="width: 100%"
        >
          <el-table-column prop="examCategory" label="分类" width="100" />
          <el-table-column prop="examItemName" label="检查项目" min-width="150" />
          <el-table-column prop="resultValue" label="检查结果" min-width="200">
            <template #default="{ row }">
              <span :class="{ 'abnormal-value': row.isAbnormal }">
                {{ row.resultValue }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="examinerComment" label="检查意见" min-width="150" />
          <el-table-column prop="isAbnormal" label="状态" width="80">
            <template #default="{ row }">
              <el-tag v-if="row.isAbnormal" type="warning" size="small">异常</el-tag>
              <el-tag v-else type="success" size="small">正常</el-tag>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getHealthExamDetail } from '@/api/health-exam'
import type { HealthExamDetailDTO } from '@/api/health-exam'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const detail = ref<HealthExamDetailDTO | null>(null)
const activeTab = ref('lab')

onMounted(() => {
  loadDetail()
})

const loadDetail = async () => {
  const examId = route.params.id as string
  if (!examId) return

  loading.value = true
  try {
    const res = await getHealthExamDetail(Number(examId))
    detail.value = res.data
  } catch (error) {
    console.error('获取体检详情失败:', error)
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  router.back()
}

const handleExport = () => {
  // TODO: 导出报告
}

const handlePrint = () => {
  window.print()
}

const getScoreClass = (score: number) => {
  if (score >= 90) return 'score-excellent'
  if (score >= 80) return 'score-good'
  if (score >= 70) return 'score-normal'
  return 'score-warning'
}

const getAbnormalType = (flag: string) => {
  if (flag === 'H') return 'danger'
  if (flag === 'L') return 'warning'
  return 'info'
}

const getAbnormalText = (flag: string) => {
  if (flag === 'H') return '偏高'
  if (flag === 'L') return '偏低'
  return '异常'
}
</script>

<style scoped lang="scss">
.health-exam-detail {
  padding: 20px;

  .page-title {
    font-size: 18px;
    font-weight: 600;
  }

  .detail-content {
    margin-top: 20px;
  }

  .info-card,
  .assessment-card,
  .result-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }

  .assessment-content {
    .assessment-text {
      font-size: 16px;
      line-height: 1.8;
      margin-bottom: 15px;
    }

    .suggestions {
      background: var(--color-bg-page);
      padding: 15px;
      border-radius: 4px;

      h4 {
        margin: 0 0 10px 0;
        color: #409eff;
      }

      p {
        margin: 0;
        line-height: 1.6;
      }
    }
  }

  .score-excellent {
    color: #67c23a;
    font-weight: bold;
    font-size: 18px;
  }

  .score-good {
    color: #409eff;
    font-weight: bold;
    font-size: 18px;
  }

  .score-normal {
    color: #e6a23c;
    font-size: 18px;
  }

  .score-warning {
    color: #f56c6c;
    font-weight: bold;
    font-size: 18px;
  }

  .abnormal-value {
    color: #f56c6c;
    font-weight: bold;
  }
}

@media print {
  .el-page-header,
  .el-button {
    display: none !important;
  }
}
</style>

<template>
  <div class="chronic-disease-list-page">
    <!-- 页面标题 -->
    <el-page-header @back="goBack">
      <template #content>
        <div class="header-content">
          <h2>专病管理</h2>
          <p>基于CDR的专病患者管理与数据分析</p>
        </div>
      </template>
      <template #extra>
        <el-button :icon="Setting" @click="goToConfig">
          配置管理
        </el-button>
        <el-button :icon="Refresh" @click="handleRefresh" :loading="loading">
          刷新
        </el-button>
      </template>
    </el-page-header>

    <!-- 统计概览 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
              <el-icon :size="28"><FirstAidKit /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.totalDiseases }}</div>
              <div class="stat-label">专病类型</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
              <el-icon :size="28"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ formatNumber(statistics.totalPatients) }}</div>
              <div class="stat-label">管理患者</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
              <el-icon :size="28"><TrendCharts /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.highRiskCount }}</div>
              <div class="stat-label">高风险患者</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);">
              <el-icon :size="28"><Bell /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.pendingFollowUp }}</div>
              <div class="stat-label">待随访</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索和筛选 -->
    <div class="filter-section">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索专病名称、代码"
        :prefix-icon="Search"
        clearable
        style="width: 300px"
        @input="handleSearch"
      />
      <el-select
        v-model="filterStatus"
        placeholder="状态筛选"
        clearable
        style="width: 150px"
        @change="handleSearch"
      >
        <el-option label="全部" value="" />
        <el-option label="已发布" value="PUBLISHED" />
        <el-option label="草稿" value="DRAFT" />
      </el-select>
      <el-select
        v-model="sortBy"
        placeholder="排序方式"
        style="width: 150px"
        @change="handleSearch"
      >
        <el-option label="患者数量" value="patientCount" />
        <el-option label="名称" value="name" />
        <el-option label="更新时间" value="updatedAt" />
      </el-select>
    </div>

    <!-- 专病卡片列表 -->
    <div class="disease-grid" v-loading="loading">
      <el-row :gutter="20">
        <el-col
          :xs="24"
          :sm="12"
          :md="8"
          :lg="6"
          v-for="disease in filteredDiseases"
          :key="disease.id"
        >
          <el-card
            class="disease-card"
            shadow="hover"
            @click="handleViewDisease(disease)"
          >
            <!-- 卡片头部 -->
            <div class="card-header" :style="{ background: disease.color }">
              <div class="disease-icon">
                <el-icon :size="32"><component :is="disease.icon" /></el-icon>
              </div>
              <el-tag
                v-if="disease.status === 'DRAFT'"
                type="warning"
                size="small"
                class="status-tag"
              >
                草稿
              </el-tag>
            </div>

            <!-- 卡片内容 -->
            <div class="card-content">
              <h3 class="disease-name">{{ disease.name }}</h3>
              <p class="disease-code">{{ disease.code }}</p>
              <p class="disease-desc">{{ disease.description }}</p>

              <!-- 患者统计 -->
              <div class="patient-stats">
                <div class="stat-item">
                  <span class="stat-num">{{ formatNumber(disease.patientCount || 0) }}</span>
                  <span class="stat-text">患者</span>
                </div>
                <div class="stat-divider"></div>
                <div class="stat-item risk-stats">
                  <span class="risk-dot high"></span>
                  <span class="risk-num">{{ disease.riskDistribution?.high || 0 }}</span>
                  <span class="risk-dot medium"></span>
                  <span class="risk-num">{{ disease.riskDistribution?.medium || 0 }}</span>
                  <span class="risk-dot low"></span>
                  <span class="risk-num">{{ disease.riskDistribution?.low || 0 }}</span>
                </div>
              </div>

              <!-- 关键指标 -->
              <div class="key-indicators" v-if="disease.keyIndicators?.length">
                <el-tag
                  v-for="indicator in disease.keyIndicators.slice(0, 3)"
                  :key="indicator"
                  size="small"
                  type="info"
                  class="indicator-tag"
                >
                  {{ indicator }}
                </el-tag>
              </div>
            </div>

            <!-- 卡片操作 -->
            <div class="card-actions">
              <el-button
                text
                type="primary"
                @click.stop="handleViewDisease(disease)"
              >
                <el-icon><View /></el-icon>
                查看详情
              </el-button>
              <el-button
                text
                type="primary"
                @click.stop="handleViewPatients(disease)"
              >
                <el-icon><User /></el-icon>
                患者列表
              </el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 空状态 -->
      <el-empty
        v-if="!loading && filteredDiseases.length === 0"
        description="暂无专病配置"
      >
        <el-button type="primary" @click="goToConfig">前往配置</el-button>
      </el-empty>
    </div>

    <!-- 切换视图按钮 -->
    <div class="view-toggle">
      <el-radio-group v-model="viewMode" size="small">
        <el-radio-button value="card">
          <el-icon><Grid /></el-icon>
          卡片
        </el-radio-button>
        <el-radio-button value="table">
          <el-icon><List /></el-icon>
          列表
        </el-radio-button>
      </el-radio-group>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Setting, Refresh, Search, View, User, FirstAidKit,
  TrendCharts, Bell, Grid, List
} from '@element-plus/icons-vue'
import { chronicDiseaseConfigApi } from '@/api/chronic-disease/config'
import type { DiseaseListItemV2 } from '@/api/chronic-disease/types'

const router = useRouter()

// 状态
const loading = ref(false)
const diseases = ref<DiseaseListItemV2[]>([])
const searchKeyword = ref('')
const filterStatus = ref('')
const sortBy = ref('patientCount')
const viewMode = ref('card')

// 统计数据
const statistics = computed(() => {
  const totalPatients = diseases.value.reduce((sum, d) => sum + (d.patientCount || 0), 0)
  const highRiskCount = diseases.value.reduce((sum, d) => sum + (d.riskDistribution?.high || 0), 0)
  const pendingFollowUp = 0 // TODO: 从API获取

  return {
    totalDiseases: diseases.value.filter(d => d.status === 'PUBLISHED').length,
    totalPatients,
    highRiskCount,
    pendingFollowUp
  }
})

// 过滤和排序后的列表
const filteredDiseases = computed(() => {
  let result = [...diseases.value]

  // 状态筛选
  if (filterStatus.value) {
    result = result.filter(d => d.status === filterStatus.value)
  }

  // 关键词搜索
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(d =>
      d.name.toLowerCase().includes(keyword) ||
      d.code.toLowerCase().includes(keyword) ||
      d.description?.toLowerCase().includes(keyword)
    )
  }

  // 排序
  result.sort((a, b) => {
    switch (sortBy.value) {
      case 'patientCount':
        return (b.patientCount || 0) - (a.patientCount || 0)
      case 'name':
        return a.name.localeCompare(b.name)
      case 'updatedAt':
        return new Date(b.updatedAt || 0).getTime() - new Date(a.updatedAt || 0).getTime()
      default:
        return 0
    }
  })

  return result
})

// 加载专病列表
async function loadDiseases() {
  loading.value = true
  try {
    const response = await chronicDiseaseConfigApi.getDiseaseList()
    // 拦截器已自动提取 result.data，response 直接是数组
    diseases.value = response.data || response || []
  } catch (error) {
    console.error('加载专病列表失败:', error)
    ElMessage.error('加载专病列表失败')
  } finally {
    loading.value = false
  }
}

// 刷新
async function handleRefresh() {
  await loadDiseases()
  ElMessage.success('刷新成功')
}

// 搜索
function handleSearch() {
  // 本地过滤，无需重新请求
}

// 查看专病详情
function handleViewDisease(disease: DiseaseListItemV2) {
  router.push(`/chronic-disease/${disease.code}`)
}

// 查看患者列表
function handleViewPatients(disease: DiseaseListItemV2) {
  router.push(`/chronic-disease/${disease.code}/patients`)
}

// 前往配置管理
function goToConfig() {
  router.push('/config/chronic-disease')
}

// 返回
function goBack() {
  router.push('/')
}

// 格式化数字
function formatNumber(num: number): string {
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + '万'
  }
  return num.toString()
}

// 初始化
onMounted(() => {
  loadDiseases()
})
</script>

<style scoped lang="scss">
.chronic-disease-list-page {
  padding: 20px;

  .header-content {
    h2 {
      margin: 0 0 8px 0;
      font-size: 24px;
      color: var(--el-text-color-primary);
    }

    p {
      margin: 0;
      font-size: 14px;
      color: var(--el-text-color-secondary);
    }
  }
}

.stats-row {
  margin: 24px 0;

  .stat-card {
    .stat-content {
      display: flex;
      align-items: center;
      gap: 16px;

      .stat-icon {
        width: 56px;
        height: 56px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: white;
      }

      .stat-info {
        flex: 1;

        .stat-value {
          font-size: 28px;
          font-weight: 600;
          color: var(--el-text-color-primary);
        }

        .stat-label {
          font-size: 14px;
          color: var(--el-text-color-secondary);
          margin-top: 4px;
        }
      }
    }
  }
}

.filter-section {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
}

.disease-grid {
  min-height: 400px;
}

.disease-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-4px);

    .card-header {
      opacity: 0.9;
    }
  }

  .card-header {
    position: relative;
    height: 80px;
    margin: -20px -20px 16px -20px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 4px 4px 0 0;

    .disease-icon {
      color: white;
    }

    .status-tag {
      position: absolute;
      top: 8px;
      right: 8px;
    }
  }

  .card-content {
    .disease-name {
      margin: 0 0 4px 0;
      font-size: 16px;
      font-weight: 600;
      color: var(--el-text-color-primary);
    }

    .disease-code {
      margin: 0 0 8px 0;
      font-size: 12px;
      color: var(--el-text-color-secondary);
      font-family: monospace;
    }

    .disease-desc {
      margin: 0 0 12px 0;
      font-size: 13px;
      color: var(--el-text-color-regular);
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      overflow: hidden;
    }

    .patient-stats {
      display: flex;
      align-items: center;
      padding: 12px 0;
      border-top: 1px solid var(--el-border-color-lighter);
      border-bottom: 1px solid var(--el-border-color-lighter);

      .stat-item {
        display: flex;
        flex-direction: column;
        align-items: center;
        flex: 1;

        .stat-num {
          font-size: 20px;
          font-weight: 600;
          color: var(--el-text-color-primary);
        }

        .stat-text {
          font-size: 12px;
          color: var(--el-text-color-secondary);
        }

        &.risk-stats {
          flex-direction: row;
          gap: 8px;

          .risk-dot {
            width: 8px;
            height: 8px;
            border-radius: 50%;

            &.high { background: #f56c6c; }
            &.medium { background: #e6a23c; }
            &.low { background: #67c23a; }
          }

          .risk-num {
            font-size: 14px;
            font-weight: 500;
          }
        }
      }

      .stat-divider {
        width: 1px;
        height: 30px;
        background: var(--el-border-color-lighter);
      }
    }

    .key-indicators {
      margin-top: 12px;
      display: flex;
      flex-wrap: wrap;
      gap: 6px;

      .indicator-tag {
        max-width: 100px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }
    }
  }

  .card-actions {
    display: flex;
    justify-content: space-between;
    margin-top: 12px;
    padding-top: 12px;
    border-top: 1px solid var(--el-border-color-lighter);
  }
}

.view-toggle {
  position: fixed;
  bottom: 40px;
  right: 40px;
  z-index: 100;
}
</style>

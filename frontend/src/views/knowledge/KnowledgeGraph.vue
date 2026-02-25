<template>
  <div class="knowledge-graph-page">
    <el-page-header @back="$router.go(-1)" title="知识图谱">
      <template #content>
        <el-breadcrumb separator="/">
          <el-breadcrumb-item to="/">首页</el-breadcrumb-item>
          <el-breadcrumb-item>健康管理</el-breadcrumb-item>
          <el-breadcrumb-item>知识图谱</el-breadcrumb-item>
        </el-breadcrumb>
      </template>
    </el-page-header>

    <div class="content">
      <!-- 统计卡片 -->
      <el-row :gutter="20" class="stats-row">
        <el-col :span="6">
          <el-card>
            <div class="stat-item">
              <div class="stat-label">疾病</div>
              <div class="stat-value">{{ statistics.diseaseCount || 0 }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card>
            <div class="stat-item">
              <div class="stat-label">症状</div>
              <div class="stat-value">{{ statistics.symptomCount || 0 }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card>
            <div class="stat-item">
              <div class="stat-label">检查项目</div>
              <div class="stat-value">{{ statistics.testCount || 0 }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card>
            <div class="stat-item">
              <div class="stat-label">治疗方案</div>
              <div class="stat-value">{{ statistics.treatmentCount || 0 }}</div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 疾病查询 -->
      <el-card class="search-card" shadow="never">
        <template #header>
          <span>疾病查询</span>
        </template>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-input
              v-model="searchKeyword"
              placeholder="输入疾病名称搜索"
              @keyup.enter="searchDiseases"
              clearable
            >
              <template #append>
                <el-button @click="searchDiseases" :icon="Search">搜索</el-button>
              </template>
            </el-input>
          </el-col>
          <el-col :span="12">
            <el-select v-model="selectedCategory" placeholder="选择疾病分类" clearable @change="filterByCategory" style="width: 100%">
              <el-option label="慢性病" value="chronic" />
              <el-option label="传染病" value="infectious" />
              <el-option label="遗传病" value="genetic" />
              <el-option label="自身免疫病" value="autoimmune" />
            </el-select>
          </el-col>
        </el-row>
      </el-card>

      <!-- 疾病列表 -->
      <el-card class="disease-list-card" shadow="never">
        <template #header>
          <span>疾病列表 ({{ diseases.length }})</span>
        </template>

        <el-table :data="diseases" v-loading="loading" stripe max-height="400">
          <el-table-column prop="name" label="疾病名称" width="200" />
          <el-table-column prop="category" label="分类" width="100">
            <template #default="{ row }">
              <el-tag :type="getCategoryColor(row.category)">
                {{ getCategoryName(row.category) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="severity" label="严重程度" width="100">
            <template #default="{ row }">
              <el-tag :type="getSeverityColor(row.severity)">
                {{ getSeverityName(row.severity) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="description" label="描述" show-overflow-tooltip />
          <el-table-column label="操作" width="150">
            <template #default="{ row }">
              <el-button size="small" @click="showDiseaseDetail(row)">详情</el-button>
              <el-button size="small" type="primary" @click="viewTests(row)">检查</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <!-- 疾病详情抽屉 -->
      <el-drawer v-model="detailDrawerVisible" :title="selectedDisease?.name" size="50%">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="疾病编码">{{ selectedDisease?.code }}</el-descriptions-item>
          <el-descriptions-item label="ICD编码">{{ selectedDisease?.icd_code }}</el-descriptions-item>
          <el-descriptions-item label="分类">
            <el-tag :type="getCategoryColor(selectedDisease?.category)">
              {{ getCategoryName(selectedDisease?.category) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="严重程度">
            <el-tag :type="getSeverityColor(selectedDisease?.severity)">
              {{ getSeverityName(selectedDisease?.severity) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="可治愈">
            {{ selectedDisease?.curable ? '是' : '否' }}
          </el-descriptions-item>
          <el-descriptions-item label="慢性病">
            {{ selectedDisease?.is_chronic ? '是' : '否' }}
          </el-descriptions-item>
          <el-descriptions-item label="描述" :span="2">
            {{ selectedDisease?.description }}
          </el-descriptions-item>
        </el-descriptions>

        <el-divider />

        <h4>关联症状</h4>
        <el-tag v-for="symptom in diseaseSymptoms" :key="symptom.id" style="margin-right: 10px; margin-bottom: 10px">
          {{ symptom.name }}
        </el-tag>

        <el-divider />

        <h4>推荐检查</h4>
        <el-table :data="recommendedTests" size="small">
          <el-table-column prop="name" label="检查项目" />
          <el-table-column prop="category" label="类别" width="120" />
          <el-table-column prop="type" label="类型" width="120" />
          <el-table-column prop="normal_range" label="正常范围" />
        </el-table>

        <el-divider />

        <h4>治疗方案</h4>
        <el-table :data="treatments" size="small">
          <el-table-column prop="name" label="治疗方案" />
          <el-table-column prop="type" label="类型" width="120" />
          <el-table-column prop="category" label="分类" width="120" />
          <el-table-column prop="description" label="说明" show-overflow-tooltip />
        </el-table>
      </el-drawer>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import * as graphApi from '@/api/graph'

const loading = ref(false)
const searchKeyword = ref('')
const selectedCategory = ref('')
const diseases = ref<any[]>([])
const statistics = ref<any>({})
const detailDrawerVisible = ref(false)
const selectedDisease = ref<any>(null)
const diseaseSymptoms = ref<any[]>([])
const recommendedTests = ref<any[]>([])
const treatments = ref<any[]>([])

onMounted(() => {
  loadStatistics()
  loadDiseases()
})

async function loadStatistics() {
  try {
    const res = await graphApi.getGraphStatistics()
    statistics.value = res.data || {}
  } catch (error) {
    console.error('加载统计失败', error)
  }
}

async function loadDiseases() {
  loading.value = true
  try {
    const res = await graphApi.getDiseases(selectedCategory.value || undefined)
    diseases.value = res.data || []
  } catch (error) {
    ElMessage.error('加载疾病列表失败')
  } finally {
    loading.value = false
  }
}

async function searchDiseases() {
  if (!searchKeyword.value) {
    loadDiseases()
    return
  }

  loading.value = true
  try {
    const res = await graphApi.searchDiseases(searchKeyword.value)
    diseases.value = res.data || []
  } catch (error) {
    ElMessage.error('搜索失败')
  } finally {
    loading.value = false
  }
}

function filterByCategory() {
  loadDiseases()
}

async function showDiseaseDetail(row: any) {
  selectedDisease.value = row
  detailDrawerVisible.value = true

  try {
    const [detailRes, testsRes, treatmentsRes] = await Promise.all([
      graphApi.getDiseaseDetail(row.code),
      graphApi.getRecommendedTests(row.code),
      graphApi.getTreatments(row.code)
    ])

    const detail = detailRes.data
    diseaseSymptoms.value = detail?.symptoms || []
    recommendedTests.value = testsRes.data || []
    treatments.value = treatmentsRes.data || []
  } catch (error) {
    ElMessage.error('加载详情失败')
  }
}

async function viewTests(row: any) {
  selectedDisease.value = row
  detailDrawerVisible.value = true

  try {
    const res = await graphApi.getRecommendedTests(row.code)
    recommendedTests.value = res.data || []
  } catch (error) {
    ElMessage.error('加载检查项目失败')
  }
}

function getCategoryName(category: string) {
  const nameMap: Record<string, string> = {
    chronic: '慢性病',
    infectious: '传染病',
    genetic: '遗传病',
    autoimmune: '自身免疫病'
  }
  return nameMap[category] || category
}

function getSeverityName(severity: string) {
  const nameMap: Record<string, string> = {
    mild: '轻度',
    moderate: '中度',
    severe: '重度',
    life_threatening: '危及生命'
  }
  return nameMap[severity] || severity
}

function getCategoryColor(category: string) {
  const colorMap: Record<string, string> = {
    chronic: 'danger',
    infectious: 'warning',
    genetic: 'info',
    autoimmune: 'primary'
  }
  return colorMap[category] || ''
}

function getSeverityColor(severity: string) {
  const colorMap: Record<string, string> = {
    mild: 'success',
    moderate: 'warning',
    severe: 'danger',
    life_threatening: 'danger'
  }
  return colorMap[severity] || ''
}
</script>

<style scoped>
.knowledge-graph-page {
  padding: 20px;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-item {
  text-align: center;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 10px;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
}

.search-card {
  margin-bottom: 20px;
}

.disease-list-card {
  min-height: 400px;
}

h4 {
  margin-top: 20px;
  margin-bottom: 15px;
}
</style>

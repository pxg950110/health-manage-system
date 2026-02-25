<template>
  <div class="user-tags-page">
    <el-page-header @back="$router.go(-1)" title="患者标签">
      <template #content>
        <el-breadcrumb separator="/">
          <el-breadcrumb-item to="/">首页</el-breadcrumb-item>
          <el-breadcrumb-item>标签管理</el-breadcrumb-item>
          <el-breadcrumb-item>患者标签</el-breadcrumb-item>
        </el-breadcrumb>
      </template>
    </el-page-header>

    <div class="content">
      <div class="toolbar">
        <el-select v-model="selectedCategory" placeholder="选择分类" clearable style="width: 150px" @change="loadTags">
          <el-option
            v-for="cat in categories"
            :key="cat.value"
            :label="cat.label"
            :value="cat.value"
          />
        </el-select>
        <el-button type="primary" @click="recalculateTags" :loading="calculating">
          <el-icon><Refresh /></el-icon>
          重新计算标签
        </el-button>
      </div>

      <el-row :gutter="20">
        <el-col :span="18">
          <div class="tag-list">
            <el-table :data="userTags" v-loading="loading" stripe>
              <el-table-column prop="tag_name" label="标签名称" width="150">
                <template #default="{ row }">
                  <el-tag :color="getTagColor(row.category)" effect="dark">
                    {{ row.tag_name }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="category" label="分类" width="100">
                <template #default="{ row }">
                  {{ getCategoryName(row.category) }}
                </template>
              </el-table-column>
              <el-table-column prop="value" label="值" width="100" />
              <el-table-column prop="confidence" label="置信度" width="100">
                <template #default="{ row }">
                  {{ (row.confidence * 100).toFixed(0) }}%
                </template>
              </el-table-column>
              <el-table-column prop="source" label="来源" width="80">
                <template #default="{ row }">
                  <el-tag :type="row.source === 'ai' ? 'warning' : 'info'" size="small">
                    {{ row.source === 'ai' ? 'AI' : '规则' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="generated_at" label="生成时间" width="180">
                <template #default="{ row }">
                  {{ formatDate(row.generated_at) }}
                </template>
              </el-table-column>
              <el-table-column prop="expires_at" label="过期时间" width="180">
                <template #default="{ row }">
                  {{ row.expires_at ? formatDate(row.expires_at) : '永不过期' }}
                </template>
              </el-table-column>
              <el-table-column label="操作" width="100">
                <template #default="{ row }">
                  <el-button size="small" type="danger" @click="removeTag(row)">
                    移除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-col>

        <el-col :span="6">
          <div class="tag-statistics">
            <h4>标签统计</h4>
            <el-progress
              v-for="(stat, key) in statsByCategory"
              :key="key"
              :percentage="stat.percentage"
              :color="getCategoryColor(key)"
              style="margin-bottom: 15px"
            >
              <template #default="{ percentage }">
                <span>{{ getCategoryName(key) }}: {{ stat.count }}</span>
              </template>
            </el-progress>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import * as tagsApi from '@/api/tags'

const route = useRoute()
const userId = computed(() => Number(route.query.userId || 1))

const loading = ref(false)
const calculating = ref(false)
const selectedCategory = ref('')
const userTags = ref<any[]>([])
const categories = ref<any[]>([])
const statistics = ref<any>({})

onMounted(() => {
  loadCategories()
  loadTags()
  loadStatistics()
})

async function loadCategories() {
  try {
    const res = await tagsApi.getTagCategories()
    categories.value = res.data || []
  } catch (error) {
    console.error('加载分类失败', error)
  }
}

async function loadTags() {
  loading.value = true
  try {
    const res = await tagsApi.getUserTags(userId.value, selectedCategory.value || undefined)
    userTags.value = res.data || []
  } catch (error) {
    ElMessage.error('加载标签失败')
  } finally {
    loading.value = false
  }
}

async function loadStatistics() {
  try {
    const res = await tagsApi.getUserTagStatistics(userId.value)
    statistics.value = res.data || {}
  } catch (error) {
    console.error('加载统计失败', error)
  }
}

async function recalculateTags() {
  calculating.value = true
  try {
    await tagsApi.recalculateUserTags(userId.value)
    ElMessage.success('标签重新计算成功')
    loadTags()
    loadStatistics()
  } catch (error) {
    ElMessage.error('标签计算失败')
  } finally {
    calculating.value = false
  }
}

async function removeTag(row: any) {
  try {
    await tagsApi.deleteUserTag(userId.value, row.tag_id)
    ElMessage.success('标签已移除')
    loadTags()
    loadStatistics()
  } catch (error) {
    ElMessage.error('移除失败')
  }
}

const statsByCategory = computed(() => {
  const stats: Record<string, any> = {
    disease: { count: 0, percentage: 0 },
    risk: { count: 0, percentage: 0 },
    behavior: { count: 0, percentage: 0 },
    outcome: { count: 0, percentage: 0 },
    compliance: { count: 0, percentage: 0 }
  }

  const total = userTags.value.length
  userTags.value.forEach(tag => {
    const cat = tag.category || 'unknown'
    if (!stats[cat]) stats[cat] = { count: 0, percentage: 0 }
    stats[cat].count++
  })

  Object.keys(stats).forEach(key => {
    stats[key].percentage = total > 0 ? Math.round((stats[key].count / total) * 100) : 0
  })

  return stats
})

function getCategoryName(category: string) {
  const nameMap: Record<string, string> = {
    disease: '疾病标签',
    risk: '风险标签',
    behavior: '行为标签',
    outcome: '预后标签',
    compliance: '依从性标签'
  }
  return nameMap[category] || category
}

function getCategoryColor(category: string) {
  const colorMap: Record<string, string> = {
    disease: '#f56c6c',
    risk: '#e6a23c',
    behavior: '#409eff',
    outcome: '#67c23a',
    compliance: '#909399'
  }
  return colorMap[category] || '#999'
}

function getTagColor(category: string) {
  const colorMap: Record<string, string> = {
    disease: 'danger',
    risk: 'warning',
    behavior: 'primary',
    outcome: 'success',
    compliance: 'info'
  }
  return colorMap[category] || ''
}

function formatDate(dateStr: string) {
  return new Date(dateStr).toLocaleString('zh-CN')
}
</script>

<style scoped>
.user-tags-page {
  padding: 20px;
}

.toolbar {
  margin-bottom: 20px;
  display: flex;
  gap: 10px;
}

.content {
  background: white;
  padding: 20px;
  border-radius: 4px;
}

.tag-statistics {
  padding: 20px;
  background: #f5f7fa;
  border-radius: 4px;
}

.tag-statistics h4 {
  margin-top: 0;
  margin-bottom: 20px;
}
</style>

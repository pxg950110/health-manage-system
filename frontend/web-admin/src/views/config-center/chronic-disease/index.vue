<template>
  <div class="chronic-disease-page">
    <!-- Toolbar -->
    <div class="toolbar-row">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索疾病名称..."
        :prefix-icon="Search"
        clearable
        style="width: 280px"
        @keyup.enter="handleSearch"
        @clear="handleSearch"
      />
      <div style="flex: 1" />
      <el-button type="primary" :icon="Plus" @click="handleAdd">新增</el-button>
    </div>

    <!-- Disease Cards Grid -->
    <div class="cards-grid">
      <div
        v-for="item in filteredData"
        :key="item.name"
        class="disease-card"
      >
        <div class="card-color-bar" :style="{ backgroundColor: item.color }" />
        <div class="card-body">
          <div class="card-header">
            <div class="disease-icon-wrapper" :style="{ backgroundColor: item.color + '1A' }">
              <HeartPulse :size="20" :color="item.color" />
            </div>
            <div class="disease-info">
              <div class="disease-name">{{ item.name }}</div>
              <el-tag
                v-if="item.status === 'active'"
                type="success"
                size="small"
              >已启用</el-tag>
              <el-tag v-else type="warning" size="small">草稿</el-tag>
            </div>
          </div>
          <div class="card-stats">
            <div class="stat-item">
              <span class="stat-value">{{ item.patients }}</span>
              <span class="stat-label">患者数</span>
            </div>
            <div class="stat-divider" />
            <div class="stat-item">
              <span class="stat-value">{{ item.followups }}</span>
              <span class="stat-label">随访数</span>
            </div>
          </div>
          <div class="card-footer">
            <el-button type="primary" size="small" plain @click="handleConfig(item)">配置</el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Plus, HeartPulse } from 'lucide-vue-next'

interface DiseaseItem {
  name: string
  patients: number
  followups: number
  color: string
  status: 'active' | 'draft'
}

const searchKeyword = ref('')

const mockData = ref<DiseaseItem[]>([
  { name: '高血压', patients: 486, followups: 234, color: '#3B82F6', status: 'active' },
  { name: '糖尿病', patients: 352, followups: 189, color: '#8B5CF6', status: 'active' },
  { name: '冠心病', patients: 218, followups: 112, color: '#EC4899', status: 'active' },
  { name: 'COPD', patients: 156, followups: 78, color: '#F59E0B', status: 'active' },
  { name: '慢性肾病', patients: 98, followups: 45, color: '#06B6D4', status: 'draft' },
  { name: '骨质疏松', patients: 67, followups: 32, color: '#22C55E', status: 'draft' }
])

const filteredData = computed(() => {
  if (!searchKeyword.value) return mockData.value
  const kw = searchKeyword.value.toLowerCase()
  return mockData.value.filter(item => item.name.toLowerCase().includes(kw))
})

const handleSearch = () => {
  // Filtering is reactive via computed
}

const handleAdd = () => {
  ElMessage.info('新增慢病（待实现）')
}

const handleConfig = (item: DiseaseItem) => {
  ElMessage.info(`配置: ${item.name}`)
}
</script>

<style scoped>
.chronic-disease-page {
  padding: 0;
}

.toolbar-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}

.cards-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.disease-card {
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  overflow: hidden;
  display: flex;
  flex-direction: row;
  transition: box-shadow 0.2s ease;
}

.disease-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.card-color-bar {
  width: 4px;
  flex-shrink: 0;
}

.card-body {
  flex: 1;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 12px;
}

.disease-icon-wrapper {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.disease-info {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
}

.disease-name {
  font-size: 15px;
  font-weight: 600;
  color: #1F2937;
}

.card-stats {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.stat-value {
  font-size: 20px;
  font-weight: 600;
  color: #1F2937;
}

.stat-label {
  font-size: 12px;
  color: #9CA3AF;
}

.stat-divider {
  width: 1px;
  height: 28px;
  background: #F3F4F6;
}

.card-footer {
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 1200px) {
  .cards-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .cards-grid {
    grid-template-columns: 1fr;
  }
}
</style>

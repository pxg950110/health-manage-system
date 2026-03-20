<template>
  <div class="cat-score">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">CAT评分</span>
          <el-button type="primary" size="small" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            添加评分
          </el-button>
        </div>
      </template>

      <!-- CAT评分概览 -->
      <el-row :gutter="20" class="cat-metrics">
        <el-col :span="12">
          <div class="metric-card total">
            <div class="metric-label">CAT总分</div>
            <div class="metric-value">{{ latestScore?.total || '--' }}</div>
            <div class="metric-unit">分</div>
            <div class="metric-level" :class="impactLevel">{{ impactText }}</div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="metric-card impact">
            <div class="metric-label">影响程度</div>
            <div class="metric-value">{{ impactText }}</div>
            <div class="metric-unit">--</div>
            <div class="metric-desc">{{ impactDescription }}</div>
          </div>
        </el-col>
      </el-row>

      <!-- CAT评分项目 -->
      <el-divider content-position="left">CAT评分项目</el-divider>
      <el-row :gutter="20">
        <el-col :span="12" v-for="item in catItems" :key="item.id">
          <div class="cat-item">
            <div class="cat-label">{{ item.label }}</div>
            <el-rate
              v-model="item.score"
              :max="5"
              :texts="item.texts"
              show-text
              disabled
            />
          </div>
        </el-col>
      </el-row>

      <!-- 评分趋势 -->
      <el-divider content-position="left">评分趋势</el-divider>
      <el-table :data="scoreHistory" style="width: 100%">
        <el-table-column prop="date" label="评估日期" width="120" />
        <el-table-column prop="total" label="总分" width="80" />
        <el-table-column label="影响程度" width="120">
          <template #default="{ row }">
            <el-tag :type="getImpactType(row.total)">
              {{ getImpactText(row.total) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="cough" label="咳嗽" width="80" />
        <el-table-column prop="phlegm" label="咳痰" width="80" />
        <el-table-column prop="chest" label="胸闷" width="80" />
        <el-table-column prop="exercise" label="运动" width="80" />
        <el-table-column prop="home" label="家务" width="80" />
        <el-table-column prop="confidence" label="信心" width="80" />
        <el-table-column prop="sleep" label="睡眠" width="80" />
        <el-table-column prop="energy" label="精力" width="80" />
      </el-table>

      <!-- 提示 -->
      <el-alert
        :title="catAlert.title"
        :type="catAlert.type"
        :description="catAlert.description"
        show-icon
        :closable="false"
        style="margin: 20px 0"
      />
    </el-card>

    <!-- 添加评分对话框 -->
    <el-dialog v-model="showAddDialog" title="添加CAT评分" width="800px">
      <el-form :model="form" label-width="200px">
        <el-form-item label="咳嗽">
          <el-rate v-model="form.cough" :max="5" :texts="['从不', '很少', '有时', '经常', '总是']" show-text />
        </el-form-item>
        <el-form-item label="咳痰">
          <el-rate v-model="form.phlegm" :max="5" :texts="['没有', '很少', '有时', '经常', '很多']" show-text />
        </el-form-item>
        <el-form-item label="胸闷">
          <el-rate v-model="form.chest" :max="5" :texts="['没有', '很少', '有时', '经常', '很多']" show-text />
        </el-form-item>
        <el-form-item label="爬坡/上楼">
          <el-rate v-model="form.exercise" :max="5" :texts="['很多', '一些', '一点', '很少', '没有']" show-text />
        </el-form-item>
        <el-form-item label="家务活动">
          <el-rate v-model="form.home" :max="5" :texts="['很多', '一些', '一点', '很少', '没有']" show-text />
        </el-form-item>
        <el-form-item label="外出信心">
          <el-rate v-model="form.confidence" :max="5" :texts="['非常有', '有一些', '有一点', '几乎没有', '没有']" show-text />
        </el-form-item>
        <el-form-item label="睡眠">
          <el-rate v-model="form.sleep" :max="5" :texts="['很好', '较好', '一般', '较差', '很差']" show-text />
        </el-form-item>
        <el-form-item label="精力">
          <el-rate v-model="form.energy" :max="5" :texts="['充沛', '较好', '一般', '较差', '很差']" show-text />
        </el-form-item>
        <el-form-item label="总分">
          <div style="font-size: 32px; font-weight: bold; color: #409EFF;">{{ calculatedTotal }}</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="addScore">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

interface CATScore {
  id: string
  date: string
  total: number
  cough: number
  phlegm: number
  chest: number
  exercise: number
  home: number
  confidence: number
  sleep: number
  energy: number
}

const showAddDialog = ref(false)
const scoreHistory = ref<CATScore[]>([
  {
    id: '1',
    date: '2026-03-15',
    total: 18,
    cough: 2,
    phlegm: 2,
    chest: 2,
    exercise: 3,
    home: 2,
    confidence: 2,
    sleep: 3,
    energy: 2
  }
])

const catItems = ref([
  { id: '1', label: '咳嗽', score: 2, texts: ['从不', '很少', '有时', '经常', '总是'] },
  { id: '2', label: '咳痰', score: 2, texts: ['没有', '很少', '有时', '经常', '很多'] },
  { id: '3', label: '胸闷', score: 2, texts: ['没有', '很少', '有时', '经常', '很多'] },
  { id: '4', label: '爬坡/上楼', score: 3, texts: ['很多', '一些', '一点', '很少', '没有'] },
  { id: '5', label: '家务活动', score: 2, texts: ['很多', '一些', '一点', '很少', '没有'] },
  { id: '6', label: '外出信心', score: 2, texts: ['非常有', '有一些', '有一点', '几乎没有', '没有'] },
  { id: '7', label: '睡眠', score: 3, texts: ['很好', '较好', '一般', '较差', '很差'] },
  { id: '8', label: '精力', score: 2, texts: ['充沛', '较好', '一般', '较差', '很差'] }
])

const form = ref({
  cough: 0,
  phlegm: 0,
  chest: 0,
  exercise: 0,
  home: 0,
  confidence: 0,
  sleep: 0,
  energy: 0
})

const latestScore = computed(() => {
  if (scoreHistory.value.length === 0) return null
  return scoreHistory.value[0]
})

const calculatedTotal = computed(() => {
  return form.value.cough + form.value.phlegm + form.value.chest +
         form.value.exercise + form.value.home + form.value.confidence +
         form.value.sleep + form.value.energy
})

const impactLevel = computed(() => {
  const total = latestScore.value?.total || 0
  if (total < 10) return 'level-low'
  if (total < 20) return 'level-medium'
  if (total < 30) return 'level-high'
  return 'level-very-high'
})

const impactText = computed(() => {
  const total = latestScore.value?.total || 0
  if (total < 10) return '低'
  if (total < 20) return '中等'
  if (total < 30) return '高'
  return '非常高'
})

const impactDescription = computed(() => {
  const total = latestScore.value?.total || 0
  if (total < 10) return '对生活影响较小'
  if (total < 20) return '对生活有一定影响'
  if (total < 30) return '对生活影响较大'
  return '对生活影响非常大'
})

const catAlert = computed(() => {
  const total = latestScore.value?.total || 0
  if (total < 10) {
    return { title: '病情控制良好', type: 'success', description: '继续维持当前治疗' }
  }
  if (total < 20) {
    return { title: '病情中等', type: 'warning', description: '建议优化治疗方案' }
  }
  return { title: '病情较重', type: 'error', description: '建议强化治疗，考虑转诊' }
})

const getImpactType = (total: number) => {
  if (total < 10) return 'success'
  if (total < 20) return 'warning'
  return 'danger'
}

const getImpactText = (total: number) => {
  if (total < 10) return '低'
  if (total < 20) return '中等'
  if (total < 30) return '高'
  return '非常高'
}

const addScore = async () => {
  try {
    const newScore: CATScore = {
      id: Date.now().toString(),
      date: new Date().toISOString().split('T')[0],
      total: calculatedTotal.value,
      cough: form.value.cough,
      phlegm: form.value.phlegm,
      chest: form.value.chest,
      exercise: form.value.exercise,
      home: form.value.home,
      confidence: form.value.confidence,
      sleep: form.value.sleep,
      energy: form.value.energy
    }
    
    scoreHistory.value.unshift(newScore)
    ElMessage.success('添加成功')
    showAddDialog.value = false
    resetForm()
  } catch (error) {
    ElMessage.error('添加失败')
  }
}

const resetForm = () => {
  form.value = {
    cough: 0,
    phlegm: 0,
    chest: 0,
    exercise: 0,
    home: 0,
    confidence: 0,
    sleep: 0,
    energy: 0
  }
}

onMounted(() => {
  // 加载数据
})
</script>

<style scoped>
.cat-score {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title {
  font-size: 18px;
  font-weight: bold;
}

.cat-metrics {
  margin-bottom: 20px;
}

.metric-card {
  color: white;
  padding: 30px;
  border-radius: 8px;
  text-align: center;
}

.metric-card.total { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.metric-card.impact { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }

.metric-label {
  font-size: 16px;
  opacity: 0.9;
  margin-bottom: 15px;
}

.metric-value {
  font-size: 48px;
  font-weight: bold;
  margin-bottom: 10px;
}

.metric-unit {
  font-size: 14px;
  opacity: 0.8;
  margin-bottom: 10px;
}

.metric-level,
.metric-desc {
  font-size: 14px;
  font-weight: bold;
}

.level-low { color: #67C23A; }
.level-medium { color: #E6A23C; }
.level-high { color: #F56C6C; }
.level-very-high { color: #F56C6C; font-weight: bold; }

.cat-item {
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 15px;
}

.cat-label {
  font-weight: bold;
  margin-bottom: 10px;
}
</style>

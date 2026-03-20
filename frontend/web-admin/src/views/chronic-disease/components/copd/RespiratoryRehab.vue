<template>
  <div class="respiratory-rehab">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">呼吸康复方案</span>
          <el-button type="primary" size="small" @click="showEditDialog = true">
            <el-icon><Edit /></el-icon>
            编辑方案
          </el-button>
        </div>
      </template>

      <!-- 康复方案概览 -->
      <el-row :gutter="20" class="rehab-metrics">
        <el-col :span="8">
          <div class="metric-card exercise">
            <div class="metric-label">运动耐量</div>
            <div class="metric-value">{{ rehabPlan.exerciseCapacity }}</div>
            <div class="metric-unit">METs</div>
            <div class="metric-desc">{{ exerciseLevel }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card breathing">
            <div class="metric-label">呼吸肌训练</div>
            <div class="metric-value">{{ rehabPlan.breathingTraining ? '进行中' : '未开始' }}</div>
            <div class="metric-unit">--</div>
            <div class="metric-desc">{{ rehabPlan.breathingMethod || '--' }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card quality">
            <div class="metric-label">生活质量评分</div>
            <div class="metric-value">{{ rehabPlan.qualityOfLife }}</div>
            <div class="metric-unit">分</div>
            <div class="metric-desc">{{ qualityLevel }}</div>
          </div>
        </el-col>
      </el-row>

      <!-- 运动训练计划 -->
      <el-divider content-position="left">运动训练计划</el-divider>
      <el-table :data="exercisePlan" style="width: 100%">
        <el-table-column prop="type" label="训练类型" width="120" />
        <el-table-column prop="intensity" label="强度" width="100">
          <template #default="{ row }">
            <el-tag :type="getIntensityType(row.intensity)">
              {{ row.intensity }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="时长" width="100" />
        <el-table-column prop="frequency" label="频次" width="120" />
        <el-table-column prop="progress" label="进度">
          <template #default="{ row }">
            <el-progress :percentage="row.progress" :status="row.progress === 100 ? 'success' : ''" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button size="small" @click="updateProgress(row)">更新</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 呼吸肌训练 -->
      <el-divider content-position="left">呼吸肌训练</el-divider>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card shadow="hover" class="training-card">
            <template #header>
              <span>腹式呼吸</span>
              <el-tag :type="rehabPlan.diaphragmaticBreathing ? 'success' : 'info'" size="small" style="float: right">
                {{ rehabPlan.diaphragmaticBreathing ? '已掌握' : '学习中' }}
              </el-tag>
            </template>
            <div class="training-content">
              <p>吸气时腹部隆起，呼气时腹部下陷</p>
              <p>每次10-15分钟，每日2-3次</p>
            </div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card shadow="hover" class="training-card">
            <template #header>
              <span>缩唇呼吸</span>
              <el-tag :type="rehabPlan.pursedLipBreathing ? 'success' : 'info'" size="small" style="float: right">
                {{ rehabPlan.pursedLipBreathing ? '已掌握' : '学习中' }}
              </el-tag>
            </template>
            <div class="training-content">
              <p>经鼻吸气，缩唇缓慢呼气</p>
              <p>吸气:呼气时间比 1:2</p>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 康复提示 -->
      <el-alert
        :title="rehabAlert.title"
        :type="rehabAlert.type"
        :description="rehabAlert.description"
        show-icon
        :closable="false"
        style="margin: 20px 0"
      />
    </el-card>

    <!-- 编辑方案对话框 -->
    <el-dialog v-model="showEditDialog" title="编辑呼吸康复方案" width="700px">
      <el-form :model="editForm" label-width="120px">
        <el-form-item label="运动耐量">
          <el-input v-model="editForm.exerciseCapacity" placeholder="METs" />
        </el-form-item>
        <el-form-item label="呼吸肌训练">
          <el-switch v-model="editForm.breathingTraining" />
        </el-form-item>
        <el-form-item v-if="editForm.breathingTraining" label="训练方法">
          <el-select v-model="editForm.breathingMethod" placeholder="选择方法">
            <el-option label="腹式呼吸" value="腹式呼吸" />
            <el-option label="缩唇呼吸" value="缩唇呼吸" />
            <el-option label="腹式呼吸+缩唇呼吸" value="腹式呼吸+缩唇呼吸" />
          </el-select>
        </el-form-item>
        <el-form-item label="生活质量评分">
          <el-input-number v-model="editForm.qualityOfLife" :min="0" :max="100" />
        </el-form-item>
        <el-form-item label="腹式呼吸">
          <el-radio-group v-model="editForm.diaphragmaticBreathing">
            <el-radio :label="true">已掌握</el-radio>
            <el-radio :label="false">学习中</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="缩唇呼吸">
          <el-radio-group v-model="editForm.pursedLipBreathing">
            <el-radio :label="true">已掌握</el-radio>
            <el-radio :label="false">学习中</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" @click="savePlan">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Edit } from '@element-plus/icons-vue'

interface ExercisePlan {
  id: string
  type: string
  intensity: string
  duration: string
  frequency: string
  progress: number
}

interface RehabPlan {
  exerciseCapacity: number
  breathingTraining: boolean
  breathingMethod: string
  qualityOfLife: number
  diaphragmaticBreathing: boolean
  pursedLipBreathing: boolean
}

const showEditDialog = ref(false)
const rehabPlan = ref<RehabPlan>({
  exerciseCapacity: 3.5,
  breathingTraining: true,
  breathingMethod: '腹式呼吸+缩唇呼吸',
  qualityOfLife: 65,
  diaphragmaticBreathing: true,
  pursedLipBreathing: false
})

const exercisePlan = ref<ExercisePlan[]>([
  { id: '1', type: '步行训练', intensity: '低强度', duration: '20分钟', frequency: '每日2次', progress: 80 },
  { id: '2', type: '踏车训练', intensity: '中等强度', duration: '15分钟', frequency: '每周3次', progress: 60 },
  { id: '3', type: '上肢训练', intensity: '低强度', duration: '10分钟', frequency: '每日1次', progress: 90 }
])

const editForm = ref({
  exerciseCapacity: '',
  breathingTraining: false,
  breathingMethod: '',
  qualityOfLife: 65,
  diaphragmaticBreathing: false,
  pursedLipBreathing: false
})

const exerciseLevel = computed(() => {
  const capacity = rehabPlan.value.exerciseCapacity
  if (capacity >= 5) return '优秀'
  if (capacity >= 4) return '良好'
  if (capacity >= 3) return '中等'
  return '较差'
})

const qualityLevel = computed(() => {
  const score = rehabPlan.value.qualityOfLife
  if (score >= 80) return '良好'
  if (score >= 60) return '中等'
  if (score >= 40) return '较差'
  return '差'
})

const rehabAlert = computed(() => {
  if (rehabPlan.value.exerciseCapacity >= 4 && rehabPlan.value.qualityOfLife >= 70) {
    return { title: '康复效果良好', type: 'success', description: '建议继续当前康复方案' }
  }
  if (rehabPlan.value.exerciseCapacity >= 3) {
    return { title: '康复进展良好', type: 'success', description: '建议增加训练强度' }
  }
  return { title: '需加强康复', type: 'warning', description: '建议增加康复频次，加强呼吸肌训练' }
})

const getIntensityType = (intensity: string) => {
  if (intensity === '低强度') return 'success'
  if (intensity === '中等强度') return 'warning'
  return 'danger'
}

const updateProgress = (row: ExercisePlan) => {
  ElMessage.info(`更新训练进度: ${row.type}`)
}

const savePlan = async () => {
  try {
    rehabPlan.value.exerciseCapacity = parseFloat(editForm.value.exerciseCapacity) || rehabPlan.value.exerciseCapacity
    rehabPlan.value.breathingTraining = editForm.value.breathingTraining
    rehabPlan.value.breathingMethod = editForm.value.breathingMethod
    rehabPlan.value.qualityOfLife = editForm.value.qualityOfLife
    rehabPlan.value.diaphragmaticBreathing = editForm.value.diaphragmaticBreathing
    rehabPlan.value.pursedLipBreathing = editForm.value.pursedLipBreathing
    
    ElMessage.success('保存成功')
    showEditDialog.value = false
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

onMounted(() => {
  editForm.value.exerciseCapacity = rehabPlan.value.exerciseCapacity.toString()
  editForm.value.breathingTraining = rehabPlan.value.breathingTraining
  editForm.value.breathingMethod = rehabPlan.value.breathingMethod
  editForm.value.qualityOfLife = rehabPlan.value.qualityOfLife
  editForm.value.diaphragmaticBreathing = rehabPlan.value.diaphragmaticBreathing
  editForm.value.pursedLipBreathing = rehabPlan.value.pursedLipBreathing
})
</script>

<style scoped>
.respiratory-rehab {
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

.rehab-metrics {
  margin-bottom: 20px;
}

.metric-card {
  color: white;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
}

.metric-card.exercise { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.metric-card.breathing { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.metric-card.quality { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }

.metric-label {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 10px;
}

.metric-value {
  font-size: 28px;
  font-weight: bold;
  margin-bottom: 5px;
}

.metric-unit {
  font-size: 12px;
  opacity: 0.8;
  margin-bottom: 5px;
}

.metric-desc {
  font-size: 11px;
  opacity: 0.9;
}

.training-card {
  margin-bottom: 20px;
}

.training-content {
  padding: 10px 0;
  color: #666;
  line-height: 1.8;
}
</style>

<template>
  <div class="patient-summary">
    <div class="summary-header">
      <h3>{{ title }}</h3>
      <el-button type="primary" link @click="handleRefresh">
        <el-icon><Refresh /></el-icon>
      </el-button>
    </div>

    <div class="summary-content">
      <!-- 患者基本信息 -->
      <el-descriptions :column="2" border size="small">
        <el-descriptions-item label="患者姓名">
          {{ patientName || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="患者编号">
          {{ patientNo || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="性别">
          {{ gender || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="年龄">
          {{ age || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="联系电话">
          {{ phone || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="最近就诊">
          {{ lastVisit || '-' }}
        </el-descriptions-item>
      </el-descriptions>

      <!-- 健康指标概览 -->
      <div class="health-indicators" v-if="showIndicators">
        <h4>健康指标</h4>
        <div class="indicators-grid">
          <div class="indicator-item" v-for="(indicator, index) in indicators" :key="index">
            <div class="indicator-label">{{ indicator.label }}</div>
            <div
              class="indicator-value"
              :class="{ 'is-abnormal': indicator.abnormal }"
            >
              {{ indicator.value }} {{ indicator.unit }}
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { Refresh } from '@element-plus/icons-vue'

// Props定义
interface Props {
  diseaseCode?: string
  diseaseInfo?: any
  patientData?: any
  showIndicators?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  diseaseCode: '',
  diseaseInfo: null,
  patientData: null,
  showIndicators: true
})

// 组件状态
const title = ref('患者基本信息')
const patientName = ref('张三')
const patientNo = ref('P20240319001')
const gender = ref('男')
const age = ref('45岁')
const phone = ref('138****5678')
const lastVisit = ref('2024-03-15')

// 健康指标数据
const indicators = ref([
  { label: '身高', value: '175', unit: 'cm', abnormal: false },
  { label: '体重', value: '75', unit: 'kg', abnormal: false },
  { label: 'BMI', value: '24.5', unit: '', abnormal: false },
  { label: '收缩压', value: '135', unit: 'mmHg', abnormal: true },
  { label: '舒张压', value: '88', unit: 'mmHg', abnormal: false }
])

// 处理刷新
function handleRefresh() {
  console.log('[PatientSummary] 刷新患者信息')
  // TODO: 实际项目中应调用API刷新数据
}

// 监听props变化
watch(() => props.patientData, (newData) => {
  if (newData) {
    // 更新患者数据
    patientName.value = newData.name || patientName.value
    patientNo.value = newData.no || patientNo.value
    gender.value = newData.gender || gender.value
    age.value = newData.age || age.value
  }
}, { immediate: true })
</script>

<style scoped lang="scss">
.patient-summary {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.summary-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.summary-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.summary-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.health-indicators {
  h4 {
    margin: 0 0 12px 0;
    font-size: 14px;
    font-weight: 500;
    color: #606266;
  }
}

.indicators-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
  gap: 12px;
}

.indicator-item {
  padding: 12px;
  background: #f5f7fa;
  border-radius: 6px;
  text-align: center;
}

.indicator-label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 6px;
}

.indicator-value {
  font-size: 16px;
  font-weight: 600;
  color: #303133;

  &.is-abnormal {
    color: #f56c6c;
  }
}
</style>

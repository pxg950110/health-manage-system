<template>
  <div class="diabetes-monitor">
    <div class="monitor-header">
      <h3>{{ title }}</h3>
      <el-button type="primary" size="small" @click="handleAddRecord">
        <el-icon><Plus /></el-icon>
        添加记录
      </el-button>
    </div>

    <!-- 血糖控制状态 -->
    <el-alert
      :type="controlStatus.type"
      :title="controlStatus.message"
      :closable="false"
      show-icon
      class="control-alert"
    />

    <!-- 最近血糖记录 -->
    <div class="recent-records">
      <h4>最近血糖记录</h4>
      <el-table :data="recentRecords" stripe style="width: 100%" size="small">
        <el-table-column prop="date" label="日期" width="110" />
        <el-table-column prop="time" label="时间" width="90" />
        <el-table-column prop="period" label="时段" width="80">
          <template #default="{ row }">
            <el-tag size="small" :type="getPeriodType(row.period)">
              {{ row.period }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="value" label="血糖值" width="100">
          <template #default="{ row }">
            <span :class="{ 'text-danger': isAbnormal(row.value) }">
              {{ row.value }} mmol/L
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="medication" label="用药" />
        <el-table-column prop="notes" label="备注" show-overflow-tooltip />
      </el-table>
    </div>

    <!-- 血糖趋势图 -->
    <div class="chart-container">
      <h4>血糖趋势</h4>
      <div class="chart-placeholder">
        <el-icon :size="48"><TrendCharts /></el-icon>
        <p>血糖趋势图表</p>
        <el-text type="info" size="small">需要集成图表库</el-text>
      </div>
    </div>

    <!-- 控制建议 -->
    <div class="suggestions">
      <h4>控制建议</h4>
      <el-timeline>
        <el-timeline-item
          v-for="(suggestion, index) in suggestions"
          :key="index"
          :timestamp="suggestion.date"
          :type="suggestion.type"
        >
          {{ suggestion.content }}
        </el-timeline-item>
      </el-timeline>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { Plus, TrendCharts } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

// Props定义
interface Props {
  diseaseCode?: string
  diseaseInfo?: any
  patientData?: any
}

const props = withDefaults(defineProps<Props>(), {
  diseaseCode: '',
  diseaseInfo: null,
  patientData: null
})

// 组件状态
const title = ref('糖尿病血糖监测')

// 血糖控制状态
const controlStatus = computed(() => {
  const avgBloodSugar = calculateAverageBloodSugar()
  if (avgBloodSugar < 7.0) {
    return {
      type: 'success',
      message: '血糖控制良好，继续保持！'
    }
  } else if (avgBloodSugar < 10.0) {
    return {
      type: 'warning',
      message: '血糖控制一般，建议调整饮食和运动'
    }
  } else {
    return {
      type: 'error',
      message: '血糖控制不佳，请及时就医调整方案'
    }
  }
})

// 最近血糖记录
const recentRecords = ref([
  {
    date: '2024-03-19',
    time: '08:00',
    period: '空腹',
    value: 6.8,
    medication: '二甲双胍 500mg',
    notes: '正常'
  },
  {
    date: '2024-03-18',
    time: '08:30',
    period: '空腹',
    value: 7.2,
    medication: '二甲双胍 500mg',
    notes: '稍高'
  },
  {
    date: '2024-03-18',
    time: '14:00',
    period: '餐后2小时',
    value: 8.5,
    medication: '',
    notes: ''
  },
  {
    date: '2024-03-17',
    time: '07:45',
    period: '空腹',
    value: 6.5,
    medication: '二甲双胍 500mg',
    notes: '正常'
  }
])

// 控制建议
const suggestions = ref([
  {
    date: '2024-03-19',
    type: 'primary',
    content: '建议每天监测血糖2-4次，保持规律作息'
  },
  {
    date: '2024-03-18',
    type: 'warning',
    content: '餐后血糖偏高，建议减少碳水化合物摄入'
  },
  {
    date: '2024-03-17',
    type: 'success',
    content: '本周血糖控制良好，继续保持'
  }
])

// 计算平均血糖
function calculateAverageBloodSugar(): number {
  if (recentRecords.value.length === 0) return 0
  const sum = recentRecords.value.reduce((acc, record) => acc + record.value, 0)
  return parseFloat((sum / recentRecords.value.length).toFixed(1))
}

// 判断血糖是否异常
function isAbnormal(value: number): boolean {
  // 简单判断：空腹血糖 >= 7.0 或餐后 >= 11.1 为异常
  return value >= 7.0
}

// 获取时段标签类型
function getPeriodType(period: string): string {
  const map: Record<string, string> = {
    '空腹': 'danger',
    '餐前': 'warning',
    '餐后2小时': 'success',
    '睡前': 'info'
  }
  return map[period] || 'info'
}

// 添加记录
function handleAddRecord() {
  console.log('[DiabetesMonitor] 添加血糖记录')
  ElMessage.info('打开血糖记录表单（待实现）')
  // TODO: 打开表单对话框
}

// 监听props变化
watch(() => props.diseaseCode, (newCode) => {
  if (newCode && newCode !== 'DIABETES') {
    console.warn('[DiabetesMonitor] 非糖尿病疾病，组件可能不适用')
  }
}, { immediate: true })
</script>

<style scoped lang="scss">
.diabetes-monitor {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.monitor-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.monitor-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.control-alert {
  margin-bottom: 16px;
}

.recent-records,
.chart-container,
.suggestions {
  h4 {
    margin: 0 0 12px 0;
    font-size: 14px;
    font-weight: 500;
    color: #606266;
  }
}

.text-danger {
  color: #f56c6c;
  font-weight: 600;
}

.chart-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: #f5f7fa;
  border-radius: 8px;
  color: #909399;

  .el-icon {
    color: #409eff;
    margin-bottom: 12px;
  }

  p {
    margin: 0 0 8px 0;
    font-size: 14px;
    font-weight: 500;
  }
}

.suggestions {
  :deep(.el-timeline-item__timestamp) {
    font-size: 12px;
    color: #909399;
  }
}
</style>

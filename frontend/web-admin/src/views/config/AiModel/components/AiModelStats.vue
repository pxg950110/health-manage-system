<template>
  <div class="ai-model-stats">
    <!-- 统计卡片 -->
    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="6">
        <el-card>
          <el-statistic title="总调用次数" :value="stats.totalCalls">
            <template #prefix>
              <el-icon style="color: #409EFC"><Phone /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <el-statistic title="成功率" :value="stats.successRate" suffix="%">
            <template #prefix>
              <el-icon style="color: #67C23A"><SuccessFilled /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <el-statistic title="总Token数" :value="stats.totalTokens">
            <template #prefix>
              <el-icon style="color: #E6A23C"><Coin /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <el-statistic title="总成本" :value="stats.totalCost" prefix="$" :precision="2">
            <template #prefix>
              <el-icon style="color: #F56C6C"><Money /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表 -->
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>调用趋势（最近7天）</span>
          </template>
          <div class="chart-container">
            <div class="chart-placeholder">
              调用趋势图表
              <br />
              <small>（实际项目中使用 ECharts）</small>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>响应时间分布</span>
          </template>
          <div class="chart-container">
            <div class="chart-placeholder">
              响应时间分布图表
              <br />
              <small>（实际项目中使用 ECharts）</small>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 详细数据 -->
    <el-card style="margin-top: 20px">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>调用日志</span>
          <el-button size="small" @click="handleExport">
            <el-icon><Download /></el-icon>
            导出
          </el-button>
        </div>
      </template>

      <el-table :data="callLogs" border stripe>
        <el-table-column prop="callTime" label="调用时间" width="160" />
        <el-table-column prop="userId" label="用户" width="120" />
        <el-table-column prop="inputTokens" label="输入Tokens" width="120" align="center" />
        <el-table-column prop="outputTokens" label="输出Tokens" width="120" align="center" />
        <el-table-column prop="totalTokens" label="总Tokens" width="100" align="center" />
        <el-table-column prop="cost" label="成本($)" width="100" align="center">
          <template #default="{ row }">
            ${{ row.cost.toFixed(4) }}
          </template>
        </el-table-column>
        <el-table-column prop="responseTime" label="响应时间(ms)" width="120" align="center" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'success' ? 'success' : 'danger'">
              {{ row.status === 'success' ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleViewLog(row)">
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="100"
        layout="total, sizes, prev, pager, next"
        style="margin-top: 16px; justify-content: flex-end"
      />
    </el-card>

    <!-- 日志详情对话框 -->
    <el-dialog v-model="logDetailVisible" title="调用详情" width="60%">
      <el-descriptions :column="2" border v-if="currentLog">
        <el-descriptions-item label="调用时间">{{ currentLog.callTime }}</el-descriptions-item>
        <el-descriptions-item label="用户">{{ currentLog.userId }}</el-descriptions-item>
        <el-descriptions-item label="输入Tokens">{{ currentLog.inputTokens }}</el-descriptions-item>
        <el-descriptions-item label="输出Tokens">{{ currentLog.outputTokens }}</el-descriptions-item>
        <el-descriptions-item label="响应时间">{{ currentLog.responseTime }}ms</el-descriptions-item>
        <el-descriptions-item label="成本">${{ currentLog.cost.toFixed(4) }}</el-descriptions-item>
        <el-descriptions-item label="输入内容" :span="2">
          <el-input type="textarea" :rows="4" :model-value="currentLog.inputText" readonly />
        </el-descriptions-item>
        <el-descriptions-item label="输出内容" :span="2">
          <el-input type="textarea" :rows="6" :model-value="currentLog.outputText" readonly />
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Phone, SuccessFilled, Coin, Money, Download } from '@element-plus/icons-vue'

interface Props {
  modelId: number
}

const props = defineProps<Props>()

const stats = reactive({
  totalCalls: 1250,
  successRate: 98.4,
  totalTokens: 562000,
  totalCost: 15.6
})

const currentPage = ref(1)
const pageSize = ref(20)
const logDetailVisible = ref(false)
const currentLog = ref<any>(null)

const callLogs = ref([
  {
    callTime: '2026-02-27 18:45:32',
    userId: 'user_001',
    inputTokens: 150,
    outputTokens: 320,
    totalTokens: 470,
    cost: 0.012,
    responseTime: 2500,
    status: 'success',
    inputText: '患者信息：张三，65岁...',
    outputText: '健康风险评估结果...'
  },
  {
    callTime: '2026-02-27 18:42:18',
    userId: 'user_002',
    inputTokens: 120,
    outputTokens: 280,
    totalTokens: 400,
    cost: 0.010,
    responseTime: 2100,
    status: 'success',
    inputText: '患者信息：李四，58岁...',
    outputText: '健康风险评估结果...'
  }
])

const handleExport = () => {
  ElMessage.success('导出功能开发中')
}

const handleViewLog = (row: any) => {
  currentLog.value = row
  logDetailVisible.value = true
}

onMounted(() => {
  // 加载数据
})
</script>

<style scoped lang="scss">
.ai-model-stats {
  .chart-container {
    height: 300px;
    display: flex;
    align-items: center;
    justify-content: center;

    .chart-placeholder {
      text-align: center;
      color: var(--color-text-tertiary);
    }
  }
}
</style>

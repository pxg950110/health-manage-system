<template>
  <div class="blood-pressure-chart">
    <!-- 图表控制面板 -->
    <el-card class="control-panel" shadow="never">
      <div class="panel-content">
        <!-- 视图切换 -->
        <div class="view-switcher">
          <el-radio-group v-model="currentView" size="small" @change="handleViewChange">
            <el-radio-button label="day">
              <el-icon><Calendar /></el-icon>
              日趋势
            </el-radio-button>
            <el-radio-button label="week">
              <el-icon><Calendar /></el-icon>
              周趋势
            </el-radio-button>
            <el-radio-button label="month">
              <el-icon><Calendar /></el-icon>
              月趋势
            </el-radio-button>
          </el-radio-group>
        </div>

        <!-- 操作按钮 -->
        <div class="action-buttons">
          <el-button size="small" @click="handleRefresh" :loading="loading">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
          <el-button size="small" @click="handleExport">
            <el-icon><Download /></el-icon>
            导出数据
          </el-button>
          <el-button size="small" @click="handleToggleZoom">
            <el-icon><ZoomIn /></el-icon>
            {{ zoomEnabled ? '禁用缩放' : '启用缩放' }}
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 达标率统计 -->
    <el-card class="compliance-card" shadow="never" v-if="complianceRate">
      <div class="compliance-stats">
        <div class="stat-item">
          <div class="stat-label">达标率</div>
          <div class="stat-value" :class="getComplianceClass(complianceRate.rate)">
            {{ complianceRate.rate }}%
          </div>
        </div>
        <div class="stat-item">
          <div class="stat-label">正常记录</div>
          <div class="stat-value success">{{ complianceRate.normal }}</div>
        </div>
        <div class="stat-item">
          <div class="stat-label">异常记录</div>
          <div class="stat-value danger">{{ complianceRate.abnormal }}</div>
        </div>
        <div class="stat-item">
          <div class="stat-label">总记录数</div>
          <div class="stat-value">{{ complianceRate.total }}</div>
        </div>
      </div>
    </el-card>

    <!-- ECharts图表容器 -->
    <el-card class="chart-container" shadow="never" v-loading="loading">
      <div ref="chartRef" class="chart"></div>
      
      <!-- 空状态 -->
      <el-empty
        v-if="!loading && chartData.length === 0"
        description="暂无数据"
        :image-size="120"
      >
        <el-button type="primary" @click="handleRefresh">刷新数据</el-button>
      </el-empty>
    </el-card>

    <!-- 图例说明 -->
    <el-card class="legend-card" shadow="never">
      <div class="legend-content">
        <div class="legend-item">
          <span class="legend-color systolic"></span>
          <span class="legend-label">收缩压 (Systolic)</span>
        </div>
        <div class="legend-item">
          <span class="legend-color diastolic"></span>
          <span class="legend-label">舒张压 (Diastolic)</span>
        </div>
        <div class="legend-item">
          <span class="legend-color compliance"></span>
          <span class="legend-label">达标区域</span>
        </div>
        <div class="legend-item">
          <span class="legend-color abnormal"></span>
          <span class="legend-label">异常点</span>
        </div>
      </div>
      
      <div class="threshold-info">
        <el-icon><InfoFilled /></el-icon>
        <span>达标标准：收缩压 &lt; 140 mmHg，舒张压 &lt; 90 mmHg</span>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Calendar,
  Refresh,
  Download,
  ZoomIn,
  InfoFilled
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import type { ECharts, EChartsOption } from 'echarts'
import {
  aggregateByDay,
  aggregateByWeek,
  aggregateByMonth,
  calculateComplianceRate,
  exportToCSV,
  generateMockData,
  getBaseChartOption,
  generateGradientColor,
  type BloodPressureDataPoint,
  type AggregatedDataPoint,
  type ComplianceRate
} from '@/utils/chart-helpers'
import type { BloodPressureRecord } from '@/types/hypertension'

// Props
interface Props {
  patientId?: number
  records?: BloodPressureRecord[]
  height?: string
  theme?: string
}

const props = withDefaults(defineProps<Props>(), {
  patientId: undefined,
  records: () => [],
  height: '400px',
  theme: 'medical'
})

// Emits
const emit = defineEmits<{
  (e: 'view-change', view: string): void
  (e: 'refresh'): void
  (e: 'export'): void
}>()

// 响应式数据
const chartRef = ref<HTMLElement>()
const chartInstance = ref<ECharts>()
const currentView = ref<'day' | 'week' | 'month'>('day')
const loading = ref(false)
const zoomEnabled = ref(true)
const chartData = ref<AggregatedDataPoint[]>([])
const complianceRate = ref<ComplianceRate | null>(null)

// 计算属性：将记录转换为数据点
const dataPoints = computed<BloodPressureDataPoint[]>(() => {
  return props.records.map(record => ({
    date: record.measurementTime,
    systolic: record.systolicPressure,
    diastolic: record.diastolicPressure,
    heartRate: record.heartRate,
    isAbnormal: record.isAbnormal
  }))
})

/**
 * 初始化图表
 */
const initChart = (): void => {
  if (!chartRef.value) return
  
  // 销毁旧实例
  if (chartInstance.value) {
    chartInstance.value.dispose()
  }
  
  // 创建新实例
  chartInstance.value = echarts.init(chartRef.value, props.theme)
  
  // 设置图表配置
  updateChart()
  
  // 监听窗口大小变化
  window.addEventListener('resize', handleResize)
}

/**
 * 更新图表
 */
const updateChart = async (): Promise<void> => {
  if (!chartInstance.value) return
  
  loading.value = true
  
  try {
    // 模拟加载延迟
    await new Promise(resolve => setTimeout(resolve, 300))
    
    // 获取数据
    let data: AggregatedDataPoint[] = []
    
    if (dataPoints.value.length === 0) {
      // 如果没有数据，使用模拟数据
      const mockData = generateMockData(30)
      data = aggregateByDay(mockData, 7)
    } else {
      // 根据视图类型聚合数据
      switch (currentView.value) {
        case 'day':
          data = aggregateByDay(dataPoints.value, 7)
          break
        case 'week':
          data = aggregateByWeek(dataPoints.value, 4)
          break
        case 'month':
          data = aggregateByMonth(dataPoints.value, 6)
          break
      }
    }
    
    chartData.value = data
    
    // 计算达标率
    const points: BloodPressureDataPoint[] = data.map(d => ({
      date: d.period,
      systolic: d.avgSystolic,
      diastolic: d.avgDiastolic,
      heartRate: d.avgHeartRate,
      isAbnormal: d.abnormalCount > 0
    }))
    complianceRate.value = calculateComplianceRate(points)
    
    // 构建图表配置
    const option = buildChartOption(data)
    
    // 设置配置
    chartInstance.value.setOption(option, true)
    
  } catch (error) {
    console.error('更新图表失败:', error)
    ElMessage.error('更新图表失败')
  } finally {
    loading.value = false
  }
}

/**
 * 构建图表配置
 */
const buildChartOption = (data: AggregatedDataPoint[]): EChartsOption => {
  const baseOption = getBaseChartOption(props.theme)
  
  // 提取数据
  const periods = data.map(d => d.period)
  const systolicValues = data.map(d => d.avgSystolic)
  const diastolicValues = data.map(d => d.avgDiastolic)
  
  // 生成渐变色
  const systolicGradient = generateGradientColor('#667eea', '#764ba2')
  const diastolicGradient = generateGradientColor('#f093fb', '#f5576c')
  
  // 异常点标记
  const abnormalSystolic = data.map((d, index) => 
    d.abnormalCount > 0 ? { coord: [index, d.avgSystolic] } : null
  ).filter(Boolean)
  
  const abnormalDiastolic = data.map((d, index) => 
    d.abnormalCount > 0 ? { coord: [index, d.avgDiastolic] } : null
  ).filter(Boolean)
  
  const option: EChartsOption = {
    ...baseOption,
    
    title: {
      text: getChartTitle(),
      left: 'center',
      top: 10,
      textStyle: {
        fontSize: 16,
        fontWeight: 'bold'
      }
    },
    
    tooltip: {
      ...baseOption.tooltip,
      trigger: 'axis',
      axisPointer: {
        type: 'cross',
        label: {
          backgroundColor: '#6a7985'
        }
      },
      formatter: (params: any) => {
        const dataIndex = params[0].dataIndex
        const d = data[dataIndex]
        
        let tooltip = `<div style="padding: 10px;">
          <div style="font-weight: bold; margin-bottom: 8px;">${d.period}</div>
          <div style="margin-bottom: 4px;">
            <span style="display:inline-block;width:10px;height:10px;background:#667eea;border-radius:50%;margin-right:5px;"></span>
            收缩压: <strong>${d.avgSystolic}</strong> mmHg
            <span style="color: #999; margin-left: 5px;">(${d.minSystolic}-${d.maxSystolic})</span>
          </div>
          <div style="margin-bottom: 4px;">
            <span style="display:inline-block;width:10px;height:10px;background:#f5576c;border-radius:50%;margin-right:5px;"></span>
            舒张压: <strong>${d.avgDiastolic}</strong> mmHg
            <span style="color: #999; margin-left: 5px;">(${d.minDiastolic}-${d.maxDiastolic})</span>
          </div>`
        
        if (d.avgHeartRate) {
          tooltip += `<div style="margin-bottom: 4px;">
            <span style="display:inline-block;width:10px;height:10px;background:#fac858;border-radius:50%;margin-right:5px;"></span>
            心率: <strong>${d.avgHeartRate}</strong> 次/分
          </div>`
        }
        
        tooltip += `<div style="margin-top: 8px; padding-top: 8px; border-top: 1px solid #ddd;">
          <div>记录数: ${d.count} 条</div>
          <div style="color: ${d.abnormalCount > 0 ? '#F56C6C' : '#67C23A'}">
            异常数: ${d.abnormalCount} 条
          </div>
        </div>
      </div>`
        
        return tooltip
      }
    },
    
    legend: {
      ...baseOption.legend,
      data: ['收缩压', '舒张压', '达标区域']
    },
    
    grid: {
      left: '3%',
      right: '4%',
      bottom: zoomEnabled.value ? '15%' : '3%',
      top: '20%',
      containLabel: true
    },
    
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: periods,
      axisLabel: {
        rotate: periods.length > 10 ? 45 : 0,
        interval: 'auto'
      }
    },
    
    yAxis: {
      type: 'value',
      name: '血压 (mmHg)',
      min: 50,
      max: 180,
      interval: 20,
      splitLine: {
        lineStyle: {
          type: 'dashed'
        }
      }
    },
    
    // 数据缩放
    dataZoom: zoomEnabled.value ? [
      {
        type: 'inside',
        start: 0,
        end: 100
      },
      {
        start: 0,
        end: 100,
        handleIcon: 'M10.7,11.9v-1.3H9.3v1.3c-4.9,0.3-8.8,4.4-8.8,9.4c0,5,3.9,9.1,8.8,9.4v1.3h1.3v-1.3c4.9-0.3,8.8-4.4,8.8-9.4C19.5,16.3,15.6,12.2,10.7,11.9z M13.3,24.4H6.7V23h6.6V24.4z M13.3,19.6H6.7v-1.4h6.6V19.6z',
        handleSize: '80%',
        handleStyle: {
          color: '#fff',
          shadowBlur: 3,
          shadowColor: 'rgba(0, 0, 0, 0.6)',
          shadowOffsetX: 2,
          shadowOffsetY: 2
        }
      }
    ] : [],
    
    // 系列数据
    series: [
      // 收缩压
      {
        name: '收缩压',
        type: 'line',
        data: systolicValues,
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: {
          width: 3,
          color: systolicGradient
        },
        itemStyle: {
          color: '#667eea'
        },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(102, 126, 234, 0.3)' },
              { offset: 1, color: 'rgba(102, 126, 234, 0.05)' }
            ]
          }
        },
        // 标记异常点
        markPoint: abnormalSystolic.length > 0 ? {
          symbol: 'circle',
          symbolSize: 12,
          itemStyle: {
            color: '#F56C6C'
          },
          label: {
            show: true,
            position: 'top',
            formatter: '异常',
            color: '#F56C6C',
            fontSize: 10
          },
          data: abnormalSystolic
        } : undefined
      },
      
      // 舒张压
      {
        name: '舒张压',
        type: 'line',
        data: diastolicValues,
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: {
          width: 3,
          color: diastolicGradient
        },
        itemStyle: {
          color: '#f5576c'
        },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(245, 87, 108, 0.3)' },
              { offset: 1, color: 'rgba(245, 87, 108, 0.05)' }
            ]
          }
        },
        // 标记异常点
        markPoint: abnormalDiastolic.length > 0 ? {
          symbol: 'circle',
          symbolSize: 12,
          itemStyle: {
            color: '#F56C6C'
          },
          label: {
            show: true,
            position: 'top',
            formatter: '异常',
            color: '#F56C6C',
            fontSize: 10
          },
          data: abnormalDiastolic
        } : undefined
      },
      
      // 达标区域（使用折线图模拟）
      {
        name: '达标区域',
        type: 'line',
        data: new Array(data.length).fill(140),
        lineStyle: {
          type: 'dashed',
          color: '#67C23A',
          width: 2
        },
        symbol: 'none',
        itemStyle: {
          color: '#67C23A'
        },
        // 标记区域
        markArea: {
          silent: true,
          itemStyle: {
            color: 'rgba(103, 194, 58, 0.1)'
          },
          data: [
            [
              {
                yAxis: '90',
                name: '收缩压下限'
              },
              {
                yAxis: '140',
                name: '收缩压上限'
              }
            ]
          ]
        }
      }
    ]
  }
  
  return option
}

/**
 * 获取图表标题
 */
const getChartTitle = (): string => {
  const viewNames = {
    day: '日趋势图（最近7天）',
    week: '周趋势图（最近4周）',
    month: '月趋势图（最近6个月）'
  }
  return viewNames[currentView.value]
}

/**
 * 获取达标率样式类
 */
const getComplianceClass = (rate: number): string => {
  if (rate >= 80) return 'success'
  if (rate >= 60) return 'warning'
  return 'danger'
}

/**
 * 处理视图切换
 */
const handleViewChange = (view: 'day' | 'week' | 'month'): void => {
  emit('view-change', view)
  updateChart()
}

/**
 * 处理刷新
 */
const handleRefresh = (): void => {
  emit('refresh')
  updateChart()
  ElMessage.success('数据已刷新')
}

/**
 * 处理导出
 */
const handleExport = (): void => {
  if (chartData.value.length === 0) {
    ElMessage.warning('暂无数据可导出')
    return
  }
  
  try {
    exportToCSV(chartData.value, `blood_pressure_${currentView.value}_trend`)
    emit('export')
    ElMessage.success('数据导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('数据导出失败')
  }
}

/**
 * 切换缩放功能
 */
const handleToggleZoom = (): void => {
  zoomEnabled.value = !zoomEnabled.value
  updateChart()
  ElMessage.success(zoomEnabled.value ? '已启用缩放功能' : '已禁用缩放功能')
}

/**
 * 处理窗口大小变化
 */
const handleResize = (): void => {
  chartInstance.value?.resize()
}

// 监听records变化
watch(() => props.records, () => {
  nextTick(() => {
    updateChart()
  })
}, { deep: true })

// 组件挂载
onMounted(() => {
  nextTick(() => {
    initChart()
  })
})

// 组件卸载
onUnmounted(() => {
  if (chartInstance.value) {
    chartInstance.value.dispose()
  }
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.blood-pressure-chart {
  .control-panel {
    margin-bottom: 20px;
    
    .panel-content {
      display: flex;
      justify-content: space-between;
      align-items: center;
      flex-wrap: wrap;
      gap: 15px;
      
      .view-switcher {
        :deep(.el-radio-button__inner) {
          display: flex;
          align-items: center;
          gap: 5px;
        }
      }
      
      .action-buttons {
        display: flex;
        gap: 10px;
        flex-wrap: wrap;
      }
    }
  }
  
  .compliance-card {
    margin-bottom: 20px;
    
    .compliance-stats {
      display: flex;
      justify-content: space-around;
      flex-wrap: wrap;
      gap: 20px;
      
      .stat-item {
        text-align: center;
        min-width: 120px;
        
        .stat-label {
          font-size: 13px;
          color: #909399;
          margin-bottom: 8px;
        }
        
        .stat-value {
          font-size: 28px;
          font-weight: bold;
          color: #303133;
          
          &.success {
            color: #67C23A;
          }
          
          &.warning {
            color: #E6A23C;
          }
          
          &.danger {
            color: #F56C6C;
          }
        }
      }
    }
  }
  
  .chart-container {
    margin-bottom: 20px;
    
    .chart {
      width: 100%;
      height: v-bind(height);
      min-height: 400px;
    }
  }
  
  .legend-card {
    .legend-content {
      display: flex;
      justify-content: center;
      flex-wrap: wrap;
      gap: 30px;
      margin-bottom: 15px;
      
      .legend-item {
        display: flex;
        align-items: center;
        gap: 8px;
        
        .legend-color {
          width: 30px;
          height: 4px;
          border-radius: 2px;
          
          &.systolic {
            background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
          }
          
          &.diastolic {
            background: linear-gradient(90deg, #f093fb 0%, #f5576c 100%);
          }
          
          &.compliance {
            background: rgba(103, 194, 58, 0.3);
            border: 1px dashed #67C23A;
          }
          
          &.abnormal {
            width: 12px;
            height: 12px;
            border-radius: 50%;
            background: #F56C6C;
          }
        }
        
        .legend-label {
          font-size: 13px;
          color: #606266;
        }
      }
    }
    
    .threshold-info {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 8px;
      padding: 10px;
      background: #f5f7fa;
      border-radius: 4px;
      font-size: 12px;
      color: #909399;
      
      .el-icon {
        color: #409EFF;
      }
    }
  }
}

// 响应式设计
@media (max-width: 768px) {
  .blood-pressure-chart {
    .control-panel {
      .panel-content {
        flex-direction: column;
        align-items: stretch;
        
        .view-switcher {
          width: 100%;
          
          :deep(.el-radio-group) {
            display: flex;
            width: 100%;
          }
          
          :deep(.el-radio-button) {
            flex: 1;
          }
        }
        
        .action-buttons {
          width: 100%;
          justify-content: space-between;
          
          .el-button {
            flex: 1;
            margin: 0 5px;
            
            &:first-child {
              margin-left: 0;
            }
            
            &:last-child {
              margin-right: 0;
            }
          }
        }
      }
    }
    
    .compliance-card {
      .compliance-stats {
        .stat-item {
          min-width: 80px;
          
          .stat-value {
            font-size: 24px;
          }
        }
      }
    }
    
    .legend-card {
      .legend-content {
        gap: 15px;
        
        .legend-item {
          .legend-label {
            font-size: 12px;
          }
        }
      }
    }
  }
}
</style>

import { ref, computed, watch } from 'vue'

export interface WidgetConfig {
  id: string
  type: WidgetType
  title: string
  x: number
  y: number
  width: number
  height: number
  visible: boolean
  config?: Record<string, any>
}

export type WidgetType =
  | 'patient-list'
  | 'statistics-cards'
  | 'compliance-chart'
  | 'trend-chart'
  | 'guidelines'
  | 'quick-actions'
  | 'recent-activities'

export interface DashboardLayout {
  columns: number
  rowHeight: number
  widgets: WidgetConfig[]
}

const STORAGE_KEY = 'dashboard_layout_'

// 默认布局配置
const defaultLayouts: Record<string, DashboardLayout> = {
  copd: {
    columns: 12,
    rowHeight: 80,
    widgets: [
      { id: 'stats-1', type: 'statistics-cards', title: '患者统计', x: 0, y: 0, width: 12, height: 1, visible: true },
      { id: 'patient-list-1', type: 'patient-list', title: '患者列表', x: 0, y: 1, width: 8, height: 3, visible: true },
      { id: 'compliance-1', type: 'compliance-chart', title: '达标率分析', x: 8, y: 1, width: 4, height: 2, visible: true },
      { id: 'guidelines-1', type: 'guidelines', title: '诊疗指南', x: 8, y: 3, width: 4, height: 1, visible: true },
      { id: 'trend-1', type: 'trend-chart', title: '趋势分析', x: 0, y: 4, width: 12, height: 2, visible: true }
    ]
  },
  osteoporosis: {
    columns: 12,
    rowHeight: 80,
    widgets: [
      { id: 'stats-1', type: 'statistics-cards', title: '患者统计', x: 0, y: 0, width: 12, height: 1, visible: true },
      { id: 'patient-list-1', type: 'patient-list', title: '患者列表', x: 0, y: 1, width: 8, height: 3, visible: true },
      { id: 'compliance-1', type: 'compliance-chart', title: '骨密度达标率', x: 8, y: 1, width: 4, height: 2, visible: true },
      { id: 'guidelines-1', type: 'guidelines', title: '诊疗指南', x: 8, y: 3, width: 4, height: 1, visible: true },
      { id: 'trend-1', type: 'trend-chart', title: '趋势分析', x: 0, y: 4, width: 12, height: 2, visible: true }
    ]
  }
}

// 获取所有疾病的默认布局
export function getDefaultLayout(diseaseType: string): DashboardLayout {
  return defaultLayouts[diseaseType] || defaultLayouts.copd
}

export function useDashboardLayout(diseaseType: string) {
  const layout = ref<DashboardLayout>(getDefaultLayout(diseaseType))
  const isEditing = ref(false)
  const draggingWidget = ref<WidgetConfig | null>(null)

  // 从 localStorage 加载布局
  const loadLayout = () => {
    try {
      const stored = localStorage.getItem(STORAGE_KEY + diseaseType)
      if (stored) {
        layout.value = JSON.parse(stored)
      }
    } catch (e) {
      console.error('Failed to load dashboard layout:', e)
    }
  }

  // 保存布局到 localStorage
  const saveLayout = () => {
    try {
      localStorage.setItem(STORAGE_KEY + diseaseType, JSON.stringify(layout.value))
    } catch (e) {
      console.error('Failed to save dashboard layout:', e)
    }
  }

  // 重置为默认布局
  const resetLayout = () => {
    layout.value = getDefaultLayout(diseaseType)
    saveLayout()
  }

  // 更新 widget 位置
  const updateWidgetPosition = (widgetId: string, x: number, y: number) => {
    const widget = layout.value.widgets.find(w => w.id === widgetId)
    if (widget) {
      widget.x = x
      widget.y = y
      saveLayout()
    }
  }

  // 更新 widget 大小
  const updateWidgetSize = (widgetId: string, width: number, height: number) => {
    const widget = layout.value.widgets.find(w => w.id === widgetId)
    if (widget) {
      widget.width = width
      widget.height = height
      saveLayout()
    }
  }

  // 切换 widget 可见性
  const toggleWidgetVisibility = (widgetId: string) => {
    const widget = layout.value.widgets.find(w => w.id === widgetId)
    if (widget) {
      widget.visible = !widget.visible
      saveLayout()
    }
  }

  // 添加 widget
  const addWidget = (type: WidgetType, title: string) => {
    const newWidget: WidgetConfig = {
      id: `${type}-${Date.now()}`,
      type,
      title,
      x: 0,
      y: layout.value.widgets.length,
      width: 4,
      height: 2,
      visible: true
    }
    layout.value.widgets.push(newWidget)
    saveLayout()
    return newWidget
  }

  // 删除 widget
  const removeWidget = (widgetId: string) => {
    const index = layout.value.widgets.findIndex(w => w.id === widgetId)
    if (index > -1) {
      layout.value.widgets.splice(index, 1)
      saveLayout()
    }
  }

  // 移动 widget
  const moveWidget = (widgetId: string, direction: 'up' | 'down') => {
    const widgets = layout.value.widgets.filter(w => w.visible)
    const index = widgets.findIndex(w => w.id === widgetId)
    if (index === -1) return

    const widget = widgets[index]
    const swapIndex = direction === 'up' ? index - 1 : index + 1
    if (swapIndex < 0 || swapIndex >= widgets.length) return

    const swapWidget = widgets[swapIndex]
    const tempY = widget.y
    widget.y = swapWidget.y
    swapWidget.y = tempY

    saveLayout()
  }

  // 可见的 widgets
  const visibleWidgets = computed(() => {
    return layout.value.widgets
      .filter(w => w.visible)
      .sort((a, b) => a.y - b.y || a.x - b.x)
  })

  // 自动保存布局变更
  watch(layout, () => {
    saveLayout()
  }, { deep: true })

  // 初始化时加载布局
  loadLayout()

  return {
    layout,
    isEditing,
    draggingWidget,
    visibleWidgets,
    loadLayout,
    saveLayout,
    resetLayout,
    updateWidgetPosition,
    updateWidgetSize,
    toggleWidgetVisibility,
    addWidget,
    removeWidget,
    moveWidget
  }
}

// Widget 类型配置
export const widgetTypeConfig: Record<WidgetType, { name: string; icon: string; defaultWidth: number; defaultHeight: number }> = {
  'patient-list': { name: '患者列表', icon: 'User', defaultWidth: 8, defaultHeight: 3 },
  'statistics-cards': { name: '统计卡片', icon: 'DataAnalysis', defaultWidth: 12, defaultHeight: 1 },
  'compliance-chart': { name: '达标率图表', icon: 'PieChart', defaultWidth: 4, defaultHeight: 2 },
  'trend-chart': { name: '趋势图表', icon: 'TrendCharts', defaultWidth: 12, defaultHeight: 2 },
  'guidelines': { name: '诊疗指南', icon: 'Document', defaultWidth: 4, defaultHeight: 1 },
  'quick-actions': { name: '快捷操作', icon: 'Operation', defaultWidth: 4, defaultHeight: 1 },
  'recent-activities': { name: '最近活动', icon: 'Clock', defaultWidth: 4, defaultHeight: 2 }
}

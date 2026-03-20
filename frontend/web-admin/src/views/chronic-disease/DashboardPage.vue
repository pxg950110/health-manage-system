<template>
  <div class="chronic-disease-dashboard" :style="{ '--disease-color': `var(--${diseaseColorVar})` }">
    <!-- 顶部工具栏 -->
    <div class="dashboard-toolbar">
      <div class="toolbar-left">
        <el-button @click="goBack" text>
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
        <div class="disease-title">
          <div class="disease-icon" :style="{ background: `var(--${diseaseGradientVar})` }">
            <el-icon :size="24"><component :is="diseaseIcon" /></el-icon>
          </div>
          <div class="disease-info">
            <h1>{{ diseaseTitle }}</h1>
            <p>{{ diseaseDescription }}</p>
          </div>
        </div>
      </div>
      <div class="toolbar-right">
        <el-button @click="toggleEditMode" :type="isEditing ? 'primary' : 'default'">
          <el-icon><Setting /></el-icon>
          {{ isEditing ? '完成编辑' : '自定义布局' }}
        </el-button>
        <el-button v-if="isEditing" @click="resetLayout">
          <el-icon><RefreshRight /></el-icon>
          重置布局
        </el-button>
      </div>
    </div>

    <!-- 患者选择器 -->
    <div class="patient-selector-bar">
      <PatientSelector />
    </div>

    <!-- 编辑模式面板 -->
    <Transition name="slide">
      <div v-if="isEditing" class="edit-panel">
        <div class="edit-panel-header">
          <span>组件配置</span>
          <el-button text size="small" @click="isEditing = false">
            <el-icon><Close /></el-icon>
          </el-button>
        </div>
        <div class="widget-list">
          <div
            v-for="widget in layout.widgets"
            :key="widget.id"
            class="widget-item"
            :class="{ disabled: !widget.visible }"
          >
            <el-checkbox
              :model-value="widget.visible"
              @change="toggleWidgetVisibility(widget.id)"
            >
              {{ widget.title }}
            </el-checkbox>
            <div class="widget-actions">
              <el-button
                v-if="widget.visible"
                size="small"
                text
                @click="moveWidget(widget.id, 'up')"
                :disabled="isFirstWidget(widget)"
              >
                <el-icon><Top /></el-icon>
              </el-button>
              <el-button
                v-if="widget.visible"
                size="small"
                text
                @click="moveWidget(widget.id, 'down')"
                :disabled="isLastWidget(widget)"
              >
                <el-icon><Bottom /></el-icon>
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </Transition>

    <!-- Widget 网格布局 -->
    <div class="dashboard-grid" :class="{ editing: isEditing }">
      <template v-for="widget in visibleWidgets" :key="widget.id">
        <div
          class="widget-wrapper"
          :style="getWidgetStyle(widget)"
          :class="{ dragging: draggingWidget?.id === widget.id }"
          @mousedown="startDrag($event, widget)"
        >
          <div class="widget-container">
            <div class="widget-header">
              <span class="widget-title">{{ widget.title }}</span>
              <div v-if="isEditing" class="widget-edit-actions">
                <el-button size="small" text @click="removeWidget(widget.id)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
            </div>
            <div class="widget-body">
              <component
                :is="getWidgetComponent(widget.type)"
                :disease-type="diseaseType"
                :config="widget.config"
                @select-patient="handleSelectPatient"
                @view-detail="handleViewDetail"
              />
            </div>
          </div>
        </div>
      </template>
    </div>

    <!-- 添加组件按钮 (编辑模式) -->
    <div v-if="isEditing" class="add-widget-fab">
      <el-dropdown trigger="click" @command="handleAddWidget">
        <el-button type="primary" circle size="large">
          <el-icon :size="24"><Plus /></el-icon>
        </el-button>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item
              v-for="(config, type) in widgetTypeConfig"
              :key="type"
              :command="type"
            >
              <el-icon><component :is="config.icon" /></el-icon>
              {{ config.name }}
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, markRaw } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  ArrowLeft, Setting, RefreshRight, Close, Top, Bottom, Delete, Plus,
  User, DataAnalysis, PieChart, TrendCharts, Document, Operation, Clock
} from '@element-plus/icons-vue'
import PatientSelector from '@/components/PatientSelector.vue'
import StatisticsCardsWidget from './widgets/StatisticsCardsWidget.vue'
import PatientListWidget from './widgets/PatientListWidget.vue'
import ComplianceChartWidget from './widgets/ComplianceChartWidget.vue'
import TrendChartWidget from './widgets/TrendChartWidget.vue'
import GuidelinesWidget from './widgets/GuidelinesWidget.vue'
import {
  useDashboardLayout,
  widgetTypeConfig,
  type WidgetConfig,
  type WidgetType
} from '@/composables/useDashboardLayout'

// 疾病配置
const diseaseConfigs: Record<string, {
  title: string
  description: string
  icon: any
  colorVar: string
  gradientVar: string
}> = {
  copd: {
    title: '慢阻肺管理',
    description: '慢性阻塞性肺疾病专项管理系统',
    icon: markRaw(User),
    colorVar: 'disease-copd',
    gradientVar: 'disease-copd-gradient'
  },
  osteoporosis: {
    title: '骨质疏松管理',
    description: '骨质疏松症专项管理系统',
    icon: markRaw(User),
    colorVar: 'disease-osteoporosis',
    gradientVar: 'disease-osteoporosis-gradient'
  },
  stroke: {
    title: '脑卒中管理',
    description: '脑血管疾病专项管理系统',
    icon: markRaw(User),
    colorVar: 'disease-stroke',
    gradientVar: 'disease-stroke-gradient'
  }
}

const router = useRouter()
const route = useRoute()

// 从路由获取疾病类型
const diseaseType = computed(() => {
  const path = route.path.split('/')
  return path[2] || 'copd'
})

const diseaseConfig = computed(() => diseaseConfigs[diseaseType.value] || diseaseConfigs.copd)

const diseaseTitle = computed(() => diseaseConfig.value.title)
const diseaseDescription = computed(() => diseaseConfig.value.description)
const diseaseIcon = computed(() => diseaseConfig.value.icon)
const diseaseColorVar = computed(() => diseaseConfig.value.colorVar)
const diseaseGradientVar = computed(() => diseaseConfig.value.gradientVar)

// Dashboard 布局管理
const {
  layout,
  isEditing,
  draggingWidget,
  visibleWidgets,
  toggleWidgetVisibility,
  addWidget,
  removeWidget,
  moveWidget,
  resetLayout
} = useDashboardLayout(diseaseType.value)

// 组件映射
const widgetComponents: Record<WidgetType, any> = {
  'statistics-cards': markRaw(StatisticsCardsWidget),
  'patient-list': markRaw(PatientListWidget),
  'compliance-chart': markRaw(ComplianceChartWidget),
  'trend-chart': markRaw(TrendChartWidget),
  'guidelines': markRaw(GuidelinesWidget),
  'quick-actions': markRaw(StatisticsCardsWidget), // TODO: Create dedicated component
  'recent-activities': markRaw(StatisticsCardsWidget) // TODO: Create dedicated component
}

const getWidgetComponent = (type: WidgetType) => widgetComponents[type]

const getWidgetStyle = (widget: WidgetConfig) => ({
  gridColumn: `span ${widget.width}`,
  gridRow: `span ${widget.height}`,
  minHeight: `${widget.height * 80}px`
})

const toggleEditMode = () => {
  isEditing.value = !isEditing.value
}

const startDrag = (event: MouseEvent, widget: WidgetConfig) => {
  if (!isEditing.value) return
  draggingWidget.value = widget
  // TODO: Implement drag and drop
}

const isFirstWidget = (widget: WidgetConfig) => {
  const visible = visibleWidgets.value
  return visible.length > 0 && visible[0].id === widget.id
}

const isLastWidget = (widget: WidgetConfig) => {
  const visible = visibleWidgets.value
  return visible.length > 0 && visible[visible.length - 1].id === widget.id
}

const handleAddWidget = (type: WidgetType) => {
  const config = widgetTypeConfig[type]
  addWidget(type, config.name)
}

const handleSelectPatient = (patient: any) => {
  console.log('Selected patient:', patient)
}

const handleViewDetail = (patient: any) => {
  router.push(`/chronic-disease/${diseaseType.value}/patient/${patient.id}`)
}

const goBack = () => {
  router.push('/chronic-disease-cards')
}

onMounted(() => {
  // Load dashboard data
})
</script>

<style scoped lang="scss">
.chronic-disease-dashboard {
  --disease-color: var(--disease-copd);
  min-height: 100%;
  display: flex;
  flex-direction: column;
}

.dashboard-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 0;
  margin-bottom: 16px;
}

.toolbar-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.disease-title {
  display: flex;
  align-items: center;
  gap: 16px;
}

.disease-icon {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.disease-info {
  h1 {
    margin: 0 0 4px 0;
    font-size: 20px;
    font-weight: 600;
    color: var(--color-text-primary);
  }

  p {
    margin: 0;
    font-size: 13px;
    color: var(--color-text-secondary);
  }
}

.toolbar-right {
  display: flex;
  gap: 8px;
}

.patient-selector-bar {
  margin-bottom: 20px;
}

.edit-panel {
  background: var(--color-bg-elevated);
  border: 1px solid var(--color-border-light);
  border-radius: var(--radius-lg);
  margin-bottom: 20px;
  overflow: hidden;
}

.edit-panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  border-bottom: 1px solid var(--color-border-light);
  font-weight: 600;
  color: var(--color-text-primary);
}

.widget-list {
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.widget-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 12px;
  background: var(--color-bg-secondary);
  border-radius: var(--radius-md);

  &.disabled {
    opacity: 0.5;
  }
}

.widget-actions {
  display: flex;
  gap: 4px;
}

.dashboard-grid {
  display: grid;
  grid-template-columns: repeat(12, 1fr);
  gap: 16px;
  flex: 1;

  &.editing {
    .widget-wrapper {
      cursor: move;
      border: 2px dashed transparent;
      transition: border-color 0.2s;

      &:hover {
        border-color: var(--disease-color);
      }
    }
  }
}

.widget-wrapper {
  transition: all var(--transition-base);

  &.dragging {
    opacity: 0.5;
    transform: scale(0.98);
  }
}

.widget-container {
  background: var(--color-bg-elevated);
  border: 1px solid var(--color-border-light);
  border-radius: var(--radius-lg);
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.widget-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  border-bottom: 1px solid var(--color-border-light);
  flex-shrink: 0;
}

.widget-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.widget-body {
  flex: 1;
  overflow: auto;
  padding: 16px;
}

.add-widget-fab {
  position: fixed;
  right: 24px;
  bottom: 24px;
  z-index: 100;
}

/* 过渡动画 */
.slide-enter-active,
.slide-leave-active {
  transition: all 0.3s ease;
}

.slide-enter-from,
.slide-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}
</style>

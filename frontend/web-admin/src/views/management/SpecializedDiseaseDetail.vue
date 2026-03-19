<template>
  <div class="specialized-disease-detail" v-loading="loading">
    <!-- 页面操作按钮 -->
    <PageActions class="page-actions-top">
      <el-button @click="handleBack">
        <el-icon><ArrowLeft /></el-icon>
        {{ $t('common.back') }}
      </el-button>
      <el-button type="primary" @click="handleRefresh">
        <el-icon><Refresh /></el-icon>
        {{ $t('common.refresh') }}
      </el-button>
    </PageActions>

    <!-- 疾病信息卡片 -->
    <el-card shadow="never" class="disease-info-card" v-if="diseaseInfo">
      <div class="disease-header">
        <div class="disease-icon" :style="{ background: getDiseaseGradient(diseaseInfo.code) }">
          <span class="emoji">{{ getDiseaseEmoji(diseaseInfo.code) }}</span>
        </div>
        <div class="disease-details">
          <h2 class="disease-name">{{ diseaseInfo.name }}</h2>
          <div class="disease-meta">
            <el-tag type="info" size="small">{{ diseaseInfo.code }}</el-tag>
            <el-tag v-if="diseaseInfo.icdCode" size="small">ICD: {{ diseaseInfo.icdCode }}</el-tag>
          </div>
          <p class="disease-description" v-if="diseaseInfo.description">{{ diseaseInfo.description }}</p>
        </div>
      </div>
    </el-card>

    <!-- 组件展示区域 -->
    <div class="components-container" v-if="!loading">
      <!-- 无组件时的提示 -->
      <el-empty
        v-if="!hasComponents"
        :description="$t('specializedDisease.noComponents')"
      />

      <!-- 使用Tabs组织组件 -->
      <el-tabs v-else v-model="activeTab" class="component-tabs" type="border-card">
        <!-- 通用组件Tab -->
        <el-tab-pane
          v-if="commonComponents.length > 0"
          name="common"
          :label="`${$t('specializedDisease.commonComponents')} (${commonComponents.length})`"
        >
          <div class="component-grid">
            <div
              v-for="comp in commonComponents"
              :key="comp.component_code"
              class="component-wrapper"
            >
              <el-card shadow="hover" class="component-card">
                <template #header>
                  <div class="card-header">
                    <div class="header-left">
                      <el-icon v-if="comp.icon" class="component-icon">
                        <component :is="comp.icon" />
                      </el-icon>
                      <span class="component-title">{{ comp.component_name }}</span>
                    </div>
                    <el-tag size="small" type="info">{{ $t('specializedDisease.common') }}</el-tag>
                  </div>
                </template>
                <!-- 动态组件加载 -->
                <component
                  :is="comp.component"
                  v-bind="comp.props"
                  :disease-code="diseaseCode"
                  :disease-info="diseaseInfo"
                />
              </el-card>
            </div>
          </div>
        </el-tab-pane>

        <!-- 专病组件Tab -->
        <el-tab-pane
          v-if="specializedComponents.length > 0"
          name="specialized"
          :label="`${$t('specializedDisease.specializedComponents')} (${specializedComponents.length})`"
        >
          <div class="component-grid">
            <div
              v-for="comp in specializedComponents"
              :key="comp.component_code"
              class="component-wrapper"
            >
              <el-card shadow="hover" class="component-card">
                <template #header>
                  <div class="card-header">
                    <div class="header-left">
                      <el-icon v-if="comp.icon" class="component-icon">
                        <component :is="comp.icon" />
                      </el-icon>
                      <span class="component-title">{{ comp.component_name }}</span>
                    </div>
                    <el-tag size="small" type="primary">{{ $t('specializedDisease.specialized') }}</el-tag>
                  </div>
                </template>
                <div v-if="comp.description" class="component-description">
                  {{ comp.description }}
                </div>
                <!-- 动态组件加载 -->
                <component
                  :is="comp.component"
                  v-bind="comp.props"
                  :disease-code="diseaseCode"
                  :disease-info="diseaseInfo"
                />
              </el-card>
            </div>
          </div>
        </el-tab-pane>

        <!-- 组合组件Tab -->
        <el-tab-pane
          v-if="compositeComponents.length > 0"
          name="composite"
          :label="`${$t('specializedDisease.compositeComponents')} (${compositeComponents.length})`"
        >
          <div class="component-grid">
            <div
              v-for="comp in compositeComponents"
              :key="comp.component_code"
              class="component-wrapper"
            >
              <el-card shadow="hover" class="component-card">
                <template #header>
                  <div class="card-header">
                    <div class="header-left">
                      <el-icon v-if="comp.icon" class="component-icon">
                        <component :is="comp.icon" />
                      </el-icon>
                      <span class="component-title">{{ comp.component_name }}</span>
                    </div>
                    <el-tag size="small" type="warning">{{ $t('specializedDisease.composite') }}</el-tag>
                  </div>
                </template>
                <div v-if="comp.description" class="component-description">
                  {{ comp.description }}
                </div>
                <!-- 动态组件加载 -->
                <component
                  :is="comp.component"
                  v-bind="comp.props"
                  :disease-code="diseaseCode"
                  :disease-info="diseaseInfo"
                />
              </el-card>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import {
  ArrowLeft,
  Refresh,
  Document,
  TrendCharts,
  Calendar,
  DataAnalysis
} from '@element-plus/icons-vue'
import PageActions from '@/components/common/PageActions.vue'
import {
  getDiseaseComponents,
  type ComponentConfig,
  ComponentType
} from '@/components/specialized/register'

const { t } = useI18n()
const route = useRoute()
const router = useRouter()

// 状态
const loading = ref(false)
const activeTab = ref('common')
const diseaseCode = ref('')
const diseaseInfo = ref<any>(null)

// 疾病类型颜色配置
const diseaseGradients: Record<string, string> = {
  DIABETES: 'linear-gradient(135deg, #E74C3C 0%, #C0392B 100%)',
  HYPERTENSION: 'linear-gradient(135deg, #3498DB 0%, #2980B9 100%)',
  CHD: 'linear-gradient(135deg, #9B59B6 0%, #8E44AD 100%)',
  STROKE: 'linear-gradient(135deg, #1ABC9C 0%, #16A085 100%)',
  COPD: 'linear-gradient(135deg, #F39C12 0%, #E67E22 100%)'
}

// 疾病类型emoji配置
const diseaseEmojis: Record<string, string> = {
  DIABETES: '🩺',
  HYPERTENSION: '💓',
  CHD: '❤️',
  STROKE: '🧠',
  COPD: '🫁'
}

// 计算属性：获取所有相关组件
const allComponents = computed<ComponentConfig[]>(() => {
  if (!diseaseCode.value) return []
  return getDiseaseComponents(diseaseCode.value)
})

// 计算属性：通用组件
const commonComponents = computed<ComponentConfig[]>(() => {
  return allComponents.value.filter(c => c.type === ComponentType.COMMON)
})

// 计算属性：专病组件
const specializedComponents = computed<ComponentConfig[]>(() => {
  return allComponents.value.filter(c => c.type === ComponentType.SPECIALIZED)
})

// 计算属性：组合组件
const compositeComponents = computed<ComponentConfig[]>(() => {
  return allComponents.value.filter(c => c.type === ComponentType.COMPOSITE)
})

// 计算属性：是否有组件
const hasComponents = computed(() => {
  return allComponents.value.length > 0
})

// 获取疾病渐变色
function getDiseaseGradient(code: string) {
  return diseaseGradients[code] || 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
}

// 获取疾病emoji
function getDiseaseEmoji(code: string) {
  return diseaseEmojis[code] || '🏥'
}

// 处理返回
function handleBack() {
  router.back()
}

// 处理刷新
function handleRefresh() {
  loadDiseaseInfo()
  ElMessage.success(t('common.refreshSuccess'))
}

// 加载疾病信息（模拟数据，实际应从API获取）
async function loadDiseaseInfo() {
  loading.value = true
  try {
    // TODO: 实际项目中应调用API获取疾病信息
    // const response = await specialDiseaseTypeApi.getByCode(diseaseCode.value)
    // diseaseInfo.value = response.data

    // 模拟数据
    diseaseInfo.value = {
      code: diseaseCode.value,
      name: t('specializedDisease.diseaseName'),
      icdCode: getICDCode(diseaseCode.value),
      description: t('specializedDisease.diseaseDescription')
    }
  } catch (error) {
    console.error('加载疾病信息失败:', error)
    ElMessage.error(t('specializedDisease.loadFailed'))
  } finally {
    loading.value = false
  }
}

// 根据疾病代码获取ICD代码（模拟）
function getICDCode(code: string): string {
  const map: Record<string, string> = {
    DIABETES: 'E11',
    HYPERTENSION: 'I10',
    CHD: 'I25',
    STROKE: 'I63',
    COPD: 'J44'
  }
  return map[code] || ''
}

// 组件挂载
onMounted(() => {
  // 从路由参数获取疾病代码
  diseaseCode.value = (route.params.code as string) || (route.query.code as string) || ''

  if (!diseaseCode.value) {
    ElMessage.error(t('specializedDisease.missingDiseaseCode'))
    return
  }

  // 设置默认激活的tab
  if (specializedComponents.value.length > 0) {
    activeTab.value = 'specialized'
  }

  // 加载疾病信息
  loadDiseaseInfo()

  // 打印调试信息
  console.log('[SpecializedDiseaseDetail] 疾病代码:', diseaseCode.value)
  console.log('[SpecializedDiseaseDetail] 组件总数:', allComponents.value.length)
  console.log('[SpecializedDiseaseDetail] 通用组件:', commonComponents.value.length)
  console.log('[SpecializedDiseaseDetail] 专病组件:', specializedComponents.value.length)
  console.log('[SpecializedDiseaseDetail] 组合组件:', compositeComponents.value.length)
})
</script>

<style scoped lang="scss">
.specialized-disease-detail {
  padding: 20px;
  background: #f5f7fa;
  min-height: 100vh;
}

.page-actions-top {
  margin-bottom: 20px;
}

.disease-info-card {
  margin-bottom: 20px;
}

.disease-header {
  display: flex;
  align-items: flex-start;
  gap: 20px;
}

.disease-icon {
  width: 80px;
  height: 80px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.disease-icon .emoji {
  font-size: 36px;
}

.disease-details {
  flex: 1;
}

.disease-name {
  margin: 0 0 12px 0;
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.disease-meta {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.disease-description {
  margin: 0;
  color: #606266;
  font-size: 14px;
  line-height: 1.6;
}

.components-container {
  min-height: 200px;
}

.component-tabs {
  :deep(.el-tabs__content) {
    padding: 20px;
  }
}

.component-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
  gap: 20px;
}

.component-wrapper {
  display: flex;
}

.component-card {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.component-card :deep(.el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.component-icon {
  font-size: 18px;
  color: #409eff;
}

.component-title {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.component-description {
  margin-bottom: 16px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 4px;
  color: #606266;
  font-size: 13px;
  line-height: 1.5;
}
</style>

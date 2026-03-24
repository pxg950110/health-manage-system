<template>
  <div class="drug-interaction-checker">
    <div class="checker-header">
      <h3>{{ title }}</h3>
      <div class="header-actions">
        <el-button type="primary" size="small" @click="handleAddDrug">
          <el-icon><Plus /></el-icon>
          添加药物
        </el-button>
        <el-button type="warning" size="small" @click="handleCheckInteractions" :loading="checking">
          <el-icon><Warning /></el-icon>
          检测冲突
        </el-button>
        <el-button size="small" @click="handleRefresh">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
    </div>

    <!-- 用药概览统计 -->
    <el-row :gutter="16" class="overview-row">
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <el-icon class="stat-icon" color="#409eff"><DocumentCopy /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ drugList.length }}</div>
              <div class="stat-label">当前用药</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <el-icon class="stat-icon" color="#f56c6c"><WarningFilled /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ severeInteractions }}</div>
              <div class="stat-label">严重冲突</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <el-icon class="stat-icon" color="#e6a23c"><Warning /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ moderateInteractions }}</div>
              <div class="stat-label">中度冲突</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <el-icon class="stat-icon" color="#67c23a"><InfoFilled /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ mildInteractions }}</div>
              <div class="stat-label">轻微冲突</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 当前用药列表 -->
    <el-card class="drug-list-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><FirstAidKit /></el-icon>
            当前用药列表
          </span>
          <el-tag type="info" size="small">共 {{ drugList.length }} 种药物</el-tag>
        </div>
      </template>

      <!-- 药物分类筛选 -->
      <div class="filter-bar">
        <el-radio-group v-model="selectedCategory" size="small">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button label="antihypertensive">降压药</el-radio-button>
          <el-radio-button label="antidiabetic">降糖药</el-radio-button>
          <el-radio-button label="anticoagulant">抗凝药</el-radio-button>
          <el-radio-button label="lipid">调脂药</el-radio-button>
          <el-radio-button label="antiplatelet">抗血小板药</el-radio-button>
          <el-radio-button label="other">其他</el-radio-button>
        </el-radio-group>
      </div>

      <el-table :data="filteredDrugList" stripe size="small" style="width: 100%">
        <el-table-column prop="name" label="药物名称" min-width="150">
          <template #default="{ row }">
            <div class="drug-name-cell">
              <el-icon :style="{ color: getCategoryColor(row.category) }">
                <component :is="getCategoryIcon(row.category)" />
              </el-icon>
              <span>{{ row.name }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="genericName" label="通用名" width="120" />
        <el-table-column prop="category" label="分类" width="100">
          <template #default="{ row }">
            <el-tag :type="getCategoryTagType(row.category)" size="small">
              {{ getCategoryLabel(row.category) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="dosage" label="剂量" width="100" />
        <el-table-column prop="frequency" label="频次" width="100" />
        <el-table-column prop="route" label="途径" width="80" />
        <el-table-column prop="prescriber" label="开方医生" width="100" />
        <el-table-column prop="startDate" label="开始日期" width="110" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEditDrug(row)">
              编辑
            </el-button>
            <el-button type="danger" link size="small" @click="handleDeleteDrug(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 药物相互作用分析 -->
    <el-card class="interaction-card" shadow="hover" v-if="interactions.length > 0">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><Connection /></el-icon>
            药物相互作用分析
          </span>
          <el-tag :type="getInteractionSummaryType()" size="small">
            检测到 {{ interactions.length }} 项相互作用
          </el-tag>
        </div>
      </template>

      <!-- 相互作用等级分布图 -->
      <div class="interaction-chart-container" ref="interactionChartRef"></div>

      <!-- 相互作用详情列表 -->
      <div class="interaction-list">
        <div
          class="interaction-item"
          v-for="interaction in interactions"
          :key="interaction.id"
          :class="'level-' + interaction.severity"
        >
          <div class="interaction-header">
            <div class="drugs-involved">
              <el-tag size="small" effect="plain">{{ interaction.drug1 }}</el-tag>
              <el-icon class="interaction-arrow"><Sort /></el-icon>
              <el-tag size="small" effect="plain">{{ interaction.drug2 }}</el-tag>
            </div>
            <el-tag :type="getSeverityType(interaction.severity)" size="small">
              {{ getSeverityLabel(interaction.severity) }}相互作用
            </el-tag>
          </div>
          <div class="interaction-body">
            <div class="interaction-mechanism">
              <span class="label">作用机制:</span>
              <span class="content">{{ interaction.mechanism }}</span>
            </div>
            <div class="interaction-effects">
              <span class="label">临床影响:</span>
              <span class="content">{{ interaction.effects }}</span>
            </div>
            <div class="interaction-recommendation">
              <span class="label">临床建议:</span>
              <span class="content recommendation">{{ interaction.recommendation }}</span>
            </div>
          </div>
          <div class="interaction-evidence">
            <el-tag size="small" effect="plain" type="info">
              证据等级: {{ interaction.evidenceLevel }}
            </el-tag>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 用药优化建议 -->
    <el-card class="optimization-card" shadow="hover" v-if="optimizations.length > 0">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><Opportunity /></el-icon>
            用药优化建议
          </span>
        </div>
      </template>

      <el-tabs v-model="activeOptimizationTab">
        <el-tab-pane label="重复用药" name="duplicate">
          <div class="optimization-section" v-if="duplicateDrugs.length > 0">
            <div class="optimization-item" v-for="item in duplicateDrugs" :key="item.id">
              <div class="optimization-icon warning">
                <el-icon><WarningFilled /></el-icon>
              </div>
              <div class="optimization-content">
                <div class="optimization-title">{{ item.title }}</div>
                <div class="optimization-desc">{{ item.description }}</div>
                <div class="optimization-drugs">
                  <el-tag v-for="drug in item.drugs" :key="drug" size="small" effect="plain">
                    {{ drug }}
                  </el-tag>
                </div>
                <div class="optimization-suggestion">
                  <el-icon><InfoFilled /></el-icon>
                  {{ item.suggestion }}
                </div>
              </div>
            </div>
          </div>
          <el-empty v-else description="未检测到重复用药" :image-size="80" />
        </el-tab-pane>

        <el-tab-pane label="剂量优化" name="dosage">
          <div class="optimization-section" v-if="dosageOptimizations.length > 0">
            <div class="optimization-item" v-for="item in dosageOptimizations" :key="item.id">
              <div class="optimization-icon info">
                <el-icon><Edit /></el-icon>
              </div>
              <div class="optimization-content">
                <div class="optimization-title">{{ item.drugName }}</div>
                <div class="optimization-desc">
                  当前剂量: {{ item.currentDosage }} | 建议剂量: {{ item.suggestedDosage }}
                </div>
                <div class="optimization-reason">{{ item.reason }}</div>
                <div class="optimization-suggestion">
                  <el-icon><InfoFilled /></el-icon>
                  {{ item.suggestion }}
                </div>
              </div>
            </div>
          </div>
          <el-empty v-else description="暂无剂量优化建议" :image-size="80" />
        </el-tab-pane>

        <el-tab-pane label="替代药物" name="alternative">
          <div class="optimization-section" v-if="alternativeDrugs.length > 0">
            <div class="optimization-item" v-for="item in alternativeDrugs" :key="item.id">
              <div class="optimization-icon success">
                <el-icon><RefreshRight /></el-icon>
              </div>
              <div class="optimization-content">
                <div class="optimization-title">{{ item.currentDrug }}</div>
                <div class="optimization-desc">{{ item.reason }}</div>
                <div class="alternative-options">
                  <span class="label">替代方案:</span>
                  <el-tag
                    v-for="alt in item.alternatives"
                    :key="alt.name"
                    size="small"
                    type="success"
                    effect="plain"
                  >
                    {{ alt.name }} ({{ alt.benefit }})
                  </el-tag>
                </div>
              </div>
            </div>
          </div>
          <el-empty v-else description="暂无替代药物建议" :image-size="80" />
        </el-tab-pane>

        <el-tab-pane label="用药时间" name="timing">
          <div class="optimization-section" v-if="timingOptimizations.length > 0">
            <div class="optimization-item" v-for="item in timingOptimizations" :key="item.id">
              <div class="optimization-icon primary">
                <el-icon><Clock /></el-icon>
              </div>
              <div class="optimization-content">
                <div class="optimization-title">{{ item.drugName }}</div>
                <div class="optimization-desc">
                  当前时间: {{ item.currentTiming }} | 建议时间: {{ item.suggestedTiming }}
                </div>
                <div class="optimization-reason">{{ item.reason }}</div>
                <div class="optimization-suggestion">
                  <el-icon><InfoFilled /></el-icon>
                  {{ item.suggestion }}
                </div>
              </div>
            </div>
          </div>
          <el-empty v-else description="暂无用药时间优化建议" :image-size="80" />
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 安全用药提示 -->
    <el-alert
      v-for="alert in safetyAlerts"
      :key="alert.id"
      :title="alert.title"
      :type="alert.type"
      :description="alert.description"
      show-icon
      :closable="false"
      class="safety-alert"
    />

    <!-- 添加/编辑药物对话框 -->
    <el-dialog
      v-model="showDrugDialog"
      :title="editingDrug ? '编辑药物' : '添加药物'"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form :model="drugForm" :rules="drugRules" ref="drugFormRef" label-width="100px">
        <el-form-item label="药物名称" prop="name">
          <el-autocomplete
            v-model="drugForm.name"
            :fetch-suggestions="searchDrugs"
            placeholder="请输入药物名称"
            style="width: 100%"
            @select="handleDrugSelect"
          />
        </el-form-item>
        <el-form-item label="通用名" prop="genericName">
          <el-input v-model="drugForm.genericName" placeholder="自动填充或手动输入" />
        </el-form-item>
        <el-form-item label="药物分类" prop="category">
          <el-select v-model="drugForm.category" placeholder="请选择分类" style="width: 100%">
            <el-option label="降压药" value="antihypertensive" />
            <el-option label="降糖药" value="antidiabetic" />
            <el-option label="抗凝药" value="anticoagulant" />
            <el-option label="调脂药" value="lipid" />
            <el-option label="抗血小板药" value="antiplatelet" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="剂量" prop="dosage">
              <el-input v-model="drugForm.dosage" placeholder="如: 10mg" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="频次" prop="frequency">
              <el-select v-model="drugForm.frequency" placeholder="请选择" style="width: 100%">
                <el-option label="每日一次" value="QD" />
                <el-option label="每日两次" value="BID" />
                <el-option label="每日三次" value="TID" />
                <el-option label="每周一次" value="QW" />
                <el-option label="必要时" value="PRN" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="给药途径" prop="route">
              <el-select v-model="drugForm.route" placeholder="请选择" style="width: 100%">
                <el-option label="口服" value="PO" />
                <el-option label="静脉注射" value="IV" />
                <el-option label="肌肉注射" value="IM" />
                <el-option label="皮下注射" value="SC" />
                <el-option label="外用" value="TOP" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="开方医生" prop="prescriber">
              <el-input v-model="drugForm.prescriber" placeholder="请输入医生姓名" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker
            v-model="drugForm.startDate"
            type="date"
            placeholder="选择日期"
            style="width: 100%"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="drugForm.notes"
            type="textarea"
            :rows="2"
            placeholder="其他备注信息"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDrugDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSaveDrug" :loading="saving">
          保存
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, nextTick, watch } from 'vue'
import {
  Plus,
  Refresh,
  Warning,
  WarningFilled,
  InfoFilled,
  DocumentCopy,
  FirstAidKit,
  Connection,
  Opportunity,
  Sort,
  Edit,
  Clock,
  RefreshRight,
  TrendCharts,
  Odometer,
  Sunny,
  Lightning
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import * as echarts from 'echarts'
import type { ECharts } from 'echarts'

// Props定义
interface Props {
  diseaseCode?: string
  diseaseInfo?: any
  patientData?: any
  recordId?: number
}

const props = withDefaults(defineProps<Props>(), {
  diseaseCode: '',
  diseaseInfo: null,
  patientData: null,
  recordId: 0
})

// 组件状态
const title = ref('用药冲突检测')
const checking = ref(false)
const saving = ref(false)
const selectedCategory = ref('')
const activeOptimizationTab = ref('duplicate')
const showDrugDialog = ref(false)
const editingDrug = ref<Drug | null>(null)
const drugFormRef = ref<FormInstance>()
const interactionChartRef = ref<HTMLElement>()
let interactionChart: ECharts | null = null

// 药物数据接口
interface Drug {
  id: number
  name: string
  genericName: string
  category: string
  dosage: string
  frequency: string
  route: string
  prescriber: string
  startDate: string
  notes?: string
}

// 相互作用接口
interface DrugInteraction {
  id: number
  drug1: string
  drug2: string
  severity: 'severe' | 'moderate' | 'mild'
  mechanism: string
  effects: string
  recommendation: string
  evidenceLevel: string
}

// 优化建议接口
interface OptimizationItem {
  id: number
  title: string
  description: string
  suggestion: string
  [key: string]: any
}

// 药物列表
const drugList = ref<Drug[]>([
  {
    id: 1,
    name: '氨氯地平',
    genericName: '苯磺酸氨氯地平',
    category: 'antihypertensive',
    dosage: '5mg',
    frequency: 'QD',
    route: 'PO',
    prescriber: '王医生',
    startDate: '2024-01-15'
  },
  {
    id: 2,
    name: '缬沙坦',
    genericName: '缬沙坦胶囊',
    category: 'antihypertensive',
    dosage: '80mg',
    frequency: 'QD',
    route: 'PO',
    prescriber: '王医生',
    startDate: '2024-01-15'
  },
  {
    id: 3,
    name: '二甲双胍',
    genericName: '盐酸二甲双胍片',
    category: 'antidiabetic',
    dosage: '500mg',
    frequency: 'BID',
    route: 'PO',
    prescriber: '李医生',
    startDate: '2023-06-20'
  },
  {
    id: 4,
    name: '阿司匹林',
    genericName: '阿司匹林肠溶片',
    category: 'antiplatelet',
    dosage: '100mg',
    frequency: 'QD',
    route: 'PO',
    prescriber: '张医生',
    startDate: '2023-12-01'
  },
  {
    id: 5,
    name: '阿托伐他汀',
    genericName: '阿托伐他汀钙片',
    category: 'lipid',
    dosage: '20mg',
    frequency: 'QD',
    route: 'PO',
    prescriber: '张医生',
    startDate: '2023-12-01'
  },
  {
    id: 6,
    name: '华法林',
    genericName: '华法林钠片',
    category: 'anticoagulant',
    dosage: '2.5mg',
    frequency: 'QD',
    route: 'PO',
    prescriber: '刘医生',
    startDate: '2024-02-01'
  }
])

// 相互作用列表
const interactions = ref<DrugInteraction[]>([])

// 优化建议
const optimizations = ref<OptimizationItem[]>([])
const duplicateDrugs = ref<OptimizationItem[]>([])
const dosageOptimizations = ref<OptimizationItem[]>([])
const alternativeDrugs = ref<OptimizationItem[]>([])
const timingOptimizations = ref<OptimizationItem[]>([])

// 安全提醒
const safetyAlerts = ref([
  {
    id: 1,
    type: 'warning' as const,
    title: '抗凝药物监测提醒',
    description: '患者正在使用华法林，建议定期监测INR值，注意与其他药物的相互作用'
  },
  {
    id: 2,
    type: 'info' as const,
    title: '用药依从性建议',
    description: '建议使用分药盒管理每日用药，避免漏服或重复用药'
  }
])

// 药物表单
const drugForm = ref({
  name: '',
  genericName: '',
  category: '',
  dosage: '',
  frequency: '',
  route: '',
  prescriber: '',
  startDate: '',
  notes: ''
})

// 表单验证规则
const drugRules: FormRules = {
  name: [{ required: true, message: '请输入药物名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择药物分类', trigger: 'change' }],
  dosage: [{ required: true, message: '请输入剂量', trigger: 'blur' }],
  frequency: [{ required: true, message: '请选择频次', trigger: 'change' }],
  route: [{ required: true, message: '请选择给药途径', trigger: 'change' }]
}

// 计算属性
const filteredDrugList = computed(() => {
  if (!selectedCategory.value) return drugList.value
  return drugList.value.filter(drug => drug.category === selectedCategory.value)
})

const severeInteractions = computed(() => {
  return interactions.value.filter(i => i.severity === 'severe').length
})

const moderateInteractions = computed(() => {
  return interactions.value.filter(i => i.severity === 'moderate').length
})

const mildInteractions = computed(() => {
  return interactions.value.filter(i => i.severity === 'mild').length
})

// 药物分类相关函数
function getCategoryLabel(category: string): string {
  const labels: Record<string, string> = {
    antihypertensive: '降压药',
    antidiabetic: '降糖药',
    anticoagulant: '抗凝药',
    lipid: '调脂药',
    antiplatelet: '抗血小板药',
    other: '其他'
  }
  return labels[category] || '未知'
}

function getCategoryTagType(category: string): string {
  const types: Record<string, string> = {
    antihypertensive: 'danger',
    antidiabetic: 'warning',
    anticoagulant: 'danger',
    lipid: 'primary',
    antiplatelet: 'success',
    other: 'info'
  }
  return types[category] || 'info'
}

function getCategoryColor(category: string): string {
  const colors: Record<string, string> = {
    antihypertensive: '#f56c6c',
    antidiabetic: '#e6a23c',
    anticoagulant: '#f56c6c',
    lipid: '#409eff',
    antiplatelet: '#67c23a',
    other: '#909399'
  }
  return colors[category] || '#909399'
}

function getCategoryIcon(category: string) {
  const icons: Record<string, any> = {
    antihypertensive: TrendCharts,
    antidiabetic: Odometer,
    anticoagulant: WarningFilled,
    lipid: Sunny,
    antiplatelet: Lightning,
    other: FirstAidKit
  }
  return icons[category] || FirstAidKit
}

// 相互作用等级函数
function getSeverityType(severity: string): string {
  const types: Record<string, string> = {
    severe: 'danger',
    moderate: 'warning',
    mild: 'info'
  }
  return types[severity] || 'info'
}

function getSeverityLabel(severity: string): string {
  const labels: Record<string, string> = {
    severe: '严重',
    moderate: '中度',
    mild: '轻微'
  }
  return labels[severity] || '未知'
}

function getInteractionSummaryType(): string {
  if (severeInteractions.value > 0) return 'danger'
  if (moderateInteractions.value > 0) return 'warning'
  return 'info'
}

// 搜索药物
function searchDrugs(queryString: string, cb: any) {
  const drugs = [
    { value: '氨氯地平', genericName: '苯磺酸氨氯地平', category: 'antihypertensive' },
    { value: '缬沙坦', genericName: '缬沙坦胶囊', category: 'antihypertensive' },
    { value: '硝苯地平', genericName: '硝苯地平控释片', category: 'antihypertensive' },
    { value: '二甲双胍', genericName: '盐酸二甲双胍片', category: 'antidiabetic' },
    { value: '格列美脲', genericName: '格列美脲片', category: 'antidiabetic' },
    { value: '阿司匹林', genericName: '阿司匹林肠溶片', category: 'antiplatelet' },
    { value: '氯吡格雷', genericName: '硫酸氢氯吡格雷片', category: 'antiplatelet' },
    { value: '阿托伐他汀', genericName: '阿托伐他汀钙片', category: 'lipid' },
    { value: '瑞舒伐他汀', genericName: '瑞舒伐他汀钙片', category: 'lipid' },
    { value: '华法林', genericName: '华法林钠片', category: 'anticoagulant' }
  ]

  const results = queryString
    ? drugs.filter(d => d.value.toLowerCase().includes(queryString.toLowerCase()))
    : drugs
  cb(results)
}

function handleDrugSelect(item: any) {
  drugForm.value.genericName = item.genericName
  drugForm.value.category = item.category
}

// 添加药物
function handleAddDrug() {
  editingDrug.value = null
  drugForm.value = {
    name: '',
    genericName: '',
    category: '',
    dosage: '',
    frequency: '',
    route: '',
    prescriber: '',
    startDate: new Date().toISOString().split('T')[0],
    notes: ''
  }
  showDrugDialog.value = true
}

// 编辑药物
function handleEditDrug(drug: Drug) {
  editingDrug.value = drug
  drugForm.value = { ...drug }
  showDrugDialog.value = true
}

// 删除药物
async function handleDeleteDrug(drug: Drug) {
  try {
    await ElMessageBox.confirm(
      `确定要删除药物"${drug.name}"吗?`,
      '确认删除',
      { type: 'warning' }
    )
    const index = drugList.value.findIndex(d => d.id === drug.id)
    if (index > -1) {
      drugList.value.splice(index, 1)
      ElMessage.success('药物已删除')
    }
  } catch {
    // 用户取消
  }
}

// 保存药物
async function handleSaveDrug() {
  if (!drugFormRef.value) return

  try {
    await drugFormRef.value.validate()
    saving.value = true

    await new Promise(resolve => setTimeout(resolve, 500))

    if (editingDrug.value) {
      // 更新现有药物
      const index = drugList.value.findIndex(d => d.id === editingDrug.value!.id)
      if (index > -1) {
        drugList.value[index] = { ...drugForm.value, id: editingDrug.value.id } as Drug
      }
      ElMessage.success('药物信息已更新')
    } else {
      // 添加新药物
      const newDrug: Drug = {
        ...drugForm.value,
        id: Date.now()
      } as Drug
      drugList.value.push(newDrug)
      ElMessage.success('药物已添加')
    }

    showDrugDialog.value = false
  } catch (error) {
    console.error('[DrugInteractionChecker] 保存药物失败:', error)
  } finally {
    saving.value = false
  }
}

// 检测相互作用
async function handleCheckInteractions() {
  checking.value = true

  try {
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 1500))

    // 模拟检测结果
    interactions.value = [
      {
        id: 1,
        drug1: '阿司匹林',
        drug2: '华法林',
        severity: 'severe',
        mechanism: '两者均具有抗凝作用，阿司匹林抑制血小板聚集，华法林抑制凝血因子，联合使用显著增加出血风险',
        effects: '出血风险显著增加，包括消化道出血、颅内出血等严重出血事件',
        recommendation: '避免联合使用，如必须使用，应严格监测凝血功能，考虑减少华法林剂量，并密切观察出血征象',
        evidenceLevel: 'A级'
      },
      {
        id: 2,
        drug1: '二甲双胍',
        drug2: '氨氯地平',
        severity: 'mild',
        mechanism: '氨氯地平可能增强二甲双胍的降糖效果',
        effects: '可能导致血糖过低，需要监测血糖变化',
        recommendation: '监测血糖，必要时调整二甲双胍剂量',
        evidenceLevel: 'C级'
      },
      {
        id: 3,
        drug1: '阿托伐他汀',
        drug2: '氨氯地平',
        severity: 'moderate',
        mechanism: '氨氯地平抑制CYP3A4酶，减少阿托伐他汀的代谢，增加其血药浓度',
        effects: '增加他汀类药物相关的不良反应风险，如肌痛、横纹肌溶解等',
        recommendation: '建议减少阿托伐他汀剂量至最大20mg/d，或更换为不经过CYP3A4代谢的他汀类药物（如瑞舒伐他汀）',
        evidenceLevel: 'B级'
      }
    ]

    // 生成优化建议
    generateOptimizations()

    // 初始化图表
    nextTick(() => {
      initInteractionChart()
    })

    ElMessage.success('药物相互作用检测完成')
  } catch (error) {
    console.error('[DrugInteractionChecker] 检测失败:', error)
    ElMessage.error('检测失败，请重试')
  } finally {
    checking.value = false
  }
}

// 生成优化建议
function generateOptimizations() {
  // 重复用药检测
  duplicateDrugs.value = []

  // 剂量优化建议
  dosageOptimizations.value = [
    {
      id: 1,
      drugName: '阿托伐他汀',
      currentDosage: '20mg QD',
      suggestedDosage: '10mg QD',
      reason: '与氨氯地平联用时会增加阿托伐他汀血药浓度，建议减少剂量以降低不良反应风险',
      suggestion: '建议更换为瑞舒伐他汀5-10mg，或减少阿托伐他汀剂量至10mg'
    }
  ]

  // 替代药物建议
  alternativeDrugs.value = [
    {
      id: 1,
      currentDrug: '阿司匹林 + 华法林',
      reason: '两者联用显著增加出血风险，建议选择单一抗栓方案',
      alternatives: [
        { name: '单用华法林', benefit: '适用于房颤等抗凝指征' },
        { name: '单用阿司匹林', benefit: '适用于冠心病二级预防' },
        { name: '氯吡格雷', benefit: '出血风险相对较低' }
      ]
    }
  ]

  // 用药时间优化
  timingOptimizations.value = [
    {
      id: 1,
      drugName: '阿托伐他汀',
      currentTiming: '早晨服用',
      suggestedTiming: '晚间服用',
      reason: '胆固醇合成高峰在夜间，晚间服用他汀类药物效果更佳',
      suggestion: '建议将阿托伐他汀改为睡前服用'
    },
    {
      id: 2,
      drugName: '二甲双胍',
      currentTiming: '随餐服用',
      suggestedTiming: '餐后30分钟',
      reason: '餐后服用可减少胃肠道不适',
      suggestion: '如无胃肠道不适，可继续随餐服用'
    }
  ]

  optimizations.value = [
    ...duplicateDrugs.value,
    ...dosageOptimizations.value,
    ...alternativeDrugs.value,
    ...timingOptimizations.value
  ]
}

// 初始化相互作用图表
function initInteractionChart() {
  if (!interactionChartRef.value) return

  if (interactionChart) {
    interactionChart.dispose()
  }

  interactionChart = echarts.init(interactionChartRef.value)

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: 10,
      top: 'center'
    },
    series: [
      {
        name: '相互作用等级',
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['40%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: true,
          formatter: '{b}: {c}'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 14,
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: true
        },
        data: [
          { value: severeInteractions.value, name: '严重', itemStyle: { color: '#f56c6c' } },
          { value: moderateInteractions.value, name: '中度', itemStyle: { color: '#e6a23c' } },
          { value: mildInteractions.value, name: '轻微', itemStyle: { color: '#409eff' } }
        ]
      }
    ]
  }

  interactionChart.setOption(option)
}

// 刷新数据
async function handleRefresh() {
  console.log('[DrugInteractionChecker] 刷新数据')
  interactions.value = []
  optimizations.value = []
  ElMessage.success('数据已刷新')
}

// 监听props变化
watch(() => props.patientData, (newData) => {
  if (newData) {
    console.log('[DrugInteractionChecker] 患者数据更新:', newData)
  }
}, { immediate: true, deep: true })

// 组件挂载
onMounted(() => {
  // 监听窗口大小变化
  window.addEventListener('resize', () => {
    interactionChart?.resize()
  })
})
</script>

<style scoped lang="scss">
.drug-interaction-checker {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.checker-header {
  display: flex;
  align-items: center;
  justify-content: space-between;

  h3 {
    margin: 0;
    font-size: 16px;
    font-weight: 500;
    color: #303133;
  }
}

.header-actions {
  display: flex;
  gap: 8px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
}

.card-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 500;
}

// 概览统计卡片
.overview-row {
  .stat-card {
    :deep(.el-card__body) {
      padding: 16px;
    }

    .stat-content {
      display: flex;
      align-items: center;
      gap: 12px;
    }

    .stat-icon {
      font-size: 36px;
      opacity: 0.8;
    }

    .stat-info {
      .stat-value {
        font-size: 24px;
        font-weight: 600;
        color: #303133;
        line-height: 1.2;
      }

      .stat-label {
        font-size: 12px;
        color: #909399;
        margin-top: 4px;
      }
    }
  }
}

// 用药列表卡片
.drug-list-card {
  .filter-bar {
    margin-bottom: 16px;
  }

  .drug-name-cell {
    display: flex;
    align-items: center;
    gap: 8px;
  }
}

// 相互作用卡片
.interaction-card {
  .interaction-chart-container {
    height: 200px;
    margin-bottom: 20px;
  }

  .interaction-list {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }

  .interaction-item {
    padding: 16px;
    border-radius: 8px;
    border: 1px solid #e4e7ed;
    transition: all 0.3s;

    &.level-severe {
      border-left: 4px solid #f56c6c;
      background: #fef0f0;
    }

    &.level-moderate {
      border-left: 4px solid #e6a23c;
      background: #fdf6ec;
    }

    &.level-mild {
      border-left: 4px solid #409eff;
      background: #ecf5ff;
    }

    .interaction-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 12px;

      .drugs-involved {
        display: flex;
        align-items: center;
        gap: 8px;

        .interaction-arrow {
          color: #909399;
          transform: rotate(90deg);
        }
      }
    }

    .interaction-body {
      .interaction-mechanism,
      .interaction-effects,
      .interaction-recommendation {
        margin-bottom: 8px;
        font-size: 13px;
        line-height: 1.6;

        .label {
          color: #909399;
          margin-right: 8px;
        }

        .content {
          color: #606266;

          &.recommendation {
            color: #409eff;
            font-weight: 500;
          }
        }
      }
    }

    .interaction-evidence {
      margin-top: 8px;
    }
  }
}

// 优化建议卡片
.optimization-card {
  .optimization-section {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }

  .optimization-item {
    display: flex;
    gap: 12px;
    padding: 16px;
    background: #f5f7fa;
    border-radius: 8px;

    .optimization-icon {
      width: 36px;
      height: 36px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      flex-shrink: 0;

      &.warning {
        background: #fef0f0;
        color: #f56c6c;
      }

      &.info {
        background: #ecf5ff;
        color: #409eff;
      }

      &.success {
        background: #f0f9eb;
        color: #67c23a;
      }

      &.primary {
        background: #ecf5ff;
        color: #409eff;
      }
    }

    .optimization-content {
      flex: 1;

      .optimization-title {
        font-size: 14px;
        font-weight: 500;
        color: #303133;
        margin-bottom: 4px;
      }

      .optimization-desc {
        font-size: 13px;
        color: #606266;
        margin-bottom: 8px;
        line-height: 1.5;
      }

      .optimization-reason {
        font-size: 12px;
        color: #909399;
        margin-bottom: 8px;
      }

      .optimization-drugs,
      .alternative-options {
        display: flex;
        align-items: center;
        gap: 8px;
        flex-wrap: wrap;
        margin-bottom: 8px;

        .label {
          font-size: 12px;
          color: #909399;
        }
      }

      .optimization-suggestion {
        display: flex;
        align-items: center;
        gap: 4px;
        font-size: 12px;
        color: #409eff;
        background: #ecf5ff;
        padding: 8px 12px;
        border-radius: 4px;
      }
    }
  }
}

// 安全提醒
.safety-alert {
  &:not(:last-child) {
    margin-bottom: 0;
  }
}
</style>

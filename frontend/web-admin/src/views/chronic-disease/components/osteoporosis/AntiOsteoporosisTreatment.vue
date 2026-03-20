<template>
  <div class="anti-osteoporosis-treatment">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">抗骨质疏松治疗</span>
          <el-button type="primary" size="small" @click="showEditDialog = true">
            <el-icon><Edit /></el-icon>
            编辑方案
          </el-button>
        </div>
      </template>

      <!-- 当前治疗方案 -->
      <div class="current-treatment">
        <h3>当前治疗方案</h3>
        <el-table :data="currentMedications" style="width: 100%">
          <el-table-column prop="drug" label="药物名称" width="180" />
          <el-table-column prop="dosage" label="剂量" width="120" />
          <el-table-column prop="frequency" label="用法" width="120" />
          <el-table-column prop="startDate" label="开始日期" width="120" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.active ? 'success' : 'info'">
                {{ row.active ? '使用中' : '已停用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="notes" label="备注" />
        </el-table>
      </div>

      <!-- 基础补充 -->
      <div class="basic-supplementation">
        <h3>基础补充</h3>
        <el-row :gutter="20">
          <el-col :span="12">
            <div class="supplement-card">
              <div class="supplement-icon">💊</div>
              <div class="supplement-info">
                <div class="supplement-name">钙剂</div>
                <div class="supplement-dosage">{{ calcium.dosage }}</div>
                <div class="supplement-status">{{ calcium.status }}</div>
              </div>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="supplement-card">
              <div class="supplement-icon">☀️</div>
              <div class="supplement-info">
                <div class="supplement-name">维生素D</div>
                <div class="supplement-dosage">{{ vitaminD.dosage }}</div>
                <div class="supplement-status">{{ vitaminD.status }}</div>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>

      <!-- 治疗监测 -->
      <div class="treatment-monitoring">
        <h3>治疗监测</h3>
        <el-row :gutter="20">
          <el-col :span="6">
            <div class="monitor-item">
              <div class="monitor-label">血钙</div>
              <div class="monitor-value">{{ monitoring.serumCalcium }}</div>
              <div class="monitor-unit">mmol/L</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="monitor-item">
              <div class="monitor-label">25-OH-D</div>
              <div class="monitor-value">{{ monitoring.vitaminD }}</div>
              <div class="monitor-unit">ng/mL</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="monitor-item">
              <div class="monitor-label">骨转换标志物</div>
              <div class="monitor-value">{{ monitoring.btm }}</div>
              <div class="monitor-unit">--</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="monitor-item">
              <div class="monitor-label">下次复查</div>
              <div class="monitor-value">{{ monitoring.nextVisit }}</div>
              <div class="monitor-unit">--</div>
            </div>
          </el-col>
        </el-row>
      </div>

      <!-- 治疗时间线 -->
      <div class="treatment-timeline">
        <h3>治疗历程</h3>
        <el-timeline>
          <el-timeline-item
            v-for="event in treatmentHistory"
            :key="event.id"
            :timestamp="event.date"
            :type="event.type"
            placement="top"
          >
            <el-card>
              <h4>{{ event.title }}</h4>
              <p>{{ event.description }}</p>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </div>
    </el-card>

    <!-- 编辑方案对话框 -->
    <el-dialog v-model="showEditDialog" title="编辑抗骨质疏松方案" width="700px">
      <el-form :model="planForm" label-width="140px">
        <el-divider content-position="left">抗骨质疏松药物</el-divider>
        <el-form-item label="药物选择">
          <el-checkbox-group v-model="planForm.selectedDrugs">
            <el-checkbox label="Alendronate">阿仑膦酸钠</el-checkbox>
            <el-checkbox label="Zoledronate">唑来膦酸</el-checkbox>
            <el-checkbox label="Denosumab">地舒单抗</el-checkbox>
            <el-checkbox label="Teriparatide">特立帕肽</el-checkbox>
            <el-checkbox label="Raloxifene">雷洛昔芬</el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-divider content-position="left">基础补充</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="钙剂剂量">
              <el-input v-model="planForm.calciumDosage" placeholder="如: 1000mg/日" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="维生素D剂量">
              <el-input v-model="planForm.vitaminDDosage" placeholder="如: 800IU/日" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">监测计划</el-divider>
        <el-form-item label="复查频率">
          <el-select v-model="planForm.monitoringFrequency" placeholder="选择频率">
            <el-option label="每3个月" value="3m" />
            <el-option label="每6个月" value="6m" />
            <el-option label="每年" value="1y" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="备注">
          <el-input v-model="planForm.notes" type="textarea" :rows="3" />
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
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Edit } from '@element-plus/icons-vue'

interface Medication {
  drug: string
  dosage: string
  frequency: string
  startDate: string
  active: boolean
  notes: string
}

const currentMedications = ref<Medication[]>([])
const treatmentHistory = ref<any[]>([])
const showEditDialog = ref(false)

const calcium = ref({
  dosage: '1000mg/日',
  status: '补充中'
})

const vitaminD = ref({
  dosage: '800IU/日',
  status: '补充中'
})

const monitoring = ref({
  serumCalcium: '2.35',
  vitaminD: '32',
  btm: '正常',
  nextVisit: '2026-06-15'
})

const planForm = ref({
  selectedDrugs: [] as string[],
  calciumDosage: '',
  vitaminDDosage: '',
  monitoringFrequency: '',
  notes: ''
})

const loadData = async () => {
  currentMedications.value = [
    {
      drug: '阿仑膦酸钠',
      dosage: '70mg',
      frequency: '每周一次',
      startDate: '2025-06-15',
      active: true,
      notes: '早餐前30分钟服用'
    }
  ]

  treatmentHistory.value = [
    {
      id: '1',
      date: '2025-06-15',
      title: '开始抗骨质疏松治疗',
      description: '阿仑膦酸钠 70mg/周 + 钙剂 + 维生素D',
      type: 'primary'
    },
    {
      id: '2',
      date: '2026-03-15',
      title: '疗效评估',
      description: '骨密度较前改善，T值从-3.0提升至-2.8',
      type: 'success'
    }
  ]
}

const savePlan = async () => {
  try {
    ElMessage.success('方案保存成功')
    showEditDialog.value = false
    loadData()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.anti-osteoporosis-treatment {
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

.current-treatment,
.basic-supplementation,
.treatment-monitoring {
  margin-bottom: 30px;
}

.current-treatment h3,
.basic-supplementation h3,
.treatment-monitoring h3 {
  margin-bottom: 15px;
  color: #409EFF;
}

.supplement-card {
  display: flex;
  align-items: center;
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
  border-radius: 8px;
}

.supplement-icon {
  font-size: 40px;
  margin-right: 20px;
}

.supplement-name {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 5px;
}

.supplement-dosage {
  font-size: 14px;
  color: #606266;
  margin-bottom: 5px;
}

.supplement-status {
  font-size: 12px;
  color: #67C23A;
}

.monitor-item {
  text-align: center;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
}

.monitor-label {
  font-size: 14px;
  color: #606266;
  margin-bottom: 8px;
}

.monitor-value {
  font-size: 20px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 5px;
}

.monitor-unit {
  font-size: 12px;
  color: #909399;
}

.treatment-timeline {
  margin-top: 30px;
}

.treatment-timeline h3 {
  margin-bottom: 20px;
  color: #409EFF;
}

.treatment-timeline h4 {
  margin: 0 0 10px 0;
  color: #303133;
}

.treatment-timeline p {
  margin: 0;
  color: #606266;
  font-size: 14px;
}
</style>

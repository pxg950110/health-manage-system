<template>
  <div class="dmard-treatment">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">DMARDs治疗方案</span>
          <el-button type="primary" size="small" @click="showEditDialog = true">
            <el-icon><Edit /></el-icon>
            编辑方案
          </el-button>
        </div>
      </template>

      <!-- 当前治疗方案 -->
      <div class="current-treatment">
        <h3>当前用药方案</h3>
        <el-table :data="currentMedications" style="width: 100%">
          <el-table-column prop="drug" label="药物名称" width="150" />
          <el-table-column prop="dosage" label="剂量" width="120" />
          <el-table-column prop="frequency" label="频率" width="120" />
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

      <!-- 治疗策略 -->
      <el-alert
        :title="treatmentStrategy.title"
        :type="treatmentStrategy.type"
        :description="treatmentStrategy.description"
        show-icon
        :closable="false"
        style="margin: 20px 0"
      />

      <!-- 用药时间线 -->
      <div class="medication-timeline">
        <h3>用药历史</h3>
        <el-timeline>
          <el-timeline-item
            v-for="event in medicationHistory"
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

      <!-- 安全性监测 -->
      <div class="safety-monitoring">
        <h3>安全性监测</h3>
        <el-row :gutter="20">
          <el-col :span="6">
            <div class="monitor-item">
              <div class="monitor-label">血常规</div>
              <div class="monitor-value">{{ safetyMonitoring.cbc }}</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="monitor-item">
              <div class="monitor-label">肝功能</div>
              <div class="monitor-value">{{ safetyMonitoring.lft }}</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="monitor-item">
              <div class="monitor-label">肾功能</div>
              <div class="monitor-value">{{ safetyMonitoring.rft }}</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="monitor-item">
              <div class="monitor-label">下次复查</div>
              <div class="monitor-value">{{ safetyMonitoring.nextVisit }}</div>
            </div>
          </el-col>
        </el-row>
      </div>
    </el-card>

    <!-- 编辑方案对话框 -->
    <el-dialog v-model="showEditDialog" title="编辑DMARDs治疗方案" width="700px">
      <el-form :model="planForm" label-width="120px">
        <el-form-item label="治疗方案">
          <el-checkbox-group v-model="planForm.selectedDrugs">
            <el-checkbox label="MTX">甲氨蝶呤(MTX)</el-checkbox>
            <el-checkbox label="LEF">来氟米特(LEF)</el-checkbox>
            <el-checkbox label="SSZ">柳氮磺吡啶(SSZ)</el-checkbox>
            <el-checkbox label="HCQ">羟氯喹(HCQ)</el-checkbox>
            <el-checkbox label="TNFi">TNF抑制剂</el-checkbox>
            <el-checkbox label="IL-6i">IL-6抑制剂</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        
        <div v-if="planForm.selectedDrugs.includes('MTX')" class="drug-config">
          <el-divider content-position="left">甲氨蝶呤(MTX)</el-divider>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="剂量">
                <el-input v-model="planForm.mtxDosage" placeholder="如: 15mg/周" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="给药方式">
                <el-select v-model="planForm.mtxRoute" placeholder="选择方式">
                  <el-option label="口服" value="口服" />
                  <el-option label="皮下注射" value="皮下注射" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
        </div>

        <el-form-item label="是否联合用药">
          <el-switch v-model="planForm.combination" />
        </el-form-item>
        
        <el-form-item label="治疗策略">
          <el-select v-model="planForm.strategy" placeholder="选择策略">
            <el-option label="达标治疗(T2T)" value="T2T" />
            <el-option label="传统DMARD优先" value="csDMARD-first" />
            <el-option label="生物制剂优先" value="bDMARD-first" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="目标DAS28">
          <el-input v-model="planForm.targetDAS28" placeholder="如: <2.6" />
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
import { ref, computed, onMounted } from 'vue'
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

interface MedicationEvent {
  id: string
  date: string
  title: string
  description: string
  type: 'primary' | 'success' | 'warning' | 'danger' | 'info'
}

const currentMedications = ref<Medication[]>([])
const medicationHistory = ref<MedicationEvent[]>([])
const showEditDialog = ref(false)
const planForm = ref({
  selectedDrugs: [] as string[],
  mtxDosage: '',
  mtxRoute: '',
  combination: false,
  strategy: '',
  targetDAS28: '',
  notes: ''
})

const safetyMonitoring = ref({
  cbc: '正常',
  lft: '正常',
  rft: '正常',
  nextVisit: '2026-04-15'
})

const treatmentStrategy = computed(() => {
  if (!planForm.value.strategy) {
    return { title: '待制定', type: 'info', description: '请制定治疗方案' }
  }
  if (planForm.value.strategy === 'T2T') {
    return {
      title: '达标治疗(T2T)',
      type: 'success',
      description: '定期评估，快速调整，达到并维持缓解或低疾病活动度'
    }
  }
  return {
    title: '个体化治疗',
    type: 'warning',
    description: '根据患者情况调整治疗方案'
  }
})

const loadData = async () => {
  currentMedications.value = [
    {
      drug: '甲氨蝶呤(MTX)',
      dosage: '15mg',
      frequency: '每周一次',
      startDate: '2025-06-15',
      active: true,
      notes: '皮下注射'
    },
    {
      drug: '叶酸',
      dosage: '5mg',
      frequency: '每周一次',
      startDate: '2025-06-15',
      active: true,
      notes: 'MTX后24小时服用'
    }
  ]

  medicationHistory.value = [
    {
      id: '1',
      date: '2025-06-15',
      title: '起始MTX治疗',
      description: '甲氨蝶呤 10mg/周 皮下注射',
      type: 'primary'
    },
    {
      id: '2',
      date: '2025-09-15',
      title: 'MTX加量',
      description: '甲氨蝶呤增加至 15mg/周',
      type: 'success'
    },
    {
      id: '3',
      date: '2026-03-15',
      title: '疗效评估',
      description: 'DAS28: 3.2，达到低疾病活动度',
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
.dmard-treatment {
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

.current-treatment {
  margin-bottom: 30px;
}

.current-treatment h3 {
  margin-bottom: 15px;
  color: #409EFF;
}

.medication-timeline {
  margin: 30px 0;
}

.medication-timeline h3 {
  margin-bottom: 20px;
  color: #409EFF;
}

.medication-timeline h4 {
  margin: 0 0 10px 0;
  color: #303133;
}

.medication-timeline p {
  margin: 0;
  color: #606266;
  font-size: 14px;
}

.safety-monitoring {
  margin-top: 30px;
}

.safety-monitoring h3 {
  margin-bottom: 15px;
  color: #409EFF;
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
  font-size: 18px;
  font-weight: bold;
  color: #409EFF;
}

.drug-config {
  margin: 15px 0;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 4px;
}
</style>

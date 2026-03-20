<template>
  <div class="thyroid-medication">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">甲状腺药物治疗</span>
          <el-button type="primary" size="small" @click="showEditDialog = true">
            <el-icon><Edit /></el-icon>
            调整方案
          </el-button>
        </div>
      </template>

      <!-- 当前用药方案 -->
      <div class="current-medication">
        <h3>当前用药</h3>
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

      <!-- 用药指导 -->
      <el-alert
        title="用药指导"
        type="info"
        :closable="false"
        style="margin: 20px 0"
      >
        <template #default>
          <ul style="margin: 0; padding-left: 20px;">
            <li>左甲状腺素钠应空腹服用，早餐前30-60分钟</li>
            <li>避免与钙剂、铁剂同服，间隔至少4小时</li>
            <li>剂量调整后6-8周复查甲状腺功能</li>
          </ul>
        </template>
      </el-alert>

      <!-- 剂量调整历史 -->
      <div class="dose-adjustments">
        <h3>剂量调整记录</h3>
        <el-timeline>
          <el-timeline-item
            v-for="adjustment in doseHistory"
            :key="adjustment.id"
            :timestamp="adjustment.date"
            :type="adjustment.type"
            placement="top"
          >
            <el-card>
              <h4>{{ adjustment.title }}</h4>
              <p>{{ adjustment.description }}</p>
              <div class="adjustment-result">
                <el-tag size="small">TSH: {{ adjustment.tshResult }}</el-tag>
                <el-tag size="small" type="success">FT4: {{ adjustment.ft4Result }}</el-tag>
              </div>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </div>

      <!-- 下次复查提醒 -->
      <el-card class="next-visit-card" shadow="never">
        <div class="next-visit-content">
          <el-icon :size="40" color="#409EFF"><Calendar /></el-icon>
          <div class="next-visit-info">
            <div class="next-visit-label">下次复查时间</div>
            <div class="next-visit-date">{{ nextVisitDate }}</div>
            <div class="next-visit-desc">复查甲状腺功能，评估治疗效果</div>
          </div>
        </div>
      </el-card>
    </el-card>

    <!-- 调整方案对话框 -->
    <el-dialog v-model="showEditDialog" title="调整甲状腺药物治疗方案" width="600px">
      <el-form :model="planForm" label-width="140px">
        <el-form-item label="药物类型">
          <el-radio-group v-model="planForm.drugType">
            <el-radio label="levothyroxine">左甲状腺素钠(L-T4)</el-radio>
            <el-radio label="methimazole">甲巯咪唑(MMI)</el-radio>
            <el-radio label="ptu">丙硫氧嘧啶(PTU)</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="剂量">
          <el-input-number v-model="planForm.dosage" :min="0" :max="300" :step="12.5" />
          <span style="margin-left: 10px;">μg/日</span>
        </el-form-item>
        
        <el-form-item label="调整原因">
          <el-select v-model="planForm.adjustReason" placeholder="选择原因">
            <el-option label="TSH未达标" value="tsh_target" />
            <el-option label="症状改善不明显" value="symptom" />
            <el-option label="药物不良反应" value="adverse" />
            <el-option label="定期调整" value="routine" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="复查计划">
          <el-select v-model="planForm.followUp" placeholder="选择时间">
            <el-option label="4周后" value="4w" />
            <el-option label="6周后" value="6w" />
            <el-option label="8周后" value="8w" />
            <el-option label="3个月后" value="3m" />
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
import { Edit, Calendar } from '@element-plus/icons-vue'

interface Medication {
  drug: string
  dosage: string
  frequency: string
  startDate: string
  active: boolean
  notes: string
}

interface DoseAdjustment {
  id: string
  date: string
  title: string
  description: string
  type: 'primary' | 'success' | 'warning' | 'danger'
  tshResult: string
  ft4Result: string
}

const currentMedications = ref<Medication[]>([])
const doseHistory = ref<DoseAdjustment[]>([])
const showEditDialog = ref(false)
const nextVisitDate = ref('2026-05-15')

const planForm = ref({
  drugType: 'levothyroxine',
  dosage: 75,
  adjustReason: '',
  followUp: '6w',
  notes: ''
})

const loadData = async () => {
  currentMedications.value = [
    {
      drug: '左甲状腺素钠(优甲乐)',
      dosage: '75μg',
      frequency: '每日一次',
      startDate: '2025-06-15',
      active: true,
      notes: '早餐前30分钟空腹服用'
    }
  ]

  doseHistory.value = [
    {
      id: '1',
      date: '2025-06-15',
      title: '起始治疗',
      description: '左甲状腺素钠 50μg/日',
      type: 'primary',
      tshResult: '15.2',
      ft4Result: '8.5'
    },
    {
      id: '2',
      date: '2025-08-15',
      title: '剂量调整',
      description: '左甲状腺素钠 50μg → 75μg',
      type: 'success',
      tshResult: '5.8',
      ft4Result: '14.2'
    },
    {
      id: '3',
      date: '2026-03-15',
      title: '疗效评估',
      description: '维持当前剂量，TSH达标',
      type: 'success',
      tshResult: '2.5',
      ft4Result: '16.0'
    }
  ]
}

const savePlan = async () => {
  try {
    ElMessage.success('方案调整成功')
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
.thyroid-medication {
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

.current-medication,
.dose-adjustments {
  margin-bottom: 30px;
}

.current-medication h3,
.dose-adjustments h3 {
  margin-bottom: 15px;
  color: #409EFF;
}

.adjustment-result {
  margin-top: 10px;
  display: flex;
  gap: 10px;
}

.next-visit-card {
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
}

.next-visit-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.next-visit-info {
  flex: 1;
}

.next-visit-label {
  font-size: 14px;
  color: #606266;
  margin-bottom: 5px;
}

.next-visit-date {
  font-size: 24px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 5px;
}

.next-visit-desc {
  font-size: 12px;
  color: #909399;
}

.dose-adjustments h4 {
  margin: 0 0 10px 0;
  color: #303133;
}

.dose-adjustments p {
  margin: 0;
  color: #606266;
  font-size: 14px;
}
</style>

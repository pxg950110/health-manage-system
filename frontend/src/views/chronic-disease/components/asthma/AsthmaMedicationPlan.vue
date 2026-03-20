<template>
  <div class="asthma-medication-plan">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">哮喘药物治疗方案</span>
          <el-button type="primary" size="small" @click="showEditDialog = true">
            <el-icon><Edit /></el-icon>
            调整方案
          </el-button>
        </div>
      </template>

      <!-- 当前治疗方案 -->
      <div class="current-plan">
        <h3>当前治疗方案</h3>
        <el-tabs v-model="activeTab">
          <el-tab-pane label="控制药物" name="controller">
            <el-table :data="controllerMedications" style="width: 100%">
              <el-table-column prop="drug" label="药物名称" width="200" />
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
          </el-tab-pane>

          <el-tab-pane label="缓解药物" name="reliever">
            <el-table :data="relieverMedications" style="width: 100%">
              <el-table-column prop="drug" label="药物名称" width="200" />
              <el-table-column prop="dosage" label="剂量" width="120" />
              <el-table-column prop="frequency" label="用法" width="120" />
              <el-table-column prop="usageCount" label="近1周使用次数" width="120" />
              <el-table-column label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.overuse ? 'danger' : 'success'">
                    {{ row.overuse ? '过度使用' : '正常' }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
        </el-tabs>
      </div>

      <!-- 治疗分级 -->
      <el-alert
        :title="treatmentLevel.title"
        :type="treatmentLevel.type"
        :description="treatmentLevel.description"
        show-icon
        :closable="false"
        style="margin: 20px 0"
      />

      <!-- 用药指导 -->
      <div class="medication-guide">
        <h3>用药指导</h3>
        <el-row :gutter="20">
          <el-col :span="12">
            <div class="guide-card">
              <div class="guide-title">吸入装置使用</div>
              <el-timeline>
                <el-timeline-item>打开吸入器盖子</el-timeline-item>
                <el-timeline-item>呼气，远离吸入器</el-timeline-item>
                <el-timeline-item>嘴唇包住吸嘴</el-timeline-item>
                <el-timeline-item>缓慢深吸气</el-timeline-item>
                <el-timeline-item>屏气10秒</el-timeline-item>
                <el-timeline-item>用后漱口（激素类药物）</el-timeline-item>
              </el-timeline>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="guide-card">
              <div class="guide-title">注意事项</div>
              <ul class="guide-list">
                <li>控制药物需要每天规律使用，即使无症状</li>
                <li>缓解药物仅在急性发作时使用</li>
                <li>如每周使用缓解药物>2次，说明控制不佳</li>
                <li>定期清洁吸入装置</li>
                <li>注意药物有效期</li>
              </ul>
            </div>
          </el-col>
        </el-row>
      </div>

      <!-- 剂量调整历史 -->
      <div class="adjustment-history">
        <h3>剂量调整历史</h3>
        <el-timeline>
          <el-timeline-item
            v-for="adjustment in adjustmentHistory"
            :key="adjustment.id"
            :timestamp="adjustment.date"
            :type="adjustment.type"
            placement="top"
          >
            <el-card>
              <h4>{{ adjustment.title }}</h4>
              <p>{{ adjustment.description }}</p>
              <div class="adjustment-reason">
                <el-tag size="small">原因: {{ adjustment.reason }}</el-tag>
              </div>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </div>
    </el-card>

    <!-- 调整方案对话框 -->
    <el-dialog v-model="showEditDialog" title="调整哮喘治疗方案" width="700px">
      <el-form :model="planForm" label-width="140px">
        <el-form-item label="治疗分级">
          <el-select v-model="planForm.treatmentStep" placeholder="选择分级">
            <el-option label="第1级 - 间歇状态" value="step1" />
            <el-option label="第2级 - 轻度持续" value="step2" />
            <el-option label="第3级 - 中度持续" value="step3" />
            <el-option label="第4级 - 重度持续" value="step4" />
            <el-option label="第5级 - 重度难治" value="step5" />
          </el-select>
        </el-form-item>

        <el-divider content-position="left">控制药物</el-divider>
        <el-form-item label="首选控制药物">
          <el-checkbox-group v-model="planForm.controllerDrugs">
            <el-checkbox label="ICS">吸入糖皮质激素(ICS)</el-checkbox>
            <el-checkbox label="ICS-LABA">ICS+长效β2激动剂</el-checkbox>
            <el-checkbox label="LTRA">白三烯受体拮抗剂</el-checkbox>
            <el-checkbox label="Theophylline">茶碱</el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="ICS剂量">
          <el-select v-model="planForm.icsDose" placeholder="选择剂量">
            <el-option label="低剂量" value="low" />
            <el-option label="中剂量" value="medium" />
            <el-option label="高剂量" value="high" />
          </el-select>
        </el-form-item>

        <el-divider content-position="left">缓解药物</el-divider>
        <el-form-item label="缓解药物">
          <el-select v-model="planForm.relieverDrug" placeholder="选择药物">
            <el-option label="短效β2激动剂(SABA)" value="SABA" />
            <el-option label="短效抗胆碱能药(SAMA)" value="SAMA" />
          </el-select>
        </el-form-item>

        <el-form-item label="调整原因">
          <el-select v-model="planForm.adjustReason" placeholder="选择原因">
            <el-option label="症状控制不佳" value="uncontrolled" />
            <el-option label="ACT评分下降" value="act_decrease" />
            <el-option label="急性发作" value="exacerbation" />
            <el-option label="副作用" value="side_effect" />
            <el-option label="定期调整" value="routine" />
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
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Edit } from '@element-plus/icons-vue'

interface Medication {
  drug: string
  dosage: string
  frequency: string
  startDate?: string
  active?: boolean
  notes?: string
  usageCount?: number
  overuse?: boolean
}

interface Adjustment {
  id: string
  date: string
  title: string
  description: string
  reason: string
  type: 'primary' | 'success' | 'warning' | 'danger'
}

const activeTab = ref('controller')
const controllerMedications = ref<Medication[]>([])
const relieverMedications = ref<Medication[]>([])
const adjustmentHistory = ref<Adjustment[]>([])
const showEditDialog = ref(false)

const planForm = ref({
  treatmentStep: '',
  controllerDrugs: [] as string[],
  icsDose: '',
  relieverDrug: '',
  adjustReason: '',
  notes: ''
})

const treatmentLevel = computed(() => {
  // 简化计算，实际应根据用药方案判断
  return {
    title: '第3级 - 中度持续哮喘',
    type: 'warning',
    description: '中剂量ICS+LABA，定期评估，目标达到完全控制'
  }
})

const loadData = async () => {
  controllerMedications.value = [
    {
      drug: '布地奈德/福莫特罗(信必可)',
      dosage: '160/4.5μg',
      frequency: '每日2次，每次2吸',
      startDate: '2025-09-15',
      active: true,
      notes: '使用后漱口'
    }
  ]

  relieverMedications.value = [
    {
      drug: '沙丁胺醇(万托林)',
      dosage: '100μg',
      frequency: '按需使用',
      usageCount: 3,
      overuse: false
    }
  ]

  adjustmentHistory.value = [
    {
      id: '1',
      date: '2025-09-15',
      title: '起始治疗',
      description: '布地奈德/福莫特罗 160/4.5μg 每日2次',
      reason: '新诊断',
      type: 'primary'
    },
    {
      id: '2',
      date: '2026-03-15',
      title: '维持治疗',
      description: 'ACT评分22分，维持当前方案',
      reason: '定期评估',
      type: 'success'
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
.asthma-medication-plan {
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

.current-plan {
  margin-bottom: 30px;
}

.current-plan h3 {
  margin-bottom: 15px;
  color: #409EFF;
}

.medication-guide {
  margin: 30px 0;
}

.medication-guide h3 {
  margin-bottom: 15px;
  color: #409EFF;
}

.guide-card {
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
  height: 100%;
}

.guide-title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 15px;
  color: #409EFF;
}

.guide-list {
  margin: 0;
  padding-left: 20px;
  line-height: 2;
}

.adjustment-history {
  margin-top: 30px;
}

.adjustment-history h3 {
  margin-bottom: 15px;
  color: #409EFF;
}

.adjustment-reason {
  margin-top: 10px;
}

.adjustment-history h4 {
  margin: 0 0 10px 0;
  color: #303133;
}

.adjustment-history p {
  margin: 0;
  color: #606266;
  font-size: 14px;
}
</style>

<template>
  <div class="acute-attack">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">急性发作管理</span>
          <el-button type="primary" size="small" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            添加记录
          </el-button>
        </div>
      </template>

      <!-- 急性发作概览 -->
      <el-row :gutter="20" class="attack-metrics">
        <el-col :span="8">
          <div class="metric-card frequency">
            <div class="metric-label">年发作次数</div>
            <div class="metric-value">{{ yearlyAttacks }}</div>
            <div class="metric-unit">次/年</div>
            <div class="metric-desc">{{ frequencyLevel }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card duration">
            <div class="metric-label">平均持续时间</div>
            <div class="metric-value">{{ averageDuration }}</div>
            <div class="metric-unit">天</div>
            <div class="metric-desc">{{ durationLevel }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="metric-card severity">
            <div class="metric-label">最近发作严重度</div>
            <div class="metric-value">{{ latestRecord?.severity || '--' }}</div>
            <div class="metric-unit">--</div>
            <div class="metric-desc">{{ severityDesc }}</div>
          </div>
        </el-col>
      </el-row>

      <!-- 急性发作提示 -->
      <el-alert
        :title="attackAlert.title"
        :type="attackAlert.type"
        :description="attackAlert.description"
        show-icon
        :closable="false"
        style="margin: 20px 0"
      />

      <!-- 急性发作记录 -->
      <el-divider content-position="left">急性发作记录</el-divider>
      <el-table :data="attackRecords" style="width: 100%">
        <el-table-column prop="attackDate" label="发作日期" width="120" />
        <el-table-column prop="joint" label="受累关节" width="120" />
        <el-table-column prop="severity" label="严重程度" width="100">
          <template #default="{ row }">
            <el-tag :type="getSeverityType(row.severity)">
              {{ row.severity }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="treatment" label="治疗药物" width="150" />
        <el-table-column prop="duration" label="持续时间(天)" width="100" />
        <el-table-column prop="triggers" label="诱因" width="150" />
        <el-table-column prop="notes" label="备注" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row)">详情</el-button>
            <el-button size="small" type="danger" @click="deleteRecord(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 急性发作处理指南 -->
      <el-divider content-position="left">急性发作处理指南</el-divider>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card shadow="hover" class="guide-card">
            <template #header>
              <span>一线治疗</span>
            </template>
            <ul class="guide-list">
              <li><strong>非甾体抗炎药(NSAIDs)</strong>：秋水仙碱、依托考昔、塞来昔布</li>
              <li><strong>秋水仙碱</strong>：首剂1mg，1小时后0.5mg，12小时后0.5mg qd</li>
              <li><strong>糖皮质激素</strong>：泼尼松30mg/d，5-10天逐渐减停</li>
            </ul>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card shadow="hover" class="guide-card">
            <template #header>
              <span>注意事项</span>
            </template>
            <ul class="guide-list">
              <li>急性发作期<strong>不开始</strong>降尿酸治疗</li>
              <li>已用降尿酸药者<strong>不停药</strong></li>
              <li>尽早用药，24小时内效果最佳</li>
              <li>多饮水，休息患肢</li>
            </ul>
          </el-card>
        </el-col>
      </el-row>
    </el-card>

    <!-- 添加记录对话框 -->
    <el-dialog v-model="showAddDialog" title="添加急性发作记录" width="700px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="发作日期">
          <el-date-picker v-model="form.attackDate" type="date" placeholder="选择日期" />
        </el-form-item>
        <el-form-item label="受累关节">
          <el-select v-model="form.joint" placeholder="选择关节">
            <el-option label="第一跖趾关节" value="第一跖趾关节" />
            <el-option label="踝关节" value="踝关节" />
            <el-option label="膝关节" value="膝关节" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="严重程度">
          <el-radio-group v-model="form.severity">
            <el-radio label="轻度">轻度（可忍受）</el-radio>
            <el-radio label="中度">中度（影响日常）</el-radio>
            <el-radio label="重度">重度（无法活动）</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="治疗药物">
          <el-checkbox-group v-model="form.treatments">
            <el-checkbox label="秋水仙碱">秋水仙碱</el-checkbox>
            <el-checkbox label="NSAIDs">NSAIDs</el-checkbox>
            <el-checkbox label="糖皮质激素">糖皮质激素</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="持续时间">
          <el-input v-model="form.duration" placeholder="天数" />
        </el-form-item>
        <el-form-item label="诱因">
          <el-checkbox-group v-model="form.triggers">
            <el-checkbox label="饮食不当">饮食不当</el-checkbox>
            <el-checkbox label="饮酒">饮酒</el-checkbox>
            <el-checkbox label="受凉">受凉</el-checkbox>
            <el-checkbox label="外伤">外伤</el-checkbox>
            <el-checkbox label="停药">停药</el-checkbox>
            <el-checkbox label="不明">不明</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.notes" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="addRecord">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

interface AttackRecord {
  id: string
  attackDate: string
  joint: string
  severity: string
  treatment: string
  duration: number
  triggers: string
  notes?: string
}

const showAddDialog = ref(false)
const attackRecords = ref<AttackRecord[]>([
  {
    id: '1',
    attackDate: '2026-02-20',
    joint: '第一跖趾关节',
    severity: '中度',
    treatment: '秋水仙碱',
    duration: 5,
    triggers: '饮酒',
    notes: '右足第一跖趾关节红肿热痛'
  }
])

const form = ref({
  attackDate: '',
  joint: '',
  severity: '轻度',
  treatments: [] as string[],
  duration: '',
  triggers: [] as string[],
  notes: ''
})

const latestRecord = computed(() => {
  if (attackRecords.value.length === 0) return null
  return attackRecords.value[0]
})

const yearlyAttacks = computed(() => {
  const currentYear = new Date().getFullYear()
  return attackRecords.value.filter(r => 
    new Date(r.attackDate).getFullYear() === currentYear
  ).length
})

const frequencyLevel = computed(() => {
  const count = yearlyAttacks.value
  if (count === 0) return '无发作'
  if (count <= 1) return '偶发'
  if (count <= 2) return '频发'
  return '高频'
})

const averageDuration = computed(() => {
  if (attackRecords.value.length === 0) return 0
  const total = attackRecords.value.reduce((sum, r) => sum + r.duration, 0)
  return Math.round(total / attackRecords.value.length)
})

const durationLevel = computed(() => {
  const avg = averageDuration.value
  if (avg <= 3) return '短'
  if (avg <= 7) return '中'
  return '长'
})

const severityDesc = computed(() => {
  if (!latestRecord.value) return '--'
  const severity = latestRecord.value.severity
  if (severity === '轻度') return '可忍受'
  if (severity === '中度') return '影响日常'
  return '无法活动'
})

const attackAlert = computed(() => {
  const count = yearlyAttacks.value
  
  if (count === 0) {
    return { title: '无急性发作', type: 'success', description: '病情稳定，继续维持治疗' }
  }
  if (count <= 1) {
    return { title: '偶发', type: 'info', description: '建议规范降尿酸治疗，避免诱因' }
  }
  if (count <= 2) {
    return { title: '频发', type: 'warning', description: '建议规范降尿酸治疗，定期监测' }
  }
  return { title: '高频发作', type: 'error', description: '建议强化降尿酸治疗，预防性用药' }
})

const getSeverityType = (severity: string) => {
  if (severity === '轻度') return 'success'
  if (severity === '中度') return 'warning'
  return 'danger'
}

const viewDetail = (row: AttackRecord) => {
  ElMessage.info(`查看记录: ${row.attackDate}`)
}

const deleteRecord = async (row: AttackRecord) => {
  try {
    await ElMessageBox.confirm('确定删除此记录？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    attackRecords.value = attackRecords.value.filter(r => r.id !== row.id)
    ElMessage.success('删除成功')
  } catch {
    // 用户取消
  }
}

const addRecord = async () => {
  try {
    const newRecord: AttackRecord = {
      id: Date.now().toString(),
      attackDate: form.value.attackDate,
      joint: form.value.joint,
      severity: form.value.severity,
      treatment: form.value.treatments.join('+'),
      duration: parseInt(form.value.duration),
      triggers: form.value.triggers.join('、'),
      notes: form.value.notes
    }
    
    attackRecords.value.unshift(newRecord)
    ElMessage.success('添加成功')
    showAddDialog.value = false
    resetForm()
  } catch (error) {
    ElMessage.error('添加失败')
  }
}

const resetForm = () => {
  form.value = {
    attackDate: '',
    joint: '',
    severity: '轻度',
    treatments: [],
    duration: '',
    triggers: [],
    notes: ''
  }
}

onMounted(() => {
  // 加载数据
})
</script>

<style scoped>
.acute-attack {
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

.attack-metrics {
  margin-bottom: 20px;
}

.metric-card {
  color: white;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
}

.metric-card.frequency { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.metric-card.duration { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.metric-card.severity { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }

.metric-label {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 10px;
}

.metric-value {
  font-size: 28px;
  font-weight: bold;
  margin-bottom: 5px;
}

.metric-unit {
  font-size: 12px;
  opacity: 0.8;
  margin-bottom: 5px;
}

.metric-desc {
  font-size: 11px;
  opacity: 0.9;
}

.guide-card {
  margin-bottom: 20px;
}

.guide-list {
  margin: 0;
  padding-left: 20px;
  line-height: 1.8;
  color: #666;
}

.guide-list li {
  margin-bottom: 10px;
}
</style>

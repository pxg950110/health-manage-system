<template>
  <div class="complication-monitor">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">并发症监测</span>
          <el-button type="primary" size="small" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            添加记录
          </el-button>
        </div>
      </template>

      <!-- 并发症概览 -->
      <el-row :gutter="20" class="complication-metrics">
        <el-col :span="6">
          <div class="metric-card pneumonia" :class="{ warning: hasPneumonia }">
            <div class="metric-label">肺部感染</div>
            <div class="metric-value">{{ pneumoniaCount }}</div>
            <div class="metric-unit">次</div>
            <el-tag :type="hasPneumonia ? 'danger' : 'success'" size="small">
              {{ hasPneumonia ? '需关注' : '正常' }}
            </el-tag>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card dvt" :class="{ warning: hasDVT }">
            <div class="metric-label">深静脉血栓</div>
            <div class="metric-value">{{ dvtCount }}</div>
            <div class="metric-unit">次</div>
            <el-tag :type="hasDVT ? 'danger' : 'success'" size="small">
              {{ hasDVT ? '需关注' : '正常' }}
            </el-tag>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card bedsore" :class="{ warning: hasBedsore }">
            <div class="metric-label">压疮</div>
            <div class="metric-value">{{ bedsoreCount }}</div>
            <div class="metric-unit">次</div>
            <el-tag :type="hasBedsore ? 'danger' : 'success'" size="small">
              {{ hasBedsore ? '需关注' : '正常' }}
            </el-tag>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="metric-card dysphagia" :class="{ warning: hasDysphagia }">
            <div class="metric-label">吞咽困难</div>
            <div class="metric-value">{{ dysphagiaCount }}</div>
            <div class="metric-unit">次</div>
            <el-tag :type="hasDysphagia ? 'danger' : 'success'" size="small">
              {{ hasDysphagia ? '需关注' : '正常' }}
            </el-tag>
          </div>
        </el-col>
      </el-row>

      <!-- 预防措施 -->
      <el-divider content-position="left">预防措施</el-divider>
      <el-row :gutter="20">
        <el-col :span="12">
          <div class="prevention-item">
            <el-icon><FirstAidKit /></el-icon>
            <div class="prevention-content">
              <div class="prevention-title">肺部感染预防</div>
              <ul>
                <li>定时翻身拍背</li>
                <li>鼓励咳嗽排痰</li>
                <li>口腔护理</li>
              </ul>
            </div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="prevention-item">
            <el-icon><Walking /></el-icon>
            <div class="prevention-content">
              <div class="prevention-title">深静脉血栓预防</div>
              <ul>
                <li>早期肢体活动</li>
                <li>弹力袜/间歇充气加压</li>
                <li>必要时抗凝治疗</li>
              </ul>
            </div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="prevention-item">
            <el-icon><Opportunity /></el-icon>
            <div class="prevention-content">
              <div class="prevention-title">压疮预防</div>
              <ul>
                <li>每2小时翻身一次</li>
                <li>保持皮肤清洁干燥</li>
                <li>使用防压疮床垫</li>
              </ul>
            </div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="prevention-item">
            <el-icon><Drinking /></el-icon>
            <div class="prevention-content">
              <div class="prevention-title">吞咽困难预防</div>
              <ul>
                <li>吞咽功能评估</li>
                <li>饮食调整（糊状食物）</li>
                <li>进食体位管理</li>
              </ul>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 并发症记录 -->
      <el-divider content-position="left">并发症记录</el-divider>
      <el-table :data="complicationRecords" style="width: 100%">
        <el-table-column prop="date" label="日期" width="120" />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeColor(row.type)">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" />
        <el-table-column prop="treatment" label="处理" width="150" />
        <el-table-column prop="outcome" label="转归" width="100">
          <template #default="{ row }">
            <el-tag :type="row.outcome === '好转' ? 'success' : 'warning'">{{ row.outcome }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row)">详情</el-button>
            <el-button size="small" type="danger" @click="deleteRecord(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加记录对话框 -->
    <el-dialog v-model="showAddDialog" title="添加并发症记录" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="发生日期">
          <el-date-picker v-model="form.date" type="date" placeholder="选择日期" />
        </el-form-item>
        <el-form-item label="并发症类型">
          <el-select v-model="form.type" placeholder="选择类型">
            <el-option label="肺部感染" value="肺部感染" />
            <el-option label="深静脉血栓" value="深静脉血栓" />
            <el-option label="压疮" value="压疮" />
            <el-option label="吞咽困难" value="吞咽困难" />
            <el-option label="癫痫发作" value="癫痫发作" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="处理措施">
          <el-input v-model="form.treatment" />
        </el-form-item>
        <el-form-item label="转归">
          <el-radio-group v-model="form.outcome">
            <el-radio label="好转">好转</el-radio>
            <el-radio label="稳定">稳定</el-radio>
            <el-radio label="恶化">恶化</el-radio>
          </el-radio-group>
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
import { Plus, FirstAidKit, Walking, Opportunity, Drinking } from '@element-plus/icons-vue'

interface ComplicationRecord {
  id: string
  date: string
  type: string
  description: string
  treatment: string
  outcome: string
}

const showAddDialog = ref(false)
const complicationRecords = ref<ComplicationRecord[]>([
  {
    id: '1',
    date: '2026-03-10',
    type: '肺部感染',
    description: '发热、咳嗽、咳痰，双肺可闻及湿啰音',
    treatment: '抗感染治疗',
    outcome: '好转'
  }
])

const form = ref({
  date: '',
  type: '',
  description: '',
  treatment: '',
  outcome: '好转'
})

const pneumoniaCount = computed(() => complicationRecords.value.filter(r => r.type === '肺部感染').length)
const dvtCount = computed(() => complicationRecords.value.filter(r => r.type === '深静脉血栓').length)
const bedsoreCount = computed(() => complicationRecords.value.filter(r => r.type === '压疮').length)
const dysphagiaCount = computed(() => complicationRecords.value.filter(r => r.type === '吞咽困难').length)

const hasPneumonia = computed(() => pneumoniaCount.value > 0)
const hasDVT = computed(() => dvtCount.value > 0)
const hasBedsore = computed(() => bedsoreCount.value > 0)
const hasDysphagia = computed(() => dysphagiaCount.value > 0)

const getTypeColor = (type: string) => {
  if (type === '肺部感染') return 'danger'
  if (type === '深静脉血栓') return 'warning'
  if (type === '压疮') return 'info'
  if (type === '吞咽困难') return ''
  return 'primary'
}

const viewDetail = (row: ComplicationRecord) => {
  ElMessage.info(`查看记录: ${row.date}`)
}

const deleteRecord = async (row: ComplicationRecord) => {
  try {
    await ElMessageBox.confirm('确定删除此记录？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    complicationRecords.value = complicationRecords.value.filter(r => r.id !== row.id)
    ElMessage.success('删除成功')
  } catch {
    // 用户取消
  }
}

const addRecord = async () => {
  try {
    const newRecord: ComplicationRecord = {
      id: Date.now().toString(),
      date: form.value.date,
      type: form.value.type,
      description: form.value.description,
      treatment: form.value.treatment,
      outcome: form.value.outcome
    }
    
    complicationRecords.value.unshift(newRecord)
    ElMessage.success('添加成功')
    showAddDialog.value = false
    resetForm()
  } catch (error) {
    ElMessage.error('添加失败')
  }
}

const resetForm = () => {
  form.value = {
    date: '',
    type: '',
    description: '',
    treatment: '',
    outcome: '好转'
  }
}

onMounted(() => {
  // 加载数据
})
</script>

<style scoped>
.complication-monitor {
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

.complication-metrics {
  margin-bottom: 20px;
}

.metric-card {
  color: white;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
}

.metric-card.pneumonia { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.metric-card.dvt { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.metric-card.bedsore { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }
.metric-card.dysphagia { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); }

.metric-card.warning {
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.7; }
}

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
  margin-bottom: 10px;
}

.prevention-item {
  display: flex;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 15px;
}

.prevention-item .el-icon {
  font-size: 40px;
  color: #409EFF;
  margin-right: 20px;
}

.prevention-title {
  font-weight: bold;
  margin-bottom: 10px;
}

.prevention-content ul {
  margin: 0;
  padding-left: 20px;
  color: #666;
  line-height: 1.8;
}
</style>

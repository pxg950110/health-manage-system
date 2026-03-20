<template>
  <div class="thyroid-nodule-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">甲状腺结节管理</span>
          <el-button type="primary" size="small" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            添加结节
          </el-button>
        </div>
      </template>

      <!-- 结节概览 -->
      <el-row :gutter="20" class="nodule-overview">
        <el-col :span="8">
          <div class="overview-card">
            <div class="overview-label">结节数量</div>
            <div class="overview-value">{{ nodules.length }}</div>
            <div class="overview-desc">个结节</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="overview-card">
            <div class="overview-label">TI-RADS分级</div>
            <div class="overview-value">{{ highestTIRADS || '--' }}</div>
            <div class="overview-desc" :class="tiradsClass">{{ tiradsDesc }}</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="overview-card">
            <div class="overview-label">管理建议</div>
            <div class="overview-value">{{ managementPlan }}</div>
            <div class="overview-desc">--</div>
          </div>
        </el-col>
      </el-row>

      <!-- 结节列表 -->
      <div class="nodule-list">
        <h3>结节详情</h3>
        <el-row :gutter="20">
          <el-col :span="12" v-for="nodule in nodules" :key="nodule.id">
            <el-card class="nodule-card" shadow="hover">
              <div class="nodule-header">
                <span class="nodule-name">{{ nodule.location }}</span>
                <el-tag :type="getTIRADSType(nodule.tirads)" size="small">
                  TI-RADS {{ nodule.tirads }}
                </el-tag>
              </div>
              <el-descriptions :column="2" size="small">
                <el-descriptions-item label="大小">{{ nodule.size }}cm</el-descriptions-item>
                <el-descriptions-item label="形态">{{ nodule.shape }}</el-descriptions-item>
                <el-descriptions-item label="回声">{{ nodule.echo }}</el-descriptions-item>
                <el-descriptions-item label="边界">{{ nodule.boundary }}</el-descriptions-item>
                <el-descriptions-item label="血流">{{ nodule.bloodFlow }}</el-descriptions-item>
                <el-descriptions-item label="钙化">{{ nodule.calcification }}</el-descriptions-item>
              </el-descriptions>
              <div class="nodule-actions">
                <el-button size="small" @click="editNodule(nodule)">编辑</el-button>
                <el-button size="small" type="danger" @click="deleteNodule(nodule)">删除</el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- FNA记录 -->
      <div class="fna-records">
        <h3>细针穿刺(FNA)记录</h3>
        <el-table :data="fnaRecords" style="width: 100%">
          <el-table-column prop="date" label="穿刺日期" width="120" />
          <el-table-column prop="location" label="穿刺部位" width="120" />
          <el-table-column prop="result" label="病理结果" width="150" />
          <el-table-column label="Bethesda分类" width="120">
            <template #default="{ row }">
              <el-tag :type="getBethesdaType(row.bethesda)">
                {{ row.bethesda }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="recommendation" label="建议" />
        </el-table>
      </div>

      <!-- 随访计划 -->
      <el-alert
        :title="followUpPlan.title"
        :type="followUpPlan.type"
        :description="followUpPlan.description"
        show-icon
        :closable="false"
        style="margin-top: 20px"
      />
    </el-card>

    <!-- 添加结节对话框 -->
    <el-dialog v-model="showAddDialog" title="添加甲状腺结节" width="700px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="位置">
          <el-select v-model="form.location" placeholder="选择位置">
            <el-option label="左叶上极" value="左叶上极" />
            <el-option label="左叶中极" value="左叶中极" />
            <el-option label="左叶下极" value="左叶下极" />
            <el-option label="右叶上极" value="右叶上极" />
            <el-option label="右叶中极" value="右叶中极" />
            <el-option label="右叶下极" value="右叶下极" />
            <el-option label="峡部" value="峡部" />
          </el-select>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="大小(cm)">
              <el-input v-model="form.size" placeholder="如: 1.5×1.2×1.0" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="TI-RADS分级">
              <el-select v-model="form.tirads" placeholder="选择分级">
                <el-option label="1类-正常" value="1" />
                <el-option label="2类-良性" value="2" />
                <el-option label="3类-可能良性" value="3" />
                <el-option label="4a类-低度可疑" value="4a" />
                <el-option label="4b类-中度可疑" value="4b" />
                <el-option label="4c类-高度可疑" value="4c" />
                <el-option label="5类-高度恶性" value="5" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="形态">
              <el-select v-model="form.shape" placeholder="选择形态">
                <el-option label="规则" value="规则" />
                <el-option label="不规则" value="不规则" />
                <el-option label="纵横比>1" value="纵横比>1" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="回声">
              <el-select v-model="form.echo" placeholder="选择回声">
                <el-option label="等回声" value="等回声" />
                <el-option label="低回声" value="低回声" />
                <el-option label="高回声" value="高回声" />
                <el-option label="混合回声" value="混合回声" />
                <el-option label="无回声" value="无回声" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="边界">
              <el-select v-model="form.boundary" placeholder="选择边界">
                <el-option label="清晰" value="清晰" />
                <el-option label="模糊" value="模糊" />
                <el-option label="微小分叶" value="微小分叶" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="钙化">
              <el-select v-model="form.calcification" placeholder="选择钙化">
                <el-option label="无" value="无" />
                <el-option label="微钙化" value="微钙化" />
                <el-option label="粗钙化" value="粗钙化" />
                <el-option label="环状钙化" value="环状钙化" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="血流">
          <el-select v-model="form.bloodFlow" placeholder="选择血流">
            <el-option label="无血流" value="无血流" />
            <el-option label="周边血流" value="周边血流" />
            <el-option label="内部血流" value="内部血流" />
            <el-option label="丰富血流" value="丰富血流" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.notes" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="addNodule">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

interface ThyroidNodule {
  id: string
  location: string
  size: string
  tirads: string
  shape: string
  echo: string
  boundary: string
  calcification: string
  bloodFlow: string
  notes?: string
}

interface FNARecord {
  id: string
  date: string
  location: string
  result: string
  bethesda: string
  recommendation: string
}

const nodules = ref<ThyroidNodule[]>([])
const fnaRecords = ref<FNARecord[]>([])
const showAddDialog = ref(false)
const form = ref({
  location: '',
  size: '',
  tirads: '',
  shape: '',
  echo: '',
  boundary: '',
  calcification: '',
  bloodFlow: '',
  notes: ''
})

const highestTIRADS = computed(() => {
  if (nodules.value.length === 0) return null
  const grades = nodules.value.map(n => n.tirads)
  const max = Math.max(...grades.map(g => {
    if (g === '4a') return 4.1
    if (g === '4b') return 4.2
    if (g === '4c') return 4.3
    return parseFloat(g)
  }))
  if (max === 4.1) return '4a'
  if (max === 4.2) return '4b'
  if (max === 4.3) return '4c'
  return max.toString()
})

const tiradsClass = computed(() => {
  const grade = highestTIRADS.value
  if (grade === '1' || grade === '2' || grade === '3') return 'status-benign'
  if (grade === '4a' || grade === '4b') return 'status-suspicious'
  return 'status-malignant'
})

const tiradsDesc = computed(() => {
  const grade = highestTIRADS.value
  if (grade === '1' || grade === '2') return '良性可能'
  if (grade === '3') return '可能良性'
  if (grade === '4a' || grade === '4b') return '可疑恶性'
  return '高度恶性风险'
})

const managementPlan = computed(() => {
  const grade = highestTIRADS.value
  if (!grade) return '--'
  if (grade === '1' || grade === '2') return '定期随访'
  if (grade === '3') return '12个月复查'
  if (grade === '4a') return '6个月复查或FNA'
  if (grade === '4b') return '建议FNA'
  return '建议FNA或手术'
})

const followUpPlan = computed(() => {
  const grade = highestTIRADS.value
  if (!grade) {
    return { title: '待评估', type: 'info', description: '请添加结节信息' }
  }
  if (grade === '1' || grade === '2') {
    return { title: '定期随访', type: 'success', description: '建议12-24个月复查超声' }
  }
  if (grade === '3') {
    return { title: '短期随访', type: 'warning', description: '建议6-12个月复查超声' }
  }
  return { title: '积极评估', type: 'error', description: '建议细针穿刺或手术切除' }
})

const getTIRADSType = (tirads: string) => {
  if (tirads === '1' || tirads === '2') return 'success'
  if (tirads === '3') return ''
  if (tirads === '4a') return 'warning'
  return 'danger'
}

const getBethesdaType = (bethesda: string) => {
  if (bethesda === 'I' || bethesda === 'II') return 'success'
  if (bethesda === 'III' || bethesda === 'IV') return 'warning'
  return 'danger'
}

const loadData = async () => {
  nodules.value = [
    {
      id: '1',
      location: '右叶中极',
      size: '1.5×1.2×1.0',
      tirads: '4a',
      shape: '规则',
      echo: '低回声',
      boundary: '清晰',
      calcification: '微钙化',
      bloodFlow: '周边血流',
      notes: '建议6个月复查'
    }
  ]

  fnaRecords.value = [
    {
      id: '1',
      date: '2026-03-15',
      location: '右叶中极结节',
      result: '良性滤泡细胞',
      bethesda: 'II',
      recommendation: '12个月后复查超声'
    }
  ]
}

const addNodule = async () => {
  try {
    const newNodule: ThyroidNodule = {
      id: Date.now().toString(),
      ...form.value
    }
    nodules.value.push(newNodule)
    ElMessage.success('添加成功')
    showAddDialog.value = false
    resetForm()
  } catch (error) {
    ElMessage.error('添加失败')
  }
}

const editNodule = (nodule: ThyroidNodule) => {
  ElMessage.info(`编辑结节: ${nodule.location}`)
}

const deleteNodule = async (nodule: ThyroidNodule) => {
  try {
    await ElMessageBox.confirm('确定删除此结节记录？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    nodules.value = nodules.value.filter(n => n.id !== nodule.id)
    ElMessage.success('删除成功')
  } catch {
    // 用户取消
  }
}

const resetForm = () => {
  form.value = {
    location: '',
    size: '',
    tirads: '',
    shape: '',
    echo: '',
    boundary: '',
    calcification: '',
    bloodFlow: '',
    notes: ''
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.thyroid-nodule-management {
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

.nodule-overview {
  margin-bottom: 20px;
}

.overview-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
}

.overview-label {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 10px;
}

.overview-value {
  font-size: 28px;
  font-weight: bold;
  margin-bottom: 5px;
}

.overview-desc {
  font-size: 12px;
  opacity: 0.8;
}

.status-benign { color: #67C23A; font-weight: bold; }
.status-suspicious { color: #E6A23C; font-weight: bold; }
.status-malignant { color: #F56C6C; font-weight: bold; }

.nodule-list {
  margin: 20px 0;
}

.nodule-list h3 {
  margin-bottom: 15px;
  color: #409EFF;
}

.nodule-card {
  margin-bottom: 15px;
}

.nodule-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.nodule-name {
  font-size: 16px;
  font-weight: bold;
}

.nodule-actions {
  margin-top: 15px;
  text-align: right;
}

.fna-records {
  margin-top: 30px;
}

.fna-records h3 {
  margin-bottom: 15px;
  color: #409EFF;
}
</style>

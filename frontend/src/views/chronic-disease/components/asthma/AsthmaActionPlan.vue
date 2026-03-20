<template>
  <div class="asthma-action-plan">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">哮喘行动计划</span>
          <el-button type="primary" size="small" @click="showEditDialog = true">
            <el-icon><Edit /></el-icon>
            编辑计划
          </el-button>
        </div>
      </template>

      <!-- 三区管理 -->
      <div class="action-zones">
        <h3>三区管理方案</h3>
        <el-row :gutter="20">
          <!-- 绿区 - 控制良好 -->
          <el-col :span="8">
            <div class="zone-card green-zone">
              <div class="zone-header">
                <div class="zone-icon">🟢</div>
                <div class="zone-title">绿区 - 控制良好</div>
              </div>
              <div class="zone-criteria">
                <div class="criteria-title">识别标准：</div>
                <ul>
                  <li>无症状或轻微症状</li>
                  <li>夜间不憋醒</li>
                  <li>日常活动不受限</li>
                  <li>PEF ≥ 80%预计值</li>
                </ul>
              </div>
              <div class="zone-action">
                <div class="action-title">行动计划：</div>
                <ol>
                  <li>继续常规控制药物治疗</li>
                  <li>避免已知触发因素</li>
                  <li>定期复查</li>
                </ol>
              </div>
            </div>
          </el-col>

          <!-- 黄区 - 警告 -->
          <el-col :span="8">
            <div class="zone-card yellow-zone">
              <div class="zone-header">
                <div class="zone-icon">🟡</div>
                <div class="zone-title">黄区 - 警告</div>
              </div>
              <div class="zone-criteria">
                <div class="criteria-title">识别标准：</div>
                <ul>
                  <li>症状加重</li>
                  <li>夜间憋醒</li>
                  <li>活动受限</li>
                  <li>PEF 50-80%预计值</li>
                </ul>
              </div>
              <div class="zone-action">
                <div class="action-title">行动计划：</div>
                <ol>
                  <li>立即使用缓解药物</li>
                  <li>增加控制药物剂量</li>
                  <li>如24小时无改善，就医</li>
                </ol>
              </div>
            </div>
          </el-col>

          <!-- 红区 - 危险 -->
          <el-col :span="8">
            <div class="zone-card red-zone">
              <div class="zone-header">
                <div class="zone-icon">🔴</div>
                <div class="zone-title">红区 - 危险</div>
              </div>
              <div class="zone-criteria">
                <div class="criteria-title">识别标准：</div>
                <ul>
                  <li>严重呼吸困难</li>
                  <li>说话困难</li>
                  <li>嘴唇/指甲发绀</li>
                  <li>PEF < 50%预计值</li>
                </ul>
              </div>
              <div class="zone-action">
                <div class="action-title">行动计划：</div>
                <ol>
                  <li>立即使用缓解药物</li>
                  <li>立即拨打120或就医</li>
                  <li>保持坐位，放松呼吸</li>
                </ol>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>

      <!-- PEF监测 -->
      <div class="pef-monitoring">
        <h3>呼气峰流速(PEF)监测</h3>
        <el-row :gutter="20">
          <el-col :span="12">
            <div class="pef-card">
              <div class="pef-label">个人最佳PEF</div>
              <div class="pef-value">{{ personalBestPEF }}</div>
              <div class="pef-unit">L/min</div>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="pef-card">
              <div class="pef-label">当前PEF</div>
              <div class="pef-value" :class="pefZoneClass">{{ currentPEF }}</div>
              <div class="pef-unit">L/min ({{ pefPercent }}%)</div>
            </div>
          </el-col>
        </el-row>
      </div>

      <!-- 触发因素 -->
      <div class="triggers">
        <h3>已知触发因素</h3>
        <el-tag
          v-for="trigger in triggers"
          :key="trigger"
          size="large"
          style="margin: 5px"
        >
          {{ trigger }}
        </el-tag>
      </div>

      <!-- 紧急联系 -->
      <el-card class="emergency-contact" shadow="never">
        <div class="emergency-title">紧急联系方式</div>
        <el-row :gutter="20">
          <el-col :span="8">
            <div class="contact-item">
              <el-icon><Phone /></el-icon>
              <span>急救电话：120</span>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="contact-item">
              <el-icon><User /></el-icon>
              <span>主治医生：{{ doctorName }}</span>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="contact-item">
              <el-icon><Location /></el-icon>
              <span>最近医院：{{ nearestHospital }}</span>
            </div>
          </el-col>
        </el-row>
      </el-card>
    </el-card>

    <!-- 编辑计划对话框 -->
    <el-dialog v-model="showEditDialog" title="编辑哮喘行动计划" width="600px">
      <el-form :model="planForm" label-width="140px">
        <el-form-item label="个人最佳PEF">
          <el-input v-model="planForm.personalBestPEF" placeholder="L/min" />
        </el-form-item>
        <el-form-item label="触发因素">
          <el-select v-model="planForm.triggers" multiple placeholder="选择触发因素">
            <el-option label="花粉" value="花粉" />
            <el-option label="尘螨" value="尘螨" />
            <el-option label="宠物毛发" value="宠物毛发" />
            <el-option label="冷空气" value="冷空气" />
            <el-option label="运动" value="运动" />
            <el-option label="烟雾" value="烟雾" />
            <el-option label="感染" value="感染" />
            <el-option label="情绪波动" value="情绪波动" />
          </el-select>
        </el-form-item>
        <el-form-item label="主治医生">
          <el-input v-model="planForm.doctorName" />
        </el-form-item>
        <el-form-item label="最近医院">
          <el-input v-model="planForm.nearestHospital" />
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
import { Edit, Phone, User, Location } from '@element-plus/icons-vue'

const showEditDialog = ref(false)
const personalBestPEF = ref('450')
const currentPEF = ref('380')
const doctorName = ref('王医生')
const nearestHospital = ref('北京协和医院')
const triggers = ref(['花粉', '尘螨', '冷空气'])

const planForm = ref({
  personalBestPEF: '',
  triggers: [] as string[],
  doctorName: '',
  nearestHospital: '',
  notes: ''
})

const pefPercent = computed(() => {
  if (!personalBestPEF.value || !currentPEF.value) return '--'
  return Math.round((parseFloat(currentPEF.value) / parseFloat(personalBestPEF.value)) * 100)
})

const pefZoneClass = computed(() => {
  const percent = pefPercent.value
  if (percent === '--') return ''
  if (percent >= 80) return 'zone-green'
  if (percent >= 50) return 'zone-yellow'
  return 'zone-red'
})

const savePlan = async () => {
  try {
    ElMessage.success('计划保存成功')
    showEditDialog.value = false
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

onMounted(() => {
  planForm.value = {
    personalBestPEF: personalBestPEF.value,
    triggers: triggers.value,
    doctorName: doctorName.value,
    nearestHospital: nearestHospital.value,
    notes: ''
  }
})
</script>

<style scoped>
.asthma-action-plan {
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

.action-zones {
  margin: 20px 0;
}

.action-zones h3 {
  margin-bottom: 15px;
  color: #409EFF;
}

.zone-card {
  padding: 20px;
  border-radius: 8px;
  height: 100%;
}

.green-zone { background: #f0f9ff; border: 2px solid #67C23A; }
.yellow-zone { background: #fdf6ec; border: 2px solid #E6A23C; }
.red-zone { background: #fef0f0; border: 2px solid #F56C6C; }

.zone-header {
  text-align: center;
  margin-bottom: 15px;
}

.zone-icon {
  font-size: 32px;
  margin-bottom: 10px;
}

.zone-title {
  font-size: 16px;
  font-weight: bold;
}

.criteria-title,
.action-title {
  font-weight: bold;
  margin-bottom: 10px;
  color: #606266;
}

.zone-criteria ul,
.zone-action ol {
  margin: 0;
  padding-left: 20px;
  font-size: 13px;
  line-height: 1.8;
}

.pef-monitoring {
  margin: 30px 0;
}

.pef-monitoring h3 {
  margin-bottom: 15px;
  color: #409EFF;
}

.pef-card {
  text-align: center;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-radius: 8px;
}

.pef-label {
  font-size: 14px;
  margin-bottom: 10px;
}

.pef-value {
  font-size: 36px;
  font-weight: bold;
  margin-bottom: 5px;
}

.zone-green { color: #67C23A; }
.zone-yellow { color: #E6A23C; }
.zone-red { color: #F56C6C; }

.pef-unit {
  font-size: 12px;
  opacity: 0.8;
}

.triggers {
  margin: 30px 0;
}

.triggers h3 {
  margin-bottom: 15px;
  color: #409EFF;
}

.emergency-contact {
  margin-top: 20px;
  background: #fef0f0;
}

.emergency-title {
  font-size: 16px;
  font-weight: bold;
  color: #F56C6C;
  margin-bottom: 15px;
}

.contact-item {
  display: flex;
  align-items: center;
  gap: 10px;
}
</style>

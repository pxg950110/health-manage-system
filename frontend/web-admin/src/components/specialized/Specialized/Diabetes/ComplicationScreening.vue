<template>
  <div class="complication-screening">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>并发症筛查</span>
          <el-button type="primary" @click="showAddDialog = true">添加筛查</el-button>
        </div>
      </template>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card shadow="hover" class="screening-card">
            <template #header>
              <span>视网膜病变筛查</span>
            </template>
            <el-descriptions :column="1">
              <el-descriptions-item label="筛查日期">{{ retinopathy.date }}</el-descriptions-item>
              <el-descriptions-item label="结果">
                <el-tag :type="retinopathy.normal ? 'success' : 'danger'">
                  {{ retinopathy.normal ? '正常' : '异常' }}
                </el-tag>
              </el-descriptions-item>
            </el-descriptions>
          </el-card>
        </el-col>
        
        <el-col :span="12">
          <el-card shadow="hover" class="screening-card">
            <template #header>
              <span>肾病筛查</span>
            </template>
            <el-descriptions :column="1">
              <el-descriptions-item label="尿微量白蛋白">{{ nephropathy.albumin }} mg/L</el-descriptions-item>
              <el-descriptions-item label="eGFR">{{ nephropathy.eGFR }} ml/min</el-descriptions-item>
            </el-descriptions>
          </el-card>
        </el-col>
      </el-row>
      
      <el-row :gutter="20" style="margin-top: 20px;">
        <el-col :span="12">
          <el-card shadow="hover" class="screening-card">
            <template #header>
              <span>神经病变筛查</span>
            </template>
            <el-descriptions :column="1">
              <el-descriptions-item label="筛查日期">{{ neuropathy.date }}</el-descriptions-item>
              <el-descriptions-item label="结果">
                <el-tag :type="neuropathy.normal ? 'success' : 'warning'">
                  {{ neuropathy.normal ? '正常' : '异常' }}
                </el-tag>
              </el-descriptions-item>
            </el-descriptions>
          </el-card>
        </el-col>
        
        <el-col :span="12">
          <el-card shadow="hover" class="screening-card">
            <template #header>
              <span>糖尿病足筛查</span>
            </template>
            <el-descriptions :column="1">
              <el-descriptions-item label="筛查日期">{{ foot.date }}</el-descriptions-item>
              <el-descriptions-item label="风险等级">
                <el-tag :type="getRiskType(foot.risk)">
                  {{ foot.risk }}级风险
                </el-tag>
              </el-descriptions-item>
            </el-descriptions>
          </el-card>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'

const retinopathy = ref({
  date: '2024-01-15',
  normal: true
})

const nephropathy = ref({
  albumin: 15,
  eGFR: 95
})

const neuropathy = ref({
  date: '2024-01-15',
  normal: true
})

const foot = ref({
  date: '2024-01-15',
  risk: 1
})

const showAddDialog = ref(false)

const getRiskType = (risk: number) => {
  const map = { 0: 'success', 1: 'info', 2: 'warning', 3: 'danger' }
  return map[risk] || 'info'
}

onMounted(() => {
  // 加载筛查数据
})
</script>

<style scoped>
.complication-screening {
  padding: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.screening-card {
  height: 100%;
}
</style>

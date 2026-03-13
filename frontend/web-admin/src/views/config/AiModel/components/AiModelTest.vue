<template>
  <div class="ai-model-test">
    <el-row :gutter="20">
      <!-- 输入区域 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>输入</span>
              <el-button type="primary" size="small" @click="handleTest" :loading="testing">
                <el-icon><VideoPlay /></el-icon>
                运行测试
              </el-button>
            </div>
          </template>

          <el-form :model="testForm" label-width="100px">
            <el-form-item label="患者姓名">
              <el-input v-model="testForm.patientName" placeholder="张三" />
            </el-form-item>

            <el-form-item label="年龄">
              <el-input-number v-model="testForm.age" :min="0" :max="150" />
            </el-form-item>

            <el-form-item label="性别">
              <el-radio-group v-model="testForm.gender">
                <el-radio label="男">男</el-radio>
                <el-radio label="女">女</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-form-item label="慢病类型">
              <el-select v-model="testForm.diseases" multiple placeholder="请选择">
                <el-option label="高血压" value="高血压" />
                <el-option label="糖尿病" value="糖尿病" />
                <el-option label="冠心病" value="冠心病" />
              </el-select>
            </el-form-item>

            <el-form-item label="健康数据">
              <el-input
                v-model="testForm.healthData"
                type="textarea"
                :rows="6"
                placeholder="输入健康数据，如：血压、血糖等"
              />
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <!-- 输出区域 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>输出</span>
              <el-button
                size="small"
                @click="handleCopy"
                :disabled="!testResult"
              >
                <el-icon><DocumentCopy /></el-icon>
                复制
              </el-button>
            </div>
          </template>

          <div v-if="testResult" class="result-area">
            <div class="result-meta">
              <el-tag type="info">响应时间: {{ responseTime }}ms</el-tag>
              <el-tag type="info" style="margin-left: 8px">
                Tokens: {{ totalTokens }}
              </el-tag>
              <el-tag type="success" style="margin-left: 8px">
                成本: ${{ cost }}
              </el-tag>
            </div>

            <el-divider />

            <div class="result-content" v-html="formatMarkdown(testResult)" />
          </div>

          <el-empty v-else description="运行测试后显示结果" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 测试历史 -->
    <el-card style="margin-top: 20px">
      <template #header>
        <span>测试历史</span>
      </template>

      <el-table :data="testHistory" border stripe max-height="300">
        <el-table-column prop="time" label="时间" width="160" />
        <el-table-column prop="input" label="输入" min-width="200" show-overflow-tooltip />
        <el-table-column prop="output" label="输出" min-width="200" show-overflow-tooltip />
        <el-table-column prop="responseTime" label="响应时间(ms)" width="120" />
        <el-table-column prop="tokens" label="Tokens" width="100" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleViewDetail(row)">
              查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { VideoPlay, DocumentCopy } from '@element-plus/icons-vue'

interface Props {
  modelId: number
}

const props = defineProps<Props>()

const testing = ref(false)
const testResult = ref('')
const responseTime = ref(0)
const totalTokens = ref(0)
const cost = ref(0)

const testForm = reactive({
  patientName: '张三',
  age: 65,
  gender: '男',
  diseases: ['高血压'],
  healthData: '血压: 145/95 mmHg\n血糖: 7.2 mmol/L\n心率: 78次/分'
})

const testHistory = ref<any[]>([
  {
    time: '2026-02-27 18:30:00',
    input: '张三, 65岁, 高血压',
    output: '风险评估结果：中风险...',
    responseTime: 2500,
    tokens: 450
  }
])

const handleTest = async () => {
  testing.value = true
  try {
    // TODO: 调用API
    await new Promise(resolve => setTimeout(resolve, 2500))

    testResult.value = `## 健康风险评估报告

**患者信息**
- 姓名：${testForm.patientName}
- 年龄：${testForm.age}岁
- 性别：${testForm.gender}
- 慢病类型：${testForm.diseases.join('、')}

**风险等级：中风险** ⚠️

**评估依据**
1. 血压偏高（145/95 mmHg），超过正常值
2. 空腹血糖偏高（7.2 mmol/L），接近糖尿病诊断标准
3. 心率正常（78次/分）

**健康建议**
1. **血压管理**
   - 坚持按时服用降压药物
   - 每天监测血压，建议早晚各一次
   - 低盐饮食，每日盐摄入量<6g

2. **血糖控制**
   - 控制碳水化合物摄入
   - 适当运动，每周至少150分钟中等强度运动
   - 定期监测血糖

3. **生活方式**
   - 戒烟限酒
   - 保持规律作息
   - 避免过度劳累

**下次随访建议**
- 建议2周后复查血压
- 建议1个月后复查空腹血糖
- 如出现头晕、心悸等症状，及时就医

---
*本评估结果仅供参考，不作为医疗诊断依据。如有不适，请及时就医。*`

    responseTime.value = 2500
    totalTokens.value = 450
    cost.value = 0.012

    ElMessage.success('测试完成')
  } catch (error) {
    ElMessage.error('测试失败')
  } finally {
    testing.value = false
  }
}

const handleCopy = () => {
  navigator.clipboard.writeText(testResult.value)
  ElMessage.success('已复制到剪贴板')
}

const handleViewDetail = (row: any) => {
  testResult.value = row.output
}

const formatMarkdown = (text: string) => {
  // 简单的Markdown格式化
  return text
    .replace(/### /g, '<h3>')
    .replace(/## /g, '<h2>')
    .replace(/# /g, '<h1>')
    .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
    .replace(/\n/g, '<br>')
}
</script>

<style scoped lang="scss">
.ai-model-test {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .result-area {
    .result-meta {
      display: flex;
      align-items: center;
    }

    .result-content {
      margin-top: 16px;
      padding: 16px;
      background: var(--color-bg-page);
      border-radius: 4px;
      line-height: 1.8;
      max-height: 400px;
      overflow-y: auto;
    }
  }
}
</style>

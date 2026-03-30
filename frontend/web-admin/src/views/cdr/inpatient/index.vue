<template>
  <div class="inpatient-list">
    <el-card class="header-card">
      <div class="header-content">
        <div class="title">
          <el-icon :size="24"><Hospital /></el-icon>
          <span>住院记录</span>
        </div>
        <div class="desc">查看住院病历、手术记录、医嘱、费用清单等</div>
      </div>
    </el-card>

    <el-card class="filter-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="进行中" value="active" />
            <el-option label="已出院" value="discharged" />
          </el-select>
        </el-form-item>
        <el-form-item label="入院日期">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <div class="record-list" v-loading="loading">
      <div 
        v-for="record in recordList" 
        :key="record.id" 
        class="record-card"
        :class="{ 'active': record.status === 'active' }"
        @click="viewDetail(record)"
      >
        <div class="record-header">
          <div class="admission-info">
            <span class="admission-no">住院号: {{ record.admissionId }}</span>
            <el-tag 
              :type="record.status === 'active' ? 'success' : 'info'" 
              size="small"
            >
              {{ record.status === 'active' ? '进行中' : '已出院' }}
            </el-tag>
          </div>
        </div>
        
        <div class="record-body">
          <div class="main-info">
            <div class="dept-info">
              <span class="label">科室:</span>
              <span class="value">{{ record.deptName }}</span>
              <span class="bed">床位: {{ record.bedNo }}</span>
            </div>
            <div class="date-info">
              <div class="date-row">
                <span class="label">入院:</span>
                <span>{{ record.admissionDate }}</span>
              </div>
              <div class="date-row" v-if="record.dischargeDate">
                <span class="label">出院:</span>
                <span>{{ record.dischargeDate }}</span>
              </div>
              <div class="days">
                住院 <span class="highlight">{{ record.hospitalDays }}</span> 天
              </div>
            </div>
          </div>
          
          <div class="diagnosis-info">
            <div class="diagnosis-row" v-if="record.admissionDiagnosis">
              <span class="label">入院诊断:</span>
              <span class="value">{{ record.admissionDiagnosis }}</span>
            </div>
            <div class="diagnosis-row" v-if="record.dischargeDiagnosis">
              <span class="label">出院诊断:</span>
              <span class="value highlight">{{ record.dischargeDiagnosis }}</span>
            </div>
          </div>
          
          <div class="surgery-info" v-if="record.surgeryName">
            <el-icon><Operation /></el-icon>
            <span>手术: {{ record.surgeryName }}</span>
          </div>
        </div>
        
        <div class="record-footer">
          <div class="cost">
            <span class="label">总费用:</span>
            <span class="amount">¥{{ formatMoney(record.totalFee) }}</span>
            <div class="cost-detail">
              医保 ¥{{ formatMoney(record.insurancePay) }} 
              / 自费 ¥{{ formatMoney(record.selfPay) }}
            </div>
          </div>
        </div>
        
        <div class="record-action">
          <el-icon><ArrowRight /></el-icon>
        </div>
      </div>
      
      <el-empty v-if="!loading && recordList.length === 0" description="暂无住院记录" />
    </div>

    <el-pagination
      v-model:current-page="pagination.page"
      v-model:page-size="pagination.size"
      :total="pagination.total"
      :page-sizes="[10, 20, 50]"
      layout="total, sizes, prev, pager, next"
      @size-change="handleSearch"
      @current-change="handleSearch"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Hospital, Operation, ArrowRight } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const recordList = ref([])

const searchForm = reactive({
  status: '',
  dateRange: []
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

onMounted(() => {
  loadData()
})

const loadData = async () => {
  loading.value = true
  try {
    // TODO: 调用 API
    // 模拟数据
    recordList.value = [
      {
        id: 1,
        admissionId: 'ADM2024010001',
        status: 'discharged',
        deptName: '心血管内科',
        bedNo: '301-1',
        admissionDate: '2024-01-20',
        dischargeDate: '2024-01-28',
        hospitalDays: 8,
        admissionDiagnosis: '冠心病',
        dischargeDiagnosis: '冠心病、高血压3级',
        surgeryName: '冠脉造影+支架植入术',
        totalFee: 6330,
        insurancePay: 5064,
        selfPay: 1266
      },
      {
        id: 2,
        admissionId: 'ADM2024030001',
        status: 'discharged',
        deptName: '消化内科',
        bedNo: '205-3',
        admissionDate: '2024-03-01',
        dischargeDate: '2024-03-15',
        hospitalDays: 14,
        admissionDiagnosis: '胃溃疡',
        dischargeDiagnosis: '胃溃疡、幽门螺杆菌感染',
        surgeryName: '胃镜下止血术',
        totalFee: 30040,
        insurancePay: 24032,
        selfPay: 6008
      }
    ]
    pagination.total = 2
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadData()
}

const handleReset = () => {
  searchForm.status = ''
  searchForm.dateRange = []
  handleSearch()
}

const viewDetail = (record: any) => {
  router.push(`/cdr/inpatient/${record.id}`)
}

const formatMoney = (value: number) => {
  if (!value) return '0.00'
  return value.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}
</script>

<style scoped lang="scss">
.inpatient-list {
  padding: 20px;

  .header-card {
    margin-bottom: 20px;
    background: linear-gradient(135deg, #3B82F6 0%, #60A5FA 100%);

    .header-content {
      color: white;

      .title {
        display: flex;
        align-items: center;
        gap: 10px;
        font-size: 20px;
        font-weight: 600;
        margin-bottom: 8px;
      }

      .desc {
        font-size: 14px;
        opacity: 0.9;
      }
    }
  }

  .filter-card {
    margin-bottom: 20px;
  }

  .record-list {
    .record-card {
      background: var(--color-bg-elevated);
      border-radius: 8px;
      padding: 20px;
      margin-bottom: 15px;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
      cursor: pointer;
      position: relative;
      transition: all 0.3s;
      border-left: 4px solid #409eff;

      &.active {
        border-left-color: #3B82F6;
        background: linear-gradient(to right, rgba(59, 130, 246, 0.05) 0%, var(--color-bg-elevated) 30%);
      }

      &:hover {
        box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
        transform: translateY(-2px);
      }

      .record-header {
        margin-bottom: 15px;

        .admission-info {
          display: flex;
          align-items: center;
          gap: 15px;

          .admission-no {
            font-size: 14px;
            color: var(--color-text-secondary);
          }
        }
      }

      .record-body {
        .main-info {
          display: flex;
          justify-content: space-between;
          margin-bottom: 15px;
          padding-bottom: 15px;
          border-bottom: 1px dashed var(--color-border-light);

          .dept-info {
            .label {
              color: var(--color-text-tertiary);
            }

            .value {
              font-weight: 600;
              color: var(--color-text-primary);
              margin-right: 15px;
            }

            .bed {
              color: var(--color-text-tertiary);
              font-size: 13px;
            }
          }

          .date-info {
            text-align: right;
            font-size: 13px;

            .date-row {
              margin-bottom: 5px;

              .label {
                color: var(--color-text-tertiary);
              }
            }

            .days {
              margin-top: 8px;
              font-size: 14px;

              .highlight {
                font-size: 18px;
                font-weight: 600;
                color: #409eff;
              }
            }
          }
        }

        .diagnosis-info {
          margin-bottom: 15px;

          .diagnosis-row {
            margin-bottom: 8px;

            .label {
              color: var(--color-text-tertiary);
              font-size: 13px;
            }

            .value {
              margin-left: 8px;

              &.highlight {
                color: #e6a23c;
                font-weight: 500;
              }
            }
          }
        }

        .surgery-info {
          display: flex;
          align-items: center;
          gap: 8px;
          padding: 10px;
          background: #fdf6ec;
          border-radius: 4px;
          color: #e6a23c;
          font-size: 14px;
        }
      }

      .record-footer {
        margin-top: 15px;
        padding-top: 15px;
        border-top: 1px solid var(--color-border-light);

        .cost {
          .label {
            color: var(--color-text-tertiary);
          }

          .amount {
            font-size: 20px;
            font-weight: 600;
            color: #f56c6c;
            margin-left: 8px;
          }

          .cost-detail {
            font-size: 12px;
            color: var(--color-text-tertiary);
            margin-top: 5px;
          }
        }
      }

      .record-action {
        position: absolute;
        right: 20px;
        top: 50%;
        transform: translateY(-50%);
        color: #c0c4cc;
      }
    }
  }

  .el-pagination {
    justify-content: center;
    margin-top: 20px;
  }
}
</style>

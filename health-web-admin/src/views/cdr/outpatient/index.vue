<template>
  <div class="outpatient-list">
    <el-card class="header-card">
      <div class="header-content">
        <div class="title">
          <el-icon :size="24"><FirstAidKit /></el-icon>
          <span>门诊记录</span>
        </div>
        <div class="desc">查看历史门诊就诊记录、处方、检查检验报告</div>
      </div>
    </el-card>

    <el-card class="filter-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="就诊日期">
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
        <el-form-item label="科室">
          <el-select v-model="searchForm.dept" placeholder="全部科室" clearable style="width: 150px">
            <el-option label="内分泌科" value="内分泌科" />
            <el-option label="心血管内科" value="心血管内科" />
            <el-option label="消化内科" value="消化内科" />
            <el-option label="呼吸内科" value="呼吸内科" />
          </el-select>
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
        @click="viewDetail(record)"
      >
        <div class="record-header">
          <div class="date">
            <el-icon><Calendar /></el-icon>
            {{ record.visitDate }} {{ record.visitTime || '09:30' }}
          </div>
          <el-tag type="primary" size="small">{{ record.examType || '普通门诊' }}</el-tag>
        </div>
        
        <div class="record-body">
          <div class="info-row">
            <span class="label">科室:</span>
            <span class="value">{{ record.deptName }}</span>
          </div>
          <div class="info-row">
            <span class="label">医生:</span>
            <span class="value">{{ record.doctorName }}</span>
          </div>
          <div class="info-row" v-if="record.diagnosis">
            <span class="label">诊断:</span>
            <span class="value diagnosis">{{ record.diagnosis }}</span>
          </div>
        </div>
        
        <div class="record-footer">
          <div class="tags">
            <el-tag v-if="record.prescriptionCount > 0" type="success" size="small">
              处方 {{ record.prescriptionCount }}种
            </el-tag>
            <el-tag v-if="record.examCount > 0" type="warning" size="small">
              检查 {{ record.examCount }}项
            </el-tag>
            <el-tag v-if="record.labCount > 0" type="info" size="small">
              检验 {{ record.labCount }}项
            </el-tag>
          </div>
          <div class="cost">
            费用: <span class="amount">¥{{ record.totalFee }}</span>
          </div>
        </div>
        
        <div class="record-action">
          <el-icon><ArrowRight /></el-icon>
        </div>
      </div>
      
      <el-empty v-if="!loading && recordList.length === 0" description="暂无门诊记录" />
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
import { FirstAidKit, Calendar, ArrowRight } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const recordList = ref([])

const searchForm = reactive({
  dateRange: [],
  dept: ''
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
        visitDate: '2024-01-15',
        visitTime: '09:30',
        deptName: '内分泌科',
        doctorName: '李医生',
        diagnosis: '2型糖尿病',
        prescriptionCount: 3,
        examCount: 0,
        labCount: 4,
        totalFee: '686.50'
      },
      {
        id: 2,
        visitDate: '2024-01-10',
        visitTime: '14:20',
        deptName: '心血管内科',
        doctorName: '王医生',
        diagnosis: '高血压',
        prescriptionCount: 2,
        examCount: 2,
        labCount: 1,
        totalFee: '1,230.00'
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
  searchForm.dateRange = []
  searchForm.dept = ''
  handleSearch()
}

const viewDetail = (record: any) => {
  router.push(`/cdr/outpatient/${record.id}`)
}
</script>

<style scoped lang="scss">
.outpatient-list {
  padding: 20px;

  .header-card {
    margin-bottom: 20px;
    background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);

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

      &:hover {
        box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
        transform: translateY(-2px);
      }

      .record-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 15px;

        .date {
          display: flex;
          align-items: center;
          gap: 8px;
          font-size: 16px;
          font-weight: 600;
          color: var(--color-text-primary);
        }
      }

      .record-body {
        .info-row {
          display: flex;
          margin-bottom: 8px;

          .label {
            width: 60px;
            color: var(--color-text-tertiary);
          }

          .value {
            flex: 1;
            color: var(--color-text-secondary);

            &.diagnosis {
              color: #409eff;
              font-weight: 500;
            }
          }
        }
      }

      .record-footer {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-top: 15px;
        padding-top: 15px;
        border-top: 1px solid var(--color-border-light);

        .tags {
          display: flex;
          gap: 8px;
        }

        .cost {
          font-size: 14px;
          color: var(--color-text-tertiary);

          .amount {
            font-size: 18px;
            font-weight: 600;
            color: #f56c6c;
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

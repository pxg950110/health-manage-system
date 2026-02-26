<template>
  <div class="health-exam-list">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="体检类型">
          <el-select v-model="searchForm.examType" placeholder="全部" clearable style="width: 150px">
            <el-option label="常规体检" value="常规体检" />
            <el-option label="年度体检" value="年度体检" />
            <el-option label="入职体检" value="入职体检" />
          </el-select>
        </el-form-item>
        <el-form-item label="体检日期">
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
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>体检记录</span>
          <el-button type="primary" size="small">导出</el-button>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="examList"
        stripe
        style="width: 100%"
        @row-click="handleRowClick"
      >
        <el-table-column prop="examNo" label="体检编号" width="150" />
        <el-table-column prop="examType" label="体检类型" width="100" />
        <el-table-column prop="examDate" label="体检日期" width="120" />
        <el-table-column prop="examOrg" label="体检机构" min-width="200" />
        <el-table-column prop="totalScore" label="综合评分" width="100">
          <template #default="{ row }">
            <span :class="getScoreClass(row.totalScore)">{{ row.totalScore }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="abnormalCount" label="异常项" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.abnormalCount > 0" type="danger" size="small">
              {{ row.abnormalCount }}项
            </el-tag>
            <el-tag v-else type="success" size="small">正常</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 'completed' ? 'success' : 'info'" size="small">
              {{ row.status === 'completed' ? '已完成' : '进行中' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="viewDetail(row)">
              查看详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        class="pagination"
        @size-change="handleSearch"
        @current-change="handleSearch"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { getHealthExamList } from '@/api/health-exam'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const examList = ref([])

const searchForm = reactive({
  examType: '',
  dateRange: [] as string[]
})

const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

onMounted(() => {
  handleSearch()
})

const handleSearch = async () => {
  loading.value = true
  try {
    const params = {
      patientId: route.query.patientId,
      examType: searchForm.examType || undefined,
      startDate: searchForm.dateRange?.[0],
      endDate: searchForm.dateRange?.[1],
      page: pagination.page,
      size: pagination.size
    }
    const res = await getHealthExamList(params)
    examList.value = res.data.list
    pagination.total = res.data.total
  } catch (error) {
    console.error('获取体检列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  searchForm.examType = ''
  searchForm.dateRange = []
  pagination.page = 1
  handleSearch()
}

const handleRowClick = (row: any) => {
  viewDetail(row)
}

const viewDetail = (row: any) => {
  router.push(`/health-exams/${row.id}`)
}

const getScoreClass = (score: number) => {
  if (score >= 90) return 'score-excellent'
  if (score >= 80) return 'score-good'
  if (score >= 70) return 'score-normal'
  return 'score-warning'
}
</script>

<style scoped lang="scss">
.health-exam-list {
  padding: 20px;

  .search-card {
    margin-bottom: 20px;
  }

  .table-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }

  .pagination {
    margin-top: 20px;
    justify-content: flex-end;
  }

  .score-excellent {
    color: #67c23a;
    font-weight: bold;
  }

  .score-good {
    color: #409eff;
    font-weight: bold;
  }

  .score-normal {
    color: #e6a23c;
  }

  .score-warning {
    color: #f56c6c;
    font-weight: bold;
  }
}
</style>

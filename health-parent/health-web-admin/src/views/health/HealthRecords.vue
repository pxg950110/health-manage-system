<template>
  <main-layout>
    <h-card class="health-records">
      <template #header>
        <span>健康档案</span>
      </template>
      <template #extra>
        <el-button type="primary" :icon="Plus">新建档案</el-button>
      </template>

      <!-- 搜索区域 -->
      <div class="search-bar">
        <el-input
          v-model="searchText"
          placeholder="搜索患者姓名、档案号"
          :prefix-icon="Search"
          style="width: 300px"
        />
        <el-button type="primary" @click="handleSearch">搜索</el-button>
      </div>

      <!-- 档案列表 -->
      <h-table
        :data="patientList"
        :columns="columns"
        :total="total"
        @selection-change="handleSelectionChange"
      >
        <template #avatar="{ row }">
          <el-avatar :size="32">{{ row.name[0] }}</el-avatar>
        </template>
        <template #tags="{ row }">
          <el-tag
            v-for="tag in row.tags"
            :key="tag"
            size="small"
            :type="getTagType(tag)"
          >
            {{ tag }}
          </el-tag>
        </template>
        <template #action="{ row }">
          <el-button link type="primary" @click="viewDetail(row)">查看</el-button>
          <el-button link type="success" @click="editRecord(row)">编辑</el-button>
        </template>
      </h-table>
    </h-card>
  </main-layout>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import MainLayout from '@/components/layout/MainLayout.vue'
import HCard from '@/components/common/HCard.vue'
import HTable from '@/components/common/HTable.vue'
import { Search, Plus } from '@element-plus/icons-vue'

const searchText = ref('')
const total = ref(0)

const patientList = ref([
  {
    id: '1',
    patientId: 'P001',
    name: '张三',
    gender: '男',
    age: 45,
    phone: '138****1234',
    tags: ['高血压', '糖尿病'],
    lastVisit: '2026-03-03'
  },
  {
    id: '2',
    patientId: 'P002',
    name: '李四',
    gender: '女',
    age: 38,
    phone: '139****5678',
    tags: ['高血压'],
    lastVisit: '2026-03-02'
  },
  {
    id: '3',
    patientId: 'P003',
    name: '王五',
    gender: '男',
    age: 52,
    phone: '137****9012',
    tags: ['冠心病'],
    lastVisit: '2026-03-01'
  }
])

const columns = [
  { prop: 'avatar', label: '头像', width: 60, slot: true },
  { prop: 'name', label: '姓名', width: 100 },
  { prop: 'patientId', label: '档案号', width: 100 },
  { prop: 'gender', label: '性别', width: 60 },
  { prop: 'age', label: '年龄', width: 60 },
  { prop: 'phone', label: '联系电话', width: 130 },
  { prop: 'tags', label: '疾病标签', width: 200, slot: true },
  { prop: 'lastVisit', label: '最近就诊', width: 110 },
  { prop: 'action', label: '操作', slot: true }
]

function handleSearch() {
  // 搜索逻辑
}

function handleSelectionChange(selection: any[]) {
  console.log('选中:', selection)
}

function viewDetail(row: any) {
  // 查看详情
}

function editRecord(row: any) {
  // 编辑档案
}

function getTagType(tag: string) {
  const typeMap: Record<string, string> = {
    高血压: 'warning',
    糖尿病: 'danger',
    冠心病: 'danger'
  }
  return typeMap[tag] || ''
}
</script>

<style lang="scss" scoped>
.health-records {
  .search-bar {
    display: flex;
    gap: 12px;
    margin-bottom: 20px;
  }
}
</style>

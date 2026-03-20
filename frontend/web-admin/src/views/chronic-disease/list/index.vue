<template>
  <div class="chronic-disease-list">
    <el-page-header @back="goBack">
      <template #content>
        <div class="header-content">
          <h2>专病配置管理</h2>
          <p>管理所有专病的配置信息</p>
        </div>
      </template>
      <template #extra>
        <el-button :icon="Grid" @click="goToOldView">
          切换到卡片视图
        </el-button>
        <el-button type="primary" :icon="Plus" @click="handleCreate">
          新增专病
        </el-button>
      </template>
    </el-page-header>

    <div class="list-content">
      <!-- 搜索和筛选 -->
      <div class="filter-section">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索专病名称、代码"
          :prefix-icon="Search"
          clearable
          style="width: 300px"
          @input="handleSearch"
        />
        <el-select
          v-model="selectedStatus"
          placeholder="状态筛选"
          clearable
          style="width: 150px"
          @change="handleSearch"
        >
          <el-option label="全部" value="" />
          <el-option label="启用" value="active" />
          <el-option label="停用" value="inactive" />
        </el-select>
        <el-button :icon="Refresh" @click="handleRefresh">
          刷新
        </el-button>
      </div>

      <!-- 表格 -->
      <el-card shadow="never" class="table-card">
        <el-table
          :data="filteredDiseases"
          v-loading="loading"
          stripe
          style="width: 100%"
        >
          <el-table-column type="index" label="序号" width="60" />

          <el-table-column label="专病信息" min-width="300">
            <template #default="{ row }">
              <div class="disease-info">
                <div class="disease-icon" :style="{ background: row.color }">
                  <el-icon :size="20">
                    <component :is="row.icon" />
                  </el-icon>
                </div>
                <div class="disease-detail">
                  <h4>{{ row.name }}</h4>
                  <p>{{ row.code }}</p>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column prop="description" label="描述" min-width="250" show-overflow-tooltip />

          <el-table-column label="组件数" width="100" align="center">
            <template #default="{ row }">
              <el-tag>{{ row.components.length }}</el-tag>
            </template>
          </el-table-column>

          <el-table-column label="状态" width="100" align="center">
            <template #default="{ row }">
              <el-switch
                :model-value="row.status === 'active'"
                @change="(val) => handleToggleStatus(row, val)"
              />
            </template>
          </el-table-column>

          <el-table-column label="创建时间" width="180">
            <template #default="{ row }">
              {{ formatDate(row.createdAt) }}
            </template>
          </el-table-column>

          <el-table-column label="更新时间" width="180">
            <template #default="{ row }">
              {{ formatDate(row.updatedAt) }}
            </template>
          </el-table-column>

          <el-table-column label="操作" width="240" fixed="right">
            <template #default="{ row }">
              <el-button text type="primary" :icon="View" @click="handleView(row)">
                查看
              </el-button>
              <el-button text type="primary" :icon="Edit" @click="handleEdit(row)">
                编辑
              </el-button>
              <el-button text type="primary" :icon="Setting" @click="handleConfig(row)">
                配置
              </el-button>
              <el-popconfirm
                title="确定要删除此专病配置吗？"
                confirm-button-text="确定"
                cancel-button-text="取消"
                @confirm="handleDelete(row.id)"
              >
                <template #reference>
                  <el-button text type="danger" :icon="Delete">
                    删除
                  </el-button>
                </template>
              </el-popconfirm>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <div class="pagination-wrapper">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handlePageChange"
          />
        </div>
      </el-card>
    </div>

    <!-- 查看详情对话框 -->
    <el-dialog
      v-model="viewDialogVisible"
      title="专病详情"
      width="800px"
    >
      <div v-if="viewingDisease" class="disease-detail-view">
        <div class="detail-header" :style="{ background: viewingDisease.color }">
          <div class="detail-icon">
            <el-icon :size="48">
              <component :is="viewingDisease.icon" />
            </el-icon>
          </div>
          <div class="detail-info">
            <h2>{{ viewingDisease.name }}</h2>
            <p>{{ viewingDisease.code }}</p>
          </div>
          <el-tag :type="viewingDisease.status === 'active' ? 'success' : 'info'" size="large">
            {{ viewingDisease.status === 'active' ? '已启用' : '已停用' }}
          </el-tag>
        </div>

        <el-descriptions :column="2" border style="margin-top: 20px">
          <el-descriptions-item label="描述" :span="2">
            {{ viewingDisease.description }}
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">
            {{ formatDate(viewingDisease.createdAt) }}
          </el-descriptions-item>
          <el-descriptions-item label="更新时间">
            {{ formatDate(viewingDisease.updatedAt) }}
          </el-descriptions-item>
        </el-descriptions>

        <div class="components-section">
          <h4>组件配置 ({{ viewingDisease.components.length }})</h4>
          <el-table
            :data="viewingDisease.components"
            stripe
            size="small"
          >
            <el-table-column type="index" label="序号" width="60" />
            <el-table-column prop="name" label="组件名称" />
            <el-table-column label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.visible ? 'success' : 'info'" size="small">
                  {{ row.visible ? '显示' : '隐藏' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="属性" show-overflow-tooltip>
              <template #default="{ row }">
                <el-tag
                  v-for="(value, key) in row.props"
                  :key="key"
                  size="small"
                  type="info"
                  style="margin-right: 4px"
                >
                  {{ key }}: {{ value }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Plus, Search, Refresh, View, Edit, Delete, Setting, Grid
} from '@element-plus/icons-vue'
import { useChronicDiseaseStore } from '@/stores/chronic-disease'
import type { ChronicDiseaseConfig } from '@/types/chronic-disease'

const router = useRouter()
const store = useChronicDiseaseStore()

// 搜索和筛选
const searchKeyword = ref('')
const selectedStatus = ref('')

// 分页
const currentPage = ref(1)
const pageSize = ref(20)

// 查看详情
const viewDialogVisible = ref(false)
const viewingDisease = ref<ChronicDiseaseConfig | null>(null)

// 加载状态
const loading = computed(() => store.loading)

// 专病列表
const diseases = computed(() => store.chronicDiseases)
const total = computed(() => store.total)

// 过滤后的专病列表
const filteredDiseases = computed(() => {
  let result = diseases.value

  // 按状态筛选
  if (selectedStatus.value) {
    result = result.filter(d => d.status === selectedStatus.value)
  }

  // 按关键词筛选
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(d =>
      d.name.toLowerCase().includes(keyword) ||
      d.code.toLowerCase().includes(keyword) ||
      d.description.toLowerCase().includes(keyword)
    )
  }

  return result
})

// 格式化日期
function formatDate(date: Date | string): string {
  if (!date) return '-'
  const d = new Date(date)
  return d.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 返回
function goBack() {
  router.push('/')
}

// 切换到旧的卡片视图
function goToOldView() {
  router.push('/chronic-disease-cards')
}

// 刷新
async function handleRefresh() {
  await store.fetchChronicDiseases()
  ElMessage.success('刷新成功')
}

// 搜索
function handleSearch() {
  // 本地搜索，不需要重新请求
}

// 分页改变
function handlePageChange(page: number) {
  currentPage.value = page
}

function handleSizeChange(size: number) {
  pageSize.value = size
  currentPage.value = 1
}

// 新增
function handleCreate() {
  router.push('/chronic-disease/config')
}

// 查看
function handleView(disease: ChronicDiseaseConfig) {
  viewingDisease.value = disease
  viewDialogVisible.value = true
}

// 编辑
function handleEdit(disease: ChronicDiseaseConfig) {
  router.push(`/chronic-disease/config/${disease.id}`)
}

// 配置（跳转到组件配置页）
function handleConfig(disease: ChronicDiseaseConfig) {
  router.push(`/chronic-disease/config/${disease.id}`)
}

// 删除
async function handleDelete(id: string) {
  try {
    await store.deleteDisease(id)
    ElMessage.success('删除成功')
  } catch (error) {
    ElMessage.error('删除失败')
    console.error(error)
  }
}

// 切换状态
async function handleToggleStatus(disease: ChronicDiseaseConfig, value: boolean) {
  try {
    await store.toggleStatus(disease.id)
    ElMessage.success(value ? '已启用' : '已停用')
  } catch (error) {
    ElMessage.error('状态切换失败')
    console.error(error)
  }
}

// 初始化
onMounted(async () => {
  await store.fetchChronicDiseases()
})
</script>

<style scoped lang="scss">
.chronic-disease-list {
  padding: 20px;
}

.header-content {
  h2 {
    margin: 0 0 8px 0;
    font-size: 24px;
    color: var(--el-text-color-primary);
  }

  p {
    margin: 0;
    font-size: 14px;
    color: var(--el-text-color-secondary);
  }
}

.list-content {
  margin-top: 24px;
}

.filter-section {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
}

.table-card {
  .disease-info {
    display: flex;
    align-items: center;
    gap: 12px;

    .disease-icon {
      width: 40px;
      height: 40px;
      border-radius: 8px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: white;
      flex-shrink: 0;
    }

    .disease-detail {
      flex: 1;
      min-width: 0;

      h4 {
        margin: 0 0 4px 0;
        font-size: 14px;
        font-weight: 600;
        color: var(--el-text-color-primary);
      }

      p {
        margin: 0;
        font-size: 12px;
        color: var(--el-text-color-secondary);
        font-family: monospace;
      }
    }
  }

  .pagination-wrapper {
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
  }
}

.disease-detail-view {
  .detail-header {
    display: flex;
    align-items: center;
    gap: 20px;
    padding: 24px;
    border-radius: 12px;
    color: white;

    .detail-icon {
      width: 64px;
      height: 64px;
      background: rgba(255, 255, 255, 0.2);
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
    }

    .detail-info {
      flex: 1;

      h2 {
        margin: 0 0 8px 0;
        font-size: 28px;
      }

      p {
        margin: 0;
        opacity: 0.9;
        font-size: 14px;
        font-family: monospace;
      }
    }
  }

  .components-section {
    margin-top: 24px;

    h4 {
      margin: 0 0 16px 0;
      font-size: 16px;
      font-weight: 600;
    }
  }
}
</style>

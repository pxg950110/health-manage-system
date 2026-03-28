<script setup lang="ts">
import { onMounted, computed } from 'vue'
import {
  Grid, Plus, Upload, Refresh, Search, Filter,
  Document, CircleCheck, Warning, FolderOpened,
  ArrowLeft, ArrowRight
} from '@element-plus/icons-vue'
import { useRoute, useRouter } from 'vue-router'
import { useTableList } from '@/composables'
import TableImportDialog from '@/components/metadata/TableImportDialog.vue'
import FieldList from '@/components/metadata/FieldList.vue'

// Use composable
const {
  loading,
  statisticsLoading,
  tableList,
  total,
  statistics,
  queryParams,
  moduleTree,
  importDialogVisible,
  statusOptions,
  getStatusType,
  handleSearch,
  handleReset,
  handleCreate,
  handleEdit,
  handleView,
  handleDelete,
  handlePublish,
  handleArchive,
  handleClone,
  handlePageChange,
  handleSizeChange,
  handleModuleFilter,
  handleRefresh,
  handleOpenImport,
  handleImportSuccess,
  init
} = useTableList()

const route = useRoute()
const router = useRouter()

// 返回上一页
const handleGoBack = () => {
  router.back()
}

// Computed statistics
const publishedPercent = computed(() => {
  const total = statistics.total || 0
  if (total === 0) return '0%'
  return Math.round(((statistics.published || 0) / total) * 100) + '%'
})

const totalFieldCount = computed(() => {
  return tableList.value.reduce((sum, table) => sum + (table.fieldCount || 0), 0)
})

onMounted(() => {
  init()
})
</script>

<template>
  <div class="table-structure-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <!-- 面包屑导航 -->
        <div class="breadcrumb-nav">
          <el-button link @click="handleGoBack">
            <el-icon><ArrowLeft /></el-icon>
          </el-button>
          <span class="breadcrumb-item">设置</span>
          <el-icon class="breadcrumb-separator"><ArrowRight /></el-icon>
          <span class="breadcrumb-item">元数据管理</span>
          <el-icon class="breadcrumb-separator"><ArrowRight /></el-icon>
          <span class="breadcrumb-item active">表结构管理</span>
        </div>

        <!-- 标题和描述 -->
        <h1 class="page-title">表结构管理</h1>
        <p class="page-subtitle">管理系统数据表结构、字段定义和表关系</p>
      </div>

      <!-- 操作按钮 -->
      <div class="header-actions">
        <el-button @click="handleOpenImport">
          <el-icon><Upload /></el-icon>
          导入数据库
        </el-button>
        <el-button type="primary" @click="handleCreate">
          <el-icon><Plus /></el-icon>
          新建表
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="statistics-cards" v-loading="statisticsLoading">
      <!-- 数据表总数 -->
      <div class="stat-card stat-total">
        <div class="stat-icon">
          <el-icon :size="32"><Document /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ statistics.total || 0 }}</div>
          <div class="stat-label">数据表总数</div>
          <div class="stat-trend success">{{ statistics.total || 0 }} 个表</div>
        </div>
      </div>

      <!-- 已发布 -->
      <div class="stat-card stat-published">
        <div class="stat-icon">
          <el-icon :size="32"><CircleCheck /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ statistics.published || 0 }}</div>
          <div class="stat-label">已发布</div>
          <div class="stat-trend info">{{ publishedPercent }}</div>
        </div>
      </div>

      <!-- 草稿中 -->
      <div class="stat-card stat-draft">
        <div class="stat-icon">
          <el-icon :size="32"><Warning /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ statistics.draft || 0 }}</div>
          <div class="stat-label">草稿中</div>
          <div class="stat-trend warning">待审核</div>
        </div>
      </div>

      <!-- 字段总数 -->
      <div class="stat-card stat-fields">
        <div class="stat-icon">
          <el-icon :size="32"><Grid /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ totalFieldCount || 0 }}</div>
          <div class="stat-label">字段总数</div>
          <div class="stat-trend">{{ statistics.total ? Math.round(totalFieldCount / statistics.total) : 0 }} 字段/表</div>
        </div>
      </div>
    </div>

    <!-- 主内容区域 -->
    <div class="main-content">
      <!-- 工具栏 -->
      <div class="toolbar">
        <div class="toolbar-left">
          <el-input
            v-model="queryParams.keyword"
            placeholder="搜索表名称、表代码..."
            clearable
            style="width: 320px"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button @click="handleOpenImport">
            <el-icon><Filter /></el-icon>
            筛选
          </el-button>
        </div>
        <div class="toolbar-right">
          <el-button @click="handleRefresh">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>
      </div>

      <!-- 数据表格 -->
      <div class="table-wrapper">
        <el-table
          v-loading="loading"
          :data="tableList"
          stripe
          border
          style="width: 100%"
        >
          <el-table-column prop="tableName" label="表名称" min-width="160" show-overflow-tooltip>
            <template #default="{ row }">
              <span class="table-name">{{ row.tableName }}</span>
            </template>
          </el-table-column>

          <el-table-column prop="tableCode" label="表代码" min-width="140" show-overflow-tooltip>
            <template #default="{ row }">
              <span class="table-code">{{ row.tableCode }}</span>
            </template>
          </el-table-column>

          <el-table-column prop="dbTableName" label="数据库表名" min-width="160" show-overflow-tooltip />

          <el-table-column prop="moduleCode" label="模块" width="120" />

          <el-table-column label="状态" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)">
                {{ $t(`tableStructure.status${row.status.charAt(0).toUpperCase() + row.status.slice(1)}`) }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column prop="version" label="版本" width="100" />

          <el-table-column label="字段数" width="80" align="center">
            <template #default="{ row }">
              {{ row.fieldCount || 0 }}
            </template>
          </el-table-column>

          <el-table-column prop="createdAt" label="创建时间" width="160" />

          <el-table-column label="操作" width="280" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="handleView(row)">
                查看
              </el-button>
              <el-button link type="primary" @click="handleEdit(row)">
                编辑
              </el-button>
              <el-button
                v-if="row.status === 'draft'"
                link
                type="success"
                @click="handlePublish(row)"
              >
                发布
              </el-button>
              <el-button link @click="handleClone(row)">
                克隆
              </el-button>
              <el-button link type="danger" @click="handleDelete(row)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <div class="pagination-wrapper">
          <el-pagination
            :current-page="queryParams.page"
            :page-size="queryParams.size"
            :total="total"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            @current-change="handlePageChange"
            @size-change="handleSizeChange"
          />
        </div>
      </div>
    </div>

    <!-- 导入对话框 -->
    <TableImportDialog
      v-model="importDialogVisible"
      @imported="handleImportSuccess"
    />
  </div>
</template>

<style scoped lang="scss">
.table-structure-container {
  padding: 32px;
  background: var(--el-bg-color-page);
  min-height: calc(100vh - 60px);
  display: flex;
  flex-direction: column;
  gap: 24px;
}

// 页面头部
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 24px;

  .header-left {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 12px;
  }

  .breadcrumb-nav {
    display: flex;
    align-items: center;
    gap: 8px;

    .breadcrumb-item {
      font-size: 14px;
      color: var(--el-text-color-secondary);

      &.active {
        color: var(--el-text-color-primary);
        font-weight: 500;
      }
    }

    .breadcrumb-separator {
      font-size: 12px;
      color: var(--el-text-color-placeholder);
    }
  }

  .page-title {
    margin: 0;
    font-size: 32px;
    font-weight: 600;
    color: var(--el-text-color-primary);
    line-height: 1.2;
  }

  .page-subtitle {
    margin: 0;
    font-size: 14px;
    color: var(--el-text-color-secondary);
    line-height: 1.5;
  }

  .header-actions {
    display: flex;
    gap: 12px;
    align-items: center;
    flex-shrink: 0;
  }
}

// 统计卡片
.statistics-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;

  .stat-card {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 24px;
    background: var(--el-bg-color);
    border-radius: var(--el-border-radius-base);
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
    transition: all 0.3s;
    border: 1px solid var(--el-border-color-lighter);

    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
    }

    .stat-icon {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 56px;
      height: 56px;
      border-radius: 16px;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
      flex-shrink: 0;
    }

    .stat-content {
      flex: 1;
      display: flex;
      flex-direction: column;
      gap: 4px;

      .stat-value {
        font-size: 36px;
        font-weight: 600;
        line-height: 1;
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        -webkit-background-clip: text;
        -webkit-text-fill-color: transparent;
        background-clip: text;
      }

      .stat-label {
        font-size: 14px;
        color: var(--el-text-color-secondary);
        font-weight: 500;
      }

      .stat-trend {
        font-size: 12px;
        color: var(--el-text-color-secondary);
        margin-top: 4px;

        &.success {
          color: var(--el-color-success);
        }

        &.info {
          color: var(--el-color-info);
        }

        &.warning {
          color: var(--el-color-warning);
        }
      }
    }

    &.stat-total {
      .stat-icon {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      }
      .stat-value {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        -webkit-background-clip: text;
        -webkit-text-fill-color: transparent;
        background-clip: text;
      }
    }

    &.stat-published {
      .stat-icon {
        background: linear-gradient(135deg, #84fab0 0%, #8fd3f4 100%);
      }
      .stat-value {
        color: var(--el-color-success);
      }
    }

    &.stat-draft {
      .stat-icon {
        background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
      }
      .stat-value {
        color: var(--el-color-warning);
      }
    }

    &.stat-fields {
      .stat-icon {
        background: linear-gradient(135deg, #e0c3fc 0%, #8ec5fc 100%);
      }
      .stat-value {
        background: linear-gradient(135deg, #e0c3fc 0%, #8ec5fc 100%);
        -webkit-background-clip: text;
        -webkit-text-fill-color: transparent;
        background-clip: text;
      }
    }
  }
}

// 主内容区域
.main-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
  background: var(--el-bg-color);
  border-radius: var(--el-border-radius-base);
  border: 1px solid var(--el-border-color-lighter);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

// 工具栏
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  border-bottom: 1px solid var(--el-border-color-lighter);
  gap: 16px;

  .toolbar-left,
  .toolbar-right {
    display: flex;
    gap: 12px;
    align-items: center;
  }
}

// 表格区域
.table-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 24px;
  overflow: hidden;

  :deep(.el-table) {
    flex: 1;

    .table-name {
      font-weight: 500;
      color: var(--el-text-color-primary);
    }

    .table-code {
      font-family: 'Courier New', monospace;
      color: var(--el-text-color-secondary);
      font-size: 13px;
    }
  }
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
  border-top: 1px solid var(--el-border-color-lighter);
}
</style>

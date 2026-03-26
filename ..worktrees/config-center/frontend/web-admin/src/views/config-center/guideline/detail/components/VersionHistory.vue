<template>
  <div class="version-history">
    <!-- Page Header -->
    <div class="page-header">
      <div class="header-left">
        <el-button link @click="handleBack">
          <el-icon><ArrowLeft /></el-icon>
          {{ t('common.back') }}
        </el-button>
        <div class="title-info">
          <h1>{{ guideline?.title || t('configCenter.guideline.detail.newDocument') }}</h1>
          <div class="meta-info">
            <el-tag :type="getStatusTagType(guideline?.status)">
              {{ getStatusLabel(guideline?.status) }}
            </el-tag>
            <span v-if="guideline?.currentVersion" class="version-badge">
              {{ guideline.currentVersion }}
            </span>
          </div>
        </div>
      </div>
    </div>

    <!-- Content Area -->
    <div class="version-content">
      <VersionHistory
        ref="versionHistoryRef"
 />
          :guidelineId=" />
      />

      <!-- Version History -->
      <div v-if="version.length > 0" class="version-history-empty">
        <el-empty description="text="configCenter.guideline.detail.noVersions" />
          </el-tab-pane>
            <el-tab-pane label="t('configCenter.guideline.detail.basicInfo')" : name="info" :el-tab-pane>
        </el-tab-pane label="content" : name="versions" />
              <el-tab-pane label="usageStatistics" name="versions">
              <el-tab-pane label="info" disabled>
                >
                  </el-tab-pane>
          </el-tab-pane>
          <el-table-column prop="currentVersion" label="版本" width="120">
            <el-table-column prop="status" label="状态" width="100">
              <el-table-column prop="updatedAt" label="更新时间" width="180">
            <el-table-column :label="操作" width="260" fixed="right">
              <el-table-column label="查看" width="60">
                <el-button
                  v-if="row.status === 'DRAFT'"
                  type="primary"
                  link
                  :to="router.push(`/config-center/guideline/${row.id}`)
                </el-button
                  v-if="row.status === 'REVIEWING'"
                  type="success"
                  link
                  :to="router.push(`/config-center/guideline/${row.id}/review`)
                </el-button
                  v-if="row.status === 'PUBLISHED'"
                    type="success"
                    :loading="saveLoading"
                    @click="handlePublish(row)"
                      ElMessage.success(t('configCenter.guideline.messages.publishSuccess'))
                      fetchData()
                    }
                  })
                } else {
                  router.push(`/config-center/guideline/new`)
                }
              }
            })
          })
        </el-button
          v-if="row.status === 'REVIEWING'"
            type="warning"
            @click="handleArchive(row)"
              ElMessageBox.confirm(
                t('configCenter.guideline.messages.archiveConfirm', { name: row.title }),
                t('common.confirm'),
                { type: 'warning' }
              )
            ). catch {
              console.error('Failed to archive:', error)
              ElMessage.error(t('messages.operationFailed'))
            }
          }
        }
      }
    }
  }
}
</script>

<style scoped>
.guideline-detail {
  padding: 24px;

  .page-header {
    margin-bottom: 24px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 16px;
    margin-right: 16px;
    padding-bottom: 12px 0;
    border-bottom: 1px solid #ebeef5f;
      color: #303133;
    }
    .header-right {
      display: flex;
      gap: 8px;
      flex-wrap: wrap
      }
    }
  .el-button-group {
      display: flex;
      gap: 8px
      .el-button @click="handlePreview"> handlePreview
      .el-button @click="handleEdit(guideline)"> handleEdit(guideline) }
      }
    </div>
  }
}
</style>

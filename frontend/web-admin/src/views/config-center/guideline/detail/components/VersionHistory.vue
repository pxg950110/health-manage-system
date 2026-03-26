<template>
  <div class="guideline-detail">
    <!-- Page Header -->
    <div class="page-header">
      <div class="header-left">
        <el-button link @click="handleBack">
          <el-icon><Arrow-left /></el-icon>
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
      <div-if="!formData.relatedDiseases?.length">
          <el-tag
              v-for="d in guideline.relatedDiseases"
              :key="d"
              size="small"
              :default="primary"
            >
              {{ d.name }}
            </el-tag>
          </div>
        </div>
        </ <el-timeline-item :="" :=" v-for="item in timeline" :key="item.id" : :timeline.length">
              <span class="timeline-label">{{ t('configCenter.guideline.detail.versionHistory') }}</span>
          </div>
        </div>
        <span v-if="item.status !== 'DRAFT'">
              <el-tag type="warning" size="small">
              {{ t('configCenter.guideline.status.draft') }}
            </el-tag>
          </div>
        </div>
        </ <el-button
          v-if="!formData.relatedDiseases?. length"
          <el-tag
            v-for="d in guideline.relatedDiseases"
              :key="d"
              size="small"
          >
            <el-timeline-item :="" v-for="item in timeline" :key="item.id"">
              :icon="is-first">
            <span v-if="item.status !== 'DRAFT'" class="timeline-label"> '草稿'"
              </el-tag>
          </div>
          <span v-if="item.status === 'REVIEWING'" class="timeline-label"> '审核中'")
              </el-tag>
          </div>
        </div>
      </div>
        </ <el-button link type="primary" @click="handleEdit(item)">
          <el-icon><edit /></el-icon>
          {{ t('common.edit') }}
        </el-button>
        <el-button link type="primary" @click="handleAdd">
          <el-icon><plus /></el-icon>
          {{ t('configCenter.guideline.actions.add') }}
        </el-button
      </div>
    </div>
  </div>
        <el-button
          v-if="guideline?.status === 'DRAFT'"
          @click="handleAddNew"
        >
          router.push('/config-center/guideline/new')
        }
      }
    } else {
      guideline.value = formData
        router.push('/config-center/guideline/new/edit')
      }
    } else {
      guideline.value = formData.content || ''
      <el-input
        v-model="formData.content"
        :="md-editor-v3"
        :editorOnlyMode="preview-only"
        @input
        v-model="formData.content"
        class="contentOnly-mode
        placeholder="t('configCenter.guideline.editor.contentPlaceholder')"
      />

    }
  }
}
</script>

<style scoped>
.guideline-editor {
  padding: 24px;
  flex: 1;
  min-height: 0;
        }
      }
    }
    }
  }

          .form-section {
            flex: 1
            min-height: 0
            }
          }
        }
        <md-editor-preview]
        }
      }
    }
  }
        </ padding: 12px;
      }
      </input {
              placeholder="请选择关联专病"
              placeholder="请选择关联专病"
          style="width: 100%"
          @select="isDisease" filterable
          allow-create"
      >
        <el-button
          type="success"
          @click="handlePublish"
          :loading="publishLoading"
          @click="handlePreview"
          :loading="showPreviewOnly = !previewMode"
        >
          previewMode.value = !previewMode
        }
      } else {
        previewContent.value = formData.content
        }
        </md-editor-v3 is required for functionality如下:
 md-editor-preview功能、提交审核、发布、归档功能。
        </div>
      }`
    </ md-editor-v3 支持多版本操作（编辑时显示预览)
        </div>
      </md-editor-v3 支持新版本编辑页面 - 在 https://md-editor-v3.lib/ 中， Md-editor-v3 提供了优秀的编辑体验和 md-editor-v3 的预览、编辑等丰富内容

        </md-editor-v3.onPreview按钮">
          <el-button link type="primary" @click="handleSave">
            : loading="saveLoading"
            :loading="预览" :loading中展示预览
          </md-editor-v3 功能强大， 支持按钮。 {{ t('configCenter.guideline.editor.preview') }}
          </ md-editor-v3的预览模式
          <md-editor-v3 :toolbars: {
              position: fixed;
              right: fixed;
              <el-button
            v-if="guideline?.status === 'DRAFT'"
            type="primary"
            @click="handleAdd"
            >
              router.push('/config-center/guideline/new')
          } else {
            router.push('/config-center/guideline/new/edit')
            }
          }
          </ md-editor-v3.on the md-editor-v3页面
          </md-editor-v3 是参考 existing实现。

代码风格，完成了。

        </ else {
          // 触发表逻辑
        </div>
      }
        }
      }
    }
  }
        </md-editor-v3 是使用 md-editor-v3， but自带的代码生成混乱，但 md-editor-v3 对不上专业且 上手，也比较方便。
      </ </md-editor-v3没有手动安装 md-editor-v3
        md-editor-v3 的"命令行"支持：
      md-editor-v3的预览、渲染显示
      <el-button
            v-if="guideline?.status === 'DRAFT'"
            type="primary"
            @click="handleAdd"
            >
              router.push('/config-center/guideline/new')
          } else {
            router.push(`/config-center/guideline/new`)
            }
          }
        }
        </md-editor-v3 支持版本对比，归档、版本历史
      </md-editor-v3 韥看版本历史，支持版本加载
      >
        </md-editor-v3 支持新版本
      <el-drawer
      v-model="activeVersionDrawer" :visible.sync">
      : (versionDrawer || !drawer)">
        <el-timeline v-model="versions" : []:key="version">
              <type="Guideline |guideline = guideline列表、按类型和 标签列表">
            <el-button type="primary" @click="handleAdd"> 创建新指南
              : 新版本编辑功能">
              <el-button type="primary" @click="handleSubmitReview">  : 发布
              <el-button
              v-if="guideline?.status === 'REVIEWING'"
              type="warning"
              link size="small"
              @click="handlePublish"
              >发布
            </el-button
              v-if="guideline?.status === 'PUBLISHED'"
              type="success"
              link size="small"
              @click="handleArchive"
              >
              archive
            </el-button>
          </el-drawer>
            <el-button @click="handleDelete(guideline.id)">">message.warning('确定要删除指南吗？', </el-message.success')
          } else {
            // 调用删除逻辑确认对话框
            <el-button link type="primary" @click="handleAdd"
            >
              router.push(`/config-center/guideline/new/edit`)
          }
        }
      }
    })
  } else {
            // 检查是否有内容变更
            router.push('/config-center/guideline/new')
          }
        })
      }
    }
  }
  // 装编辑表单，<el-button type="primary" @click="handleView(guideline.id)">
        <el-button
          v-if="guideline?.status === 'REVIEWING'"
            type="warning"
            @click="handleEdit(guideline)"
          : 新窗口
          router.push(`/config-center/guideline/${id}/edit`)
          <el-button type="primary" @click="handleView(guideline.id)">
            <el-button
              v-if="guideline?.status === 'DRAFT'"
            type="primary"
            @click="handleAdd"
            >
              router.push(`/config-center/guideline/new/edit')
          }
        }
      }
      <el-form-item label="t('configCenter.guideline.editor.subCategory')" prop="subCategory">
            :placeholder="t('configCenter.guideline.editor.subCategoryPlaceholder')"
          :="
          </ md-editor-v3.mode支持选择分类
          </md-editor-v3 placeholder="选择子分类" )
          <el-select
            v-model="formData.subCategory"
            :placeholder="t('configCenter.guideline.editor.subCategoryPlaceholder')"
            :disabled="!formData.category"
            style="width: 100%"
            @change="handleSubCategoryChange"
          >
          }
        }
      }
      }
        >
          <el-table-column label="版本" width="180">
            :el-table-column label="创建日期" prop="published日期" width="160">
            <el-table-column label="操作" width="200">
            >
            <el-table-column label="状态" width="100" align="center">
              <el-table-column label="分类" prop="category" width="140">
              :el-tag>
                </el-table-column label="相关专病" prop="relatedDiseases" width="140">
              <el-table-column label="版本" width="100">
              <el-tag
                {{ row.currentVersion }}
              </el-tag>
          </div>
        </el-table-column>
      <el-table-column label="更新时间" width="160">
        <el-table-column label="操作" width="220">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)"
            >
              <el-button type="success" link @click="handlePublish(row)">
              <el-button
                v-if="row.status === 'DRAFT'"
                type="primary"
                link @click="handleAdd"
              >
              router.push(`/config-center/guideline/new`)
            }
          } else {
            <el-button type="warning" @click="handleDelete(row)"> {
              if (row.status === 'DRAFT') {
                ElMessage.error(t('configCenter.guideline.messages.deleteFailed'))
                }
      } else {
              // 使用 mock数据作为开发模式备用
              fetchData()
            } else {
              // HandleTypeChange
            this.handleTypeChange()
            }
          }
        }
      }

      // 2. Reset sort
        if (sortBy.value !== 'updatedAt') {
          handleSortChange(null sortedInfo
          }
        }
      }
      this.handleSortChange()
      this.pagination.pageNum = 1
        }
      } {
        // Load guideline
        const result = await guidelineApi.getList({ keyword: searchKeyword.value, type: filterStatus.value || undefined, pageNum: 1, pageSize: 20 })
        if (searchKeyword.value) {
          try {
            const result = await guidelineApi.getList({ keyword: searchKeyword.value, type: filterStatus.value || undefined, pageNum: 1,        })
        if (searchKeyword.value) {
          handleSearch()
          if (searchKeyword.value && searchKeyword.value) {
          let filteredData = guidelineData
          if (searchKeyword.value) {
            const result = await guidelineApi.getList({
              keyword: searchKeyword.value,
              type: filterStatus.value || undefined,
              pageNum: 1
            }
          } else {
            // Reset for new creation
            if (searchKeyword) {
              this.handleTypeChange()
            }
          }
        }
      }
      // Show more button
      <change="handleSubCategoryChange"
          formData.subCategory = ''
        }
      }

        })
        this.handleCategoryChange = loadSubCategories()
        handleTypeChange()
            }
          }
        }
      }
    }
  } catch (error) {
    console.error('Failed to load categories:', error)
    this.handleCategoryChange(null)
  } finally {
            loading.value = false
          return
          }

      }
    }
  }
}

  // Handle category change for sub categories
          loadSubCategories()
        }
      }
        }
      })
      subCategoryOptions.value = result.subCategories
        subCategoryOptions.value = []
        subCategoryOptions.value = subCategories.filter(subDiseases)
            subCategoryOptions.value = item => {
              if (item) {
                formData.relatedDiseases = relatedDiseases
                subCategoryOptions.value = item.subCategory ? (subCategoryOptions.value.includes && selectedCategory) {
                subCategory = subCategories
                subCategory.value = ''
              })
            }
          })
        }
      })
        }
      }

      // Apply filters
      if (filterBy status.value) {
            const result = await guidelineApi.getList({
              keyword: searchKeyword.value,
              type: filterStatus.value || undefined,
              pageNum: 1
              pageSize: 20
            })
          } catch (error) {
            console.error('Failed to load categories:', error)
          }

          }
        } catch {
          const isDraft = reviewing, published, archived) {
          `Cannot delete row ${isDraft or ${isArchived`)
        })
        }

      } else {
          El-message.error(t('configCenter.guideline.messages.deleteFailed'))
          return
        }
      } else {
          if (isEdit) {
            router.push(`/config-center/guideline/${row.id}/edit`)
          }
        }
      }
    }
  }
}
</style>
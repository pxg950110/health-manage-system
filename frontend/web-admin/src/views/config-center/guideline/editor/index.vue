<template>
  <div class="guideline-editor">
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
      <div class="header-right">
        <el-button
          v-if="guideline?.status === 'DRAFT'"
          type="primary"
          @click="handleEdit"
        >
          <el-icon><edit /></el-icon>
          {{ t('common.edit') }}
        </el-button>
        <el-button
          v-if="guideline?.status === 'REVIEWING'"
          type="success"
          @click="handleSubmitReview"
        >
          <el-icon><document-checked /></el-icon>
          {{ t('configCenter.guideline.detail.submitReview') }}
        </el-button>
        <el-button
          v-if="guideline?.status === 'REVIEWING'"
          type="success"
          @click="handlePublish"
        >
          <el-icon><promotion /></el-icon>
          {{ t('configCenter.guideline.detail.publish') }
        </el-button>
      </div>
      <v-else-if="guideline?.status === 'DRAFT'"
          type="primary"
          @click="handleAdd"
        >
          router.push('/config-center/guideline/new')
        }
      }
    }
  } else {
        guideline.value = formData
        router.push('/config-center/guideline/new')
      }
    } else {
      // Create新指南
      router.push('/config-center/guideline/new/edit')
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

.form-section {
  width: 400px;
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}
 .title-info {
  flex: 1;
    }
  .meta-info {
      display: flex;
      align-items: center;
      gap: 8px;
    }
  }
  .version-badge {
        display: inline-block;
        padding: 2px 8px;
        background: #f3f4f6;
        border-radius: 4px;
        font-size: 12px;
        color: #6b7280;
      }
    }
  }
        }
      </div>
    }
  }
        gap: 16px;
      font-size: 14px
    }
  }
}

  .editor-section {
            flex: 1;
            background: #fff;
            border-radius: 8px;
            padding: 24px;
            box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
        }
      }
    }
  }
        </ Md-editor-v3 {
          v-model="editorContent"
          :theme="theme === 'light'"
          @input
          placeholder="t('configCenter.guideline.editor.contentPlaceholder')"
        />

      }
    }
  }
}
</style>

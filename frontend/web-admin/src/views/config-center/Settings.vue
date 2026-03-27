<template>
  <div class="config-settings">
    <div class="page-header">
      <h2 class="page-title">{{ $t('configCenter.settings') }}</h2>
    </div>

    <div class="settings-content">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="基本设置" name="basic">
          <div class="settings-section">
            <h3 class="section-title">字典版本策略</h3>
            <el-form label-width="120px">
              <el-form-item label="版本号格式">
                <el-select v-model="settings.versionFormat" placeholder="选择版本号格式">
                  <el-option label="语义化版本 (1.0.0)" value="semantic" />
                  <el-option label="日期版本 (2026.03.26)" value="date" />
                  <el-option label="递增版本 (v1, v2...)" value="increment" />
                </el-select>
              </el-form-item>
              <el-form-item label="自动备份">
                <el-switch v-model="settings.autoBackup" />
                <span class="form-tip">发布新版本时自动创建备份</span>
              </el-form-item>
              <el-form-item label="保留版本数">
                <el-input-number v-model="settings.versionRetention" :min="1" :max="50" />
                <span class="form-tip">保留最近 N 个版本的历史记录</span>
              </el-form-item>
            </el-form>
          </div>

          <div class="settings-section">
            <h3 class="section-title">审核流程</h3>
            <el-form label-width="120px">
              <el-form-item label="启用审核">
                <el-switch v-model="settings.enableReview" />
                <span class="form-tip">指南发布前需要审核</span>
              </el-form-item>
              <el-form-item v-if="settings.enableReview" label="审核人">
                <el-select v-model="settings.defaultReviewer" placeholder="选择默认审核人">
                  <el-option label="系统管理员" value="admin" />
                  <el-option label="科室主任" value="director" />
                </el-select>
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>

        <el-tab-pane label="多租户配置" name="tenant">
          <el-empty description="多租户功能开发中...">
            <template #description>
              <p>支持租户独立管理字典和配置</p>
            </template>
          </el-empty>
        </el-tab-pane>

        <el-tab-pane label="操作日志" name="logs">
          <el-empty description="操作日志功能开发中...">
            <template #description>
              <p>查看配置变更历史和操作记录</p>
            </template>
          </el-empty>
        </el-tab-pane>
      </el-tabs>

      <div class="settings-footer">
        <el-button type="primary" @click="handleSave">保存设置</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'

const activeTab = ref('basic')

const settings = reactive({
  versionFormat: 'semantic',
  autoBackup: true,
  versionRetention: 10,
  enableReview: true,
  defaultReviewer: 'admin'
})

function handleSave() {
  ElMessage.success('设置已保存')
}

function handleReset() {
  ElMessage.info('设置已重置')
}
</script>

<style scoped lang="scss">
.config-settings {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.page-header {
  display: flex;
  align-items: center;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.settings-content {
  background: var(--color-bg-elevated);
  border-radius: 12px;
  padding: 24px;
  border: 1px solid var(--color-border-light);
}

.settings-section {
  margin-bottom: 32px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 20px 0;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--color-border-light);
}

.form-tip {
  margin-left: 12px;
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.settings-footer {
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid var(--color-border-light);
  display: flex;
  gap: 12px;
}
</style>

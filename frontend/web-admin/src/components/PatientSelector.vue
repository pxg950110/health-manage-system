<template>
  <div class="patient-selector" :class="{ 'has-patient': hasPatient }">
    <div class="selector-content">
      <!-- 搜索区域 -->
      <div class="search-area">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索患者 (姓名/病历号/手机号)"
          :prefix-icon="Search"
          clearable
          @input="handleSearch"
          @focus="showDropdown = true"
        />
      </div>

      <!-- 当前患者信息 -->
      <div v-if="hasPatient" class="current-patient">
        <div class="patient-avatar">
          <el-avatar :size="40" :src="currentPatient?.avatar">
            {{ currentPatient?.name?.charAt(0) }}
          </el-avatar>
        </div>
        <div class="patient-info">
          <div class="patient-name">
            {{ patientDisplayName }}
          </div>
          <div class="patient-meta">
            <span class="meta-item">
              <el-icon><Postcard /></el-icon>
              {{ currentPatient?.medicalRecordNo }}
            </span>
            <el-tag
              v-for="tag in currentPatient?.tags"
              :key="tag"
              size="small"
              type="info"
              effect="plain"
            >
              {{ tag }}
            </el-tag>
          </div>
        </div>
        <el-button class="switch-btn" size="small" @click="showDropdown = !showDropdown">
          <el-icon><Switch /></el-icon>
          切换患者
        </el-button>
      </div>

      <!-- 无患者提示 -->
      <div v-else class="no-patient" @click="showDropdown = true">
        <el-icon><User /></el-icon>
        <span>请选择患者</span>
      </div>
    </div>

    <!-- 患者下拉列表 -->
    <Teleport to="body">
      <Transition name="dropdown">
        <div
          v-if="showDropdown"
          class="patient-dropdown"
          :style="dropdownStyle"
          @click.stop
        >
          <div class="dropdown-header">
            <span>选择患者</span>
            <el-button text size="small" @click="showDropdown = false">
              <el-icon><Close /></el-icon>
            </el-button>
          </div>

          <div class="dropdown-search">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索患者..."
              :prefix-icon="Search"
              clearable
            />
          </div>

          <div class="dropdown-list">
            <div
              v-for="patient in filteredPatients"
              :key="patient.id"
              class="patient-item"
              :class="{ active: currentPatient?.id === patient.id }"
              @click="selectPatient(patient)"
            >
              <el-avatar :size="36" :src="patient.avatar">
                {{ patient.name.charAt(0) }}
              </el-avatar>
              <div class="item-info">
                <div class="item-name">
                  {{ patient.name }}
                  <span class="item-gender">{{ patient.gender === 'male' ? '男' : '女' }}</span>
                  <span class="item-age">{{ patient.age }}岁</span>
                </div>
                <div class="item-meta">
                  病历号: {{ patient.medicalRecordNo }}
                </div>
              </div>
              <div v-if="patient.tags?.length" class="item-tags">
                <el-tag
                  v-for="tag in patient.tags"
                  :key="tag"
                  size="small"
                  type="info"
                  effect="plain"
                >
                  {{ tag }}
                </el-tag>
              </div>
              <el-icon v-if="currentPatient?.id === patient.id" class="check-icon">
                <Check />
              </el-icon>
            </div>

            <el-empty v-if="filteredPatients.length === 0" description="未找到患者" />
          </div>
        </div>
      </Transition>
    </Teleport>

    <!-- 遮罩层 -->
    <Teleport to="body">
      <div
        v-if="showDropdown"
        class="dropdown-overlay"
        @click="showDropdown = false"
      />
    </Teleport>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { Search, User, Switch, Close, Check, Postcard } from '@element-plus/icons-vue'
import { usePatientContext, mockPatients, type Patient } from '@/composables/usePatientContext'

const {
  currentPatient,
  hasPatient,
  patientDisplayName,
  switchPatient
} = usePatientContext()

const searchKeyword = ref('')
const showDropdown = ref(false)
const dropdownStyle = ref<Record<string, string>>({})

// 患者列表 - 实际项目中应从 API 获取
const patients = ref<Patient[]>(mockPatients)

// 过滤后的患者列表
const filteredPatients = computed(() => {
  if (!searchKeyword.value) return patients.value

  const keyword = searchKeyword.value.toLowerCase()
  return patients.value.filter(p =>
    p.name.toLowerCase().includes(keyword) ||
    p.medicalRecordNo.toLowerCase().includes(keyword) ||
    p.phone?.includes(keyword)
  )
})

// 选择患者
const selectPatient = (patient: Patient) => {
  switchPatient(patient)
  showDropdown.value = false
  searchKeyword.value = ''
}

// 搜索处理
const handleSearch = () => {
  // 搜索逻辑已通过 computed 实现
}

// 更新下拉菜单位置
const updateDropdownPosition = async () => {
  await nextTick()
  const selector = document.querySelector('.patient-selector')
  if (selector) {
    const rect = selector.getBoundingClientRect()
    dropdownStyle.value = {
      position: 'fixed',
      top: `${rect.bottom + 8}px`,
      left: `${rect.left}px`,
      width: `${Math.max(rect.width, 400)}px`
    }
  }
}

// 点击外部关闭
const handleClickOutside = (event: MouseEvent) => {
  const target = event.target as HTMLElement
  if (
    !target.closest('.patient-selector') &&
    !target.closest('.patient-dropdown')
  ) {
    showDropdown.value = false
  }
}

onMounted(() => {
  document.addEventListener('click', handleClickOutside)
  updateDropdownPosition()
  window.addEventListener('resize', updateDropdownPosition)
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
  window.removeEventListener('resize', updateDropdownPosition)
})
</script>

<style scoped lang="scss">
.patient-selector {
  position: relative;
  background: var(--color-bg-elevated);
  border: 1px solid var(--color-border-light);
  border-radius: var(--radius-md);
  overflow: hidden;
  transition: all var(--transition-base);

  &:hover {
    border-color: var(--color-primary-light);
  }

  &.has-patient {
    .search-area {
      display: none;
    }
  }
}

.selector-content {
  padding: 12px 16px;
}

.search-area {
  :deep(.el-input__wrapper) {
    background: var(--color-bg-secondary);
    border: 1px solid var(--color-border-light);
    box-shadow: none;

    &:hover, &.is-focus {
      border-color: var(--color-primary);
    }
  }
}

.current-patient {
  display: flex;
  align-items: center;
  gap: 12px;
}

.patient-avatar {
  flex-shrink: 0;
}

.patient-info {
  flex: 1;
  min-width: 0;
}

.patient-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: 4px;
}

.patient-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;

  .meta-item {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 13px;
    color: var(--color-text-secondary);

    .el-icon {
      font-size: 14px;
    }
  }

  .el-tag {
    margin: 0;
  }
}

.switch-btn {
  flex-shrink: 0;
}

.no-patient {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 16px;
  cursor: pointer;
  color: var(--color-text-tertiary);
  transition: all var(--transition-fast);

  &:hover {
    color: var(--color-primary);
    background: var(--color-bg-secondary);
  }

  .el-icon {
    font-size: 20px;
  }
}

/* 下拉菜单样式 - 通过 Teleport 渲染到 body */
</style>

<style lang="scss">
/* 全局样式 - 下拉菜单 */
.patient-dropdown {
  z-index: 2000;
  background: var(--color-bg-elevated);
  border: 1px solid var(--color-border-light);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-lg);
  overflow: hidden;
  max-height: 480px;
  display: flex;
  flex-direction: column;
}

.dropdown-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  border-bottom: 1px solid var(--color-border-light);
  font-weight: 600;
  color: var(--color-text-primary);
}

.dropdown-search {
  padding: 12px 16px;
  border-bottom: 1px solid var(--color-border-light);

  .el-input__wrapper {
    background: var(--color-bg-secondary);
    border: 1px solid var(--color-border-light);
    box-shadow: none;
  }
}

.dropdown-list {
  flex: 1;
  overflow-y: auto;
  padding: 8px;
}

.patient-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-fast);

  &:hover {
    background: var(--color-bg-secondary);
  }

  &.active {
    background: var(--color-primary-bg);

    .item-name {
      color: var(--color-primary);
    }
  }
}

.item-info {
  flex: 1;
  min-width: 0;
}

.item-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-primary);
  margin-bottom: 2px;

  .item-gender, .item-age {
    font-size: 12px;
    color: var(--color-text-tertiary);
    margin-left: 8px;
    font-weight: normal;
  }
}

.item-meta {
  font-size: 12px;
  color: var(--color-text-secondary);
}

.item-tags {
  display: flex;
  gap: 4px;
  flex-wrap: wrap;

  .el-tag {
    margin: 0;
  }
}

.check-icon {
  color: var(--color-primary);
  font-size: 18px;
}

.dropdown-overlay {
  position: fixed;
  inset: 0;
  z-index: 1999;
  background: transparent;
}

/* 过渡动画 */
.dropdown-enter-active,
.dropdown-leave-active {
  transition: all 0.2s ease;
}

.dropdown-enter-from,
.dropdown-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}
</style>

<template>
  <div class="entry-tree">
    <!-- Search -->
    <div class="tree-search">
      <el-input
        v-model="filterText"
        :placeholder="t('configCenter.dictionary.detail.searchCategory')"
        prefix-icon="Search"
        clearable
        size="small"
      />
    </div>

    <!-- Tree -->
    <div class="tree-content">
      <el-tree
        ref="treeRef"
        :data="treeData"
        :props="treeProps"
        :filter-node-method="filterNode"
        :default-expanded-keys="expandedKeys"
        :highlight-current="true"
        node-key="code"
        @node-click="handleNodeClick"
      >
        <template #default="{ node, data }">
          <div class="tree-node">
            <span class="node-label">
              <el-icon v-if="data.children && data.children.length > 0" class="folder-icon">
                <Folder />
              </el-icon>
              <el-icon v-else class="item-icon">
                <Document />
              </el-icon>
              <span class="node-text">{{ node.label }}</span>
            </span>
            <span class="node-code">{{ data.code }}</span>
          </div>
        </template>
      </el-tree>
    </div>

    <!-- All Categories Button -->
    <div class="tree-footer">
      <el-button type="primary" link size="small" @click="handleShowAll">
        {{ t('configCenter.dictionary.detail.showAll') }}
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'
import { ElTree } from 'element-plus'
import { Folder, Document } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import type { DictionaryEntry } from '@/api/config-center/dictionary/types'

const { t } = useI18n()

// Props
interface Props {
  dictionaryCode: string
  version?: string
}

const props = defineProps<Props>()

// Emits
const emit = defineEmits<{
  (e: 'select', node: DictionaryEntry | null): void
}>()

// Refs
const treeRef = ref<InstanceType<typeof ElTree>>()
const filterText = ref('')
const treeData = ref<DictionaryEntry[]>([])
const expandedKeys = ref<string[]>([])

// Tree props
const treeProps = {
  children: 'children',
  label: 'name'
}

// Mock tree data for ICD-10 like structure
const mockTreeData: DictionaryEntry[] = [
  {
    id: 1,
    dictionaryCode: 'icd10',
    code: 'A00-B99',
    name: '某些传染病和寄生虫病',
    sortOrder: 1,
    isEnabled: true,
    isStandard: true,
    version: '2019',
    createdAt: '2024-01-01',
    updatedAt: '2024-01-01',
    children: [
      {
        id: 11,
        dictionaryCode: 'icd10',
        code: 'A00-A09',
        name: '肠道传染病',
        sortOrder: 1,
        isEnabled: true,
        isStandard: true,
        version: '2019',
        createdAt: '2024-01-01',
        updatedAt: '2024-01-01'
      },
      {
        id: 12,
        dictionaryCode: 'icd10',
        code: 'A15-A19',
        name: '结核病',
        sortOrder: 2,
        isEnabled: true,
        isStandard: true,
        version: '2019',
        createdAt: '2024-01-01',
        updatedAt: '2024-01-01'
      }
    ]
  },
  {
    id: 2,
    dictionaryCode: 'icd10',
    code: 'J00-J99',
    name: '呼吸系统疾病',
    sortOrder: 10,
    isEnabled: true,
    isStandard: true,
    version: '2019',
    createdAt: '2024-01-01',
    updatedAt: '2024-01-01',
    children: [
      {
        id: 21,
        dictionaryCode: 'icd10',
        code: 'J40-J47',
        name: '慢性下呼吸道疾病',
        sortOrder: 1,
        isEnabled: true,
        isStandard: true,
        version: '2019',
        createdAt: '2024-01-01',
        updatedAt: '2024-01-01',
        children: [
          {
            id: 211,
            dictionaryCode: 'icd10',
            code: 'J44',
            name: '慢性阻塞性肺病(COPD)',
            sortOrder: 1,
            isEnabled: true,
            isStandard: true,
            version: '2019',
            createdAt: '2024-01-01',
            updatedAt: '2024-01-01'
          },
          {
            id: 212,
            dictionaryCode: 'icd10',
            code: 'J45',
            name: '哮喘',
            sortOrder: 2,
            isEnabled: true,
            isStandard: true,
            version: '2019',
            createdAt: '2024-01-01',
            updatedAt: '2024-01-01'
          }
        ]
      },
      {
        id: 22,
        dictionaryCode: 'icd10',
        code: 'J00-J06',
        name: '急性上呼吸道感染',
        sortOrder: 2,
        isEnabled: true,
        isStandard: true,
        version: '2019',
        createdAt: '2024-01-01',
        updatedAt: '2024-01-01'
      }
    ]
  },
  {
    id: 3,
    dictionaryCode: 'icd10',
    code: 'K00-K93',
    name: '消化系统疾病',
    sortOrder: 11,
    isEnabled: true,
    isStandard: true,
    version: '2019',
    createdAt: '2024-01-01',
    updatedAt: '2024-01-01'
  },
  {
    id: 4,
    dictionaryCode: 'icd10',
    code: 'E10-E14',
    name: '糖尿病',
    sortOrder: 4,
    isEnabled: true,
    isStandard: true,
    version: '2019',
    createdAt: '2024-01-01',
    updatedAt: '2024-01-01'
  },
  {
    id: 5,
    dictionaryCode: 'icd10',
    code: 'I10-I15',
    name: '高血压病',
    sortOrder: 9,
    isEnabled: true,
    isStandard: true,
    version: '2019',
    createdAt: '2024-01-01',
    updatedAt: '2024-01-01'
  }
]

// Lifecycle
onMounted(() => {
  fetchTreeData()
})

// Watch filter text
watch(filterText, (val) => {
  treeRef.value?.filter(val)
})

// Methods
const fetchTreeData = async () => {
  try {
    // In real implementation, call API
    // const result = await entryApi.getTree(props.dictionaryCode, props.version)
    // treeData.value = result

    // Using mock data
    treeData.value = mockTreeData

    // Expand first level by default
    if (treeData.value.length > 0) {
      expandedKeys.value = treeData.value.slice(0, 3).map(item => item.code)
    }
  } catch (error) {
    console.error('Failed to fetch tree data:', error)
  }
}

const filterNode = (value: string, data: DictionaryEntry) => {
  if (!value) return true
  const keyword = value.toLowerCase()
  return (
    data.name.toLowerCase().includes(keyword) ||
    data.code.toLowerCase().includes(keyword)
  )
}

const handleNodeClick = (data: DictionaryEntry) => {
  emit('select', data)
}

const handleShowAll = () => {
  emit('select', null)
  treeRef.value?.setCurrentKey(null)
}

// Expose refresh method
defineExpose({
  refresh: fetchTreeData
})
</script>

<style scoped>
.entry-tree {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
}

.tree-search {
  padding: 16px;
  border-bottom: 1px solid #ebeef5;
}

.tree-content {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
}

.tree-node {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  padding-right: 8px;
}

.node-label {
  display: flex;
  align-items: center;
  gap: 6px;
}

.folder-icon {
  color: #e6a23c;
}

.item-icon {
  color: #909399;
  font-size: 14px;
}

.node-text {
  font-size: 14px;
}

.node-code {
  font-size: 12px;
  color: #909399;
  background: #f4f4f5;
  padding: 2px 6px;
  border-radius: 4px;
}

.tree-footer {
  padding: 12px 16px;
  border-top: 1px solid #ebeef5;
  text-align: center;
}
</style>

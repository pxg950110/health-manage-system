<template>
  <div class="knowledge-graph">
    <div class="graph-header">
      <h3>健康知识图谱</h3>
      <div class="header-actions">
        <el-input
          v-model="searchNode"
          placeholder="搜索节点..."
          size="small"
          style="width: 200px"
          clearable
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-button size="small" @click="resetView">重置视图</el-button>
        <el-button size="small" @click="expandAll">展开全部</el-button>
      </div>
    </div>

    <div ref="graphContainer" class="graph-container">
      <svg ref="svgRef" class="graph-svg">
        <defs>
          <marker
            id="arrowhead"
            markerWidth="10"
            markerHeight="7"
            refX="9"
            refY="3.5"
            orient="auto"
          >
            <polygon points="0 0, 10 3.5, 0 7" fill="#909399" />
          </marker>
        </defs>
        <g class="links"></g>
        <g class="nodes"></g>
      </svg>
    </div>

    <div class="graph-legend">
      <div
        v-for="item in legendItems"
        :key="item.type"
        class="legend-item"
      >
        <span class="legend-color" :style="{ background: item.color }"></span>
        <span class="legend-label">{{ item.label }}</span>
      </div>
    </div>

    <!-- 节点详情抽屉 -->
    <el-drawer
      v-model="nodeDrawerVisible"
      title="节点详情"
      direction="rtl"
      size="400px"
    >
      <div v-if="selectedNode" class="node-detail">
        <div class="detail-item">
          <span class="detail-label">名称：</span>
          <span class="detail-value">{{ selectedNode.name }}</span>
        </div>
        <div class="detail-item">
          <span class="detail-label">类型：</span>
          <el-tag :type="getNodeTypeColor(selectedNode.type)">
            {{ selectedNode.type }}
          </el-tag>
        </div>
        <div class="detail-item">
          <span class="detail-label">描述：</span>
          <span class="detail-value">{{ selectedNode.description }}</span>
        </div>
        <div class="detail-item" v-if="selectedNode.relations && selectedNode.relations.length > 0">
          <span class="detail-label">关联关系：</span>
          <div class="relations-list">
            <div v-for="rel in selectedNode.relations" :key="rel.id" class="relation-item">
              <el-tag size="small">{{ rel.type }}</el-tag>
              <span>{{ rel.target }}</span>
            </div>
          </div>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { Search } from '@element-plus/icons-vue'

interface Node {
  id: string
  name: string
  type: string
  description?: string
  relations?: Relation[]
  x?: number
  y?: number
}

interface Link {
  source: string
  target: string
  type: string
}

interface Relation {
  id: string
  type: string
  target: string
}

const graphContainer = ref<HTMLElement>()
const svgRef = ref<SVGElement>()
const searchNode = ref('')
const nodeDrawerVisible = ref(false)
const selectedNode = ref<Node | null>(null)

const legendItems = [
  { type: 'disease', label: '疾病', color: '#f56c6c' },
  { type: 'symptom', label: '症状', color: '#e6a23c' },
  { type: 'treatment', label: '治疗', color: '#409eff' },
  { type: 'prevention', label: '预防', color: '#67c23a' },
  { type: 'lifestyle', label: '生活方式', color: '#909399' }
]

// 模拟知识图谱数据
const nodes: Node[] = [
  { id: '1', name: '高血压', type: 'disease', description: '血压持续升高的慢性疾病' },
  { id: '2', name: '头痛', type: 'symptom', description: '高血压常见症状' },
  { id: '3', name: '头晕', type: 'symptom', description: '高血压常见症状' },
  { id: '4', name: '降压药', type: 'treatment', description: '治疗高血压的药物' },
  { id: '5', name: '低盐饮食', type: 'prevention', description: '预防高血压的饮食方式' },
  { id: '6', name: '规律运动', type: 'lifestyle', description: '健康生活方式' },
  { id: '7', name: '糖尿病', type: 'disease', description: '血糖代谢异常疾病' },
  { id: '8', name: '多饮', type: 'symptom', description: '糖尿病症状' },
  { id: '9', name: '胰岛素', type: 'treatment', description: '降糖药物' },
  { id: '10', name: '控制体重', type: 'prevention', description: '预防糖尿病' }
]

const links: Link[] = [
  { source: '1', target: '2', type: '症状' },
  { source: '1', target: '3', type: '症状' },
  { source: '1', target: '4', type: '治疗' },
  { source: '1', target: '5', type: '预防' },
  { source: '1', target: '6', type: '建议' },
  { source: '7', target: '8', type: '症状' },
  { source: '7', target: '9', type: '治疗' },
  { source: '7', target: '10', type: '预防' }
]

let simulation: any = null

function getNodeTypeColor(type: string): string {
  const colorMap: Record<string, string> = {
    disease: 'danger',
    symptom: 'warning',
    treatment: 'primary',
    prevention: 'success',
    lifestyle: 'info'
  }
  return colorMap[type] || 'info'
}

function initGraph() {
  // 简化的力导向图布局
  const width = graphContainer.value?.clientWidth || 800
  const height = graphContainer.value?.clientHeight || 500

  // 初始化节点位置（环形布局）
  const centerX = width / 2
  const centerY = height / 2
  const radius = Math.min(width, height) / 3

  nodes.forEach((node, i) => {
    const angle = (i / nodes.length) * Math.PI * 2
    node.x = centerX + Math.cos(angle) * radius
    node.y = centerY + Math.sin(angle) * radius
  })

  renderGraph()
}

function renderGraph() {
  if (!svgRef.value) return

  const linksGroup = svgRef.value.querySelector('.links')
  const nodesGroup = svgRef.value.querySelector('.nodes')

  if (!linksGroup || !nodesGroup) return

  // 渲染连线
  linksGroup.innerHTML = links.map(link => {
    const source = nodes.find(n => n.id === link.source)
    const target = nodes.find(n => n.id === link.target)
    if (!source || !target) return ''

    return `
      <line
        x1="${source.x}"
        y1="${source.y}"
        x2="${target.x}"
        y2="${target.y}"
        stroke="#909399"
        stroke-width="1"
        marker-end="url(#arrowhead)"
      />
    `
  }).join('')

  // 渲染节点
  nodesGroup.innerHTML = nodes.map(node => {
    const color = legendItems.find(item => item.type === node.type)?.color || '#909399'
    return `
      <g
        class="node-group"
        transform="translate(${node.x}, ${node.y})"
        style="cursor: pointer"
        onclick="handleNodeClick('${node.id}')"
      >
        <circle
          r="20"
          fill="${color}"
          stroke="#fff"
          stroke-width="2"
        />
        <text
          text-anchor="middle"
          dy="4"
          fill="#fff"
          font-size="10"
          style="pointer-events: none"
        >${node.name.substring(0, 2)}</text>
        <text
          y="30"
          text-anchor="middle"
          fill="#303133"
          font-size="12"
          style="pointer-events: none"
        >${node.name}</text>
      </g>
    `
  }).join('')
}

function handleNodeClick(nodeId: string) {
  selectedNode.value = nodes.find(n => n.id === nodeId) || null
  nodeDrawerVisible.value = true
}

function resetView() {
  initGraph()
}

function expandAll() {
  // TODO: 展开所有关联节点
}

onMounted(() => {
  initGraph()
  // 将handleNodeClick暴露到全局
  ;(window as any).handleNodeClick = handleNodeClick

  // 监听窗口大小变化
  window.addEventListener('resize', initGraph)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', initGraph)
  delete (window as any).handleNodeClick
})
</script>

<style scoped>
.knowledge-graph {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.graph-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #e4e7ed;
}

.graph-header h3 {
  margin: 0;
  font-size: 16px;
  color: #303133;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.graph-container {
  flex: 1;
  position: relative;
  background: #f5f7fa;
}

.graph-svg {
  width: 100%;
  height: 100%;
}

.node-group:hover circle {
  filter: brightness(1.1);
}

.graph-legend {
  display: flex;
  gap: 16px;
  padding: 12px 16px;
  border-top: 1px solid #e4e7ed;
  background: #fff;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.legend-color {
  width: 12px;
  height: 12px;
  border-radius: 2px;
}

.legend-label {
  font-size: 12px;
  color: #606266;
}

.node-detail {
  padding: 16px;
}

.detail-item {
  margin-bottom: 16px;
}

.detail-label {
  display: block;
  font-size: 12px;
  color: #909399;
  margin-bottom: 8px;
}

.detail-value {
  font-size: 14px;
  color: #303133;
}

.relations-list {
  margin-top: 8px;
}

.relation-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 0;
  font-size: 14px;
}
</style>

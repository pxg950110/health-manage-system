<template>
  <div class="knowledge-base">
    <div class="kb-header">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索健康知识..."
        :prefix-icon="Search"
        clearable
        @input="handleSearch"
      />
    </div>

    <div class="kb-content">
      <div class="kb-sidebar">
        <div class="category-tree">
          <div
            v-for="category in categories"
            :key="category.id"
            :class="['category-item', { active: selectedCategory === category.id }]"
            @click="selectCategory(category.id)"
          >
            <el-icon>
              <component :is="category.icon" />
            </el-icon>
            <span>{{ category.name }}</span>
            <span class="count">({{ category.count }})</span>
          </div>
        </div>
      </div>

      <div class="kb-main">
        <div class="kb-breadcrumb">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item>知识库</el-breadcrumb-item>
            <el-breadcrumb-item v-if="selectedCategory">
              {{ getCategoryName(selectedCategory) }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div v-loading="loading" class="kb-articles">
          <div
            v-for="article in filteredArticles"
            :key="article.id"
            class="article-item"
            @click="openArticle(article)"
          >
            <div class="article-icon">
              <el-icon><Document /></el-icon>
            </div>
            <div class="article-info">
              <h4 class="article-title">{{ article.title }}</h4>
              <p class="article-summary">{{ article.summary }}</p>
              <div class="article-meta">
                <el-tag size="small">{{ article.category }}</el-tag>
                <span class="article-views">{{ article.views }}次浏览</span>
              </div>
            </div>
          </div>

          <el-empty v-if="!loading && filteredArticles.length === 0" description="暂无相关知识" />
        </div>
      </div>
    </div>

    <!-- 文章详情对话框 -->
    <el-dialog
      v-model="articleDialogVisible"
      :title="currentArticle?.title"
      width="800px"
    >
      <div v-if="currentArticle" class="article-detail">
        <div class="article-tags">
          <el-tag v-for="tag in currentArticle.tags" :key="tag">{{ tag }}</el-tag>
        </div>
        <div class="article-content" v-html="currentArticle.content"></div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { Search, Document, TrendCharts, Monitor, Apple, Moon } from '@element-plus/icons-vue'

interface Article {
  id: string
  title: string
  summary: string
  content: string
  category: string
  categoryId: string
  tags: string[]
  views: number
}

interface Category {
  id: string
  name: string
  icon: any
  count: number
}

const searchKeyword = ref('')
const selectedCategory = ref('')
const loading = ref(false)
const articleDialogVisible = ref(false)
const currentArticle = ref<Article | null>(null)

const categories: Category[] = [
  { id: 'all', name: '全部', icon: Document, count: 0 },
  { id: 'disease', name: '疾病知识', icon: TrendCharts, count: 15 },
  { id: 'prevention', name: '预防保健', icon: Monitor, count: 12 },
  { id: 'nutrition', name: '营养饮食', icon: Apple, count: 10 },
  { id: 'lifestyle', name: '生活方式', icon: Moon, count: 8 }
]

const articles: Article[] = [
  {
    id: '1',
    title: '高血压的防治与管理',
    summary: '了解高血压的病因、症状、预防措施和治疗方法，帮助您更好地控制血压。',
    content: `
      <h2>什么是高血压？</h2>
      <p>高血压是指血压持续升高的一种慢性疾病...</p>
      <h2>高血压的危害</h2>
      <p>长期高血压可能导致心脏病、中风、肾脏疾病等...</p>
      <h2>如何控制血压？</h2>
      <ul>
        <li>按时服用降压药</li>
        <li>低盐饮食（每日盐摄入<6g）</li>
        <li>规律运动（每周150分钟中等强度运动）</li>
        <li>控制体重（BMI维持在18.5-24）</li>
        <li>限制饮酒</li>
      </ul>
    `,
    category: '疾病知识',
    categoryId: 'disease',
    tags: ['高血压', '心血管', '慢性病'],
    views: 1234
  },
  {
    id: '2',
    title: '糖尿病患者的饮食指南',
    summary: '合理的饮食控制是糖尿病治疗的基础，了解如何科学安排一日三餐。',
    content: `
      <h2>糖尿病饮食原则</h2>
      <p>饮食控制是糖尿病治疗的基础...</p>
      <h2>推荐食物</h2>
      <ul>
        <li>全谷物：燕麦、糙米、全麦面包</li>
        <li>蔬菜：菠菜、西兰花、芹菜</li>
        <li>优质蛋白：鱼、鸡胸肉、豆腐</li>
      </ul>
      <h2>避免食物</h2>
      <ul>
        <li>精制糖：糖果、蛋糕、含糖饮料</li>
        <li>精制米面：白米饭、白面包</li>
        <li>高脂肪食物：油炸食品、肥肉</li>
      </ul>
    `,
    category: '营养饮食',
    categoryId: 'nutrition',
    tags: ['糖尿病', '饮食', '营养'],
    views: 987
  },
  {
    id: '3',
    title: '健康运动指南',
    summary: '运动是保持健康的重要方式，了解如何选择适合自己的运动方式。',
    content: `
      <h2>运动的好处</h2>
      <p>规律运动可以带来以下好处...</p>
      <h2>推荐运动类型</h2>
      <ul>
        <li>有氧运动：快走、慢跑、游泳、骑自行车</li>
        <li>力量训练：哑铃、弹力带、自重训练</li>
        <li>柔韧性训练：瑜伽、拉伸</li>
      </ul>
      <h2>运动注意事项</h2>
      <p>1. 运动前热身<br>2. 循序渐进<br>3. 及时补充水分</p>
    `,
    category: '生活方式',
    categoryId: 'lifestyle',
    tags: ['运动', '健康', '生活方式'],
    views: 756
  },
  {
    id: '4',
    title: '心血管疾病的预防',
    summary: '心血管疾病是威胁健康的主要因素，了解如何预防心血管疾病。',
    content: '<h2>预防措施</h2><p>详细内容...</p>',
    category: '预防保健',
    categoryId: 'prevention',
    tags: ['心血管', '预防'],
    views: 543
  }
]

const filteredArticles = computed(() => {
  let result = articles

  // 分类筛选
  if (selectedCategory.value && selectedCategory.value !== 'all') {
    result = result.filter(a => a.categoryId === selectedCategory.value)
  }

  // 搜索筛选
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(a =>
      a.title.toLowerCase().includes(keyword) ||
      a.summary.toLowerCase().includes(keyword) ||
      a.tags.some(t => t.toLowerCase().includes(keyword))
    )
  }

  return result
})

function handleSearch() {
  // 搜索逻辑已在computed中处理
}

function selectCategory(id: string) {
  selectedCategory.value = id
}

function getCategoryName(id: string): string {
  const category = categories.find(c => c.id === id)
  return category?.name || ''
}

function openArticle(article: Article) {
  currentArticle.value = article
  articleDialogVisible.value = true
}
</script>

<style scoped>
.knowledge-base {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.kb-header {
  padding: 16px;
  border-bottom: 1px solid #e4e7ed;
}

.kb-content {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.kb-sidebar {
  width: 200px;
  border-right: 1px solid #e4e7ed;
  overflow-y: auto;
}

.category-tree {
  padding: 8px 0;
}

.category-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  cursor: pointer;
  color: #606266;
  transition: all 0.3s;
}

.category-item:hover {
  background: #f5f7fa;
}

.category-item.active {
  background: #ecf5ff;
  color: #409eff;
}

.category-item .count {
  margin-left: auto;
  font-size: 12px;
  color: #909399;
}

.kb-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.kb-breadcrumb {
  padding: 12px 16px;
  border-bottom: 1px solid #e4e7ed;
}

.kb-articles {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
}

.article-item {
  display: flex;
  gap: 12px;
  padding: 16px;
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  margin-bottom: 12px;
}

.article-item:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.article-icon {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  border-radius: 8px;
  color: #409eff;
  font-size: 20px;
  flex-shrink: 0;
}

.article-info {
  flex: 1;
}

.article-title {
  margin: 0 0 8px;
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.article-summary {
  margin: 0 0 12px;
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.article-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}

.article-views {
  font-size: 12px;
  color: #909399;
}

.article-detail .article-tags {
  margin-bottom: 16px;
}

.article-detail .article-tags .el-tag {
  margin-right: 8px;
}

.article-content {
  line-height: 1.8;
  color: #303133;
}

.article-content h2 {
  margin-top: 24px;
  margin-bottom: 12px;
  font-size: 20px;
  color: #303133;
}

.article-content p {
  margin-bottom: 12px;
}

.article-content ul {
  padding-left: 20px;
}

.article-content li {
  margin-bottom: 8px;
}
</style>

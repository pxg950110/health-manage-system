<template>
  <div class="points-mall">
    <div class="mall-header">
      <div class="user-balance">
        <el-icon class="balance-icon"><Coin /></el-icon>
        <div class="balance-info">
          <span class="balance-value">{{ userPoints }}</span>
          <span class="balance-label">可用积分</span>
        </div>
        <el-button type="primary" size="small" @click="goToEarn">赚积分</el-button>
      </div>

      <div class="mall-categories">
        <div
          v-for="category in categories"
          :key="category.id"
          :class="['category-item', { active: selectedCategory === category.id }]"
          @click="selectCategory(category.id)"
        >
          <span class="category-icon">{{ category.icon }}</span>
          <span class="category-name">{{ category.name }}</span>
        </div>
      </div>
    </div>

    <div class="mall-content">
      <div class="mall-filter">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索商品..."
          :prefix-icon="Search"
          clearable
          style="width: 250px"
        />
        <el-select v-model="sortType" placeholder="排序方式" style="width: 120px">
          <el-option label="默认" value="default" />
          <el-option label="价格升序" value="price_asc" />
          <el-option label="价格降序" value="price_desc" />
        </el-select>
      </div>

      <div class="products-grid">
        <div
          v-for="product in filteredProducts"
          :key="product.id"
          class="product-card"
        >
          <div class="product-image" :style="{ background: product.color }">
            <span class="product-emoji">{{ product.emoji }}</span>
          </div>
          <div class="product-info">
            <h4 class="product-name">{{ product.name }}</h4>
            <p class="product-desc">{{ product.description }}</p>
            <div class="product-meta">
              <el-tag size="small" :type="product.type === 'virtual' ? 'success' : 'warning'">
                {{ product.type === 'virtual' ? '虚拟商品' : '实物商品' }}
              </el-tag>
              <span class="product-stock">库存: {{ product.stock }}</span>
            </div>
            <div class="product-price">
              <span class="price-value">{{ product.points }}</span>
              <span class="price-unit">积分</span>
            </div>
          </div>
          <div class="product-action">
            <el-button
              type="primary"
              :disabled="product.stock === 0 || userPoints < product.points"
              @click="redeemProduct(product)"
            >
              {{ product.stock === 0 ? '已售罄' : userPoints < product.points ? '积分不足' : '兑换' }}
            </el-button>
          </div>
        </div>
      </div>

      <el-empty v-if="filteredProducts.length === 0" description="暂无商品" />
    </div>

    <!-- 兑换详情对话框 -->
    <el-dialog
      v-model="redeemDialogVisible"
      title="兑换商品"
      width="500px"
    >
      <div v-if="selectedProduct" class="redeem-detail">
        <div class="detail-image" :style="{ background: selectedProduct.color }">
          <span class="detail-emoji">{{ selectedProduct.emoji }}</span>
        </div>
        <div class="detail-info">
          <h3>{{ selectedProduct.name }}</h3>
          <p>{{ selectedProduct.description }}</p>
          <div class="detail-price">
            <span class="price-label">兑换价格</span>
            <span class="price-value">{{ selectedProduct.points }} 积分</span>
          </div>
          <div class="detail-delivery" v-if="selectedProduct.type === 'physical'">
            <span class="delivery-label">配送方式</span>
            <span>快递配送 (3-5个工作日)</span>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="redeemDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmRedeem">确认兑换</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { Coin, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

interface Product {
  id: string
  name: string
  description: string
  emoji: string
  color: string
  type: 'virtual' | 'physical'
  category: string
  points: number
  stock: number
}

interface Category {
  id: string
  name: string
  icon: string
}

const userPoints = ref(2580)
const selectedCategory = ref('all')
const searchKeyword = ref('')
const sortType = ref('default')
const redeemDialogVisible = ref(false)
const selectedProduct = ref<Product | null>(null)

const categories: Category[] = [
  { id: 'all', name: '全部', icon: '🛍️' },
  { id: 'health', name: '健康', icon: '🏥' },
  { id: 'life', name: '生活', icon: '🎁' },
  { id: 'virtual', name: '虚拟', icon: '💎' },
  { id: 'discount', name: '优惠券', icon: '🎫' }
]

const products: Product[] = [
  {
    id: '1',
    name: '体检套餐',
    description: '基础体检套餐一份',
    emoji: '📋',
    color: '#409eff',
    type: 'virtual',
    category: 'health',
    points: 5000,
    stock: 50
  },
  {
    id: '2',
    name: '智能血压计',
    description: '家用智能血压计',
    emoji: '🩺',
    color: '#f56c6c',
    type: 'physical',
    category: 'health',
    points: 8000,
    stock: 20
  },
  {
    id: '3',
    name: '运动手环',
    description: '健康运动手环',
    emoji: '⌚',
    color: '#67c23a',
    type: 'physical',
    category: 'life',
    points: 3000,
    stock: 100
  },
  {
    id: '4',
    name: '药盒',
    description: '便携式药盒',
    emoji: '💊',
    color: '#e6a23c',
    type: 'physical',
    category: 'life',
    points: 500,
    stock: 200
  },
  {
    id: '5',
    name: '健康早餐券',
    description: '健康餐厅早餐券',
    emoji: '🥪',
    color: '#f56c6c',
    type: 'virtual',
    category: 'discount',
    points: 300,
    stock: 500
  },
  {
    id: '6',
    name: '健身房体验券',
    description: '健身房单次体验券',
    emoji: '🏋️',
    color: '#909399',
    type: 'virtual',
    category: 'virtual',
    points: 800,
    stock: 100
  },
  {
    id: '7',
    name: 'VIP会员',
    description: '30天VIP会员特权',
    emoji: '👑',
    color: '#ffd700',
    type: 'virtual',
    category: 'virtual',
    points: 2000,
    stock: 999
  },
  {
    id: '8',
    name: '健康咨询',
    description: '专家一对一健康咨询',
    emoji: '👨‍⚕️',
    color: '#409eff',
    type: 'virtual',
    category: 'health',
    points: 1500,
    stock: 30
  }
]

const filteredProducts = computed(() => {
  let result = products

  // 分类筛选
  if (selectedCategory.value !== 'all') {
    result = result.filter(p => p.category === selectedCategory.value)
  }

  // 搜索筛选
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(p =>
      p.name.toLowerCase().includes(keyword) ||
      p.description.toLowerCase().includes(keyword)
    )
  }

  // 排序
  if (sortType.value === 'price_asc') {
    result = [...result].sort((a, b) => a.points - b.points)
  } else if (sortType.value === 'price_desc') {
    result = [...result].sort((a, b) => b.points - a.points)
  }

  return result
})

function selectCategory(id: string) {
  selectedCategory.value = id
}

function redeemProduct(product: Product) {
  selectedProduct.value = product
  redeemDialogVisible.value = true
}

function confirmRedeem() {
  if (!selectedProduct.value) return

  ElMessageBox.confirm(`确定用 ${selectedProduct.value.points} 积分兑换 ${selectedProduct.value.name} 吗？`, '确认兑换')
    .then(() => {
      userPoints.value -= selectedProduct.value.points
      selectedProduct.value.stock -= 1
      redeemDialogVisible.value = false
      ElMessage.success('兑换成功！')
    })
    .catch(() => {
      // 用户取消
    })
}

function goToEarn() {
  // 跳转到赚取积分页面
}
</script>

<style scoped>
.points-mall {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.mall-header {
  margin-bottom: 24px;
}

.user-balance {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: linear-gradient(135deg, #409eff 0%, #409eff 100%);
  border-radius: 12px;
  color: #fff;
}

.balance-icon {
  font-size: 32px;
}

.balance-info {
  flex: 1;
}

.balance-value {
  display: block;
  font-size: 28px;
  font-weight: 600;
}

.balance-label {
  font-size: 12px;
  opacity: 0.9;
}

.mall-categories {
  display: flex;
  gap: 8px;
  margin-top: 16px;
}

.category-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.category-item:hover,
.category-item.active {
  background: #ecf5ff;
  border-color: #409eff;
}

.category-icon {
  font-size: 24px;
}

.category-name {
  font-size: 12px;
  color: #606266;
}

.mall-content {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  border: 1px solid #e4e7ed;
}

.mall-filter {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #e4e7ed;
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 16px;
}

.product-card {
  display: flex;
  flex-direction: column;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 12px;
  border: 1px solid #e4e7ed;
  transition: all 0.3s;
}

.product-card:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.product-image {
  width: 80px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #409eff;
  border-radius: 8px;
  margin: 0 auto 12px;
}

.product-emoji {
  font-size: 40px;
}

.product-info {
  text-align: center;
  flex: 1;
}

.product-name {
  margin: 0 0 8px;
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.product-desc {
  margin: 0 0 12px;
  font-size: 12px;
  color: #909399;
}

.product-meta {
  display: flex;
  justify-content: center;
  gap: 8px;
  margin-bottom: 12px;
}

.product-stock {
  font-size: 11px;
  color: #606266;
}

.product-price {
  margin-bottom: 12px;
}

.price-value {
  font-size: 20px;
  font-weight: 600;
  color: #e6a23c;
}

.price-unit {
  font-size: 12px;
  color: #e6a23c;
}

.product-action {
  margin-top: auto;
}

.product-action .el-button {
  width: 100%;
}

.redeem-detail {
  display: flex;
  gap: 20px;
}

.detail-image {
  width: 100px;
  height: 100px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  flex-shrink: 0;
}

.detail-emoji {
  font-size: 48px;
}

.detail-info {
  flex: 1;
}

.detail-info h3 {
  margin: 0 0 8px;
  color: #303133;
}

.detail-info p {
  margin: 0 0 16px;
  color: #606266;
}

.detail-price,
.detail-delivery {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #e4e7ed;
}

.detail-price .price-label,
.detail-delivery .delivery-label {
  color: #909399;
}

.detail-price .price-value {
  font-size: 20px;
  font-weight: 600;
  color: #e6a23c;
}
</style>

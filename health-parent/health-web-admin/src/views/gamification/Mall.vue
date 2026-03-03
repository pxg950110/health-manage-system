<template>
  <main-layout>
    <h-card class="mall">
      <template #header>
        <span>积分商城</span>
      </template>
      <template #extra>
        <div class="user-points">
          <el-icon><Coin /></el-icon>
          <span>我的积分: {{ userPoints }}</span>
        </div>
      </template>

      <!-- 商品分类 -->
      <div class="category-tabs">
        <el-radio-group v-model="activeCategory" @change="handleCategoryChange">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button label="health">健康产品</el-radio-button>
          <el-radio-button label="service">健康服务</el-radio-button>
          <el-radio-button label="coupon">优惠券</el-radio-button>
          <el-radio-button label="donation">公益捐赠</el-radio-button>
        </el-radio-group>
      </div>

      <!-- 商品列表 -->
      <div class="product-grid">
        <div
          v-for="product in filteredProducts"
          :key="product.id"
          class="product-item"
        >
          <div class="product-image">
            <el-icon :size="48"><component :is="getProductIcon(product.category)" /></el-icon>
          </div>
          <div class="product-info">
            <div class="product-name">{{ product.name }}</div>
            <div class="product-desc">{{ product.description }}</div>
            <div class="product-footer">
              <div class="product-price">
                <el-icon><Coin /></el-icon>
                <span>{{ product.points }}</span>
              </div>
              <el-button
                type="primary"
                size="small"
                :disabled="userPoints < product.points"
                @click="handleExchange(product)"
              >
                {{ userPoints >= product.points ? '兑换' : '积分不足' }}
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </h-card>

    <!-- 兑换确认对话框 -->
    <h-dialog v-model="showExchange" title="确认兑换" width="400">
      <div class="exchange-confirm">
        <div class="confirm-product">
          <div class="confirm-icon">
            <el-icon><component :is="getProductIcon(currentProduct?.category)" /></el-icon>
          </div>
          <div class="confirm-info">
            <div class="confirm-name">{{ currentProduct?.name }}</div>
            <div class="confirm-price">
              <el-icon><Coin /></el-icon>
              {{ currentProduct?.points }}
            </div>
          </div>
        </div>
        <div class="confirm-balance">
          <span>兑换后剩余积分: {{ userPoints - (currentProduct?.points || 0) }}</span>
        </div>
      </div>
      <template #footer>
        <el-button @click="showExchange = false">取消</el-button>
        <el-button type="primary" @click="confirmExchange">确认兑换</el-button>
      </template>
    </h-dialog>
  </main-layout>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import MainLayout from '@/components/layout/MainLayout.vue'
import HCard from '@/components/common/HCard.vue'
import HDialog from '@/components/common/HDialog.vue'
import { Coin, Present, Ticket, Box, Heart } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const userPoints = ref(3450)
const activeCategory = ref('')
const showExchange = ref(false)
const currentProduct = ref<any>(null)

const products = ref([
  {
    id: 1,
    name: '电子血压计',
    description: '家用智能电子血压计，测量准确',
    category: 'health',
    points: 2000,
    stock: 15
  },
  {
    id: 2,
    name: '血糖仪',
    description: '便携式血糖仪，快速准确',
    category: 'health',
    points: 1500,
    stock: 20
  },
  {
    id: 3,
    name: '健康体检券',
    description: '合作医院体检套餐兑换券',
    category: 'service',
    points: 3000,
    stock: 10
  },
  {
    id: 4,
    name: '专家咨询券',
    description: '三甲医院专家咨询一次',
    category: 'service',
    points: 500,
    stock: 50
  },
  {
    id: 5,
    name: '购物券',
    description: '健康商城满100减20券',
    category: 'coupon',
    points: 200,
    stock: 100
  },
  {
    id: 6,
    name: '公益捐赠',
    description: '捐赠积分用于健康扶贫项目',
    category: 'donation',
    points: 100,
    stock: 999
  }
])

const filteredProducts = computed(() => {
  if (!activeCategory.value) return products.value
  return products.value.filter((p) => p.category === activeCategory.value)
})

function handleCategoryChange() {
  // 分类切换
}

function getProductIcon(category: string) {
  const iconMap: Record<string, any> = {
    health: Present,
    service: Box,
    coupon: Ticket,
    donation: Heart
  }
  return iconMap[category] || Present
}

function handleExchange(product: any) {
  currentProduct.value = product
  showExchange.value = true
}

function confirmExchange() {
  userPoints.value -= currentProduct.value.points
  showExchange.value = false
  ElMessage.success('兑换成功！')
}
</script>

<style lang="scss" scoped>
.mall {
  .user-points {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 16px;
    color: $warning-color;
    font-weight: 500;
  }

  .category-tabs {
    margin-bottom: 24px;
  }

  .product-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
    gap: 20px;

    .product-item {
      border: 1px solid $border-lighter;
      border-radius: $border-radius-base;
      padding: 16px;
      transition: all 0.3s;

      &:hover {
        border-color: $primary-color;
        box-shadow: $box-shadow-base;
      }

      .product-image {
        display: flex;
        align-items: center;
        justify-content: center;
        height: 100px;
        background-color: $bg-page;
        border-radius: $border-radius-base;
        margin-bottom: 16px;
        color: $primary-color;
      }

      .product-info {
        .product-name {
          font-size: 14px;
          font-weight: 500;
          color: $text-primary;
          margin-bottom: 8px;
        }

        .product-desc {
          font-size: 12px;
          color: $text-secondary;
          margin-bottom: 12px;
          min-height: 32px;
        }

        .product-footer {
          display: flex;
          justify-content: space-between;
          align-items: center;

          .product-price {
            display: flex;
            align-items: center;
            gap: 4px;
            font-size: 16px;
            font-weight: bold;
            color: $warning-color;
          }
        }
      }
    }
  }
}

.exchange-confirm {
  .confirm-product {
    display: flex;
    gap: 16px;
    padding: 16px;
    background-color: $bg-page;
    border-radius: $border-radius-base;
    margin-bottom: 16px;

    .confirm-icon {
      width: 60px;
      height: 60px;
      display: flex;
      align-items: center;
      justify-content: center;
      background-color: #fff;
      border-radius: $border-radius-base;
      font-size: 32px;
      color: $primary-color;
    }

    .confirm-info {
      flex: 1;

      .confirm-name {
        font-size: 16px;
        font-weight: 500;
        color: $text-primary;
        margin-bottom: 8px;
      }

      .confirm-price {
        display: flex;
        align-items: center;
        gap: 4px;
        font-size: 18px;
        font-weight: bold;
        color: $warning-color;
      }
    }
  }

  .confirm-balance {
    padding: 12px;
    background-color: rgba(64, 158, 255, 0.1);
    border-radius: $border-radius-base;
    text-align: center;
    color: $text-secondary;
  }
}
</style>

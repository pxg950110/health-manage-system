import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { gamificationApi, type Task, type Badge, type LeaderboardEntry } from '@/api/gamification'

export const useGamificationStore = defineStore('gamification', () => {
  // 状态
  const userPoints = ref<any>(null)
  const badges = ref<Badge[]>([])
  const tasks = ref<Task[]>([])
  const leaderboard = ref<LeaderboardEntry[]>([])
  const products = ref<any[]>([])
  const loading = ref(false)

  // 计算属性
  const totalPoints = computed(() => userPoints.value?.totalPoints || 0)
  const availablePoints = computed(() => userPoints.value?.availablePoints || 0)
  const level = computed(() => userPoints.value?.level || 1)
  const currentExp = computed(() => userPoints.value?.currentExp || 0)
  const nextLevelExp = computed(() => userPoints.value?.nextLevelExp || 100)
  const progressToNextLevel = computed(() => {
    if (nextLevelExp.value === 0) return 0
    return Math.round((currentExp.value / nextLevelExp.value) * 100)
  })

  const earnedBadges = computed(() =>
    badges.value.filter(b => b.earned)
  )

  const availableTasks = computed(() =>
    tasks.value.filter(t => t.status === 'available')
  )

  const inProgressTasks = computed(() =>
    tasks.value.filter(t => t.status === 'in_progress')
  )

  const completedTasks = computed(() =>
    tasks.value.filter(t => t.status === 'completed')
  )

  // Actions
  async function fetchUserPoints(userId?: number) {
    try {
      const points = await gamificationApi.getUserPoints(userId)
      userPoints.value = points
      return points
    } catch (error) {
      console.error('获取用户积分失败:', error)
      throw error
    }
  }

  async function fetchBadges(category?: string) {
    try {
      const badgeList = await gamificationApi.getBadges(category)
      badges.value = badgeList
      return badgeList
    } catch (error) {
      console.error('获取勋章列表失败:', error)
      throw error
    }
  }

  async function fetchTasks(status?: string) {
    try {
      const taskList = await gamificationApi.getTasks(status)
      tasks.value = taskList
      return taskList
    } catch (error) {
      console.error('获取任务列表失败:', error)
      throw error
    }
  }

  async function fetchLeaderboard(type: 'points' | 'badges' | 'streak' = 'points', limit = 100) {
    try {
      const data = await gamificationApi.getLeaderboard(type, limit)
      leaderboard.value = data
      return data
    } catch (error) {
      console.error('获取排行榜失败:', error)
      throw error
    }
  }

  async function fetchMyRank(type: 'points' | 'badges' | 'streak' = 'points') {
    try {
      return await gamificationApi.getMyRank(type)
    } catch (error) {
      console.error('获取我的排名失败:', error)
      throw error
    }
  }

  async function fetchProducts(category?: string) {
    try {
      const productList = await gamificationApi.getProducts(category)
      products.value = productList
      return productList
    } catch (error) {
      console.error('获取商品列表失败:', error)
      throw error
    }
  }

  async function acceptTask(taskId: string) {
    try {
      await gamificationApi.acceptTask(taskId)
      // 更新本地状态
      const task = tasks.value.find(t => t.id === taskId)
      if (task) {
        task.status = 'in_progress'
      }
      return true
    } catch (error) {
      console.error('接受任务失败:', error)
      throw error
    }
  }

  async function claimTask(taskId: string) {
    try {
      const result = await gamificationApi.claimTask(taskId)
      // 更新本地状态
      const task = tasks.value.find(t => t.id === taskId)
      if (task) {
        task.status = 'completed'
      }
      // 更新积分
      if (userPoints.value) {
        userPoints.value.availablePoints += result.points
        userPoints.value.currentExp += result.exp
      }
      return result
    } catch (error) {
      console.error('领取任务奖励失败:', error)
      throw error
    }
  }

  async function redeemProduct(productId: string) {
    try {
      await gamificationApi.redeemProduct(productId)
      // 更新商品库存
      const product = products.value.find(p => p.id === productId)
      if (product) {
        product.stock--
      }
      // 更新积分
      if (userPoints.value && product) {
        userPoints.value.availablePoints -= product.points
      }
      return true
    } catch (error) {
      console.error('兑换商品失败:', error)
      throw error
    }
  }

  function updateTaskProgress(taskId: string, progress: number, current: number) {
    const task = tasks.value.find(t => t.id === taskId)
    if (task) {
      task.progress = progress
      task.current = current
    }
  }

  return {
    // 状态
    userPoints,
    badges,
    tasks,
    leaderboard,
    products,
    loading,

    // 计算属性
    totalPoints,
    availablePoints,
    level,
    currentExp,
    nextLevelExp,
    progressToNextLevel,
    earnedBadges,
    availableTasks,
    inProgressTasks,
    completedTasks,

    // 方法
    fetchUserPoints,
    fetchBadges,
    fetchTasks,
    fetchLeaderboard,
    fetchMyRank,
    fetchProducts,
    acceptTask,
    claimTask,
    redeemProduct,
    updateTaskProgress
  }
}, {
  persist: {
    key: 'health-gamification',
    storage: localStorage,
    paths: ['userPoints', 'badges']
  }
})

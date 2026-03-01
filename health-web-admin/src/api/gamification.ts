import request from '@/utils/request'

// 积分相关
export interface UserPoints {
  userId: number
  totalPoints: number
  availablePoints: number
  level: number
  currentExp: number
  nextLevelExp: number
}

export interface PointsRecord {
  id: number
  userId: number
  points: number
  type: 'earn' | 'spend'
  source: string
  description: string
  createdAt: string
}

// 勋章相关
export interface Badge {
  id: string
  name: string
  description: string
  emoji: string
  color: string
  category: string
  requirement: string
  earned: boolean
  earnedAt?: string
  progress?: number
}

// 任务相关
export interface Task {
  id: string
  type: string
  title: string
  description: string
  points: number
  exp: number
  badge?: string
  status: 'available' | 'in_progress' | 'completed'
  progress: number
  current: number
  target: number
  deadline: string
}

// 排行榜相关
export interface LeaderboardEntry {
  rank: number
  userId: number
  userName: string
  avatar?: string
  level: number
  points: number
  badges: number
  streak: number
  trend: 'up' | 'down' | 'same'
}

// 商品相关
export interface Product {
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

export interface RedeemRecord {
  id: string
  productId: string
  productName: string
  points: number
  status: 'pending' | 'shipped' | 'completed'
  createdAt: string
}

export const gamificationApi = {
  // 积分相关
  async getUserPoints(userId?: number): Promise<UserPoints> {
    return request({
      url: '/gamification/points',
      method: 'GET',
      params: { userId }
    })
  },

  async getPointsHistory(params?: { page?: number; size?: number; type?: string }): Promise<any> {
    return request({
      url: '/gamification/points/history',
      method: 'GET',
      params
    })
  },

  // 勋章相关
  async getBadges(category?: string): Promise<Badge[]> {
    return request({
      url: '/gamification/badges',
      method: 'GET',
      params: { category }
    })
  },

  async getBadgeDetail(badgeId: string): Promise<Badge> {
    return request({
      url: `/gamification/badges/${badgeId}`,
      method: 'GET'
    })
  },

  // 任务相关
  async getTasks(status?: string): Promise<Task[]> {
    return request({
      url: '/gamification/tasks',
      method: 'GET',
      params: { status }
    })
  },

  async acceptTask(taskId: string): Promise<void> {
    return request({
      url: `/gamification/tasks/${taskId}/accept`,
      method: 'POST'
    })
  },

  async claimTask(taskId: string): Promise<{ points: number; exp: number; badge?: string }> {
    return request({
      url: `/gamification/tasks/${taskId}/claim`,
      method: 'POST'
    })
  },

  // 排行榜相关
  async getLeaderboard(type: 'points' | 'badges' | 'streak' = 'points', limit = 100): Promise<LeaderboardEntry[]> {
    return request({
      url: '/gamification/leaderboard',
      method: 'GET',
      params: { type, limit }
    })
  },

  async getMyRank(type: 'points' | 'badges' | 'streak' = 'points'): Promise<{ rank: number; stats: any }> {
    return request({
      url: '/gamification/leaderboard/my-rank',
      method: 'GET',
      params: { type }
    })
  },

  // 商城相关
  async getProducts(category?: string): Promise<Product[]> {
    return request({
      url: '/gamification/mall/products',
      method: 'GET',
      params: { category }
    })
  },

  async redeemProduct(productId: string): Promise<void> {
    return request({
      url: `/gamification/mall/redeem/${productId}`,
      method: 'POST'
    })
  },

  async getRedeemHistory(params?: { page?: number; size?: number }): Promise<any> {
    return request({
      url: '/gamification/mall/orders',
      method: 'GET',
      params
    })
  }
}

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
  async getUserPoints(patientId?: number): Promise<UserPoints> {
    return request({
      url: `/api/gamification/points/${patientId}`,
      method: 'GET'
    })
  },

  async getPointsHistory(patientId: number, params?: { page?: number; size?: number }): Promise<any> {
    return request({
      url: `/api/gamification/points/${patientId}/transactions`,
      method: 'GET',
      params
    })
  },

  // 签到相关
  async checkIn(patientId: number): Promise<any> {
    return request({
      url: `/api/gamification/check-in/${patientId}`,
      method: 'POST'
    })
  },

  async getCheckInStatus(patientId: number): Promise<any> {
    return request({
      url: `/api/gamification/check-in/${patientId}/status`,
      method: 'GET'
    })
  },

  // 勋章相关
  async getBadges(category?: string): Promise<Badge[]> {
    return request({
      url: '/api/gamification/badges',
      method: 'GET'
    })
  },

  async getUserBadges(patientId: number): Promise<any> {
    return request({
      url: `/api/gamification/badges/${patientId}`,
      method: 'GET'
    })
  },

  async getBadgeDetail(badgeId: string): Promise<Badge> {
    return request({
      url: `/api/gamification/badges/${badgeId}`,
      method: 'GET'
    })
  },

  async awardBadge(patientId: number, badgeId: number): Promise<boolean> {
    return request({
      url: `/api/gamification/badges/${patientId}/award/${badgeId}`,
      method: 'POST'
    })
  },

  // 任务相关
  async getDailyTasks(): Promise<Task[]> {
    return request({
      url: '/api/gamification/tasks/daily',
      method: 'GET'
    })
  },

  async getUserTasks(patientId: number, date?: string): Promise<Task[]> {
    return request({
      url: `/api/gamification/tasks/${patientId}`,
      method: 'GET',
      params: { date }
    })
  },

  async updateTaskProgress(patientId: number, taskId: number, currentValue: number): Promise<Task> {
    return request({
      url: `/api/gamification/tasks/${patientId}/${taskId}/progress`,
      method: 'PUT',
      data: { currentValue }
    })
  },

  async claimTaskReward(patientId: number, userTaskId: number): Promise<boolean> {
    return request({
      url: `/api/gamification/tasks/${patientId}/${userTaskId}/claim`,
      method: 'POST'
    })
  },

  // 排行榜相关
  async getLeaderboard(type: 'POINTS' | 'BADGES' | 'STREAK' = 'POINTS', period: 'DAILY' | 'WEEKLY' | 'MONTHLY' | 'ALL_TIME' = 'ALL_TIME', limit = 100): Promise<LeaderboardEntry[]> {
    return request({
      url: '/api/gamification/leaderboard',
      method: 'GET',
      params: { type, period, limit }
    })
  },

  async getUserRank(patientId: number, type: 'POINTS' | 'BADGES' | 'STREAK' = 'POINTS', period: 'DAILY' | 'WEEKLY' | 'MONTHLY' | 'ALL_TIME' = 'ALL_TIME'): Promise<number> {
    return request({
      url: `/api/gamification/leaderboard/${patientId}/rank`,
      method: 'GET',
      params: { type, period }
    })
  },

  // 商城相关
  async getRewards(): Promise<Product[]> {
    return request({
      url: '/api/gamification/rewards',
      method: 'GET'
    })
  },

  async redeemReward(patientId: number, rewardId: number, quantity = 1): Promise<any> {
    return request({
      url: `/api/gamification/rewards/${patientId}/redeem/${rewardId}`,
      method: 'POST',
      data: { quantity }
    })
  },

  async getRedemptionHistory(patientId: number): Promise<any> {
    return request({
      url: `/api/gamification/rewards/${patientId}/history`,
      method: 'GET'
    })
  }
}

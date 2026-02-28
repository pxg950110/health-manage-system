/**
 * 健康数据状态管理
 */
import { defineStore } from 'pinia'
import api from '@/services'

export const useHealthStore = defineStore('health', {
  state: () => ({
    healthStats: null,
    bloodPressureRecords: [],
    bloodSugarRecords: [],
    weightRecords: [],
    loading: false
  }),

  getters: {
    /**
     * 最新血压
     */
    latestBloodPressure: (state) => state.bloodPressureRecords[0] || null,

    /**
     * 最新血糖
     */
    latestBloodSugar: (state) => state.bloodSugarRecords[0] || null,

    /**
     * 最新体重
     */
    latestWeight: (state) => state.weightRecords[0] || null,

    /**
     * 血压是否正常
     */
    isBloodPressureNormal: (state) => {
      const latest = state.bloodPressureRecords[0]
      if (!latest) return null
      return latest.systolic >= 90 && latest.systolic <= 140 &&
             latest.diastolic >= 60 && latest.diastolic <= 90
    }
  },

  actions: {
    /**
     * 获取健康统计
     */
    async fetchHealthStats() {
      try {
        this.loading = true
        const res = await api.patient.getHealthStats()
        this.healthStats = res
        return res
      } catch (error) {
        throw error
      } finally {
        this.loading = false
      }
    },

    /**
     * 获取血压记录
     */
    async fetchBloodPressureRecords(params) {
      try {
        const res = await api.patient.getBloodPressureRecords(params)
        this.bloodPressureRecords = res.list || res
        return res
      } catch (error) {
        throw error
      }
    },

    /**
     * 获取血糖记录
     */
    async fetchBloodSugarRecords(params) {
      try {
        const res = await api.patient.getBloodSugarRecords(params)
        this.bloodSugarRecords = res.list || res
        return res
      } catch (error) {
        throw error
      }
    },

    /**
     * 获取体重记录
     */
    async fetchWeightRecords(params) {
      try {
        const res = await api.patient.getWeightRecords(params)
        this.weightRecords = res.list || res
        return res
      } catch (error) {
        throw error
      }
    },

    /**
     * 记录血压
     */
    async recordBloodPressure(data) {
      try {
        const res = await api.patient.recordBloodPressure(data)
        await this.fetchBloodPressureRecords({ limit: 10 })
        return res
      } catch (error) {
        throw error
      }
    },

    /**
     * 记录血糖
     */
    async recordBloodSugar(data) {
      try {
        const res = await api.patient.recordBloodSugar(data)
        await this.fetchBloodSugarRecords({ limit: 10 })
        return res
      } catch (error) {
        throw error
      }
    },

    /**
     * 记录体重
     */
    async recordWeight(data) {
      try {
        const res = await api.patient.recordWeight(data)
        await this.fetchWeightRecords({ limit: 10 })
        return res
      } catch (error) {
        throw error
      }
    }
  }
})

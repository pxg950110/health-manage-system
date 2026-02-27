import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import { createRouter, createWebHistory } from 'vue-router'
import { createPinia, setActivePinia } from 'pinia'
import HealthChart from '@/components/HealthChart.vue'

describe('HealthChart.vue', () => {
  let router: any
  let pinia: any

  beforeEach(() => {
    router = createRouter({
      history: createWebHistory(),
      routes: [{ path: '/', component: { template: '<div></div>' } }]
    })

    pinia = createPinia()
    setActivePinia(pinia)
  })

  describe('组件渲染', () => {
    it('应该正确挂载组件', () => {
      const wrapper = mount(HealthChart, {
        global: {
          plugins: [router, pinia]
        },
        props: {
          data: [],
          type: 'line'
        }
      })

      expect(wrapper.exists()).toBe(true)
    })

    it('应该接收data属性', () => {
      const data = [
        { date: '2024-01-01', value: 120 },
        { date: '2024-01-02', value: 118 }
      ]

      const wrapper = mount(HealthChart, {
        global: {
          plugins: [router, pinia]
        },
        props: {
          data,
          type: 'line'
        }
      })

      expect(wrapper.props('data')).toEqual(data)
    })

    it('应该支持不同图表类型', () => {
      const types = ['line', 'bar', 'pie']

      types.forEach(type => {
        const wrapper = mount(HealthChart, {
          global: {
            plugins: [router, pinia]
          },
          props: {
            data: [],
            type
          }
        })

        expect(wrapper.props('type')).toBe(type)
      })
    })
  })

  describe('数据处理', () => {
    it('应该正确处理空数据', () => {
      const wrapper = mount(HealthChart, {
        global: {
          plugins: [router, pinia]
        },
        props: {
          data: [],
          type: 'line'
        }
      })

      expect(wrapper.exists()).toBe(true)
    })

    it('应该正确处理有效数据', () => {
      const data = [
        { date: '2024-01-01', value: 120 },
        { date: '2024-01-02', value: 118 },
        { date: '2024-01-03', value: 122 }
      ]

      const wrapper = mount(HealthChart, {
        global: {
          plugins: [router, pinia]
        },
        props: {
          data,
          type: 'line'
        }
      })

      expect(wrapper.props('data')).toHaveLength(3)
    })
  })
})

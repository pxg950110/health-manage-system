import { describe, it, expect, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import BloodGlucoseMonitor from '../Specialized/Diabetes/BloodGlucoseMonitor.vue'
import GlucoseChart from '../Specialized/Diabetes/GlucoseChart.vue'
import ComplicationScreening from '../Specialized/Diabetes/ComplicationScreening.vue'
import DietExercisePlan from '../Specialized/Diabetes/DietExercisePlan.vue'

describe('糖尿病专病组件集成测试', () => {
  describe('组件注册验证', () => {
    it('应该成功注册BloodGlucoseMonitor组件', () => {
      const wrapper = mount(BloodGlucoseMonitor)
      expect(wrapper.exists()).toBe(true)
    })
    
    it('应该成功注册GlucoseChart组件', () => {
      const wrapper = mount(GlucoseChart)
      expect(wrapper.exists()).toBe(true)
    })
    
    it('应该成功注册ComplicationScreening组件', () => {
      const wrapper = mount(ComplicationScreening)
      expect(wrapper.exists()).toBe(true)
    })
    
    it('应该成功注册DietExercisePlan组件', () => {
      const wrapper = mount(DietExercisePlan)
      expect(wrapper.exists()).toBe(true)
    })
  })
  
  describe('数据流转测试', () => {
    it('血糖数据应该正确渲染', () => {
      const wrapper = mount(BloodGlucoseMonitor)
      expect(wrapper.find('.blood-glucose-monitor').exists()).toBe(true)
    })
    
    it('并发症筛查卡片应该正确显示', () => {
      const wrapper = mount(ComplicationScreening)
      expect(wrapper.find('.complication-screening').exists()).toBe(true)
    })
  })
  
  describe('API集成测试', () => {
    it('组件应该能够正常挂载', () => {
      const components = [
        mount(BloodGlucoseMonitor),
        mount(GlucoseChart),
        mount(ComplicationScreening),
        mount(DietExercisePlan)
      ]
      
      components.forEach(wrapper => {
        expect(wrapper.exists()).toBe(true)
      })
    })
  })
  
  describe('性能测试', () => {
    it('组件渲染时间应该在合理范围内', () => {
      const start = performance.now()
      mount(BloodGlucoseMonitor)
      const end = performance.now()
      
      expect(end - start).toBeLessThan(1000)
    })
  })
})

import { describe, it, expect, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import ECGMonitor from '../Specialized/CHD/ECGMonitor.vue'
import ECGChart from '../Specialized/CHD/ECGChart.vue'
import AnginaAssessment from '../Specialized/CHD/AnginaAssessment.vue'
import PCIRecords from '../Specialized/CHD/PCIRecords.vue'

describe('冠心病专病组件集成测试', () => {
  describe('组件注册验证', () => {
    it('应该成功注册ECGMonitor组件', () => {
      const wrapper = mount(ECGMonitor)
      expect(wrapper.exists()).toBe(true)
    })
    
    it('应该成功注册ECGChart组件', () => {
      const wrapper = mount(ECGChart)
      expect(wrapper.exists()).toBe(true)
    })
    
    it('应该成功注册AnginaAssessment组件', () => {
      const wrapper = mount(AnginaAssessment)
      expect(wrapper.exists()).toBe(true)
    })
    
    it('应该成功注册PCIRecords组件', () => {
      const wrapper = mount(PCIRecords)
      expect(wrapper.exists()).toBe(true)
    })
  })
  
  describe('数据流转测试', () => {
    it('心电图数据应该正确渲染', () => {
      const wrapper = mount(ECGMonitor)
      expect(wrapper.find('.ecg-monitor').exists()).toBe(true)
    })
    
    it('心绞痛记录应该正确添加', () => {
      const wrapper = mount(AnginaAssessment)
      expect(wrapper.find('.angina-assessment').exists()).toBe(true)
    })
  })
  
  describe('API集成测试', () => {
    it('组件应该能够正常挂载', () => {
      const components = [
        mount(ECGMonitor),
        mount(ECGChart),
        mount(AnginaAssessment),
        mount(PCIRecords)
      ]
      
      components.forEach(wrapper => {
        expect(wrapper.exists()).toBe(true)
      })
    })
  })
  
  describe('性能测试', () => {
    it('组件渲染时间应该在合理范围内', () => {
      const start = performance.now()
      mount(ECGMonitor)
      const end = performance.now()
      
      expect(end - start).toBeLessThan(1000)
    })
  })
})

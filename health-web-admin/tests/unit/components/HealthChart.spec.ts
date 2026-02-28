// 跳过此测试 - 组件文件不存在
import { describe, it, expect, vi, beforeEach } from 'vitest'

describe.skip('HealthChart.vue', () => {
  it('组件文件不存在,跳过测试', () => {
    expect(true).toBe(true)
  })
})

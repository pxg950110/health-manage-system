import request from '@/utils/request'

// 表模型管理API

export const tableModelApi = {
  // 获取表模型列表
  getList(params: any) {
    return request({
      url: '/api/config/table-models',
      method: 'get',
      params
    })
  },

  // 获取表模型详情
  getDetail(id: number) {
    return request({
      url: `/api/config/table-models/${id}`,
      method: 'get'
    })
  },

  // 创建表模型
  create(data: any) {
    return request({
      url: '/api/config/table-models',
      method: 'post',
      data
    })
  },

  // 更新表模型
  update(id: number, data: any) {
    return request({
      url: `/api/config/table-models/${id}`,
      method: 'put',
      data
    })
  },

  // 删除表模型
  delete(id: number) {
    return request({
      url: `/api/config/table-models/${id}`,
      method: 'delete'
    })
  },

  // 发布表模型
  publish(id: number) {
    return request({
      url: `/api/config/table-models/${id}/publish`,
      method: 'post'
    })
  },

  // 获取版本历史
  getVersionHistory(id: number) {
    return request({
      url: `/api/config/table-models/${id}/versions`,
      method: 'get'
    })
  }
}

// AI模型管理API

export const aiModelApi = {
  // 获取AI模型列表
  getList(params: any) {
    return request({
      url: '/api/config/ai-models',
      method: 'get',
      params
    })
  },

  // 获取AI模型详情
  getDetail(id: number) {
    return request({
      url: `/api/config/ai-models/${id}`,
      method: 'get'
    })
  },

  // 创建AI模型
  create(data: any) {
    return request({
      url: '/api/config/ai-models',
      method: 'post',
      data
    })
  },

  // 更新AI模型
  update(id: number, data: any) {
    return request({
      url: `/api/config/ai-models/${id}`,
      method: 'put',
      data
    })
  },

  // 删除AI模型
  delete(id: number) {
    return request({
      url: `/api/config/ai-models/${id}`,
      method: 'delete'
    })
  },

  // 启用AI模型
  enable(id: number) {
    return request({
      url: `/api/config/ai-models/${id}/enable`,
      method: 'post'
    })
  },

  // 禁用AI模型
  disable(id: number) {
    return request({
      url: `/api/config/ai-models/${id}/disable`,
      method: 'post'
    })
  },

  // 测试AI模型
  test(id: number, data: any) {
    return request({
      url: `/api/config/ai-models/${id}/test`,
      method: 'post',
      data
    })
  },

  // 获取调用统计
  getStats(id: number, params: any) {
    return request({
      url: `/api/config/ai-models/${id}/stats`,
      method: 'get',
      params
    })
  },

  // 获取调用日志
  getCallLogs(id: number, params: any) {
    return request({
      url: `/api/config/ai-models/${id}/logs`,
      method: 'get',
      params
    })
  }
}

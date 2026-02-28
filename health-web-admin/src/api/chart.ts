import request from '@/utils/request'

// 图表数据API

export const chartApi = {
  // 获取血压趋势数据
  getBloodPressureTrend(patientId: string, params: any) {
    return request({
      url: `/api/health/blood-pressure/trend/${patientId}`,
      method: 'get',
      params
    })
  },

  // 获取血糖趋势数据
  getBloodSugarTrend(patientId: string, params: any) {
    return request({
      url: `/api/health/blood-sugar/trend/${patientId}`,
      method: 'get',
      params
    })
  },

  // 获取心率趋势数据
  getHeartRateTrend(patientId: string, params: any) {
    return request({
      url: `/api/health/heart-rate/trend/${patientId}`,
      method: 'get',
      params
    })
  },

  // 获取体重趋势数据
  getWeightTrend(patientId: string, params: any) {
    return request({
      url: `/api/health/weight/trend/${patientId}`,
      method: 'get',
      params
    })
  },

  // 导出图表数据
  exportChartData(type: string, patientId: string, params: any) {
    return request({
      url: `/api/health/export/${type}/${patientId}`,
      method: 'get',
      params,
      responseType: 'blob'
    })
  }
}

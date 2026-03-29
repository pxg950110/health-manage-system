/**
 * 网络请求工具
 */

// API 基础地址配置
const BASE_URL = {
  dev: 'http://localhost:9100/api',
  prod: 'https://api.health.com/api'
}

const BASE_URL_CONFIG = BASE_URL.dev

/**
 * 请求拦截器
 */
const requestInterceptor = (config) => {
  // 添加 token
  const token = uni.getStorageSync('token')
  if (token) {
    config.header = {
      ...config.header,
      'Authorization': `Bearer ${token}`
    }
  }

  // 添加时间戳防止缓存
  if (config.method === 'GET') {
    config.data = {
      ...config.data,
      _t: Date.now()
    }
  }

  return config
}

/**
 * 响应拦截器
 */
const responseInterceptor = (response) => {
  const { statusCode, data } = response

  // HTTP 状态码检查
  if (statusCode >= 200 && statusCode < 300) {
    // 业务状态码检查
    if (data.code === 0 || data.code === 200) {
      // 修复: 使用 !== undefined 而不是 || 以保留空数组 []
      return data.data !== undefined ? data.data : data
    } else if (data.code === 401) {
      // Token 过期，跳转登录
      uni.removeStorageSync('token')
      uni.removeStorageSync('userInfo')
      uni.reLaunch({
        url: '/pages/login/login'
      })
      return Promise.reject(new Error('登录已过期'))
    } else {
      // 业务错误
      uni.showToast({
        title: data.message || '请求失败',
        icon: 'none',
        duration: 2000
      })
      return Promise.reject(new Error(data.message || '请求失败'))
    }
  } else {
    // HTTP 错误
    uni.showToast({
      title: '网络请求失败',
      icon: 'none',
      duration: 2000
    })
    return Promise.reject(new Error('网络请求失败'))
  }
}

/**
 * 错误拦截器
 */
const errorInterceptor = (error) => {
  console.error('Request Error:', error)

  uni.showToast({
    title: '网络连接失败',
    icon: 'none',
    duration: 2000
  })

  return Promise.reject(error)
}

/**
 * 封装请求方法
 */
const http = {
  /**
   * GET 请求
   */
  get(url, data = {}, config = {}) {
    return this.request({
      url,
      method: 'GET',
      data,
      ...config
    })
  },

  /**
   * POST 请求
   */
  post(url, data = {}, config = {}) {
    return this.request({
      url,
      method: 'POST',
      data,
      ...config
    })
  },

  /**
   * PUT 请求
   */
  put(url, data = {}, config = {}) {
    return this.request({
      url,
      method: 'PUT',
      data,
      ...config
    })
  },

  /**
   * DELETE 请求
   */
  delete(url, data = {}, config = {}) {
    return this.request({
      url,
      method: 'DELETE',
      data,
      ...config
    })
  },

  /**
   * 通用请求方法（带重试逻辑）
   */
  request(config, retryCount = 0) {
    // 请求拦截
    const interceptedConfig = requestInterceptor({
      url: BASE_URL_CONFIG + config.url,
      timeout: 30000,
      header: {
        'Content-Type': 'application/json',
        ...config.header
      },
      ...config
    })

    return new Promise((resolve, reject) => {
      uni.request({
        ...interceptedConfig,
        success: (response) => {
          responseInterceptor(response)
            .then(resolve)
            .catch(reject)
        },
        fail: (error) => {
          // 网络错误重试逻辑：重试一次，延迟1秒
          if (retryCount === 0) {
            setTimeout(() => {
              this.request(config, 1)
                .then(resolve)
                .catch(reject)
            }, 1000)
          } else {
            errorInterceptor(error).catch(reject)
          }
        }
      })
    })
  },

  /**
   * 文件上传
   */
  upload(url, filePath, formData = {}, onProgress) {
    const token = uni.getStorageSync('token')

    return new Promise((resolve, reject) => {
      const uploadTask = uni.uploadFile({
        url: BASE_URL_CONFIG + url,
        filePath,
        name: 'file',
        formData,
        header: {
          'Authorization': token ? `Bearer ${token}` : ''
        },
        success: (response) => {
          try {
            const data = JSON.parse(response.data)
            if (data.code === 0 || data.code === 200) {
              // 修复: 使用 !== undefined 以保留空数组 []
              resolve(data.data !== undefined ? data.data : data)
            } else {
              uni.showToast({
                title: data.message || '上传失败',
                icon: 'none'
              })
              reject(new Error(data.message || '上传失败'))
            }
          } catch (e) {
            reject(e)
          }
        },
        fail: (error) => {
          uni.showToast({
            title: '上传失败',
            icon: 'none'
          })
          reject(error)
        }
      })

      // 监听上传进度
      if (onProgress) {
        uploadTask.onProgressUpdate((res) => {
          onProgress(res)
        })
      }
    })
  },

  /**
   * 文件下载
   */
  download(url) {
    const token = uni.getStorageSync('token')

    return new Promise((resolve, reject) => {
      const downloadTask = uni.downloadFile({
        url: BASE_URL_CONFIG + url,
        header: {
          'Authorization': token ? `Bearer ${token}` : ''
        },
        success: (response) => {
          if (response.statusCode === 200) {
            resolve(response.tempFilePath)
          } else {
            uni.showToast({
              title: '下载失败',
              icon: 'none'
            })
            reject(new Error('下载失败'))
          }
        },
        fail: reject
      })

      downloadTask.onProgressUpdate((res) => {
        console.log('下载进度', res.progress)
      })
    })
  }
}

export default http

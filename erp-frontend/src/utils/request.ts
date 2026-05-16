import axios from 'axios'
import type { AxiosInstance, AxiosRequestConfig, AxiosResponse, InternalAxiosRequestConfig } from 'axios'
import { ElMessage } from 'element-plus'
import type { ApiResponse } from '@/types'

// 创建 axios 实例
const service: AxiosInstance = axios.create({
  baseURL: '/api/v1',
  timeout: 30000
})

// 请求拦截器
service.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    console.error('Request error:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  (response: AxiosResponse<ApiResponse>) => {
    const res = response.data
    
    // 成功响应
    if (res.code === 200) {
      return res.data
    }
    
    // 业务错误
    const errorMessage = res.message || '请求失败'
    
    // 特定错误码处理
    switch (res.code) {
      case 401:
        // Token 无效或过期
        handleUnauthorized()
        break
      case 4001:
        // 用户不存在
        ElMessage.error('用户不存在')
        break
      case 4002:
        // 用户已被禁用
        ElMessage.error('用户已被禁用，请联系管理员')
        break
      case 4003:
        // 用户名或密码错误
        ElMessage.error('用户名或密码错误')
        break
      case 4004:
        // 验证码错误
        ElMessage.error('验证码错误')
        break
      default:
        ElMessage.error(errorMessage)
    }
    
    return Promise.reject(new Error(errorMessage))
  },
  (error) => {
    console.error('Response error:', error)
    
    if (error.response) {
      const { status, data } = error.response
      
      switch (status) {
        case 401:
          handleUnauthorized()
          break
        case 403:
          ElMessage.error('没有权限访问该资源')
          break
        case 404:
          ElMessage.error('请求的资源不存在')
          break
        case 500:
          ElMessage.error(data?.message || '服务器内部错误')
          break
        default:
          ElMessage.error(data?.message || '网络错误，请稍后重试')
      }
    } else if (error.code === 'ECONNABORTED') {
      ElMessage.error('请求超时，请稍后重试')
    } else {
      ElMessage.error('网络错误，请检查网络连接')
    }
    
    return Promise.reject(error)
  }
)

/**
 * 处理未授权（Token 过期或无效）
 * 注意：这里不跳转登录页，只提示用户。跳转逻辑在路由守卫中处理（页面刷新/重新打开时）
 */
function handleUnauthorized() {
  ElMessage.error('登录已过期，请刷新页面重新登录')
}

/**
 * 封装请求方法
 */
export function request<T = any>(config: AxiosRequestConfig): Promise<T> {
  return service(config) as Promise<T>
}

/**
 * GET 请求
 */
export function get<T = any>(url: string, params?: any): Promise<T> {
  return request({ url, method: 'get', params })
}

/**
 * POST 请求
 */
export function post<T = any>(url: string, data?: any): Promise<T> {
  return request({ url, method: 'post', data })
}

/**
 * PUT 请求
 */
export function put<T = any>(url: string, data?: any, params?: any): Promise<T> {
  return request({ url, method: 'put', data, params })
}

/**
 * DELETE 请求
 */
export function del<T = any>(url: string, params?: any): Promise<T> {
  return request({ url, method: 'delete', params })
}

export default service

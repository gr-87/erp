import { request } from '@/utils/request'

// 健康检查接口
export function checkHealth() {
  return request<{ status: string }>({
    url: '/health',
    method: 'get'
  })
}

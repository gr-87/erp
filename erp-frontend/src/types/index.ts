// 导出认证相关类型
export * from './auth'

// 导出系统管理相关类型
export * from './system'

// 导出基础资料相关类型
export * from './base'

// 用户信息（兼容旧代码）
export interface UserInfo {
  id: number
  username: string
  nickname: string
  avatar: string
  phone?: string
  email?: string
  deptId?: number
  deptName: string
  roles: string[]
  permissions: string[]
}

// 菜单项
export interface MenuItem {
  id: number
  name: string
  path: string
  icon: string
  children?: MenuItem[]
}

// API 响应格式
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
  timestamp: number
}

// 分页结果
export interface PageResult<T> {
  list: T[]
  total: number
  pageNum: number
  pageSize: number
  pages: number
}

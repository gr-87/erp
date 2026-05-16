/**
 * 用户相关类型定义
 */
export interface UserVO {
  id: number
  username: string
  nickname: string
  phone: string
  email: string
  avatar: string
  deptId: number
  deptName: string
  status: number
  createTime: string
  roleIds: number[]
  roleNames: string[]
}

export interface UserDTO {
  username: string
  password?: string
  nickname?: string
  phone?: string
  email?: string
  avatar?: string
  deptId?: number
  status?: number
  roleIds?: number[]
}

export interface UserQueryDTO {
  pageNum?: number
  pageSize?: number
  username?: string
  deptId?: number
  status?: number
}

/**
 * 角色相关类型定义
 */
export interface RoleVO {
  id: number
  roleName: string
  roleCode: string
  description: string
  sort: number
  status: number
  createTime: string
  permissionIds?: number[]
}

export interface RoleDTO {
  roleName: string
  roleCode: string
  description?: string
  sort?: number
  status?: number
  permissionIds?: number[]
}

export interface RoleQueryDTO {
  pageNum?: number
  pageSize?: number
  roleName?: string
  status?: number
}

/**
 * 部门相关类型定义
 */
export interface DeptVO {
  id: number
  parentId: number
  deptName: string
  deptCode: string
  leader: string
  phone: string
  sort: number
  status: number
  createTime: string
  children?: DeptVO[]
}

export interface DeptDTO {
  parentId?: number
  deptName: string
  deptCode?: string
  leader?: string
  phone?: string
  sort?: number
  status?: number
}

/**
 * 权限(菜单)相关类型定义
 */
export interface PermissionVO {
  id: number
  parentId: number
  name: string
  code: string
  type: number
  path: string
  component: string
  icon: string
  sort: number
  visible: number
  status: number
  createTime: string
  children?: PermissionVO[]
}

export interface PermissionDTO {
  parentId?: number
  name: string
  code?: string
  type: number
  path?: string
  component?: string
  icon?: string
  sort?: number
  visible?: number
  status?: number
}

/**
 * 操作日志相关类型定义
 */
export interface OperationLogVO {
  id: number
  userId: number
  username: string
  module: string
  operation: string
  method: string
  params: string
  ip: string
  status: number
  errorMsg: string
  operationTime: string
}

export interface OperationLogQueryDTO {
  pageNum?: number
  pageSize?: number
  username?: string
  module?: string
  startTime?: string
  endTime?: string
}

/**
 * 登录日志相关类型定义
 */
export interface LoginLogVO {
  id: number
  userId: number
  username: string
  ip: string
  location: string
  browser: string
  os: string
  status: number
  msg: string
  loginTime: string
}

export interface LoginLogQueryDTO {
  pageNum?: number
  pageSize?: number
  username?: string
  status?: number
  startTime?: string
  endTime?: string
}

/**
 * 个人资料VO
 */
export interface UserProfileVO {
  id: number
  username: string
  nickname: string
  phone: string
  email: string
  avatar: string
  deptId: number
  deptName: string
  roles: string[]
  status: number
  createTime: string
}

/**
 * 个人资料更新DTO
 */
export interface UserProfileDTO {
  nickname?: string
  phone?: string
  email?: string
  avatar?: string
}

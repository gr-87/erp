import { get, post, put, del } from '@/utils/request'
import type { PageResult } from '@/types'
import type { UserVO, UserDTO, UserQueryDTO, UserProfileVO, UserProfileDTO } from '@/types/system'

/**
 * 分页查询用户列表
 */
export function getUserList(params: UserQueryDTO) {
  return get<PageResult<UserVO>>('/system/users', params)
}

/**
 * 获取用户详情
 */
export function getUserById(id: number) {
  return get<UserVO>(`/system/users/${id}`)
}

/**
 * 新增用户
 */
export function addUser(data: UserDTO) {
  return post<{ id: number }>('/system/users', data)
}

/**
 * 修改用户
 */
export function updateUser(id: number, data: UserDTO) {
  return put(`/system/users/${id}`, data)
}

/**
 * 删除用户
 */
export function deleteUser(id: number) {
  return del(`/system/users/${id}`)
}

/**
 * 重置密码
 */
export function resetPassword(id: number) {
  return put(`/system/users/${id}/password/reset`)
}

/**
 * 修改用户状态
 */
export function updateUserStatus(id: number, status: number) {
  return put(`/system/users/${id}/status`, { status })
}

/**
 * 获取当前用户个人资料
 */
export function getUserProfile() {
  return get<UserProfileVO>('/system/users/profile')
}

/**
 * 更新当前用户个人资料
 */
export function updateUserProfile(data: UserProfileDTO) {
  return put('/system/users/profile', data)
}

/**
 * 更新当前用户头像
 */
export function updateUserAvatar(avatar: string) {
  return put<{ avatar: string; oldAvatar: string }>('/system/users/profile/avatar', { avatar })
}

import { get, post, put, del } from '@/utils/request'
import type { PageResult } from '@/types'
import type { RoleVO, RoleDTO, RoleQueryDTO } from '@/types/system'

/**
 * 分页查询角色列表
 */
export function getRoleList(params: RoleQueryDTO) {
  return get<PageResult<RoleVO>>('/system/roles', params)
}

/**
 * 获取所有角色（下拉选择用）
 */
export function getAllRoles() {
  return get<RoleVO[]>('/system/roles/all')
}

/**
 * 获取角色详情
 */
export function getRoleById(id: number) {
  return get<RoleVO>(`/system/roles/${id}`)
}

/**
 * 新增角色
 */
export function addRole(data: RoleDTO) {
  return post<{ id: number }>('/system/roles', data)
}

/**
 * 修改角色
 */
export function updateRole(id: number, data: RoleDTO) {
  return put(`/system/roles/${id}`, data)
}

/**
 * 删除角色
 */
export function deleteRole(id: number) {
  return del(`/system/roles/${id}`)
}

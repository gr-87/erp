import { get, post, put, del } from '@/utils/request'
import type { PermissionVO, PermissionDTO } from '@/types/system'

/**
 * 获取权限树
 */
export function getPermissionTree() {
  return get<PermissionVO[]>('/system/permissions/tree')
}

/**
 * 新增权限
 */
export function addPermission(data: PermissionDTO) {
  return post<number>('/system/permissions', data)
}

/**
 * 修改权限
 */
export function updatePermission(id: number, data: PermissionDTO) {
  return put(`/system/permissions/${id}`, data)
}

/**
 * 删除权限
 */
export function deletePermission(id: number) {
  return del(`/system/permissions/${id}`)
}

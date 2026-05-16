import { get, post, put, del } from '@/utils/request'
import type { DeptVO, DeptDTO } from '@/types/system'

/**
 * 获取部门列表（扁平）
 */
export function getDeptList() {
  return get<DeptVO[]>('/system/depts')
}

/**
 * 获取部门树
 */
export function getDeptTree() {
  return get<DeptVO[]>('/system/depts/tree')
}

/**
 * 新增部门
 */
export function addDept(data: DeptDTO) {
  return post<number>('/system/depts', data)
}

/**
 * 修改部门
 */
export function updateDept(id: number, data: DeptDTO) {
  return put(`/system/depts/${id}`, data)
}

/**
 * 删除部门
 */
export function deleteDept(id: number) {
  return del(`/system/depts/${id}`)
}

import { get, post, put, del } from '@/utils/request'
import type { PageResult } from '@/types'
import type { BaseSupplier, SupplierDTO, SupplierQueryDTO } from '@/types/base'

/**
 * 分页查询供应商列表
 */
export function getSupplierList(params: SupplierQueryDTO) {
  return get<PageResult<BaseSupplier>>('/base/suppliers', params)
}

/**
 * 获取所有供应商(下拉选择用)
 */
export function getAllSuppliers() {
  return get<BaseSupplier[]>('/base/suppliers/all')
}

/**
 * 获取供应商详情
 */
export function getSupplierById(id: number) {
  return get<BaseSupplier>(`/base/suppliers/${id}`)
}

/**
 * 新增供应商
 */
export function addSupplier(data: SupplierDTO) {
  return post('/base/suppliers', data)
}

/**
 * 修改供应商
 */
export function updateSupplier(id: number, data: SupplierDTO) {
  return put(`/base/suppliers/${id}`, data)
}

/**
 * 删除供应商
 */
export function deleteSupplier(id: number) {
  return del(`/base/suppliers/${id}`)
}

/**
 * 修改供应商状态
 */
export function updateSupplierStatus(id: number, status: number) {
  return put(`/base/suppliers/${id}/status`, { status })
}

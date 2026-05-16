import { get, post, put, del } from '@/utils/request'
import type { BaseWarehouse, WarehouseDTO } from '@/types/base'

/**
 * 获取仓库列表
 */
export function getWarehouseList(params?: { warehouseName?: string; warehouseType?: number; status?: number }) {
  return get<BaseWarehouse[]>('/base/warehouses', params)
}

/**
 * 获取所有仓库(下拉选择用)
 */
export function getAllWarehouses() {
  return get<BaseWarehouse[]>('/base/warehouses/all')
}

/**
 * 获取仓库详情
 */
export function getWarehouseById(id: number) {
  return get<BaseWarehouse>(`/base/warehouses/${id}`)
}

/**
 * 新增仓库
 */
export function addWarehouse(data: WarehouseDTO) {
  return post('/base/warehouses', data)
}

/**
 * 修改仓库
 */
export function updateWarehouse(id: number, data: WarehouseDTO) {
  return put(`/base/warehouses/${id}`, data)
}

/**
 * 删除仓库
 */
export function deleteWarehouse(id: number) {
  return del(`/base/warehouses/${id}`)
}

import { get, post, put, del } from '@/utils/request'
import type { InventoryQuery, InventoryVO, InventoryDetailVO, InventoryDTO } from '@/types/wms'
import type { PageResult } from '@/types'

/** 分页查询盘点单列表 */
export function getInventoryPage(params: InventoryQuery) {
  return get<PageResult<InventoryVO>>('/wms/inventories', params)
}

/** 获取盘点单详情 */
export function getInventoryById(id: number) {
  return get<InventoryDetailVO>(`/wms/inventories/${id}`)
}

/** 新增盘点单 */
export function addInventory(data: InventoryDTO) {
  return post<number>('/wms/inventories', data)
}

/** 编辑盘点单 */
export function updateInventory(id: number, data: InventoryDTO) {
  return put(`/wms/inventories/${id}`, data)
}

/** 删除盘点单 */
export function deleteInventory(id: number) {
  return del(`/wms/inventories/${id}`)
}

/** 提交审核 */
export function submitInventoryAudit(id: number) {
  return put(`/wms/inventories/${id}/submit`)
}

/** 审核盘点单 */
export function auditInventory(id: number, passed: boolean, remark?: string) {
  return put(`/wms/inventories/${id}/audit`, null, { passed, remark })
}

/** 取消盘点单 */
export function cancelInventory(id: number) {
  return put(`/wms/inventories/${id}/cancel`)
}

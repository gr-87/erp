import { get, post, put, del } from '@/utils/request'
import type { PageResult } from '@/types'
import type { 
  PurRequestVO, 
  PurRequestDetailVO, 
  PurRequestDTO, 
  PurRequestQueryDTO 
} from '@/types/purchase'

/**
 * 分页查询采购申请列表
 */
export function getRequestList(params: PurRequestQueryDTO) {
  return get<PageResult<PurRequestVO>>('/purchase/requests', params)
}

/**
 * 获取采购申请详情
 */
export function getRequestById(id: number) {
  return get<PurRequestDetailVO>(`/purchase/requests/${id}`)
}

/**
 * 新增采购申请
 */
export function addRequest(data: PurRequestDTO) {
  return post<number>('/purchase/requests', data)
}

/**
 * 修改采购申请
 */
export function updateRequest(id: number, data: PurRequestDTO) {
  return put(`/purchase/requests/${id}`, data)
}

/**
 * 删除采购申请
 */
export function deleteRequest(id: number) {
  return del(`/purchase/requests/${id}`)
}

/**
 * 提交采购申请
 */
export function submitRequest(id: number) {
  return put(`/purchase/requests/${id}/submit`)
}

/**
 * 审核采购申请
 */
export function auditRequest(id: number, approved: boolean, auditRemark?: string) {
  return put(`/purchase/requests/${id}/audit`, { approved, auditRemark })
}

/**
 * 采购申请转订单
 */
export function convertToOrder(id: number, supplierId: number, warehouseId?: number, expectDate?: string) {
  return post<number>(`/purchase/requests/${id}/to-order`, { supplierId, warehouseId, expectDate })
}

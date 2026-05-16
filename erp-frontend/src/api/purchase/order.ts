import { get, post, put, del } from '@/utils/request'
import type { PageResult } from '@/types'
import type { 
  PurOrderVO, 
  PurOrderDetailVO, 
  PurOrderDTO, 
  PurOrderQueryDTO 
} from '@/types/purchase'

/**
 * 分页查询采购订单列表
 */
export function getOrderList(params: PurOrderQueryDTO) {
  return get<PageResult<PurOrderVO>>('/purchase/orders', params)
}

/**
 * 获取采购订单详情
 */
export function getOrderById(id: number) {
  return get<PurOrderDetailVO>(`/purchase/orders/${id}`)
}

/**
 * 获取待入库的采购订单
 */
export function getPendingReceiptOrders() {
  return get<PurOrderVO[]>('/purchase/orders/pending-receipt')
}

/**
 * 新增采购订单
 */
export function addOrder(data: PurOrderDTO) {
  return post<number>('/purchase/orders', data)
}

/**
 * 修改采购订单
 */
export function updateOrder(id: number, data: PurOrderDTO) {
  return put(`/purchase/orders/${id}`, data)
}

/**
 * 删除采购订单
 */
export function deleteOrder(id: number) {
  return del(`/purchase/orders/${id}`)
}

/**
 * 提交采购订单
 */
export function submitOrder(id: number) {
  return put(`/purchase/orders/${id}/submit`)
}

/**
 * 审核采购订单
 */
export function auditOrder(id: number, approved: boolean, auditRemark?: string) {
  return put(`/purchase/orders/${id}/audit`, { approved, auditRemark })
}

/**
 * 关闭采购订单
 */
export function closeOrder(id: number) {
  return put(`/purchase/orders/${id}/close`)
}

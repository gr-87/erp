import { get, post, put, del } from '@/utils/request'
import type { PageResult } from '@/types'
import type { 
  SaleOrderVO, 
  SaleOrderDetailVO, 
  SaleOrderDTO, 
  SaleOrderQueryDTO 
} from '@/types/sale'

/**
 * 分页查询销售订单列表
 */
export function getOrderList(params: SaleOrderQueryDTO) {
  return get<PageResult<SaleOrderVO>>('/sale/orders', params)
}

/**
 * 获取销售订单详情
 */
export function getOrderById(id: number) {
  return get<SaleOrderDetailVO>(`/sale/orders/${id}`)
}

/**
 * 获取待发货的销售订单
 */
export function getPendingDeliveryOrders() {
  return get<SaleOrderVO[]>('/sale/orders/pending-delivery')
}

/**
 * 新增销售订单
 */
export function addOrder(data: SaleOrderDTO) {
  return post<number>('/sale/orders', data)
}

/**
 * 修改销售订单
 */
export function updateOrder(id: number, data: SaleOrderDTO) {
  return put(`/sale/orders/${id}`, data)
}

/**
 * 删除销售订单
 */
export function deleteOrder(id: number) {
  return del(`/sale/orders/${id}`)
}

/**
 * 提交销售订单
 */
export function submitOrder(id: number) {
  return put(`/sale/orders/${id}/submit`)
}

/**
 * 审核销售订单
 */
export function auditOrder(id: number, approved: boolean, auditRemark?: string) {
  return put(`/sale/orders/${id}/audit`, { approved, auditRemark })
}

/**
 * 关闭销售订单
 */
export function closeOrder(id: number) {
  return put(`/sale/orders/${id}/close`)
}

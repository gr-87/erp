import { get, post, put, del } from '@/utils/request'
import type { PageResult } from '@/types'
import type { 
  SaleDeliveryVO, 
  SaleDeliveryDetailVO, 
  SaleDeliveryDTO, 
  SaleDeliveryQueryDTO 
} from '@/types/sale'

/**
 * 分页查询销售发货列表
 */
export function getDeliveryList(params: SaleDeliveryQueryDTO) {
  return get<PageResult<SaleDeliveryVO>>('/sale/deliveries', params)
}

/**
 * 获取销售发货详情
 */
export function getDeliveryById(id: number) {
  return get<SaleDeliveryDetailVO>(`/sale/deliveries/${id}`)
}

/**
 * 新增销售发货
 */
export function addDelivery(data: SaleDeliveryDTO) {
  return post<number>('/sale/deliveries', data)
}

/**
 * 确认发货
 */
export function confirmDelivery(id: number) {
  return put(`/sale/deliveries/${id}/confirm`)
}

/**
 * 删除销售发货
 */
export function deleteDelivery(id: number) {
  return del(`/sale/deliveries/${id}`)
}

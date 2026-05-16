import { get, post, put, del } from '@/utils/request'
import type { PageResult } from '@/types'
import type { 
  SaleReturnVO, 
  SaleReturnDetailVO, 
  SaleReturnDTO, 
  SaleReturnQueryDTO 
} from '@/types/sale'

/**
 * 分页查询销售退货列表
 */
export function getReturnList(params: SaleReturnQueryDTO) {
  return get<PageResult<SaleReturnVO>>('/sale/returns', params)
}

/**
 * 获取销售退货详情
 */
export function getReturnById(id: number) {
  return get<SaleReturnDetailVO>(`/sale/returns/${id}`)
}

/**
 * 新增销售退货
 */
export function addReturn(data: SaleReturnDTO) {
  return post<number>('/sale/returns', data)
}

/**
 * 确认退货
 */
export function confirmReturn(id: number) {
  return put(`/sale/returns/${id}/confirm`)
}

/**
 * 删除销售退货
 */
export function deleteReturn(id: number) {
  return del(`/sale/returns/${id}`)
}

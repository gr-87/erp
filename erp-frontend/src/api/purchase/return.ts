import { get, post, put, del } from '@/utils/request'
import type { PageResult } from '@/types'
import type { 
  PurReturnVO, 
  PurReturnDetailVO, 
  PurReturnDTO, 
  PurReturnQueryDTO 
} from '@/types/purchase'

/**
 * 分页查询采购退货列表
 */
export function getReturnList(params: PurReturnQueryDTO) {
  return get<PageResult<PurReturnVO>>('/purchase/returns', params)
}

/**
 * 获取采购退货详情
 */
export function getReturnById(id: number) {
  return get<PurReturnDetailVO>(`/purchase/returns/${id}`)
}

/**
 * 新增采购退货单
 */
export function addReturn(data: PurReturnDTO) {
  return post<number>('/purchase/returns', data)
}

/**
 * 确认采购退货
 */
export function confirmReturn(id: number) {
  return put(`/purchase/returns/${id}/confirm`)
}

/**
 * 删除采购退货单
 */
export function deleteReturn(id: number) {
  return del(`/purchase/returns/${id}`)
}

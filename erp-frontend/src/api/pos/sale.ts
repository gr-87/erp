import { get, post, del } from '@/utils/request'
import type { PosSaleQuery, PosSaleVO, PosSaleDetailVO, PosSaleDTO } from '@/types/pos'
import type { PageResult } from '@/types'

/** 分页查询零售单列表 */
export function getPosSalePage(params: PosSaleQuery) {
  return get<PageResult<PosSaleVO>>('/pos/sales', params)
}

/** 获取零售单详情 */
export function getPosSaleById(id: number) {
  return get<PosSaleDetailVO>(`/pos/sales/${id}`)
}

/** 创建零售单(结算) */
export function createPosSale(data: PosSaleDTO) {
  return post<number>('/pos/sales', data)
}

/** 挂单 */
export function holdPosSale(data: PosSaleDTO) {
  return post<number>('/pos/sales/hold', data)
}

/** 获取挂单列表 */
export function getHeldSales() {
  return get<PosSaleVO[]>('/pos/sales/held')
}

/** 取消挂单 */
export function cancelHeldSale(id: number) {
  return del(`/pos/sales/held/${id}`)
}

/** 取单(继续结算) */
export function resumePosSale(id: number, data: PosSaleDTO) {
  return post<number>(`/pos/sales/held/${id}/resume`, data)
}

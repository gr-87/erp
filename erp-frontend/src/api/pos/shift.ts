import { get, post, put } from '@/utils/request'
import type { ShiftQuery, ShiftVO, ShiftDTO } from '@/types/pos'
import type { PageResult } from '@/types'

/** 分页查询交班记录 */
export function getShiftPage(params: ShiftQuery) {
  return get<PageResult<ShiftVO>>('/pos/shifts', params)
}

/** 获取交班详情 */
export function getShiftById(id: number) {
  return get<ShiftVO>(`/pos/shifts/${id}`)
}

/** 开班 */
export function startShift(data: ShiftDTO) {
  return post<number>('/pos/shifts/start', data)
}

/** 交班 */
export function endShift(id: number, data: ShiftDTO) {
  return put(`/pos/shifts/${id}/end`, data)
}

/** 获取当前班次 */
export function getCurrentShift(warehouseId: number) {
  return get<ShiftVO>('/pos/shifts/current', { warehouseId })
}

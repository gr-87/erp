import { get, post, put, del } from '@/utils/request'
import type { UnitVO, UnitDTO } from '@/types/base'

/**
 * 获取所有单位列表
 */
export function getUnitList() {
  return get<UnitVO[]>('/base/units')
}

/**
 * 新增单位
 */
export function addUnit(data: UnitDTO) {
  return post('/base/units', data)
}

/**
 * 修改单位
 */
export function updateUnit(id: number, data: UnitDTO) {
  return put(`/base/units/${id}`, data)
}

/**
 * 删除单位
 */
export function deleteUnit(id: number) {
  return del(`/base/units/${id}`)
}

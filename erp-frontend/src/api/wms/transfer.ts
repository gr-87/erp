import { get, post, put, del } from '@/utils/request'
import type { TransferQuery, TransferVO, TransferDetailVO, TransferDTO } from '@/types/wms'
import type { PageResult } from '@/types'

/** 分页查询调拨单列表 */
export function getTransferPage(params: TransferQuery) {
  return get<PageResult<TransferVO>>('/wms/transfers', params)
}

/** 获取调拨单详情 */
export function getTransferById(id: number) {
  return get<TransferDetailVO>(`/wms/transfers/${id}`)
}

/** 新增调拨单 */
export function addTransfer(data: TransferDTO) {
  return post<number>('/wms/transfers', data)
}

/** 编辑调拨单 */
export function updateTransfer(id: number, data: TransferDTO) {
  return put(`/wms/transfers/${id}`, data)
}

/** 删除调拨单 */
export function deleteTransfer(id: number) {
  return del(`/wms/transfers/${id}`)
}

/** 提交审核 */
export function submitTransferAudit(id: number) {
  return put(`/wms/transfers/${id}/submit`)
}

/** 审核调拨单 */
export function auditTransfer(id: number, passed: boolean, remark?: string) {
  return put(`/wms/transfers/${id}/audit`, null, { passed, remark })
}

/** 调出确认 */
export function confirmTransferOut(id: number) {
  return put(`/wms/transfers/${id}/out`)
}

/** 调入确认 */
export function confirmTransferIn(id: number) {
  return put(`/wms/transfers/${id}/in`)
}

/** 取消调拨单 */
export function cancelTransfer(id: number) {
  return put(`/wms/transfers/${id}/cancel`)
}

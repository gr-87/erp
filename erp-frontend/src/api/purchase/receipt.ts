import { get, post, put, del } from '@/utils/request'
import type { PageResult } from '@/types'
import type { 
  PurReceiptVO, 
  PurReceiptDetailVO, 
  PurReceiptDTO, 
  PurReceiptQueryDTO 
} from '@/types/purchase'

/**
 * 分页查询采购入库列表
 */
export function getReceiptList(params: PurReceiptQueryDTO) {
  return get<PageResult<PurReceiptVO>>('/purchase/receipts', params)
}

/**
 * 获取采购入库详情
 */
export function getReceiptById(id: number) {
  return get<PurReceiptDetailVO>(`/purchase/receipts/${id}`)
}

/**
 * 新增采购入库单
 */
export function addReceipt(data: PurReceiptDTO) {
  return post<number>('/purchase/receipts', data)
}

/**
 * 确认采购入库
 */
export function confirmReceipt(id: number) {
  return put(`/purchase/receipts/${id}/confirm`)
}

/**
 * 删除采购入库单
 */
export function deleteReceipt(id: number) {
  return del(`/purchase/receipts/${id}`)
}

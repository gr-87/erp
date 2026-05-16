import request from '@/utils/request'
import type { ReceivableQuery, ReceiptQuery, ReceiptDTO } from '@/types/finance'

// 分页查询应收账款
export function getReceivableList(params: ReceivableQuery) {
  return request({
    url: '/finance/receivables',
    method: 'get',
    params
  })
}

// 获取客户待收账款
export function getUnreceivedByCustomer(customerId: number) {
  return request({
    url: `/finance/receivables/customer/${customerId}`,
    method: 'get'
  })
}

// 应收账龄分析
export function getReceivableAging() {
  return request({
    url: '/finance/receivables/aging',
    method: 'get'
  })
}

// 分页查询收款单
export function getReceiptList(params: ReceiptQuery) {
  return request({
    url: '/finance/receivables/receipts',
    method: 'get',
    params
  })
}

// 获取收款单详情
export function getReceiptDetail(id: number) {
  return request({
    url: `/finance/receivables/receipts/${id}`,
    method: 'get'
  })
}

// 创建收款单
export function createReceipt(data: ReceiptDTO) {
  return request({
    url: '/finance/receivables/receipt',
    method: 'post',
    data
  })
}

// 审核收款单
export function auditReceipt(id: number, approved: boolean, auditRemark?: string) {
  return request({
    url: `/finance/receivables/receipt/${id}/audit`,
    method: 'put',
    data: { approved, auditRemark }
  })
}

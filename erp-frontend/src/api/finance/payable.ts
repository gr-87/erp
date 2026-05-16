import request from '@/utils/request'
import type { PayableQuery, PaymentQuery, PaymentDTO } from '@/types/finance'

// 分页查询应付账款
export function getPayableList(params: PayableQuery) {
  return request({
    url: '/finance/payables',
    method: 'get',
    params
  })
}

// 获取供应商待付账款
export function getUnpaidBySupplier(supplierId: number) {
  return request({
    url: `/finance/payables/supplier/${supplierId}`,
    method: 'get'
  })
}

// 应付账龄分析
export function getPayableAging() {
  return request({
    url: '/finance/payables/aging',
    method: 'get'
  })
}

// 分页查询付款单
export function getPaymentList(params: PaymentQuery) {
  return request({
    url: '/finance/payables/payments',
    method: 'get',
    params
  })
}

// 获取付款单详情
export function getPaymentDetail(id: number) {
  return request({
    url: `/finance/payables/payments/${id}`,
    method: 'get'
  })
}

// 创建付款单
export function createPayment(data: PaymentDTO) {
  return request({
    url: '/finance/payables/payment',
    method: 'post',
    data
  })
}

// 审核付款单
export function auditPayment(id: number, approved: boolean, auditRemark?: string) {
  return request({
    url: `/finance/payables/payment/${id}/audit`,
    method: 'put',
    data: { approved, auditRemark }
  })
}

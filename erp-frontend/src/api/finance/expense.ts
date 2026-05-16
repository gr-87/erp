import request from '@/utils/request'
import type { ExpenseQuery, ExpenseDTO } from '@/types/finance'

// 分页查询费用单
export function getExpenseList(params: ExpenseQuery) {
  return request({
    url: '/finance/expenses',
    method: 'get',
    params
  })
}

// 获取费用单详情
export function getExpenseDetail(id: number) {
  return request({
    url: `/finance/expenses/${id}`,
    method: 'get'
  })
}

// 新增费用单
export function addExpense(data: ExpenseDTO) {
  return request({
    url: '/finance/expenses',
    method: 'post',
    data
  })
}

// 创建费用单（别名）
export const createExpense = addExpense

// 修改费用单
export function updateExpense(id: number, data: ExpenseDTO) {
  return request({
    url: `/finance/expenses/${id}`,
    method: 'put',
    data
  })
}

// 删除费用单
export function deleteExpense(id: number) {
  return request({
    url: `/finance/expenses/${id}`,
    method: 'delete'
  })
}

// 审核费用单
export function auditExpense(id: number, approved: boolean, auditRemark?: string) {
  return request({
    url: `/finance/expenses/${id}/audit`,
    method: 'put',
    data: { approved, auditRemark }
  })
}

// 支付费用单
export function payExpense(id: number) {
  return request({
    url: `/finance/expenses/${id}/pay`,
    method: 'put'
  })
}

// 获取费用类型列表
export function getExpenseTypes() {
  return request({
    url: '/finance/expenses/types',
    method: 'get'
  })
}

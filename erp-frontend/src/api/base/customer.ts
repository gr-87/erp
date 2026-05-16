import { get, post, put, del } from '@/utils/request'
import type { PageResult } from '@/types'
import type { BaseCustomer, CustomerDTO, CustomerQueryDTO } from '@/types/base'

/**
 * 分页查询客户列表
 */
export function getCustomerList(params: CustomerQueryDTO) {
  return get<PageResult<BaseCustomer>>('/base/customers', params)
}

/**
 * 获取所有客户(下拉选择用)
 */
export function getAllCustomers() {
  return get<BaseCustomer[]>('/base/customers/all')
}

/**
 * 获取客户详情
 */
export function getCustomerById(id: number) {
  return get<BaseCustomer>(`/base/customers/${id}`)
}

/**
 * 新增客户
 */
export function addCustomer(data: CustomerDTO) {
  return post('/base/customers', data)
}

/**
 * 修改客户
 */
export function updateCustomer(id: number, data: CustomerDTO) {
  return put(`/base/customers/${id}`, data)
}

/**
 * 删除客户
 */
export function deleteCustomer(id: number) {
  return del(`/base/customers/${id}`)
}

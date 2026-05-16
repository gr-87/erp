import { get, post, put, del } from '@/utils/request'
import type { PageResult } from '@/types'
import type { 
  SaleQuotationVO, 
  SaleQuotationDetailVO, 
  SaleQuotationDTO, 
  SaleQuotationQueryDTO 
} from '@/types/sale'

/**
 * 分页查询销售报价列表
 */
export function getQuotationList(params: SaleQuotationQueryDTO) {
  return get<PageResult<SaleQuotationVO>>('/sale/quotations', params)
}

/**
 * 获取销售报价详情
 */
export function getQuotationById(id: number) {
  return get<SaleQuotationDetailVO>(`/sale/quotations/${id}`)
}

/**
 * 新增销售报价
 */
export function addQuotation(data: SaleQuotationDTO) {
  return post<number>('/sale/quotations', data)
}

/**
 * 修改销售报价
 */
export function updateQuotation(id: number, data: SaleQuotationDTO) {
  return put(`/sale/quotations/${id}`, data)
}

/**
 * 删除销售报价
 */
export function deleteQuotation(id: number) {
  return del(`/sale/quotations/${id}`)
}

/**
 * 报价转订单
 */
export function quotationToOrder(id: number) {
  return post<number>(`/sale/quotations/${id}/to-order`)
}

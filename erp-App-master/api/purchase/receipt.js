import request from '@/utils/request'

// 分页查询采购入库列表
export function listReceipt(query) {
  return request({
    url: '/api/v1/purchase/receipts',
    method: 'get',
    params: query
  })
}

// 获取采购入库详情
export function getReceipt(id) {
  return request({
    url: `/api/v1/purchase/receipts/${id}`,
    method: 'get'
  })
}

// 新增采购入库单
export function addReceipt(data) {
  return request({
    url: '/api/v1/purchase/receipts',
    method: 'post',
    data: data
  })
}

// 确认采购入库
export function confirmReceipt(id) {
  return request({
    url: `/api/v1/purchase/receipts/${id}/confirm`,
    method: 'put'
  })
}

// 删除采购入库单
export function deleteReceipt(id) {
  return request({
    url: `/api/v1/purchase/receipts/${id}`,
    method: 'delete'
  })
}

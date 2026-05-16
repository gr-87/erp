import request from '@/utils/request'

// 分页查询采购订单列表
export function listOrder(query) {
  return request({
    url: '/api/v1/purchase/orders',
    method: 'get',
    params: query
  })
}

// 获取采购订单详情
export function getOrder(id) {
  return request({
    url: `/api/v1/purchase/orders/${id}`,
    method: 'get'
  })
}

// 获取待入库的采购订单
export function getPendingReceiptOrders() {
  return request({
    url: '/api/v1/purchase/orders/pending-receipt',
    method: 'get'
  })
}

// 新增采购订单
export function addOrder(data) {
  return request({
    url: '/api/v1/purchase/orders',
    method: 'post',
    data: data
  })
}

// 修改采购订单
export function updateOrder(id, data) {
  return request({
    url: `/api/v1/purchase/orders/${id}`,
    method: 'put',
    data: data
  })
}

// 删除采购订单
export function deleteOrder(id) {
  return request({
    url: `/api/v1/purchase/orders/${id}`,
    method: 'delete'
  })
}

// 提交采购订单
export function submitOrder(id) {
  return request({
    url: `/api/v1/purchase/orders/${id}/submit`,
    method: 'put'
  })
}

// 审核采购订单
export function auditOrder(id, data) {
  return request({
    url: `/api/v1/purchase/orders/${id}/audit`,
    method: 'put',
    data: data
  })
}

// 关闭采购订单
export function closeOrder(id) {
  return request({
    url: `/api/v1/purchase/orders/${id}/close`,
    method: 'put'
  })
}

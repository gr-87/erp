import request from '@/utils/request'

// 分页查询采购申请列表
export function listRequest(query) {
  return request({
    url: '/api/v1/purchase/requests',
    method: 'get',
    params: query
  })
}

// 获取采购申请详情
export function getRequest(id) {
  return request({
    url: `/api/v1/purchase/requests/${id}`,
    method: 'get'
  })
}

// 新增采购申请
export function addRequest(data) {
  return request({
    url: '/api/v1/purchase/requests',
    method: 'post',
    data: data
  })
}

// 修改采购申请
export function updateRequest(id, data) {
  return request({
    url: `/api/v1/purchase/requests/${id}`,
    method: 'put',
    data: data
  })
}

// 删除采购申请
export function deleteRequest(id) {
  return request({
    url: `/api/v1/purchase/requests/${id}`,
    method: 'delete'
  })
}

// 提交采购申请
export function submitRequest(id) {
  return request({
    url: `/api/v1/purchase/requests/${id}/submit`,
    method: 'put'
  })
}

// 审核采购申请
export function auditRequest(id, data) {
  return request({
    url: `/api/v1/purchase/requests/${id}/audit`,
    method: 'put',
    data: data
  })
}

// 采购申请转订单
export function requestToOrder(id, data) {
  return request({
    url: `/api/v1/purchase/requests/${id}/to-order`,
    method: 'post',
    data: data
  })
}

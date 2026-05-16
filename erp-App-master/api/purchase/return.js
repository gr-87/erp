import request from '@/utils/request'

// 分页查询采购退货列表
export function listReturn(query) {
  return request({
    url: '/api/v1/purchase/returns',
    method: 'get',
    params: query
  })
}

// 获取采购退货详情
export function getReturn(id) {
  return request({
    url: `/api/v1/purchase/returns/${id}`,
    method: 'get'
  })
}

// 新增采购退货单
export function addReturn(data) {
  return request({
    url: '/api/v1/purchase/returns',
    method: 'post',
    data: data
  })
}

// 确认采购退货
export function confirmReturn(id) {
  return request({
    url: `/api/v1/purchase/returns/${id}/confirm`,
    method: 'put'
  })
}

// 删除采购退货单
export function deleteReturn(id) {
  return request({
    url: `/api/v1/purchase/returns/${id}`,
    method: 'delete'
  })
}

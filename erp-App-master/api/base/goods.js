import request from '@/utils/request'

// 获取所有商品(下拉选择用)
export function listAllGoods() {
  return request({
    url: '/api/v1/base/goods/all',
    method: 'get'
  })
}

// 分页查询商品列表
export function listGoods(query) {
  return request({
    url: '/api/v1/base/goods',
    method: 'get',
    params: query
  })
}

// 获取商品详情
export function getGoods(id) {
  return request({
    url: `/api/v1/base/goods/${id}`,
    method: 'get'
  })
}

// 根据条码查询商品
export function getGoodsByBarcode(barcode) {
  return request({
    url: `/api/v1/base/goods/barcode/${barcode}`,
    method: 'get'
  })
}

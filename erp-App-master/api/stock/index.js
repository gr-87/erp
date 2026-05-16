import request from '@/utils/request'

// 本地开发环境的baseUrl
const localBaseUrl = 'http://localhost:8080'

// 分页查询库存列表
export function listStock(query) {
  return request({
    url: '/api/v1/wms/stock',
    method: 'get',
    params: query,
    baseUrl: localBaseUrl
  })
}

// 获取商品库存详情（多仓库）
export function getStockByGoodsId(goodsId) {
  return request({
    url: `/api/v1/wms/stock/goods/${goodsId}`,
    method: 'get',
    baseUrl: localBaseUrl
  })
}

// 获取库存预警列表
export function getStockWarning() {
  return request({
    url: '/api/v1/wms/stock/warning',
    method: 'get',
    baseUrl: localBaseUrl
  })
}

// 查询库存流水
export function listStockFlow(query) {
  return request({
    url: '/api/v1/wms/stock/flows',
    method: 'get',
    params: query,
    baseUrl: localBaseUrl
  })
}

import { get, post, put, del } from '@/utils/request'
import type { PageResult } from '@/types'
import type { BaseGoods, GoodsDetailVO, GoodsDTO, GoodsQueryDTO } from '@/types/base'

/**
 * 分页查询商品列表
 */
export function getGoodsList(params: GoodsQueryDTO) {
  return get<PageResult<BaseGoods>>('/base/goods', params)
}

/**
 * 获取商品详情
 */
export function getGoodsById(id: number) {
  return get<GoodsDetailVO>(`/base/goods/${id}`)
}

/**
 * 根据条码查询商品
 */
export function getGoodsByBarcode(barcode: string) {
  return get<GoodsDetailVO>(`/base/goods/barcode/${barcode}`)
}

/**
 * 新增商品
 */
export function addGoods(data: GoodsDTO) {
  return post('/base/goods', data)
}

/**
 * 修改商品
 */
export function updateGoods(id: number, data: GoodsDTO) {
  return put(`/base/goods/${id}`, data)
}

/**
 * 删除商品
 */
export function deleteGoods(id: number) {
  return del(`/base/goods/${id}`)
}

/**
 * 批量修改商品状态
 */
export function batchUpdateGoodsStatus(ids: number[], status: number) {
  return put('/base/goods/status/batch', { ids, status })
}

/**
 * 获取所有商品（用于下拉选择）
 */
export function getAllGoods() {
  return get<GoodsDetailVO[]>('/base/goods/all')
}

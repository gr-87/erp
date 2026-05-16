import { get } from '@/utils/request'
import type { StockQuery, StockVO, StockWarningVO, StockFlowQuery, StockFlowVO } from '@/types/wms'
import type { PageResult } from '@/types'

/** 分页查询库存列表 */
export function getStockPage(params: StockQuery) {
  return get<PageResult<StockVO>>('/wms/stock', params)
}

/** 获取商品库存详情 */
export function getStockByGoodsId(goodsId: number) {
  return get<StockVO[]>(`/wms/stock/goods/${goodsId}`)
}

/** 获取库存预警列表 */
export function getStockWarningList() {
  return get<StockWarningVO[]>('/wms/stock/warning')
}

/** 查询库存流水 */
export function getStockFlowPage(params: StockFlowQuery) {
  return get<PageResult<StockFlowVO>>('/wms/stock/flows', params)
}

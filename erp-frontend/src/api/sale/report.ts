import { get } from '@/utils/request'

/**
 * 销售报表相关类型定义
 */

// 销售概览统计
export interface SaleOverviewVO {
  totalAmount: number          // 总销售额
  orderCount: number            // 订单数量
  avgOrderAmount: number        // 平均客单价
  grossProfitRate: number       // 毛利率
  returnRate: number            // 退货率
  compareData: {
    totalAmountRate: number     // 销售额环比
    orderCountRate: number      // 订单数环比
    avgOrderAmountRate: number  // 客单价环比
  }
}

// 销售趋势数据
export interface SaleTrendVO {
  date: string                  // 日期
  amount: number                // 销售额
  orderCount: number            // 订单数
  avgAmount: number             // 平均客单价
}

// 销售构成数据
export interface SaleCompositionVO {
  name: string                  // 分类/客户名称
  amount: number                // 销售额
  percentage: number            // 占比
}

// 商品销售排行
export interface GoodsRankingVO {
  goodsId: number
  goodsName: string
  goodsCode: string
  totalAmount: number           // 销售额
  totalQty: number              // 销售数量
  orderCount: number            // 订单数
}

// 客户销售排行
export interface CustomerRankingVO {
  customerId: number
  customerName: string
  totalAmount: number           // 销售额
  orderCount: number            // 订单数
  avgAmount: number             // 平均订单金额
}

// 销售员业绩统计
export interface SalesmanPerformanceVO {
  salesmanId: number
  salesmanName: string
  totalAmount: number           // 销售额
  orderCount: number            // 订单数
  completionRate: number        // 完成率
}

// 订单状态分布
export interface OrderStatusVO {
  status: number                // 状态码
  statusName: string            // 状态名称
  count: number                 // 数量
  percentage: number            // 占比
}

/**
 * 获取销售概览统计
 */
export function getSaleOverview(startDate?: string, endDate?: string) {
  return get<SaleOverviewVO>('/sale/report/overview', { startDate, endDate })
}

/**
 * 获取销售趋势
 * @param type day-按日, week-按周, month-按月
 */
export function getSaleTrend(startDate: string, endDate: string, type: 'day' | 'week' | 'month' = 'day') {
  return get<SaleTrendVO[]>('/sale/report/trend', { startDate, endDate, type })
}

/**
 * 获取销售构成分析
 * @param type category-按分类, customer-按客户
 */
export function getSaleComposition(startDate: string, endDate: string, type: 'category' | 'customer' = 'category') {
  return get<SaleCompositionVO[]>('/sale/report/composition', { startDate, endDate, type })
}

/**
 * 获取商品销售排行
 * @param orderBy amount-按金额, qty-按数量
 */
export function getGoodsRanking(startDate: string, endDate: string, limit: number = 10, orderBy: 'amount' | 'qty' = 'amount') {
  return get<GoodsRankingVO[]>('/sale/report/goods-ranking', { startDate, endDate, limit, orderBy })
}

/**
 * 获取客户销售排行
 */
export function getCustomerRanking(startDate: string, endDate: string, limit: number = 10) {
  return get<CustomerRankingVO[]>('/sale/report/customer-ranking', { startDate, endDate, limit })
}

/**
 * 获取销售员业绩统计
 */
export function getSalesmanPerformance(startDate: string, endDate: string) {
  return get<SalesmanPerformanceVO[]>('/sale/report/salesman-performance', { startDate, endDate })
}

/**
 * 获取订单状态分布
 */
export function getOrderStatus(startDate: string, endDate: string) {
  return get<OrderStatusVO[]>('/sale/report/order-status', { startDate, endDate })
}

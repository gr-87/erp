// =============================================
// POS 零售管理类型定义
// =============================================

/** 零售单查询参数 */
export interface PosSaleQuery {
  pageNum?: number
  pageSize?: number
  saleNo?: string
  warehouseId?: number
  status?: number
  startDate?: string
  endDate?: string
}

/** 零售单VO */
export interface PosSaleVO {
  id: number
  saleNo: string
  warehouseId: number
  warehouseName: string
  saleDate: string
  saleTime: string
  totalQty: number
  totalAmount: number
  discountAmount: number
  receivableAmount: number
  receivedAmount: number
  changeAmount: number
  memberName: string
  cashierName: string
  status: number
  statusName: string
  remark: string
  createTime: string
}

/** 零售明细项 */
export interface PosSaleItemVO {
  id: number
  goodsId: number
  goodsCode: string
  goodsName: string
  spec: string
  unitName: string
  qty: number
  price: number
  discountRate: number
  amount: number
}

/** 支付明细项 */
export interface PosSalePaymentVO {
  id: number
  paymentMethod: number
  paymentMethodName: string
  amount: number
  paymentNo: string
  paymentTime: string
}

/** 零售单详情VO */
export interface PosSaleDetailVO extends PosSaleVO {
  memberId: number
  items: PosSaleItemVO[]
  payments: PosSalePaymentVO[]
}

/** 零售单DTO */
export interface PosSaleDTO {
  warehouseId: number
  memberId?: number
  discountAmount?: number
  receivedAmount?: number
  remark?: string
  items: PosSaleItemDTO[]
  payments?: PosSalePaymentDTO[]
}

/** 零售明细DTO */
export interface PosSaleItemDTO {
  goodsId: number
  qty: number
  price: number
  discountRate?: number
}

/** 支付明细DTO */
export interface PosSalePaymentDTO {
  paymentMethod: number
  amount: number
  paymentNo?: string
}

/** 交班查询参数 */
export interface ShiftQuery {
  pageNum?: number
  pageSize?: number
  warehouseId?: number
  cashierId?: number
  status?: number
  startDate?: string
  endDate?: string
}

/** 交班VO */
export interface ShiftVO {
  id: number
  shiftNo: string
  warehouseId: number
  warehouseName: string
  cashierId: number
  cashierName: string
  startTime: string
  endTime: string
  openingAmount: number
  saleAmount: number
  returnAmount: number
  cashAmount: number
  actualAmount: number
  difference: number
  saleCount: number
  returnCount: number
  status: number
  statusName: string
  remark: string
  createTime: string
}

/** 交班DTO */
export interface ShiftDTO {
  warehouseId: number
  openingAmount?: number
  actualAmount?: number
  remark?: string
}

/** 购物车商品项 */
export interface CartItem {
  goodsId: number
  goodsCode: string
  goodsName: string
  spec: string
  unitName: string
  price: number
  qty: number
  discountRate: number
  amount: number
  costPrice: number
  stock: number
}

// 状态常量
export const POS_SALE_STATUS = {
  HELD: 0,         // 挂单
  COMPLETED: 1,    // 已完成
  RETURNED: 2      // 已退货
}

export const POS_SALE_STATUS_MAP: Record<number, string> = {
  0: '挂单',
  1: '已完成',
  2: '已退货'
}

export const SHIFT_STATUS = {
  ACTIVE: 0,       // 进行中
  ENDED: 1         // 已交班
}

export const SHIFT_STATUS_MAP: Record<number, string> = {
  0: '进行中',
  1: '已交班'
}

export const PAYMENT_METHOD = {
  CASH: 1,         // 现金
  WECHAT: 2,       // 微信
  ALIPAY: 3,       // 支付宝
  CARD: 4,         // 银行卡
  MEMBER: 5        // 会员储值
}

export const PAYMENT_METHOD_MAP: Record<number, string> = {
  1: '现金',
  2: '微信',
  3: '支付宝',
  4: '银行卡',
  5: '会员储值'
}

export const PAYMENT_METHOD_OPTIONS = [
  { value: 1, label: '现金', icon: 'Money' },
  { value: 2, label: '微信', icon: 'ChatDotRound' },
  { value: 3, label: '支付宝', icon: 'Wallet' },
  { value: 4, label: '银行卡', icon: 'CreditCard' },
  { value: 5, label: '会员储值', icon: 'User' }
]

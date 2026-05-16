// =============================================
// WMS 仓库管理类型定义
// =============================================

/** 库存查询参数 */
export interface StockQuery {
  pageNum?: number
  pageSize?: number
  goodsId?: number
  goodsCode?: string
  goodsName?: string
  warehouseId?: number
  categoryId?: number
  warning?: number
}

/** 库存VO */
export interface StockVO {
  id: number
  goodsId: number
  goodsCode: string
  goodsName: string
  spec: string
  unitName: string
  categoryName: string
  warehouseId: number
  warehouseName: string
  currentQty: number
  lockQty: number
  availableQty: number
  costPrice: number
  costAmount: number
  safeStock: number
  warning: boolean
  updateTime: string
}

/** 库存预警VO */
export interface StockWarningVO {
  goodsId: number
  goodsCode: string
  goodsName: string
  warehouseName: string
  currentQty: number
  safeStock: number
  shortageQty: number
}

/** 库存流水查询参数 */
export interface StockFlowQuery {
  pageNum?: number
  pageSize?: number
  goodsId?: number
  warehouseId?: number
  flowType?: number
  startDate?: string
  endDate?: string
}

/** 库存流水VO */
export interface StockFlowVO {
  id: number
  warehouseId: number
  warehouseName: string
  goodsId: number
  goodsCode: string
  goodsName: string
  flowType: number
  flowTypeName: string
  flowQty: number
  beforeQty: number
  afterQty: number
  billType: string
  billNo: string
  operatorName: string
  remark: string
  createTime: string
}

/** 盘点单查询参数 */
export interface InventoryQuery {
  pageNum?: number
  pageSize?: number
  inventoryNo?: string
  warehouseId?: number
  inventoryType?: number
  status?: number
  startDate?: string
  endDate?: string
}

/** 盘点单VO */
export interface InventoryVO {
  id: number
  inventoryNo: string
  warehouseId: number
  warehouseName: string
  inventoryType: number
  inventoryTypeName: string
  inventoryDate: string
  totalProfitQty: number
  totalProfitAmount: number
  totalLossQty: number
  totalLossAmount: number
  status: number
  statusName: string
  operatorName: string
  auditUserName: string
  auditTime: string
  remark: string
  createTime: string
}

/** 盘点明细项 */
export interface InventoryItemVO {
  id: number
  goodsId: number
  goodsCode: string
  goodsName: string
  spec: string
  unitName: string
  systemQty: number
  actualQty: number | null
  diffQty: number
  costPrice: number
  diffAmount: number
  remark: string
}

/** 盘点单详情VO */
export interface InventoryDetailVO extends InventoryVO {
  auditRemark: string
  items: InventoryItemVO[]
}

/** 盘点单DTO */
export interface InventoryDTO {
  id?: number
  warehouseId: number
  inventoryType: number
  inventoryDate: string
  remark?: string
  items: InventoryItemDTO[]
}

/** 盘点明细DTO */
export interface InventoryItemDTO {
  goodsId: number
  actualQty?: number
  remark?: string
}

/** 调拨单查询参数 */
export interface TransferQuery {
  pageNum?: number
  pageSize?: number
  transferNo?: string
  fromWarehouseId?: number
  toWarehouseId?: number
  status?: number
  startDate?: string
  endDate?: string
}

/** 调拨单VO */
export interface TransferVO {
  id: number
  transferNo: string
  fromWarehouseId: number
  fromWarehouseName: string
  toWarehouseId: number
  toWarehouseName: string
  transferDate: string
  totalQty: number
  totalAmount: number
  status: number
  statusName: string
  transferReason: string
  operatorName: string
  auditUserName: string
  auditTime: string
  remark: string
  createTime: string
}

/** 调拨明细项 */
export interface TransferItemVO {
  id: number
  goodsId: number
  goodsCode: string
  goodsName: string
  spec: string
  unitName: string
  transferQty: number
  actualOutQty: number
  actualInQty: number
  costPrice: number
  amount: number
  remark: string
}

/** 调拨单详情VO */
export interface TransferDetailVO extends TransferVO {
  auditRemark: string
  outUserName: string
  outTime: string
  inUserName: string
  inTime: string
  items: TransferItemVO[]
}

/** 调拨单DTO */
export interface TransferDTO {
  id?: number
  fromWarehouseId: number
  toWarehouseId: number
  transferDate: string
  transferReason?: string
  remark?: string
  items: TransferItemDTO[]
}

/** 调拨明细DTO */
export interface TransferItemDTO {
  goodsId: number
  transferQty: number
  remark?: string
}

// 状态常量
export const INVENTORY_STATUS = {
  DRAFT: 0,        // 草稿
  COUNTING: 1,     // 盘点中
  PENDING: 2,      // 待审核
  APPROVED: 3,     // 已审核
  CANCELLED: 4     // 已取消
}

export const INVENTORY_STATUS_MAP: Record<number, string> = {
  0: '草稿',
  1: '盘点中',
  2: '待审核',
  3: '已审核',
  4: '已取消'
}

export const TRANSFER_STATUS = {
  DRAFT: 0,        // 草稿
  PENDING: 1,      // 待审核
  APPROVED: 2,     // 已审核
  OUT: 3,          // 调出中
  COMPLETED: 4,    // 已完成
  CANCELLED: 5     // 已取消
}

export const TRANSFER_STATUS_MAP: Record<number, string> = {
  0: '草稿',
  1: '待审核',
  2: '已审核',
  3: '调出中',
  4: '已完成',
  5: '已取消'
}

export const FLOW_TYPE_MAP: Record<number, string> = {
  1: '采购入库',
  2: '采购退货',
  3: '销售出库',
  4: '销售退货',
  5: '调拨入库',
  6: '调拨出库',
  7: '盘盈入库',
  8: '盘亏出库'
}

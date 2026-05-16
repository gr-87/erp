/**
 * 采购管理模块类型定义
 */

/**
 * 采购申请相关类型
 */
export interface PurRequestVO {
  id: number
  requestNo: string
  requestDate: string
  expectDate: string
  applicantId: number
  applicantName: string
  deptId: number
  deptName: string
  totalAmount: number
  status: number
  statusName: string
  auditUserName: string
  auditTime: string
  createTime: string
}

export interface PurRequestDetailVO {
  id: number
  requestNo: string
  requestDate: string
  expectDate: string
  applicantId: number
  applicantName: string
  deptId: number
  deptName: string
  totalAmount: number
  status: number
  statusName: string
  auditUserId: number
  auditUserName: string
  auditTime: string
  auditRemark: string
  remark: string
  createTime: string
  items: PurRequestItemVO[]
}

export interface PurRequestItemVO {
  id: number
  goodsId: number
  goodsCode: string
  goodsName: string
  spec: string
  unitId: number
  unitName: string
  requestQty: number
  referencePrice: number
  amount: number
  remark: string
}

export interface PurRequestDTO {
  requestDate: string
  expectDate?: string
  remark?: string
  items: PurRequestItemDTO[]
}

export interface PurRequestItemDTO {
  goodsId: number
  requestQty: number
  referencePrice?: number
  remark?: string
  amount?: number
}

export interface PurRequestQueryDTO {
  pageNum?: number
  pageSize?: number
  requestNo?: string
  status?: number
  applicantId?: number
  startDate?: string
  endDate?: string
}

/**
 * 采购订单相关类型
 */
export interface PurOrderVO {
  id: number
  orderNo: string
  supplierId: number
  supplierName: string
  orderDate: string
  expectDate: string
  warehouseName: string
  totalQty: number
  totalAmount: number
  payableAmount: number
  status: number
  statusName: string
  operatorName: string
  auditUserName: string
  auditTime: string
  createTime: string
}

export interface PurOrderDetailVO {
  id: number
  orderNo: string
  requestId: number
  requestNo: string
  supplierId: number
  supplierName: string
  orderDate: string
  expectDate: string
  warehouseId: number
  warehouseName: string
  totalQty: number
  totalAmount: number
  discountAmount: number
  payableAmount: number
  paidAmount: number
  status: number
  statusName: string
  operatorId: number
  operatorName: string
  auditUserId: number
  auditUserName: string
  auditTime: string
  auditRemark: string
  remark: string
  createTime: string
  items: PurOrderItemVO[]
}

export interface PurOrderItemVO {
  id: number
  goodsId: number
  goodsCode: string
  goodsName: string
  spec: string
  unitId: number
  unitName: string
  orderQty: number
  receivedQty: number
  remainQty: number
  price: number
  amount: number
  taxRate: number
  taxAmount: number
  remark: string
}

export interface PurOrderDTO {
  supplierId: number
  orderDate: string
  expectDate?: string
  warehouseId?: number
  discountAmount?: number
  remark?: string
  items: PurOrderItemDTO[]
}

export interface PurOrderItemDTO {
  goodsId: number
  orderQty: number
  price: number
  taxRate?: number
  remark?: string
  amount?: number
}

export interface PurOrderQueryDTO {
  pageNum?: number
  pageSize?: number
  orderNo?: string
  supplierId?: number
  status?: number
  startDate?: string
  endDate?: string
}

/**
 * 采购入库相关类型
 */
export interface PurReceiptVO {
  id: number
  receiptNo: string
  orderNo: string
  supplierName: string
  warehouseName: string
  receiptDate: string
  totalQty: number
  totalAmount: number
  status: number
  statusName: string
  operatorName: string
  createTime: string
}

export interface PurReceiptDetailVO {
  id: number
  receiptNo: string
  orderId: number
  orderNo: string
  supplierId: number
  supplierName: string
  warehouseId: number
  warehouseName: string
  receiptDate: string
  totalQty: number
  totalAmount: number
  status: number
  statusName: string
  operatorId: number
  operatorName: string
  remark: string
  createTime: string
  items: PurReceiptItemVO[]
}

export interface PurReceiptItemVO {
  id: number
  orderItemId: number
  goodsId: number
  goodsCode: string
  goodsName: string
  spec: string
  unitName: string
  orderQty: number
  receiptQty: number
  price: number
  amount: number
  remark: string
}

export interface PurReceiptDTO {
  orderId: number
  warehouseId: number
  receiptDate: string
  remark?: string
  items: PurReceiptItemDTO[]
}

export interface PurReceiptItemDTO {
  orderItemId?: number
  goodsId: number
  receiptQty: number
  price?: number
  remark?: string
  amount?: number
}

export interface PurReceiptQueryDTO {
  pageNum?: number
  pageSize?: number
  receiptNo?: string
  orderNo?: string
  supplierId?: number
  warehouseId?: number
  status?: number
  startDate?: string
  endDate?: string
}

/**
 * 采购退货相关类型
 */
export interface PurReturnVO {
  id: number
  returnNo: string
  supplierName: string
  warehouseName: string
  returnDate: string
  totalQty: number
  totalAmount: number
  returnReason: string
  status: number
  statusName: string
  operatorName: string
  createTime: string
}

export interface PurReturnDetailVO {
  id: number
  returnNo: string
  receiptId: number
  supplierId: number
  supplierName: string
  warehouseId: number
  warehouseName: string
  returnDate: string
  totalQty: number
  totalAmount: number
  returnReason: string
  status: number
  statusName: string
  operatorId: number
  operatorName: string
  remark: string
  createTime: string
  items: PurReturnItemVO[]
}

export interface PurReturnItemVO {
  id: number
  goodsId: number
  goodsCode: string
  goodsName: string
  spec: string
  unitName: string
  returnQty: number
  price: number
  amount: number
  returnReason: string
}

export interface PurReturnDTO {
  receiptId?: number
  supplierId: number
  warehouseId: number
  returnDate: string
  returnReason?: string
  remark?: string
  items: PurReturnItemDTO[]
}

export interface PurReturnItemDTO {
  goodsId: number
  returnQty: number
  price?: number
  returnReason?: string
  amount?: number
}

export interface PurReturnQueryDTO {
  pageNum?: number
  pageSize?: number
  returnNo?: string
  supplierId?: number
  warehouseId?: number
  status?: number
  startDate?: string
  endDate?: string
}

/**
 * 销售管理模块类型定义
 */

/**
 * 销售报价相关类型
 */
export interface SaleQuotationVO {
  id: number
  quotationNo: string
  customerId: number
  customerName: string
  quotationDate: string
  validDate: string
  totalAmount: number
  status: number
  statusName: string
  salesmanId: number
  salesmanName: string
  remark: string
  createTime: string
}

export interface SaleQuotationDetailVO extends SaleQuotationVO {
  items: SaleQuotationItemVO[]
}

export interface SaleQuotationItemVO {
  id: number
  quotationId: number
  goodsId: number
  goodsCode: string
  goodsName: string
  spec: string
  unitName: string
  qty: number
  price: number
  amount: number
  remark: string
}

export interface SaleQuotationDTO {
  customerId: number
  quotationDate: string
  validDate?: string
  remark?: string
  items: SaleQuotationItemDTO[]
}

export interface SaleQuotationItemDTO {
  goodsId: number
  qty: number
  price: number
  remark?: string
}

export interface SaleQuotationQueryDTO {
  pageNum?: number
  pageSize?: number
  quotationNo?: string
  customerId?: number
  status?: number
  startDate?: string
  endDate?: string
}

/**
 * 销售订单相关类型
 */
export interface SaleOrderVO {
  id: number
  orderNo: string
  quotationId: number
  customerId: number
  customerName: string
  orderDate: string
  expectDate: string
  totalQty: number
  totalAmount: number
  discountRate: number
  discountAmount: number
  receivableAmount: number
  receivedAmount: number
  settlementType: number
  status: number
  statusName: string
  paymentStatus: number
  paymentStatusName: string
  salesmanId: number
  salesmanName: string
  operatorName: string
  auditUserName: string
  auditTime: string
  createTime: string
}

export interface SaleOrderDetailVO extends SaleOrderVO {
  deliveryAddress: string
  contact: string
  contactPhone: string
  auditRemark: string
  remark: string
  items: SaleOrderItemVO[]
}

export interface SaleOrderItemVO {
  id: number
  orderId: number
  goodsId: number
  goodsCode: string
  goodsName: string
  spec: string
  unitName: string
  orderQty: number
  deliveredQty: number
  remainQty: number
  price: number
  discountRate: number
  amount: number
  costPrice: number
  taxRate: number
  remark: string
}

export interface SaleOrderDTO {
  customerId: number
  orderDate: string
  expectDate?: string
  deliveryAddress?: string
  contact?: string
  contactPhone?: string
  discountRate?: number
  settlementType?: number
  remark?: string
  items: SaleOrderItemDTO[]
}

export interface SaleOrderItemDTO {
  goodsId: number
  orderQty: number
  price: number
  discountRate?: number
  taxRate?: number
  remark?: string
}

export interface SaleOrderQueryDTO {
  pageNum?: number
  pageSize?: number
  orderNo?: string
  customerId?: number
  salesmanId?: number
  status?: number
  paymentStatus?: number
  startDate?: string
  endDate?: string
}

/**
 * 销售发货相关类型
 */
export interface SaleDeliveryVO {
  id: number
  deliveryNo: string
  orderId: number
  orderNo: string
  customerId: number
  customerName: string
  warehouseId: number
  warehouseName: string
  deliveryDate: string
  logisticsCompany: string
  logisticsNo: string
  totalQty: number
  totalAmount: number
  status: number
  statusName: string
  operatorName: string
  createTime: string
}

export interface SaleDeliveryDetailVO extends SaleDeliveryVO {
  deliveryAddress: string
  contact: string
  contactPhone: string
  remark: string
  items: SaleDeliveryItemVO[]
}

export interface SaleDeliveryItemVO {
  id: number
  deliveryId: number
  orderItemId: number
  goodsId: number
  goodsCode: string
  goodsName: string
  spec: string
  unitName: string
  orderQty: number
  deliveryQty: number
  price: number
  amount: number
  remark: string
}

export interface SaleDeliveryDTO {
  orderId: number
  warehouseId: number
  deliveryDate: string
  logisticsCompany?: string
  logisticsNo?: string
  remark?: string
  items: SaleDeliveryItemDTO[]
}

export interface SaleDeliveryItemDTO {
  orderItemId?: number
  goodsId: number
  deliveryQty: number
  price?: number
  remark?: string
}

export interface SaleDeliveryQueryDTO {
  pageNum?: number
  pageSize?: number
  deliveryNo?: string
  orderNo?: string
  customerId?: number
  warehouseId?: number
  status?: number
  startDate?: string
  endDate?: string
}

/**
 * 销售退货相关类型
 */
export interface SaleReturnVO {
  id: number
  returnNo: string
  deliveryId: number
  customerId: number
  customerName: string
  warehouseId: number
  warehouseName: string
  returnDate: string
  totalQty: number
  totalAmount: number
  returnReason: string
  qualityStatus: number
  qualityStatusName: string
  status: number
  statusName: string
  operatorName: string
  createTime: string
}

export interface SaleReturnDetailVO extends SaleReturnVO {
  remark: string
  items: SaleReturnItemVO[]
}

export interface SaleReturnItemVO {
  id: number
  returnId: number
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

export interface SaleReturnDTO {
  deliveryId?: number
  customerId: number
  warehouseId: number
  returnDate: string
  returnReason?: string
  qualityStatus?: number
  remark?: string
  items: SaleReturnItemDTO[]
}

export interface SaleReturnItemDTO {
  goodsId: number
  returnQty: number
  price?: number
  returnReason?: string
}

export interface SaleReturnQueryDTO {
  pageNum?: number
  pageSize?: number
  returnNo?: string
  customerId?: number
  warehouseId?: number
  status?: number
  startDate?: string
  endDate?: string
}

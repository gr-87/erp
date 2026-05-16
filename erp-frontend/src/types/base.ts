/**
 * 基础资料模块类型定义
 */

/**
 * 商品分类相关类型
 */
export interface CategoryTreeVO {
  id: number
  parentId: number
  categoryName: string
  categoryCode: string
  level: number
  sort: number
  status: number
  createTime: string
  children?: CategoryTreeVO[]
}

export interface CategoryDTO {
  parentId?: number
  categoryName: string
  categoryCode?: string
  sort?: number
  status?: number
}

/**
 * 商品相关类型
 */
export interface BaseGoods {
  id: number
  categoryId: number
  goodsCode: string
  goodsName: string
  shortName: string
  spec: string
  unitId: number
  costPrice: number
  salePrice: number
  minPrice: number
  imageUrl: string
  images: string
  safeStock: number
  maxStock: number
  status: number
  remark: string
  createTime: string
  updateTime: string
}

export interface GoodsDetailVO {
  id: number
  categoryId: number
  categoryName: string
  goodsCode: string
  goodsName: string
  shortName: string
  spec: string
  unitId: number
  unitName: string
  costPrice: number
  salePrice: number
  minPrice: number
  imageUrl: string
  images: string[]
  safeStock: number
  maxStock: number
  status: number
  remark: string
  createTime: string
  updateTime: string
  barcodes: BarcodeVO[]
}

export interface BarcodeVO {
  id: number
  barcode: string
  isDefault: number
}

export interface GoodsDTO {
  categoryId: number
  goodsCode?: string
  goodsName: string
  shortName?: string
  spec?: string
  unitId: number
  costPrice?: number
  salePrice?: number
  minPrice?: number
  imageUrl?: string
  images?: string[]
  safeStock?: number
  maxStock?: number
  status?: number
  remark?: string
  barcodes?: string[]
}

export interface GoodsQueryDTO {
  pageNum?: number
  pageSize?: number
  categoryId?: number
  goodsCode?: string
  goodsName?: string
  status?: number
}

/**
 * 计量单位相关类型
 */
export interface UnitVO {
  id: number
  unitName: string
  unitSymbol: string
  groupId: number
  rate: number
  status: number
  createTime: string
}

export interface UnitDTO {
  unitName: string
  unitSymbol?: string
  groupId?: number
  rate?: number
  status?: number
}

/**
 * 供应商相关类型
 */
export interface BaseSupplier {
  id: number
  supplierCode: string
  supplierName: string
  shortName: string
  contact: string
  phone: string
  email: string
  address: string
  bankName: string
  bankAccount: string
  taxNo: string
  licenseUrl: string
  creditLimit: number
  paymentDays: number
  cooperationDate: string
  level: number
  status: number
  remark: string
  createTime: string
  updateTime: string
}

export interface SupplierDTO {
  supplierCode?: string
  supplierName: string
  shortName?: string
  contact?: string
  phone?: string
  email?: string
  address?: string
  bankName?: string
  bankAccount?: string
  taxNo?: string
  licenseUrl?: string
  creditLimit?: number
  paymentDays?: number
  cooperationDate?: string
  level?: number
  status?: number
  remark?: string
}

export interface SupplierQueryDTO {
  pageNum?: number
  pageSize?: number
  supplierCode?: string
  supplierName?: string
  level?: number
  status?: number
}

/**
 * 客户相关类型
 */
export interface BaseCustomer {
  id: number
  customerCode: string
  customerName: string
  shortName: string
  customerType: number
  contact: string
  phone: string
  email: string
  address: string
  creditLimit: number
  paymentDays: number
  taxNo: string
  invoiceTitle: string
  salesmanId: number
  level: number
  status: number
  remark: string
  createTime: string
  updateTime: string
}

export interface CustomerDTO {
  customerCode?: string
  customerName: string
  shortName?: string
  customerType?: number
  contact?: string
  phone?: string
  email?: string
  address?: string
  creditLimit?: number
  paymentDays?: number
  taxNo?: string
  invoiceTitle?: string
  salesmanId?: number
  level?: number
  status?: number
  remark?: string
}

export interface CustomerQueryDTO {
  pageNum?: number
  pageSize?: number
  customerCode?: string
  customerName?: string
  customerType?: number
  level?: number
  status?: number
  salesmanId?: number
}

/**
 * 仓库相关类型
 */
export interface BaseWarehouse {
  id: number
  warehouseCode: string
  warehouseName: string
  warehouseType: number
  address: string
  manager: string
  phone: string
  sort: number
  status: number
  remark: string
  createTime: string
}

export interface WarehouseDTO {
  warehouseCode?: string
  warehouseName: string
  warehouseType?: number
  address?: string
  manager?: string
  phone?: string
  sort?: number
  status?: number
  remark?: string
}

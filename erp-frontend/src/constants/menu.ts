import type { MenuItem } from '@/types'

export const SIDEBAR_MENU: MenuItem[] = [
  {
    id: 1, name: '工作台', path: '/dashboard', icon: 'Odometer'
  },
  {
    id: 2, name: '系统管理', path: '/system', icon: 'Setting',
    children: [
      { id: 21, name: '用户管理', path: '/system/user', icon: 'User' },
      { id: 22, name: '角色管理', path: '/system/role', icon: 'UserFilled' },
      { id: 23, name: '菜单管理', path: '/system/permission', icon: 'Menu' },
      { id: 24, name: '部门管理', path: '/system/dept', icon: 'OfficeBuilding' },
      { id: 25, name: '日志管理', path: '/system/log', icon: 'Document' }
    ]
  },
  {
    id: 3, name: '基础资料', path: '/base', icon: 'Coin',
    children: [
      { id: 31, name: '商品管理', path: '/base/goods', icon: 'Box' },
      { id: 32, name: '供应商管理', path: '/base/supplier', icon: 'Van' },
      { id: 33, name: '客户管理', path: '/base/customer', icon: 'Avatar' },
      { id: 34, name: '仓库管理', path: '/base/warehouse', icon: 'House' },
      { id: 35, name: '计量单位', path: '/base/unit', icon: 'ScaleToOriginal' }
    ]
  },
  {
    id: 4, name: '采购管理', path: '/purchase', icon: 'ShoppingCart',
    children: [
      { id: 41, name: '采购申请', path: '/purchase/request', icon: 'DocumentAdd' },
      { id: 42, name: '采购订单', path: '/purchase/order', icon: 'Tickets' },
      { id: 43, name: '采购入库', path: '/purchase/receipt', icon: 'Download' },
      { id: 44, name: '采购退货', path: '/purchase/return', icon: 'RefreshLeft' },
      { id: 45, name: '采购报表', path: '/purchase/report', icon: 'DataAnalysis' }
    ]
  },
  {
    id: 5, name: '销售管理', path: '/sale', icon: 'Sell',
    children: [
      { id: 51, name: '销售报价', path: '/sale/quotation', icon: 'PriceTag' },
      { id: 52, name: '销售订单', path: '/sale/order', icon: 'List' },
      { id: 53, name: '销售发货', path: '/sale/delivery', icon: 'Van' },
      { id: 54, name: '销售退货', path: '/sale/return', icon: 'RefreshRight' },
      { id: 55, name: '销售报表', path: '/sale/report', icon: 'TrendCharts' }
    ]
  },
  {
    id: 6, name: '零售管理', path: '/pos', icon: 'Goods',
    children: [
      { id: 61, name: '收银台', path: '/pos/cashier', icon: 'Money' },
      { id: 62, name: '零售退货', path: '/pos/return', icon: 'RefreshLeft' },
      { id: 63, name: '交班管理', path: '/pos/shift', icon: 'Clock' },
      { id: 64, name: '零售报表', path: '/pos/report', icon: 'Histogram' }
    ]
  },
  {
    id: 7, name: '库存管理', path: '/wms', icon: 'Files',
    children: [
      { id: 71, name: '库存查询', path: '/wms/stock', icon: 'Search' },
      { id: 72, name: '库存盘点', path: '/wms/inventory', icon: 'Finished' },
      { id: 73, name: '库存调拨', path: '/wms/transfer', icon: 'Sort' },
      { id: 74, name: '库存流水', path: '/wms/flow', icon: 'Tickets' }
    ]
  },
  {
    id: 8, name: '财务管理', path: '/finance', icon: 'Wallet',
    children: [
      { id: 81, name: '应付账款', path: '/finance/payable', icon: 'CreditCard' },
      { id: 82, name: '应收账款', path: '/finance/receivable', icon: 'Coin' },
      { id: 83, name: '费用管理', path: '/finance/expense', icon: 'Ticket' },
      { id: 84, name: '财务报表', path: '/finance/report', icon: 'PieChart' }
    ]
  }
]

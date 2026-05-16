
import React from 'react';
import { MenuItem } from './types';

export const APP_NAME = "Smart ERP";
export const SIDEBAR_MENU: MenuItem[] = [
  {
    id: 1, name: '工作台', path: '/dashboard', icon: 'fa-gauge'
  },
  {
    id: 2, name: '系统管理', path: '/system', icon: 'fa-cogs',
    children: [
      { id: 21, name: '用户管理', path: '/system/user', icon: 'fa-user-group' },
      { id: 22, name: '角色管理', path: '/system/role', icon: 'fa-user-shield' },
      { id: 23, name: '菜单管理', path: '/system/menu', icon: 'fa-list-check' },
      { id: 24, name: '部门管理', path: '/system/dept', icon: 'fa-sitemap' },
      { id: 25, name: '系统日志', path: '/system/log', icon: 'fa-clock-rotate-left' }
    ]
  },
  {
    id: 3, name: '基础资料', path: '/base', icon: 'fa-database',
    children: [
      { id: 31, name: '商品管理', path: '/base/goods', icon: 'fa-box' },
      { id: 32, name: '供应商管理', path: '/base/supplier', icon: 'fa-truck' },
      { id: 33, name: '客户管理', path: '/base/customer', icon: 'fa-users' },
      { id: 34, name: '仓库管理', path: '/base/warehouse', icon: 'fa-warehouse' },
      { id: 35, name: '计量单位', path: '/base/unit', icon: 'fa-ruler-combined' }
    ]
  },
  {
    id: 4, name: '采购管理', path: '/purchase', icon: 'fa-cart-shopping',
    children: [
      { id: 41, name: '采购申请', path: '/purchase/request', icon: 'fa-file-invoice' },
      { id: 42, name: '采购订单', path: '/purchase/order', icon: 'fa-file-signature' },
      { id: 43, name: '采购入库', path: '/purchase/receipt', icon: 'fa-file-import' },
      { id: 44, name: '采购退货', path: '/purchase/return', icon: 'fa-arrow-rotate-left' },
      { id: 45, name: '采购报表', path: '/purchase/report', icon: 'fa-chart-column' }
    ]
  },
  {
    id: 5, name: '销售管理', path: '/sale', icon: 'fa-handshake',
    children: [
      { id: 51, name: '销售报价', path: '/sale/quotation', icon: 'fa-file-invoice-dollar' },
      { id: 52, name: '销售订单', path: '/sale/order', icon: 'fa-file-circle-check' },
      { id: 53, name: '销售发货', path: '/sale/delivery', icon: 'fa-truck-fast' },
      { id: 54, name: '销售退货', path: '/sale/return', icon: 'fa-arrow-rotate-left' },
      { id: 55, name: '销售报表', path: '/sale/report', icon: 'fa-chart-line' }
    ]
  },
  {
    id: 6, name: '零售管理', path: '/pos', icon: 'fa-cash-register',
    children: [
      { id: 61, name: '收银台', path: '/pos/cashier', icon: 'fa-calculator' },
      { id: 62, name: '零售退货', path: '/pos/return', icon: 'fa-rotate-left' },
      { id: 63, name: '交班管理', path: '/pos/shift', icon: 'fa-user-clock' },
      { id: 64, name: '零售报表', path: '/pos/report', icon: 'fa-chart-simple' }
    ]
  },
  {
    id: 7, name: '库存管理', path: '/wms', icon: 'fa-boxes-stacked',
    children: [
      { id: 71, name: '库存查询', path: '/wms/stock', icon: 'fa-magnifying-glass' },
      { id: 72, name: '库存盘点', path: '/wms/inventory', icon: 'fa-clipboard-check' },
      { id: 73, name: '库存调拨', path: '/wms/transfer', icon: 'fa-right-left' },
      { id: 74, name: '库存流水', path: '/wms/flow', icon: 'fa-list-ul' }
    ]
  },
  {
    id: 8, name: '财务管理', path: '/finance', icon: 'fa-coins',
    children: [
      { id: 81, name: '应付账款', path: '/finance/payable', icon: 'fa-money-bill-transfer' },
      { id: 82, name: '应收账款', path: '/finance/receivable', icon: 'fa-money-bill-trend-up' },
      { id: 83, name: '费用管理', path: '/finance/expense', icon: 'fa-receipt' },
      { id: 84, name: '财务报表', path: '/finance/report', icon: 'fa-chart-pie' }
    ]
  }
];

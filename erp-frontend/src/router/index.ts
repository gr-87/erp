import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import NProgress from 'nprogress'

// 白名单路由（不需要登录）
const whiteList = ['/login']

/**
 * 检查 JWT Token 是否过期
 */
function isTokenExpired(token: string): boolean {
  try {
    // JWT 格式: header.payload.signature
    const parts = token.split('.')
    if (parts.length !== 3) return true
    
    // 解码 payload (Base64)
    const payload = JSON.parse(atob(parts[1]))
    
    // 检查过期时间 (exp 是秒级时间戳)
    if (!payload.exp) return true
    
    const now = Math.floor(Date.now() / 1000)
    return payload.exp < now
  } catch {
    return true
  }
}

/**
 * 清除登录信息
 */
function clearAuth() {
  localStorage.removeItem('token')
  localStorage.removeItem('refreshToken')
  localStorage.removeItem('userInfo')
}

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', hidden: true }
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '工作台', icon: 'HomeFilled' }
      }
    ]
  },
  // 系统管理
  {
    path: '/system',
    component: () => import('@/layout/index.vue'),
    redirect: '/system/user',
    meta: { title: '系统管理', icon: 'Setting' },
    children: [
      {
        path: 'user',
        name: 'SystemUser',
        component: () => import('@/views/system/user/index.vue'),
        meta: { title: '用户管理', icon: 'User' }
      },
      {
        path: 'role',
        name: 'SystemRole',
        component: () => import('@/views/system/role/index.vue'),
        meta: { title: '角色管理', icon: 'UserFilled' }
      },
      {
        path: 'permission',
        name: 'SystemPermission',
        component: () => import('@/views/system/permission/index.vue'),
        meta: { title: '菜单管理', icon: 'Menu' }
      },
      {
        path: 'dept',
        name: 'SystemDept',
        component: () => import('@/views/system/dept/index.vue'),
        meta: { title: '部门管理', icon: 'OfficeBuilding' }
      },
      {
        path: 'log',
        name: 'SystemLog',
        component: () => import('@/views/system/log/index.vue'),
        meta: { title: '日志管理', icon: 'Document' }
      }
    ]
  },
  // 采购管理
  {
    path: '/purchase',
    component: () => import('@/layout/index.vue'),
    redirect: '/purchase/request',
    meta: { title: '采购管理', icon: 'ShoppingCart' },
    children: [
      {
        path: 'request',
        name: 'PurchaseRequest',
        component: () => import('@/views/purchase/request/index.vue'),
        meta: { title: '采购申请', icon: 'Document' }
      },
      {
        path: 'order',
        name: 'PurchaseOrder',
        component: () => import('@/views/purchase/order/index.vue'),
        meta: { title: '采购订单', icon: 'List' }
      },
      {
        path: 'receipt',
        name: 'PurchaseReceipt',
        component: () => import('@/views/purchase/receipt/index.vue'),
        meta: { title: '采购入库', icon: 'Download' }
      },
      {
        path: 'return',
        name: 'PurchaseReturn',
        component: () => import('@/views/purchase/return/index.vue'),
        meta: { title: '采购退货', icon: 'RefreshLeft' }
      }
    ]
  },
  // 销售管理
  {
    path: '/sale',
    component: () => import('@/layout/index.vue'),
    redirect: '/sale/quotation',
    meta: { title: '销售管理', icon: 'Sell' },
    children: [
      {
        path: 'quotation',
        name: 'SaleQuotation',
        component: () => import('@/views/sale/quotation/index.vue'),
        meta: { title: '销售报价', icon: 'Document' }
      },
      {
        path: 'order',
        name: 'SaleOrder',
        component: () => import('@/views/sale/order/index.vue'),
        meta: { title: '销售订单', icon: 'List' }
      },
      {
        path: 'delivery',
        name: 'SaleDelivery',
        component: () => import('@/views/sale/delivery/index.vue'),
        meta: { title: '销售发货', icon: 'Upload' }
      },
      {
        path: 'return',
        name: 'SaleReturn',
        component: () => import('@/views/sale/return/index.vue'),
        meta: { title: '销售退货', icon: 'RefreshRight' }
      },
      {
        path: 'report',
        name: 'SaleReport',
        component: () => import('@/views/sale/report/index.vue'),
        meta: { title: '销售报表', icon: 'TrendCharts' }
      }
    ]
  },
  // 基础资料
  {
    path: '/base',
    component: () => import('@/layout/index.vue'),
    redirect: '/base/category',
    meta: { title: '基础资料', icon: 'Folder' },
    children: [
      {
        path: 'category',
        name: 'BaseCategory',
        component: () => import('@/views/base/category/index.vue'),
        meta: { title: '商品分类', icon: 'List' }
      },
      {
        path: 'goods',
        name: 'BaseGoods',
        component: () => import('@/views/base/goods/index.vue'),
        meta: { title: '商品管理', icon: 'ShoppingCart' }
      },
      {
        path: 'unit',
        name: 'BaseUnit',
        component: () => import('@/views/base/unit/index.vue'),
        meta: { title: '计量单位', icon: 'Coin' }
      },
      {
        path: 'supplier',
        name: 'BaseSupplier',
        component: () => import('@/views/base/supplier/index.vue'),
        meta: { title: '供应商管理', icon: 'OfficeBuilding' }
      },
      {
        path: 'customer',
        name: 'BaseCustomer',
        component: () => import('@/views/base/customer/index.vue'),
        meta: { title: '客户管理', icon: 'User' }
      },
      {
        path: 'warehouse',
        name: 'BaseWarehouse',
        component: () => import('@/views/base/warehouse/index.vue'),
        meta: { title: '仓库管理', icon: 'House' }
      }
    ]
  },
  // 仓库管理
  {
    path: '/wms',
    component: () => import('@/layout/index.vue'),
    redirect: '/wms/stock',
    meta: { title: '仓库管理', icon: 'Box' },
    children: [
      {
        path: 'stock',
        name: 'WmsStock',
        component: () => import('@/views/wms/stock/index.vue'),
        meta: { title: '库存查询', icon: 'Search' }
      },
      {
        path: 'flow',
        name: 'WmsFlow',
        component: () => import('@/views/wms/flow/index.vue'),
        meta: { title: '库存流水', icon: 'Tickets' }
      },
      {
        path: 'inventory',
        name: 'WmsInventory',
        component: () => import('@/views/wms/inventory/index.vue'),
        meta: { title: '库存盘点', icon: 'Finished' }
      },
      {
        path: 'transfer',
        name: 'WmsTransfer',
        component: () => import('@/views/wms/transfer/index.vue'),
        meta: { title: '库存调拨', icon: 'Sort' }
      }
    ]
  },
  // 零售管理
  {
    path: '/pos',
    component: () => import('@/layout/index.vue'),
    redirect: '/pos/cashier',
    meta: { title: '零售管理', icon: 'Goods' },
    children: [
      {
        path: 'cashier',
        name: 'PosCashier',
        component: () => import('@/views/pos/cashier/index.vue'),
        meta: { title: '收银台', icon: 'Money' }
      },
      {
        path: 'sales',
        name: 'PosSales',
        component: () => import('@/views/pos/sales/index.vue'),
        meta: { title: '零售记录', icon: 'List' }
      },
      {
        path: 'shift',
        name: 'PosShift',
        component: () => import('@/views/pos/shift/index.vue'),
        meta: { title: '交班管理', icon: 'Clock' }
      },
      {
        path: 'report',
        name: 'PosReport',
        component: () => import('@/views/pos/report/index.vue'),
        meta: { title: '零售报表', icon: 'TrendCharts' }
      }
    ]
  },
  // 财务管理
  {
    path: '/finance',
    component: () => import('@/layout/index.vue'),
    redirect: '/finance/payable',
    meta: { title: '财务管理', icon: 'Wallet' },
    children: [
      {
        path: 'payable',
        name: 'FinancePayable',
        component: () => import('@/views/finance/payable/index.vue'),
        meta: { title: '应付账款', icon: 'Minus' }
      },
      {
        path: 'receivable',
        name: 'FinanceReceivable',
        component: () => import('@/views/finance/receivable/index.vue'),
        meta: { title: '应收账款', icon: 'Plus' }
      },
      {
        path: 'expense',
        name: 'FinanceExpense',
        component: () => import('@/views/finance/expense/index.vue'),
        meta: { title: '费用管理', icon: 'Tickets' }
      },
      {
        path: 'report',
        name: 'FinanceReport',
        component: () => import('@/views/finance/report/index.vue'),
        meta: { title: '财务报表', icon: 'DataAnalysis' }
      }
    ]
  },
  // 404 页面
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    redirect: '/dashboard'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

// 路由守卫
router.beforeEach(async (to, _from, next) => {
  // 开始进度条
  NProgress.start()
  
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - ERP系统` : 'ERP系统'
  
  const token = localStorage.getItem('token')
  
  // 白名单路由直接放行
  if (whiteList.includes(to.path)) {
    // 已登录用户访问登录页，重定向到首页
    if (token && !isTokenExpired(token) && to.path === '/login') {
      next('/dashboard')
      NProgress.done()
      return
    }
    next()
    return
  }
  
  // 未登录或 token 过期，跳转到登录页
  if (!token || isTokenExpired(token)) {
    clearAuth()
    next(`/login?redirect=${to.path}`)
    NProgress.done()
    return
  }
  
  // 已登录，放行
  next()
})

router.afterEach(() => {
  // 结束进度条
  NProgress.done()
})

export default router

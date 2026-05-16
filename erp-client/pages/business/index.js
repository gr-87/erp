// pages/business/index.js
Page({
  data: {
    modules: [
      {
        id: 1,
        name: '商品管理',
        icon: 'goods',
        color: '#1989fa',
        children: [
          { name: '商品列表', url: '/pages/goods/list/index' },
          { name: '扫码查询', url: '/pages/goods/scan/index' }
        ]
      },
      {
        id: 2,
        name: '客户管理',
        icon: 'friends',
        color: '#07c160',
        children: [
          { name: '客户列表', url: '/pages/customer/list/index' },
          { name: '新增客户', url: '/pages/customer/add/index' }
        ]
      },
      {
        id: 3,
        name: '销售管理',
        icon: 'cart',
        color: '#ff976a',
        children: [
          { name: '销售订单', url: '/pages/sale/order-list/index' },
          { name: '创建订单', url: '/pages/sale/order-create/index' },
          { name: '销售报价', url: '/pages/sale/quotation/index' }
        ]
      },
      {
        id: 4,
        name: '采购管理',
        icon: 'shopping-cart',
        color: '#ee0a24',
        children: [
          { name: '采购申请', url: '/pages/purchase/request-list/index' },
          { name: '采购订单', url: '/pages/purchase/order-list/index' },
          { name: '入库确认', url: '/pages/purchase/receipt/index' }
        ]
      },
      {
        id: 5,
        name: '库存管理',
        icon: 'records',
        color: '#7232dd',
        children: [
          { name: '库存查询', url: '/pages/stock/query/index' },
          { name: '库存预警', url: '/pages/stock/warning/index' },
          { name: '扫码盘点', url: '/pages/stock/inventory/index' },
          { name: '库存流水', url: '/pages/stock/flow/index' }
        ]
      },
      {
        id: 6,
        name: '财务管理',
        icon: 'balance-o',
        color: '#ff6034',
        children: [
          { name: '应收账款', url: '/pages/finance/receivable/index' },
          { name: '应付账款', url: '/pages/finance/payable/index' },
          { name: '收款登记', url: '/pages/finance/receipt/index' },
          { name: '费用报销', url: '/pages/finance/expense/index' }
        ]
      }
    ]
  },

  // 跳转到功能页面
  onNavigate(e) {
    const url = e.currentTarget.dataset.url
    if (url) {
      wx.navigateTo({ url })
    } else {
      wx.showToast({
        title: '功能开发中',
        icon: 'none'
      })
    }
  }
})

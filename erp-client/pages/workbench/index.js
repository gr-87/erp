// pages/workbench/index.js
const request = require('../../utils/request')
const storage = require('../../utils/storage')
const app = getApp()

Page({
  data: {
    userInfo: null,
    todoData: {
      pendingApproval: 0,
      pendingOrder: 0,
      stockWarning: 0,
      overdueReceivable: 0
    },
    overviewData: {
      todaySales: 0,
      todayOrders: 0,
      monthSales: 0,
      stockWarningCount: 0
    },
    quickFunctions: [
      { id: 1, name: '扫一扫', icon: 'scan', url: '/pages/scan/index' },
      { id: 2, name: '新建订单', icon: 'add-o', url: '/pages/sale/order-create/index' },
      { id: 3, name: '库存查询', icon: 'search', url: '/pages/stock/query/index' },
      { id: 4, name: '客户管理', icon: 'friends-o', url: '/pages/customer/list/index' }
    ],
    loading: false
  },

  onLoad() {
    this.checkLogin()
  },

  onShow() {
    if (app.globalData.isLogin) {
      this.loadData()
    }
  },

  // 检查登录状态
  checkLogin() {
    if (!app.globalData.isLogin) {
      wx.reLaunch({ url: '/pages/login/index' })
      return
    }
    
    const userInfo = storage.getUserInfo()
    this.setData({ userInfo })
    this.loadData()
  },

  // 加载数据
  loadData() {
    this.loadTodoData()
    this.loadOverviewData()
  },

  // 加载待办事项
  loadTodoData() {
    request.get('/wx/workbench/todo').then(data => {
      this.setData({ todoData: data })
    }).catch(err => {
      console.error('加载待办事项失败', err)
    })
  },

  // 加载数据概览
  loadOverviewData() {
    request.get('/wx/workbench/overview').then(data => {
      this.setData({ overviewData: data })
    }).catch(err => {
      console.error('加载数据概览失败', err)
    })
  },

  // 下拉刷新
  onPullDownRefresh() {
    this.loadData()
    setTimeout(() => {
      wx.stopPullDownRefresh()
    }, 1000)
  },

  // 跳转到快捷功能
  onQuickFunction(e) {
    const url = e.currentTarget.dataset.url
    if (url) {
      wx.navigateTo({ url })
    } else {
      wx.showToast({
        title: '功能开发中',
        icon: 'none'
      })
    }
  },

  // 跳转到待办详情
  onTodoItem(e) {
    const type = e.currentTarget.dataset.type
    let url = ''
    
    switch(type) {
      case 'approval':
        url = '/pages/approval/index'
        break
      case 'order':
        url = '/pages/sale/order-list/index'
        break
      case 'stock':
        url = '/pages/stock/warning/index'
        break
      case 'receivable':
        url = '/pages/finance/receivable/index'
        break
    }
    
    if (url) {
      wx.navigateTo({ url })
    }
  }
})

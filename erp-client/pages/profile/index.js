// pages/profile/index.js
const storage = require('../../utils/storage')
const app = getApp()

Page({
  data: {
    userInfo: null,
    menuList: [
      {
        id: 1,
        title: '个人信息',
        items: [
          { name: '修改密码', icon: 'lock', url: '/pages/profile/change-password/index' },
          { name: '我的业绩', icon: 'chart', url: '/pages/profile/performance/index' }
        ]
      },
      {
        id: 2,
        title: '系统设置',
        items: [
          { name: '清除缓存', icon: 'delete', action: 'clearCache' },
          { name: '关于我们', icon: 'info', url: '/pages/profile/about/index' }
        ]
      }
    ]
  },

  onLoad() {
    this.loadUserInfo()
  },

  onShow() {
    this.loadUserInfo()
  },

  // 加载用户信息
  loadUserInfo() {
    const userInfo = storage.getUserInfo()
    this.setData({ userInfo })
  },

  // 菜单项点击
  onMenuItem(e) {
    const item = e.currentTarget.dataset.item
    
    if (item.action) {
      // 执行操作
      this[item.action]()
    } else if (item.url) {
      // 跳转页面
      wx.navigateTo({ url: item.url })
    } else {
      wx.showToast({
        title: '功能开发中',
        icon: 'none'
      })
    }
  },

  // 清除缓存
  clearCache() {
    wx.showModal({
      title: '提示',
      content: '确定要清除缓存吗？',
      success: (res) => {
        if (res.confirm) {
          // 保留 token 和 userInfo
          const token = storage.getToken()
          const userInfo = storage.getUserInfo()
          
          storage.clearAll()
          
          storage.setToken(token)
          storage.setUserInfo(userInfo)
          
          wx.showToast({
            title: '清除成功',
            icon: 'success'
          })
        }
      }
    })
  },

  // 退出登录
  onLogout() {
    wx.showModal({
      title: '提示',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          storage.removeToken()
          storage.removeUserInfo()
          app.globalData.isLogin = false
          app.globalData.token = null
          app.globalData.userInfo = null
          
          wx.reLaunch({ url: '/pages/login/index' })
        }
      }
    })
  }
})

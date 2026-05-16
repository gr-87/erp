// app.js
App({
  onLaunch() {
    // 检查登录状态
    this.checkLoginStatus()
  },

  // 检查登录状态
  checkLoginStatus() {
    const token = wx.getStorageSync('token')
    const userInfo = wx.getStorageSync('userInfo')
    
    if (token && userInfo) {
      this.globalData.token = token
      this.globalData.userInfo = userInfo
      this.globalData.isLogin = true
    } else {
      this.globalData.isLogin = false
    }
  },

  // 全局数据
  globalData: {
    token: null,
    userInfo: null,
    isLogin: false,
    baseUrl: 'http://localhost:8080/api/v1' // 后端API地址，根据实际情况修改
  }
})

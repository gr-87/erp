// pages/login/index.js
const request = require('../../utils/request')
const storage = require('../../utils/storage')
const app = getApp()

Page({
  data: {
    canIUseGetUserProfile: wx.canIUse('getUserProfile'),
    loading: false,
    agreed: false
  },

  onLoad() {
    // 检查是否已登录
    if (app.globalData.isLogin) {
      wx.switchTab({ url: '/pages/workbench/index' })
    }
  },

  // 切换协议勾选状态
  onToggleAgreement() {
    this.setData({
      agreed: !this.data.agreed
    })
  },

  // 微信授权登录
  onWxLogin() {
    if (this.data.loading) return
    
    if (!this.data.agreed) {
      wx.showToast({
        title: '请先同意用户协议',
        icon: 'none'
      })
      return
    }
    
    if (this.data.canIUseGetUserProfile) {
      wx.getUserProfile({
        desc: '用于完善用户资料',
        success: (res) => {
          this.wxLogin(res.userInfo)
        },
        fail: () => {
          wx.showToast({
            title: '授权失败',
            icon: 'none'
          })
        }
      })
    } else {
      // 兼容旧版本
      this.wxLogin({})
    }
  },

  // 调用后端登录接口
  wxLogin(userInfo) {
    this.setData({ loading: true })
    wx.showLoading({ title: '登录中...' })
    
    wx.login({
      success: (res) => {
        if (res.code) {
          // 调用后端登录接口
          request.post('/wx/auth/login', {
            code: res.code,
            nickname: userInfo.nickName || '',
            avatarUrl: userInfo.avatarUrl || ''
          }).then(data => {
            wx.hideLoading()
            this.setData({ loading: false })
            
            // 保存 Token 和用户信息
            storage.setToken(data.token)
            storage.setUserInfo(data.userInfo)
            app.globalData.token = data.token
            app.globalData.userInfo = data.userInfo
            app.globalData.isLogin = true
            
            wx.showToast({
              title: '登录成功',
              icon: 'success'
            })
            
            // 跳转到工作台
            setTimeout(() => {
              wx.switchTab({ url: '/pages/workbench/index' })
            }, 1000)
          }).catch(err => {
            wx.hideLoading()
            this.setData({ loading: false })
            wx.showToast({
              title: err.message || '登录失败',
              icon: 'none'
            })
          })
        } else {
          wx.hideLoading()
          this.setData({ loading: false })
          wx.showToast({
            title: '获取登录凭证失败',
            icon: 'none'
          })
        }
      },
      fail: () => {
        wx.hideLoading()
        this.setData({ loading: false })
        wx.showToast({
          title: '登录失败',
          icon: 'none'
        })
      }
    })
  },

  // 手机号验证登录
  onPhoneLogin() {
    wx.navigateTo({
      url: '/pages/phone-login/index'
    })
  }
})

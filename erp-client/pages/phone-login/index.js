// pages/phone-login/index.js
const request = require('../../utils/request')
const storage = require('../../utils/storage')
const app = getApp()

Page({
  data: {
    phone: '',
    code: '',
    loading: false,
    canSendCode: true,
    codeText: '获取验证码',
    countdown: 60,
    agreed: false
  },

  // 返回上一页
  onBack() {
    wx.navigateBack()
  },

  // 切换协议勾选状态
  onToggleAgreement() {
    this.setData({
      agreed: !this.data.agreed
    })
  },

  // 手机号输入
  onPhoneInput(e) {
    this.setData({
      phone: e.detail.value,
      canSendCode: e.detail.value.length === 11
    })
  },

  // 验证码输入
  onCodeInput(e) {
    this.setData({
      code: e.detail.value
    })
  },

  // 发送验证码
  onSendCode() {
    if (!this.data.canSendCode) return
    
    const { phone } = this.data
    
    // 验证手机号格式
    if (!/^1[3-9]\d{9}$/.test(phone)) {
      wx.showToast({
        title: '请输入正确的手机号',
        icon: 'none'
      })
      return
    }

    wx.showLoading({ title: '发送中...' })

    
    // 调用后端发送验证码接口
    request.post('/wx/auth/send-code', {
      phone: phone
    }).then(() => {
      wx.hideLoading()
      wx.showToast({
        title: '验证码已发送',
        icon: 'success'
      })
      
      // 开始倒计时
      this.startCountdown()
    }).catch(err => {
      wx.hideLoading()
      wx.showToast({
        title: err.message || '发送失败',
        icon: 'none'
      })
    })
  },

  // 倒计时
  startCountdown() {
    this.setData({
      canSendCode: false,
      countdown: 60
    })
    
    const timer = setInterval(() => {
      const countdown = this.data.countdown - 1
      
      if (countdown <= 0) {
        clearInterval(timer)
        this.setData({
          canSendCode: true,
          codeText: '获取验证码',
          countdown: 60
        })
      } else {
        this.setData({
          countdown: countdown,
          codeText: `${countdown}秒后重试`
        })
      }
    }, 1000)
  },

  // 登录
  onLogin() {
    if (this.data.loading) return
    
    const { phone, code, agreed } = this.data
    
    if (!agreed) {
      wx.showToast({
        title: '请先同意用户协议',
        icon: 'none'
      })
      return
    }
    
    if (!phone || !code) {
      wx.showToast({
        title: '请填写完整信息',
        icon: 'none'
      })
      return
    }

    this.setData({ loading: true })
    wx.showLoading({ title: '登录中...' })
    
    // 调用后端登录接口
    request.post('/wx/auth/phone-login', {
      phone: phone,
      code: code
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
  }
})

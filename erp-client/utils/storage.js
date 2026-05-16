// 本地存储工具类

// 保存 Token
function setToken(token) {
  wx.setStorageSync('token', token)
}

// 获取 Token
function getToken() {
  return wx.getStorageSync('token')
}

// 移除 Token
function removeToken() {
  wx.removeStorageSync('token')
}

// 保存用户信息
function setUserInfo(userInfo) {
  wx.setStorageSync('userInfo', userInfo)
}

// 获取用户信息
function getUserInfo() {
  return wx.getStorageSync('userInfo')
}

// 移除用户信息
function removeUserInfo() {
  wx.removeStorageSync('userInfo')
}

// 清除所有缓存
function clearAll() {
  wx.clearStorageSync()
}

// 保存数据
function setData(key, value) {
  wx.setStorageSync(key, value)
}

// 获取数据
function getData(key) {
  return wx.getStorageSync(key)
}

// 移除数据
function removeData(key) {
  wx.removeStorageSync(key)
}

module.exports = {
  setToken,
  getToken,
  removeToken,
  setUserInfo,
  getUserInfo,
  removeUserInfo,
  clearAll,
  setData,
  getData,
  removeData
}

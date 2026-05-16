// 常用工具函数

/**
 * 日期格式化
 * @param {Date|String|Number} date 日期对象或时间戳
 * @param {String} format 格式化模板，默认 'YYYY-MM-DD HH:mm:ss'
 */
function formatDate(date, format = 'YYYY-MM-DD HH:mm:ss') {
  if (!date) return ''
  
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hour = String(d.getHours()).padStart(2, '0')
  const minute = String(d.getMinutes()).padStart(2, '0')
  const second = String(d.getSeconds()).padStart(2, '0')
  
  return format
    .replace('YYYY', year)
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hour)
    .replace('mm', minute)
    .replace('ss', second)
}

/**
 * 金额格式化
 * @param {Number} amount 金额
 * @param {Number} decimals 小数位数，默认2位
 */
function formatAmount(amount, decimals = 2) {
  if (amount === null || amount === undefined) return '0.00'
  return Number(amount).toFixed(decimals).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

/**
 * 手机号脱敏
 * @param {String} phone 手机号
 */
function maskPhone(phone) {
  if (!phone) return ''
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

/**
 * 防抖函数
 * @param {Function} func 要执行的函数
 * @param {Number} wait 延迟时间（毫秒）
 */
function debounce(func, wait = 300) {
  let timeout
  return function() {
    const context = this
    const args = arguments
    clearTimeout(timeout)
    timeout = setTimeout(() => {
      func.apply(context, args)
    }, wait)
  }
}

/**
 * 节流函数
 * @param {Function} func 要执行的函数
 * @param {Number} wait 间隔时间（毫秒）
 */
function throttle(func, wait = 300) {
  let previous = 0
  return function() {
    const now = Date.now()
    const context = this
    const args = arguments
    if (now - previous > wait) {
      func.apply(context, args)
      previous = now
    }
  }
}

/**
 * 深拷贝
 * @param {Object} obj 要拷贝的对象
 */
function deepClone(obj) {
  if (obj === null || typeof obj !== 'object') return obj
  if (obj instanceof Date) return new Date(obj)
  if (obj instanceof Array) return obj.map(item => deepClone(item))
  
  const cloneObj = {}
  for (let key in obj) {
    if (obj.hasOwnProperty(key)) {
      cloneObj[key] = deepClone(obj[key])
    }
  }
  return cloneObj
}

/**
 * 获取今天日期字符串
 */
function getToday() {
  return formatDate(new Date(), 'YYYY-MM-DD')
}

/**
 * 获取当前时间字符串
 */
function getNow() {
  return formatDate(new Date(), 'YYYY-MM-DD HH:mm:ss')
}

module.exports = {
  formatDate,
  formatAmount,
  maskPhone,
  debounce,
  throttle,
  deepClone,
  getToday,
  getNow
}

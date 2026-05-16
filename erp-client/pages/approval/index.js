// pages/approval/index.js
const request = require('../../utils/request')
const common = require('../../utils/common')

Page({
  data: {
    activeTab: 0,
    tabs: ['待审批', '已审批', '我发起的'],
    list: [],
    pageNum: 1,
    pageSize: 10,
    total: 0,
    loading: false,
    finished: false
  },

  onLoad() {
    this.loadData()
  },

  onShow() {
    // 刷新数据
    this.setData({
      pageNum: 1,
      list: [],
      finished: false
    })
    this.loadData()
  },

  // 切换标签
  onTabChange(e) {
    const index = e.currentTarget.dataset.index
    this.setData({
      activeTab: index,
      pageNum: 1,
      list: [],
      finished: false
    })
    this.loadData()
  },

  // 加载数据
  loadData() {
    if (this.data.loading || this.data.finished) return
    
    this.setData({ loading: true })
    
    const status = this.data.activeTab === 0 ? 'pending' : 
                   this.data.activeTab === 1 ? 'approved' : 'initiated'
    
    request.get('/wx/approval/list', {
      status: status,
      pageNum: this.data.pageNum,
      pageSize: this.data.pageSize
    }).then(data => {
      const list = this.data.pageNum === 1 ? data.list : this.data.list.concat(data.list)
      const finished = list.length >= data.total
      
      this.setData({
        list: list,
        total: data.total,
        loading: false,
        finished: finished
      })
    }).catch(err => {
      this.setData({ loading: false })
      console.error('加载审批列表失败', err)
    })
  },

  // 下拉刷新
  onPullDownRefresh() {
    this.setData({
      pageNum: 1,
      list: [],
      finished: false
    })
    this.loadData()
    setTimeout(() => {
      wx.stopPullDownRefresh()
    }, 1000)
  },

  // 上拉加载
  onReachBottom() {
    if (!this.data.finished && !this.data.loading) {
      this.setData({
        pageNum: this.data.pageNum + 1
      })
      this.loadData()
    }
  },

  // 跳转到审批详情
  onApprovalDetail(e) {
    const item = e.currentTarget.dataset.item
    wx.navigateTo({
      url: `/pages/approval/detail/index?bizType=${item.bizType}&bizId=${item.bizId}`
    })
  },

  // 格式化日期
  formatDate(date) {
    return common.formatDate(date, 'YYYY-MM-DD HH:mm')
  },

  // 格式化金额
  formatAmount(amount) {
    return common.formatAmount(amount)
  }
})

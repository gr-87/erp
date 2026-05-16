<template>
  <view class="order-container">
    <!-- 搜索栏 -->
    <view class="search-bar">
      <view class="search-input">
        <text class="iconfont icon-search"></text>
        <input v-model="queryParams.orderNo" placeholder="搜索订单号" @confirm="handleQuery" />
      </view>
    </view>

    <!-- 状态标签 -->
    <view class="status-tabs">
      <view 
        v-for="(item, index) in statusList" 
        :key="index"
        :class="['tab-item', { active: queryParams.status === item.value }]"
        @click="handleStatusChange(item.value)"
      >
        <text>{{ item.label }}</text>
      </view>
    </view>

    <!-- 列表 -->
    <scroll-view 
      class="list-scroll" 
      scroll-y 
      @scrolltolower="handleLoadMore"
      :refresher-enabled="true"
      :refresher-triggered="refreshing"
      @refresherrefresh="handleRefresh"
    >
      <view class="list-content">
        <view 
          v-for="item in list" 
          :key="item.id"
          class="list-item"
          @click="handleDetail(item)"
        >
          <view class="item-header">
            <view class="header-left">
              <text class="order-no">{{ item.orderNo }}</text>
              <view :class="['status-badge', getStatusClass(item.status)]">
                {{ item.statusName }}
              </view>
            </view>
            <text class="item-date">{{ item.orderDate }}</text>
          </view>
          
          <view class="item-info">
            <view class="info-row">
              <text class="label">供应商：</text>
              <text class="value">{{ item.supplierName || '-' }}</text>
            </view>
            <view class="info-row">
              <text class="label">预计到货：</text>
              <text class="value">{{ item.expectDate || '-' }}</text>
            </view>
          </view>

          <view class="item-footer">
            <text class="amount">¥{{ item.totalAmount || 0 }}</text>
            <view class="action-btns">
              <button 
                v-if="item.status === 0" 
                class="btn-edit" 
                size="mini"
                @click.stop="handleEdit(item)"
              >
                编辑
              </button>
              <button 
                v-if="item.status === 0" 
                class="btn-submit" 
                size="mini"
                @click.stop="handleSubmit(item)"
              >
                提交
              </button>
              <button 
                v-if="item.status === 1" 
                class="btn-audit" 
                size="mini"
                @click.stop="handleAudit(item)"
              >
                审核
              </button>
              <button 
                v-if="item.status === 2 || item.status === 3" 
                class="btn-receipt" 
                size="mini"
                @click.stop="handleReceipt(item)"
              >
                入库
              </button>
            </view>
          </view>
        </view>

        <!-- 空状态 -->
        <view v-if="!loading && list.length === 0" class="empty-state">
          <text class="empty-icon">📄</text>
          <text class="empty-text">暂无采购订单</text>
        </view>

        <!-- 加载更多 -->
        <view v-if="loading" class="loading-more">
          <text>加载中...</text>
        </view>
        <view v-else-if="finished" class="no-more">
          <text>没有更多了</text>
        </view>
      </view>
    </scroll-view>

    <!-- 新增按钮 -->
    <view class="fab-btn" @click="handleAdd">
      <text class="iconfont icon-add"></text>
    </view>
  </view>
</template>

<script>
import { listOrder, submitOrder } from '@/api/purchase/order'

export default {
  data() {
    return {
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        orderNo: '',
        status: null
      },
      list: [],
      loading: false,
      refreshing: false,
      finished: false,
      total: 0,
      statusList: [
        { label: '全部', value: null },
        { label: '草稿', value: 0 },
        { label: '待审核', value: 1 },
        { label: '已审核', value: 2 },
        { label: '部分入库', value: 3 },
        { label: '已完成', value: 4 },
        { label: '已关闭', value: 5 }
      ]
    }
  },
  onLoad() {
    this.getList()
  },
  onShow() {
    // 从其他页面返回时刷新列表
    if (this.list.length > 0) {
      this.handleRefresh()
    }
  },
  methods: {
    // 获取列表
    async getList() {
      if (this.loading) return
      this.loading = true
      
      try {
        const res = await listOrder(this.queryParams)
        if (this.queryParams.pageNum === 1) {
          this.list = res.data.list || []
        } else {
          this.list = [...this.list, ...(res.data.list || [])]
        }
        this.total = res.data.total || 0
        this.finished = this.list.length >= this.total
      } catch (error) {
        this.$modal.showToast('加载失败')
      } finally {
        this.loading = false
        this.refreshing = false
      }
    },
    
    // 搜索
    handleQuery() {
      this.queryParams.pageNum = 1
      this.list = []
      this.finished = false
      this.getList()
    },
    
    // 刷新
    handleRefresh() {
      this.refreshing = true
      this.queryParams.pageNum = 1
      this.list = []
      this.finished = false
      this.getList()
    },
    
    // 加载更多
    handleLoadMore() {
      if (!this.finished && !this.loading) {
        this.queryParams.pageNum++
        this.getList()
      }
    },
    
    // 状态切换
    handleStatusChange(status) {
      this.queryParams.status = status
      this.handleQuery()
    },
    
    // 新增
    handleAdd() {
      uni.navigateTo({
        url: '/pages/purchase/order/form'
      })
    },
    
    // 编辑
    handleEdit(item) {
      uni.navigateTo({
        url: `/pages/purchase/order/form?id=${item.id}`
      })
    },
    
    // 详情
    handleDetail(item) {
      uni.navigateTo({
        url: `/pages/purchase/order/detail?id=${item.id}`
      })
    },
    
    // 提交
    async handleSubmit(item) {
      const confirm = await this.$modal.confirm('确认提交该采购订单吗？')
      if (!confirm) return
      
      try {
        await submitOrder(item.id)
        this.$modal.showToast('提交成功')
        this.handleRefresh()
      } catch (error) {
        this.$modal.showToast('提交失败')
      }
    },
    
    // 审核
    handleAudit(item) {
      uni.navigateTo({
        url: `/pages/purchase/order/audit?id=${item.id}`
      })
    },
    
    // 入库
    handleReceipt(item) {
      uni.navigateTo({
        url: `/pages/purchase/receipt/form?orderId=${item.id}`
      })
    },
    
    // 获取状态样式
    getStatusClass(status) {
      const classMap = {
        0: 'status-draft',
        1: 'status-pending',
        2: 'status-approved',
        3: 'status-partial',
        4: 'status-completed',
        5: 'status-closed'
      }
      return classMap[status] || ''
    }
  }
}
</script>

<style lang="scss" scoped>
@import './index.scss';
</style>

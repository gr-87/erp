<template>
  <view class="return-container">
    <!-- 搜索栏 -->
    <view class="search-bar">
      <view class="search-input">
        <text class="iconfont icon-search"></text>
        <input v-model="queryParams.returnNo" placeholder="搜索退货单号" @confirm="handleQuery" />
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
              <text class="return-no">{{ item.returnNo }}</text>
              <view :class="['status-badge', item.status === 0 ? 'status-draft' : 'status-confirmed']">
                {{ item.statusName }}
              </view>
            </view>
            <text class="item-date">{{ item.returnDate }}</text>
          </view>
          
          <view class="item-info">
            <view class="info-row">
              <text class="label">供应商：</text>
              <text class="value">{{ item.supplierName || '-' }}</text>
            </view>
            <view class="info-row">
              <text class="label">退货仓库：</text>
              <text class="value">{{ item.warehouseName || '-' }}</text>
            </view>
            <view class="info-row">
              <text class="label">退货原因：</text>
              <text class="value reason">{{ item.returnReason || '-' }}</text>
            </view>
          </view>

          <view class="item-footer">
            <view class="footer-left">
              <text class="qty-label">数量：</text>
              <text class="qty-value">{{ item.totalQty || 0 }}</text>
              <text class="amount">¥{{ item.totalAmount || 0 }}</text>
            </view>
            <view class="action-btns">
              <button 
                v-if="item.status === 0" 
                class="btn-confirm" 
                size="mini"
                @click.stop="handleConfirm(item)"
              >
                确认退货
              </button>
              <button 
                v-if="item.status === 0" 
                class="btn-delete" 
                size="mini"
                @click.stop="handleDelete(item)"
              >
                删除
              </button>
            </view>
          </view>
        </view>

        <!-- 空状态 -->
        <view v-if="!loading && list.length === 0" class="empty-state">
          <text class="empty-icon">↩️</text>
          <text class="empty-text">暂无采购退货</text>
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
import { listReturn, confirmReturn, deleteReturn } from '@/api/purchase/return'

export default {
  data() {
    return {
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        returnNo: '',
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
        { label: '已确认', value: 1 }
      ]
    }
  },
  onLoad() {
    this.getList()
  },
  onShow() {
    if (this.list.length > 0) {
      this.handleRefresh()
    }
  },
  methods: {
    async getList() {
      if (this.loading) return
      this.loading = true
      
      try {
        const res = await listReturn(this.queryParams)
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
    
    handleQuery() {
      this.queryParams.pageNum = 1
      this.list = []
      this.finished = false
      this.getList()
    },
    
    handleRefresh() {
      this.refreshing = true
      this.queryParams.pageNum = 1
      this.list = []
      this.finished = false
      this.getList()
    },
    
    handleLoadMore() {
      if (!this.finished && !this.loading) {
        this.queryParams.pageNum++
        this.getList()
      }
    },
    
    handleStatusChange(status) {
      this.queryParams.status = status
      this.handleQuery()
    },
    
    handleAdd() {
      uni.navigateTo({
        url: '/pages/purchase/return/form'
      })
    },
    
    handleDetail(item) {
      uni.navigateTo({
        url: `/pages/purchase/return/detail?id=${item.id}`
      })
    },
    
    async handleConfirm(item) {
      const confirm = await this.$modal.confirm('确认退货后将减少库存，是否继续？')
      if (!confirm) return
      
      try {
        await confirmReturn(item.id)
        this.$modal.showToast('确认成功')
        this.handleRefresh()
      } catch (error) {
        this.$modal.showToast('确认失败')
      }
    },
    
    async handleDelete(item) {
      const confirm = await this.$modal.confirm('确认删除该退货单吗？')
      if (!confirm) return
      
      try {
        await deleteReturn(item.id)
        this.$modal.showToast('删除成功')
        this.handleRefresh()
      } catch (error) {
        this.$modal.showToast('删除失败')
      }
    }
  }
}
</script>

<style lang="scss" scoped>
@import '../order/index.scss';

.return-no {
  font-size: 32rpx;
  font-weight: bold;
  color: #333333;
  margin-right: 16rpx;
}

.reason {
  color: #FF4D4F !important;
}

.footer-left {
  display: flex;
  align-items: center;
  gap: 16rpx;
  
  .qty-label {
    font-size: 24rpx;
    color: #999999;
  }
  
  .qty-value {
    font-size: 28rpx;
    font-weight: bold;
    color: #333333;
  }
  
  .amount {
    font-size: 32rpx;
    font-weight: bold;
    color: #FF4D4F;
  }
}

.btn-confirm {
  background-color: #52C41A;
  color: #FFFFFF;
}

.btn-delete {
  background-color: #FFFFFF;
  color: #FF4D4F;
  border: 1rpx solid #FF4D4F;
}
</style>

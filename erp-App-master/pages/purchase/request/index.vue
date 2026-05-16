<template>
  <view class="request-container">
    <!-- 搜索栏 -->
    <view class="search-bar">
      <view class="search-input">
        <text class="iconfont icon-search"></text>
        <input v-model="queryParams.requestNo" placeholder="搜索申请单号" @confirm="handleQuery" />
      </view>
      <view class="filter-btn" @click="showFilter = true">
        <text class="iconfont icon-filter"></text>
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
              <text class="request-no">{{ item.requestNo }}</text>
              <view :class="['status-badge', getStatusClass(item.status)]">
                {{ item.statusName }}
              </view>
            </view>
            <text class="item-date">{{ item.requestDate }}</text>
          </view>
          
          <view class="item-info">
            <view class="info-row">
              <text class="label">申请人：</text>
              <text class="value">{{ item.applicantName || '-' }}</text>
            </view>
            <view class="info-row">
              <text class="label">期望日期：</text>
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
                v-if="item.status === 2" 
                class="btn-convert" 
                size="mini"
                @click.stop="handleConvert(item)"
              >
                转订单
              </button>
            </view>
          </view>
        </view>

        <!-- 空状态 -->
        <view v-if="!loading && list.length === 0" class="empty-state">
          <text class="empty-icon">📋</text>
          <text class="empty-text">暂无采购申请</text>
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

    <!-- 筛选弹窗 -->
    <uni-popup ref="filterPopup" type="bottom">
      <view class="filter-popup">
        <view class="popup-header">
          <text class="header-title">筛选条件</text>
          <text class="header-close" @click="showFilter = false">关闭</text>
        </view>
        <view class="popup-content">
          <view class="form-item">
            <text class="item-label">开始日期</text>
            <picker mode="date" :value="queryParams.startDate" @change="onStartDateChange">
              <view class="picker-input">
                <text>{{ queryParams.startDate || '请选择' }}</text>
              </view>
            </picker>
          </view>
          <view class="form-item">
            <text class="item-label">结束日期</text>
            <picker mode="date" :value="queryParams.endDate" @change="onEndDateChange">
              <view class="picker-input">
                <text>{{ queryParams.endDate || '请选择' }}</text>
              </view>
            </picker>
          </view>
        </view>
        <view class="popup-footer">
          <button class="btn-reset" @click="handleReset">重置</button>
          <button class="btn-confirm" type="primary" @click="handleFilter">确定</button>
        </view>
      </view>
    </uni-popup>
  </view>
</template>

<script>
import { listRequest, submitRequest, deleteRequest } from '@/api/purchase/request'

export default {
  data() {
    return {
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        requestNo: '',
        status: null,
        startDate: '',
        endDate: ''
      },
      list: [],
      loading: false,
      refreshing: false,
      finished: false,
      total: 0,
      showFilter: false,
      statusList: [
        { label: '全部', value: null },
        { label: '草稿', value: 0 },
        { label: '待审核', value: 1 },
        { label: '已审核', value: 2 },
        { label: '已驳回', value: 3 },
        { label: '已转单', value: 4 }
      ]
    }
  },
  onLoad() {
    this.getList()
  },
  methods: {
    // 获取列表
    async getList() {
      if (this.loading) return
      this.loading = true
      
      try {
        const res = await listRequest(this.queryParams)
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
    
    // 筛选
    handleFilter() {
      this.showFilter = false
      this.handleQuery()
    },
    
    // 重置
    handleReset() {
      this.queryParams.startDate = ''
      this.queryParams.endDate = ''
    },
    
    // 日期选择
    onStartDateChange(e) {
      this.queryParams.startDate = e.detail.value
    },
    onEndDateChange(e) {
      this.queryParams.endDate = e.detail.value
    },
    
    // 新增
    handleAdd() {
      uni.navigateTo({
        url: '/pages/purchase/request/form'
      })
    },
    
    // 编辑
    handleEdit(item) {
      uni.navigateTo({
        url: `/pages/purchase/request/form?id=${item.id}`
      })
    },
    
    // 详情
    handleDetail(item) {
      uni.navigateTo({
        url: `/pages/purchase/request/detail?id=${item.id}`
      })
    },
    
    // 提交
    async handleSubmit(item) {
      const confirm = await this.$modal.confirm('确认提交该采购申请吗？')
      if (!confirm) return
      
      try {
        await submitRequest(item.id)
        this.$modal.showToast('提交成功')
        this.handleRefresh()
      } catch (error) {
        this.$modal.showToast('提交失败')
      }
    },
    
    // 审核
    handleAudit(item) {
      uni.navigateTo({
        url: `/pages/purchase/request/audit?id=${item.id}`
      })
    },
    
    // 转订单
    handleConvert(item) {
      uni.navigateTo({
        url: `/pages/purchase/request/convert?id=${item.id}`
      })
    },
    
    // 获取状态样式
    getStatusClass(status) {
      const classMap = {
        0: 'status-draft',
        1: 'status-pending',
        2: 'status-approved',
        3: 'status-rejected',
        4: 'status-converted'
      }
      return classMap[status] || ''
    }
  }
}
</script>

<style lang="scss" scoped>
.request-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #F5F5F5;
}

// 搜索栏
.search-bar {
  display: flex;
  padding: 20rpx 30rpx;
  background-color: #FFFFFF;
  
  .search-input {
    flex: 1;
    display: flex;
    align-items: center;
    background-color: #F5F5F5;
    border-radius: 40rpx;
    padding: 16rpx 30rpx;
    
    .iconfont {
      font-size: 32rpx;
      color: #999999;
      margin-right: 16rpx;
    }
    
    input {
      flex: 1;
      font-size: 28rpx;
    }
  }
  
  .filter-btn {
    width: 80rpx;
    height: 64rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-left: 20rpx;
    
    .iconfont {
      font-size: 36rpx;
      color: #333333;
    }
  }
}

// 状态标签
.status-tabs {
  display: flex;
  background-color: #FFFFFF;
  padding: 0 30rpx 20rpx;
  
  .tab-item {
    flex: 1;
    text-align: center;
    padding: 16rpx 0;
    font-size: 28rpx;
    color: #666666;
    position: relative;
    
    &.active {
      color: #1890FF;
      font-weight: bold;
      
      &::after {
        content: '';
        position: absolute;
        bottom: 0;
        left: 50%;
        transform: translateX(-50%);
        width: 40rpx;
        height: 4rpx;
        background-color: #1890FF;
        border-radius: 2rpx;
      }
    }
  }
}

// 列表
.list-scroll {
  flex: 1;
  
  .list-content {
    padding: 20rpx 30rpx;
  }
  
  .list-item {
    background-color: #FFFFFF;
    border-radius: 16rpx;
    padding: 30rpx;
    margin-bottom: 20rpx;
    
    .item-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20rpx;
      
      .header-left {
        display: flex;
        align-items: center;
        
        .request-no {
          font-size: 32rpx;
          font-weight: bold;
          color: #333333;
          margin-right: 16rpx;
        }
        
        .status-badge {
          padding: 4rpx 16rpx;
          border-radius: 8rpx;
          font-size: 24rpx;
          
          &.status-draft {
            background-color: #F0F0F0;
            color: #999999;
          }
          
          &.status-pending {
            background-color: #FFF7E6;
            color: #FA8C16;
          }
          
          &.status-approved {
            background-color: #F6FFED;
            color: #52C41A;
          }
          
          &.status-rejected {
            background-color: #FFF1F0;
            color: #FF4D4F;
          }
          
          &.status-converted {
            background-color: #E6F7FF;
            color: #1890FF;
          }
        }
      }
      
      .item-date {
        font-size: 24rpx;
        color: #999999;
      }
    }
    
    .item-info {
      margin-bottom: 20rpx;
      
      .info-row {
        display: flex;
        font-size: 28rpx;
        line-height: 48rpx;
        
        .label {
          color: #999999;
          width: 160rpx;
        }
        
        .value {
          flex: 1;
          color: #333333;
        }
      }
    }
    
    .item-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding-top: 20rpx;
      border-top: 1rpx solid #F0F0F0;
      
      .amount {
        font-size: 32rpx;
        font-weight: bold;
        color: #FF4D4F;
      }
      
      .action-btns {
        display: flex;
        gap: 16rpx;
        
        button {
          padding: 8rpx 24rpx;
          font-size: 24rpx;
          line-height: 1.5;
          border-radius: 8rpx;
          
          &.btn-edit {
            background-color: #FFFFFF;
            color: #1890FF;
            border: 1rpx solid #1890FF;
          }
          
          &.btn-submit {
            background-color: #1890FF;
            color: #FFFFFF;
          }
          
          &.btn-audit {
            background-color: #FA8C16;
            color: #FFFFFF;
          }
          
          &.btn-convert {
            background-color: #52C41A;
            color: #FFFFFF;
          }
        }
      }
    }
  }
}

// 空状态
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 0;
  
  .empty-icon {
    font-size: 120rpx;
    margin-bottom: 30rpx;
  }
  
  .empty-text {
    font-size: 28rpx;
    color: #999999;
  }
}

// 加载状态
.loading-more,
.no-more {
  text-align: center;
  padding: 30rpx 0;
  font-size: 24rpx;
  color: #999999;
}

// 悬浮按钮
.fab-btn {
  position: fixed;
  right: 60rpx;
  bottom: 120rpx;
  width: 100rpx;
  height: 100rpx;
  background-color: #1890FF;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8rpx 24rpx rgba(24, 144, 255, 0.4);
  
  .iconfont {
    font-size: 48rpx;
    color: #FFFFFF;
  }
}

// 筛选弹窗
.filter-popup {
  background-color: #FFFFFF;
  border-radius: 32rpx 32rpx 0 0;
  
  .popup-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 30rpx;
    border-bottom: 1rpx solid #F0F0F0;
    
    .header-title {
      font-size: 32rpx;
      font-weight: bold;
      color: #333333;
    }
    
    .header-close {
      font-size: 28rpx;
      color: #1890FF;
    }
  }
  
  .popup-content {
    padding: 30rpx;
    
    .form-item {
      margin-bottom: 30rpx;
      
      .item-label {
        display: block;
        font-size: 28rpx;
        color: #333333;
        margin-bottom: 16rpx;
      }
      
      .picker-input {
        padding: 20rpx 30rpx;
        background-color: #F5F5F5;
        border-radius: 8rpx;
        font-size: 28rpx;
        color: #333333;
      }
    }
  }
  
  .popup-footer {
    display: flex;
    gap: 20rpx;
    padding: 30rpx;
    
    button {
      flex: 1;
      height: 80rpx;
      line-height: 80rpx;
      font-size: 28rpx;
      border-radius: 8rpx;
      
      &.btn-reset {
        background-color: #F5F5F5;
        color: #333333;
      }
    }
  }
}
</style>

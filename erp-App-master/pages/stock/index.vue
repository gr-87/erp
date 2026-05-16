<template>
  <view class="stock-container">
    <!-- 搜索栏 -->
    <view class="search-bar">
      <view class="search-input">
        <text class="iconfont icon-search"></text>
        <input 
          v-model="queryParams.goodsName" 
          placeholder="搜索商品名称/编码" 
          @confirm="handleSearch"
          @input="handleSearchInput"
        />
      </view>
    </view>

    <!-- 筛选栏 -->
    <view class="filter-bar">
      <view class="filter-item" @click="showWarehousePicker = true">
        <text class="filter-label">{{ selectedWarehouse || '全部仓库' }}</text>
        <text class="iconfont icon-arrow-down"></text>
      </view>
      <view class="filter-item" @click="showWarningFilter = !showWarningFilter">
        <text class="filter-label" :class="{ active: queryParams.warning === 1 }">
          {{ queryParams.warning === 1 ? '仅预警' : '全部状态' }}
        </text>
        <text class="iconfont icon-filter"></text>
      </view>
    </view>

    <!-- 统计信息 -->
    <view class="stats-bar">
      <view class="stat-item">
        <text class="stat-label">总库存</text>
        <text class="stat-value">{{ totalStock }}</text>
      </view>
      <view class="stat-item">
        <text class="stat-label">预警商品</text>
        <text class="stat-value warning">{{ warningCount }}</text>
      </view>
      <view class="stat-item" @click="handleGoWarning">
        <text class="stat-label">查看预警</text>
        <text class="iconfont icon-arrow-right"></text>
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
          class="stock-card"
          @click="handleDetail(item)"
        >
          <!-- 商品信息 -->
          <view class="card-header">
            <image 
              v-if="item.imageUrl" 
              :src="item.imageUrl" 
              class="goods-image"
              mode="aspectFill"
            ></image>
            <view v-else class="goods-image-placeholder">
              <text class="iconfont icon-image"></text>
            </view>
            <view class="goods-info">
              <view class="goods-name">{{ item.goodsName }}</view>
              <view class="goods-code">编码：{{ item.goodsCode }}</view>
              <view class="goods-spec" v-if="item.spec">规格：{{ item.spec }}</view>
            </view>
            <view v-if="item.warning" class="warning-badge">
              <text class="iconfont icon-warning"></text>
            </view>
          </view>

          <!-- 仓库信息 -->
          <view class="card-row">
            <text class="row-label">仓库</text>
            <text class="row-value">{{ item.warehouseName || '-' }}</text>
          </view>

          <!-- 库存信息 -->
          <view class="stock-info">
            <view class="stock-item">
              <text class="stock-label">当前库存</text>
              <text class="stock-value primary">{{ item.currentQty || 0 }}</text>
              <text class="stock-unit">{{ item.unitName || '件' }}</text>
            </view>
            <view class="stock-item">
              <text class="stock-label">可用库存</text>
              <text class="stock-value success">{{ item.availableQty || 0 }}</text>
              <text class="stock-unit">{{ item.unitName || '件' }}</text>
            </view>
            <view class="stock-item">
              <text class="stock-label">锁定库存</text>
              <text class="stock-value warning">{{ item.lockQty || 0 }}</text>
              <text class="stock-unit">{{ item.unitName || '件' }}</text>
            </view>
          </view>

          <!-- 安全库存 -->
          <view class="card-row" v-if="item.safeStock">
            <text class="row-label">安全库存</text>
            <text class="row-value" :class="{ 'text-danger': item.warning }">
              {{ item.safeStock }} {{ item.unitName || '件' }}
            </text>
          </view>

          <!-- 成本信息 -->
          <view class="cost-info">
            <view class="cost-item">
              <text class="cost-label">成本单价</text>
              <text class="cost-value">¥{{ formatMoney(item.costPrice) }}</text>
            </view>
            <view class="cost-item">
              <text class="cost-label">成本金额</text>
              <text class="cost-value primary">¥{{ formatMoney(item.costAmount) }}</text>
            </view>
          </view>

          <!-- 更新时间 -->
          <view class="card-footer">
            <text class="update-time">更新时间：{{ formatTime(item.updateTime) }}</text>
          </view>
        </view>

        <!-- 空状态 -->
        <view v-if="!loading && list.length === 0" class="empty-state">
          <text class="empty-icon">📦</text>
          <text class="empty-text">暂无库存数据</text>
        </view>

        <!-- 加载更多 -->
        <view v-if="loading" class="loading-more">
          <text>加载中...</text>
        </view>
        <view v-else-if="finished && list.length > 0" class="no-more">
          <text>没有更多了</text>
        </view>
      </view>
    </scroll-view>

    <!-- 仓库选择器 -->
    <picker 
      v-if="showWarehousePicker"
      :value="warehouseIndex"
      :range="warehouseList"
      range-key="warehouseName"
      @change="handleWarehouseChange"
      @cancel="showWarehousePicker = false"
    >
      <view></view>
    </picker>
  </view>
</template>

<script>
import { listStock } from '@/api/stock/index'

export default {
  data() {
    return {
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        goodsName: '',
        goodsCode: '',
        warehouseId: null,
        categoryId: null,
        warning: null
      },
      list: [],
      loading: false,
      refreshing: false,
      finished: false,
      total: 0,
      totalStock: 0,
      warningCount: 0,
      warehouseList: [
        { id: null, warehouseName: '全部仓库' }
      ],
      selectedWarehouse: '全部仓库',
      warehouseIndex: 0,
      showWarehousePicker: false,
      showWarningFilter: false,
      searchTimer: null
    }
  },
  onLoad() {
    this.getList()
    this.loadWarehouses()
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
        const res = await listStock(this.queryParams)
        const data = res.data || res
        if (this.queryParams.pageNum === 1) {
          this.list = data.list || []
        } else {
          this.list = [...this.list, ...(data.list || [])]
        }
        this.total = data.total || 0
        this.finished = this.list.length >= this.total
        
        // 计算统计信息
        this.calculateStats()
      } catch (error) {
        console.error('加载库存列表失败', error)
        this.$modal.showToast('加载失败')
      } finally {
        this.loading = false
        this.refreshing = false
      }
    },
    
    // 计算统计信息
    calculateStats() {
      this.totalStock = this.list.reduce((sum, item) => sum + (parseFloat(item.currentQty) || 0), 0)
      this.warningCount = this.list.filter(item => item.warning).length
    },
    
    // 加载仓库列表
    async loadWarehouses() {
      // TODO: 调用仓库列表接口
      // 暂时使用模拟数据
      this.warehouseList = [
        { id: null, warehouseName: '全部仓库' },
        { id: 1, warehouseName: '主仓库' },
        { id: 2, warehouseName: '分仓库' }
      ]
    },
    
    // 搜索输入
    handleSearchInput() {
      // 防抖处理
      if (this.searchTimer) {
        clearTimeout(this.searchTimer)
      }
      this.searchTimer = setTimeout(() => {
        this.handleSearch()
      }, 500)
    },
    
    // 搜索
    handleSearch() {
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
    
    // 仓库选择
    handleWarehouseChange(e) {
      this.warehouseIndex = e.detail.value
      const warehouse = this.warehouseList[this.warehouseIndex]
      this.queryParams.warehouseId = warehouse.id
      this.selectedWarehouse = warehouse.warehouseName
      this.showWarehousePicker = false
      this.handleSearch()
    },
    
    // 预警筛选切换
    toggleWarningFilter() {
      this.queryParams.warning = this.queryParams.warning === 1 ? null : 1
      this.handleSearch()
    },
    
    // 查看详情
    handleDetail(item) {
      uni.navigateTo({
        url: `/pages/stock/detail?goodsId=${item.goodsId}`
      })
    },
    
    // 跳转预警页面
    handleGoWarning() {
      uni.navigateTo({
        url: '/pages/stock/warning'
      })
    },
    
    // 格式化金额
    formatMoney(value) {
      if (!value) return '0.00'
      return parseFloat(value).toFixed(2)
    },
    
    // 格式化时间
    formatTime(time) {
      if (!time) return '-'
      const date = new Date(time)
      const now = new Date()
      const diff = now - date
      
      // 1小时内
      if (diff < 3600000) {
        const minutes = Math.floor(diff / 60000)
        return minutes < 1 ? '刚刚' : `${minutes}分钟前`
      }
      
      // 24小时内
      if (diff < 86400000) {
        const hours = Math.floor(diff / 3600000)
        return `${hours}小时前`
      }
      
      // 显示日期
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hour = String(date.getHours()).padStart(2, '0')
      const minute = String(date.getMinutes()).padStart(2, '0')
      
      if (year === now.getFullYear()) {
        return `${month}-${day} ${hour}:${minute}`
      }
      return `${year}-${month}-${day}`
    }
  }
}
</script>

<style lang="scss" scoped>
.stock-container {
  width: 100%;
  height: 100vh;
  background-color: #F5F5F5;
  display: flex;
  flex-direction: column;

  // 搜索栏
  .search-bar {
    background-color: #FFFFFF;
    padding: 20rpx 30rpx;

    .search-input {
      display: flex;
      align-items: center;
      background-color: #F5F5F5;
      border-radius: 40rpx;
      padding: 16rpx 24rpx;

      .iconfont {
        font-size: 32rpx;
        color: #999999;
        margin-right: 12rpx;
      }

      input {
        flex: 1;
        font-size: 28rpx;
        color: #333333;
      }
    }
  }

  // 筛选栏
  .filter-bar {
    background-color: #FFFFFF;
    padding: 20rpx 30rpx;
    display: flex;
    gap: 20rpx;
    border-top: 1rpx solid #F0F0F0;

    .filter-item {
      flex: 1;
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 16rpx 24rpx;
      background-color: #F5F5F5;
      border-radius: 8rpx;

      .filter-label {
        font-size: 26rpx;
        color: #666666;
        margin-right: 8rpx;

        &.active {
          color: #FF4D4F;
          font-weight: bold;
        }
      }

      .iconfont {
        font-size: 24rpx;
        color: #999999;
      }
    }
  }

  // 统计栏
  .stats-bar {
    background-color: #FFFFFF;
    padding: 20rpx 30rpx;
    display: flex;
    margin-bottom: 20rpx;

    .stat-item {
      flex: 1;
      display: flex;
      flex-direction: column;
      align-items: center;

      .stat-label {
        font-size: 24rpx;
        color: #999999;
        margin-bottom: 8rpx;
      }

      .stat-value {
        font-size: 32rpx;
        font-weight: bold;
        color: #1890FF;

        &.warning {
          color: #FF4D4F;
        }
      }

      .iconfont {
        font-size: 28rpx;
        color: #1890FF;
        margin-top: 8rpx;
      }
    }
  }

  // 列表滚动区
  .list-scroll {
    flex: 1;
    overflow-y: auto;

    .list-content {
      padding: 0 30rpx 30rpx;

      // 库存卡片
      .stock-card {
        background-color: #FFFFFF;
        border-radius: 16rpx;
        padding: 24rpx;
        margin-bottom: 20rpx;
        box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);

        // 卡片头部
        .card-header {
          display: flex;
          align-items: flex-start;
          margin-bottom: 20rpx;
          position: relative;

          .goods-image {
            width: 120rpx;
            height: 120rpx;
            border-radius: 12rpx;
            margin-right: 20rpx;
            flex-shrink: 0;
          }

          .goods-image-placeholder {
            width: 120rpx;
            height: 120rpx;
            border-radius: 12rpx;
            margin-right: 20rpx;
            background-color: #F5F5F5;
            display: flex;
            align-items: center;
            justify-content: center;
            flex-shrink: 0;

            .iconfont {
              font-size: 48rpx;
              color: #CCCCCC;
            }
          }

          .goods-info {
            flex: 1;

            .goods-name {
              font-size: 30rpx;
              font-weight: bold;
              color: #333333;
              margin-bottom: 8rpx;
              line-height: 1.4;
            }

            .goods-code {
              font-size: 24rpx;
              color: #999999;
              margin-bottom: 4rpx;
            }

            .goods-spec {
              font-size: 24rpx;
              color: #666666;
            }
          }

          .warning-badge {
            position: absolute;
            top: 0;
            right: 0;
            width: 48rpx;
            height: 48rpx;
            background-color: #FF4D4F;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;

            .iconfont {
              font-size: 28rpx;
              color: #FFFFFF;
            }
          }
        }

        // 卡片行
        .card-row {
          display: flex;
          justify-content: space-between;
          align-items: center;
          padding: 12rpx 0;
          border-bottom: 1rpx solid #F0F0F0;

          .row-label {
            font-size: 26rpx;
            color: #999999;
          }

          .row-value {
            font-size: 26rpx;
            color: #333333;

            &.text-danger {
              color: #FF4D4F;
              font-weight: bold;
            }
          }
        }

        // 库存信息
        .stock-info {
          display: flex;
          padding: 20rpx 0;
          border-bottom: 1rpx solid #F0F0F0;

          .stock-item {
            flex: 1;
            display: flex;
            flex-direction: column;
            align-items: center;

            .stock-label {
              font-size: 24rpx;
              color: #999999;
              margin-bottom: 8rpx;
            }

            .stock-value {
              font-size: 32rpx;
              font-weight: bold;
              margin-bottom: 4rpx;

              &.primary {
                color: #1890FF;
              }

              &.success {
                color: #52C41A;
              }

              &.warning {
                color: #FA8C16;
              }
            }

            .stock-unit {
              font-size: 22rpx;
              color: #999999;
            }
          }
        }

        // 成本信息
        .cost-info {
          display: flex;
          padding: 20rpx 0;
          border-bottom: 1rpx solid #F0F0F0;

          .cost-item {
            flex: 1;
            display: flex;
            flex-direction: column;
            align-items: center;

            .cost-label {
              font-size: 24rpx;
              color: #999999;
              margin-bottom: 8rpx;
            }

            .cost-value {
              font-size: 28rpx;
              font-weight: bold;
              color: #333333;

              &.primary {
                color: #1890FF;
              }
            }
          }
        }

        // 卡片底部
        .card-footer {
          padding-top: 12rpx;

          .update-time {
            font-size: 22rpx;
            color: #CCCCCC;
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
          margin-bottom: 24rpx;
        }

        .empty-text {
          font-size: 28rpx;
          color: #999999;
        }
      }

      // 加载更多
      .loading-more,
      .no-more {
        text-align: center;
        padding: 30rpx 0;
        font-size: 26rpx;
        color: #999999;
      }
    }
  }
}
</style>

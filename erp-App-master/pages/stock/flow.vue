<template>
  <view class="flow-container">
    <!-- 筛选栏 -->
    <view class="filter-bar">
      <view class="filter-item" @click="showTypePicker = true">
        <text class="filter-label">{{ selectedType || '全部类型' }}</text>
        <text class="iconfont icon-arrow-down"></text>
      </view>
      <view class="filter-item" @click="showDatePicker = true">
        <text class="filter-label">{{ dateRangeText }}</text>
        <text class="iconfont icon-calendar"></text>
      </view>
    </view>

    <!-- 流水列表 -->
    <scroll-view 
      class="list-scroll" 
      scroll-y 
      @scrolltolower="handleLoadMore"
      :refresher-enabled="true"
      :refresher-triggered="refreshing"
      @refresherrefresh="handleRefresh"
    >
      <view class="list-content">
        <!-- 时间轴 -->
        <view 
          v-for="(item, index) in list" 
          :key="index"
          class="flow-item"
        >
          <!-- 时间轴节点 -->
          <view class="timeline-node" :class="getFlowTypeClass(item.flowType)">
            <view class="node-dot"></view>
            <view class="node-line" v-if="index < list.length - 1"></view>
          </view>

          <!-- 流水卡片 -->
          <view class="flow-card">
            <!-- 流水类型 -->
            <view class="flow-header">
              <view class="flow-type" :class="getFlowTypeClass(item.flowType)">
                <text class="type-icon">{{ getFlowTypeIcon(item.flowType) }}</text>
                <text class="type-name">{{ item.flowTypeName }}</text>
              </view>
              <text class="flow-time">{{ formatTime(item.createTime) }}</text>
            </view>

            <!-- 商品信息 -->
            <view class="flow-info">
              <view class="info-row">
                <text class="info-label">商品</text>
                <text class="info-value">{{ item.goodsName }}</text>
              </view>
              <view class="info-row">
                <text class="info-label">编码</text>
                <text class="info-value">{{ item.goodsCode }}</text>
              </view>
              <view class="info-row">
                <text class="info-label">仓库</text>
                <text class="info-value">{{ item.warehouseName || '-' }}</text>
              </view>
            </view>

            <!-- 数量变动 -->
            <view class="flow-qty">
              <view class="qty-item">
                <text class="qty-label">变动数量</text>
                <text class="qty-value" :class="item.flowQty >= 0 ? 'increase' : 'decrease'">
                  {{ item.flowQty >= 0 ? '+' : '' }}{{ item.flowQty }}
                </text>
              </view>
              <view class="qty-arrow">
                <text class="iconfont icon-arrow-right"></text>
              </view>
              <view class="qty-item">
                <text class="qty-label">变动前</text>
                <text class="qty-value">{{ item.beforeQty || 0 }}</text>
              </view>
              <view class="qty-arrow">
                <text class="iconfont icon-arrow-right"></text>
              </view>
              <view class="qty-item">
                <text class="qty-label">变动后</text>
                <text class="qty-value">{{ item.afterQty || 0 }}</text>
              </view>
            </view>

            <!-- 单据信息 -->
            <view class="flow-bill" v-if="item.billNo">
              <text class="bill-label">关联单据</text>
              <text class="bill-no">{{ item.billNo }}</text>
            </view>
          </view>
        </view>

        <!-- 空状态 -->
        <view v-if="!loading && list.length === 0" class="empty-state">
          <text class="empty-icon">📋</text>
          <text class="empty-text">暂无库存流水</text>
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

    <!-- 流水类型选择器 -->
    <picker 
      v-if="showTypePicker"
      :value="typeIndex"
      :range="flowTypeList"
      range-key="label"
      @change="handleTypeChange"
      @cancel="showTypePicker = false"
    >
      <view></view>
    </picker>
  </view>
</template>

<script>
import { listStockFlow } from '@/api/stock/index'

export default {
  data() {
    return {
      goodsId: null,
      queryParams: {
        pageNum: 1,
        pageSize: 20,
        goodsId: null,
        warehouseId: null,
        flowType: null,
        billNo: '',
        startDate: null,
        endDate: null
      },
      list: [],
      loading: false,
      refreshing: false,
      finished: false,
      total: 0,
      flowTypeList: [
        { value: null, label: '全部类型' },
        { value: 1, label: '采购入库' },
        { value: 2, label: '采购退货' },
        { value: 3, label: '销售出库' },
        { value: 4, label: '销售退货' },
        { value: 5, label: '调拨入' },
        { value: 6, label: '调拨出' },
        { value: 7, label: '盘盈' },
        { value: 8, label: '盘亏' },
        { value: 11, label: '挂单锁定' },
        { value: 12, label: '挂单释放' }
      ],
      selectedType: '全部类型',
      typeIndex: 0,
      showTypePicker: false,
      showDatePicker: false,
      dateRangeText: '全部时间'
    }
  },
  onLoad(options) {
    if (options.goodsId) {
      this.goodsId = options.goodsId
      this.queryParams.goodsId = options.goodsId
    }
    this.getList()
  },
  methods: {
    // 获取列表
    async getList() {
      if (this.loading) return
      this.loading = true
      
      try {
        const res = await listStockFlow(this.queryParams)
        const data = res.data || res
        if (this.queryParams.pageNum === 1) {
          this.list = data.list || []
        } else {
          this.list = [...this.list, ...(data.list || [])]
        }
        this.total = data.total || 0
        this.finished = this.list.length >= this.total
      } catch (error) {
        console.error('加载库存流水失败', error)
        this.$modal.showToast('加载失败')
      } finally {
        this.loading = false
        this.refreshing = false
      }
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
    
    // 流水类型选择
    handleTypeChange(e) {
      this.typeIndex = e.detail.value
      const type = this.flowTypeList[this.typeIndex]
      this.queryParams.flowType = type.value
      this.selectedType = type.label
      this.showTypePicker = false
      this.handleRefresh()
    },
    
    // 获取流水类型样式
    getFlowTypeClass(flowType) {
      const classMap = {
        1: 'type-in',      // 采购入库
        2: 'type-return',  // 采购退货
        3: 'type-out',     // 销售出库
        4: 'type-return',  // 销售退货
        5: 'type-transfer',// 调拨入
        6: 'type-transfer',// 调拨出
        7: 'type-profit',  // 盘盈
        8: 'type-loss',    // 盘亏
        11: 'type-lock',   // 挂单锁定
        12: 'type-unlock'  // 挂单释放
      }
      return classMap[flowType] || 'type-default'
    },
    
    // 获取流水类型图标
    getFlowTypeIcon(flowType) {
      const iconMap = {
        1: '📦',   // 采购入库
        2: '↩️',   // 采购退货
        3: '🛒',   // 销售出库
        4: '↩️',   // 销售退货
        5: '➡️',   // 调拨入
        6: '⬅️',   // 调拨出
        7: '📈',   // 盘盈
        8: '📉',   // 盘亏
        11: '🔒',  // 挂单锁定
        12: '🔓'   // 挂单释放
      }
      return iconMap[flowType] || '📋'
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
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hour = String(date.getHours()).padStart(2, '0')
      const minute = String(date.getMinutes()).padStart(2, '0')
      return `${month}-${day} ${hour}:${minute}`
    }
  }
}
</script>

<style lang="scss" scoped>
.flow-container {
  width: 100%;
  height: 100vh;
  background-color: #F5F5F5;
  display: flex;
  flex-direction: column;

  // 筛选栏
  .filter-bar {
    background-color: #FFFFFF;
    padding: 20rpx 30rpx;
    display: flex;
    gap: 20rpx;
    margin-bottom: 20rpx;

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
      }

      .iconfont {
        font-size: 24rpx;
        color: #999999;
      }
    }
  }

  // 列表滚动区
  .list-scroll {
    flex: 1;
    overflow-y: auto;

    .list-content {
      padding: 0 30rpx 30rpx;

      // 流水项
      .flow-item {
        display: flex;
        margin-bottom: 20rpx;

        // 时间轴节点
        .timeline-node {
          width: 60rpx;
          display: flex;
          flex-direction: column;
          align-items: center;
          flex-shrink: 0;

          .node-dot {
            width: 24rpx;
            height: 24rpx;
            border-radius: 50%;
            background-color: #1890FF;
            margin-top: 24rpx;
            z-index: 1;
          }

          .node-line {
            flex: 1;
            width: 4rpx;
            background-color: #E8E8E8;
            margin-top: 8rpx;
          }

          // 不同类型的颜色
          &.type-in .node-dot {
            background-color: #52C41A;
          }

          &.type-out .node-dot {
            background-color: #1890FF;
          }

          &.type-return .node-dot {
            background-color: #FA8C16;
          }

          &.type-transfer .node-dot {
            background-color: #722ED1;
          }

          &.type-profit .node-dot {
            background-color: #13C2C2;
          }

          &.type-loss .node-dot {
            background-color: #FF4D4F;
          }

          &.type-lock .node-dot {
            background-color: #FAAD14;
          }

          &.type-unlock .node-dot {
            background-color: #52C41A;
          }
        }

        // 流水卡片
        .flow-card {
          flex: 1;
          background-color: #FFFFFF;
          border-radius: 16rpx;
          padding: 24rpx;
          box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);

          // 流水头部
          .flow-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 20rpx;
            padding-bottom: 16rpx;
            border-bottom: 1rpx solid #F0F0F0;

            .flow-type {
              display: flex;
              align-items: center;
              padding: 8rpx 16rpx;
              border-radius: 8rpx;
              font-size: 26rpx;

              .type-icon {
                font-size: 32rpx;
                margin-right: 8rpx;
              }

              .type-name {
                font-weight: bold;
              }

              // 不同类型的样式
              &.type-in {
                background-color: #F6FFED;
                color: #52C41A;
              }

              &.type-out {
                background-color: #E6F7FF;
                color: #1890FF;
              }

              &.type-return {
                background-color: #FFF7E6;
                color: #FA8C16;
              }

              &.type-transfer {
                background-color: #F9F0FF;
                color: #722ED1;
              }

              &.type-profit {
                background-color: #E6FFFB;
                color: #13C2C2;
              }

              &.type-loss {
                background-color: #FFF1F0;
                color: #FF4D4F;
              }

              &.type-lock {
                background-color: #FFFBE6;
                color: #FAAD14;
              }

              &.type-unlock {
                background-color: #F6FFED;
                color: #52C41A;
              }
            }

            .flow-time {
              font-size: 24rpx;
              color: #999999;
            }
          }

          // 流水信息
          .flow-info {
            margin-bottom: 20rpx;

            .info-row {
              display: flex;
              padding: 8rpx 0;

              .info-label {
                font-size: 26rpx;
                color: #999999;
                width: 120rpx;
                flex-shrink: 0;
              }

              .info-value {
                flex: 1;
                font-size: 26rpx;
                color: #333333;
              }
            }
          }

          // 数量变动
          .flow-qty {
            display: flex;
            align-items: center;
            padding: 20rpx;
            background-color: #F5F5F5;
            border-radius: 12rpx;
            margin-bottom: 16rpx;

            .qty-item {
              flex: 1;
              display: flex;
              flex-direction: column;
              align-items: center;

              .qty-label {
                font-size: 22rpx;
                color: #999999;
                margin-bottom: 8rpx;
              }

              .qty-value {
                font-size: 32rpx;
                font-weight: bold;
                color: #333333;

                &.increase {
                  color: #52C41A;
                }

                &.decrease {
                  color: #FF4D4F;
                }
              }
            }

            .qty-arrow {
              width: 60rpx;
              display: flex;
              align-items: center;
              justify-content: center;

              .iconfont {
                font-size: 24rpx;
                color: #999999;
              }
            }
          }

          // 单据信息
          .flow-bill {
            display: flex;
            align-items: center;
            padding: 12rpx 16rpx;
            background-color: #F0F5FF;
            border-radius: 8rpx;

            .bill-label {
              font-size: 24rpx;
              color: #999999;
              margin-right: 12rpx;
            }

            .bill-no {
              font-size: 24rpx;
              color: #1890FF;
              font-weight: bold;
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

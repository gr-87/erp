<template>
  <view class="detail-container">
    <!-- 商品信息卡片 -->
    <view class="goods-card">
      <image 
        v-if="goodsInfo.imageUrl" 
        :src="goodsInfo.imageUrl" 
        class="goods-image"
        mode="aspectFill"
      ></image>
      <view v-else class="goods-image-placeholder">
        <text class="iconfont icon-image"></text>
      </view>

      <view class="goods-detail">
        <view class="goods-name">{{ goodsInfo.goodsName || '-' }}</view>
        <view class="goods-row">
          <text class="label">商品编码：</text>
          <text class="value">{{ goodsInfo.goodsCode || '-' }}</text>
        </view>
        <view class="goods-row" v-if="goodsInfo.spec">
          <text class="label">规格型号：</text>
          <text class="value">{{ goodsInfo.spec }}</text>
        </view>
        <view class="goods-row">
          <text class="label">分类：</text>
          <text class="value">{{ goodsInfo.categoryName || '-' }}</text>
        </view>
        <view class="goods-row">
          <text class="label">单位：</text>
          <text class="value">{{ goodsInfo.unitName || '件' }}</text>
        </view>
        <view class="goods-row" v-if="goodsInfo.safeStock">
          <text class="label">安全库存：</text>
          <text class="value warning">{{ goodsInfo.safeStock }}</text>
        </view>
      </view>
    </view>

    <!-- 库存汇总 -->
    <view class="summary-card">
      <view class="summary-title">库存汇总</view>
      <view class="summary-grid">
        <view class="summary-item">
          <text class="summary-label">总库存</text>
          <text class="summary-value primary">{{ totalStock }}</text>
        </view>
        <view class="summary-item">
          <text class="summary-label">可用库存</text>
          <text class="summary-value success">{{ totalAvailable }}</text>
        </view>
        <view class="summary-item">
          <text class="summary-label">锁定库存</text>
          <text class="summary-value warning">{{ totalLocked }}</text>
        </view>
      </view>
    </view>

    <!-- 各仓库库存明细 -->
    <view class="warehouse-section">
      <view class="section-header">
        <text class="section-title">各仓库库存明细</text>
        <text class="warehouse-count">{{ stockList.length }}个仓库</text>
      </view>

      <view class="warehouse-list">
        <view 
          v-for="(item, index) in stockList" 
          :key="index"
          class="warehouse-card"
        >
          <view class="warehouse-header">
            <view class="warehouse-name">
              <text class="iconfont icon-warehouse"></text>
              <text>{{ item.warehouseName || '未知仓库' }}</text>
            </view>
            <view v-if="isWarning(item)" class="warning-tag">
              <text class="iconfont icon-warning"></text>
              <text>预警</text>
            </view>
          </view>

          <view class="warehouse-stock">
            <view class="stock-row">
              <text class="stock-label">当前库存</text>
              <text class="stock-value primary">{{ item.stockQty || 0 }} {{ goodsInfo.unitName || '件' }}</text>
            </view>
            <view class="stock-row">
              <text class="stock-label">可用库存</text>
              <text class="stock-value success">{{ item.availableQty || 0 }} {{ goodsInfo.unitName || '件' }}</text>
            </view>
            <view class="stock-row">
              <text class="stock-label">锁定库存</text>
              <text class="stock-value warning">{{ item.lockQty || 0 }} {{ goodsInfo.unitName || '件' }}</text>
            </view>
          </view>

          <view class="warehouse-cost">
            <view class="cost-row">
              <text class="cost-label">成本单价</text>
              <text class="cost-value">¥{{ formatMoney(item.costPrice) }}</text>
            </view>
            <view class="cost-row">
              <text class="cost-label">成本金额</text>
              <text class="cost-value primary">¥{{ formatMoney(item.costAmount) }}</text>
            </view>
          </view>

          <view class="warehouse-footer">
            <text class="update-time">更新时间：{{ formatTime(item.updateTime) }}</text>
          </view>
        </view>

        <!-- 空状态 -->
        <view v-if="!loading && stockList.length === 0" class="empty-state">
          <text class="empty-icon">📦</text>
          <text class="empty-text">该商品暂无库存</text>
        </view>
      </view>
    </view>

    <!-- 底部操作按钮 -->
    <view class="bottom-actions">
      <button class="action-btn" @click="handleViewFlow">
        <text class="iconfont icon-list"></text>
        <text>查看库存流水</text>
      </button>
    </view>

    <!-- 加载中 -->
    <view v-if="loading" class="loading-overlay">
      <text>加载中...</text>
    </view>
  </view>
</template>

<script>
import { getStockByGoodsId } from '@/api/stock/index'

export default {
  data() {
    return {
      goodsId: null,
      goodsInfo: {},
      stockList: [],
      loading: false,
      totalStock: 0,
      totalAvailable: 0,
      totalLocked: 0
    }
  },
  onLoad(options) {
    if (options.goodsId) {
      this.goodsId = options.goodsId
      this.getDetail()
    }
  },
  methods: {
    // 获取详情
    async getDetail() {
      if (!this.goodsId) return
      
      this.loading = true
      try {
        const res = await getStockByGoodsId(this.goodsId)
        const data = res.data || res
        this.stockList = data || []
        
        // 从第一条记录获取商品信息
        if (this.stockList.length > 0) {
          const first = this.stockList[0]
          this.goodsInfo = {
            goodsName: first.goodsName,
            goodsCode: first.goodsCode,
            spec: first.spec,
            categoryName: first.categoryName,
            unitName: first.unitName,
            safeStock: first.safeStock,
            imageUrl: first.imageUrl
          }
        }
        
        // 计算汇总
        this.calculateTotal()
      } catch (error) {
        console.error('加载库存详情失败', error)
        this.$modal.showToast('加载失败')
      } finally {
        this.loading = false
      }
    },
    
    // 计算汇总
    calculateTotal() {
      this.totalStock = this.stockList.reduce((sum, item) => sum + (parseFloat(item.stockQty) || 0), 0)
      this.totalAvailable = this.stockList.reduce((sum, item) => sum + (parseFloat(item.availableQty) || 0), 0)
      this.totalLocked = this.stockList.reduce((sum, item) => sum + (parseFloat(item.lockQty) || 0), 0)
    },
    
    // 判断是否预警
    isWarning(item) {
      if (!this.goodsInfo.safeStock) return false
      return (parseFloat(item.stockQty) || 0) < this.goodsInfo.safeStock
    },
    
    // 查看库存流水
    handleViewFlow() {
      uni.navigateTo({
        url: `/pages/stock/flow?goodsId=${this.goodsId}`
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
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hour = String(date.getHours()).padStart(2, '0')
      const minute = String(date.getMinutes()).padStart(2, '0')
      return `${year}-${month}-${day} ${hour}:${minute}`
    }
  }
}
</script>

<style lang="scss" scoped>
.detail-container {
  width: 100%;
  min-height: 100vh;
  background-color: #F5F5F5;
  padding-bottom: 120rpx;

  // 商品信息卡片
  .goods-card {
    background-color: #FFFFFF;
    padding: 30rpx;
    margin-bottom: 20rpx;

    .goods-image {
      width: 100%;
      height: 400rpx;
      border-radius: 16rpx;
      margin-bottom: 24rpx;
    }

    .goods-image-placeholder {
      width: 100%;
      height: 400rpx;
      border-radius: 16rpx;
      background-color: #F5F5F5;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-bottom: 24rpx;

      .iconfont {
        font-size: 120rpx;
        color: #CCCCCC;
      }
    }

    .goods-detail {
      .goods-name {
        font-size: 36rpx;
        font-weight: bold;
        color: #333333;
        margin-bottom: 20rpx;
        line-height: 1.4;
      }

      .goods-row {
        display: flex;
        padding: 12rpx 0;
        border-bottom: 1rpx solid #F0F0F0;

        &:last-child {
          border-bottom: none;
        }

        .label {
          font-size: 28rpx;
          color: #999999;
          width: 180rpx;
          flex-shrink: 0;
        }

        .value {
          flex: 1;
          font-size: 28rpx;
          color: #333333;

          &.warning {
            color: #FF4D4F;
            font-weight: bold;
          }
        }
      }
    }
  }

  // 库存汇总卡片
  .summary-card {
    background-color: #FFFFFF;
    padding: 30rpx;
    margin-bottom: 20rpx;

    .summary-title {
      font-size: 32rpx;
      font-weight: bold;
      color: #333333;
      margin-bottom: 24rpx;
    }

    .summary-grid {
      display: flex;

      .summary-item {
        flex: 1;
        display: flex;
        flex-direction: column;
        align-items: center;
        padding: 20rpx;
        background-color: #F5F5F5;
        border-radius: 12rpx;
        margin-right: 20rpx;

        &:last-child {
          margin-right: 0;
        }

        .summary-label {
          font-size: 24rpx;
          color: #999999;
          margin-bottom: 12rpx;
        }

        .summary-value {
          font-size: 40rpx;
          font-weight: bold;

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
      }
    }
  }

  // 仓库库存明细
  .warehouse-section {
    .section-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 20rpx 30rpx;

      .section-title {
        font-size: 32rpx;
        font-weight: bold;
        color: #333333;
      }

      .warehouse-count {
        font-size: 26rpx;
        color: #999999;
      }
    }

    .warehouse-list {
      padding: 0 30rpx;

      .warehouse-card {
        background-color: #FFFFFF;
        border-radius: 16rpx;
        padding: 24rpx;
        margin-bottom: 20rpx;
        box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);

        .warehouse-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 20rpx;
          padding-bottom: 16rpx;
          border-bottom: 1rpx solid #F0F0F0;

          .warehouse-name {
            display: flex;
            align-items: center;
            font-size: 30rpx;
            font-weight: bold;
            color: #333333;

            .iconfont {
              font-size: 32rpx;
              color: #1890FF;
              margin-right: 12rpx;
            }
          }

          .warning-tag {
            display: flex;
            align-items: center;
            padding: 8rpx 16rpx;
            background-color: #FFF1F0;
            border-radius: 8rpx;
            font-size: 24rpx;
            color: #FF4D4F;

            .iconfont {
              font-size: 24rpx;
              margin-right: 6rpx;
            }
          }
        }

        .warehouse-stock {
          margin-bottom: 20rpx;

          .stock-row {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 12rpx 0;

            .stock-label {
              font-size: 26rpx;
              color: #999999;
            }

            .stock-value {
              font-size: 28rpx;
              font-weight: bold;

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
          }
        }

        .warehouse-cost {
          padding: 16rpx 0;
          border-top: 1rpx solid #F0F0F0;
          margin-bottom: 12rpx;

          .cost-row {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 8rpx 0;

            .cost-label {
              font-size: 26rpx;
              color: #999999;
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

        .warehouse-footer {
          padding-top: 12rpx;
          border-top: 1rpx solid #F0F0F0;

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
    }
  }

  // 底部操作按钮
  .bottom-actions {
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    background-color: #FFFFFF;
    padding: 20rpx 30rpx;
    padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
    box-shadow: 0 -4rpx 12rpx rgba(0, 0, 0, 0.05);

    .action-btn {
      width: 100%;
      height: 88rpx;
      background-color: #1890FF;
      color: #FFFFFF;
      border-radius: 44rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 32rpx;
      border: none;

      .iconfont {
        font-size: 32rpx;
        margin-right: 12rpx;
      }
    }
  }

  // 加载中
  .loading-overlay {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background-color: rgba(0, 0, 0, 0.3);
    display: flex;
    align-items: center;
    justify-content: center;
    color: #FFFFFF;
    font-size: 28rpx;
    z-index: 9999;
  }
}
</style>

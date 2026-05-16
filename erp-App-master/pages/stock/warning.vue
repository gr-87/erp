<template>
  <view class="warning-container">
    <!-- 统计信息 -->
    <view class="stats-card">
      <view class="stats-item">
        <text class="stats-icon">⚠️</text>
        <view class="stats-info">
          <text class="stats-value">{{ warningList.length }}</text>
          <text class="stats-label">预警商品</text>
        </view>
      </view>
      <view class="stats-divider"></view>
      <view class="stats-item">
        <text class="stats-icon">📦</text>
        <view class="stats-info">
          <text class="stats-value">{{ totalShortage }}</text>
          <text class="stats-label">总缺货数量</text>
        </view>
      </view>
    </view>

    <!-- 预警列表 -->
    <scroll-view 
      class="list-scroll" 
      scroll-y
      :refresher-enabled="true"
      :refresher-triggered="refreshing"
      @refresherrefresh="handleRefresh"
    >
      <view class="list-content">
        <view 
          v-for="(item, index) in warningList" 
          :key="index"
          class="warning-card"
          @click="handleDetail(item)"
        >
          <!-- 预警标识 -->
          <view class="warning-badge">
            <text class="iconfont icon-warning"></text>
            <text>库存不足</text>
          </view>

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
          </view>

          <!-- 仓库信息 -->
          <view class="card-row">
            <text class="row-label">仓库</text>
            <text class="row-value">{{ item.warehouseName || '-' }}</text>
          </view>

          <!-- 库存对比 -->
          <view class="stock-compare">
            <view class="compare-item danger">
              <text class="compare-label">当前库存</text>
              <text class="compare-value">{{ item.currentQty || 0 }}</text>
            </view>
            <view class="compare-arrow">
              <text class="iconfont icon-arrow-right"></text>
            </view>
            <view class="compare-item safe">
              <text class="compare-label">安全库存</text>
              <text class="compare-value">{{ item.safeStock || 0 }}</text>
            </view>
          </view>

          <!-- 缺货数量 -->
          <view class="shortage-info">
            <text class="shortage-label">缺货数量</text>
            <text class="shortage-value">{{ item.shortageQty || 0 }}</text>
          </view>

          <!-- 操作按钮 -->
          <view class="card-actions">
            <button class="action-btn secondary" size="mini" @click.stop="handleViewDetail(item)">
              查看详情
            </button>
            <button class="action-btn primary" size="mini" @click.stop="handleCreatePurchase(item)">
              生成采购申请
            </button>
          </view>
        </view>

        <!-- 空状态 -->
        <view v-if="!loading && warningList.length === 0" class="empty-state">
          <text class="empty-icon">✅</text>
          <text class="empty-text">暂无库存预警</text>
          <text class="empty-desc">所有商品库存充足</text>
        </view>

        <!-- 加载中 -->
        <view v-if="loading" class="loading-more">
          <text>加载中...</text>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script>
import { getStockWarning } from '@/api/stock/index'

export default {
  data() {
    return {
      warningList: [],
      loading: false,
      refreshing: false,
      totalShortage: 0
    }
  },
  onLoad() {
    this.getList()
  },
  methods: {
    // 获取预警列表
    async getList() {
      this.loading = true
      try {
        const res = await getStockWarning()
        const data = res.data || res
        this.warningList = data || []
        
        // 计算总缺货数量
        this.totalShortage = this.warningList.reduce((sum, item) => {
          return sum + (parseFloat(item.shortageQty) || 0)
        }, 0)
      } catch (error) {
        console.error('加载预警列表失败', error)
        this.$modal.showToast('加载失败')
      } finally {
        this.loading = false
        this.refreshing = false
      }
    },
    
    // 刷新
    handleRefresh() {
      this.refreshing = true
      this.getList()
    },
    
    // 查看详情
    handleDetail(item) {
      uni.navigateTo({
        url: `/pages/stock/detail?goodsId=${item.goodsId}`
      })
    },
    
    // 查看详情（按钮）
    handleViewDetail(item) {
      this.handleDetail(item)
    },
    
    // 生成采购申请
    handleCreatePurchase(item) {
      uni.showModal({
        title: '生成采购申请',
        content: `是否为"${item.goodsName}"生成采购申请？建议采购数量：${item.shortageQty}`,
        success: (res) => {
          if (res.confirm) {
            // TODO: 跳转到采购申请页面，并预填数据
            this.$modal.showToast('功能开发中')
          }
        }
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.warning-container {
  width: 100%;
  height: 100vh;
  background-color: #F5F5F5;
  display: flex;
  flex-direction: column;

  // 统计卡片
  .stats-card {
    background: linear-gradient(135deg, #FF6B6B 0%, #FF4D4F 100%);
    padding: 40rpx 30rpx;
    display: flex;
    align-items: center;
    margin-bottom: 20rpx;

    .stats-item {
      flex: 1;
      display: flex;
      align-items: center;
      justify-content: center;

      .stats-icon {
        font-size: 80rpx;
        margin-right: 20rpx;
      }

      .stats-info {
        display: flex;
        flex-direction: column;

        .stats-value {
          font-size: 48rpx;
          font-weight: bold;
          color: #FFFFFF;
          line-height: 1.2;
        }

        .stats-label {
          font-size: 24rpx;
          color: rgba(255, 255, 255, 0.8);
          margin-top: 8rpx;
        }
      }
    }

    .stats-divider {
      width: 2rpx;
      height: 80rpx;
      background-color: rgba(255, 255, 255, 0.3);
    }
  }

  // 列表滚动区
  .list-scroll {
    flex: 1;
    overflow-y: auto;

    .list-content {
      padding: 0 30rpx 30rpx;

      // 预警卡片
      .warning-card {
        background-color: #FFFFFF;
        border-radius: 16rpx;
        padding: 24rpx;
        margin-bottom: 20rpx;
        box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
        border-left: 8rpx solid #FF4D4F;
        position: relative;

        // 预警标识
        .warning-badge {
          position: absolute;
          top: 24rpx;
          right: 24rpx;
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

        // 卡片头部
        .card-header {
          display: flex;
          align-items: flex-start;
          margin-bottom: 20rpx;
          padding-right: 120rpx;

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
          }
        }

        // 库存对比
        .stock-compare {
          display: flex;
          align-items: center;
          padding: 20rpx 0;
          border-bottom: 1rpx solid #F0F0F0;

          .compare-item {
            flex: 1;
            display: flex;
            flex-direction: column;
            align-items: center;
            padding: 20rpx;
            border-radius: 12rpx;

            &.danger {
              background-color: #FFF1F0;

              .compare-value {
                color: #FF4D4F;
              }
            }

            &.safe {
              background-color: #F6FFED;

              .compare-value {
                color: #52C41A;
              }
            }

            .compare-label {
              font-size: 24rpx;
              color: #999999;
              margin-bottom: 8rpx;
            }

            .compare-value {
              font-size: 40rpx;
              font-weight: bold;
            }
          }

          .compare-arrow {
            width: 80rpx;
            display: flex;
            align-items: center;
            justify-content: center;

            .iconfont {
              font-size: 32rpx;
              color: #999999;
            }
          }
        }

        // 缺货信息
        .shortage-info {
          display: flex;
          justify-content: space-between;
          align-items: center;
          padding: 20rpx;
          background-color: #FFF7E6;
          border-radius: 12rpx;
          margin: 20rpx 0;

          .shortage-label {
            font-size: 28rpx;
            color: #FA8C16;
            font-weight: bold;
          }

          .shortage-value {
            font-size: 36rpx;
            font-weight: bold;
            color: #FA8C16;
          }
        }

        // 操作按钮
        .card-actions {
          display: flex;
          gap: 20rpx;
          margin-top: 20rpx;

          .action-btn {
            flex: 1;
            height: 64rpx;
            line-height: 64rpx;
            border-radius: 32rpx;
            font-size: 26rpx;
            border: none;

            &.secondary {
              background-color: #F5F5F5;
              color: #666666;
            }

            &.primary {
              background-color: #1890FF;
              color: #FFFFFF;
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
          font-size: 32rpx;
          color: #333333;
          font-weight: bold;
          margin-bottom: 12rpx;
        }

        .empty-desc {
          font-size: 26rpx;
          color: #999999;
        }
      }

      // 加载中
      .loading-more {
        text-align: center;
        padding: 30rpx 0;
        font-size: 26rpx;
        color: #999999;
      }
    }
  }
}
</style>

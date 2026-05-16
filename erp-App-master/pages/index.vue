<template>
  <view class="home-container">
    <!-- 顶部导航栏 -->
    <view class="header-bar">
      <view class="header-left">
        <image class="logo-icon" src="/static/image.png" mode="aspectFit"></image>
        <text class="app-name">智慧ERP</text>
      </view>
      <view class="header-right" @click="handleMessage">
        <view class="message-icon">
          <view class="iconfont icon-message"></view>
          <view v-if="messageCount > 0" class="badge">{{ messageCount }}</view>
        </view>
      </view>
    </view>

    <!-- 滚动内容区 -->
    <scroll-view class="scroll-content" scroll-y refresher-enabled :refresher-triggered="refreshing" @refresherrefresh="onRefresh">
      <!-- 问候区域 -->
      <view class="greeting-section">
        <view class="greeting-text">欢迎回来，{{ userName }}</view>
        <view class="date-text">{{ currentDate }}</view>
      </view>

      <!-- 数据概览卡片 -->
      <view class="overview-section">
        <view class="overview-row">
          <view class="overview-card" @click="handleCardClick('sales')">
            <view class="card-label">今日销售</view>
            <view class="card-value">¥{{ todaySales.toLocaleString() }}</view>
            <view class="card-trend" :class="salesTrend >= 0 ? 'trend-up' : 'trend-down'">
              <text>{{ salesTrend >= 0 ? '↑' : '↓' }} {{ Math.abs(salesTrend) }}%</text>
            </view>
          </view>
          <view class="overview-card" @click="handleCardClick('purchase')">
            <view class="card-label">今日采购</view>
            <view class="card-value">¥{{ todayPurchase.toLocaleString() }}</view>
            <view class="card-trend" :class="purchaseTrend >= 0 ? 'trend-up' : 'trend-down'">
              <text>{{ purchaseTrend >= 0 ? '↑' : '↓' }} {{ Math.abs(purchaseTrend) }}%</text>
            </view>
          </view>
        </view>
        <view class="overview-row">
          <view class="overview-card warning-card" @click="handleCardClick('warning')">
            <view class="card-label">库存预警</view>
            <view class="card-value warning-value">{{ stockWarning }}</view>
            <view class="card-desc">件商品</view>
          </view>
          <view class="overview-card todo-card" @click="handleCardClick('todo')">
            <view class="card-label">待办事项</view>
            <view class="card-value todo-value">{{ todoCount }}</view>
            <view class="card-desc">项任务</view>
          </view>
        </view>
      </view>

      <!-- 快捷功能 -->
      <view class="quick-section">
        <view class="section-title">快捷功能</view>
        <view class="quick-grid">
          <view class="quick-item" v-for="(item, index) in quickMenus" :key="index" @click="handleQuickMenu(item)">
            <view class="quick-icon" :style="{backgroundColor: item.bgColor}">
              <text class="icon-text">{{ item.icon }}</text>
            </view>
            <text class="quick-label">{{ item.label }}</text>
          </view>
        </view>
      </view>

      <!-- 业务动态 -->
      <view class="activity-section">
        <view class="section-header">
          <text class="section-title">业务动态</text>
          <text class="more-btn" @click="handleMoreActivity">查看更多 ></text>
        </view>
        <view class="activity-list">
          <view class="activity-item" v-for="(item, index) in activities" :key="index" @click="handleActivityClick(item)">
            <view class="activity-icon" :class="'icon-' + item.type">
              <text>{{ item.iconText }}</text>
            </view>
            <view class="activity-content">
              <view class="activity-title">{{ item.title }}</view>
              <view class="activity-info">
                <text class="activity-status" :class="'status-' + item.statusType">{{ item.status }}</text>
                <text class="activity-time">{{ item.time }}</text>
              </view>
            </view>
          </view>
        </view>
      </view>

      <!-- 底部占位 -->
      <view class="bottom-placeholder"></view>
    </scroll-view>
  </view>
</template>

<script>
  export default {
    data() {
      return {
        userName: 'admin',
        currentDate: '',
        messageCount: 3,
        refreshing: false,
        // 数据概览（写死）
        todaySales: 12580,
        salesTrend: 15,
        todayPurchase: 8350,
        purchaseTrend: -8,
        stockWarning: 12,
        todoCount: 8,
        // 快捷菜单
        quickMenus: [
          { icon: '📦', label: '采购管理', path: '/pages/purchase/index', bgColor: '#E6F7FF' },
          { icon: '🛒', label: '销售管理', path: '/pages/sale/index', bgColor: '#F0F5FF' },
          { icon: '💰', label: 'POS收银', path: '/pages/pos/index', bgColor: '#FFF7E6' },
          { icon: '📊', label: '报表中心', path: '/pages/report/index', bgColor: '#F6FFED' },
          { icon: '📋', label: '库存管理', path: '/pages/stock/index', bgColor: '#FFF0F6' },
          { icon: '🏪', label: '商品管理', path: '/pages/goods/index', bgColor: '#F9F0FF' },
          { icon: '👥', label: '客户管理', path: '/pages/customer/index', bgColor: '#E6FFFB' },
          { icon: '⚙️', label: '系统设置', path: '/pages/setting/index', bgColor: '#FEFFE6' }
        ],
        // 业务动态（写死）
        activities: [
          { 
            type: 'purchase', 
            iconText: '📦', 
            title: '采购订单 PO202501200001', 
            status: '待审核', 
            statusType: 'pending',
            time: '2小时前',
            id: 'PO202501200001'
          },
          { 
            type: 'sale', 
            iconText: '🛒', 
            title: '销售订单 SO202501200015', 
            status: '已发货', 
            statusType: 'success',
            time: '3小时前',
            id: 'SO202501200015'
          },
          { 
            type: 'stock', 
            iconText: '⚠️', 
            title: '库存预警：iPhone 15 Pro', 
            status: '库存不足', 
            statusType: 'warning',
            time: '5小时前',
            id: 'STOCK001'
          },
          { 
            type: 'finance', 
            iconText: '💰', 
            title: '应收账款：客户A', 
            status: '已逾期', 
            statusType: 'danger',
            time: '1天前',
            id: 'FIN001'
          },
          { 
            type: 'purchase', 
            iconText: '📦', 
            title: '采购入库 PR202501190088', 
            status: '已完成', 
            statusType: 'success',
            time: '1天前',
            id: 'PR202501190088'
          }
        ]
      }
    },
    onLoad() {
      this.initPage()
    },
    methods: {
      // 初始化页面
      initPage() {
        this.updateCurrentDate()
        // 每分钟更新一次时间
        setInterval(() => {
          this.updateCurrentDate()
        }, 60000)
      },
      // 更新当前日期
      updateCurrentDate() {
        const now = new Date()
        const year = now.getFullYear()
        const month = now.getMonth() + 1
        const day = now.getDate()
        const weekDays = ['日', '一', '二', '三', '四', '五', '六']
        const weekDay = weekDays[now.getDay()]
        this.currentDate = `今天是 ${year}年${month}月${day}日 周${weekDay}`
      },
      // 下拉刷新
      onRefresh() {
        this.refreshing = true
        // 模拟刷新数据
        setTimeout(() => {
          this.refreshing = false
          this.$modal.showToast('刷新成功')
        }, 1000)
      },
      // 消息通知
      handleMessage() {
        this.$modal.showToast('消息功能开发中')
      },
      // 数据卡片点击
      handleCardClick(type) {
        const messages = {
          sales: '今日销售详情',
          purchase: '今日采购详情',
          warning: '库存预警列表',
          todo: '待办事项列表'
        }
        this.$modal.showToast(`${messages[type]}功能开发中`)
      },
      // 快捷菜单点击
      handleQuickMenu(item) {
        this.$modal.showToast(`${item.label}功能开发中`)
      },
      // 业务动态点击
      handleActivityClick(item) {
        this.$modal.showToast(`查看${item.title}详情`)
      },
      // 查看更多动态
      handleMoreActivity() {
        this.$modal.showToast('查看更多动态功能开发中')
      }
    }
  }
</script>

<style lang="scss" scoped>
  page {
    background-color: #F5F5F5;
  }

  .home-container {
    width: 100%;
    height: 100vh;
    display: flex;
    flex-direction: column;

    // 顶部导航栏
    .header-bar {
      background-color: #3C96F3;
      padding: 20rpx 30rpx;
      padding-top: calc(20rpx + env(safe-area-inset-top));
      display: flex;
      justify-content: space-between;
      align-items: center;

      .header-left {
        display: flex;
        align-items: center;

        .logo-icon {
          width: 60rpx;
          height: 60rpx;
          border-radius: 12rpx;
          margin-right: 16rpx;
        }

        .app-name {
          font-size: 36rpx;
          font-weight: bold;
          color: #FFFFFF;
        }
      }

      .header-right {
        .message-icon {
          position: relative;
          width: 60rpx;
          height: 60rpx;
          display: flex;
          align-items: center;
          justify-content: center;

          .iconfont {
            font-size: 44rpx;
            color: #FFFFFF;
          }

          .badge {
            position: absolute;
            top: 0;
            right: 0;
            background-color: #FF4D4F;
            color: #FFFFFF;
            font-size: 20rpx;
            padding: 4rpx 8rpx;
            border-radius: 20rpx;
            min-width: 32rpx;
            text-align: center;
          }
        }
      }
    }

    // 滚动内容区
    .scroll-content {
      flex: 1;
      overflow-y: auto;

      // 问候区域
      .greeting-section {
        background-color: #FFFFFF;
        padding: 30rpx;
        margin-bottom: 20rpx;

        .greeting-text {
          font-size: 36rpx;
          font-weight: bold;
          color: #333333;
          margin-bottom: 12rpx;
        }

        .date-text {
          font-size: 26rpx;
          color: #999999;
        }
      }

      // 数据概览
      .overview-section {
        padding: 0 30rpx;
        margin-bottom: 20rpx;

        .overview-row {
          display: flex;
          gap: 20rpx;
          margin-bottom: 20rpx;

          .overview-card {
            flex: 1;
            background-color: #FFFFFF;
            border-radius: 16rpx;
            padding: 30rpx;
            box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);

            .card-label {
              font-size: 26rpx;
              color: #999999;
              margin-bottom: 16rpx;
            }

            .card-value {
              font-size: 40rpx;
              font-weight: bold;
              color: #1890FF;
              margin-bottom: 12rpx;
            }

            .card-trend {
              font-size: 24rpx;

              &.trend-up {
                color: #FF4D4F;
              }

              &.trend-down {
                color: #52C41A;
              }
            }

            .card-desc {
              font-size: 24rpx;
              color: #999999;
              margin-top: 8rpx;
            }

            &.warning-card {
              .warning-value {
                color: #FF4D4F;
              }
            }

            &.todo-card {
              .todo-value {
                color: #FA8C16;
              }
            }
          }
        }
      }

      // 快捷功能
      .quick-section {
        background-color: #FFFFFF;
        padding: 30rpx;
        margin-bottom: 20rpx;

        .section-title {
          font-size: 32rpx;
          font-weight: bold;
          color: #333333;
          margin-bottom: 24rpx;
        }

        .quick-grid {
          display: grid;
          grid-template-columns: repeat(4, 1fr);
          gap: 30rpx;

          .quick-item {
            display: flex;
            flex-direction: column;
            align-items: center;

            .quick-icon {
              width: 100rpx;
              height: 100rpx;
              border-radius: 20rpx;
              display: flex;
              align-items: center;
              justify-content: center;
              margin-bottom: 12rpx;

              .icon-text {
                font-size: 48rpx;
              }
            }

            .quick-label {
              font-size: 24rpx;
              color: #666666;
              text-align: center;
            }
          }
        }
      }

      // 业务动态
      .activity-section {
        background-color: #FFFFFF;
        padding: 30rpx;
        margin-bottom: 20rpx;

        .section-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 24rpx;

          .section-title {
            font-size: 32rpx;
            font-weight: bold;
            color: #333333;
          }

          .more-btn {
            font-size: 26rpx;
            color: #1890FF;
          }
        }

        .activity-list {
          .activity-item {
            display: flex;
            padding: 24rpx 0;
            border-bottom: 1rpx solid #F0F0F0;

            &:last-child {
              border-bottom: none;
            }

            .activity-icon {
              width: 80rpx;
              height: 80rpx;
              border-radius: 40rpx;
              display: flex;
              align-items: center;
              justify-content: center;
              font-size: 40rpx;
              margin-right: 20rpx;
              flex-shrink: 0;

              &.icon-purchase {
                background-color: #E6F7FF;
              }

              &.icon-sale {
                background-color: #F0F5FF;
              }

              &.icon-stock {
                background-color: #FFF7E6;
              }

              &.icon-finance {
                background-color: #F6FFED;
              }
            }

            .activity-content {
              flex: 1;
              display: flex;
              flex-direction: column;
              justify-content: center;

              .activity-title {
                font-size: 28rpx;
                color: #333333;
                margin-bottom: 8rpx;
              }

              .activity-info {
                display: flex;
                align-items: center;
                gap: 20rpx;

                .activity-status {
                  font-size: 24rpx;
                  padding: 4rpx 12rpx;
                  border-radius: 8rpx;

                  &.status-pending {
                    color: #FA8C16;
                    background-color: #FFF7E6;
                  }

                  &.status-success {
                    color: #52C41A;
                    background-color: #F6FFED;
                  }

                  &.status-warning {
                    color: #FAAD14;
                    background-color: #FFFBE6;
                  }

                  &.status-danger {
                    color: #FF4D4F;
                    background-color: #FFF1F0;
                  }
                }

                .activity-time {
                  font-size: 24rpx;
                  color: #999999;
                }
              }
            }
          }
        }
      }

      // 底部占位
      .bottom-placeholder {
        height: 40rpx;
      }
    }
  }
</style>

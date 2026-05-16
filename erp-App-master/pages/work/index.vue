<template>
  <view class="work-container">
    <!-- 顶部标题 -->
    <view class="header-section">
      <text class="header-title">工作台</text>
      <text class="header-subtitle">快速访问业务功能</text>
    </view>

    <!-- 采购管理 -->
    <view class="module-section">
      <view class="module-header">
        <view class="header-left">
          <view class="module-icon" style="background-color: #E6F7FF;">
            <text class="icon-text">📦</text>
          </view>
          <text class="module-title">采购管理</text>
        </view>
      </view>
      <view class="module-grid">
        <view class="grid-item" v-for="(item, index) in purchaseMenus" :key="index" @click="handleMenuClick(item)">
          <view class="item-icon" :style="{color: item.color}">
            <text>{{ item.icon }}</text>
          </view>
          <text class="item-label">{{ item.label }}</text>
        </view>
      </view>
    </view>

    <!-- 销售管理 -->
    <view class="module-section">
      <view class="module-header">
        <view class="header-left">
          <view class="module-icon" style="background-color: #F0F5FF;">
            <text class="icon-text">🛒</text>
          </view>
          <text class="module-title">销售管理</text>
        </view>
      </view>
      <view class="module-grid">
        <view class="grid-item" v-for="(item, index) in saleMenus" :key="index" @click="handleMenuClick(item)">
          <view class="item-icon" :style="{color: item.color}">
            <text>{{ item.icon }}</text>
          </view>
          <text class="item-label">{{ item.label }}</text>
        </view>
      </view>
    </view>

    <!-- 零售管理 -->
    <view class="module-section">
      <view class="module-header">
        <view class="header-left">
          <view class="module-icon" style="background-color: #FFF7E6;">
            <text class="icon-text">💰</text>
          </view>
          <text class="module-title">零售管理</text>
        </view>
      </view>
      <view class="module-grid">
        <view class="grid-item" v-for="(item, index) in posMenus" :key="index" @click="handleMenuClick(item)">
          <view class="item-icon" :style="{color: item.color}">
            <text>{{ item.icon }}</text>
          </view>
          <text class="item-label">{{ item.label }}</text>
        </view>
      </view>
    </view>

    <!-- 库存管理 -->
    <view class="module-section">
      <view class="module-header">
        <view class="header-left">
          <view class="module-icon" style="background-color: #FFF0F6;">
            <text class="icon-text">📋</text>
          </view>
          <text class="module-title">库存管理</text>
        </view>
      </view>
      <view class="module-grid">
        <view class="grid-item" v-for="(item, index) in stockMenus" :key="index" @click="handleMenuClick(item)">
          <view class="item-icon" :style="{color: item.color}">
            <text>{{ item.icon }}</text>
          </view>
          <text class="item-label">{{ item.label }}</text>
        </view>
      </view>
    </view>

    <!-- 财务管理 -->
    <view class="module-section">
      <view class="module-header">
        <view class="header-left">
          <view class="module-icon" style="background-color: #F6FFED;">
            <text class="icon-text">💵</text>
          </view>
          <text class="module-title">财务管理</text>
        </view>
      </view>
      <view class="module-grid">
        <view class="grid-item" v-for="(item, index) in financeMenus" :key="index" @click="handleMenuClick(item)">
          <view class="item-icon" :style="{color: item.color}">
            <text>{{ item.icon }}</text>
          </view>
          <text class="item-label">{{ item.label }}</text>
        </view>
      </view>
    </view>

    <!-- 底部占位 -->
    <view class="bottom-placeholder"></view>
  </view>
</template>

<script>
  export default {
    data() {
      return {
        // 采购管理菜单
        purchaseMenus: [
          { icon: '📝', label: '采购申请', path: '/pages/purchase/request/index', color: '#1890FF' },
          { icon: '📄', label: '采购订单', path: '/pages/purchase/order/index', color: '#1890FF' },
          { icon: '📥', label: '采购入库', path: '/pages/purchase/receipt/index', color: '#52C41A' },
          { icon: '↩️', label: '采购退货', path: '/pages/purchase/return/index', color: '#FF4D4F' }
        ],
        // 销售管理菜单
        saleMenus: [
          { icon: '💬', label: '销售报价', path: '/pages/sale/quotation', color: '#1890FF' },
          { icon: '📋', label: '销售订单', path: '/pages/sale/order', color: '#1890FF' },
          { icon: '📤', label: '销售发货', path: '/pages/sale/delivery', color: '#52C41A' },
          { icon: '↪️', label: '销售退货', path: '/pages/sale/return', color: '#FF4D4F' }
        ],
        // 零售管理菜单
        posMenus: [
          { icon: '🛒', label: 'POS收银', path: '/pages/pos/cashier', color: '#1890FF' },
          { icon: '🔙', label: '零售退货', path: '/pages/pos/return', color: '#FF4D4F' },
          { icon: '🔄', label: '交班管理', path: '/pages/pos/shift', color: '#FA8C16' },
          { icon: '📊', label: '零售报表', path: '/pages/pos/report', color: '#722ED1' }
        ],
        // 库存管理菜单
        stockMenus: [
          { icon: '🔍', label: '库存查询', path: '/pages/stock/index', color: '#1890FF' },
          { icon: '📦', label: '库存盘点', path: '/pages/stock/check', color: '#FA8C16' },
          { icon: '🔄', label: '库存调拨', path: '/pages/stock/transfer', color: '#52C41A' },
          { icon: '⚠️', label: '库存预警', path: '/pages/stock/warning', color: '#FF4D4F' }
        ],
        // 财务管理菜单
        financeMenus: [
          { icon: '💸', label: '应付账款', path: '/pages/finance/payable', color: '#FF4D4F' },
          { icon: '💰', label: '应收账款', path: '/pages/finance/receivable', color: '#52C41A' },
          { icon: '💳', label: '费用管理', path: '/pages/finance/expense', color: '#FA8C16' },
          { icon: '📈', label: '财务报表', path: '/pages/finance/report', color: '#1890FF' }
        ]
      }
    },
    methods: {
      // 菜单点击
      handleMenuClick(item) {
        // 采购管理和库存管理模块已开发，可以跳转
        if (item.path && (item.path.startsWith('/pages/purchase/') || item.path.startsWith('/pages/stock/'))) {
          uni.navigateTo({
            url: item.path
          })
        } else {
          this.$modal.showToast(`${item.label}功能开发中`)
        }
      }
    }
  }
</script>


<style lang="scss" scoped>
  page {
    background-color: #F5F5F5;
  }

  .work-container {
    min-height: 100vh;
    padding-bottom: 40rpx;

    // 顶部标题区
    .header-section {
      background-color: #3C96F3;
      padding: 40rpx 30rpx 60rpx 30rpx;

      .header-title {
        font-size: 44rpx;
        font-weight: bold;
        color: #FFFFFF;
        display: block;
        margin-bottom: 12rpx;
      }

      .header-subtitle {
        font-size: 26rpx;
        color: rgba(255, 255, 255, 0.8);
        display: block;
      }
    }

    // 模块区域
    .module-section {
      background-color: #FFFFFF;
      margin: -40rpx 30rpx 20rpx 30rpx;
      border-radius: 16rpx;
      padding: 30rpx;
      box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);

      &:first-of-type {
        margin-top: -40rpx;
      }

      // 模块头部
      .module-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 24rpx;

        .header-left {
          display: flex;
          align-items: center;

          .module-icon {
            width: 60rpx;
            height: 60rpx;
            border-radius: 12rpx;
            display: flex;
            align-items: center;
            justify-content: center;
            margin-right: 16rpx;

            .icon-text {
              font-size: 36rpx;
            }
          }

          .module-title {
            font-size: 32rpx;
            font-weight: bold;
            color: #333333;
          }
        }
      }

      // 模块网格
      .module-grid {
        display: grid;
        grid-template-columns: repeat(4, 1fr);
        gap: 30rpx;

        .grid-item {
          display: flex;
          flex-direction: column;
          align-items: center;
          padding: 20rpx 0;

          .item-icon {
            font-size: 48rpx;
            margin-bottom: 12rpx;
          }

          .item-label {
            font-size: 24rpx;
            color: #666666;
            text-align: center;
          }
        }
      }
    }

    // 底部占位
    .bottom-placeholder {
      height: 40rpx;
    }
  }
</style>

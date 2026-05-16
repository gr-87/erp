<template>
  <view class="about-container">
    <view class="header-section">
      <image class="logo-img" src="/static/image.png" mode="aspectFit"></image>
      <view class="app-name">智慧ERP系统</view>
      <view class="app-version">v{{version}}</view>
    </view>

    <view class="info-section">
      <view class="info-card">
        <view class="info-item">
          <view class="info-label">系统版本</view>
          <view class="info-value">v{{version}}</view>
        </view>
        <view class="info-item">
          <view class="info-label">发布日期</view>
          <view class="info-value">2025-01-15</view>
        </view>
        <view class="info-item">
          <view class="info-label">技术支持</view>
          <view class="info-value">support@erp.com</view>
        </view>
        <view class="info-item">
          <view class="info-label">服务热线</view>
          <view class="info-value">400-999-9999</view>
        </view>
      </view>
    </view>

    <view class="desc-section">
      <view class="desc-title">系统简介</view>
      <view class="desc-text">
        智慧ERP系统是一款专业的企业资源管理平台，集成了采购、销售、库存、财务等核心业务模块，帮助企业实现数字化转型，提升管理效率。
      </view>
    </view>

    <view class="copyright">
      <view>Copyright © 2025 ERP System</view>
      <view>All Rights Reserved.</view>
    </view>
  </view>
</template>

<script>
  export default {
    data() {
      return {
        url: getApp().globalData.config.appInfo.site_url,
        version: getApp().globalData.config.appInfo.version
      }
    }
  }
</script>

<style lang="scss" scoped>
  page {
    background-color: #F5F5F5;
  }

  .about-container {
    min-height: 100vh;
    padding-bottom: 40rpx;

    .header-section {
      background-color: #FFFFFF;
      padding: 60rpx 0;
      text-align: center;

      .logo-img {
        width: 160rpx;
        height: 160rpx;
        border-radius: 32rpx;
      }

      .app-name {
        font-size: 40rpx;
        font-weight: bold;
        color: #333333;
        margin-top: 30rpx;
      }

      .app-version {
        font-size: 28rpx;
        color: #999999;
        margin-top: 16rpx;
      }
    }

    .info-section {
      margin: 20rpx 30rpx;

      .info-card {
        background-color: #FFFFFF;
        border-radius: 16rpx;
        overflow: hidden;

        .info-item {
          display: flex;
          justify-content: space-between;
          align-items: center;
          padding: 30rpx;
          position: relative;

          &:not(:last-child)::after {
            content: '';
            position: absolute;
            left: 30rpx;
            right: 30rpx;
            bottom: 0;
            height: 1rpx;
            background-color: #F0F0F0;
          }

          .info-label {
            font-size: 30rpx;
            color: #666666;
          }

          .info-value {
            font-size: 28rpx;
            color: #1890FF;
          }
        }
      }
    }

    .desc-section {
      margin: 20rpx 30rpx;
      background-color: #FFFFFF;
      border-radius: 16rpx;
      padding: 30rpx;

      .desc-title {
        font-size: 32rpx;
        font-weight: bold;
        color: #333333;
        margin-bottom: 20rpx;
      }

      .desc-text {
        font-size: 28rpx;
        color: #666666;
        line-height: 48rpx;
        text-align: justify;
      }
    }

    .copyright {
      margin-top: 60rpx;
      text-align: center;
      font-size: 24rpx;
      color: #999999;
      line-height: 40rpx;
    }
  }
</style>

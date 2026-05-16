<template>
  <view class="mine-container" :style="{height: `${windowHeight}px`}">
    <!-- 顶部用户信息区 -->
    <view class="header-section">
      <view class="user-info-box">
        <view class="user-left" @click="handleToInfo">
          <view v-if="!avatar" class="avatar-box">
            <view class="iconfont icon-people avatar-icon"></view>
          </view>
          <image v-if="avatar" @click.stop="handleToAvatar" :src="avatar" class="avatar-img" mode="aspectFill"></image>
          <view class="user-text">
            <view v-if="!name" @click.stop="handleToLogin" class="login-tip">点击登录</view>
            <view v-if="name" class="user-name">{{ name }}</view>
            <view v-if="name" class="user-role">销售部 - 经理</view>
          </view>
        </view>
        <view @click="handleToInfo" class="info-btn">
          <text class="info-text">个人信息</text>
          <view class="iconfont icon-right"></view>
        </view>
      </view>
    </view>

    <!-- 数据统计卡片区 -->
    <view class="statistics-section">
      <view class="stat-card" @click="handleTodo">
        <view class="stat-icon">📊</view>
        <view class="stat-number">5</view>
        <view class="stat-label">待办</view>
      </view>
      <view class="stat-card" @click="handleOrders">
        <view class="stat-icon">📦</view>
        <view class="stat-number">8</view>
        <view class="stat-label">订单</view>
      </view>
      <view class="stat-card" @click="handleReports">
        <view class="stat-icon">💰</view>
        <view class="stat-number">15</view>
        <view class="stat-label">报表</view>
      </view>
      <view class="stat-card" @click="handleMessages">
        <view class="stat-icon">📋</view>
        <view class="stat-number">3</view>
        <view class="stat-label">消息</view>
      </view>
    </view>

    <!-- 个人中心 -->
    <view class="menu-section">
      <view class="section-title">个人中心</view>
      <view class="menu-card">
        <view class="menu-item" @click="handleToEditInfo">
          <view class="menu-left">
            <view class="iconfont icon-user menu-icon" style="color: #1890FF;"></view>
            <text class="menu-text">编辑资料</text>
          </view>
          <view class="iconfont icon-right arrow-icon"></view>
        </view>
        <view class="menu-item" @click="handleToPwd">
          <view class="menu-left">
            <view class="iconfont icon-password menu-icon" style="color: #52C41A;"></view>
            <text class="menu-text">修改密码</text>
          </view>
          <view class="iconfont icon-right arrow-icon"></view>
        </view>
        <view class="menu-item" @click="handleQrCode">
          <view class="menu-left">
            <view class="iconfont icon-code menu-icon" style="color: #FA8C16;"></view>
            <text class="menu-text">我的二维码</text>
          </view>
          <view class="iconfont icon-right arrow-icon"></view>
        </view>
      </view>
    </view>

    <!-- 系统设置 -->
    <view class="menu-section">
      <view class="section-title">系统设置</view>
      <view class="menu-card">
        <view class="menu-item" @click="handleToSetting">
          <view class="menu-left">
            <view class="iconfont icon-setting menu-icon" style="color: #1890FF;"></view>
            <text class="menu-text">应用设置</text>
          </view>
          <view class="iconfont icon-right arrow-icon"></view>
        </view>
        <view class="menu-item" @click="handleAbout">
          <view class="menu-left">
            <view class="iconfont icon-info menu-icon" style="color: #722ED1;"></view>
            <text class="menu-text">关于系统</text>
          </view>
          <view class="iconfont icon-right arrow-icon"></view>
        </view>
      </view>
    </view>

    <!-- 退出登录 -->
    <view class="logout-section">
      <view class="logout-btn" @click="handleLogout">
        <text class="logout-text">退出登录</text>
      </view>
    </view>
  </view>
</template>

<script>
  export default {
    data() {
      return {
        name: this.$store.state.user.name
      }
    },
    computed: {
      avatar() {
        return this.$store.state.user.avatar
      },
      windowHeight() {
        return uni.getSystemInfoSync().windowHeight - 50
      }
    },
    methods: {
      // 查看个人信息
      handleToInfo() {
        this.$tab.navigateTo('/pages/mine/info/index')
      },
      // 编辑资料
      handleToEditInfo() {
        this.$tab.navigateTo('/pages/mine/info/edit')
      },
      // 修改密码
      handleToPwd() {
        this.$tab.navigateTo('/pages/mine/pwd/index')
      },
      // 应用设置
      handleToSetting() {
        this.$tab.navigateTo('/pages/mine/setting/index')
      },
      // 跳转登录
      handleToLogin() {
        this.$tab.reLaunch('/pages/login')
      },
      // 修改头像
      handleToAvatar() {
        this.$tab.navigateTo('/pages/mine/avatar/index')
      },
      // 关于系统
      handleAbout() {
        this.$tab.navigateTo('/pages/mine/about/index')
      },
      // 我的二维码
      handleQrCode() {
        this.$modal.showToast('功能开发中，敬请期待')
      },
      // 待办事项
      handleTodo() {
        this.$modal.showToast('功能开发中，敬请期待')
      },
      // 我的订单
      handleOrders() {
        this.$modal.showToast('功能开发中，敬请期待')
      },
      // 我的报表
      handleReports() {
        this.$modal.showToast('功能开发中，敬请期待')
      },
      // 消息中心
      handleMessages() {
        this.$modal.showToast('功能开发中，敬请期待')
      },
      // 退出登录
      handleLogout() {
        this.$modal.confirm('确定要退出登录吗？').then(() => {
          this.$store.dispatch('LogOut').then(() => {
            this.$tab.reLaunch('/pages/login')
          })
        })
      }
    }
  }
</script>

<style lang="scss" scoped>
  page {
    background-color: #F5F5F5;
  }

  .mine-container {
    width: 100%;
    height: 100%;

    // 顶部用户信息区
    .header-section {
      background-color: #3C96F3;
      padding: 30rpx 30rpx 80rpx 30rpx;

      .user-info-box {
        display: flex;
        justify-content: space-between;
        align-items: center;

        .user-left {
          display: flex;
          align-items: center;

          .avatar-box {
            width: 120rpx;
            height: 120rpx;
            border-radius: 60rpx;
            background-color: #FFFFFF;
            display: flex;
            align-items: center;
            justify-content: center;

            .avatar-icon {
              font-size: 60rpx;
              color: #999999;
            }
          }

          .avatar-img {
            width: 120rpx;
            height: 120rpx;
            border-radius: 60rpx;
            border: 4rpx solid #FFFFFF;
          }

          .user-text {
            margin-left: 20rpx;

            .login-tip {
              font-size: 32rpx;
              color: #FFFFFF;
            }

            .user-name {
              font-size: 36rpx;
              color: #FFFFFF;
              font-weight: bold;
              margin-bottom: 8rpx;
            }

            .user-role {
              font-size: 24rpx;
              color: rgba(255, 255, 255, 0.8);
            }
          }
        }

        .info-btn {
          display: flex;
          align-items: center;
          color: #FFFFFF;

          .info-text {
            font-size: 28rpx;
            margin-right: 8rpx;
          }

          .iconfont {
            font-size: 28rpx;
          }
        }
      }
    }

    // 数据统计卡片区
    .statistics-section {
      display: flex;
      background-color: #FFFFFF;
      margin: -50rpx 30rpx 20rpx 30rpx;
      border-radius: 16rpx;
      padding: 30rpx 0;
      box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);

      .stat-card {
        flex: 1;
        text-align: center;
        position: relative;

        &:not(:last-child)::after {
          content: '';
          position: absolute;
          right: 0;
          top: 50%;
          transform: translateY(-50%);
          width: 1rpx;
          height: 60rpx;
          background-color: #E8E8E8;
        }

        .stat-icon {
          font-size: 48rpx;
          margin-bottom: 8rpx;
        }

        .stat-number {
          font-size: 40rpx;
          font-weight: bold;
          color: #1890FF;
          margin-bottom: 4rpx;
        }

        .stat-label {
          font-size: 24rpx;
          color: #999999;
        }
      }
    }

    // 菜单区域
    .menu-section {
      margin: 0 30rpx 20rpx 30rpx;

      .section-title {
        font-size: 28rpx;
        color: #666666;
        margin-bottom: 16rpx;
        padding-left: 8rpx;
      }

      .menu-card {
        background-color: #FFFFFF;
        border-radius: 16rpx;
        overflow: hidden;

        .menu-item {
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

          .menu-left {
            display: flex;
            align-items: center;

            .menu-icon {
              font-size: 36rpx;
              margin-right: 20rpx;
            }

            .menu-text {
              font-size: 30rpx;
              color: #333333;
            }
          }

          .arrow-icon {
            font-size: 28rpx;
            color: #CCCCCC;
          }
        }
      }
    }

    // 退出登录
    .logout-section {
      margin: 40rpx 30rpx;

      .logout-btn {
        background-color: #FFFFFF;
        border-radius: 16rpx;
        padding: 30rpx;
        text-align: center;

        .logout-text {
          font-size: 32rpx;
          color: #1890FF;
        }
      }
    }
  }
</style>

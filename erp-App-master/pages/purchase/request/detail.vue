<template>
  <view class="detail-container">
    <scroll-view class="detail-scroll" scroll-y>
      <!-- 基本信息 -->
      <view class="info-card">
        <view class="card-header">
          <text class="header-title">基本信息</text>
          <view :class="['status-badge', getStatusClass(detail.status)]">
            {{ detail.statusName }}
          </view>
        </view>
        <view class="card-body">
          <view class="info-row">
            <text class="label">申请单号</text>
            <text class="value">{{ detail.requestNo }}</text>
          </view>
          <view class="info-row">
            <text class="label">申请日期</text>
            <text class="value">{{ detail.requestDate }}</text>
          </view>
          <view class="info-row">
            <text class="label">期望日期</text>
            <text class="value">{{ detail.expectDate || '-' }}</text>
          </view>
          <view class="info-row">
            <text class="label">申请人</text>
            <text class="value">{{ detail.applicantName || '-' }}</text>
          </view>
          <view class="info-row">
            <text class="label">申请部门</text>
            <text class="value">{{ detail.deptName || '-' }}</text>
          </view>
          <view class="info-row" v-if="detail.auditUserId">
            <text class="label">审核人</text>
            <text class="value">{{ detail.auditUserName || '-' }}</text>
          </view>
          <view class="info-row" v-if="detail.auditTime">
            <text class="label">审核时间</text>
            <text class="value">{{ detail.auditTime }}</text>
          </view>
          <view class="info-row" v-if="detail.auditRemark">
            <text class="label">审核备注</text>
            <text class="value remark">{{ detail.auditRemark }}</text>
          </view>
          <view class="info-row" v-if="detail.remark">
            <text class="label">备注</text>
            <text class="value remark">{{ detail.remark }}</text>
          </view>
        </view>
      </view>

      <!-- 商品明细 -->
      <view class="info-card">
        <view class="card-header">
          <text class="header-title">商品明细</text>
          <text class="item-count">共{{ detail.items ? detail.items.length : 0 }}项</text>
        </view>
        <view class="goods-list">
          <view class="goods-item" v-for="(item, index) in detail.items" :key="index">
            <view class="item-header">
              <text class="goods-name">{{ item.goodsName }}</text>
              <text class="item-amount">¥{{ item.amount || 0 }}</text>
            </view>
            <view class="item-info">
              <text class="info-text">编码：{{ item.goodsCode }}</text>
              <text class="info-text">规格：{{ item.spec || '-' }}</text>
            </view>
            <view class="item-footer">
              <text class="qty-text">数量：{{ item.requestQty }} {{ item.unitName }}</text>
              <text class="price-text">单价：¥{{ item.referencePrice || 0 }}</text>
            </view>
            <view v-if="item.remark" class="item-remark">
              <text>备注：{{ item.remark }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 汇总信息 -->
      <view class="info-card">
        <view class="summary-row">
          <text class="summary-label">合计金额</text>
          <text class="summary-value">¥{{ detail.totalAmount || 0 }}</text>
        </view>
      </view>

      <!-- 底部占位 -->
      <view class="bottom-placeholder"></view>
    </scroll-view>

    <!-- 底部操作栏 -->
    <view class="action-bar" v-if="showActions">
      <button 
        v-if="detail.status === 0" 
        class="btn-edit" 
        @click="handleEdit"
      >
        编辑
      </button>
      <button 
        v-if="detail.status === 0" 
        class="btn-submit" 
        type="primary"
        @click="handleSubmit"
      >
        提交审核
      </button>
      <button 
        v-if="detail.status === 1" 
        class="btn-audit" 
        type="warn"
        @click="handleAudit"
      >
        审核
      </button>
      <button 
        v-if="detail.status === 2" 
        class="btn-convert" 
        type="primary"
        @click="handleConvert"
      >
        转采购订单
      </button>
      <button 
        v-if="detail.status === 0" 
        class="btn-delete" 
        @click="handleDelete"
      >
        删除
      </button>
    </view>
  </view>
</template>

<script>
import { getRequest, submitRequest, deleteRequest } from '@/api/purchase/request'

export default {
  data() {
    return {
      id: null,
      detail: {
        items: []
      },
      loading: false
    }
  },
  computed: {
    showActions() {
      return this.detail.status !== undefined && this.detail.status !== 4
    }
  },
  onLoad(options) {
    if (options.id) {
      this.id = options.id
      this.getDetail()
    }
  },
  methods: {
    // 获取详情
    async getDetail() {
      if (this.loading) return
      this.loading = true
      
      try {
        const res = await getRequest(this.id)
        this.detail = res.data || {}
      } catch (error) {
        this.$modal.showToast('加载失败')
      } finally {
        this.loading = false
      }
    },
    
    // 编辑
    handleEdit() {
      uni.navigateTo({
        url: `/pages/purchase/request/form?id=${this.id}`
      })
    },
    
    // 提交
    async handleSubmit() {
      const confirm = await this.$modal.confirm('确认提交该采购申请吗？')
      if (!confirm) return
      
      try {
        await submitRequest(this.id)
        this.$modal.showToast('提交成功')
        this.getDetail()
      } catch (error) {
        this.$modal.showToast('提交失败')
      }
    },
    
    // 审核
    handleAudit() {
      uni.navigateTo({
        url: `/pages/purchase/request/audit?id=${this.id}`
      })
    },
    
    // 转订单
    handleConvert() {
      uni.navigateTo({
        url: `/pages/purchase/request/convert?id=${this.id}`
      })
    },
    
    // 删除
    async handleDelete() {
      const confirm = await this.$modal.confirm('确认删除该采购申请吗？')
      if (!confirm) return
      
      try {
        await deleteRequest(this.id)
        this.$modal.showToast('删除成功')
        setTimeout(() => {
          uni.navigateBack()
        }, 1500)
      } catch (error) {
        this.$modal.showToast('删除失败')
      }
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
.detail-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #F5F5F5;
}

.detail-scroll {
  flex: 1;
  padding: 20rpx 30rpx;
}

// 信息卡片
.info-card {
  background-color: #FFFFFF;
  border-radius: 16rpx;
  margin-bottom: 20rpx;
  overflow: hidden;
  
  .card-header {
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
    
    .item-count {
      font-size: 24rpx;
      color: #999999;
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
  
  .card-body {
    padding: 30rpx;
    
    .info-row {
      display: flex;
      margin-bottom: 24rpx;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .label {
        width: 160rpx;
        font-size: 28rpx;
        color: #999999;
      }
      
      .value {
        flex: 1;
        font-size: 28rpx;
        color: #333333;
        
        &.remark {
          color: #666666;
          line-height: 1.6;
        }
      }
    }
  }
}

// 商品列表
.goods-list {
  .goods-item {
    padding: 30rpx;
    border-bottom: 1rpx solid #F0F0F0;
    
    &:last-child {
      border-bottom: none;
    }
    
    .item-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 16rpx;
      
      .goods-name {
        flex: 1;
        font-size: 30rpx;
        font-weight: bold;
        color: #333333;
        margin-right: 20rpx;
      }
      
      .item-amount {
        font-size: 32rpx;
        font-weight: bold;
        color: #FF4D4F;
      }
    }
    
    .item-info {
      display: flex;
      flex-wrap: wrap;
      gap: 20rpx;
      margin-bottom: 12rpx;
      
      .info-text {
        font-size: 24rpx;
        color: #999999;
      }
    }
    
    .item-footer {
      display: flex;
      justify-content: space-between;
      
      .qty-text,
      .price-text {
        font-size: 26rpx;
        color: #666666;
      }
    }
    
    .item-remark {
      margin-top: 12rpx;
      padding: 16rpx;
      background-color: #F5F5F5;
      border-radius: 8rpx;
      
      text {
        font-size: 24rpx;
        color: #666666;
        line-height: 1.6;
      }
    }
  }
}

// 汇总信息
.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 30rpx;
  
  .summary-label {
    font-size: 30rpx;
    font-weight: bold;
    color: #333333;
  }
  
  .summary-value {
    font-size: 36rpx;
    font-weight: bold;
    color: #FF4D4F;
  }
}

// 底部占位
.bottom-placeholder {
  height: 120rpx;
}

// 底部操作栏
.action-bar {
  display: flex;
  gap: 20rpx;
  padding: 20rpx 30rpx;
  background-color: #FFFFFF;
  border-top: 1rpx solid #F0F0F0;
  box-shadow: 0 -4rpx 12rpx rgba(0, 0, 0, 0.05);
  
  button {
    flex: 1;
    height: 80rpx;
    line-height: 80rpx;
    font-size: 28rpx;
    border-radius: 8rpx;
    
    &.btn-edit {
      background-color: #FFFFFF;
      color: #1890FF;
      border: 1rpx solid #1890FF;
    }
    
    &.btn-delete {
      background-color: #FFFFFF;
      color: #FF4D4F;
      border: 1rpx solid #FF4D4F;
    }
  }
}
</style>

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
            <text class="label">订单号</text>
            <text class="value">{{ detail.orderNo }}</text>
          </view>
          <view class="info-row">
            <text class="label">供应商</text>
            <text class="value">{{ detail.supplierName }}</text>
          </view>
          <view class="info-row">
            <text class="label">订单日期</text>
            <text class="value">{{ detail.orderDate }}</text>
          </view>
          <view class="info-row">
            <text class="label">预计到货</text>
            <text class="value">{{ detail.expectDate || '-' }}</text>
          </view>
          <view class="info-row">
            <text class="label">收货仓库</text>
            <text class="value">{{ detail.warehouseName || '-' }}</text>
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
              <text class="qty-text">订购：{{ item.orderQty }} {{ item.unitName }}</text>
              <text class="qty-text">已入库：{{ item.receivedQty || 0 }}</text>
              <text class="price-text">单价：¥{{ item.price || 0 }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 汇总信息 -->
      <view class="info-card">
        <view class="summary-row">
          <text class="summary-label">总数量</text>
          <text class="summary-value">{{ detail.totalQty || 0 }}</text>
        </view>
        <view class="summary-row">
          <text class="summary-label">总金额</text>
          <text class="summary-value">¥{{ detail.totalAmount || 0 }}</text>
        </view>
        <view class="summary-row">
          <text class="summary-label">优惠金额</text>
          <text class="summary-value">¥{{ detail.discountAmount || 0 }}</text>
        </view>
        <view class="summary-row highlight">
          <text class="summary-label">应付金额</text>
          <text class="summary-value">¥{{ detail.payableAmount || 0 }}</text>
        </view>
      </view>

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
        v-if="detail.status === 2 || detail.status === 3" 
        class="btn-receipt" 
        type="primary"
        @click="handleReceipt"
      >
        采购入库
      </button>
    </view>
  </view>
</template>

<script>
import { getOrder, submitOrder } from '@/api/purchase/order'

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
      return this.detail.status !== undefined && this.detail.status !== 4 && this.detail.status !== 5
    }
  },
  onLoad(options) {
    if (options.id) {
      this.id = options.id
      this.getDetail()
    }
  },
  methods: {
    async getDetail() {
      if (this.loading) return
      this.loading = true
      
      try {
        const res = await getOrder(this.id)
        this.detail = res.data || {}
      } catch (error) {
        this.$modal.showToast('加载失败')
      } finally {
        this.loading = false
      }
    },
    
    handleEdit() {
      uni.navigateTo({
        url: `/pages/purchase/order/form?id=${this.id}`
      })
    },
    
    async handleSubmit() {
      const confirm = await this.$modal.confirm('确认提交该采购订单吗？')
      if (!confirm) return
      
      try {
        await submitOrder(this.id)
        this.$modal.showToast('提交成功')
        this.getDetail()
      } catch (error) {
        this.$modal.showToast('提交失败')
      }
    },
    
    handleReceipt() {
      uni.navigateTo({
        url: `/pages/purchase/receipt/form?orderId=${this.id}`
      })
    },
    
    getStatusClass(status) {
      const classMap = {
        0: 'status-draft',
        1: 'status-pending',
        2: 'status-approved',
        3: 'status-partial',
        4: 'status-completed',
        5: 'status-closed'
      }
      return classMap[status] || ''
    }
  }
}
</script>

<style lang="scss" scoped>
@import '../request/detail.scss';

.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx 30rpx;
  border-bottom: 1rpx solid #F0F0F0;
  
  &:last-child {
    border-bottom: none;
  }
  
  &.highlight {
    background-color: #FFF7E6;
    
    .summary-label,
    .summary-value {
      font-size: 32rpx;
      font-weight: bold;
    }
  }
  
  .summary-label {
    font-size: 28rpx;
    color: #333333;
  }
  
  .summary-value {
    font-size: 30rpx;
    font-weight: bold;
    color: #FF4D4F;
  }
}

.btn-receipt {
  background-color: #52C41A;
}
</style>

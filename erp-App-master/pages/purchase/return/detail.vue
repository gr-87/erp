<template>
  <view class="detail-container">
    <scroll-view class="detail-scroll" scroll-y>
      <!-- 基本信息 -->
      <view class="info-card">
        <view class="card-header">
          <text class="header-title">基本信息</text>
          <view :class="['status-badge', detail.status === 0 ? 'status-draft' : 'status-approved']">
            {{ detail.statusName }}
          </view>
        </view>
        <view class="card-body">
          <view class="info-row">
            <text class="label">退货单号</text>
            <text class="value">{{ detail.returnNo }}</text>
          </view>
          <view class="info-row">
            <text class="label">供应商</text>
            <text class="value">{{ detail.supplierName }}</text>
          </view>
          <view class="info-row">
            <text class="label">退货仓库</text>
            <text class="value">{{ detail.warehouseName }}</text>
          </view>
          <view class="info-row">
            <text class="label">退货日期</text>
            <text class="value">{{ detail.returnDate }}</text>
          </view>
          <view class="info-row">
            <text class="label">退货原因</text>
            <text class="value remark">{{ detail.returnReason || '-' }}</text>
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
              <text class="qty-text">退货：{{ item.returnQty }} {{ item.unitName }}</text>
              <text class="price-text">单价：¥{{ item.price || 0 }}</text>
            </view>
            <view v-if="item.returnReason" class="item-remark">
              <text>退货原因：{{ item.returnReason }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 汇总信息 -->
      <view class="info-card">
        <view class="summary-row">
          <text class="summary-label">退货数量</text>
          <text class="summary-value">{{ detail.totalQty || 0 }}</text>
        </view>
        <view class="summary-row highlight">
          <text class="summary-label">退货金额</text>
          <text class="summary-value">¥{{ detail.totalAmount || 0 }}</text>
        </view>
      </view>

      <view class="bottom-placeholder"></view>
    </scroll-view>

    <!-- 底部操作栏 -->
    <view class="action-bar" v-if="detail.status === 0">
      <button class="btn-delete" @click="handleDelete">
        删除
      </button>
      <button class="btn-confirm" type="warn" @click="handleConfirm">
        确认退货
      </button>
    </view>
  </view>
</template>

<script>
import { getReturn, confirmReturn, deleteReturn } from '@/api/purchase/return'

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
        const res = await getReturn(this.id)
        this.detail = res.data || {}
      } catch (error) {
        this.$modal.showToast('加载失败')
      } finally {
        this.loading = false
      }
    },
    
    async handleConfirm() {
      const confirm = await this.$modal.confirm('确认退货后将减少库存，是否继续？')
      if (!confirm) return
      
      try {
        await confirmReturn(this.id)
        this.$modal.showToast('确认成功')
        this.getDetail()
      } catch (error) {
        this.$modal.showToast('确认失败')
      }
    },
    
    async handleDelete() {
      const confirm = await this.$modal.confirm('确认删除该退货单吗？')
      if (!confirm) return
      
      try {
        await deleteReturn(this.id)
        this.$modal.showToast('删除成功')
        setTimeout(() => {
          uni.navigateBack()
        }, 1500)
      } catch (error) {
        this.$modal.showToast('删除失败')
      }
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

.btn-confirm {
  background-color: #FF4D4F;
}
</style>

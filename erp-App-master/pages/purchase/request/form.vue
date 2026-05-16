<template>
  <view class="form-container">
    <scroll-view class="form-scroll" scroll-y>
      <!-- 基本信息 -->
      <view class="form-section">
        <view class="section-title">基本信息</view>
        <view class="form-item required">
          <text class="item-label">申请日期</text>
          <picker mode="date" :value="formData.requestDate" @change="onRequestDateChange">
            <view class="picker-input">
              <text :class="{ placeholder: !formData.requestDate }">
                {{ formData.requestDate || '请选择申请日期' }}
              </text>
              <text class="iconfont icon-arrow-right"></text>
            </view>
          </picker>
        </view>
        <view class="form-item">
          <text class="item-label">期望日期</text>
          <picker mode="date" :value="formData.expectDate" @change="onExpectDateChange">
            <view class="picker-input">
              <text :class="{ placeholder: !formData.expectDate }">
                {{ formData.expectDate || '请选择期望到货日期' }}
              </text>
              <text class="iconfont icon-arrow-right"></text>
            </view>
          </picker>
        </view>
        <view class="form-item">
          <text class="item-label">备注</text>
          <textarea 
            v-model="formData.remark" 
            class="textarea-input" 
            placeholder="请输入备注信息"
            maxlength="200"
          />
        </view>
      </view>

      <!-- 商品明细 -->
      <view class="form-section">
        <view class="section-header">
          <text class="section-title">商品明细</text>
          <button class="btn-add-item" size="mini" type="primary" @click="handleAddGoods">
            <text class="iconfont icon-add"></text> 添加商品
          </button>
        </view>
        
        <view v-if="formData.items.length === 0" class="empty-goods">
          <text class="empty-icon">📦</text>
          <text class="empty-text">暂无商品，请点击上方按钮添加</text>
        </view>

        <view v-else class="goods-list">
          <view class="goods-item" v-for="(item, index) in formData.items" :key="index">
            <view class="item-header">
              <text class="goods-name">{{ item.goodsName || '未选择商品' }}</text>
              <text class="btn-remove" @click="handleRemoveGoods(index)">
                <text class="iconfont icon-delete"></text>
              </text>
            </view>
            
            <view class="item-body">
              <view class="form-row">
                <view class="form-col">
                  <text class="col-label">商品 *</text>
                  <picker 
                    mode="selector" 
                    :range="goodsList" 
                    range-key="goodsName"
                    :value="item.goodsIndex"
                    @change="e => handleGoodsChange(index, e)"
                  >
                    <view class="col-value">
                      <text :class="{ placeholder: !item.goodsName }">
                        {{ item.goodsName || '请选择商品' }}
                      </text>
                      <text class="iconfont icon-arrow-right"></text>
                    </view>
                  </picker>
                </view>
              </view>
              
              <view class="form-row">
                <view class="form-col">
                  <text class="col-label">申请数量 *</text>
                  <view class="input-group">
                    <input 
                      v-model="item.requestQty" 
                      class="col-input" 
                      type="number"
                      placeholder="请输入数量"
                      @blur="handleQtyChange(index)"
                    />
                    <text class="col-unit">{{ item.unitName || '' }}</text>
                  </view>
                </view>
                <view class="form-col">
                  <text class="col-label">参考单价</text>
                  <view class="input-group">
                    <input 
                      v-model="item.referencePrice" 
                      class="col-input" 
                      type="number"
                      placeholder="请输入单价"
                      @blur="handlePriceChange(index)"
                    />
                    <text class="col-unit">元</text>
                  </view>
                </view>
              </view>
              
              <view class="form-row">
                <view class="form-col full">
                  <text class="col-label">小计</text>
                  <text class="col-amount">¥{{ item.amount || 0 }}</text>
                </view>
              </view>
              
              <view class="form-row" v-if="item.goodsCode">
                <view class="form-col full">
                  <text class="info-text">编码：{{ item.goodsCode }}</text>
                  <text class="info-text" v-if="item.spec">规格：{{ item.spec }}</text>
                </view>
              </view>
            </view>
          </view>
        </view>
      </view>

      <!-- 汇总信息 -->
      <view class="form-section" v-if="formData.items.length > 0">
        <view class="summary-row">
          <text class="summary-label">合计金额</text>
          <text class="summary-value">¥{{ totalAmount }}</text>
        </view>
      </view>

      <view class="bottom-placeholder"></view>
    </scroll-view>

    <!-- 底部操作栏 -->
    <view class="action-bar">
      <button class="btn-cancel" @click="handleCancel">取消</button>
      <button class="btn-submit" type="primary" @click="handleSubmit">提交</button>
    </view>

    <!-- 商品选择弹窗 -->
    <!-- 已改用picker组件，无需弹窗 -->
  </view>
</template>

<script>
import { addRequest } from '@/api/purchase/request'
import { listAllGoods } from '@/api/base/goods'

export default {
  data() {
    return {
      formData: {
        requestDate: '',
        expectDate: '',
        remark: '',
        items: []
      },
      goodsList: [],
      loading: false
    }
  },
  computed: {
    totalAmount() {
      return this.formData.items.reduce((sum, item) => {
        return sum + (parseFloat(item.amount) || 0)
      }, 0).toFixed(2)
    }
  },
  onLoad() {
    // 设置默认日期为今天
    const today = new Date()
    this.formData.requestDate = this.formatDate(today)
    
    // 加载商品列表
    this.loadGoodsList()
  },
  methods: {
    // 加载商品列表
    async loadGoodsList() {
      try {
        const res = await listAllGoods()
        this.goodsList = res.data || []
      } catch (error) {
        console.error('加载商品列表失败', error)
        this.$modal.showToast('加载商品列表失败')
      }
    },
    
    // 商品选择变化
    handleGoodsChange(index, e) {
      const goodsIndex = e.detail.value
      const goods = this.goodsList[goodsIndex]
      
      if (goods) {
        const item = this.formData.items[index]
        item.goodsIndex = goodsIndex
        item.goodsId = goods.id
        item.goodsCode = goods.goodsCode
        item.goodsName = goods.goodsName
        item.spec = goods.spec
        item.unitName = goods.unitName
        item.referencePrice = goods.costPrice || ''
        
        // 如果已有数量，重新计算金额
        if (item.requestQty) {
          this.calculateAmount(index)
        }
      }
    },
    
    // 日期选择
    onRequestDateChange(e) {
      this.formData.requestDate = e.detail.value
    },
    onExpectDateChange(e) {
      this.formData.expectDate = e.detail.value
    },
    
    // 添加商品
    handleAddGoods() {
      this.formData.items.push({
        goodsIndex: 0,
        goodsId: null,
        goodsCode: '',
        goodsName: '',
        spec: '',
        unitName: '',
        requestQty: '',
        referencePrice: '',
        amount: 0,
        remark: ''
      })
    },
    
    // 移除商品
    handleRemoveGoods(index) {
      this.formData.items.splice(index, 1)
    },
    
    // 数量变化
    handleQtyChange(index) {
      this.calculateAmount(index)
    },
    
    // 单价变化
    handlePriceChange(index) {
      this.calculateAmount(index)
    },
    
    // 计算金额
    calculateAmount(index) {
      const item = this.formData.items[index]
      const qty = parseFloat(item.requestQty) || 0
      const price = parseFloat(item.referencePrice) || 0
      item.amount = (qty * price).toFixed(2)
    },
    
    // 表单验证
    validateForm() {
      if (!this.formData.requestDate) {
        this.$modal.showToast('请选择申请日期')
        return false
      }
      
      if (this.formData.items.length === 0) {
        this.$modal.showToast('请至少添加一个商品')
        return false
      }
      
      for (let i = 0; i < this.formData.items.length; i++) {
        const item = this.formData.items[i]
        if (!item.goodsId) {
          this.$modal.showToast(`第${i + 1}项商品未选择`)
          return false
        }
        if (!item.requestQty || parseFloat(item.requestQty) <= 0) {
          this.$modal.showToast(`第${i + 1}项商品数量无效`)
          return false
        }
      }
      
      return true
    },
    
    // 提交表单
    async handleSubmit() {
      if (!this.validateForm()) {
        return
      }
      
      if (this.loading) return
      this.loading = true
      
      try {
        // 构造提交数据
        const submitData = {
          requestDate: this.formData.requestDate,
          expectDate: this.formData.expectDate || null,
          remark: this.formData.remark || null,
          items: this.formData.items.map(item => ({
            goodsId: item.goodsId,
            requestQty: parseFloat(item.requestQty),
            referencePrice: item.referencePrice ? parseFloat(item.referencePrice) : null,
            remark: item.remark || null
          }))
        }
        
        await addRequest(submitData)
        this.$modal.showToast('提交成功')
        
        setTimeout(() => {
          uni.navigateBack()
        }, 1500)
      } catch (error) {
        console.error('提交失败', error)
        this.$modal.showToast(error.msg || '提交失败')
      } finally {
        this.loading = false
      }
    },
    
    // 取消
    handleCancel() {
      uni.navigateBack()
    },
    
    // 格式化日期
    formatDate(date) {
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      return `${year}-${month}-${day}`
    }
  }
}
</script>

<style lang="scss" scoped>
.form-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #F5F5F5;
}

.form-scroll {
  flex: 1;
  padding: 20rpx 30rpx;
}

// 表单区块
.form-section {
  background-color: #FFFFFF;
  border-radius: 16rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
  
  .section-title {
    font-size: 32rpx;
    font-weight: bold;
    color: #333333;
    margin-bottom: 30rpx;
  }
  
  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 30rpx;
    
    .btn-add-item {
      padding: 8rpx 24rpx;
      font-size: 24rpx;
      line-height: 1.5;
      border-radius: 8rpx;
    }
  }
}

// 表单项
.form-item {
  margin-bottom: 30rpx;
  
  &:last-child {
    margin-bottom: 0;
  }
  
  &.required .item-label::before {
    content: '*';
    color: #FF4D4F;
    margin-right: 8rpx;
  }
  
  .item-label {
    display: block;
    font-size: 28rpx;
    color: #333333;
    margin-bottom: 16rpx;
  }
  
  .picker-input {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 24rpx 30rpx;
    background-color: #F5F5F5;
    border-radius: 8rpx;
    font-size: 28rpx;
    
    text {
      color: #333333;
      
      &.placeholder {
        color: #999999;
      }
    }
    
    .iconfont {
      font-size: 24rpx;
      color: #999999;
    }
  }
  
  .textarea-input {
    width: 100%;
    min-height: 160rpx;
    padding: 24rpx 30rpx;
    background-color: #F5F5F5;
    border-radius: 8rpx;
    font-size: 28rpx;
    line-height: 1.6;
  }
}

// 商品列表
.empty-goods {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80rpx 0;
  
  .empty-icon {
    font-size: 100rpx;
    margin-bottom: 20rpx;
  }
  
  .empty-text {
    font-size: 24rpx;
    color: #999999;
  }
}

.goods-list {
  .goods-item {
    border: 2rpx solid #E8E8E8;
    border-radius: 12rpx;
    padding: 24rpx;
    margin-bottom: 20rpx;
    
    &:last-child {
      margin-bottom: 0;
    }
    
    .item-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20rpx;
      padding-bottom: 20rpx;
      border-bottom: 1rpx solid #F0F0F0;
      
      .goods-name {
        flex: 1;
        font-size: 30rpx;
        font-weight: bold;
        color: #333333;
      }
      
      .btn-remove {
        padding: 8rpx;
        color: #FF4D4F;
        font-size: 32rpx;
      }
    }
    
    .item-body {
      .form-row {
        display: flex;
        gap: 20rpx;
        margin-bottom: 20rpx;
        
        &:last-child {
          margin-bottom: 0;
        }
        
        .form-col {
          flex: 1;
          
          &.full {
            flex: none;
            width: 100%;
          }
          
          .col-label {
            display: block;
            font-size: 24rpx;
            color: #999999;
            margin-bottom: 12rpx;
          }
          
          .col-value {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 16rpx 20rpx;
            background-color: #F5F5F5;
            border-radius: 8rpx;
            font-size: 26rpx;
            
            text {
              color: #333333;
              
              &.placeholder {
                color: #999999;
              }
            }
            
            .iconfont {
              font-size: 20rpx;
              color: #999999;
            }
          }
          
          .col-input {
            flex: 1;
            padding: 16rpx 20rpx;
            background-color: #F5F5F5;
            border-radius: 8rpx;
            font-size: 26rpx;
          }
          
          .col-unit {
            margin-left: 12rpx;
            font-size: 24rpx;
            color: #999999;
          }
          
          .col-amount {
            font-size: 32rpx;
            font-weight: bold;
            color: #FF4D4F;
          }
          
          .info-text {
            font-size: 24rpx;
            color: #999999;
            margin-right: 20rpx;
          }
        }
      }
    }
  }
}

// 汇总信息
.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx 0;
  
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
    
    &.btn-cancel {
      background-color: #FFFFFF;
      color: #666666;
      border: 1rpx solid #E8E8E8;
    }
  }
}
</style>
  height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #F5F5F5;
}

.form-scroll {
  flex: 1;
  padding: 20rpx 30rpx;
}

// 表单区块
.form-section {
  background-color: #FFFFFF;
  border-radius: 16rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
  
  .section-title {
    font-size: 32rpx;
    font-weight: bold;
    color: #333333;
    margin-bottom: 30rpx;
  }
  
  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 30rpx;
    
    .btn-add-item {
      padding: 8rpx 24rpx;
      font-size: 24rpx;
      line-height: 1.5;
      border-radius: 8rpx;
    }
  }
}

// 表单项
.form-item {
  margin-bottom: 30rpx;
  
  &:last-child {
    margin-bottom: 0;
  }
  
  &.required .item-label::before {
    content: '*';
    color: #FF4D4F;
    margin-right: 8rpx;
  }
  
  .item-label {
    display: block;
    font-size: 28rpx;
    color: #333333;
    margin-bottom: 16rpx;
  }
  
  .picker-input {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 24rpx 30rpx;
    background-color: #F5F5F5;
    border-radius: 8rpx;
    font-size: 28rpx;
    
    text {
      color: #333333;
      
      &.placeholder {
        color: #999999;
      }
    }
    
    .iconfont {
      font-size: 24rpx;
      color: #999999;
    }
  }
  
  .textarea-input {
    width: 100%;
    min-height: 160rpx;
    padding: 24rpx 30rpx;
    background-color: #F5F5F5;
    border-radius: 8rpx;
    font-size: 28rpx;
    line-height: 1.6;
  }
}

// 商品列表
.empty-goods {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80rpx 0;
  
  .empty-icon {
    font-size: 100rpx;
    margin-bottom: 20rpx;
  }
  
  .empty-text {
    font-size: 24rpx;
    color: #999999;
  }
}

.goods-list {
  .goods-item {
    border: 2rpx solid #E8E8E8;
    border-radius: 12rpx;
    padding: 24rpx;
    margin-bottom: 20rpx;
    
    &:last-child {
      margin-bottom: 0;
    }
    
    .item-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20rpx;
      padding-bottom: 20rpx;
      border-bottom: 1rpx solid #F0F0F0;
      
      .goods-name {
        flex: 1;
        font-size: 30rpx;
        font-weight: bold;
        color: #333333;
      }
      
      .btn-remove {
        padding: 8rpx;
        color: #FF4D4F;
        font-size: 32rpx;
      }
    }
    
    .item-body {
      .form-row {
        display: flex;
        gap: 20rpx;
        margin-bottom: 20rpx;
        
        &:last-child {
          margin-bottom: 0;
        }
        
        .form-col {
          flex: 1;
          
          &.full {
            flex: none;
            width: 100%;
          }
          
          .col-label {
            display: block;
            font-size: 24rpx;
            color: #999999;
            margin-bottom: 12rpx;
          }
          
          .col-value {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 16rpx 20rpx;
            background-color: #F5F5F5;
            border-radius: 8rpx;
            font-size: 26rpx;
            
            text {
              color: #333333;
              
              &.placeholder {
                color: #999999;
              }
            }
            
            .iconfont {
              font-size: 20rpx;
              color: #999999;
            }
          }
          
          .col-input {
            flex: 1;
            padding: 16rpx 20rpx;
            background-color: #F5F5F5;
            border-radius: 8rpx;
            font-size: 26rpx;
          }
          
          .col-unit {
            margin-left: 12rpx;
            font-size: 24rpx;
            color: #999999;
          }
          
          .col-amount {
            font-size: 32rpx;
            font-weight: bold;
            color: #FF4D4F;
          }
          
          .info-text {
            font-size: 24rpx;
            color: #999999;
            margin-right: 20rpx;
          }
        }
      }
    }
  }
}

// 汇总信息
.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx 0;
  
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
    
    &.btn-cancel {
      background-color: #FFFFFF;
      color: #666666;
      border: 1rpx solid #E8E8E8;
    }
  }
}

// 商品选择弹窗
.goods-popup {
  height: 80vh;
  background-color: #FFFFFF;
  border-radius: 32rpx 32rpx 0 0;
  display: flex;
  flex-direction: column;
  
  .popup-header {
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
    
    .header-close {
      font-size: 28rpx;
      color: #1890FF;
    }
  }
  
  .popup-search {
    padding: 20rpx 30rpx;
    border-bottom: 1rpx solid #F0F0F0;
    
    .search-input {
      padding: 20rpx 30rpx;
      background-color: #F5F5F5;
      border-radius: 40rpx;
      font-size: 28rpx;
    }
  }
  
  .popup-list {
    flex: 1;
    
    .goods-option {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 30rpx;
      border-bottom: 1rpx solid #F0F0F0;
      
      .option-info {
        flex: 1;
        
        .option-name {
          display: block;
          font-size: 30rpx;
          font-weight: bold;
          color: #333333;
          margin-bottom: 12rpx;
        }
        
        .option-code,
        .option-spec {
          display: block;
          font-size: 24rpx;
          color: #999999;
          line-height: 1.6;
        }
      }
      
      .option-price {
        text-align: right;
        
        .price-label {
          display: block;
          font-size: 24rpx;
          color: #999999;
          margin-bottom: 8rpx;
        }
        
        .price-value {
          display: block;
          font-size: 28rpx;
          font-weight: bold;
          color: #FF4D4F;
        }
      }
    }
    
    .empty-result {
      padding: 120rpx 0;
      text-align: center;
      font-size: 28rpx;
      color: #999999;
    }
  }
}
</style>


// 输入组样式（如果不存在）
.input-group {
  display: flex;
  align-items: center;
  background-color: #F5F5F5;
  border-radius: 8rpx;
  padding-right: 20rpx;
  
  .col-input {
    flex: 1;
    padding: 16rpx 20rpx;
    background-color: transparent;
    font-size: 26rpx;
  }
  
  .col-unit {
    flex-shrink: 0;
    font-size: 24rpx;
    color: #999999;
  }
}

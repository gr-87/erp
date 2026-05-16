<template>
  <div class="pos-cashier">
    <!-- 左侧商品区域 -->
    <div class="product-area">
      <!-- 顶部工具栏 -->
      <div class="toolbar">
        <div class="search-box">
          <el-input 
            v-model="searchKeyword" 
            placeholder="扫码枪扫描 / 输入商品名称搜索" 
            @keyup.enter="handleSearch" 
            ref="searchInputRef" 
            clearable
            size="large"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>
        <el-select 
          v-model="currentWarehouseId" 
          placeholder="选择门店" 
          size="large"
          style="width: 180px" 
          @change="handleWarehouseChange"
        >
          <el-option v-for="item in warehouseList" :key="item.id" :label="item.warehouseName" :value="item.id" />
        </el-select>
      </div>
      
      <!-- 分类标签 -->
      <div class="category-bar">
        <div 
          class="category-item" 
          :class="{ active: currentCategory === 0 }"
          @click="selectCategory(0)"
        >
          <el-icon><Grid /></el-icon>
          <span>全部商品</span>
        </div>
        <div 
          v-for="cat in categoryList" 
          :key="cat.id" 
          class="category-item"
          :class="{ active: currentCategory === cat.id }"
          @click="selectCategory(cat.id)"
        >
          <span>{{ cat.categoryName }}</span>
        </div>
      </div>
      
      <!-- 商品网格 -->
      <div class="product-grid" v-loading="loadingProducts" :key="`grid-${currentCategory}`">
        <div 
          v-for="(product, index) in productList" 
          :key="`prod-${currentCategory}-${product.id || index}`" 
          class="product-card"
          :class="{ 'out-of-stock': product.availableQty <= 0 }"
          @click="addToCart(product)"
        >
          <div class="product-image">
            <img v-if="product.imageUrl" :src="product.imageUrl" :alt="product.goodsName" class="product-image-media" />
            <el-icon v-else :size="32" color="#c0c4cc"><Goods /></el-icon>
          </div>
          <div class="product-details-container">
            <div class="product-name" :title="product.goodsName">{{ product.goodsName || '未知商品' }}</div>
            <div class="product-info-row">
              <span class="product-category-tag">{{ product.categoryName || '未分类' }}</span>
              <span class="product-spec-text">{{ product.spec || '标准规格' }}</span>
            </div>
            <div class="product-footer-row">
              <span class="product-price-val">¥{{ (Number(product.salePrice) || 0).toFixed(2) }}</span>
              <span class="product-stock-tag" :class="{ 'stock-warning': (product.availableQty || 0) <= 10 }">
                {{ product.availableQty || 0 }} {{ product.unitName || '件' }}
              </span>
            </div>
          </div>
          <div class="out-of-stock-mask" v-if="product.availableQty <= 0">
            <span>缺货</span>
          </div>
        </div>
        <el-empty v-if="productList.length === 0 && !loadingProducts" description="暂无商品数据" :image-size="120" />
      </div>
    </div>
    
    <!-- 右侧购物车 -->
    <div class="cart-area">
      <!-- 购物车头部 -->
      <div class="cart-header">
        <div class="cart-title">
          <el-icon><ShoppingCart /></el-icon>
          <span>购物车</span>
          <el-badge :value="totalQty" :hidden="totalQty === 0" class="cart-badge" />
        </div>
        <div class="cart-actions-top">
          <el-badge :value="heldCount" :hidden="heldCount === 0" class="held-badge">
            <el-button text type="primary" @click="handleGetHeld" :disabled="!currentWarehouseId">
              <el-icon><Document /></el-icon>取单
            </el-button>
          </el-badge>
          <el-button text type="danger" @click="clearCart" :disabled="cartItems.length === 0">
            <el-icon><Delete /></el-icon>清空
          </el-button>
        </div>
      </div>
      
      <!-- 购物车列表 -->
      <div class="cart-list">
        <TransitionGroup name="cart-item">
          <div v-for="(item, index) in cartItems" :key="item.goodsId" class="cart-item">
            <div class="item-main">
              <div class="item-name">{{ item.goodsName }}</div>
              <div class="item-spec">{{ item.spec || '标准规格' }} | 单价: ¥{{ item.price.toFixed(2) }}</div>
            </div>
            <div class="item-controls">
              <div class="qty-control">
                <el-button 
                  circle 
                  size="small" 
                  :icon="Minus" 
                  @click="decreaseQty(index)"
                  :disabled="item.qty <= 1"
                />
                <span class="qty-value">{{ item.qty }}</span>
                <el-button 
                  circle 
                  size="small" 
                  :icon="Plus" 
                  @click="increaseQty(index)"
                  :disabled="item.qty >= item.stock"
                />
              </div>
              <div class="item-amount">¥{{ item.amount.toFixed(2) }}</div>
              <el-button circle size="small" type="danger" :icon="Close" @click="removeCartItem(index)" />
            </div>
          </div>
        </TransitionGroup>
        <div v-if="cartItems.length === 0" class="cart-empty">
          <el-icon :size="64" color="#dcdfe6"><ShoppingCartFull /></el-icon>
          <p>购物车是空的</p>
          <p class="tip">点击左侧商品添加到购物车</p>
        </div>
      </div>
      
      <!-- 购物车底部 -->
      <div class="cart-footer">
        <!-- 金额汇总 -->
        <div class="summary-section">
          <div class="summary-row">
            <span class="label">商品数量</span>
            <span class="value">{{ totalQty }} 件</span>
          </div>
          <div class="summary-row">
            <span class="label">商品金额</span>
            <span class="value">¥{{ totalAmount.toFixed(2) }}</span>
          </div>
          <div class="summary-row discount-row">
            <span class="label">优惠金额</span>
            <el-input-number 
              v-model="discountAmount" 
              :min="0" 
              :max="totalAmount" 
              :precision="2" 
              :step="1"
              size="small" 
              controls-position="right"
            />
          </div>
          <div class="summary-row total-row">
            <span class="label">应收金额</span>
            <span class="value total-amount">¥{{ receivableAmount.toFixed(2) }}</span>
          </div>
        </div>
        
        <!-- 操作按钮 -->
        <div class="action-buttons">
          <el-button 
            size="large" 
            @click="handleHold" 
            :disabled="cartItems.length === 0 || !currentWarehouseId"
            class="hold-btn"
          >
            <el-icon><Clock /></el-icon>
            挂单
          </el-button>
          <el-button 
            type="primary" 
            size="large" 
            @click="handleCheckout" 
            :disabled="cartItems.length === 0 || !currentWarehouseId"
            class="checkout-btn"
          >
            <el-icon><Wallet /></el-icon>
            结算 (¥{{ receivableAmount.toFixed(2) }})
          </el-button>
        </div>
      </div>
    </div>
    
    <!-- 结算弹窗 -->
    <PaymentDialog ref="paymentRef" :amount="receivableAmount" @confirm="handlePaymentConfirm" />
    
    <!-- 挂单列表弹窗 -->
    <HeldListDialog ref="heldListRef" @select="handleSelectHeld" @updated="handleHeldCountUpdated" />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { 
  Search, Delete, ShoppingCart, Document, Grid, Goods,
  Plus, Minus, Close, Clock, Wallet, ShoppingCartFull
} from '@element-plus/icons-vue'
import { getStockPage } from '@/api/wms/stock'
import { getWarehouseList } from '@/api/base/warehouse'
import { getCategoryList } from '@/api/base/category'
import { createPosSale, holdPosSale, getPosSaleById, getHeldSales, resumePosSale } from '@/api/pos/sale'
import type { CartItem, PosSaleDTO, PosSalePaymentDTO } from '@/types/pos'
import PaymentDialog from './PaymentDialog.vue'
import HeldListDialog from './HeldListDialog.vue'

const searchInputRef = ref()
const paymentRef = ref()
const heldListRef = ref()
const searchKeyword = ref('')
const currentWarehouseId = ref<number>()
const currentCategory = ref(0)
const warehouseList = ref<any[]>([])
const categoryList = ref<any[]>([])
const productList = ref<any[]>([])
const loadingProducts = ref(false)
const cartItems = ref<CartItem[]>([])
const discountAmount = ref(0)
const heldCount = ref(0)
const currentHeldSaleId = ref<number>()

const totalQty = computed(() => cartItems.value.reduce((sum, item) => sum + item.qty, 0))
const totalAmount = computed(() => cartItems.value.reduce((sum, item) => sum + item.amount, 0))
const receivableAmount = computed(() => Math.max(0, totalAmount.value - discountAmount.value))

const loadWarehouseList = async () => {
  const res = await getWarehouseList()
  warehouseList.value = res || []
  if (warehouseList.value.length > 0) {
    currentWarehouseId.value = warehouseList.value[0].id
    loadProducts()
    refreshHeldCount()
  }
}

const loadCategoryList = async () => {
  const res = await getCategoryList()
  categoryList.value = res || []
}

const loadProducts = async () => {
  if (!currentWarehouseId.value) return
  loadingProducts.value = true
  try {
    const params: any = {
      warehouseId: currentWarehouseId.value,
      pageNum: 1,
      pageSize: 100
    }
    if (currentCategory.value > 0) {
      params.categoryId = currentCategory.value
    }
    if (searchKeyword.value) {
      params.goodsName = searchKeyword.value
    }
    const res = await getStockPage(params)
    const list = (res.list || []).map((item: any) => ({
      ...item,
      goodsName: item.goodsName || '未知商品',
      categoryName: item.categoryName || '未分类',
      unitName: item.unitName || '件',
      salePrice: item.salePrice || (item.costPrice ? item.costPrice * 1.3 : 0),
      imageUrl: getProductImage(item)
    }))
    // 强制触发响应式更新
    productList.value = JSON.parse(JSON.stringify(list))
  } finally {
    loadingProducts.value = false
  }
}

const getProductImage = (item: any) => {
  if (item.imageUrl && item.imageUrl.startsWith('http')) return item.imageUrl
  
  const categoryName = (item.categoryName || '').toLowerCase()
  const goodsName = (item.goodsName || '').toLowerCase()
  
  if (categoryName.includes('手机') || goodsName.includes('手机') || goodsName.includes('iphone')) {
    return '/images/products/phone.jpg'
  }
  if (categoryName.includes('电脑') || goodsName.includes('mac') || goodsName.includes('笔记本') || goodsName.includes('pc')) {
    return '/images/products/laptop.jpg'
  }
  if (categoryName.includes('饮料') || goodsName.includes('可乐') || goodsName.includes('水') || categoryName.includes('饮品')) {
    return '/images/products/drink.jpg'
  }
  if (categoryName.includes('零食') || goodsName.includes('薯片') || goodsName.includes('饼干') || categoryName.includes('食品')) {
    return '/images/products/snack.jpg'
  }
  if (categoryName.includes('电子') || categoryName.includes('平板')) {
    return '/images/products/phone.jpg'
  }
  return '/images/products/default.jpg'
}

const selectCategory = (categoryId: number) => {
  currentCategory.value = categoryId
  loadProducts()
}

const handleSearch = () => {
  loadProducts()
}

const handleWarehouseChange = () => {
  currentHeldSaleId.value = undefined
  loadProducts()
  refreshHeldCount()
}

const refreshHeldCount = async () => {
  if (!currentWarehouseId.value) {
    heldCount.value = 0
    return
  }
  const res = await getHeldSales()
  heldCount.value = (res || []).filter((item: any) => item.warehouseId === currentWarehouseId.value).length
}

const handleHeldCountUpdated = (count: number) => {
  heldCount.value = count
}

const addToCart = (product: any) => {
  if (product.availableQty <= 0) {
    ElMessage.warning('该商品库存不足')
    return
  }
  
  const existIndex = cartItems.value.findIndex(item => item.goodsId === product.goodsId)
  if (existIndex >= 0) {
    const item = cartItems.value[existIndex]
    if (item.qty >= item.stock) {
      ElMessage.warning('已达到最大库存数量')
      return
    }
    item.qty++
    item.amount = item.qty * item.price * (item.discountRate / 100)
  } else {
    cartItems.value.push({
      goodsId: product.goodsId,
      goodsCode: product.goodsCode,
      goodsName: product.goodsName,
      spec: product.spec || '',
      unitName: product.unitName || '',
      price: product.salePrice,
      qty: 1,
      discountRate: 100,
      amount: product.salePrice,
      costPrice: product.costPrice,
      stock: product.availableQty
    })
  }
}

const increaseQty = (index: number) => {
  const item = cartItems.value[index]
  if (item.qty < item.stock) {
    item.qty++
    item.amount = item.qty * item.price * (item.discountRate / 100)
  }
}

const decreaseQty = (index: number) => {
  const item = cartItems.value[index]
  if (item.qty > 1) {
    item.qty--
    item.amount = item.qty * item.price * (item.discountRate / 100)
  }
}

const removeCartItem = (index: number) => {
  cartItems.value.splice(index, 1)
}

const clearCart = () => {
  cartItems.value = []
  discountAmount.value = 0
  currentHeldSaleId.value = undefined
}

const handleHold = async () => {
  const dto: PosSaleDTO = {
    warehouseId: currentWarehouseId.value!,
    discountAmount: discountAmount.value,
    items: cartItems.value.map(item => ({
      goodsId: item.goodsId,
      qty: item.qty,
      price: item.price,
      discountRate: item.discountRate
    }))
  }
  
  await holdPosSale(dto)
  ElMessage.success('挂单成功')
  clearCart()
  await refreshHeldCount()
}

const handleGetHeld = () => {
  heldListRef.value?.open(currentWarehouseId.value)
}

const handleSelectHeld = async (sale: any) => {
  const res = await getPosSaleById(sale.id)
  const detail = res
  currentHeldSaleId.value = sale.id
  
  cartItems.value = (detail.items || []).map((item: any) => ({
    goodsId: item.goodsId,
    goodsCode: item.goodsCode,
    goodsName: item.goodsName,
    spec: item.spec || '',
    unitName: item.unitName || '',
    price: item.price,
    qty: item.qty,
    discountRate: item.discountRate || 100,
    amount: item.amount,
    costPrice: 0,
    stock: 9999
  }))
  discountAmount.value = detail.discountAmount || 0
}

const handleCheckout = () => {
  paymentRef.value?.open()
}

const handlePaymentConfirm = async (payments: PosSalePaymentDTO[], receivedAmount: number) => {
  const dto: PosSaleDTO = {
    warehouseId: currentWarehouseId.value!,
    discountAmount: discountAmount.value,
    receivedAmount: receivedAmount,
    items: cartItems.value.map(item => ({
      goodsId: item.goodsId,
      qty: item.qty,
      price: item.price,
      discountRate: item.discountRate
    })),
    payments: payments
  }
  
  if (currentHeldSaleId.value) {
    await resumePosSale(currentHeldSaleId.value, dto)
  } else {
    await createPosSale(dto)
  }
  ElMessage.success('结算成功')
  clearCart()
  loadProducts()
  await refreshHeldCount()
}

onMounted(async () => {
  await loadWarehouseList()
  await loadCategoryList()
  nextTick(() => {
    searchInputRef.value?.focus()
  })
})
</script>

<style scoped>
.pos-cashier {
  display: flex;
  height: calc(100vh - 90px);
  background: #f0f2f5;
  padding: 16px;
  gap: 16px;
}

/* 左侧商品区域 */
.product-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.toolbar {
  display: flex;
  gap: 12px;
  padding: 16px 20px;
  background: #f8f9fc;
  border-bottom: 1px solid #eef0f5;
}

.search-box {
  flex: 1;
}

.search-box :deep(.el-input__wrapper) {
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.category-bar {
  display: flex;
  gap: 8px;
  padding: 12px 20px;
  background: #fff;
  border-bottom: 1px solid #eef0f5;
  overflow-x: auto;
}

.category-bar::-webkit-scrollbar {
  height: 4px;
}

.category-bar::-webkit-scrollbar-thumb {
  background: #dcdfe6;
  border-radius: 2px;
}

.category-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: #f5f7fa;
  border-radius: 20px;
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.3s;
  font-size: 14px;
  color: #606266;
}

.category-item:hover {
  background: #ecf5ff;
  color: #409eff;
}

.category-item.active {
  background: #409eff;
  color: #fff;
}

/* 商品网格 */
.product-grid {
  display: grid;
  /* 自动填充列，每个商品最小 210px，确保分布合理 */
  grid-template-columns: repeat(auto-fill, minmax(210px, 1fr));
  gap: 24px;
  padding: 20px;
  padding-bottom: 60px; /* 底部留白，防止被遮挡 */
  height: calc(100vh - 292px);
  min-height: 400px;
  max-height: calc(100vh - 292px);
  overflow-y: auto;
  align-content: start;
  overscroll-behavior: contain;
}

.product-card {
  position: relative;
  background: #fff;
  border-radius: 14px;
  padding: 15px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
  border: 1px solid #e7edf8;
  display: flex;
  flex-direction: column;
  height: 340px; /* 锁定卡片总高度，杜绝重叠 */
  box-sizing: border-box;
}

.product-card:hover {
  border-color: #409eff;
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(64, 158, 255, 0.15);
}

.product-image {
  position: relative;
  width: 100%;
  height: 150px; /* 锁定图片容器高度 */
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
  border-radius: 10px;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  overflow: hidden;
}

.product-image-media {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.product-details-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: flex-start;
  min-height: 110px; /* 增加详情区保底高度 */
  text-align: left;
}

.product-name {
  font-weight: 600;
  font-size: 14px;
  color: #303133;
  margin-bottom: 6px;
  line-height: 1.4;
  height: 40px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.product-info-row {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 8px;
}

.product-category-tag {
  font-size: 11px;
  color: #409eff;
  background: #ecf5ff;
  padding: 1px 6px;
  border-radius: 4px;
  white-space: nowrap;
}

.product-spec-text {
  font-size: 11px;
  color: #909399;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.product-footer-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-top: auto;
  padding-top: 4px;
}

.product-price-val {
  font-size: 18px;
  font-weight: 700;
  color: #f56c6c;
}

.product-stock-tag {
  font-size: 11px;
  color: #909399;
  background: #f5f7fa;
  padding: 2px 8px;
  border-radius: 10px;
}

.product-stock-tag.stock-warning {
  color: #e6a23c;
  background: #fdf6ec;
}

.out-of-stock-mask {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
}

.out-of-stock-mask span {
  padding: 8px 20px;
  background: #909399;
  color: #fff;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 500;
}

/* 右侧购物车 */
.cart-area {
  width: 420px;
  display: flex;
  flex-direction: column;
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.cart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: #409eff;
  color: #fff;
}

.cart-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 600;
}

.cart-badge :deep(.el-badge__content) {
  background: #f56c6c;
}

.cart-actions-top .el-button {
  color: rgba(255, 255, 255, 0.9);
}

.cart-actions-top .el-button:hover {
  color: #fff;
}

/* 购物车列表 */
.cart-list {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
}

.cart-list::-webkit-scrollbar {
  width: 4px;
}

.cart-list::-webkit-scrollbar-thumb {
  background: #dcdfe6;
  border-radius: 2px;
}

.cart-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px;
  margin-bottom: 8px;
  background: #f8f9fc;
  border-radius: 10px;
  transition: all 0.3s;
}

.cart-item:hover {
  background: #ecf5ff;
}

.item-main {
  flex: 1;
  min-width: 0;
  margin-right: 12px;
}

.item-name {
  font-weight: 500;
  font-size: 14px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-spec {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.item-controls {
  display: flex;
  align-items: center;
  gap: 12px;
}

.qty-control {
  display: flex;
  align-items: center;
  gap: 8px;
}

.qty-value {
  min-width: 32px;
  text-align: center;
  font-weight: 600;
  font-size: 16px;
}

.item-amount {
  min-width: 70px;
  text-align: right;
  font-weight: 600;
  font-size: 15px;
  color: #f56c6c;
}

.cart-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #909399;
}

.cart-empty p {
  margin: 8px 0 0;
  font-size: 14px;
}

.cart-empty .tip {
  font-size: 12px;
  color: #c0c4cc;
}

/* 购物车底部 */
.cart-footer {
  padding: 16px 20px;
  background: #f8f9fc;
  border-top: 1px solid #eef0f5;
}

.summary-section {
  margin-bottom: 16px;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
}

.summary-row .label {
  color: #606266;
  font-size: 14px;
}

.summary-row .value {
  font-weight: 500;
  color: #303133;
}

.discount-row {
  border-top: 1px dashed #dcdfe6;
  padding-top: 12px;
  margin-top: 4px;
}

.total-row {
  border-top: 2px solid #409eff;
  padding-top: 12px;
  margin-top: 8px;
}

.total-row .label {
  font-size: 16px;
  font-weight: 600;
}

.total-amount {
  font-size: 24px;
  font-weight: 700;
  color: #f56c6c !important;
}

.action-buttons {
  display: flex;
  gap: 12px;
}

.hold-btn {
  flex: 1;
  height: 50px;
  font-size: 16px;
  border-radius: 10px;
}

.checkout-btn {
  flex: 2;
  height: 50px;
  font-size: 16px;
  border-radius: 10px;
  background: #409eff;
  border: none;
}

.checkout-btn:hover {
  background: #66b1ff;
}

@media (max-width: 1360px) {
  .product-grid {
    gap: 16px;
    height: calc(100vh - 286px);
    max-height: calc(100vh - 286px);
  }
}

@media (max-width: 1180px) {
  .product-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 900px) {
  .product-grid {
    grid-template-columns: repeat(1, minmax(0, 1fr));
    height: calc(100vh - 268px);
    max-height: calc(100vh - 268px);
    padding: 14px;
  }
}

/* 动画 */
.cart-item-enter-active,
.cart-item-leave-active {
  transition: all 0.3s ease;
}

.cart-item-enter-from {
  opacity: 0;
  transform: translateX(30px);
}

.cart-item-leave-to {
  opacity: 0;
  transform: translateX(-30px);
}
</style>

<template>
  <el-dialog 
    v-model="visible" 
    title="收银结算" 
    width="min(560px, calc(100vw - 32px))" 
    :close-on-click-modal="false"
    :lock-scroll="true"
    :append-to-body="true"
    :modal="true"
    :align-center="true"
    modal-class="cashier-modal-mask"
    class="payment-dialog"
  >
    <div class="payment-content">
      <!-- 应收金额展示 -->
      <div class="amount-display">
        <div class="amount-label">应收金额</div>
        <div class="amount-value">
          <span class="currency">¥</span>
          <span class="number">{{ amount.toFixed(2) }}</span>
        </div>
      </div>
      
      <!-- 支付方式选择 -->
      <div class="payment-methods">
        <div class="section-title">选择支付方式</div>
        <div class="method-grid">
          <div 
            v-for="method in paymentMethods" 
            :key="method.value" 
            class="method-card"
            :class="{ active: selectedMethod === method.value }"
            @click="selectMethod(method.value)"
          >
            <div class="method-icon" :style="{ background: method.color }">
              <el-icon :size="24" color="#fff"><component :is="method.icon" /></el-icon>
            </div>
            <span class="method-name">{{ method.label }}</span>
          </div>
        </div>
      </div>
      
      <!-- 支付金额输入 -->
      <div class="payment-input" v-if="selectedMethod">
        <div class="input-row">
          <span class="input-label">支付金额</span>
          <el-input-number 
            v-model="paymentAmount" 
            :min="0" 
            :precision="2" 
            :controls="false"
            size="large"
            class="amount-input"
          />
        </div>
        <div class="input-row" v-if="selectedMethod !== 1">
          <span class="input-label">流水号</span>
          <el-input v-model="paymentNo" placeholder="可选填写" size="large" />
        </div>
        <!-- 快捷金额按钮 -->
        <div class="quick-amounts" v-if="selectedMethod === 1">
          <el-button 
            v-for="amt in quickAmounts" 
            :key="amt" 
            @click="paymentAmount = amt"
            :type="paymentAmount === amt ? 'primary' : 'default'"
            size="small"
          >
            ¥{{ amt }}
          </el-button>
          <el-button @click="paymentAmount = remainAmount" type="primary" size="small">
            刚好
          </el-button>
        </div>
        <el-button type="primary" @click="addPayment" :disabled="paymentAmount <= 0" class="add-btn">
          <el-icon><Plus /></el-icon>
          添加支付
        </el-button>
      </div>
      
      <!-- 已添加的支付列表 -->
      <div class="payment-list" v-if="payments.length > 0">
        <div class="section-title">已添加支付</div>
        <div class="payment-items">
          <div v-for="(item, index) in payments" :key="index" class="payment-item">
            <div class="payment-item-info">
              <span class="payment-method-name">{{ getMethodName(item.paymentMethod) }}</span>
              <span class="payment-item-no" v-if="item.paymentNo">{{ item.paymentNo }}</span>
            </div>
            <div class="payment-item-amount">¥{{ item.amount.toFixed(2) }}</div>
            <el-button circle size="small" type="danger" :icon="Delete" @click="removePayment(index)" />
          </div>
        </div>
        
        <!-- 支付汇总 -->
        <div class="payment-summary">
          <div class="summary-item">
            <span>已支付</span>
            <span class="paid">¥{{ paidAmount.toFixed(2) }}</span>
          </div>
          <div class="summary-item" v-if="changeAmount > 0">
            <span>找零</span>
            <span class="change">¥{{ changeAmount.toFixed(2) }}</span>
          </div>
          <div class="summary-item" v-else-if="remainAmount > 0">
            <span>还需支付</span>
            <span class="remain">¥{{ remainAmount.toFixed(2) }}</span>
          </div>
        </div>
      </div>
    </div>
    
    <template #footer>
      <div class="dialog-footer">
        <el-button size="large" @click="visible = false">取消</el-button>
        <el-button 
          type="primary" 
          size="large" 
          @click="handleConfirm" 
          :disabled="remainAmount > 0"
          class="confirm-btn"
        >
          <el-icon><Check /></el-icon>
          确认结算
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Money, ChatDotRound, Wallet, CreditCard, User, Plus, Delete, Check } from '@element-plus/icons-vue'
import type { PosSalePaymentDTO } from '@/types/pos'
import { PAYMENT_METHOD_MAP } from '@/types/pos'

const props = defineProps<{
  amount: number
}>()

const emit = defineEmits(['confirm'])

const visible = ref(false)
const selectedMethod = ref<number | null>(null)
const paymentAmount = ref(0)
const paymentNo = ref('')
const payments = ref<PosSalePaymentDTO[]>([])

// 支付方式配置
const paymentMethods = [
  { value: 1, label: '现金', icon: Money, color: '#67c23a' },
  { value: 2, label: '微信', icon: ChatDotRound, color: '#07c160' },
  { value: 3, label: '支付宝', icon: Wallet, color: '#1677ff' },
  { value: 4, label: '银行卡', icon: CreditCard, color: '#f56c6c' },
  { value: 5, label: '会员储值', icon: User, color: '#409eff' }
]

// 快捷金额
const quickAmounts = [10, 20, 50, 100, 200, 500]

const paidAmount = computed(() => payments.value.reduce((sum, item) => sum + item.amount, 0))
const remainAmount = computed(() => Math.max(0, props.amount - paidAmount.value))
const changeAmount = computed(() => Math.max(0, paidAmount.value - props.amount))

const getMethodName = (method: number) => PAYMENT_METHOD_MAP[method] || ''

const selectMethod = (method: number) => {
  selectedMethod.value = method
  paymentAmount.value = remainAmount.value
  paymentNo.value = ''
}

const addPayment = () => {
  if (!selectedMethod.value || paymentAmount.value <= 0) return
  
  payments.value.push({
    paymentMethod: selectedMethod.value,
    amount: paymentAmount.value,
    paymentNo: paymentNo.value || undefined
  })
  
  selectedMethod.value = null
  paymentAmount.value = 0
  paymentNo.value = ''
}

const removePayment = (index: number) => {
  payments.value.splice(index, 1)
}

const open = () => {
  payments.value = []
  selectedMethod.value = null
  paymentAmount.value = 0
  paymentNo.value = ''
  visible.value = true
}

const handleConfirm = () => {
  if (remainAmount.value > 0) {
    ElMessage.warning('支付金额不足')
    return
  }
  
  emit('confirm', payments.value, paidAmount.value)
  visible.value = false
}

defineExpose({ open })
</script>

<style scoped>
.payment-dialog :deep(.el-overlay-dialog) {
  position: fixed;
  inset: 0;
  overflow: hidden;
}

.payment-dialog :deep(.el-dialog) {
  position: fixed;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  margin: 0 !important;
  border-radius: 18px;
  box-shadow: 0 24px 56px rgba(15, 23, 42, 0.22);
  overflow: hidden;
  max-height: calc(100vh - 32px);
  display: flex;
  flex-direction: column;
}

.payment-dialog :deep(.el-dialog__header) {
  background: linear-gradient(135deg, #2f74ff 0%, #409eff 100%);
  margin: 0;
  padding: 18px 22px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.14);
}

.payment-dialog :deep(.el-dialog__title) {
  color: #fff;
  font-weight: 600;
}

.payment-dialog :deep(.el-dialog__headerbtn .el-dialog__close) {
  color: #fff;
}

.payment-dialog :deep(.el-dialog__body) {
  overflow-y: auto;
  max-height: calc(100vh - 220px);
  padding: 20px 22px 12px;
}

.payment-dialog :deep(.el-dialog__footer) {
  padding: 14px 22px 20px;
  border-top: 1px solid #edf2f9;
  background: #fff;
}

.payment-content {
  padding: 0;
}

/* 金额展示 */
.amount-display {
  text-align: center;
  padding: 24px 18px;
  background: linear-gradient(180deg, #f8fbff 0%, #f2f6ff 100%);
  border: 1px solid #e5efff;
  border-radius: 14px;
  margin-bottom: 18px;
}

.amount-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.amount-value {
  display: flex;
  align-items: baseline;
  justify-content: center;
}

.amount-value .currency {
  font-size: 24px;
  color: #f56c6c;
  margin-right: 4px;
}

.amount-value .number {
  font-size: 44px;
  font-weight: 700;
  color: #f56c6c;
}

/* 支付方式 */
.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
}

.method-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 10px;
  margin-bottom: 18px;
}

.method-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px 8px;
  border: 1px solid #e6edf7;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.method-card:hover {
  border-color: #409eff;
  transform: translateY(-1px);
  box-shadow: 0 8px 16px rgba(64, 158, 255, 0.12);
}

.method-card.active {
  border-color: #409eff;
  background: #ecf5ff;
}

.method-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 8px;
}

.method-name {
  font-size: 12px;
  color: #606266;
}

/* 支付输入 */
.payment-input {
  background: #f8faff;
  border: 1px solid #e8eef8;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 16px;
}

.input-row {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}

.input-label {
  width: 70px;
  font-size: 14px;
  color: #606266;
}

.amount-input {
  flex: 1;
}

.amount-input :deep(.el-input__wrapper) {
  font-size: 20px;
  font-weight: 600;
}

.quick-amounts {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
}

.add-btn {
  width: 100%;
  height: 44px;
  font-size: 15px;
  border-radius: 8px;
}

/* 支付列表 */
.payment-list {
  background: #f8faff;
  border: 1px solid #e8eef8;
  border-radius: 12px;
  padding: 16px;
}

.payment-items {
  margin-bottom: 12px;
}

.payment-item {
  display: flex;
  align-items: center;
  padding: 12px;
  background: #fff;
  border-radius: 8px;
  margin-bottom: 8px;
}

.payment-item-info {
  flex: 1;
}

.payment-method-name {
  font-weight: 500;
  color: #303133;
}

.payment-item-no {
  font-size: 12px;
  color: #909399;
  margin-left: 8px;
}

.payment-item-amount {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-right: 12px;
}

.payment-summary {
  display: flex;
  justify-content: flex-end;
  gap: 24px;
  padding-top: 12px;
  border-top: 1px dashed #dcdfe6;
}

.summary-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
}

.summary-item .paid {
  font-weight: 600;
  color: #303133;
}

.summary-item .change {
  font-weight: 600;
  color: #67c23a;
}

.summary-item .remain {
  font-weight: 600;
  color: #f56c6c;
}

/* 底部按钮 */
.dialog-footer {
  display: flex;
  gap: 12px;
}

.dialog-footer .el-button {
  flex: 1;
  height: 48px;
  font-size: 15px;
  border-radius: 10px;
}

.confirm-btn {
  background: #409eff;
  border: none;
}

.confirm-btn:hover:not(:disabled) {
  background: #66b1ff;
}

:global(.cashier-modal-mask) {
  background: rgba(15, 23, 42, 0.46);
  backdrop-filter: blur(2px);
}

@media (max-width: 900px) {
  .payment-dialog :deep(.el-dialog) {
    width: calc(100vw - 20px) !important;
    max-height: calc(100vh - 20px);
    border-radius: 14px;
  }

  .payment-dialog :deep(.el-dialog__body) {
    max-height: calc(100vh - 200px);
    padding: 16px 14px 10px;
  }

  .payment-dialog :deep(.el-dialog__footer) {
    padding: 12px 14px 14px;
  }

  .method-grid {
    grid-template-columns: repeat(3, 1fr);
  }

  .amount-value .number {
    font-size: 36px;
  }
}
</style>

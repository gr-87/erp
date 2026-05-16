<template>
  <el-dialog 
    v-model="visible" 
    title="挂单列表" 
    width="min(650px, calc(100vw - 32px))"
    :lock-scroll="true"
    :append-to-body="true"
    :modal="true"
    :align-center="true"
    modal-class="cashier-modal-mask"
    class="held-dialog"
  >
    <div class="held-content" v-loading="loading">
      <div v-if="heldList.length > 0" class="held-list">
        <div 
          v-for="item in heldList" 
          :key="item.id" 
          class="held-card"
        >
          <div class="held-info">
            <div class="held-header">
              <span class="held-no">{{ item.saleNo }}</span>
              <el-tag size="small" type="warning">挂单中</el-tag>
            </div>
            <div class="held-details">
              <div class="detail-item">
                <el-icon><Clock /></el-icon>
                <span>{{ item.createTime }}</span>
              </div>
              <div class="detail-item">
                <el-icon><ShoppingCart /></el-icon>
                <span>{{ item.totalQty }} 件商品</span>
              </div>
            </div>
          </div>
          <div class="held-amount">
            <span class="amount-label">金额</span>
            <span class="amount-value">¥{{ item.totalAmount?.toFixed(2) }}</span>
          </div>
          <div class="held-actions">
            <el-button type="primary" @click="handleSelect(item)">
              <el-icon><Select /></el-icon>
              取单
            </el-button>
            <el-button type="danger" plain @click="handleCancel(item)">
              <el-icon><Delete /></el-icon>
              取消
            </el-button>
          </div>
        </div>
      </div>
      
      <el-empty v-else description="暂无挂单" :image-size="120">
        <template #description>
          <p style="color: #909399">当前门店没有挂单记录</p>
        </template>
      </el-empty>
    </div>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Clock, ShoppingCart, Select, Delete } from '@element-plus/icons-vue'
import { getHeldSales, cancelHeldSale } from '@/api/pos/sale'
import type { PosSaleVO } from '@/types/pos'

const emit = defineEmits<{
  (e: 'select', row: PosSaleVO): void
  (e: 'updated', count: number): void
}>()

const visible = ref(false)
const loading = ref(false)
const heldList = ref<PosSaleVO[]>([])
const currentWarehouseId = ref<number>()

const loadHeldList = async () => {
  loading.value = true
  try {
    const res = await getHeldSales()
    heldList.value = (res || []).filter((item: PosSaleVO) => 
      !currentWarehouseId.value || item.warehouseId === currentWarehouseId.value
    )
    emit('updated', heldList.value.length)
  } finally {
    loading.value = false
  }
}

const open = (warehouseId?: number) => {
  currentWarehouseId.value = warehouseId
  loadHeldList()
  visible.value = true
}

const handleSelect = (row: PosSaleVO) => {
  emit('select', row)
  visible.value = false
}

const handleCancel = async (row: PosSaleVO) => {
  await ElMessageBox.confirm('确认取消该挂单？取消后无法恢复。', '取消挂单', { 
    type: 'warning',
    confirmButtonText: '确认取消',
    cancelButtonText: '返回'
  })
  await cancelHeldSale(row.id)
  ElMessage.success('挂单已取消')
  await loadHeldList()
}

defineExpose({ open })
</script>

<style scoped>
.held-dialog :deep(.el-overlay-dialog) {
  position: fixed;
  inset: 0;
  overflow: hidden;
}

.held-dialog :deep(.el-dialog) {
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

.held-dialog :deep(.el-dialog__header) {
  background: linear-gradient(135deg, #2f74ff 0%, #409eff 100%);
  margin: 0;
  padding: 18px 22px;
}

.held-dialog :deep(.el-dialog__title) {
  color: #fff;
  font-weight: 600;
}

.held-dialog :deep(.el-dialog__headerbtn .el-dialog__close) {
  color: #fff;
}

.held-dialog :deep(.el-dialog__body) {
  padding: 18px 20px;
  overflow-y: auto;
  max-height: calc(100vh - 180px);
}

.held-content {
  min-height: 200px;
}

.held-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.held-card {
  display: flex;
  align-items: center;
  padding: 16px;
  background: #f8fbff;
  border: 1px solid #e7edf9;
  border-radius: 12px;
  transition: all 0.3s;
}

.held-card:hover {
  background: #eff6ff;
  box-shadow: 0 8px 20px rgba(64, 158, 255, 0.14);
}

.held-info {
  flex: 1;
}

.held-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.held-no {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.held-details {
  display: flex;
  gap: 20px;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #909399;
}

.held-amount {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  margin-right: 24px;
}

.amount-label {
  font-size: 12px;
  color: #909399;
}

.amount-value {
  font-size: 20px;
  font-weight: 700;
  color: #f56c6c;
}

.held-actions {
  display: flex;
  gap: 8px;
}

.held-actions .el-button {
  border-radius: 8px;
}

@media (max-width: 900px) {
  .held-dialog :deep(.el-dialog) {
    width: calc(100vw - 20px) !important;
    max-height: calc(100vh - 20px);
    border-radius: 14px;
  }

  .held-dialog :deep(.el-dialog__body) {
    padding: 12px;
  }

  .held-card {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .held-amount {
    align-items: flex-start;
    margin-right: 0;
  }

  .held-actions {
    width: 100%;
    justify-content: flex-end;
  }
}
</style>

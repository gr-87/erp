<template>
  <el-drawer v-model="visible" title="交班详情" size="500px">
    <el-descriptions :column="2" border v-if="detail">
      <el-descriptions-item label="班次号">{{ detail.shiftNo }}</el-descriptions-item>
      <el-descriptions-item label="门店">{{ detail.warehouseName }}</el-descriptions-item>
      <el-descriptions-item label="收银员">{{ detail.cashierName }}</el-descriptions-item>
      <el-descriptions-item label="状态">
        <el-tag :type="detail.status === 0 ? 'success' : 'info'" size="small">{{ detail.statusName }}</el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="开始时间">{{ detail.startTime }}</el-descriptions-item>
      <el-descriptions-item label="结束时间">{{ detail.endTime || '-' }}</el-descriptions-item>
      <el-descriptions-item label="期初金额">¥{{ detail.openingAmount?.toFixed(2) }}</el-descriptions-item>
      <el-descriptions-item label="销售金额">¥{{ detail.saleAmount?.toFixed(2) }}</el-descriptions-item>
      <el-descriptions-item label="销售笔数">{{ detail.saleCount }}</el-descriptions-item>
      <el-descriptions-item label="退货金额">¥{{ detail.returnAmount?.toFixed(2) }}</el-descriptions-item>
      <el-descriptions-item label="退货笔数">{{ detail.returnCount }}</el-descriptions-item>
      <el-descriptions-item label="现金收款">¥{{ detail.cashAmount?.toFixed(2) }}</el-descriptions-item>
      <el-descriptions-item label="实际现金" v-if="detail.status === 1">¥{{ detail.actualAmount?.toFixed(2) }}</el-descriptions-item>
      <el-descriptions-item label="差异金额" v-if="detail.status === 1">
        <span :class="getDiffClass(detail.difference)">
          {{ detail.difference > 0 ? '+' : '' }}{{ detail.difference?.toFixed(2) }}
        </span>
      </el-descriptions-item>
      <el-descriptions-item label="备注" :span="2">{{ detail.remark || '-' }}</el-descriptions-item>
    </el-descriptions>
  </el-drawer>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { getShiftById } from '@/api/pos/shift'
import type { ShiftVO } from '@/types/pos'

const visible = ref(false)
const detail = ref<ShiftVO | null>(null)

const getDiffClass = (diff: number) => {
  if (diff > 0) return 'text-success'
  if (diff < 0) return 'text-danger'
  return ''
}

const open = async (id: number) => {
  const res = await getShiftById(id)
  detail.value = res
  visible.value = true
}

defineExpose({ open })
</script>

<style scoped>
.text-success {
  color: #67c23a;
  font-weight: bold;
}
.text-danger {
  color: #f56c6c;
  font-weight: bold;
}
</style>

<template>
  <el-drawer v-model="visible" title="零售单详情" size="700px">
    <el-descriptions :column="2" border v-if="detail">
      <el-descriptions-item label="零售单号">{{ detail.saleNo }}</el-descriptions-item>
      <el-descriptions-item label="门店">{{ detail.warehouseName }}</el-descriptions-item>
      <el-descriptions-item label="销售时间">{{ detail.saleTime }}</el-descriptions-item>
      <el-descriptions-item label="收银员">{{ detail.cashierName }}</el-descriptions-item>
      <el-descriptions-item label="会员">{{ detail.memberName || '-' }}</el-descriptions-item>
      <el-descriptions-item label="状态">
        <el-tag :type="getStatusType(detail.status)" size="small">{{ detail.statusName }}</el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="商品金额">¥{{ detail.totalAmount?.toFixed(2) }}</el-descriptions-item>
      <el-descriptions-item label="优惠金额">¥{{ detail.discountAmount?.toFixed(2) }}</el-descriptions-item>
      <el-descriptions-item label="应收金额">¥{{ detail.receivableAmount?.toFixed(2) }}</el-descriptions-item>
      <el-descriptions-item label="实收金额">¥{{ detail.receivedAmount?.toFixed(2) }}</el-descriptions-item>
      <el-descriptions-item label="找零金额">¥{{ detail.changeAmount?.toFixed(2) }}</el-descriptions-item>
      <el-descriptions-item label="备注">{{ detail.remark || '-' }}</el-descriptions-item>
    </el-descriptions>

    <el-divider content-position="left">商品明细</el-divider>
    <el-table :data="detail?.items || []" border size="small">
      <el-table-column prop="goodsCode" label="商品编码" width="100" />
      <el-table-column prop="goodsName" label="商品名称" min-width="120" />
      <el-table-column prop="spec" label="规格" width="80" />
      <el-table-column prop="unitName" label="单位" width="60" align="center" />
      <el-table-column prop="qty" label="数量" width="70" align="right" />
      <el-table-column prop="price" label="单价" width="80" align="right">
        <template #default="{ row }">¥{{ row.price?.toFixed(2) }}</template>
      </el-table-column>
      <el-table-column prop="amount" label="金额" width="90" align="right">
        <template #default="{ row }">¥{{ row.amount?.toFixed(2) }}</template>
      </el-table-column>
    </el-table>

    <el-divider content-position="left">支付明细</el-divider>
    <el-table :data="detail?.payments || []" border size="small">
      <el-table-column prop="paymentMethodName" label="支付方式" width="120" />
      <el-table-column prop="amount" label="支付金额" width="120" align="right">
        <template #default="{ row }">¥{{ row.amount?.toFixed(2) }}</template>
      </el-table-column>
      <el-table-column prop="paymentNo" label="流水号" min-width="150" />
      <el-table-column prop="paymentTime" label="支付时间" width="160" />
    </el-table>
  </el-drawer>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { getPosSaleById } from '@/api/pos/sale'
import type { PosSaleDetailVO } from '@/types/pos'

const visible = ref(false)
const detail = ref<PosSaleDetailVO | null>(null)

const getStatusType = (status: number) => {
  const map: Record<number, string> = {
    0: 'warning',
    1: 'success',
    2: 'danger'
  }
  return map[status] || 'info'
}

const open = async (id: number) => {
  const res = await getPosSaleById(id)
  detail.value = res
  visible.value = true
}

defineExpose({ open })
</script>

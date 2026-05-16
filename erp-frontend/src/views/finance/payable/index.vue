<template>
  <div class="page-container">
    <!-- 搜索区域 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="供应商">
          <el-select v-model="queryParams.supplierId" placeholder="请选择" clearable style="width: 200px">
            <el-option v-for="item in supplierList" :key="item.id" :label="item.supplierName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 120px">
            <el-option label="未付" :value="0" />
            <el-option label="部分付" :value="1" />
            <el-option label="已付清" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="单据日期">
          <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD" style="width: 240px" />
        </el-form-item>
        <el-form-item label="仅逾期">
          <el-switch v-model="queryParams.overdue" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 账龄分析 -->
    <el-card shadow="never" class="aging-card">
      <template #header>
        <span>应付账龄分析</span>
      </template>
      <el-row :gutter="20">
        <el-col :span="4">
          <el-statistic title="未到期" :value="agingData.notDue" :precision="2" prefix="¥" />
        </el-col>
        <el-col :span="4">
          <el-statistic title="1-30天" :value="agingData.days1To30" :precision="2" prefix="¥" />
        </el-col>
        <el-col :span="4">
          <el-statistic title="31-60天" :value="agingData.days31To60" :precision="2" prefix="¥" class="warning" />
        </el-col>
        <el-col :span="4">
          <el-statistic title="61-90天" :value="agingData.days61To90" :precision="2" prefix="¥" class="danger" />
        </el-col>
        <el-col :span="4">
          <el-statistic title="90天以上" :value="agingData.daysOver90" :precision="2" prefix="¥" class="danger" />
        </el-col>
        <el-col :span="4">
          <el-statistic title="合计" :value="agingData.total" :precision="2" prefix="¥" />
        </el-col>
      </el-row>
    </el-card>

    <!-- 数据表格 -->
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>应付账款列表</span>
          <el-button type="primary" @click="handleCreatePayment" v-permission="'fin:payment:add'">新增付款</el-button>
        </div>
      </template>
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="payableNo" label="应付单号" width="160" />
        <el-table-column prop="supplierName" label="供应商" min-width="150" />
        <el-table-column prop="billNo" label="来源单号" width="160" />
        <el-table-column prop="billDate" label="单据日期" width="110" />
        <el-table-column prop="payableAmount" label="应付金额" width="120" align="right">
          <template #default="{ row }">
            <span class="amount">¥{{ row.payableAmount?.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="paidAmount" label="已付金额" width="120" align="right">
          <template #default="{ row }">
            <span>¥{{ row.paidAmount?.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="unpaidAmount" label="未付金额" width="120" align="right">
          <template #default="{ row }">
            <span :class="{ 'text-danger': row.unpaidAmount > 0 }">¥{{ row.unpaidAmount?.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="dueDate" label="到期日期" width="110">
          <template #default="{ row }">
            <span :class="{ 'text-danger': isOverdue(row.dueDate) && row.status !== 2 }">{{ row.dueDate }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-container">
        <el-pagination v-model:current-page="queryParams.pageNum" v-model:page-size="queryParams.pageSize" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next, jumper" @size-change="handleQuery" @current-change="handleQuery" />
      </div>
    </el-card>

    <!-- 付款表单弹窗 -->
    <PaymentForm v-model:visible="paymentFormVisible" @success="handleQuery" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { getPayableList, getPayableAging } from '@/api/finance/payable'
import { getSupplierList } from '@/api/base/supplier'
import type { Payable, AgingAnalysis } from '@/types/finance'
import PaymentForm from './PaymentForm.vue'

const loading = ref(false)
const tableData = ref<Payable[]>([])
const total = ref(0)
const supplierList = ref<any[]>([])
const dateRange = ref<string[]>([])
const paymentFormVisible = ref(false)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  supplierId: undefined as number | undefined,
  status: undefined as number | undefined,
  startDate: undefined as string | undefined,
  endDate: undefined as string | undefined,
  overdue: false
})

const agingData = ref<AgingAnalysis>({
  notDue: 0,
  days1To30: 0,
  days31To60: 0,
  days61To90: 0,
  daysOver90: 0,
  total: 0
})

watch(dateRange, (val) => {
  queryParams.startDate = val?.[0]
  queryParams.endDate = val?.[1]
})

const handleQuery = async () => {
  loading.value = true
  try {
    const res = await getPayableList(queryParams)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  queryParams.supplierId = undefined
  queryParams.status = undefined
  queryParams.startDate = undefined
  queryParams.endDate = undefined
  queryParams.overdue = false
  dateRange.value = []
  queryParams.pageNum = 1
  handleQuery()
}

const loadAging = async () => {
  try {
    const res = await getPayableAging()
    agingData.value = res.data || agingData.value
  } catch (e) {
    console.error(e)
  }
}

const loadSupplierList = async () => {
  try {
    const res = await getSupplierList({ pageNum: 1, pageSize: 1000 })
    supplierList.value = res.list || []
  } catch (error) {
    console.error('获取供应商列表失败', error)
  }
}

const handleCreatePayment = () => {
  paymentFormVisible.value = true
}

const getStatusType = (status: number) => {
  const map: Record<number, string> = { 0: 'danger', 1: 'warning', 2: 'success' }
  return map[status] || 'info'
}

const getStatusText = (status: number) => {
  const map: Record<number, string> = { 0: '未付', 1: '部分付', 2: '已付清' }
  return map[status] || '未知'
}

const isOverdue = (dueDate: string) => {
  if (!dueDate) return false
  return new Date(dueDate) < new Date()
}

onMounted(() => {
  handleQuery()
  loadAging()
  loadSupplierList()
})
</script>

<style scoped lang="scss">
.page-container {
  padding: 20px;
}
.search-card, .aging-card {
  margin-bottom: 16px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.pagination-container {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
.amount {
  font-weight: 600;
}
.text-danger {
  color: #f56c6c;
}
.warning :deep(.el-statistic__number) {
  color: #e6a23c;
}
.danger :deep(.el-statistic__number) {
  color: #f56c6c;
}
</style>

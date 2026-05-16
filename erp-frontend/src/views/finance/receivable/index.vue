<template>
  <div class="page-container">
    <!-- 搜索区域 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="客户">
          <el-select v-model="queryParams.customerId" placeholder="请选择" clearable filterable style="width: 200px">
            <el-option v-for="item in customerList" :key="item.id" :label="item.customerName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 120px">
            <el-option label="未收" :value="0" />
            <el-option label="部分收" :value="1" />
            <el-option label="已收清" :value="2" />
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
      <template #header><span>应收账龄分析</span></template>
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
          <span>应收账款列表</span>
          <el-button type="primary" @click="handleCreateReceipt" v-permission="'fin:receipt:add'">新增收款</el-button>
        </div>
      </template>
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="receivableNo" label="应收单号" width="160" />
        <el-table-column prop="customerName" label="客户" min-width="150" />
        <el-table-column prop="billNo" label="来源单号" width="160" />
        <el-table-column prop="billDate" label="单据日期" width="110" />
        <el-table-column prop="receivableAmount" label="应收金额" width="120" align="right">
          <template #default="{ row }">
            <span class="amount">¥{{ row.receivableAmount?.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="receivedAmount" label="已收金额" width="120" align="right">
          <template #default="{ row }">¥{{ row.receivedAmount?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="unreceiveAmount" label="未收金额" width="120" align="right">
          <template #default="{ row }">
            <span :class="{ 'text-danger': row.unreceiveAmount > 0 }">¥{{ row.unreceiveAmount?.toFixed(2) }}</span>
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

    <ReceiptForm v-model:visible="receiptFormVisible" @success="handleQuery" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { getReceivableList, getReceivableAging } from '@/api/finance/receivable'
import { getCustomerList } from '@/api/base/customer'
import type { Receivable, AgingAnalysis } from '@/types/finance'
import ReceiptForm from './ReceiptForm.vue'

const loading = ref(false)
const tableData = ref<Receivable[]>([])
const total = ref(0)
const customerList = ref<any[]>([])
const dateRange = ref<string[]>([])
const receiptFormVisible = ref(false)

const queryParams = reactive({
  pageNum: 1, pageSize: 10,
  customerId: undefined as number | undefined,
  status: undefined as number | undefined,
  startDate: undefined as string | undefined,
  endDate: undefined as string | undefined,
  overdue: false
})

const agingData = ref<AgingAnalysis>({ notDue: 0, days1To30: 0, days31To60: 0, days61To90: 0, daysOver90: 0, total: 0 })

watch(dateRange, (val) => { queryParams.startDate = val?.[0]; queryParams.endDate = val?.[1] })

const handleQuery = async () => {
  loading.value = true
  try {
    const res = await getReceivableList(queryParams)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}

const resetQuery = () => {
  queryParams.customerId = undefined; queryParams.status = undefined
  queryParams.startDate = undefined; queryParams.endDate = undefined
  queryParams.overdue = false; dateRange.value = []; queryParams.pageNum = 1
  handleQuery()
}

const loadAging = async () => {
  try { const res = await getReceivableAging(); agingData.value = res.data || agingData.value } catch (e) { console.error(e) }
}

const loadCustomers = async () => {
  try {
    const res = await getCustomerList({ pageNum: 1, pageSize: 1000 })
    customerList.value = res.list || []
  } catch (error) {
    console.error('获取客户列表失败', error)
  }
}

const handleCreateReceipt = () => { receiptFormVisible.value = true }
const getStatusType = (status: number) => ({ 0: 'danger', 1: 'warning', 2: 'success' }[status] || 'info')
const getStatusText = (status: number) => ({ 0: '未收', 1: '部分收', 2: '已收清' }[status] || '未知')
const isOverdue = (dueDate: string) => dueDate && new Date(dueDate) < new Date()

onMounted(() => { handleQuery(); loadAging(); loadCustomers() })
</script>

<style scoped lang="scss">
.page-container { padding: 20px; }
.search-card, .aging-card { margin-bottom: 16px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.pagination-container { margin-top: 16px; display: flex; justify-content: flex-end; }
.amount { font-weight: 600; }
.text-danger { color: #f56c6c; }
.warning :deep(.el-statistic__number) { color: #e6a23c; }
.danger :deep(.el-statistic__number) { color: #f56c6c; }
</style>

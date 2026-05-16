<template>
  <div class="page-container">
    <!-- 搜索区域 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="费用单号">
          <el-input v-model="queryParams.expenseNo" placeholder="请输入" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item label="费用类型">
          <el-select v-model="queryParams.expenseTypeId" placeholder="请选择" clearable style="width: 150px">
            <el-option v-for="item in expenseTypeList" :key="item.id" :label="item.typeName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 120px">
            <el-option label="待审核" :value="0" />
            <el-option label="已审核" :value="1" />
            <el-option label="已驳回" :value="2" />
            <el-option label="已支付" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="费用日期">
          <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD" style="width: 240px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>费用单列表</span>
          <el-button type="primary" @click="handleAdd" v-permission="'fin:expense:add'">新增费用</el-button>
        </div>
      </template>
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="expenseNo" label="费用单号" width="160" />
        <el-table-column prop="expenseTypeName" label="费用类型" width="120" />
        <el-table-column prop="expenseDate" label="费用日期" width="110" />
        <el-table-column prop="amount" label="金额" width="120" align="right">
          <template #default="{ row }">
            <span class="amount">¥{{ row.amount?.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="applicantName" label="申请人" width="100" />
        <el-table-column prop="description" label="费用说明" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看</el-button>
            <el-button link type="primary" @click="handleAudit(row)" v-if="row.status === 0" v-permission="'fin:expense:audit'">审核</el-button>
            <el-button link type="success" @click="handlePay(row)" v-if="row.status === 1" v-permission="'fin:expense:audit'">支付</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-container">
        <el-pagination v-model:current-page="queryParams.pageNum" v-model:page-size="queryParams.pageSize" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next, jumper" @size-change="handleQuery" @current-change="handleQuery" />
      </div>
    </el-card>

    <ExpenseForm v-model:visible="formVisible" :expense-id="currentId" :mode="formMode" @success="handleQuery" />
    <AuditDialog v-model="auditVisible" :id="currentId" title="费用审核" @confirm="handleAuditConfirm" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getExpenseList, getExpenseTypes, auditExpense, payExpense } from '@/api/finance/expense'
import type { Expense, ExpenseType } from '@/types/finance'
import ExpenseForm from './ExpenseForm.vue'
import AuditDialog from '@/views/purchase/components/AuditDialog.vue'

const loading = ref(false)
const tableData = ref<Expense[]>([])
const total = ref(0)
const expenseTypeList = ref<ExpenseType[]>([])
const dateRange = ref<string[]>([])
const formVisible = ref(false)
const auditVisible = ref(false)
const currentId = ref<number>()
const formMode = ref<'add' | 'view'>('add')

const queryParams = reactive({
  pageNum: 1, pageSize: 10,
  expenseNo: '', expenseTypeId: undefined as number | undefined,
  status: undefined as number | undefined,
  startDate: undefined as string | undefined, endDate: undefined as string | undefined
})

watch(dateRange, (val) => { queryParams.startDate = val?.[0]; queryParams.endDate = val?.[1] })

const handleQuery = async () => {
  loading.value = true
  try {
    const res = await getExpenseList(queryParams)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}

const resetQuery = () => {
  queryParams.expenseNo = ''; queryParams.expenseTypeId = undefined
  queryParams.status = undefined; queryParams.startDate = undefined
  queryParams.endDate = undefined; dateRange.value = []; queryParams.pageNum = 1
  handleQuery()
}

const loadExpenseTypes = async () => {
  try { const res = await getExpenseTypes(); expenseTypeList.value = res.data || [] } catch (e) { console.error(e) }
}

const handleAdd = () => { currentId.value = undefined; formMode.value = 'add'; formVisible.value = true }
const handleView = (row: Expense) => { currentId.value = row.id; formMode.value = 'view'; formVisible.value = true }
const handleAudit = (row: Expense) => { currentId.value = row.id; auditVisible.value = true }

const handleAuditConfirm = async (approved: boolean, remark: string) => {
  try {
    await auditExpense(currentId.value!, approved, remark)
    ElMessage.success(approved ? '审核通过' : '已驳回')
    auditVisible.value = false; handleQuery()
  } catch (e) { console.error(e) }
}

const handlePay = async (row: Expense) => {
  await ElMessageBox.confirm('确认已完成支付？', '提示', { type: 'warning' })
  try {
    await payExpense(row.id)
    ElMessage.success('支付成功')
    handleQuery()
  } catch (e) { console.error(e) }
}

const getStatusType = (status: number) => ({ 0: 'warning', 1: 'primary', 2: 'danger', 3: 'success' }[status] || 'info')
const getStatusText = (status: number) => ({ 0: '待审核', 1: '已审核', 2: '已驳回', 3: '已支付' }[status] || '未知')

onMounted(() => { handleQuery(); loadExpenseTypes() })
</script>

<style scoped lang="scss">
.page-container { padding: 20px; }
.search-card { margin-bottom: 16px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.pagination-container { margin-top: 16px; display: flex; justify-content: flex-end; }
.amount { font-weight: 600; }
</style>

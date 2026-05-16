<template>
  <div class="sale-order">
    <!-- 搜索表单 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="订单号">
          <el-input v-model="queryParams.orderNo" placeholder="请输入" clearable 
                    @keyup.enter="handleSearch" style="width: 160px" />
        </el-form-item>
        <el-form-item label="客户">
          <el-select v-model="queryParams.customerId" placeholder="请选择" clearable filterable style="width: 180px">
            <el-option v-for="item in customerList" :key="item.id" 
                       :label="item.customerName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 120px">
            <el-option label="草稿" :value="0" />
            <el-option label="待审核" :value="1" />
            <el-option label="已审核" :value="2" />
            <el-option label="部分发货" :value="3" />
            <el-option label="已发货" :value="4" />
            <el-option label="已完成" :value="5" />
            <el-option label="已关闭" :value="6" />
          </el-select>
        </el-form-item>
        <el-form-item label="订单日期">
          <el-date-picker v-model="dateRange" type="daterange" 
                          start-placeholder="开始日期" end-placeholder="结束日期"
                          value-format="YYYY-MM-DD" style="width: 240px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon> 搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon> 重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>销售订单列表</span>
          <el-button type="primary" v-permission="'sale:order:add'" @click="handleAdd">
            <el-icon><Plus /></el-icon> 新增订单
          </el-button>
        </div>
      </template>
      
      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="orderNo" label="订单号" width="180">
          <template #default="{ row }">
            <el-link type="primary" @click="handleView(row)">{{ row.orderNo }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="customerName" label="客户" min-width="150" show-overflow-tooltip />
        <el-table-column prop="orderDate" label="订单日期" width="110" align="center" />
        <el-table-column prop="totalQty" label="总数量" width="90" align="right" />
        <el-table-column prop="receivableAmount" label="应收金额" width="120" align="right">
          <template #default="{ row }">¥{{ row.receivableAmount?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="receivedAmount" label="已收金额" width="120" align="right">
          <template #default="{ row }">¥{{ row.receivedAmount?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="订单状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ row.statusName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="paymentStatus" label="付款状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getPaymentStatusType(row.paymentStatus)" size="small">
              {{ row.paymentStatusName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看</el-button>
            <el-button link type="primary" v-if="row.status === 0" 
                       v-permission="'sale:order:edit'" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="primary" v-if="row.status === 0" 
                       v-permission="'sale:order:edit'" @click="handleSubmit(row)">提交</el-button>
            <el-button link type="success" v-if="row.status === 1" 
                       v-permission="'sale:order:audit'" @click="handleAudit(row)">审核</el-button>
            <el-button link type="warning" v-if="row.status === 2 || row.status === 3" 
                       v-permission="'sale:delivery:add'" @click="handleDelivery(row)">发货</el-button>
            <el-button link type="danger" v-if="row.status === 0" 
                       v-permission="'sale:order:delete'" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-wrapper">
        <el-pagination 
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total" 
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData" />
      </div>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <OrderForm 
      v-model="formVisible" 
      :order-id="currentOrderId"
      :mode="formMode"
      @success="loadData" />

    <!-- 审核弹窗 -->
    <AuditDialog
      v-model="auditVisible"
      title="审核销售订单"
      @confirm="handleAuditConfirm" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import { getOrderList, deleteOrder, submitOrder, auditOrder } from '@/api/sale/order'
import { getAllCustomers } from '@/api/base/customer'
import type { SaleOrderVO, SaleOrderQueryDTO } from '@/types/sale'
import type { BaseCustomer } from '@/types/base'
import OrderForm from './OrderForm.vue'
import AuditDialog from '../components/AuditDialog.vue'

const router = useRouter()

// 查询参数
const queryParams = ref<SaleOrderQueryDTO>({
  pageNum: 1,
  pageSize: 10,
  orderNo: '',
  customerId: undefined,
  status: undefined,
  startDate: undefined,
  endDate: undefined
})

// 日期范围
const dateRange = ref<string[]>([])

// 监听日期范围变化
watch(dateRange, (val) => {
  if (val && val.length === 2) {
    queryParams.value.startDate = val[0]
    queryParams.value.endDate = val[1]
  } else {
    queryParams.value.startDate = undefined
    queryParams.value.endDate = undefined
  }
})

// 表格数据
const tableData = ref<SaleOrderVO[]>([])
const total = ref(0)
const loading = ref(false)

// 客户列表
const customerList = ref<BaseCustomer[]>([])

// 弹窗控制
const formVisible = ref(false)
const formMode = ref<'add' | 'edit' | 'view'>('add')
const currentOrderId = ref<number | undefined>()

// 审核弹窗
const auditVisible = ref(false)
const auditingOrder = ref<SaleOrderVO | null>(null)

// 获取状态标签类型
function getStatusType(status: number) {
  const types: Record<number, string> = {
    0: 'info', 1: 'warning', 2: 'success', 3: 'primary', 4: 'success', 5: 'success', 6: 'info'
  }
  return types[status] || 'info'
}

// 获取付款状态标签类型
function getPaymentStatusType(status: number) {
  const types: Record<number, string> = { 0: 'danger', 1: 'warning', 2: 'success' }
  return types[status] || 'info'
}

// 加载数据
async function loadData() {
  loading.value = true
  try {
    const res = await getOrderList(queryParams.value)
    tableData.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

// 加载客户列表
async function loadCustomers() {
  try {
    customerList.value = await getAllCustomers()
  } catch (error) {
    console.error('加载客户列表失败:', error)
  }
}

// 搜索
function handleSearch() {
  queryParams.value.pageNum = 1
  loadData()
}

// 重置
function handleReset() {
  queryParams.value = {
    pageNum: 1, pageSize: 10, orderNo: '', customerId: undefined,
    status: undefined, startDate: undefined, endDate: undefined
  }
  dateRange.value = []
  loadData()
}

// 新增
function handleAdd() {
  currentOrderId.value = undefined
  formMode.value = 'add'
  formVisible.value = true
}

// 查看
function handleView(row: SaleOrderVO) {
  currentOrderId.value = row.id
  formMode.value = 'view'
  formVisible.value = true
}

// 编辑
function handleEdit(row: SaleOrderVO) {
  currentOrderId.value = row.id
  formMode.value = 'edit'
  formVisible.value = true
}

// 提交
async function handleSubmit(row: SaleOrderVO) {
  try {
    await ElMessageBox.confirm(`确定要提交订单「${row.orderNo}」吗？提交后将进入审核流程。`, '提示', { type: 'warning' })
    await submitOrder(row.id)
    ElMessage.success('提交成功')
    loadData()
  } catch (error: any) {
    if (error !== 'cancel' && error?.message !== 'cancel') {
      console.error('提交失败:', error)
    }
  }
}

// 审核
function handleAudit(row: SaleOrderVO) {
  auditingOrder.value = row
  auditVisible.value = true
}

// 审核确认
async function handleAuditConfirm(approved: boolean, remark: string) {
  if (!auditingOrder.value) return
  try {
    await auditOrder(auditingOrder.value.id, approved, remark)
    ElMessage.success(approved ? '审核通过' : '已驳回')
    auditVisible.value = false
    loadData()
  } catch (error) {
    console.error('审核失败:', error)
  }
}

// 发货
function handleDelivery(row: SaleOrderVO) {
  router.push({ path: '/sale/delivery', query: { orderId: row.id } })
}

// 删除
async function handleDelete(row: SaleOrderVO) {
  try {
    await ElMessageBox.confirm(`确定要删除订单「${row.orderNo}」吗？`, '提示', { type: 'warning' })
    await deleteOrder(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error: any) {
    if (error !== 'cancel' && error?.message !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

onMounted(() => {
  loadData()
  loadCustomers()
})
</script>

<style scoped lang="scss">
.sale-order {
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.search-card {
  :deep(.el-card__body) { padding-bottom: 0; }
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>

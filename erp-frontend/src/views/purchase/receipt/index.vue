<template>
  <div class="purchase-receipt">
    <!-- 搜索表单 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="入库单号">
          <el-input v-model="queryParams.receiptNo" placeholder="请输入" clearable 
                    @keyup.enter="handleSearch" style="width: 160px" />
        </el-form-item>
        <el-form-item label="订单号">
          <el-input v-model="queryParams.orderNo" placeholder="请输入" clearable 
                    @keyup.enter="handleSearch" style="width: 160px" />
        </el-form-item>
        <el-form-item label="供应商">
          <el-select v-model="queryParams.supplierId" placeholder="请选择" clearable filterable style="width: 180px">
            <el-option v-for="item in supplierList" :key="item.id" 
                       :label="item.supplierName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="仓库">
          <el-select v-model="queryParams.warehouseId" placeholder="请选择" clearable style="width: 150px">
            <el-option v-for="item in warehouseList" :key="item.id" 
                       :label="item.warehouseName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 120px">
            <el-option label="草稿" :value="0" />
            <el-option label="已确认" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item label="入库日期">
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
          <span>采购入库列表</span>
          <el-button type="primary" v-permission="'pur:receipt:add'" @click="handleAdd">
            <el-icon><Plus /></el-icon> 新增入库
          </el-button>
        </div>
      </template>
      
      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="receiptNo" label="入库单号" width="180">
          <template #default="{ row }">
            <el-link type="primary" @click="handleView(row)">{{ row.receiptNo }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="orderNo" label="采购订单号" width="180" />
        <el-table-column prop="supplierName" label="供应商" min-width="150" show-overflow-tooltip />
        <el-table-column prop="warehouseName" label="仓库" width="120" />
        <el-table-column prop="receiptDate" label="入库日期" width="110" align="center" />
        <el-table-column prop="totalQty" label="总数量" width="90" align="right" />
        <el-table-column prop="totalAmount" label="总金额" width="120" align="right">
          <template #default="{ row }">¥{{ row.totalAmount?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.statusName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="150" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看</el-button>
            <el-button link type="success" v-if="row.status === 0" 
                       v-permission="'pur:receipt:confirm'" @click="handleConfirm(row)">确认</el-button>
            <el-button link type="danger" v-if="row.status === 0" 
                       v-permission="'pur:receipt:delete'" @click="handleDelete(row)">删除</el-button>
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

    <!-- 新增/查看弹窗 -->
    <ReceiptForm 
      v-model="formVisible" 
      :receipt-id="currentReceiptId"
      :order-id="presetOrderId"
      :mode="formMode"
      @success="loadData" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import { getReceiptList, deleteReceipt, confirmReceipt } from '@/api/purchase/receipt'
import { getAllSuppliers } from '@/api/base/supplier'
import { getAllWarehouses } from '@/api/base/warehouse'
import type { PurReceiptVO, PurReceiptQueryDTO } from '@/types/purchase'
import type { BaseSupplier, BaseWarehouse } from '@/types/base'
import ReceiptForm from './ReceiptForm.vue'

const route = useRoute()

// 查询参数
const queryParams = ref<PurReceiptQueryDTO>({
  pageNum: 1,
  pageSize: 10,
  receiptNo: '',
  orderNo: '',
  supplierId: undefined,
  warehouseId: undefined,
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
const tableData = ref<PurReceiptVO[]>([])
const total = ref(0)
const loading = ref(false)

// 下拉数据
const supplierList = ref<BaseSupplier[]>([])
const warehouseList = ref<BaseWarehouse[]>([])

// 弹窗控制
const formVisible = ref(false)
const formMode = ref<'add' | 'view'>('add')
const currentReceiptId = ref<number | undefined>()
const presetOrderId = ref<number | undefined>()

// 加载数据
async function loadData() {
  loading.value = true
  try {
    const res = await getReceiptList(queryParams.value)
    tableData.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

// 加载下拉数据
async function loadBaseData() {
  try {
    const [suppliers, warehouses] = await Promise.all([
      getAllSuppliers(),
      getAllWarehouses()
    ])
    supplierList.value = suppliers
    warehouseList.value = warehouses
  } catch (error) {
    console.error('加载基础数据失败:', error)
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
    pageNum: 1,
    pageSize: 10,
    receiptNo: '',
    orderNo: '',
    supplierId: undefined,
    warehouseId: undefined,
    status: undefined,
    startDate: undefined,
    endDate: undefined
  }
  dateRange.value = []
  loadData()
}

// 新增
function handleAdd() {
  currentReceiptId.value = undefined
  presetOrderId.value = undefined
  formMode.value = 'add'
  formVisible.value = true
}

// 查看
function handleView(row: PurReceiptVO) {
  currentReceiptId.value = row.id
  presetOrderId.value = undefined
  formMode.value = 'view'
  formVisible.value = true
}

// 确认入库
async function handleConfirm(row: PurReceiptVO) {
  try {
    await ElMessageBox.confirm(
      `确定要确认入库单「${row.receiptNo}」吗？确认后将增加库存并生成应付账款。`, 
      '提示', 
      { type: 'warning' }
    )
    await confirmReceipt(row.id)
    ElMessage.success('确认成功')
    loadData()
  } catch (error: any) {
    if (error !== 'cancel' && error?.message !== 'cancel') {
      console.error('确认失败:', error)
    }
  }
}

// 删除
async function handleDelete(row: PurReceiptVO) {
  try {
    await ElMessageBox.confirm(`确定要删除入库单「${row.receiptNo}」吗？`, '提示', {
      type: 'warning'
    })
    await deleteReceipt(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error: any) {
    if (error !== 'cancel' && error?.message !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

// 检查路由参数，如果有orderId则打开新增弹窗
function checkRouteParams() {
  const orderId = route.query.orderId
  if (orderId) {
    presetOrderId.value = Number(orderId)
    currentReceiptId.value = undefined
    formMode.value = 'add'
    formVisible.value = true
  }
}

onMounted(() => {
  loadData()
  loadBaseData()
  checkRouteParams()
})
</script>

<style scoped lang="scss">
.purchase-receipt {
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.search-card {
  :deep(.el-card__body) {
    padding-bottom: 0;
  }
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

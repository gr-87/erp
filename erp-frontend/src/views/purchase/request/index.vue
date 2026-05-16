<template>
  <div class="purchase-request">
    <!-- 搜索表单 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="申请单号">
          <el-input v-model="queryParams.requestNo" placeholder="请输入" clearable 
                    @keyup.enter="handleSearch" style="width: 160px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 120px">
            <el-option label="草稿" :value="0" />
            <el-option label="待审核" :value="1" />
            <el-option label="已审核" :value="2" />
            <el-option label="已驳回" :value="3" />
            <el-option label="已转订单" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="申请日期">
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
          <span>采购申请列表</span>
          <el-button type="primary" v-permission="'pur:request:add'" @click="handleAdd">
            <el-icon><Plus /></el-icon> 新增申请
          </el-button>
        </div>
      </template>
      
      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="requestNo" label="申请单号" width="180">
          <template #default="{ row }">
            <el-link type="primary" @click="handleView(row)">{{ row.requestNo }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="requestDate" label="申请日期" width="110" align="center" />
        <el-table-column prop="expectDate" label="期望到货" width="110" align="center" />
        <el-table-column prop="applicantName" label="申请人" width="100" />
        <el-table-column prop="deptName" label="部门" width="120" />
        <el-table-column prop="totalAmount" label="总金额" width="120" align="right">
          <template #default="{ row }">¥{{ row.totalAmount?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ row.statusName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看</el-button>
            <el-button link type="primary" v-if="row.status === 0" 
                       v-permission="'pur:request:edit'" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="primary" v-if="row.status === 0" 
                       v-permission="'pur:request:edit'" @click="handleSubmit(row)">提交</el-button>
            <el-button link type="success" v-if="row.status === 1" 
                       v-permission="'pur:request:audit'" @click="handleAudit(row)">审核</el-button>
            <el-button link type="warning" v-if="row.status === 2" 
                       v-permission="'pur:order:add'" @click="handleToOrder(row)">转订单</el-button>
            <el-button link type="danger" v-if="row.status === 0" 
                       v-permission="'pur:request:delete'" @click="handleDelete(row)">删除</el-button>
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
    <RequestForm 
      v-model="formVisible" 
      :request-id="currentRequestId"
      :mode="formMode"
      @success="loadData" />

    <!-- 审核弹窗 -->
    <AuditDialog
      v-model="auditVisible"
      title="审核采购申请"
      @confirm="handleAuditConfirm" />

    <!-- 转订单弹窗 -->
    <ToOrderDialog
      v-model="toOrderVisible"
      :request-id="toOrderRequestId"
      @success="loadData" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import { getRequestList, deleteRequest, submitRequest, auditRequest } from '@/api/purchase/request'
import type { PurRequestVO, PurRequestQueryDTO } from '@/types/purchase'
import RequestForm from './RequestForm.vue'
import AuditDialog from '../components/AuditDialog.vue'
import ToOrderDialog from './ToOrderDialog.vue'

// 查询参数
const queryParams = ref<PurRequestQueryDTO>({
  pageNum: 1,
  pageSize: 10,
  requestNo: '',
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
const tableData = ref<PurRequestVO[]>([])
const total = ref(0)
const loading = ref(false)

// 弹窗控制
const formVisible = ref(false)
const formMode = ref<'add' | 'edit' | 'view'>('add')
const currentRequestId = ref<number | undefined>()

// 审核弹窗
const auditVisible = ref(false)
const auditingRequest = ref<PurRequestVO | null>(null)

// 转订单弹窗
const toOrderVisible = ref(false)
const toOrderRequestId = ref<number | undefined>()

// 获取状态标签类型
function getStatusType(status: number) {
  const types: Record<number, string> = {
    0: 'info',
    1: 'warning',
    2: 'success',
    3: 'danger',
    4: 'primary'
  }
  return types[status] || 'info'
}

// 加载数据
async function loadData() {
  loading.value = true
  try {
    const res = await getRequestList(queryParams.value)
    tableData.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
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
    requestNo: '',
    status: undefined,
    startDate: undefined,
    endDate: undefined
  }
  dateRange.value = []
  loadData()
}

// 新增
function handleAdd() {
  currentRequestId.value = undefined
  formMode.value = 'add'
  formVisible.value = true
}

// 查看
function handleView(row: PurRequestVO) {
  currentRequestId.value = row.id
  formMode.value = 'view'
  formVisible.value = true
}

// 编辑
function handleEdit(row: PurRequestVO) {
  currentRequestId.value = row.id
  formMode.value = 'edit'
  formVisible.value = true
}

// 提交
async function handleSubmit(row: PurRequestVO) {
  try {
    await ElMessageBox.confirm(`确定要提交申请「${row.requestNo}」吗？提交后将进入审核流程。`, '提示', {
      type: 'warning'
    })
    await submitRequest(row.id)
    ElMessage.success('提交成功')
    loadData()
  } catch (error: any) {
    if (error !== 'cancel' && error?.message !== 'cancel') {
      console.error('提交失败:', error)
    }
  }
}

// 审核
function handleAudit(row: PurRequestVO) {
  auditingRequest.value = row
  auditVisible.value = true
}

// 审核确认
async function handleAuditConfirm(approved: boolean, remark: string) {
  if (!auditingRequest.value) return
  try {
    await auditRequest(auditingRequest.value.id, approved, remark)
    ElMessage.success(approved ? '审核通过' : '已驳回')
    auditVisible.value = false
    loadData()
  } catch (error) {
    console.error('审核失败:', error)
  }
}

// 转订单
function handleToOrder(row: PurRequestVO) {
  toOrderRequestId.value = row.id
  toOrderVisible.value = true
}

// 删除
async function handleDelete(row: PurRequestVO) {
  try {
    await ElMessageBox.confirm(`确定要删除申请「${row.requestNo}」吗？`, '提示', {
      type: 'warning'
    })
    await deleteRequest(row.id)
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
})
</script>

<style scoped lang="scss">
.purchase-request {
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

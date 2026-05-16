<template>
  <div class="page-container">
    <!-- 搜索区域 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="调拨单号">
          <el-input v-model="queryParams.transferNo" placeholder="请输入" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item label="调出仓库">
          <el-select v-model="queryParams.fromWarehouseId" placeholder="全部" clearable style="width: 150px">
            <el-option v-for="item in warehouseList" :key="item.id" :label="item.warehouseName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="调入仓库">
          <el-select v-model="queryParams.toWarehouseId" placeholder="全部" clearable style="width: 150px">
            <el-option v-for="item in warehouseList" :key="item.id" :label="item.warehouseName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 120px">
            <el-option v-for="(label, value) in TRANSFER_STATUS_MAP" :key="value" :label="label" :value="Number(value)" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格区域 -->
    <el-card shadow="never" class="table-card">
      <template #header>
        <el-button type="primary" @click="handleAdd" v-permission="'wms:transfer:add'">
          <el-icon><Plus /></el-icon>新增调拨
        </el-button>
      </template>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="transferNo" label="调拨单号" width="160" />
        <el-table-column prop="fromWarehouseName" label="调出仓库" width="120" />
        <el-table-column prop="toWarehouseName" label="调入仓库" width="120" />
        <el-table-column prop="transferDate" label="调拨日期" width="120" />
        <el-table-column prop="totalQty" label="总数量" width="100" align="right" />
        <el-table-column prop="totalAmount" label="总金额" width="120" align="right">
          <template #default="{ row }">¥{{ row.totalAmount?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="statusName" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ row.statusName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operatorName" label="制单人" width="100" />
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看</el-button>
            <el-button link type="primary" @click="handleEdit(row)" v-if="row.status === 0" v-permission="'wms:transfer:edit'">编辑</el-button>
            <el-button link type="primary" @click="handleSubmit(row)" v-if="row.status === 0" v-permission="'wms:transfer:edit'">提交</el-button>
            <el-button link type="success" @click="handleAudit(row)" v-if="row.status === 1" v-permission="'wms:transfer:audit'">审核</el-button>
            <el-button link type="warning" @click="handleOut(row)" v-if="row.status === 2" v-permission="'wms:transfer:out'">调出</el-button>
            <el-button link type="success" @click="handleIn(row)" v-if="row.status === 3" v-permission="'wms:transfer:in'">调入</el-button>
            <el-button link type="danger" @click="handleDelete(row)" v-if="row.status === 0" v-permission="'wms:transfer:delete'">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 表单弹窗 -->
    <TransferForm ref="formRef" @success="loadData" />
    
    <!-- 审核弹窗 -->
    <AuditDialog ref="auditRef" @success="loadData" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { getTransferPage, deleteTransfer, submitTransferAudit, confirmTransferOut, confirmTransferIn } from '@/api/wms/transfer'
import { getWarehouseList } from '@/api/base/warehouse'
import type { TransferVO, TransferQuery } from '@/types/wms'
import { TRANSFER_STATUS_MAP } from '@/types/wms'
import TransferForm from './TransferForm.vue'
import AuditDialog from './AuditDialog.vue'

const loading = ref(false)
const tableData = ref<TransferVO[]>([])
const total = ref(0)
const warehouseList = ref<any[]>([])
const formRef = ref()
const auditRef = ref()

const queryParams = reactive<TransferQuery>({
  pageNum: 1,
  pageSize: 10,
  transferNo: '',
  fromWarehouseId: undefined,
  toWarehouseId: undefined,
  status: undefined
})

const getStatusType = (status: number) => {
  const map: Record<number, string> = {
    0: 'info',
    1: 'warning',
    2: 'primary',
    3: '',
    4: 'success',
    5: 'danger'
  }
  return map[status] || 'info'
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getTransferPage(queryParams)
    tableData.value = res.list || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

const loadWarehouseList = async () => {
  const res = await getWarehouseList()
  warehouseList.value = res || []
}

const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

const handleReset = () => {
  queryParams.pageNum = 1
  queryParams.transferNo = ''
  queryParams.fromWarehouseId = undefined
  queryParams.toWarehouseId = undefined
  queryParams.status = undefined
  loadData()
}

const handleAdd = () => {
  formRef.value?.open('add')
}

const handleView = (row: TransferVO) => {
  formRef.value?.open('view', row.id)
}

const handleEdit = (row: TransferVO) => {
  formRef.value?.open('edit', row.id)
}

const handleSubmit = async (row: TransferVO) => {
  await ElMessageBox.confirm('确认提交审核？', '提示', { type: 'warning' })
  await submitTransferAudit(row.id)
  ElMessage.success('提交成功')
  loadData()
}

const handleAudit = (row: TransferVO) => {
  auditRef.value?.open(row.id)
}

const handleOut = async (row: TransferVO) => {
  await ElMessageBox.confirm('确认调出？调出后将减少调出仓库库存', '提示', { type: 'warning' })
  await confirmTransferOut(row.id)
  ElMessage.success('调出成功')
  loadData()
}

const handleIn = async (row: TransferVO) => {
  await ElMessageBox.confirm('确认调入？调入后将增加调入仓库库存', '提示', { type: 'warning' })
  await confirmTransferIn(row.id)
  ElMessage.success('调入成功')
  loadData()
}

const handleDelete = async (row: TransferVO) => {
  await ElMessageBox.confirm('确认删除该调拨单？', '提示', { type: 'warning' })
  await deleteTransfer(row.id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(() => {
  loadData()
  loadWarehouseList()
})
</script>

<style scoped>
.page-container {
  padding: 16px;
}
.search-card {
  margin-bottom: 16px;
}
.table-card {
  margin-bottom: 16px;
}
.pagination-container {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>

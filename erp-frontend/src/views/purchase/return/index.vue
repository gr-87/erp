<template>
  <div class="purchase-return">
    <!-- 搜索表单 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="退货单号">
          <el-input v-model="queryParams.returnNo" placeholder="请输入" clearable 
                    @keyup.enter="handleSearch" style="width: 160px" />
        </el-form-item>
        <el-form-item label="供应商">
          <el-select v-model="queryParams.supplierId" placeholder="请选择" clearable filterable style="width: 160px">
            <el-option v-for="item in supplierList" :key="item.id" 
                       :label="item.supplierName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 120px">
            <el-option label="草稿" :value="0" />
            <el-option label="已完成" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item label="退货日期">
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
          <span>采购退货列表</span>
          <el-button type="primary" v-permission="'pur:return:add'" @click="handleAdd">
            <el-icon><Plus /></el-icon> 新增退货
          </el-button>
        </div>
      </template>
      
      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="returnNo" label="退货单号" width="180">
          <template #default="{ row }">
            <el-link type="primary" @click="handleView(row)">{{ row.returnNo }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="supplierName" label="供应商" min-width="150" />
        <el-table-column prop="warehouseName" label="仓库" width="120" />
        <el-table-column prop="returnDate" label="退货日期" width="110" align="center" />
        <el-table-column prop="totalQty" label="数量" width="100" align="right" />
        <el-table-column prop="totalAmount" label="金额" width="120" align="right">
          <template #default="{ row }">¥{{ row.totalAmount?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="returnReason" label="退货原因" width="150" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.statusName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operatorName" label="操作人" width="100" />
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="150" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看</el-button>
            <el-button link type="primary" v-if="row.status === 0" 
                       v-permission="'pur:return:edit'" @click="handleSubmit(row)">提交</el-button>
            <el-button link type="danger" v-if="row.status === 0" 
                       v-permission="'pur:return:delete'" @click="handleDelete(row)">删除</el-button>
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
    <ReturnForm 
      v-model="formVisible" 
      :return-id="currentReturnId"
      :mode="formMode"
      @success="loadData" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import { getReturnList, deleteReturn, confirmReturn } from '@/api/purchase/return'
import { getAllSuppliers } from '@/api/base/supplier'
import type { PurReturnVO, PurReturnQueryDTO } from '@/types/purchase'
import type { BaseSupplier } from '@/types/base'
import ReturnForm from './ReturnForm.vue'

// 查询参数
const queryParams = ref<PurReturnQueryDTO>({
  pageNum: 1,
  pageSize: 10,
  returnNo: '',
  supplierId: undefined,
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
const tableData = ref<PurReturnVO[]>([])
const total = ref(0)
const loading = ref(false)

// 下拉数据
const supplierList = ref<BaseSupplier[]>([])

// 弹窗控制
const formVisible = ref(false)
const formMode = ref<'add' | 'view'>('add')
const currentReturnId = ref<number | undefined>()

// 加载数据
async function loadData() {
  loading.value = true
  try {
    const res = await getReturnList(queryParams.value)
    tableData.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

// 加载供应商列表
async function loadSuppliers() {
  try {
    supplierList.value = await getAllSuppliers()
  } catch (error) {
    console.error('加载供应商失败:', error)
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
    returnNo: '',
    supplierId: undefined,
    status: undefined,
    startDate: undefined,
    endDate: undefined
  }
  dateRange.value = []
  loadData()
}

// 新增
function handleAdd() {
  currentReturnId.value = undefined
  formMode.value = 'add'
  formVisible.value = true
}

// 查看
function handleView(row: PurReturnVO) {
  currentReturnId.value = row.id
  formMode.value = 'view'
  formVisible.value = true
}

// 提交
async function handleSubmit(row: PurReturnVO) {
  try {
    await ElMessageBox.confirm(`确定要提交退货单「${row.returnNo}」吗？提交后将执行出库操作。`, '提示', {
      type: 'warning'
    })
    await confirmReturn(row.id)
    ElMessage.success('提交成功')
    loadData()
  } catch (error: any) {
    if (error !== 'cancel' && error?.message !== 'cancel') {
      console.error('提交失败:', error)
    }
  }
}

// 删除
async function handleDelete(row: PurReturnVO) {
  try {
    await ElMessageBox.confirm(`确定要删除退货单「${row.returnNo}」吗？`, '提示', {
      type: 'warning'
    })
    await deleteReturn(row.id)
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
  loadSuppliers()
})
</script>

<style scoped lang="scss">
.purchase-return {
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

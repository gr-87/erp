<template>
  <div class="supplier-management">
    <!-- 搜索表单 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="供应商编码">
          <el-input v-model="queryParams.supplierCode" placeholder="请输入" clearable 
                    @keyup.enter="handleSearch" style="width: 150px" />
        </el-form-item>
        <el-form-item label="供应商名称">
          <el-input v-model="queryParams.supplierName" placeholder="请输入" clearable 
                    @keyup.enter="handleSearch" style="width: 150px" />
        </el-form-item>
        <el-form-item label="等级">
          <el-select v-model="queryParams.level" placeholder="请选择" clearable style="width: 120px">
            <el-option label="普通" :value="1" />
            <el-option label="优质" :value="2" />
            <el-option label="战略" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 120px">
            <el-option label="正常" :value="1" />
            <el-option label="冻结" :value="0" />
            <el-option label="黑名单" :value="2" />
          </el-select>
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
          <span>供应商列表</span>
          <el-button type="primary" v-permission="'base:supplier:add'" @click="handleAdd">
            <el-icon><Plus /></el-icon> 新增供应商
          </el-button>
        </div>
      </template>
      
      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="supplierCode" label="编码" width="120" />
        <el-table-column prop="supplierName" label="名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="contact" label="联系人" width="100" />
        <el-table-column prop="phone" label="电话" width="130" />
        <el-table-column prop="creditLimit" label="信用额度" width="120" align="right">
          <template #default="{ row }">¥{{ row.creditLimit?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="paymentDays" label="账期(天)" width="90" align="center" />
        <el-table-column prop="level" label="等级" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.level === 1" size="small">普通</el-tag>
            <el-tag v-else-if="row.level === 2" type="success" size="small">优质</el-tag>
            <el-tag v-else type="warning" size="small">战略</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success" size="small">正常</el-tag>
            <el-tag v-else-if="row.status === 0" type="info" size="small">冻结</el-tag>
            <el-tag v-else type="danger" size="small">黑名单</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="130" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" v-permission="'base:supplier:edit'" 
                       @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" v-permission="'base:supplier:delete'" 
                       @click="handleDelete(row)">删除</el-button>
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
    <SupplierForm 
      v-model="formVisible" 
      :supplier-data="currentSupplier"
      @success="loadData" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import { getSupplierList, deleteSupplier } from '@/api/base/supplier'
import type { BaseSupplier, SupplierQueryDTO } from '@/types/base'
import SupplierForm from './SupplierForm.vue'

// 查询参数
const queryParams = ref<SupplierQueryDTO>({
  pageNum: 1,
  pageSize: 10,
  supplierCode: '',
  supplierName: '',
  level: undefined,
  status: undefined
})

// 表格数据
const tableData = ref<BaseSupplier[]>([])
const total = ref(0)
const loading = ref(false)

// 弹窗控制
const formVisible = ref(false)
const currentSupplier = ref<BaseSupplier | undefined>()

// 加载数据
async function loadData() {
  loading.value = true
  try {
    const res = await getSupplierList(queryParams.value)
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
    supplierCode: '',
    supplierName: '',
    level: undefined,
    status: undefined
  }
  loadData()
}

// 新增
function handleAdd() {
  currentSupplier.value = undefined
  formVisible.value = true
}

// 编辑
function handleEdit(row: BaseSupplier) {
  currentSupplier.value = { ...row }
  formVisible.value = true
}

// 删除
async function handleDelete(row: BaseSupplier) {
  try {
    await ElMessageBox.confirm(`确定要删除供应商「${row.supplierName}」吗？`, '提示', {
      type: 'warning'
    })
    await deleteSupplier(row.id)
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
.supplier-management {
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

<template>
  <div class="customer-management">
    <!-- 搜索表单 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="客户编码">
          <el-input v-model="queryParams.customerCode" placeholder="请输入" clearable 
                    @keyup.enter="handleSearch" style="width: 150px" />
        </el-form-item>
        <el-form-item label="客户名称">
          <el-input v-model="queryParams.customerName" placeholder="请输入" clearable 
                    @keyup.enter="handleSearch" style="width: 150px" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="queryParams.customerType" placeholder="请选择" clearable style="width: 100px">
            <el-option label="个人" :value="1" />
            <el-option label="企业" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="等级">
          <el-select v-model="queryParams.level" placeholder="请选择" clearable style="width: 100px">
            <el-option label="潜在" :value="1" />
            <el-option label="普通" :value="2" />
            <el-option label="VIP" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 100px">
            <el-option label="正常" :value="1" />
            <el-option label="冻结" :value="0" />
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
          <span>客户列表</span>
          <el-button type="primary" v-permission="'base:customer:add'" @click="handleAdd">
            <el-icon><Plus /></el-icon> 新增客户
          </el-button>
        </div>
      </template>
      
      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="customerCode" label="编码" width="100" />
        <el-table-column prop="customerName" label="名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="customerType" label="类型" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.customerType === 1" size="small">个人</el-tag>
            <el-tag v-else type="warning" size="small">企业</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="contact" label="联系人" width="100" />
        <el-table-column prop="phone" label="电话" width="130" />
        <el-table-column prop="creditLimit" label="信用额度" width="110" align="right">
          <template #default="{ row }">¥{{ row.creditLimit?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="paymentDays" label="账期(天)" width="90" align="center" />
        <el-table-column prop="level" label="等级" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.level === 1" type="info" size="small">潜在</el-tag>
            <el-tag v-else-if="row.level === 2" size="small">普通</el-tag>
            <el-tag v-else type="warning" size="small">VIP</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success" size="small">正常</el-tag>
            <el-tag v-else type="info" size="small">冻结</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="130" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" v-permission="'base:customer:edit'" 
                       @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" v-permission="'base:customer:delete'" 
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
    <CustomerForm 
      v-model="formVisible" 
      :customer-data="currentCustomer"
      @success="loadData" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import { getCustomerList, deleteCustomer } from '@/api/base/customer'
import type { BaseCustomer, CustomerQueryDTO } from '@/types/base'
import CustomerForm from './CustomerForm.vue'

// 查询参数
const queryParams = ref<CustomerQueryDTO>({
  pageNum: 1,
  pageSize: 10,
  customerCode: '',
  customerName: '',
  customerType: undefined,
  level: undefined,
  status: undefined
})

// 表格数据
const tableData = ref<BaseCustomer[]>([])
const total = ref(0)
const loading = ref(false)

// 弹窗控制
const formVisible = ref(false)
const currentCustomer = ref<BaseCustomer | undefined>()

// 加载数据
async function loadData() {
  loading.value = true
  try {
    const res = await getCustomerList(queryParams.value)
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
    customerCode: '',
    customerName: '',
    customerType: undefined,
    level: undefined,
    status: undefined
  }
  loadData()
}

// 新增
function handleAdd() {
  currentCustomer.value = undefined
  formVisible.value = true
}

// 编辑
function handleEdit(row: BaseCustomer) {
  currentCustomer.value = { ...row }
  formVisible.value = true
}

// 删除
async function handleDelete(row: BaseCustomer) {
  try {
    await ElMessageBox.confirm(`确定要删除客户「${row.customerName}」吗？`, '提示', {
      type: 'warning'
    })
    await deleteCustomer(row.id)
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
.customer-management {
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

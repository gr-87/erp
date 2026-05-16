<template>
  <div class="warehouse-management">
    <!-- 搜索表单 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="仓库名称">
          <el-input v-model="queryParams.warehouseName" placeholder="请输入" clearable 
                    @keyup.enter="loadData" style="width: 150px" />
        </el-form-item>
        <el-form-item label="仓库类型">
          <el-select v-model="queryParams.warehouseType" placeholder="请选择" clearable style="width: 120px">
            <el-option label="主仓" :value="1" />
            <el-option label="分仓" :value="2" />
            <el-option label="退货仓" :value="3" />
            <el-option label="次品仓" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 100px">
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">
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
          <span>仓库列表</span>
          <el-button type="primary" v-permission="'base:warehouse:add'" @click="handleAdd">
            <el-icon><Plus /></el-icon> 新增仓库
          </el-button>
        </div>
      </template>
      
      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="warehouseCode" label="仓库编码" width="120" />
        <el-table-column prop="warehouseName" label="仓库名称" min-width="150" />
        <el-table-column prop="warehouseType" label="类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.warehouseType === 1" type="primary" size="small">主仓</el-tag>
            <el-tag v-else-if="row.warehouseType === 2" type="success" size="small">分仓</el-tag>
            <el-tag v-else-if="row.warehouseType === 3" type="warning" size="small">退货仓</el-tag>
            <el-tag v-else type="danger" size="small">次品仓</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="address" label="地址" min-width="200" show-overflow-tooltip />
        <el-table-column prop="manager" label="负责人" width="100" />
        <el-table-column prop="phone" label="联系电话" width="130" />
        <el-table-column prop="sort" label="排序" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success" size="small">启用</el-tag>
            <el-tag v-else type="info" size="small">停用</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="130" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" v-permission="'base:warehouse:edit'" 
                       @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" v-permission="'base:warehouse:delete'" 
                       @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <WarehouseForm 
      v-model="formVisible" 
      :warehouse-data="currentWarehouse"
      @success="loadData" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import { getWarehouseList, deleteWarehouse } from '@/api/base/warehouse'
import type { BaseWarehouse } from '@/types/base'
import WarehouseForm from './WarehouseForm.vue'

// 查询参数
const queryParams = ref({
  warehouseName: '',
  warehouseType: undefined as number | undefined,
  status: undefined as number | undefined
})

// 表格数据
const tableData = ref<BaseWarehouse[]>([])
const loading = ref(false)

// 弹窗控制
const formVisible = ref(false)
const currentWarehouse = ref<BaseWarehouse | undefined>()

// 加载数据
async function loadData() {
  loading.value = true
  try {
    tableData.value = await getWarehouseList(queryParams.value)
  } finally {
    loading.value = false
  }
}

// 重置
function handleReset() {
  queryParams.value = {
    warehouseName: '',
    warehouseType: undefined,
    status: undefined
  }
  loadData()
}

// 新增
function handleAdd() {
  currentWarehouse.value = undefined
  formVisible.value = true
}

// 编辑
function handleEdit(row: BaseWarehouse) {
  currentWarehouse.value = { ...row }
  formVisible.value = true
}

// 删除
async function handleDelete(row: BaseWarehouse) {
  try {
    await ElMessageBox.confirm(`确定要删除仓库「${row.warehouseName}」吗？`, '提示', {
      type: 'warning'
    })
    await deleteWarehouse(row.id)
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
.warehouse-management {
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
</style>

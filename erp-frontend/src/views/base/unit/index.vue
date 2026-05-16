<template>
  <div class="unit-management">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>计量单位</span>
          <el-button type="primary" v-permission="'base:unit:add'" @click="handleAdd">
            <el-icon><Plus /></el-icon> 新增单位
          </el-button>
        </div>
      </template>
      
      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="unitName" label="单位名称" width="150" />
        <el-table-column prop="unitSymbol" label="单位符号" width="120" />
        <el-table-column prop="rate" label="换算比例" width="120" align="center">
          <template #default="{ row }">{{ row.rate }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" min-width="150" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" v-permission="'base:unit:edit'" 
                       @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" v-permission="'base:unit:delete'" 
                       @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <UnitForm 
      v-model="formVisible" 
      :unit-data="currentUnit"
      @success="loadData" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getUnitList, deleteUnit } from '@/api/base/unit'
import type { UnitVO } from '@/types/base'
import UnitForm from './UnitForm.vue'

// 表格数据
const tableData = ref<UnitVO[]>([])
const loading = ref(false)

// 弹窗控制
const formVisible = ref(false)
const currentUnit = ref<UnitVO | undefined>()

// 加载数据
async function loadData() {
  loading.value = true
  try {
    tableData.value = await getUnitList()
  } finally {
    loading.value = false
  }
}

// 新增
function handleAdd() {
  currentUnit.value = undefined
  formVisible.value = true
}

// 编辑
function handleEdit(row: UnitVO) {
  currentUnit.value = { ...row }
  formVisible.value = true
}

// 删除
async function handleDelete(row: UnitVO) {
  try {
    await ElMessageBox.confirm(`确定要删除单位「${row.unitName}」吗？`, '提示', {
      type: 'warning'
    })
    await deleteUnit(row.id)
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
.unit-management {
  padding: 16px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>

<template>
  <div class="dept-management">
    <!-- 数据表格 -->
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>组织架构</span>
          <div>
            <el-button @click="toggleExpand">
              {{ isExpand ? '折叠全部' : '展开全部' }}
            </el-button>
            <el-button type="primary" v-permission="'sys:dept:add'" @click="handleAdd()">
              <el-icon><Plus /></el-icon> 新增部门
            </el-button>
          </div>
        </div>
      </template>
      
      <el-table 
        v-if="refreshTable"
        ref="tableRef"
        :data="tableData" 
        v-loading="loading" 
        row-key="id" 
        :default-expand-all="isExpand"
        :tree-props="{ children: 'children' }"
        border>
        <el-table-column prop="deptName" label="部门名称" width="200" />
        <el-table-column prop="deptCode" label="部门编码" width="150" />
        <el-table-column prop="leader" label="负责人" width="120" />
        <el-table-column prop="phone" label="联系电话" width="130" />
        <el-table-column prop="sort" label="排序" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" v-permission="'sys:dept:add'" 
                       @click="handleAdd(row.id)">新增</el-button>
            <el-button link type="primary" v-permission="'sys:dept:edit'" 
                       @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" v-permission="'sys:dept:delete'" 
                       @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <DeptForm 
      v-model="formVisible" 
      :dept-id="currentId" 
      :parent-id="parentId"
      :dept-tree="tableData"
      @success="loadData" />
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getDeptTree, deleteDept } from '@/api/system/dept'
import type { DeptVO } from '@/types/system'
import DeptForm from './DeptForm.vue'

// 表格数据
const tableData = ref<DeptVO[]>([])
const loading = ref(false)
const isExpand = ref(false)
const refreshTable = ref(true)

// 弹窗控制
const formVisible = ref(false)
const currentId = ref<number | undefined>()
const parentId = ref<number>(0)

// 加载数据
async function loadData() {
  loading.value = true
  try {
    tableData.value = await getDeptTree()
  } finally {
    loading.value = false
  }
}

// 展开/折叠
function toggleExpand() {
  isExpand.value = !isExpand.value
  refreshTable.value = false
  nextTick(() => {
    refreshTable.value = true
  })
}

// 新增
function handleAdd(pId: number = 0) {
  currentId.value = undefined
  parentId.value = pId
  formVisible.value = true
}

// 编辑
function handleEdit(row: DeptVO) {
  currentId.value = row.id
  parentId.value = row.parentId
  formVisible.value = true
}

// 删除
async function handleDelete(row: DeptVO) {
  try {
    await ElMessageBox.confirm(`确定要删除部门「${row.deptName}」吗？`, '提示', {
      type: 'warning'
    })
    await deleteDept(row.id)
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
.dept-management {
  padding: 16px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>

<template>
  <div class="permission-management">
    <!-- 数据表格 -->
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>菜单权限</span>
          <div>
            <el-button @click="toggleExpand">
              {{ isExpand ? '折叠全部' : '展开全部' }}
            </el-button>
            <el-button type="primary" v-permission="'sys:permission:add'" @click="handleAdd()">
              <el-icon><Plus /></el-icon> 新增菜单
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
        <el-table-column prop="name" label="菜单名称" width="200" />
        <el-table-column prop="icon" label="图标" width="80" align="center">
          <template #default="{ row }">
            <el-icon v-if="row.icon"><component :is="row.icon" /></el-icon>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.type === 1">目录</el-tag>
            <el-tag v-else-if="row.type === 2" type="success">菜单</el-tag>
            <el-tag v-else type="warning">按钮</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="code" label="权限编码" width="180" show-overflow-tooltip />
        <el-table-column prop="path" label="路由路径" width="180" show-overflow-tooltip />
        <el-table-column prop="component" label="组件路径" min-width="200" show-overflow-tooltip />
        <el-table-column prop="sort" label="排序" width="80" align="center" />
        <el-table-column prop="visible" label="可见" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.visible === 1 ? 'success' : 'info'" size="small">
              {{ row.visible === 1 ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" v-permission="'sys:permission:add'" 
                       v-if="row.type !== 3" @click="handleAdd(row.id)">新增</el-button>
            <el-button link type="primary" v-permission="'sys:permission:edit'" 
                       @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" v-permission="'sys:permission:delete'" 
                       @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <PermissionForm 
      v-model="formVisible" 
      :permission-id="currentId" 
      :parent-id="parentId"
      :permission-tree="tableData"
      @success="handleSuccess" />
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getPermissionTree, deletePermission } from '@/api/system/permission'
import type { PermissionVO } from '@/types/system'
import PermissionForm from './PermissionForm.vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

// 表格数据
const tableData = ref<PermissionVO[]>([])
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
    tableData.value = await getPermissionTree()
  } finally {
    loading.value = false
  }
}

// 刷新数据并更新用户信息(同步左侧菜单)
async function handleSuccess() {
  await loadData()
  await userStore.fetchUserInfo()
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
function handleEdit(row: PermissionVO) {
  currentId.value = row.id
  parentId.value = row.parentId
  formVisible.value = true
}

// 删除
async function handleDelete(row: PermissionVO) {
  try {
    await ElMessageBox.confirm(`确定要删除「${row.name}」吗？`, '提示', {
      type: 'warning'
    })
    await deletePermission(row.id)
    ElMessage.success('删除成功')
    await loadData()
    await userStore.fetchUserInfo()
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
.permission-management {
  padding: 16px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>

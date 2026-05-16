<template>
  <div class="category-management">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>商品分类</span>
          <div>
            <el-button @click="toggleExpand">
              {{ isExpand ? '折叠全部' : '展开全部' }}
            </el-button>
            <el-button type="primary" v-permission="'base:category:add'" @click="handleAdd(0)">
              <el-icon><Plus /></el-icon> 新增分类
            </el-button>
          </div>
        </div>
      </template>
      
      <el-table 
        v-if="refreshTable"
        ref="tableRef"
        :data="categoryTree" 
        v-loading="loading" 
        row-key="id" 
        :default-expand-all="isExpand"
        :tree-props="{ children: 'children' }"
        border>
        <el-table-column prop="categoryName" label="分类名称" width="200" />
        <el-table-column prop="categoryCode" label="分类编码" width="150" />
        <el-table-column prop="level" label="层级" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.level === 1 ? '' : row.level === 2 ? 'success' : 'warning'" size="small">
              {{ row.level }}级
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" min-width="200" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" v-if="row.level < 3" 
                       v-permission="'base:category:add'" 
                       @click="handleAdd(row.id)">新增</el-button>
            <el-button link type="primary" v-permission="'base:category:edit'" 
                       @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" v-permission="'base:category:delete'" 
                       @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <CategoryForm 
      v-model="formVisible" 
      :category-id="currentId" 
      :parent-id="parentId"
      :category-tree="categoryTree"
      @success="loadData" />
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getCategoryTree, deleteCategory } from '@/api/base/category'
import type { CategoryTreeVO } from '@/types/base'
import CategoryForm from './CategoryForm.vue'

// 表格数据
const categoryTree = ref<CategoryTreeVO[]>([])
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
    categoryTree.value = await getCategoryTree()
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
function handleEdit(row: CategoryTreeVO) {
  currentId.value = row.id
  parentId.value = row.parentId
  formVisible.value = true
}

// 删除
async function handleDelete(row: CategoryTreeVO) {
  try {
    await ElMessageBox.confirm(`确定要删除分类「${row.categoryName}」吗？`, '提示', {
      type: 'warning'
    })
    await deleteCategory(row.id)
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
.category-management {
  padding: 16px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>

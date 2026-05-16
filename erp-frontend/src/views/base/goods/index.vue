<template>
  <div class="goods-management">
    <!-- 左侧分类树 -->
    <div class="category-tree">
      <el-card shadow="never">
        <template #header>
          <div class="tree-header">
            <span>商品分类</span>
            <el-button link type="primary" @click="handleClearCategory">全部</el-button>
          </div>
        </template>
        <el-tree 
          :data="categoryTree" 
          :props="{ label: 'categoryName', children: 'children' }"
          node-key="id" 
          highlight-current
          default-expand-all
          @node-click="handleCategoryClick" />
      </el-card>
    </div>
    
    <!-- 右侧商品列表 -->
    <div class="goods-list">
      <!-- 搜索表单 -->
      <el-card shadow="never" class="search-card">
        <el-form :model="queryParams" inline>
          <el-form-item label="商品编码">
            <el-input v-model="queryParams.goodsCode" placeholder="请输入" clearable 
                      @keyup.enter="handleSearch" style="width: 150px" />
          </el-form-item>
          <el-form-item label="商品名称">
            <el-input v-model="queryParams.goodsName" placeholder="请输入" clearable 
                      @keyup.enter="handleSearch" style="width: 150px" />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 120px">
              <el-option label="上架" :value="1" />
              <el-option label="下架" :value="2" />
              <el-option label="停用" :value="0" />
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
      
      <!-- 商品表格 -->
      <el-card shadow="never">
        <template #header>
          <div class="card-header">
            <span>商品列表</span>
            <div class="actions">
              <el-button type="primary" v-permission="'base:goods:add'" @click="handleAdd">
                <el-icon><Plus /></el-icon> 新增商品
              </el-button>
              <el-button v-permission="'base:goods:edit'" :disabled="!selectedIds.length" 
                         @click="handleBatchStatus(1)">批量上架</el-button>
              <el-button v-permission="'base:goods:edit'" :disabled="!selectedIds.length" 
                         @click="handleBatchStatus(2)">批量下架</el-button>
            </div>
          </div>
        </template>
        
        <el-table :data="tableData" v-loading="loading" 
                  @selection-change="handleSelectionChange" border>
          <el-table-column type="selection" width="50" align="center" />
          <el-table-column prop="imageUrl" label="图片" width="80" align="center">
            <template #default="{ row }">
              <el-image 
                v-if="row.imageUrl"
                :src="row.imageUrl" 
                :preview-src-list="[row.imageUrl]"
                fit="cover" 
                style="width: 50px; height: 50px; border-radius: 4px;" />
              <div v-else class="no-image">暂无</div>
            </template>
          </el-table-column>
          <el-table-column prop="goodsCode" label="商品编码" width="130" />
          <el-table-column prop="goodsName" label="商品名称" min-width="150" show-overflow-tooltip />
          <el-table-column prop="spec" label="规格" width="120" show-overflow-tooltip />
          <el-table-column prop="costPrice" label="成本价" width="100" align="right">
            <template #default="{ row }">¥{{ row.costPrice?.toFixed(2) }}</template>
          </el-table-column>
          <el-table-column prop="salePrice" label="销售价" width="100" align="right">
            <template #default="{ row }">¥{{ row.salePrice?.toFixed(2) }}</template>
          </el-table-column>
          <el-table-column prop="safeStock" label="安全库存" width="90" align="center" />
          <el-table-column prop="status" label="状态" width="80" align="center">
            <template #default="{ row }">
              <el-tag v-if="row.status === 1" type="success" size="small">上架</el-tag>
              <el-tag v-else-if="row.status === 2" type="warning" size="small">下架</el-tag>
              <el-tag v-else type="danger" size="small">停用</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="170" />
          <el-table-column label="操作" width="130" fixed="right" align="center">
            <template #default="{ row }">
              <el-button link type="primary" v-permission="'base:goods:edit'" 
                         @click="handleEdit(row)">编辑</el-button>
              <el-button link type="danger" v-permission="'base:goods:delete'" 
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
    </div>

    <!-- 新增/编辑弹窗 -->
    <GoodsForm 
      v-model="formVisible" 
      :goods-id="currentId"
      :category-tree="categoryTree"
      @success="loadData" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import { getGoodsList, deleteGoods, batchUpdateGoodsStatus } from '@/api/base/goods'
import { getCategoryTree } from '@/api/base/category'
import type { BaseGoods, GoodsQueryDTO, CategoryTreeVO } from '@/types/base'
import GoodsForm from './GoodsForm.vue'

// 分类树数据
const categoryTree = ref<CategoryTreeVO[]>([])

// 查询参数
const queryParams = ref<GoodsQueryDTO>({
  pageNum: 1,
  pageSize: 10,
  categoryId: undefined,
  goodsCode: '',
  goodsName: '',
  status: undefined
})

// 表格数据
const tableData = ref<BaseGoods[]>([])
const total = ref(0)
const loading = ref(false)

// 选中的商品
const selectedIds = ref<number[]>([])

// 弹窗控制
const formVisible = ref(false)
const currentId = ref<number | undefined>()

// 加载分类树
async function loadCategoryTree() {
  try {
    categoryTree.value = await getCategoryTree()
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

// 加载商品列表
async function loadData() {
  loading.value = true
  try {
    const res = await getGoodsList(queryParams.value)
    tableData.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

// 点击分类
function handleCategoryClick(data: CategoryTreeVO) {
  queryParams.value.categoryId = data.id
  queryParams.value.pageNum = 1
  loadData()
}

// 清除分类筛选
function handleClearCategory() {
  queryParams.value.categoryId = undefined
  queryParams.value.pageNum = 1
  loadData()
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
    categoryId: undefined,
    goodsCode: '',
    goodsName: '',
    status: undefined
  }
  loadData()
}

// 选择变化
function handleSelectionChange(selection: BaseGoods[]) {
  selectedIds.value = selection.map(item => item.id)
}

// 新增
function handleAdd() {
  currentId.value = undefined
  formVisible.value = true
}

// 编辑
function handleEdit(row: BaseGoods) {
  currentId.value = row.id
  formVisible.value = true
}

// 删除
async function handleDelete(row: BaseGoods) {
  try {
    await ElMessageBox.confirm(`确定要删除商品「${row.goodsName}」吗？`, '提示', {
      type: 'warning'
    })
    await deleteGoods(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error: any) {
    if (error !== 'cancel' && error?.message !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

// 批量修改状态
async function handleBatchStatus(status: number) {
  if (!selectedIds.value.length) {
    ElMessage.warning('请选择要操作的商品')
    return
  }
  
  const statusText = status === 1 ? '上架' : '下架'
  try {
    await ElMessageBox.confirm(`确定要批量${statusText}选中的 ${selectedIds.value.length} 个商品吗？`, '提示', {
      type: 'warning'
    })
    await batchUpdateGoodsStatus(selectedIds.value, status)
    ElMessage.success(`批量${statusText}成功`)
    loadData()
  } catch (error: any) {
    if (error !== 'cancel' && error?.message !== 'cancel') {
      console.error('操作失败:', error)
    }
  }
}

onMounted(() => {
  loadCategoryTree()
  loadData()
})
</script>

<style scoped lang="scss">
.goods-management {
  display: flex;
  gap: 16px;
  padding: 16px;
  height: calc(100vh - 100px);
}

.category-tree {
  width: 240px;
  flex-shrink: 0;
  
  .tree-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  :deep(.el-card__body) {
    padding: 10px;
    max-height: calc(100vh - 200px);
    overflow-y: auto;
  }
}

.goods-list {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-width: 0;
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
  
  .actions {
    display: flex;
    gap: 8px;
  }
}

.no-image {
  width: 50px;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  border-radius: 4px;
  color: #909399;
  font-size: 12px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>

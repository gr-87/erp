<template>
  <div class="page-container">
    <!-- 搜索区域 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="商品编码">
          <el-input v-model="queryParams.goodsCode" placeholder="请输入" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="商品名称">
          <el-input v-model="queryParams.goodsName" placeholder="请输入" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="仓库">
          <el-select v-model="queryParams.warehouseId" placeholder="全部" clearable style="width: 150px">
            <el-option v-for="item in warehouseList" :key="item.id" :label="item.warehouseName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="库存预警">
          <el-select v-model="queryParams.warning" placeholder="全部" clearable style="width: 120px">
            <el-option label="是" :value="1" />
            <el-option label="否" :value="0" />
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
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="goodsCode" label="商品编码" width="120" />
        <el-table-column prop="goodsName" label="商品名称" min-width="150" />
        <el-table-column prop="spec" label="规格型号" width="120" />
        <el-table-column prop="unitName" label="单位" width="80" align="center" />
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column prop="warehouseName" label="仓库" width="120" />
        <el-table-column prop="currentQty" label="当前库存" width="100" align="right">
          <template #default="{ row }">
            <span :class="{ 'text-danger': row.warning }">{{ row.currentQty }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="lockQty" label="锁定数量" width="100" align="right" />
        <el-table-column prop="availableQty" label="可用数量" width="100" align="right" />
        <el-table-column prop="costPrice" label="成本单价" width="100" align="right">
          <template #default="{ row }">
            {{ row.costPrice?.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="costAmount" label="成本金额" width="120" align="right">
          <template #default="{ row }">
            {{ row.costAmount?.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column label="预警" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.warning" type="danger" size="small">预警</el-tag>
            <el-tag v-else type="success" size="small">正常</el-tag>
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getStockPage } from '@/api/wms/stock'
import { getWarehouseList } from '@/api/base/warehouse'
import type { StockVO, StockQuery } from '@/types/wms'

const loading = ref(false)
const tableData = ref<StockVO[]>([])
const total = ref(0)
const warehouseList = ref<any[]>([])

const queryParams = reactive<StockQuery>({
  pageNum: 1,
  pageSize: 10,
  goodsCode: '',
  goodsName: '',
  warehouseId: undefined,
  warning: undefined
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await getStockPage(queryParams)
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
  queryParams.goodsCode = ''
  queryParams.goodsName = ''
  queryParams.warehouseId = undefined
  queryParams.warning = undefined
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
.text-danger {
  color: #f56c6c;
  font-weight: bold;
}
</style>

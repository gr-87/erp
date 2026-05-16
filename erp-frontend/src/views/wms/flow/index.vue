<template>
  <div class="page-container">
    <!-- 搜索区域 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="仓库">
          <el-select v-model="queryParams.warehouseId" placeholder="全部" clearable style="width: 150px">
            <el-option v-for="item in warehouseList" :key="item.id" :label="item.warehouseName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="流水类型">
          <el-select v-model="queryParams.flowType" placeholder="全部" clearable style="width: 120px">
            <el-option v-for="(label, value) in FLOW_TYPE_MAP" :key="value" :label="label" :value="Number(value)" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 240px"
          />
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
        <el-table-column prop="createTime" label="时间" width="160" />
        <el-table-column prop="warehouseName" label="仓库" width="120" />
        <el-table-column prop="goodsCode" label="商品编码" width="120" />
        <el-table-column prop="goodsName" label="商品名称" min-width="150" />
        <el-table-column prop="flowTypeName" label="流水类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getFlowTypeTag(row.flowType)" size="small">
              {{ row.flowTypeName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="flowQty" label="变动数量" width="100" align="right">
          <template #default="{ row }">
            <span :class="row.flowQty > 0 ? 'text-success' : 'text-danger'">
              {{ row.flowQty > 0 ? '+' : '' }}{{ row.flowQty }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="beforeQty" label="变动前" width="100" align="right" />
        <el-table-column prop="afterQty" label="变动后" width="100" align="right" />
        <el-table-column prop="billNo" label="单据号" width="160" />
        <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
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
import { ref, reactive, onMounted, watch } from 'vue'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getStockFlowPage } from '@/api/wms/stock'
import { getWarehouseList } from '@/api/base/warehouse'
import type { StockFlowVO, StockFlowQuery } from '@/types/wms'
import { FLOW_TYPE_MAP } from '@/types/wms'

const loading = ref(false)
const tableData = ref<StockFlowVO[]>([])
const total = ref(0)
const warehouseList = ref<any[]>([])
const dateRange = ref<string[]>([])

const queryParams = reactive<StockFlowQuery>({
  pageNum: 1,
  pageSize: 10,
  warehouseId: undefined,
  flowType: undefined,
  startDate: '',
  endDate: ''
})

watch(dateRange, (val) => {
  if (val && val.length === 2) {
    queryParams.startDate = val[0]
    queryParams.endDate = val[1]
  } else {
    queryParams.startDate = ''
    queryParams.endDate = ''
  }
})

const getFlowTypeTag = (type: number) => {
  // 入库类型
  if ([1, 4, 5, 7].includes(type)) return 'success'
  // 出库类型
  return 'danger'
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getStockFlowPage(queryParams)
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
  queryParams.warehouseId = undefined
  queryParams.flowType = undefined
  dateRange.value = []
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
.text-success {
  color: #67c23a;
  font-weight: bold;
}
.text-danger {
  color: #f56c6c;
  font-weight: bold;
}
</style>

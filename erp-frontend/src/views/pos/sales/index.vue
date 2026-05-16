<template>
  <div class="page-container">
    <!-- 搜索区域 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="零售单号">
          <el-input v-model="queryParams.saleNo" placeholder="请输入" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item label="门店">
          <el-select v-model="queryParams.warehouseId" placeholder="全部" clearable style="width: 150px">
            <el-option v-for="item in warehouseList" :key="item.id" :label="item.warehouseName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 120px">
            <el-option v-for="(label, value) in POS_SALE_STATUS_MAP" :key="value" :label="label" :value="Number(value)" />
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
        <el-table-column prop="saleNo" label="零售单号" width="160" />
        <el-table-column prop="warehouseName" label="门店" width="120" />
        <el-table-column prop="saleTime" label="销售时间" width="160" />
        <el-table-column prop="totalQty" label="数量" width="80" align="right" />
        <el-table-column prop="totalAmount" label="总金额" width="100" align="right">
          <template #default="{ row }">¥{{ row.totalAmount?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="discountAmount" label="优惠" width="80" align="right">
          <template #default="{ row }">¥{{ row.discountAmount?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="receivableAmount" label="应收" width="100" align="right">
          <template #default="{ row }">¥{{ row.receivableAmount?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="receivedAmount" label="实收" width="100" align="right">
          <template #default="{ row }">¥{{ row.receivedAmount?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="cashierName" label="收银员" width="100" />
        <el-table-column prop="statusName" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ row.statusName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看</el-button>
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

    <!-- 详情弹窗 -->
    <SaleDetailDialog ref="detailRef" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getPosSalePage } from '@/api/pos/sale'
import { getWarehouseList } from '@/api/base/warehouse'
import type { PosSaleVO, PosSaleQuery } from '@/types/pos'
import { POS_SALE_STATUS_MAP } from '@/types/pos'
import SaleDetailDialog from './SaleDetailDialog.vue'

const loading = ref(false)
const tableData = ref<PosSaleVO[]>([])
const total = ref(0)
const warehouseList = ref<any[]>([])
const dateRange = ref<string[]>([])
const detailRef = ref()

const queryParams = reactive<PosSaleQuery>({
  pageNum: 1,
  pageSize: 10,
  saleNo: '',
  warehouseId: undefined,
  status: undefined,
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

const getStatusType = (status: number) => {
  const map: Record<number, string> = {
    0: 'warning',
    1: 'success',
    2: 'danger'
  }
  return map[status] || 'info'
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getPosSalePage(queryParams)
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
  queryParams.saleNo = ''
  queryParams.warehouseId = undefined
  queryParams.status = undefined
  dateRange.value = []
  loadData()
}

const handleView = (row: PosSaleVO) => {
  detailRef.value?.open(row.id)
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
</style>

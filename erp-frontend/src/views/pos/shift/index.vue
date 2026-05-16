<template>
  <div class="page-container">
    <!-- 搜索区域 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="门店">
          <el-select v-model="queryParams.warehouseId" placeholder="全部" clearable style="width: 150px">
            <el-option v-for="item in warehouseList" :key="item.id" :label="item.warehouseName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 120px">
            <el-option v-for="(label, value) in SHIFT_STATUS_MAP" :key="value" :label="label" :value="Number(value)" />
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
      <template #header>
        <el-button type="primary" @click="handleStartShift" v-permission="'pos:shift:start'">
          <el-icon><Plus /></el-icon>开班
        </el-button>
      </template>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="shiftNo" label="班次号" width="160" />
        <el-table-column prop="warehouseName" label="门店" width="120" />
        <el-table-column prop="cashierName" label="收银员" width="100" />
        <el-table-column prop="startTime" label="开始时间" width="160" />
        <el-table-column prop="endTime" label="结束时间" width="160">
          <template #default="{ row }">{{ row.endTime || '-' }}</template>
        </el-table-column>
        <el-table-column prop="openingAmount" label="期初金额" width="100" align="right">
          <template #default="{ row }">¥{{ row.openingAmount?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="saleAmount" label="销售金额" width="100" align="right">
          <template #default="{ row }">¥{{ row.saleAmount?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="saleCount" label="销售笔数" width="90" align="right" />
        <el-table-column prop="cashAmount" label="现金收款" width="100" align="right">
          <template #default="{ row }">¥{{ row.cashAmount?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="actualAmount" label="实际现金" width="100" align="right">
          <template #default="{ row }">
            <span v-if="row.status === 1">¥{{ row.actualAmount?.toFixed(2) }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="difference" label="差异" width="80" align="right">
          <template #default="{ row }">
            <span v-if="row.status === 1" :class="getDiffClass(row.difference)">
              {{ row.difference > 0 ? '+' : '' }}{{ row.difference?.toFixed(2) }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="statusName" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'info'" size="small">{{ row.statusName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看</el-button>
            <el-button link type="warning" @click="handleEndShift(row)" v-if="row.status === 0" v-permission="'pos:shift:end'">交班</el-button>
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

    <!-- 开班弹窗 -->
    <StartShiftDialog ref="startShiftRef" @success="loadData" />
    
    <!-- 交班弹窗 -->
    <EndShiftDialog ref="endShiftRef" @success="loadData" />
    
    <!-- 详情弹窗 -->
    <ShiftDetailDialog ref="detailRef" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { getShiftPage } from '@/api/pos/shift'
import { getWarehouseList } from '@/api/base/warehouse'
import type { ShiftVO, ShiftQuery } from '@/types/pos'
import { SHIFT_STATUS_MAP } from '@/types/pos'
import StartShiftDialog from './StartShiftDialog.vue'
import EndShiftDialog from './EndShiftDialog.vue'
import ShiftDetailDialog from './ShiftDetailDialog.vue'

const loading = ref(false)
const tableData = ref<ShiftVO[]>([])
const total = ref(0)
const warehouseList = ref<any[]>([])
const dateRange = ref<string[]>([])
const startShiftRef = ref()
const endShiftRef = ref()
const detailRef = ref()

const queryParams = reactive<ShiftQuery>({
  pageNum: 1,
  pageSize: 10,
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

const getDiffClass = (diff: number) => {
  if (diff > 0) return 'text-success'
  if (diff < 0) return 'text-danger'
  return ''
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getShiftPage(queryParams)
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
  queryParams.status = undefined
  dateRange.value = []
  loadData()
}

const handleStartShift = () => {
  startShiftRef.value?.open()
}

const handleEndShift = (row: ShiftVO) => {
  endShiftRef.value?.open(row)
}

const handleView = (row: ShiftVO) => {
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
.text-success {
  color: #67c23a;
}
.text-danger {
  color: #f56c6c;
}
</style>

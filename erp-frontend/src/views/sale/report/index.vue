<template>
  <div class="sale-report">
    <!-- 顶部工具栏 -->
    <el-card shadow="never" class="toolbar-card">
      <div class="toolbar">
        <div class="toolbar-left">
          <h2 class="page-title">
            <el-icon><TrendCharts /></el-icon>
            销售数据看板
          </h2>
        </div>
        <div class="toolbar-right">
          <el-radio-group v-model="dateType" @change="handleDateTypeChange">
            <el-radio-button label="today">今日</el-radio-button>
            <el-radio-button label="week">本周</el-radio-button>
            <el-radio-button label="month">本月</el-radio-button>
            <el-radio-button label="quarter">本季度</el-radio-button>
            <el-radio-button label="year">本年</el-radio-button>
            <el-radio-button label="custom">自定义</el-radio-button>
          </el-radio-group>
          <el-date-picker
            v-if="dateType === 'custom'"
            v-model="customDateRange"
            type="daterange"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            @change="loadAllData"
            style="width: 240px; margin-left: 12px"
          />
          <el-button @click="loadAllData" :loading="loading">
            <el-icon><Refresh /></el-icon> 刷新
          </el-button>
          <el-button type="primary" @click="handleExport">
            <el-icon><Download /></el-icon> 导出报表
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 数据概览卡片 -->
    <div class="overview-cards">
      <el-card shadow="hover" class="stat-card">
        <div class="stat-content">
          <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
            <el-icon><Money /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">总销售额</div>
            <div class="stat-value">¥{{ formatNumber(overview.totalAmount) }}</div>
            <div class="stat-compare" :class="overview.compareData.totalAmountRate >= 0 ? 'up' : 'down'">
              <el-icon v-if="overview.compareData.totalAmountRate >= 0"><CaretTop /></el-icon>
              <el-icon v-else><CaretBottom /></el-icon>
              {{ Math.abs(overview.compareData.totalAmountRate).toFixed(1) }}% 环比
            </div>
          </div>
        </div>
      </el-card>

      <el-card shadow="hover" class="stat-card">
        <div class="stat-content">
          <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
            <el-icon><Document /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">订单数量</div>
            <div class="stat-value">{{ overview.orderCount }}</div>
            <div class="stat-compare" :class="overview.compareData.orderCountRate >= 0 ? 'up' : 'down'">
              <el-icon v-if="overview.compareData.orderCountRate >= 0"><CaretTop /></el-icon>
              <el-icon v-else><CaretBottom /></el-icon>
              {{ Math.abs(overview.compareData.orderCountRate).toFixed(1) }}% 环比
            </div>
          </div>
        </div>
      </el-card>

      <el-card shadow="hover" class="stat-card">
        <div class="stat-content">
          <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
            <el-icon><ShoppingCart /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">平均客单价</div>
            <div class="stat-value">¥{{ formatNumber(overview.avgOrderAmount) }}</div>
            <div class="stat-compare" :class="overview.compareData.avgOrderAmountRate >= 0 ? 'up' : 'down'">
              <el-icon v-if="overview.compareData.avgOrderAmountRate >= 0"><CaretTop /></el-icon>
              <el-icon v-else><CaretBottom /></el-icon>
              {{ Math.abs(overview.compareData.avgOrderAmountRate).toFixed(1) }}% 环比
            </div>
          </div>
        </div>
      </el-card>

      <el-card shadow="hover" class="stat-card">
        <div class="stat-content">
          <div class="stat-icon" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)">
            <el-icon><PieChart /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">整体毛利率</div>
            <div class="stat-value">{{ overview.grossProfitRate.toFixed(1) }}%</div>
            <div class="stat-tip">健康区间</div>
          </div>
        </div>
      </el-card>

      <el-card shadow="hover" class="stat-card">
        <div class="stat-content">
          <div class="stat-icon" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%)">
            <el-icon><Warning /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">退货率</div>
            <div class="stat-value">{{ overview.returnRate.toFixed(2) }}%</div>
            <div class="stat-tip">{{ overview.returnRate < 5 ? '正常' : '偏高' }}</div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 图表区域 -->
    <el-row :gutter="16">
      <!-- 销售趋势图 -->
      <el-col :span="16">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">销售趋势分析</span>
              <el-radio-group v-model="trendType" size="small" @change="loadTrendData">
                <el-radio-button label="day">按日</el-radio-button>
                <el-radio-button label="week">按周</el-radio-button>
                <el-radio-button label="month">按月</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="trendChartRef" class="chart-container"></div>
        </el-card>
      </el-col>

      <!-- 销售构成饼图 -->
      <el-col :span="8">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">销售构成分析</span>
              <el-radio-group v-model="compositionType" size="small" @change="loadCompositionData">
                <el-radio-button label="category">按分类</el-radio-button>
                <el-radio-button label="customer">按客户</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="compositionChartRef" class="chart-container" style="height: 350px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <!-- 商品销售排行 -->
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">商品销售排行 TOP10</span>
              <el-radio-group v-model="goodsOrderBy" size="small" @change="loadGoodsRankingData">
                <el-radio-button label="amount">按金额</el-radio-button>
                <el-radio-button label="qty">按数量</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="goodsRankingChartRef" class="chart-container"></div>
        </el-card>
      </el-col>

      <!-- 客户销售排行 -->
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span class="card-title">客户销售排行 TOP10</span>
          </template>
          <div ref="customerRankingChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <!-- 销售员业绩统计 -->
      <el-col :span="16">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span class="card-title">销售员业绩统计</span>
          </template>
          <div ref="salesmanChartRef" class="chart-container"></div>
        </el-card>
      </el-col>

      <!-- 订单状态分布 -->
      <el-col :span="8">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span class="card-title">订单状态分布</span>
          </template>
          <div ref="orderStatusChartRef" class="chart-container" style="height: 350px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import {
  TrendCharts, Refresh, Download, Money, Document, ShoppingCart,
  PieChart, Warning, CaretTop, CaretBottom
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import type { ECharts } from 'echarts'
import {
  getSaleOverview,
  getSaleTrend,
  getSaleComposition,
  getGoodsRanking,
  getCustomerRanking,
  getSalesmanPerformance,
  getOrderStatus,
  type SaleOverviewVO
} from '@/api/sale/report'

// 日期类型
const dateType = ref<'today' | 'week' | 'month' | 'quarter' | 'year' | 'custom'>('month')
const customDateRange = ref<string[]>([])
const loading = ref(false)

// 数据概览
const overview = ref<SaleOverviewVO>({
  totalAmount: 0,
  orderCount: 0,
  avgOrderAmount: 0,
  grossProfitRate: 0,
  returnRate: 0,
  compareData: {
    totalAmountRate: 0,
    orderCountRate: 0,
    avgOrderAmountRate: 0
  }
})

// 图表类型
const trendType = ref<'day' | 'week' | 'month'>('day')
const compositionType = ref<'category' | 'customer'>('category')
const goodsOrderBy = ref<'amount' | 'qty'>('amount')

// 图表实例
const trendChartRef = ref<HTMLElement>()
const compositionChartRef = ref<HTMLElement>()
const goodsRankingChartRef = ref<HTMLElement>()
const customerRankingChartRef = ref<HTMLElement>()
const salesmanChartRef = ref<HTMLElement>()
const orderStatusChartRef = ref<HTMLElement>()

let trendChart: ECharts | null = null
let compositionChart: ECharts | null = null
let goodsRankingChart: ECharts | null = null
let customerRankingChart: ECharts | null = null
let salesmanChart: ECharts | null = null
let orderStatusChart: ECharts | null = null

// 获取日期范围
function getDateRange(): { startDate: string; endDate: string } {
  const today = new Date()
  let startDate = ''
  let endDate = today.toISOString().split('T')[0]

  if (dateType.value === 'custom' && customDateRange.value.length === 2) {
    return { startDate: customDateRange.value[0], endDate: customDateRange.value[1] }
  }

  switch (dateType.value) {
    case 'today':
      startDate = endDate
      break
    case 'week':
      const weekAgo = new Date(today)
      weekAgo.setDate(today.getDate() - 7)
      startDate = weekAgo.toISOString().split('T')[0]
      break
    case 'month':
      const monthAgo = new Date(today)
      monthAgo.setMonth(today.getMonth() - 1)
      startDate = monthAgo.toISOString().split('T')[0]
      break
    case 'quarter':
      const quarterAgo = new Date(today)
      quarterAgo.setMonth(today.getMonth() - 3)
      startDate = quarterAgo.toISOString().split('T')[0]
      break
    case 'year':
      const yearAgo = new Date(today)
      yearAgo.setFullYear(today.getFullYear() - 1)
      startDate = yearAgo.toISOString().split('T')[0]
      break
  }

  return { startDate, endDate }
}

// 格式化数字
function formatNumber(num: number): string {
  if (num >= 10000) {
    return (num / 10000).toFixed(2) + '万'
  }
  return num.toFixed(2)
}

// 日期类型变化
function handleDateTypeChange() {
  if (dateType.value !== 'custom') {
    loadAllData()
  }
}

// 加载所有数据
async function loadAllData() {
  loading.value = true
  try {
    await Promise.all([
      loadOverviewData(),
      loadTrendData(),
      loadCompositionData(),
      loadGoodsRankingData(),
      loadCustomerRankingData(),
      loadSalesmanData(),
      loadOrderStatusData()
    ])
  } finally {
    loading.value = false
  }
}

// 加载概览数据
async function loadOverviewData() {
  try {
    const { startDate, endDate } = getDateRange()
    overview.value = await getSaleOverview(startDate, endDate)
  } catch (error) {
    console.error('加载概览数据失败:', error)
  }
}

// 加载销售趋势数据
async function loadTrendData() {
  try {
    const { startDate, endDate } = getDateRange()
    const data = await getSaleTrend(startDate, endDate, trendType.value)
    
    await nextTick()
    if (!trendChartRef.value) return
    
    if (!trendChart) {
      trendChart = echarts.init(trendChartRef.value)
    }

    const option = {
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'cross' }
      },
      legend: {
        data: ['销售额', '订单数'],
        top: 10
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '10%',
        top: '15%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: data.map(item => item.date),
        axisLabel: {
          rotate: 45,
          interval: 0
        }
      },
      yAxis: [
        {
          type: 'value',
          name: '销售额(元)',
          position: 'left'
        },
        {
          type: 'value',
          name: '订单数',
          position: 'right'
        }
      ],
      series: [
        {
          name: '销售额',
          type: 'line',
          smooth: true,
          data: data.map(item => item.amount),
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(102, 126, 234, 0.5)' },
              { offset: 1, color: 'rgba(102, 126, 234, 0.1)' }
            ])
          },
          itemStyle: { color: '#667eea' }
        },
        {
          name: '订单数',
          type: 'line',
          smooth: true,
          yAxisIndex: 1,
          data: data.map(item => item.orderCount),
          itemStyle: { color: '#f5576c' }
        }
      ]
    }
    
    trendChart.setOption(option)
  } catch (error) {
    console.error('加载趋势数据失败:', error)
  }
}

// 加载销售构成数据
async function loadCompositionData() {
  try {
    const { startDate, endDate } = getDateRange()
    const data = await getSaleComposition(startDate, endDate, compositionType.value)
    
    await nextTick()
    if (!compositionChartRef.value) return
    
    if (!compositionChart) {
      compositionChart = echarts.init(compositionChartRef.value)
    }

    const option = {
      tooltip: {
        trigger: 'item',
        formatter: '{a} <br/>{b}: ¥{c} ({d}%)'
      },
      legend: {
        orient: 'vertical',
        right: '5%',
        top: 'middle',
        itemGap: 12,
        textStyle: {
          fontSize: 12
        }
      },
      series: [
        {
          name: compositionType.value === 'category' ? '商品分类' : '客户',
          type: 'pie',
          radius: ['40%', '65%'],
          center: ['40%', '50%'],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 10,
            borderColor: '#fff',
            borderWidth: 2
          },
          label: {
            show: false,
            position: 'center'
          },
          emphasis: {
            label: {
              show: true,
              fontSize: 18,
              fontWeight: 'bold'
            }
          },
          labelLine: {
            show: false
          },
          data: data.map(item => ({
            name: item.name,
            value: item.amount
          }))
        }
      ]
    }
    
    compositionChart.setOption(option)
  } catch (error) {
    console.error('加载构成数据失败:', error)
  }
}

// 加载商品排行数据
async function loadGoodsRankingData() {
  try {
    const { startDate, endDate } = getDateRange()
    const data = await getGoodsRanking(startDate, endDate, 10, goodsOrderBy.value)
    
    await nextTick()
    if (!goodsRankingChartRef.value) return
    
    if (!goodsRankingChart) {
      goodsRankingChart = echarts.init(goodsRankingChartRef.value)
    }

    const option = {
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '5%',
        top: '5%',
        containLabel: true
      },
      xAxis: {
        type: 'value'
      },
      yAxis: {
        type: 'category',
        data: data.map(item => item.goodsName).reverse(),
        axisLabel: {
          interval: 0
        }
      },
      series: [
        {
          name: goodsOrderBy.value === 'amount' ? '销售额' : '销售数量',
          type: 'bar',
          data: data.map(item => goodsOrderBy.value === 'amount' ? item.totalAmount : item.totalQty).reverse(),
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
              { offset: 0, color: '#667eea' },
              { offset: 1, color: '#764ba2' }
            ])
          }
        }
      ]
    }
    
    goodsRankingChart.setOption(option)
  } catch (error) {
    console.error('加载商品排行失败:', error)
  }
}

// 加载客户排行数据
async function loadCustomerRankingData() {
  try {
    const { startDate, endDate } = getDateRange()
    const data = await getCustomerRanking(startDate, endDate, 10)
    
    await nextTick()
    if (!customerRankingChartRef.value) return
    
    if (!customerRankingChart) {
      customerRankingChart = echarts.init(customerRankingChartRef.value)
    }

    const option = {
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '5%',
        top: '5%',
        containLabel: true
      },
      xAxis: {
        type: 'value'
      },
      yAxis: {
        type: 'category',
        data: data.map(item => item.customerName).reverse(),
        axisLabel: {
          interval: 0
        }
      },
      series: [
        {
          name: '销售额',
          type: 'bar',
          data: data.map(item => item.totalAmount).reverse(),
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
              { offset: 0, color: '#4facfe' },
              { offset: 1, color: '#00f2fe' }
            ])
          }
        }
      ]
    }
    
    customerRankingChart.setOption(option)
  } catch (error) {
    console.error('加载客户排行失败:', error)
  }
}

// 加载销售员数据
async function loadSalesmanData() {
  try {
    const { startDate, endDate } = getDateRange()
    const data = await getSalesmanPerformance(startDate, endDate)
    
    await nextTick()
    if (!salesmanChartRef.value) return
    
    if (!salesmanChart) {
      salesmanChart = echarts.init(salesmanChartRef.value)
    }

    const option = {
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' }
      },
      legend: {
        data: ['销售额', '订单数'],
        top: 10
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '15%',
        top: '15%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: data.map(item => item.salesmanName),
        axisLabel: {
          interval: 0,
          rotate: 45
        }
      },
      yAxis: [
        {
          type: 'value',
          name: '销售额(元)',
          position: 'left'
        },
        {
          type: 'value',
          name: '订单数',
          position: 'right'
        }
      ],
      series: [
        {
          name: '销售额',
          type: 'bar',
          data: data.map(item => item.totalAmount),
          itemStyle: { color: '#43e97b' }
        },
        {
          name: '订单数',
          type: 'line',
          yAxisIndex: 1,
          data: data.map(item => item.orderCount),
          itemStyle: { color: '#f5576c' }
        }
      ]
    }
    
    salesmanChart.setOption(option)
  } catch (error) {
    console.error('加载销售员数据失败:', error)
  }
}

// 加载订单状态数据
async function loadOrderStatusData() {
  try {
    const { startDate, endDate } = getDateRange()
    const data = await getOrderStatus(startDate, endDate)
    
    await nextTick()
    if (!orderStatusChartRef.value) return
    
    if (!orderStatusChart) {
      orderStatusChart = echarts.init(orderStatusChartRef.value)
    }

    const option = {
      tooltip: {
        trigger: 'item',
        formatter: '{a} <br/>{b}: {c} ({d}%)'
      },
      legend: {
        orient: 'vertical',
        right: '5%',
        top: 'middle',
        itemGap: 12,
        textStyle: {
          fontSize: 12
        }
      },
      series: [
        {
          name: '订单状态',
          type: 'pie',
          radius: ['40%', '65%'],
          center: ['40%', '50%'],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 10,
            borderColor: '#fff',
            borderWidth: 2
          },
          label: {
            show: false,
            position: 'center'
          },
          emphasis: {
            label: {
              show: true,
              fontSize: 14,
              fontWeight: 'bold'
            }
          },
          labelLine: {
            show: false
          },
          data: data.map(item => ({
            name: item.statusName,
            value: item.count
          }))
        }
      ]
    }
    
    orderStatusChart.setOption(option)
  } catch (error) {
    console.error('加载订单状态失败:', error)
  }
}

// 导出报表
function handleExport() {
  ElMessage.info('导出功能开发中...')
}

// 窗口大小变化时重新渲染图表
function handleResize() {
  trendChart?.resize()
  compositionChart?.resize()
  goodsRankingChart?.resize()
  customerRankingChart?.resize()
  salesmanChart?.resize()
  orderStatusChart?.resize()
}

onMounted(() => {
  loadAllData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  compositionChart?.dispose()
  goodsRankingChart?.dispose()
  customerRankingChart?.dispose()
  salesmanChart?.dispose()
  orderStatusChart?.dispose()
})
</script>

<style scoped lang="scss">
.sale-report {
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  background: #f5f7fa;
}

.toolbar-card {
  :deep(.el-card__body) {
    padding: 16px;
  }
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  
  .toolbar-left {
    .page-title {
      margin: 0;
      font-size: 20px;
      font-weight: 600;
      color: #303133;
      display: flex;
      align-items: center;
      gap: 8px;
    }
  }
  
  .toolbar-right {
    display: flex;
    align-items: center;
    gap: 12px;
  }
}

.overview-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 16px;
}

.stat-card {
  :deep(.el-card__body) {
    padding: 20px;
  }
  
  .stat-content {
    display: flex;
    align-items: center;
    gap: 16px;
  }
  
  .stat-icon {
    width: 60px;
    height: 60px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 28px;
    color: white;
    flex-shrink: 0;
  }
  
  .stat-info {
    flex: 1;
    
    .stat-label {
      font-size: 14px;
      color: #909399;
      margin-bottom: 8px;
    }
    
    .stat-value {
      font-size: 24px;
      font-weight: 700;
      color: #303133;
      margin-bottom: 4px;
    }
    
    .stat-compare {
      font-size: 12px;
      display: flex;
      align-items: center;
      gap: 4px;
      
      &.up {
        color: #67c23a;
      }
      
      &.down {
        color: #f56c6c;
      }
    }
    
    .stat-tip {
      font-size: 12px;
      color: #67c23a;
    }
  }
}

.chart-card {
  :deep(.el-card__body) {
    padding: 20px;
  }
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .card-title {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
  }
  
  .chart-container {
    width: 100%;
    height: 400px;
  }
}

.el-row {
  margin-bottom: 16px;
  
  &:last-child {
    margin-bottom: 0;
  }
}
</style>

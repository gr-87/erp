<template>
  <div class="pos-report">
    <!-- 顶部工具栏 -->
    <el-card shadow="never" class="toolbar-card">
      <div class="toolbar">
        <div class="toolbar-left">
          <h2 class="page-title">
            <el-icon><TrendCharts /></el-icon>
            零售数据看板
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
            <div class="stat-label">总零售额</div>
            <div class="stat-value">¥{{ formatNumber(overview.totalAmount) }}</div>
            <div class="stat-compare" :class="overview.compareRate >= 0 ? 'up' : 'down'">
              <el-icon v-if="overview.compareRate >= 0"><CaretTop /></el-icon>
              <el-icon v-else><CaretBottom /></el-icon>
              {{ Math.abs(overview.compareRate).toFixed(1) }}% 环比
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
            <div class="stat-label">成单笔数</div>
            <div class="stat-value">{{ overview.orderCount }}</div>
            <div class="stat-compare" :class="overview.orderCountRate >= 0 ? 'up' : 'down'">
              <el-icon v-if="overview.orderCountRate >= 0"><CaretTop /></el-icon>
              <el-icon v-else><CaretBottom /></el-icon>
              {{ Math.abs(overview.orderCountRate).toFixed(1) }}% 环比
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
            <div class="stat-value">¥{{ overview.avgAmount.toFixed(2) }}</div>
            <div class="stat-compare" :class="overview.avgAmountRate >= 0 ? 'up' : 'down'">
              <el-icon v-if="overview.avgAmountRate >= 0"><CaretTop /></el-icon>
              <el-icon v-else><CaretBottom /></el-icon>
              {{ Math.abs(overview.avgAmountRate).toFixed(1) }}% 环比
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
            <div class="stat-value">{{ overview.profitRate.toFixed(1) }}%</div>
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
      <!-- 时段销售热力图 -->
      <el-col :span="24">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">📊 营业时段热力分析（每小时销售额）</span>
              <el-tag type="success" size="small">高峰时段：17:00-20:00</el-tag>
            </div>
          </template>
          <div ref="trendChartRef" class="chart-container" style="height: 300px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <!-- 支付方式统计 - 使用柱状图 -->
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">💳 支付方式统计</span>
              <el-radio-group v-model="paymentType" size="small" @change="loadPaymentData">
                <el-radio-button label="amount">按金额</el-radio-button>
                <el-radio-button label="count">按笔数</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="paymentChartRef" class="chart-container"></div>
        </el-card>
      </el-col>

      <!-- 收银员业绩雷达图 -->
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span class="card-title">👤 收银员综合业绩</span>
          </template>
          <div ref="cashierChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <!-- 商品销售排行 -->
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">🏆 热销商品 TOP10</span>
              <el-radio-group v-model="goodsOrderBy" size="small" @change="loadGoodsRankingData">
                <el-radio-button label="amount">按金额</el-radio-button>
                <el-radio-button label="qty">按数量</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="goodsRankingChartRef" class="chart-container"></div>
        </el-card>
      </el-col>

      <!-- 门店销售对比 - 使用玫瑰图 -->
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span class="card-title">🏪 门店销售贡献度</span>
          </template>
          <div ref="warehouseChartRef" class="chart-container"></div>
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

// 日期类型
const dateType = ref<'today' | 'week' | 'month' | 'quarter' | 'year' | 'custom'>('month')
const customDateRange = ref<string[]>([])
const loading = ref(false)

// 图表类型
const trendType = ref<'hour' | 'day' | 'week'>('hour')
const paymentType = ref<'amount' | 'count'>('amount')
const goodsOrderBy = ref<'amount' | 'qty'>('amount')

// 图表实例
const trendChartRef = ref<HTMLElement>()
const paymentChartRef = ref<HTMLElement>()
const goodsRankingChartRef = ref<HTMLElement>()
const cashierChartRef = ref<HTMLElement>()
const warehouseChartRef = ref<HTMLElement>()

let trendChart: ECharts | null = null
let paymentChart: ECharts | null = null
let goodsRankingChart: ECharts | null = null
let cashierChart: ECharts | null = null
let warehouseChart: ECharts | null = null

// 模拟数据 - 概览统计（基于 pos_sale 表）
const overview = ref({
  totalAmount: 132450.00,      // 总零售额 SUM(receivable_amount)
  orderCount: 386,              // 成单笔数 COUNT(*)
  avgAmount: 343.13,            // 客单价 totalAmount/orderCount
  profitRate: 28.5,             // 毛利率 (销售额-成本)/销售额
  returnRate: 1.2,              // 退货率
  compareRate: 8.4,             // 环比增长率
  orderCountRate: 12.0,
  avgAmountRate: -3.5
})

// 模拟数据 - 时段趋势（基于 pos_sale 按小时分组）
const hourlyTrendData = [
  { time: '08:00', amount: 1200, count: 5 },
  { time: '09:00', amount: 3500, count: 12 },
  { time: '10:00', amount: 4500, count: 15 },
  { time: '11:00', amount: 6800, count: 22 },
  { time: '12:00', amount: 8800, count: 28 },
  { time: '13:00', amount: 5200, count: 18 },
  { time: '14:00', amount: 6900, count: 21 },
  { time: '15:00', amount: 7500, count: 24 },
  { time: '16:00', amount: 9200, count: 30 },
  { time: '17:00', amount: 11000, count: 35 },
  { time: '18:00', amount: 13500, count: 42 },
  { time: '19:00', amount: 14500, count: 45 },
  { time: '20:00', amount: 12800, count: 38 },
  { time: '21:00', amount: 8500, count: 26 },
  { time: '22:00', amount: 3200, count: 10 }
]

// 模拟数据 - 支付方式分布（基于 pos_sale_payment 表）
const paymentData = [
  { name: '微信支付', value: 59512.50, count: 174, color: '#10b981', method: 2 },
  { name: '支付宝', value: 46357.50, count: 135, color: '#3b82f6', method: 3 },
  { name: '现金', value: 19890.00, count: 58, color: '#f59e0b', method: 1 },
  { name: '银行卡', value: 5295.00, count: 15, color: '#8b5cf6', method: 4 },
  { name: '会员储值', value: 1395.00, count: 4, color: '#ec4899', method: 5 }
]

// 模拟数据 - 商品销售排行（基于 pos_sale_item 表）
const goodsRankingData = [
  { goodsName: 'iPhone 15 Pro', totalAmount: 23996, totalQty: 4 },
  { goodsName: 'MacBook Pro', totalAmount: 19498.50, totalQty: 1.5 },
  { goodsName: 'AirPods Pro', totalAmount: 15192, totalQty: 8 },
  { goodsName: 'iPad Air', totalAmount: 14397, totalQty: 3 },
  { goodsName: 'Apple Watch', totalAmount: 12796, totalQty: 4 },
  { goodsName: '可口可乐', totalAmount: 450, totalQty: 150 },
  { goodsName: '薯片', totalAmount: 360, totalQty: 120 },
  { goodsName: '矿泉水', totalAmount: 300, totalQty: 150 },
  { goodsName: '巧克力', totalAmount: 280, totalQty: 70 },
  { goodsName: '面包', totalAmount: 240, totalQty: 80 }
]

// 模拟数据 - 收银员业绩（基于 pos_sale 按 cashier_id 分组）
const cashierData = [
  { cashierName: '王晓梅', totalAmount: 45800, orderCount: 124, avgAmount: 369 },
  { cashierName: '李强', totalAmount: 38200, orderCount: 98, avgAmount: 389 },
  { cashierName: '张悦', totalAmount: 31500, orderCount: 115, avgAmount: 273 },
  { cashierName: 'admin', totalAmount: 16950, orderCount: 49, avgAmount: 346 }
]

// 模拟数据 - 门店销售对比（基于 pos_sale 按 warehouse_id 分组）
const warehouseData = [
  { warehouseName: '主仓库', totalAmount: 85600, orderCount: 245 },
  { warehouseName: '分店A', totalAmount: 32450, orderCount: 95 },
  { warehouseName: '分店B', totalAmount: 14400, orderCount: 46 }
]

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
      loadTrendData(),
      loadPaymentData(),
      loadGoodsRankingData(),
      loadCashierData(),
      loadWarehouseData()
    ])
  } finally {
    loading.value = false
  }
}

// 加载时段趋势数据 - 改为柱状图热力图效果
async function loadTrendData() {
  await nextTick()
  if (!trendChartRef.value) return
  
  if (!trendChart) {
    trendChart = echarts.init(trendChartRef.value)
  }

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      formatter: (params: any) => {
        const data = params[0]
        return `${data.name}<br/>销售额: ¥${data.value.toLocaleString()}<br/>成单数: ${hourlyTrendData[data.dataIndex].count}笔`
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '8%',
      top: '8%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: hourlyTrendData.map(item => item.time),
      axisLabel: {
        interval: 0,
        fontSize: 11
      }
    },
    yAxis: {
      type: 'value',
      name: '销售额(元)',
      axisLabel: {
        formatter: (value: number) => {
          return value >= 1000 ? (value / 1000).toFixed(1) + 'k' : value
        }
      }
    },
    series: [
      {
        name: '销售额',
        type: 'bar',
        data: hourlyTrendData.map(item => item.amount),
        itemStyle: {
          color: (params: any) => {
            // 根据销售额设置颜色深浅
            const value = params.value
            if (value > 12000) return '#ef4444' // 红色 - 超高峰
            if (value > 8000) return '#f59e0b'  // 橙色 - 高峰
            if (value > 5000) return '#3b82f6'  // 蓝色 - 正常
            return '#94a3b8' // 灰色 - 低峰
          },
          borderRadius: [8, 8, 0, 0]
        },
        barWidth: '60%',
        label: {
          show: true,
          position: 'top',
          formatter: (params: any) => {
            const value = params.value
            return value >= 10000 ? (value / 1000).toFixed(1) + 'k' : value
          },
          fontSize: 10,
          color: '#666'
        }
      }
    ]
  }
  
  trendChart.setOption(option)
}

// 加载支付方式数据 - 改为横向柱状图
async function loadPaymentData() {
  await nextTick()
  if (!paymentChartRef.value) return
  
  if (!paymentChart) {
    paymentChart = echarts.init(paymentChartRef.value)
  }

  const dataKey = paymentType.value === 'amount' ? 'value' : 'count'
  const unit = paymentType.value === 'amount' ? '元' : '笔'
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      formatter: (params: any) => {
        const data = params[0]
        return `${data.name}<br/>${data.value} ${unit}`
      }
    },
    grid: {
      left: '15%',
      right: '10%',
      bottom: '5%',
      top: '5%',
      containLabel: true
    },
    xAxis: {
      type: 'value',
      axisLabel: {
        formatter: (value: number) => {
          if (paymentType.value === 'amount') {
            return value >= 10000 ? (value / 10000).toFixed(1) + '万' : value
          }
          return value
        }
      }
    },
    yAxis: {
      type: 'category',
      data: paymentData.map(item => item.name),
      axisLabel: {
        fontSize: 12
      }
    },
    series: [
      {
        type: 'bar',
        data: paymentData.map(item => ({
          value: item[dataKey],
          itemStyle: { color: item.color }
        })),
        barWidth: '50%',
        label: {
          show: true,
          position: 'right',
          formatter: (params: any) => {
            const value = params.value
            if (paymentType.value === 'amount') {
              return '¥' + (value >= 10000 ? (value / 10000).toFixed(1) + '万' : value.toLocaleString())
            }
            return value + '笔'
          },
          fontSize: 11,
          color: '#666'
        }
      }
    ]
  }
  
  paymentChart.setOption(option)
}

// 加载商品排行数据
async function loadGoodsRankingData() {
  await nextTick()
  if (!goodsRankingChartRef.value) return
  
  if (!goodsRankingChart) {
    goodsRankingChart = echarts.init(goodsRankingChartRef.value)
  }

  const dataKey = goodsOrderBy.value === 'amount' ? 'totalAmount' : 'totalQty'
  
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
      data: goodsRankingData.map(item => item.goodsName).reverse(),
      axisLabel: {
        interval: 0
      }
    },
    series: [
      {
        name: goodsOrderBy.value === 'amount' ? '销售额' : '销售数量',
        type: 'bar',
        data: goodsRankingData.map(item => item[dataKey]).reverse(),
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
}

// 加载收银员数据 - 改为雷达图
async function loadCashierData() {
  await nextTick()
  if (!cashierChartRef.value) return
  
  if (!cashierChart) {
    cashierChart = echarts.init(cashierChartRef.value)
  }

  // 计算各项指标的最大值用于雷达图
  const maxAmount = Math.max(...cashierData.map(item => item.totalAmount))
  const maxCount = Math.max(...cashierData.map(item => item.orderCount))
  const maxAvg = Math.max(...cashierData.map(item => item.avgAmount))

  const option = {
    tooltip: {
      trigger: 'item'
    },
    legend: {
      data: cashierData.map(item => item.cashierName),
      bottom: 10,
      itemGap: 20
    },
    radar: {
      indicator: [
        { name: '销售额', max: maxAmount },
        { name: '成单数', max: maxCount },
        { name: '客单价', max: maxAvg }
      ],
      radius: '65%',
      splitNumber: 4,
      axisName: {
        color: '#666',
        fontSize: 12
      },
      splitArea: {
        areaStyle: {
          color: ['rgba(64, 158, 255, 0.05)', 'rgba(64, 158, 255, 0.1)']
        }
      }
    },
    series: [
      {
        type: 'radar',
        data: cashierData.map((item, index) => ({
          name: item.cashierName,
          value: [item.totalAmount, item.orderCount, item.avgAmount],
          itemStyle: {
            color: ['#667eea', '#f5576c', '#43e97b', '#fbbf24'][index]
          },
          areaStyle: {
            opacity: 0.3
          }
        }))
      }
    ]
  }
  
  cashierChart.setOption(option)
}

// 加载门店数据 - 改为玫瑰图
async function loadWarehouseData() {
  await nextTick()
  if (!warehouseChartRef.value) return
  
  if (!warehouseChart) {
    warehouseChart = echarts.init(warehouseChartRef.value)
  }

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}<br/>销售额: ¥{c}<br/>占比: {d}%'
    },
    legend: {
      bottom: 10,
      left: 'center',
      itemGap: 20
    },
    series: [
      {
        type: 'pie',
        radius: [30, 120],
        center: ['50%', '45%'],
        roseType: 'area',
        itemStyle: {
          borderRadius: 8,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: true,
          formatter: '{b}\n¥{c}',
          fontSize: 12,
          color: '#666'
        },
        labelLine: {
          length: 15,
          length2: 10
        },
        data: warehouseData.map((item, index) => ({
          name: item.warehouseName,
          value: item.totalAmount,
          itemStyle: {
            color: ['#667eea', '#f5576c', '#43e97b'][index]
          }
        }))
      }
    ]
  }
  
  warehouseChart.setOption(option)
}

// 导出报表
function handleExport() {
  ElMessage.info('导出功能开发中...')
}

// 窗口大小变化时重新渲染图表
function handleResize() {
  trendChart?.resize()
  paymentChart?.resize()
  goodsRankingChart?.resize()
  cashierChart?.resize()
  warehouseChart?.resize()
}

onMounted(() => {
  loadAllData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  paymentChart?.dispose()
  goodsRankingChart?.dispose()
  cashierChart?.dispose()
  warehouseChart?.dispose()
})
</script>

<style scoped lang="scss">
.pos-report {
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

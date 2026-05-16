<template>
  <div class="finance-report">
    <!-- 顶部工具栏 -->
    <el-card shadow="never" class="toolbar-card">
      <div class="toolbar">
        <div class="toolbar-left">
          <h2 class="page-title">
            <el-icon><TrendCharts /></el-icon>
            财务数据看板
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
          <div class="stat-icon" style="background: #8b5cf6">
            <el-icon><CreditCard /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">应收账款总额</div>
            <div class="stat-value">¥{{ formatNumber(overview.receivableAmount) }}</div>
            <div class="stat-compare" :class="overview.receivableRate >= 0 ? 'up' : 'down'">
              <el-icon v-if="overview.receivableRate >= 0"><CaretTop /></el-icon>
              <el-icon v-else><CaretBottom /></el-icon>
              {{ Math.abs(overview.receivableRate).toFixed(1) }}% 环比
            </div>
            <div class="stat-tip" style="color: #f56c6c">逾期: ¥{{ formatNumber(overview.overdueReceivable) }}</div>
          </div>
        </div>
      </el-card>

      <el-card shadow="hover" class="stat-card">
        <div class="stat-content">
          <div class="stat-icon" style="background: #f59e0b">
            <el-icon><Wallet /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">应付账款总额</div>
            <div class="stat-value">¥{{ formatNumber(overview.payableAmount) }}</div>
            <div class="stat-compare" :class="overview.payableRate >= 0 ? 'up' : 'down'">
              <el-icon v-if="overview.payableRate >= 0"><CaretTop /></el-icon>
              <el-icon v-else><CaretBottom /></el-icon>
              {{ Math.abs(overview.payableRate).toFixed(1) }}% 环比
            </div>
            <div class="stat-tip" style="color: #f59e0b">7日内到期: ¥{{ formatNumber(overview.dueSoonPayable) }}</div>
          </div>
        </div>
      </el-card>

      <el-card shadow="hover" class="stat-card">
        <div class="stat-content">
          <div class="stat-icon" style="background: #3b82f6">
            <el-icon><Tickets /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">本期费用支出</div>
            <div class="stat-value">¥{{ formatNumber(overview.expenseAmount) }}</div>
            <div class="stat-compare" :class="overview.expenseRate >= 0 ? 'up' : 'down'">
              <el-icon v-if="overview.expenseRate >= 0"><CaretTop /></el-icon>
              <el-icon v-else><CaretBottom /></el-icon>
              {{ Math.abs(overview.expenseRate).toFixed(1) }}% 环比
            </div>
            <div class="stat-tip" :style="{ color: overview.budgetRate > 100 ? '#f56c6c' : '#67c23a' }">
              预算使用率: {{ overview.budgetRate.toFixed(1) }}%
            </div>
          </div>
        </div>
      </el-card>

      <el-card shadow="hover" class="stat-card">
        <div class="stat-content">
          <div class="stat-icon" style="background: #10b981">
            <el-icon><Money /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">净现金流</div>
            <div class="stat-value" :style="{ color: overview.netCashFlow >= 0 ? '#10b981' : '#f56c6c' }">
              ¥{{ formatNumber(overview.netCashFlow) }}
            </div>
            <div class="stat-compare" :class="overview.cashFlowRate >= 0 ? 'up' : 'down'">
              <el-icon v-if="overview.cashFlowRate >= 0"><CaretTop /></el-icon>
              <el-icon v-else><CaretBottom /></el-icon>
              {{ Math.abs(overview.cashFlowRate).toFixed(1) }}% 环比
            </div>
            <div class="stat-tip" :style="{ color: overview.netCashFlow >= 0 ? '#67c23a' : '#f56c6c' }">
              {{ overview.netCashFlow >= 0 ? '流动性健康' : '流动性紧张' }}
            </div>
          </div>
        </div>
      </el-card>

      <el-card shadow="hover" class="stat-card">
        <div class="stat-content">
          <div class="stat-icon" style="background: #ec4899">
            <el-icon><Refresh /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">资金周转率</div>
            <div class="stat-value">{{ overview.turnoverDays }} 天</div>
            <div class="stat-compare" :class="overview.turnoverRate <= 0 ? 'up' : 'down'">
              <el-icon v-if="overview.turnoverRate <= 0"><CaretTop /></el-icon>
              <el-icon v-else><CaretBottom /></el-icon>
              {{ Math.abs(overview.turnoverRate).toFixed(1) }}% 同比
            </div>
            <div class="stat-tip" style="color: #67c23a">优于行业平均</div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 图表区域 -->
    <el-row :gutter="16">
      <!-- 资金流动趋势图 -->
      <el-col :span="16">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">资金流动趋势</span>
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

      <!-- 账款结构分析 -->
      <el-col :span="8">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">账款结构分析</span>
              <el-radio-group v-model="structureType" size="small" @change="loadStructureData">
                <el-radio-button label="receivable">应收</el-radio-button>
                <el-radio-button label="payable">应付</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="structureChartRef" class="chart-container" style="height: 350px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <!-- 应收账龄分析 -->
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span class="card-title">应收账龄分析 TOP10</span>
          </template>
          <div ref="receivableAgingChartRef" class="chart-container"></div>
        </el-card>
      </el-col>

      <!-- 应付账龄分析 -->
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span class="card-title">应付账龄分析 TOP10</span>
          </template>
          <div ref="payableAgingChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <!-- 费用分类统计 -->
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span class="card-title">费用分类统计</span>
          </template>
          <div ref="expenseCategoryChartRef" class="chart-container"></div>
        </el-card>
      </el-col>

      <!-- 费用趋势分析 -->
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span class="card-title">费用趋势分析</span>
          </template>
          <div ref="expenseTrendChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <!-- 收付款方式分析 -->
      <el-col :span="8">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">收付款方式分析</span>
              <el-radio-group v-model="paymentType" size="small" @change="loadPaymentData">
                <el-radio-button label="receipt">收款</el-radio-button>
                <el-radio-button label="payment">付款</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="paymentMethodChartRef" class="chart-container" style="height: 350px"></div>
        </el-card>
      </el-col>

      <!-- 部门费用排行 -->
      <el-col :span="8">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span class="card-title">部门费用排行 TOP10</span>
          </template>
          <div ref="deptExpenseChartRef" class="chart-container" style="height: 350px"></div>
        </el-card>
      </el-col>

      <!-- 财务预警 -->
      <el-col :span="8">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span class="card-title">财务预警</span>
          </template>
          <div class="warning-list">
            <div v-for="(item, index) in warningList" :key="index" class="warning-item" :class="item.type">
              <div class="warning-icon">
                <el-icon><Warning /></el-icon>
              </div>
              <div class="warning-content">
                <div class="warning-title">{{ item.title }}</div>
                <div class="warning-desc">{{ item.count }}笔 / ¥{{ formatNumber(item.amount) }}</div>
              </div>
            </div>
            <el-empty v-if="warningList.length === 0" description="暂无预警信息" :image-size="80" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import {
  TrendCharts, Refresh, Download, Money, CreditCard, Wallet, Tickets,
  Warning, CaretTop, CaretBottom
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import type { ECharts } from 'echarts'

// 日期类型
const dateType = ref<'today' | 'week' | 'month' | 'quarter' | 'year' | 'custom'>('month')
const customDateRange = ref<string[]>([])
const loading = ref(false)

// 图表类型
const trendType = ref<'day' | 'week' | 'month'>('day')
const structureType = ref<'receivable' | 'payable'>('receivable')
const paymentType = ref<'receipt' | 'payment'>('receipt')

// 数据概览
const overview = ref({
  receivableAmount: 285600.00,    // 应收账款总额
  receivableRate: 8.5,             // 环比增长率
  overdueReceivable: 45200.00,     // 逾期应收
  payableAmount: 198500.00,        // 应付账款总额
  payableRate: -3.2,               // 环比增长率
  dueSoonPayable: 32800.00,        // 7日内到期
  expenseAmount: 156800.00,        // 费用支出
  expenseRate: 12.3,               // 环比增长率
  budgetRate: 78.4,                // 预算使用率
  netCashFlow: 89300.00,           // 净现金流
  cashFlowRate: 15.6,              // 环比增长率
  turnoverDays: 45,                // 周转天数
  turnoverRate: -5.2               // 同比变化
})

// 图表实例
const trendChartRef = ref<HTMLElement>()
const structureChartRef = ref<HTMLElement>()
const receivableAgingChartRef = ref<HTMLElement>()
const payableAgingChartRef = ref<HTMLElement>()
const expenseCategoryChartRef = ref<HTMLElement>()
const expenseTrendChartRef = ref<HTMLElement>()
const paymentMethodChartRef = ref<HTMLElement>()
const deptExpenseChartRef = ref<HTMLElement>()

let trendChart: ECharts | null = null
let structureChart: ECharts | null = null
let receivableAgingChart: ECharts | null = null
let payableAgingChart: ECharts | null = null
let expenseCategoryChart: ECharts | null = null
let expenseTrendChart: ECharts | null = null
let paymentMethodChart: ECharts | null = null
let deptExpenseChart: ECharts | null = null

// 模拟数据 - 资金流动趋势
const cashFlowTrendData = [
  { date: '01-15', receipt: 45000, payment: 32000, expense: 8500 },
  { date: '01-16', receipt: 52000, payment: 28000, expense: 9200 },
  { date: '01-17', receipt: 38000, payment: 45000, expense: 7800 },
  { date: '01-18', receipt: 61000, payment: 35000, expense: 10500 },
  { date: '01-19', receipt: 48000, payment: 29000, expense: 8900 },
  { date: '01-20', receipt: 55000, payment: 38000, expense: 11200 },
  { date: '01-21', receipt: 42000, payment: 31000, expense: 7600 }
]

// 模拟数据 - 应收账款结构
const receivableStructureData = [
  { name: '未收款', value: 185600, status: 0 },
  { name: '部分收款', value: 65000, status: 1 },
  { name: '已收款', value: 35000, status: 2 }
]

// 模拟数据 - 应付账款结构
const payableStructureData = [
  { name: '未付款', value: 128500, status: 0 },
  { name: '部分付款', value: 45000, status: 1 },
  { name: '已付款', value: 25000, status: 2 }
]

// 模拟数据 - 应收账龄
const receivableAgingData = [
  { customer: '华为技术', normal: 85000, overdue30: 15000, overdue60: 8000, overdue90: 2000 },
  { customer: '小米科技', normal: 62000, overdue30: 12000, overdue60: 5000, overdue90: 0 },
  { customer: 'OPPO', normal: 48000, overdue30: 8000, overdue60: 3000, overdue90: 1000 },
  { customer: 'vivo', normal: 45000, overdue30: 6000, overdue60: 2000, overdue90: 0 },
  { customer: '联想集团', normal: 38000, overdue30: 5000, overdue60: 0, overdue90: 0 },
  { customer: '戴尔中国', normal: 32000, overdue30: 4000, overdue60: 1000, overdue90: 0 },
  { customer: '惠普中国', normal: 28000, overdue30: 3000, overdue60: 0, overdue90: 0 },
  { customer: '苹果中国', normal: 25000, overdue30: 2000, overdue60: 0, overdue90: 0 },
  { customer: '三星电子', normal: 22000, overdue30: 1500, overdue60: 500, overdue90: 0 },
  { customer: '索尼中国', normal: 18000, overdue30: 1000, overdue60: 0, overdue90: 0 }
]

// 模拟数据 - 应付账龄
const payableAgingData = [
  { supplier: '深圳供应商A', normal: 65000, dueSoon: 12000, overdue: 3000 },
  { supplier: '广州供应商B', normal: 48000, dueSoon: 8000, overdue: 2000 },
  { supplier: '上海供应商C', normal: 42000, dueSoon: 6000, overdue: 0 },
  { supplier: '北京供应商D', normal: 38000, dueSoon: 5000, overdue: 1000 },
  { supplier: '杭州供应商E', normal: 32000, dueSoon: 4000, overdue: 0 },
  { supplier: '成都供应商F', normal: 28000, dueSoon: 3000, overdue: 500 },
  { supplier: '武汉供应商G', normal: 25000, dueSoon: 2500, overdue: 0 },
  { supplier: '南京供应商H', normal: 22000, dueSoon: 2000, overdue: 0 },
  { supplier: '西安供应商I', normal: 18000, dueSoon: 1500, overdue: 0 },
  { supplier: '重庆供应商J', normal: 15000, dueSoon: 1000, overdue: 0 }
]

// 模拟数据 - 费用分类
const expenseCategoryData = [
  { name: '运费', value: 35600 },
  { name: '仓储费', value: 28500 },
  { name: '办公费', value: 18900 },
  { name: '差旅费', value: 22400 },
  { name: '营销费', value: 31200 },
  { name: '工资薪酬', value: 12800 },
  { name: '房租水电', value: 5200 },
  { name: '其他费用', value: 2200 }
]

// 模拟数据 - 费用趋势
const expenseTrendData = [
  { month: '07月', amount: 125000, budget: 150000 },
  { month: '08月', amount: 138000, budget: 150000 },
  { month: '09月', amount: 142000, budget: 150000 },
  { month: '10月', amount: 155000, budget: 150000 },
  { month: '11月', amount: 148000, budget: 150000 },
  { month: '12月', amount: 162000, budget: 150000 },
  { month: '01月', amount: 156800, budget: 200000 }
]

// 模拟数据 - 收款方式
const receiptMethodData = [
  { name: '银行转账', value: 185600 },
  { name: '现金', value: 45200 },
  { name: '支票', value: 28500 },
  { name: '微信', value: 15800 },
  { name: '支付宝', value: 10500 }
]

// 模拟数据 - 付款方式
const paymentMethodData = [
  { name: '银行转账', value: 165000 },
  { name: '现金', value: 22500 },
  { name: '支票', value: 11000 }
]

// 模拟数据 - 部门费用
const deptExpenseData = [
  { dept: '销售部', amount: 45600, budget: 50000 },
  { dept: '采购部', amount: 38200, budget: 40000 },
  { dept: '仓储部', amount: 28500, budget: 30000 },
  { dept: '财务部', amount: 15800, budget: 20000 },
  { dept: '行政部', amount: 12600, budget: 15000 },
  { dept: '技术部', amount: 8900, budget: 10000 },
  { dept: '人事部', amount: 5200, budget: 8000 },
  { dept: '市场部', amount: 2000, budget: 5000 }
]

// 预警列表
const warningList = ref([
  { type: 'danger', title: '逾期应收账款', count: 12, amount: 45200 },
  { type: 'warning', title: '即将到期应付', count: 8, amount: 32800 },
  { type: 'info', title: '超预算费用', count: 3, amount: 18500 },
  { type: 'primary', title: '异常大额支出', count: 2, amount: 85000 }
])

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
      loadStructureData(),
      loadReceivableAgingData(),
      loadPayableAgingData(),
      loadExpenseCategoryData(),
      loadExpenseTrendData(),
      loadPaymentData(),
      loadDeptExpenseData()
    ])
  } finally {
    loading.value = false
  }
}

// 加载资金流动趋势
async function loadTrendData() {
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
      data: ['收款金额', '付款金额', '费用支出'],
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
      data: cashFlowTrendData.map(item => item.date)
    },
    yAxis: {
      type: 'value',
      name: '金额(元)'
    },
    series: [
      {
        name: '收款金额',
        type: 'line',
        smooth: true,
        data: cashFlowTrendData.map(item => item.receipt),
        itemStyle: { color: '#10b981' },
        areaStyle: { color: 'rgba(16, 185, 129, 0.1)' }
      },
      {
        name: '付款金额',
        type: 'line',
        smooth: true,
        data: cashFlowTrendData.map(item => item.payment),
        itemStyle: { color: '#f59e0b' }
      },
      {
        name: '费用支出',
        type: 'line',
        smooth: true,
        data: cashFlowTrendData.map(item => item.expense),
        itemStyle: { color: '#3b82f6' }
      }
    ]
  }
  
  trendChart.setOption(option)
}

// 加载账款结构数据
async function loadStructureData() {
  await nextTick()
  if (!structureChartRef.value) return
  
  if (!structureChart) {
    structureChart = echarts.init(structureChartRef.value)
  }

  const data = structureType.value === 'receivable' ? receivableStructureData : payableStructureData
  const colors = ['#f59e0b', '#3b82f6', '#10b981']

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      formatter: (params: any) => {
        const item = params[0]
        const total = data.reduce((sum, d) => sum + d.value, 0)
        const percent = ((item.value / total) * 100).toFixed(2)
        return `${item.name}<br/>金额: ¥${item.value.toLocaleString()}<br/>占比: ${percent}%`
      }
    },
    grid: {
      left: '15%',
      right: '15%',
      bottom: '10%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'value',
      axisLabel: {
        formatter: (value: number) => {
          return value >= 10000 ? (value / 10000).toFixed(0) + '万' : value
        }
      }
    },
    yAxis: {
      type: 'category',
      data: data.map(item => item.name),
      axisLabel: {
        fontSize: 13
      }
    },
    series: [
      {
        type: 'bar',
        data: data.map((item, index) => ({
          value: item.value,
          itemStyle: { 
            color: colors[index],
            borderRadius: [0, 8, 8, 0]
          }
        })),
        barWidth: '50%',
        label: {
          show: true,
          position: 'right',
          formatter: (params: any) => {
            const total = data.reduce((sum, d) => sum + d.value, 0)
            const percent = ((params.value / total) * 100).toFixed(1)
            return `¥${(params.value / 10000).toFixed(1)}万 (${percent}%)`
          },
          fontSize: 12,
          color: '#666'
        }
      }
    ]
  }
  
  structureChart.setOption(option)
}

// 加载应收账龄数据
async function loadReceivableAgingData() {
  await nextTick()
  if (!receivableAgingChartRef.value) return
  
  if (!receivableAgingChart) {
    receivableAgingChart = echarts.init(receivableAgingChartRef.value)
  }

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    legend: {
      data: ['未逾期', '逾期30天内', '逾期30-60天', '逾期60天以上'],
      top: 10
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '5%',
      top: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'value'
    },
    yAxis: {
      type: 'category',
      data: receivableAgingData.map(item => item.customer)
    },
    series: [
      {
        name: '未逾期',
        type: 'bar',
        stack: 'total',
        data: receivableAgingData.map(item => item.normal),
        itemStyle: { color: '#10b981' }
      },
      {
        name: '逾期30天内',
        type: 'bar',
        stack: 'total',
        data: receivableAgingData.map(item => item.overdue30),
        itemStyle: { color: '#fbbf24' }
      },
      {
        name: '逾期30-60天',
        type: 'bar',
        stack: 'total',
        data: receivableAgingData.map(item => item.overdue60),
        itemStyle: { color: '#f59e0b' }
      },
      {
        name: '逾期60天以上',
        type: 'bar',
        stack: 'total',
        data: receivableAgingData.map(item => item.overdue90),
        itemStyle: { color: '#ef4444' }
      }
    ]
  }
  
  receivableAgingChart.setOption(option)
}

// 加载应付账龄数据
async function loadPayableAgingData() {
  await nextTick()
  if (!payableAgingChartRef.value) return
  
  if (!payableAgingChart) {
    payableAgingChart = echarts.init(payableAgingChartRef.value)
  }

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    legend: {
      data: ['未到期', '7天内到期', '已逾期'],
      top: 10
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '5%',
      top: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'value'
    },
    yAxis: {
      type: 'category',
      data: payableAgingData.map(item => item.supplier)
    },
    series: [
      {
        name: '未到期',
        type: 'bar',
        stack: 'total',
        data: payableAgingData.map(item => item.normal),
        itemStyle: { color: '#10b981' }
      },
      {
        name: '7天内到期',
        type: 'bar',
        stack: 'total',
        data: payableAgingData.map(item => item.dueSoon),
        itemStyle: { color: '#fbbf24' }
      },
      {
        name: '已逾期',
        type: 'bar',
        stack: 'total',
        data: payableAgingData.map(item => item.overdue),
        itemStyle: { color: '#ef4444' }
      }
    ]
  }
  
  payableAgingChart.setOption(option)
}

// 加载费用分类数据
async function loadExpenseCategoryData() {
  await nextTick()
  if (!expenseCategoryChartRef.value) return
  
  if (!expenseCategoryChart) {
    expenseCategoryChart = echarts.init(expenseCategoryChartRef.value)
  }

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: ¥{c} ({d}%)'
    },
    legend: {
      bottom: 10,
      left: 'center'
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
        data: expenseCategoryData.map((item, index) => ({
          name: item.name,
          value: item.value,
          itemStyle: {
            color: ['#8b5cf6', '#3b82f6', '#10b981', '#fbbf24', '#f59e0b', '#ef4444', '#ec4899', '#6366f1'][index]
          }
        }))
      }
    ]
  }
  
  expenseCategoryChart.setOption(option)
}

// 加载费用趋势数据
async function loadExpenseTrendData() {
  await nextTick()
  if (!expenseTrendChartRef.value) return
  
  if (!expenseTrendChart) {
    expenseTrendChart = echarts.init(expenseTrendChartRef.value)
  }

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'cross' }
    },
    legend: {
      data: ['费用支出', '预算额度', '预算执行率'],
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
      data: expenseTrendData.map(item => item.month)
    },
    yAxis: [
      {
        type: 'value',
        name: '金额(元)',
        position: 'left'
      },
      {
        type: 'value',
        name: '执行率(%)',
        position: 'right',
        max: 120
      }
    ],
    series: [
      {
        name: '费用支出',
        type: 'bar',
        data: expenseTrendData.map(item => item.amount),
        itemStyle: { color: '#3b82f6' }
      },
      {
        name: '预算额度',
        type: 'line',
        data: expenseTrendData.map(item => item.budget),
        itemStyle: { color: '#10b981' },
        lineStyle: { type: 'dashed' }
      },
      {
        name: '预算执行率',
        type: 'line',
        yAxisIndex: 1,
        data: expenseTrendData.map(item => ((item.amount / item.budget) * 100).toFixed(1)),
        itemStyle: { color: '#f59e0b' }
      }
    ]
  }
  
  expenseTrendChart.setOption(option)
}

// 加载收付款方式数据
async function loadPaymentData() {
  await nextTick()
  if (!paymentMethodChartRef.value) return
  
  if (!paymentMethodChart) {
    paymentMethodChart = echarts.init(paymentMethodChartRef.value)
  }

  const data = paymentType.value === 'receipt' ? receiptMethodData : paymentMethodData

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    grid: {
      left: '15%',
      right: '10%',
      bottom: '5%',
      top: '5%',
      containLabel: true
    },
    xAxis: {
      type: 'value'
    },
    yAxis: {
      type: 'category',
      data: data.map(item => item.name)
    },
    series: [
      {
        type: 'bar',
        data: data.map((item, index) => ({
          value: item.value,
          itemStyle: {
            color: ['#8b5cf6', '#3b82f6', '#10b981', '#fbbf24', '#f59e0b'][index]
          }
        })),
        barWidth: '50%',
        label: {
          show: true,
          position: 'right',
          formatter: (params: any) => '¥' + (params.value / 10000).toFixed(1) + '万'
        }
      }
    ]
  }
  
  paymentMethodChart.setOption(option)
}

// 加载部门费用数据
async function loadDeptExpenseData() {
  await nextTick()
  if (!deptExpenseChartRef.value) return
  
  if (!deptExpenseChart) {
    deptExpenseChart = echarts.init(deptExpenseChartRef.value)
  }

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    grid: {
      left: '15%',
      right: '10%',
      bottom: '5%',
      top: '5%',
      containLabel: true
    },
    xAxis: {
      type: 'value'
    },
    yAxis: {
      type: 'category',
      data: deptExpenseData.map(item => item.dept)
    },
    series: [
      {
        type: 'bar',
        data: deptExpenseData.map(item => ({
          value: item.amount,
          itemStyle: {
            color: item.amount > item.budget ? '#ef4444' : '#3b82f6'
          }
        })),
        barWidth: '50%',
        label: {
          show: true,
          position: 'right',
          formatter: (params: any) => {
            const item = deptExpenseData[params.dataIndex]
            const rate = ((item.amount / item.budget) * 100).toFixed(0)
            return rate + '%'
          }
        }
      }
    ]
  }
  
  deptExpenseChart.setOption(option)
}

// 导出报表
function handleExport() {
  ElMessage.info('导出功能开发中...')
}

// 窗口大小变化时重新渲染图表
function handleResize() {
  trendChart?.resize()
  structureChart?.resize()
  receivableAgingChart?.resize()
  payableAgingChart?.resize()
  expenseCategoryChart?.resize()
  expenseTrendChart?.resize()
  paymentMethodChart?.resize()
  deptExpenseChart?.resize()
}

onMounted(() => {
  loadAllData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  structureChart?.dispose()
  receivableAgingChart?.dispose()
  payableAgingChart?.dispose()
  expenseCategoryChart?.dispose()
  expenseTrendChart?.dispose()
  paymentMethodChart?.dispose()
  deptExpenseChart?.dispose()
})
</script>

<style scoped lang="scss">
.finance-report {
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
      margin-bottom: 4px;
      
      &.up {
        color: #67c23a;
      }
      
      &.down {
        color: #f56c6c;
      }
    }
    
    .stat-tip {
      font-size: 12px;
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

.warning-list {
  padding: 10px 0;
  max-height: 350px;
  overflow-y: auto;
  
  .warning-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px;
    margin-bottom: 12px;
    border-radius: 8px;
    background: #f5f7fa;
    transition: all 0.3s;
    
    &:hover {
      transform: translateX(4px);
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    }
    
    &:last-child {
      margin-bottom: 0;
    }
    
    .warning-icon {
      width: 40px;
      height: 40px;
      border-radius: 8px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 20px;
      color: white;
      flex-shrink: 0;
    }
    
    .warning-content {
      flex: 1;
      
      .warning-title {
        font-size: 14px;
        font-weight: 600;
        color: #303133;
        margin-bottom: 4px;
      }
      
      .warning-desc {
        font-size: 12px;
        color: #909399;
      }
    }
    
    &.danger {
      border-left: 4px solid #ef4444;
      
      .warning-icon {
        background: #ef4444;
      }
    }
    
    &.warning {
      border-left: 4px solid #fbbf24;
      
      .warning-icon {
        background: #fbbf24;
      }
    }
    
    &.info {
      border-left: 4px solid #3b82f6;
      
      .warning-icon {
        background: #3b82f6;
      }
    }
    
    &.primary {
      border-left: 4px solid #8b5cf6;
      
      .warning-icon {
        background: #8b5cf6;
      }
    }
  }
}

.el-row {
  margin-bottom: 16px;
  
  &:last-child {
    margin-bottom: 0;
  }
}
</style>

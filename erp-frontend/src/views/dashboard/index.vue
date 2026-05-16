<template>
  <div class="dashboard animate-fade-in">
    <!-- 顶部标题 -->
    <div class="dashboard-header">
      <div>
        <h1 class="page-title">智能经营看板</h1>
        <p class="page-subtitle">
          <span class="status-dot"></span>
          系统正常运行中 · 业务数据已实时更新
        </p>
      </div>
      <el-button type="primary" @click="$router.push('/sale/order')">
        <el-icon><DocumentAdd /></el-icon>
        创建销售单
      </el-button>
    </div>

    <!-- 核心指标 -->
    <div class="stat-grid">
      <StatCard 
        title="累计销售额" 
        value="¥ 1,284,300" 
        icon="Money" 
        trend="+12.5%" 
        color="blue"
        sub-value="含零售与批发订单"
      />
      <StatCard 
        title="采购支出" 
        value="¥ 856,200" 
        icon="ShoppingCart" 
        trend="+5.2%" 
        color="indigo"
        sub-value="本月待支付 ¥42,000"
      />
      <StatCard 
        title="库存总估值" 
        value="¥ 4,520,000" 
        icon="Box" 
        trend="-0.8%" 
        color="green"
        sub-value="3个品类库存紧张"
      />
      <StatCard 
        title="经营净利润" 
        value="¥ 428,100" 
        icon="PieChart" 
        trend="+15.2%" 
        color="purple"
        sub-value="净利率 28.4%"
      />
    </div>

    <!-- 中间区域 -->
    <div class="middle-section">
      <!-- 图表区 -->
      <div class="chart-card">
        <div class="chart-header">
          <div>
            <h3 class="card-title">收支动态平衡</h3>
            <p class="card-subtitle">Cash Flow Analysis</p>
          </div>
          <div class="chart-legend">
            <span class="legend-item blue">销售收入</span>
            <span class="legend-item gray">采购支出</span>
          </div>
        </div>
        <div ref="cashFlowChartRef" class="chart-container"></div>
      </div>

      <!-- 右侧快捷入口 -->
      <div class="quick-section">
        <div class="quick-card">
          <h3 class="card-title">
            <el-icon color="#eab308"><Lightning /></el-icon>
            智能快捷入口
          </h3>
          <div class="shortcut-grid">
            <ShortcutBtn icon="Money" label="快速收银" path="/pos/cashier" color="blue" />
            <ShortcutBtn icon="DocumentAdd" label="销售开单" path="/sale/order" color="indigo" />
            <ShortcutBtn icon="Download" label="采购入库" path="/purchase/receipt" color="green" />
            <ShortcutBtn icon="Finished" label="库存盘点" path="/wms/inventory" color="purple" />
          </div>
        </div>

        <div class="todo-card">
          <h3 class="card-title">
            <span class="todo-dot"></span>
            高优先级待办
          </h3>
          <div class="todo-list">
            <TodoItem 
              icon="Clock" 
              label="待审批采购申请" 
              count="5" 
              color="yellow"
              @click="$router.push('/purchase/request')"
            />
            <TodoItem 
              icon="Warning" 
              label="库存紧张预警" 
              count="3" 
              color="orange"
              @click="$router.push('/wms/stock')"
            />
            <TodoItem 
              icon="Van" 
              label="今日待发货订单" 
              count="12" 
              color="blue"
              @click="$router.push('/sale/delivery')"
            />
          </div>
          <el-button class="todo-btn" @click="$router.push('/purchase/request')">
            进入审批中心
          </el-button>
        </div>
      </div>
    </div>

    <!-- 底部区域 -->
    <div class="bottom-section">
      <!-- 库存结构 -->
      <div class="pie-card">
        <h3 class="card-title">库存品类资产结构</h3>
        <div ref="inventoryPieRef" class="chart-container"></div>
        <div class="category-list">
          <div v-for="item in categoryData" :key="item.name" class="category-item">
            <span class="category-dot" :style="{ background: item.color }"></span>
            <span class="category-name">{{ item.name }}</span>
            <span class="category-value">{{ item.value }}%</span>
          </div>
        </div>
      </div>

      <!-- 交易流水 -->
      <div class="table-card">
        <div class="table-header">
          <div>
            <h3 class="card-title">业务全链路流水</h3>
            <p class="card-subtitle">Real-time Transaction Stream</p>
          </div>
          <el-button link type="primary" @click="$router.push('/wms/flow')">
            查看库存记录流水
          </el-button>
        </div>
        <el-table :data="transactionData" stripe>
          <el-table-column prop="id" label="单据号" width="140">
            <template #default="{ row }">
              <span class="mono-text">{{ row.id }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="type" label="业务类型" width="140">
            <template #default="{ row }">
              <el-icon class="type-icon"><component :is="row.icon" /></el-icon>
              {{ row.type }}
            </template>
          </el-table-column>
          <el-table-column prop="partner" label="往来对象" />
          <el-table-column prop="amount" label="金额" width="150" align="right">
            <template #default="{ row }">
              <span :class="row.amount.startsWith('+') ? 'text-green' : 'text-red'">
                {{ row.amount }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="120" align="center">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)" size="small" round>
                {{ row.status }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { Lightning } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import StatCard from './components/StatCard.vue'
import ShortcutBtn from './components/ShortcutBtn.vue'
import TodoItem from './components/TodoItem.vue'

const cashFlowChartRef = ref<HTMLElement | null>(null)
const inventoryPieRef = ref<HTMLElement | null>(null)
let cashFlowChart: echarts.ECharts | null = null
let inventoryPieChart: echarts.ECharts | null = null

const categoryData = [
  { name: '智能手机', value: 45, color: '#3b82f6' },
  { name: '笔记本电脑', value: 25, color: '#6366f1' },
  { name: '数码配件', value: 20, color: '#8b5cf6' },
  { name: '办公设备', value: 10, color: '#f59e0b' }
]

const transactionData = [
  { id: 'XS20240322', type: '销售入账', partner: '腾讯科技有限公司', amount: '+ ¥ 58,000.00', status: '已完成', icon: 'Top' },
  { id: 'CG20240315', type: '采购支出', partner: '苹果中国有限公司', amount: '- ¥ 399,950.00', status: '部分入库', icon: 'Box' },
  { id: 'RET20240322', type: '零售收款', partner: '散客 (POS)', amount: '+ ¥ 5,999.00', status: '已完成', icon: 'Money' },
  { id: 'FY20240321', type: '费用报销', partner: '行政部 - 张三', amount: '- ¥ 120.00', status: '待审核', icon: 'Ticket' },
  { id: 'DB20240320', type: '库存调拨', partner: '一号仓 -> 二号仓', amount: '---', status: '进行中', icon: 'Sort' }
]

const initCashFlowChart = () => {
  if (!cashFlowChartRef.value) return
  cashFlowChart = echarts.init(cashFlowChartRef.value)
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    grid: {
      left: '0%',
      right: '0%',
      bottom: '0%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'],
      axisLine: { lineStyle: { color: '#e5e7eb' } },
      axisLabel: { color: '#9ca3af' }
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { type: 'dashed', color: '#f3f4f6' } },
      axisLabel: { color: '#9ca3af' }
    },
    series: [
      {
        name: '销售收入',
        type: 'bar',
        barWidth: '20%',
        data: [120, 200, 150, 80, 70, 110, 130],
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#3b82f6' },
            { offset: 1, color: '#60a5fa' }
          ]),
          borderRadius: [4, 4, 0, 0]
        }
      },
      {
        name: '采购支出',
        type: 'bar',
        barWidth: '20%',
        data: [80, 120, 100, 40, 50, 90, 100],
        itemStyle: {
          color: '#e5e7eb',
          borderRadius: [4, 4, 0, 0]
        }
      }
    ]
  }
  cashFlowChart.setOption(option)
}

const initInventoryPieChart = () => {
  if (!inventoryPieRef.value) return
  inventoryPieChart = echarts.init(inventoryPieRef.value)
  const option = {
    tooltip: {
      trigger: 'item'
    },
    series: [
      {
        name: '库存结构',
        type: 'pie',
        radius: ['50%', '80%'],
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
            fontSize: 16,
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: categoryData.map(item => ({
          value: item.value,
          name: item.name,
          itemStyle: { color: item.color }
        }))
      }
    ]
  }
  inventoryPieChart.setOption(option)
}

const handleResize = () => {
  cashFlowChart?.resize()
  inventoryPieChart?.resize()
}

onMounted(() => {
  initCashFlowChart()
  initInventoryPieChart()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  cashFlowChart?.dispose()
  inventoryPieChart?.dispose()
})

function getStatusType(status: string) {
  const map: Record<string, string> = {
    '已完成': 'success',
    '待审核': 'warning',
    '进行中': 'warning',
    '部分入库': 'info'
  }
  return map[status] || 'info'
}
</script>

<style lang="scss" scoped>
@use '@/assets/styles/variables' as *;

.dashboard {
  max-width: 1600px;
  margin: 0 auto;
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 32px;

  .page-title {
    font-size: 28px;
    font-weight: 800;
    color: $text-primary;
    letter-spacing: -0.02em;
  }

  .page-subtitle {
    color: $text-muted;
    font-size: 14px;
    margin-top: 4px;
    display: flex;
    align-items: center;
    gap: 8px;

    .status-dot {
      width: 8px;
      height: 8px;
      background: $success-color;
      border-radius: 50%;
      animation: pulse 2s infinite;
    }
  }
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
  margin-bottom: 24px;

  @media (max-width: 1200px) {
    grid-template-columns: repeat(2, 1fr);
  }

  @media (max-width: 640px) {
    grid-template-columns: 1fr;
  }
}

.middle-section {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 24px;
  margin-bottom: 24px;

  @media (max-width: 1024px) {
    grid-template-columns: 1fr;
  }
}

.chart-card {
  background: $bg-white;
  border-radius: $radius-xl;
  padding: 32px;
  border: 1px solid #f3f4f6;
  box-shadow: $shadow-sm;

  .chart-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 24px;
  }

  .chart-legend {
    display: flex;
    gap: 16px;
    font-size: 12px;
    font-weight: 700;

    .legend-item {
      display: flex;
      align-items: center;
      gap: 8px;

      &::before {
        content: '';
        width: 12px;
        height: 4px;
        border-radius: 2px;
      }

      &.blue::before { background: $primary-color; }
      &.gray::before { background: $text-muted; }
    }
  }

  .chart-container {
    height: 300px;
  }
}

.card-title {
  font-size: 18px;
  font-weight: 800;
  color: $text-primary;
  display: flex;
  align-items: center;
  gap: 12px;
}

.card-subtitle {
  font-size: 10px;
  color: $text-muted;
  text-transform: uppercase;
  font-weight: 700;
  letter-spacing: 0.1em;
  margin-top: 4px;
}

.quick-section {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.quick-card {
  background: $bg-white;
  border-radius: $radius-xl;
  padding: 32px;
  border: 1px solid #f3f4f6;
  box-shadow: $shadow-sm;

  .card-title {
    margin-bottom: 24px;
  }
}

.shortcut-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.todo-card {
  background: linear-gradient(to bottom right, #1f2937, #111827);
  border-radius: $radius-xl;
  padding: 32px;
  color: white;

  .card-title {
    color: white;
    margin-bottom: 24px;

    .todo-dot {
      width: 8px;
      height: 8px;
      background: $danger-color;
      border-radius: 50%;
    }
  }

  .todo-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }

  .todo-btn {
    width: 100%;
    margin-top: 24px;
    background: rgba(255, 255, 255, 0.1);
    border: 1px solid rgba(255, 255, 255, 0.1);
    color: white;
    font-weight: 700;
    text-transform: uppercase;
    letter-spacing: 0.1em;
    font-size: 12px;

    &:hover {
      background: rgba(255, 255, 255, 0.2);
    }
  }
}

.bottom-section {
  display: grid;
  grid-template-columns: 1fr 2fr;
  gap: 24px;

  @media (max-width: 1024px) {
    grid-template-columns: 1fr;
  }
}

.pie-card {
  background: $bg-white;
  border-radius: $radius-xl;
  padding: 32px;
  border: 1px solid #f3f4f6;
  box-shadow: $shadow-sm;

  .chart-container {
    height: 200px;
    margin: 20px 0;
  }

  .category-list {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
    margin-top: 24px;
  }

  .category-item {
    display: flex;
    align-items: center;
    padding: 8px 12px;
    background: rgba(249, 250, 251, 0.5);
    border-radius: $radius-md;

    .category-dot {
      width: 8px;
      height: 8px;
      border-radius: 50%;
      margin-right: 8px;
    }

    .category-name {
      font-size: 11px;
      font-weight: 700;
      color: $text-secondary;
      flex: 1;
    }

    .category-value {
      font-size: 11px;
      font-weight: 800;
      color: $text-muted;
    }
  }
}

.table-card {
  background: $bg-white;
  border-radius: $radius-xl;
  border: 1px solid #f3f4f6;
  box-shadow: $shadow-sm;
  overflow: hidden;

  .table-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    padding: 32px;
    border-bottom: 1px solid #f3f4f6;
  }

  .mono-text {
    font-family: 'Monaco', 'Consolas', monospace;
    font-weight: 800;
    letter-spacing: -0.05em;
  }

  .type-icon {
    margin-right: 8px;
    color: $text-muted;
  }

  .text-green { color: $success-color; font-weight: 800; }
  .text-red { color: $danger-color; font-weight: 800; }
}
</style>

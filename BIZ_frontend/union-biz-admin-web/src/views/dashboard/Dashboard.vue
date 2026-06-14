<template>
  <div class="dashboard">
    <!-- 核心数据概览卡片 -->
    <el-row :gutter="20" v-loading="loading" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <p class="stat-title">今日销售额</p>
              <h2 class="stat-value">¥ {{ overview.todaySales || '0.00' }}</h2>
              <p class="stat-compare">
                昨日：¥ {{ overview.yesterdaySales || '0.00' }}
                <span :class="salesGrowthClass">{{ salesGrowthText }}</span>
              </p>
            </div>
            <el-icon class="stat-icon" color="#409EFF"><Money /></el-icon>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <p class="stat-title">今日订单数</p>
              <h2 class="stat-value">{{ overview.todayOrders || 0 }}</h2>
              <p class="stat-compare">
                昨日：{{ overview.yesterdayOrders || 0 }}
                <span :class="ordersGrowthClass">{{ ordersGrowthText }}</span>
              </p>
            </div>
            <el-icon class="stat-icon" color="#67C23A"><ShoppingCart /></el-icon>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <p class="stat-title">今日新增用户</p>
              <h2 class="stat-value">{{ overview.todayUsers || 0 }}</h2>
              <p class="stat-compare">
                昨日：{{ overview.yesterdayUsers || 0 }}
                <span :class="usersGrowthClass">{{ usersGrowthText }}</span>
              </p>
            </div>
            <el-icon class="stat-icon" color="#E6A23C"><UserFilled /></el-icon>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <p class="stat-title">商品总数</p>
              <h2 class="stat-value">{{ (overview.onlineProducts || 0) + (overview.offlineProducts || 0) }}</h2>
              <p class="stat-compare">
                上架：{{ overview.onlineProducts || 0 }} / 下架：{{ overview.offlineProducts || 0 }}
              </p>
            </div>
            <el-icon class="stat-icon" color="#F56C6C"><Goods /></el-icon>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 经营数据 + 快捷入口 -->
    <el-row :gutter="20" class="data-row">
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>经营数据</span>
              <el-tag type="info" size="small">实时</el-tag>
            </div>
          </template>
          <el-table :data="businessData" stripe style="width: 100%">
            <el-table-column prop="label" label="指标" width="120" />
            <el-table-column prop="today" label="今日" />
            <el-table-column prop="yesterday" label="昨日" />
            <el-table-column prop="growth" label="环比" width="100">
              <template #default="{ row }">
                <span :style="{ color: row.growth >= 0 ? '#67C23A' : '#F56C6C' }">
                  {{ row.growth >= 0 ? '+' : '' }}{{ row.growth }}%
                </span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>快捷入口</span>
          </template>
          <div class="quick-links">
            <el-button type="primary" plain @click="$router.push('/product/list')">
              <el-icon><Goods /></el-icon>商品管理
            </el-button>
            <el-button type="success" plain @click="$router.push('/order/list')">
              <el-icon><List /></el-icon>订单管理
            </el-button>
            <el-button type="warning" plain @click="$router.push('/user/list')">
              <el-icon><User /></el-icon>用户管理
            </el-button>
            <el-button type="danger" plain @click="$router.push('/marketing/coupon')">
              <el-icon><Ticket /></el-icon>优惠券
            </el-button>
            <el-button type="info" plain @click="$router.push('/content/article')">
              <el-icon><Document /></el-icon>文章管理
            </el-button>
            <el-button plain @click="$router.push('/system/config')">
              <el-icon><Setting /></el-icon>系统设置
            </el-button>
          </div>
        </el-card>

        <!-- 待处理事项 -->
        <el-card style="margin-top: 20px;">
          <template #header>
            <span>待处理事项</span>
          </template>
          <div class="pending-list">
            <div class="pending-item" @click="$router.push('/order/list?status=2')">
              <span>待发货订单</span>
              <el-badge :value="overview.pendingShipOrders || 0" :max="99" />
            </div>
            <div class="pending-item" @click="$router.push('/order/list?status=7')">
              <span>退款中订单</span>
              <el-badge :value="overview.refundingOrders || 0" :max="99" type="danger" />
            </div>
            <div class="pending-item" @click="$router.push('/finance/withdraw')">
              <span>待审核提现</span>
              <el-badge :value="overview.pendingWithdraw || 0" :max="99" type="warning" />
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 订单趋势图表 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>订单趋势</span>
              <el-radio-group v-model="orderDays" size="small" @change="fetchOrderTrend">
                <el-radio-button value="7">近7天</el-radio-button>
                <el-radio-button value="30">近30天</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="orderChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>用户增长趋势</span>
              <el-radio-group v-model="userDays" size="small" @change="fetchUserTrend">
                <el-radio-button value="7">近7天</el-radio-button>
                <el-radio-button value="30">近30天</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="userChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, onActivated, computed, nextTick } from 'vue'
import { Money, ShoppingCart, UserFilled, Goods, List, User, Ticket, Document, Setting } from '@element-plus/icons-vue'
import echarts from '@/utils/echarts'
import { getOverview, getOrderTrend, getUserTrend } from '@/api/statistics'

// 概览数据
const overview = ref({})
const loading = ref(false)

// 经营数据表格
const businessData = computed(() => [
  {
    label: '销售额',
    today: `¥ ${overview.value.todaySales || '0.00'}`,
    yesterday: `¥ ${overview.value.yesterdaySales || '0.00'}`,
    growth: calcGrowth(overview.value.todaySales, overview.value.yesterdaySales)
  },
  {
    label: '订单数',
    today: overview.value.todayOrders || 0,
    yesterday: overview.value.yesterdayOrders || 0,
    growth: calcGrowth(overview.value.todayOrders, overview.value.yesterdayOrders)
  },
  {
    label: '新增用户',
    today: overview.value.todayUsers || 0,
    yesterday: overview.value.yesterdayUsers || 0,
    growth: calcGrowth(overview.value.todayUsers, overview.value.yesterdayUsers)
  },
  {
    label: '访问量',
    today: overview.value.todayVisits || 0,
    yesterday: overview.value.yesterdayVisits || 0,
    growth: calcGrowth(overview.value.todayVisits, overview.value.yesterdayVisits)
  }
])

// 增长率计算
const calcGrowth = (today, yesterday) => {
  if (!yesterday || yesterday === 0) return 0
  return (((today || 0) - yesterday) / yesterday * 100).toFixed(1)
}

const salesGrowthText = computed(() => {
  const g = calcGrowth(overview.value.todaySales, overview.value.yesterdaySales)
  return g >= 0 ? `+${g}%` : `${g}%`
})
const salesGrowthClass = computed(() => calcGrowth(overview.value.todaySales, overview.value.yesterdaySales) >= 0 ? 'growth-up' : 'growth-down')

const ordersGrowthText = computed(() => {
  const g = calcGrowth(overview.value.todayOrders, overview.value.yesterdayOrders)
  return g >= 0 ? `+${g}%` : `${g}%`
})
const ordersGrowthClass = computed(() => calcGrowth(overview.value.todayOrders, overview.value.yesterdayOrders) >= 0 ? 'growth-up' : 'growth-down')

const usersGrowthText = computed(() => {
  const g = calcGrowth(overview.value.todayUsers, overview.value.yesterdayUsers)
  return g >= 0 ? `+${g}%` : `${g}%`
})
const usersGrowthClass = computed(() => calcGrowth(overview.value.todayUsers, overview.value.yesterdayUsers) >= 0 ? 'growth-up' : 'growth-down')

// 图表相关
const orderDays = ref('7')
const userDays = ref('7')
const orderChartRef = ref(null)
const userChartRef = ref(null)
let orderChart = null
let userChart = null

// 初始化订单趋势图表
const initOrderChart = (data) => {
  if (!orderChartRef.value) return
  orderChart = echarts.init(orderChartRef.value)
  orderChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: data.dates || [] },
    yAxis: { type: 'value' },
    series: [{
      name: '订单数',
      type: 'line',
      smooth: true,
      data: data.values || [],
      areaStyle: { opacity: 0.3 },
      itemStyle: { color: '#409EFF' }
    }]
  })
}

// 初始化用户趋势图表
const initUserChart = (data) => {
  if (!userChartRef.value) return
  userChart = echarts.init(userChartRef.value)
  userChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: data.dates || [] },
    yAxis: { type: 'value' },
    series: [{
      name: '新增用户',
      type: 'bar',
      data: data.values || [],
      itemStyle: { color: '#67C23A' }
    }]
  })
}

// 获取概览数据
const fetchOverview = async () => {
  try {
    loading.value = true
    const res = await getOverview()
    if (res.code === 200) {
      overview.value = res.data
    }
  } catch (e) {
    console.error('获取概览数据失败', e)
  } finally {
    loading.value = false
  }
}

// 获取订单趋势
const fetchOrderTrend = async () => {
  try {
    const res = await getOrderTrend(orderDays.value)
    if (res.code === 200) {
      initOrderChart(res.data)
    }
  } catch (e) {
    console.error('获取订单趋势失败', e)
  }
}

// 获取用户趋势
const fetchUserTrend = async () => {
  try {
    const res = await getUserTrend(userDays.value)
    if (res.code === 200) {
      initUserChart(res.data)
    }
  } catch (e) {
    console.error('获取用户趋势失败', e)
  }
}

// ResizeObserver 重绘图表
let resizeObserver = null

const handleResize = () => {
  orderChart?.resize()
  userChart?.resize()
}

onMounted(() => {
  fetchOverview()
  fetchOrderTrend()
  fetchUserTrend()
  resizeObserver = new ResizeObserver(handleResize)
  if (orderChartRef.value) resizeObserver.observe(orderChartRef.value)
  if (userChartRef.value) resizeObserver.observe(userChartRef.value)
})

onActivated(() => {
  fetchOverview()
})

onUnmounted(() => {
  resizeObserver?.disconnect()
  orderChart?.dispose()
  userChart?.dispose()
})
</script>

<style scoped>
.dashboard {
  padding: 0;
}
.stats-row {
  margin-bottom: 20px;
}
.stat-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.stat-title {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}
.stat-value {
  font-size: 24px;
  color: #303133;
  margin: 0;
}
.stat-compare {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}
.growth-up {
  color: #67C23A;
  margin-left: 4px;
}
.growth-down {
  color: #F56C6C;
  margin-left: 4px;
}
.stat-icon {
  font-size: 48px;
  opacity: 0.8;
}
.data-row {
  margin-bottom: 20px;
}
.chart-row {
  margin-bottom: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.chart-container {
  height: 300px;
  width: 100%;
}
.quick-links {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}
.quick-links .el-button {
  width: calc(50% - 6px);
  margin-left: 0;
}
.pending-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.pending-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  cursor: pointer;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
}
.pending-item:last-child {
  border-bottom: none;
}
.pending-item:hover {
  color: #409EFF;
}
</style>

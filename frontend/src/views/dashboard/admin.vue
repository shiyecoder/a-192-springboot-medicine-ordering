<!-- 管理员首页仪表盘 - 全局数据概览 -->
<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-cards">
      <el-col :span="6" v-for="(card, index) in statCards" :key="index">
        <div class="stat-card" :style="{ borderTop: `3px solid ${card.color}` }">
          <div class="stat-info">
            <div class="stat-value">{{ card.value }}</div>
            <div class="stat-label">{{ card.label }}</div>
          </div>
          <el-icon class="stat-icon" :style="{ color: card.color }"><component :is="card.icon" /></el-icon>
        </div>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">月度销售趋势</div>
          <div ref="salesTrendRef" class="chart-box"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">用户角色分布</div>
          <div ref="userRoleRef" class="chart-box"></div>
        </div>
      </el-col>
    </el-row>
    <el-row :gutter="16" class="chart-row">
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">药品分类统计</div>
          <div ref="categoryRef" class="chart-box"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">订单状态分布</div>
          <div ref="orderStatusRef" class="chart-box"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">销量TOP10药品</div>
          <div ref="topSalesRef" class="chart-box"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { orderApi, userApi, medicineApi, categoryApi } from '../../api'

const statCards = reactive([
  { label: '用户总数', value: 0, icon: 'User', color: '#1890ff' },
  { label: '药品总数', value: 0, icon: 'FirstAidKit', color: '#52c41a' },
  { label: '订单总数', value: 0, icon: 'Document', color: '#faad14' },
  { label: '销售总额', value: '¥0', icon: 'Money', color: '#f5222d' }
])

const salesTrendRef = ref(null)
const userRoleRef = ref(null)
const categoryRef = ref(null)
const orderStatusRef = ref(null)
const topSalesRef = ref(null)
let charts = []
const colors = ['#1890ff', '#52c41a', '#13c2c2', '#2f54eb', '#f5222d', '#faad14', '#1da57a', '#36cfc9', '#597ef7', '#ff4d4f']

async function loadStatCards() {
  try {
    const [u, m, o, s] = await Promise.all([userApi.countTotal(), medicineApi.countTotal(), orderApi.countTotal(), orderApi.sumTotal()])
    statCards[0].value = u.data || 0
    statCards[1].value = m.data || 0
    statCards[2].value = s.data?.totalOrders || 0
    statCards[3].value = `¥${(s.data?.totalAmount || 0).toLocaleString()}`
  } catch (e) { console.error(e) }
}

async function initSalesTrend() {
  try {
    const res = await orderApi.monthlySales()
    const data = (res.data || []).reverse()
    const c = echarts.init(salesTrendRef.value); charts.push(c)
    c.setOption({
      tooltip: { trigger: 'axis' },
      grid: { top: 30, right: 20, bottom: 30, left: 60 },
      xAxis: { type: 'category', data: data.map(d => d.month), axisLabel: { fontSize: 11 } },
      yAxis: { type: 'value', axisLabel: { fontSize: 11 } },
      series: [
        { name: '销售额', type: 'line', data: data.map(d => d.amount), smooth: true, areaStyle: { opacity: .15 }, itemStyle: { color: '#1890ff' } },
        { name: '订单数', type: 'bar', data: data.map(d => d.count), itemStyle: { color: '#52c41a', opacity: .6 } }
      ]
    })
  } catch (e) { console.error(e) }
}

async function initUserRole() {
  try {
    const res = await userApi.countByRole()
    const c = echarts.init(userRoleRef.value); charts.push(c)
    c.setOption({
      tooltip: { trigger: 'item' }, legend: { bottom: 0, textStyle: { fontSize: 11 } }, color: colors,
      series: [{ type: 'pie', radius: ['35%', '60%'], center: ['50%', '45%'], data: res.data || [], label: { fontSize: 11 } }]
    })
  } catch (e) { console.error(e) }
}

async function initCategory() {
  try {
    const res = await categoryApi.countMedicine()
    const c = echarts.init(categoryRef.value); charts.push(c)
    c.setOption({
      tooltip: { trigger: 'item' }, legend: { bottom: 0, textStyle: { fontSize: 10 } }, color: colors,
      series: [{ type: 'pie', radius: '55%', center: ['50%', '45%'], data: res.data || [], label: { fontSize: 10 } }]
    })
  } catch (e) { console.error(e) }
}

async function initOrderStatus() {
  try {
    const res = await orderApi.countByStatus()
    const map = { '0': '待付款', '1': '已付款', '2': '已发货', '3': '已完成', '4': '已取消', '5': '退货中', '6': '已退货' }
    const data = (res.data || []).map(d => ({ name: map[d.name] || d.name, value: d.value }))
    const c = echarts.init(orderStatusRef.value); charts.push(c)
    c.setOption({
      tooltip: { trigger: 'item' }, legend: { bottom: 0, textStyle: { fontSize: 10 } }, color: colors,
      series: [{ type: 'pie', radius: '55%', center: ['50%', '45%'], data, label: { fontSize: 10 } }]
    })
  } catch (e) { console.error(e) }
}

async function initTopSales() {
  try {
    const res = await medicineApi.getTopSales()
    const data = (res.data || []).slice(0, 10).reverse()
    const c = echarts.init(topSalesRef.value); charts.push(c)
    c.setOption({
      tooltip: { trigger: 'axis' },
      grid: { top: 10, right: 20, bottom: 30, left: 100 },
      xAxis: { type: 'value', axisLabel: { fontSize: 10 } },
      yAxis: { type: 'category', data: data.map(d => d.medicineName), axisLabel: { fontSize: 10 } },
      series: [{ type: 'bar', data: data.map(d => d.sales), itemStyle: { color: '#1890ff' } }]
    })
  } catch (e) { console.error(e) }
}

function handleResize() { charts.forEach(c => c.resize()) }

onMounted(async () => {
  await loadStatCards()
  await Promise.all([initSalesTrend(), initUserRole(), initCategory(), initOrderStatus(), initTopSales()])
  window.addEventListener('resize', handleResize)
})
onUnmounted(() => { charts.forEach(c => c.dispose()); window.removeEventListener('resize', handleResize) })
</script>

<style scoped>
.dashboard { height: calc(100vh - 120px); display: flex; flex-direction: column; }
.stat-cards { margin-bottom: 12px; flex-shrink: 0; }
.stat-card { background: #fff; border-radius: 8px; padding: 16px 20px; display: flex; align-items: center; justify-content: space-between; box-shadow: 0 1px 4px rgba(0,0,0,.06); }
.stat-value { font-size: 24px; font-weight: 700; color: #001529; }
.stat-label { font-size: 13px; color: #8c8c8c; margin-top: 4px; }
.stat-icon { font-size: 36px; opacity: .8; }
.chart-row { margin-bottom: 12px; flex: 1; min-height: 0; }
.chart-card { background: #fff; border-radius: 8px; padding: 12px 16px; box-shadow: 0 1px 4px rgba(0,0,0,.06); height: 100%; display: flex; flex-direction: column; }
.chart-title { font-size: 14px; font-weight: 600; color: #001529; margin-bottom: 8px; flex-shrink: 0; }
.chart-box { flex: 1; min-height: 200px; }
</style>

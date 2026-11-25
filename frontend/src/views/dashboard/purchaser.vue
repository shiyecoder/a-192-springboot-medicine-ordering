<!-- 采购商首页 - 采购数据概览 -->
<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-cards">
      <el-col :span="6" v-for="(card, i) in statCards" :key="i">
        <div class="stat-card" :style="{ borderTop: `3px solid ${card.color}` }">
          <div class="stat-info">
            <div class="stat-value">{{ card.value }}</div>
            <div class="stat-label">{{ card.label }}</div>
          </div>
          <el-icon class="stat-icon" :style="{ color: card.color }"><component :is="card.icon" /></el-icon>
        </div>
      </el-col>
    </el-row>

    <!-- 图表 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="12">
        <div class="chart-card"><div class="chart-title">月度采购趋势</div><div ref="trendRef" class="chart-box"></div></div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card"><div class="chart-title">订单状态分布</div><div ref="statusRef" class="chart-box"></div></div>
      </el-col>
    </el-row>
    <el-row :gutter="16" class="chart-row">
      <el-col :span="12">
        <div class="chart-card"><div class="chart-title">采购分类占比</div><div ref="catRef" class="chart-box"></div></div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">最近订单</div>
          <div class="order-list">
            <div v-if="recentOrders.length === 0" class="empty-tip">暂无订单</div>
            <div v-for="o in recentOrders" :key="o.id" class="order-item">
              <div class="o-info">
                <span class="o-no">{{ o.orderNo }}</span>
                <span class="o-time">{{ formatDate(o.createTime) }}</span>
              </div>
              <div class="o-right">
                <span class="o-amount">¥{{ o.totalAmount }}</span>
                <el-tag :type="statusTagMap[o.status]" size="small">{{ statusTextMap[o.status] }}</el-tag>
              </div>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { orderApi, categoryApi } from '../../api'
import { formatDate } from '../../utils/time'

const statusTextMap = { 0: '待付款', 1: '已付款', 2: '已发货', 3: '已完成', 4: '已取消' }
const statusTagMap = { 0: 'warning', 1: '', 2: 'success', 3: 'success', 4: 'info' }

const statCards = reactive([
  { label: '采购总额', value: '¥0', icon: 'Money', color: '#1890ff' },
  { label: '订单总数', value: 0, icon: 'Document', color: '#52c41a' },
  { label: '本月采购额', value: '¥0', icon: 'TrendCharts', color: '#13c2c2' },
  { label: '本月订单', value: 0, icon: 'DataLine', color: '#f5222d' }
])

const trendRef = ref(null)
const statusRef = ref(null)
const catRef = ref(null)
const recentOrders = ref([])
let charts = []
const colors = ['#1890ff', '#52c41a', '#13c2c2', '#2f54eb', '#f5222d', '#faad14', '#1da57a']

onMounted(async () => {
  try {
    const [salesRes, monthlyRes, statusRes, catRes, orderRes] = await Promise.all([
      orderApi.sumTotal(),
      orderApi.monthlySales(),
      orderApi.countByStatus(),
      categoryApi.countMedicine(),
      orderApi.getList({ pageNum: 1, pageSize: 5 })
    ])

    statCards[0].value = `¥${(salesRes.data?.totalAmount || 0).toLocaleString()}`
    statCards[1].value = salesRes.data?.totalOrders || 0

    const monthly = (monthlyRes.data || []).reverse()
    if (monthly.length > 0) {
      statCards[2].value = `¥${(monthly[monthly.length - 1]?.amount || 0).toLocaleString()}`
      statCards[3].value = monthly[monthly.length - 1]?.count || 0
    }

    recentOrders.value = (orderRes.data?.list || []).slice(0, 5)

    const c1 = echarts.init(trendRef.value); charts.push(c1)
    c1.setOption({
      tooltip: { trigger: 'axis' }, grid: { top: 30, right: 20, bottom: 30, left: 60 },
      xAxis: { type: 'category', data: monthly.map(d => d.month) }, yAxis: { type: 'value' },
      series: [
        { name: '采购额', type: 'line', data: monthly.map(d => d.amount), smooth: true, areaStyle: { opacity: .15 }, itemStyle: { color: '#1890ff' } },
        { name: '订单数', type: 'bar', data: monthly.map(d => d.count), itemStyle: { color: '#13c2c2', opacity: .6 } }
      ]
    })

    const sMap = { '0': '待付款', '1': '已付款', '2': '已发货', '3': '已完成', '4': '已取消' }
    const c2 = echarts.init(statusRef.value); charts.push(c2)
    c2.setOption({
      tooltip: { trigger: 'item' }, legend: { bottom: 0 }, color: colors,
      series: [{ type: 'pie', radius: ['35%', '60%'], data: (statusRes.data || []).map(d => ({ name: sMap[d.name] || d.name, value: d.value })) }]
    })

    const c3 = echarts.init(catRef.value); charts.push(c3)
    c3.setOption({
      tooltip: { trigger: 'item' }, legend: { bottom: 0, textStyle: { fontSize: 10 } }, color: colors,
      series: [{ type: 'pie', radius: '55%', center: ['50%', '45%'], data: catRes.data || [], label: { fontSize: 10 } }]
    })
  } catch (e) { console.error(e) }
  window.addEventListener('resize', () => charts.forEach(c => c.resize()))
})
onUnmounted(() => { charts.forEach(c => c.dispose()) })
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
.order-list { flex: 1; overflow-y: auto; }
.order-item { display: flex; align-items: center; justify-content: space-between; padding: 10px 0; border-bottom: 1px solid #f0f0f0; }
.o-info { display: flex; flex-direction: column; gap: 2px; }
.o-no { font-size: 13px; color: #333; }
.o-time { font-size: 11px; color: #aaa; }
.o-right { display: flex; align-items: center; gap: 8px; }
.o-amount { font-size: 14px; font-weight: 600; color: #f5222d; }
.empty-tip { text-align: center; color: #c0c4cc; padding: 40px 0; font-size: 13px; }
</style>

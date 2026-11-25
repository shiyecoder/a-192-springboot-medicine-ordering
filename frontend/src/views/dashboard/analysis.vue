<!-- 商家经营数据分析页面 -->
<template>
  <div class="analysis">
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
    <el-row :gutter="16">
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">月度销售趋势</div>
          <div ref="salesRef" style="height: 300px"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">订单状态分布</div>
          <div ref="statusRef" style="height: 300px"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { orderApi } from '../../api'

const statCards = reactive([
  { label: '总销售额', value: '¥0', icon: 'Money', color: '#1890ff' },
  { label: '总订单数', value: 0, icon: 'Document', color: '#52c41a' },
  { label: '本月销售额', value: '¥0', icon: 'TrendCharts', color: '#13c2c2' },
  { label: '本月订单数', value: 0, icon: 'DataLine', color: '#f5222d' }
])

const salesRef = ref(null)
const statusRef = ref(null)
let charts = []

onMounted(async () => {
  try {
    const [salesRes, monthlyRes, statusRes] = await Promise.all([
      orderApi.merchantSumTotal(),
      orderApi.merchantMonthlySales(),
      orderApi.countByStatus()
    ])
    statCards[0].value = `¥${(salesRes.data?.totalAmount || 0).toLocaleString()}`
    statCards[1].value = salesRes.data?.totalOrders || 0

    const monthlyData = (monthlyRes.data || []).reverse()
    if (monthlyData.length > 0) {
      statCards[2].value = `¥${(monthlyData[monthlyData.length - 1]?.amount || 0).toLocaleString()}`
      statCards[3].value = monthlyData[monthlyData.length - 1]?.count || 0
    }

    const chart1 = echarts.init(salesRef.value)
    charts.push(chart1)
    chart1.setOption({
      tooltip: { trigger: 'axis' },
      grid: { top: 30, right: 20, bottom: 30, left: 60 },
      xAxis: { type: 'category', data: monthlyData.map(d => d.month) },
      yAxis: { type: 'value' },
      series: [{ name: '销售额', type: 'line', data: monthlyData.map(d => d.amount), smooth: true, areaStyle: { opacity: 0.15 }, itemStyle: { color: '#1890ff' } }]
    })

    const statusMap = { '0': '待付款', '1': '已付款', '2': '已发货', '3': '已完成', '4': '已取消' }
    const chart2 = echarts.init(statusRef.value)
    charts.push(chart2)
    chart2.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: 0 },
      color: ['#1890ff', '#52c41a', '#13c2c2', '#2f54eb', '#f5222d'],
      series: [{ type: 'pie', radius: ['35%', '60%'], data: (statusRes.data || []).map(d => ({ name: statusMap[d.name] || d.name, value: d.value })) }]
    })
  } catch (e) { console.error(e) }
  window.addEventListener('resize', () => charts.forEach(c => c.resize()))
})

onUnmounted(() => {
  charts.forEach(c => c.dispose())
})
</script>

<style scoped>
.stat-cards { margin-bottom: 16px; }
.stat-card {
  background: #fff; border-radius: 8px; padding: 16px 20px;
  display: flex; align-items: center; justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
}
.stat-value { font-size: 24px; font-weight: 700; color: #001529; }
.stat-label { font-size: 13px; color: #8c8c8c; margin-top: 4px; }
.stat-icon { font-size: 36px; opacity: 0.8; }
.chart-card {
  background: #fff; border-radius: 8px; padding: 16px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06); margin-bottom: 16px;
}
.chart-title { font-size: 14px; font-weight: 600; color: #001529; margin-bottom: 12px; }
</style>

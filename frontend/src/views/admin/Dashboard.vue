<template>
  <!-- 管理后台仪表盘 - 包含7个ECharts图表 -->
  <div class="dashboard-page">
    <!-- 数据统计卡片 -->
    <div class="stat-cards">
      <div class="stat-card" v-for="s in statCards" :key="s.label">
        <div class="stat-icon" :style="{ background: s.bg }">
          <el-icon :size="24"><component :is="s.icon" /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ s.value }}</span>
          <span class="stat-label">{{ s.label }}</span>
        </div>
      </div>
    </div>

    <!-- 第一行图表 -->
    <div class="chart-row">
      <div class="chart-card wide">
        <h3>销售趋势（近30天）</h3>
        <div ref="salesTrendRef" class="chart-box"></div>
      </div>
      <div class="chart-card">
        <h3>订单状态分布</h3>
        <div ref="orderStatusRef" class="chart-box"></div>
      </div>
    </div>

    <!-- 第二行图表 -->
    <div class="chart-row">
      <div class="chart-card">
        <h3>分类销售占比</h3>
        <div ref="categorySalesRef" class="chart-box"></div>
      </div>
      <div class="chart-card wide">
        <h3>销量TOP10商品（按已售件数）</h3>
        <div ref="topSalesRef" class="chart-box"></div>
      </div>
    </div>

    <!-- 第三行图表 -->
    <div class="chart-row three">
      <div class="chart-card">
        <h3>产地销售分布</h3>
        <div ref="originSalesRef" class="chart-box"></div>
      </div>
      <div class="chart-card">
        <h3>商家平均评分</h3>
        <div ref="ratingRef" class="chart-box"></div>
      </div>
      <div class="chart-card">
        <h3>用户增长趋势</h3>
        <div ref="userTrendRef" class="chart-box"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import request from '../../utils/request'

// 图表DOM引用
const salesTrendRef = ref(null)
const orderStatusRef = ref(null)
const categorySalesRef = ref(null)
const topSalesRef = ref(null)
const originSalesRef = ref(null)
const ratingRef = ref(null)
const userTrendRef = ref(null)

// 图表实例
let charts = []
const statCards = ref([])

// 统一颜色方案 - 深蓝系列
const colors = ['#1a56db', '#2563eb', '#3b82f6', '#60a5fa', '#93c5fd', '#0d9488', '#d4a853', '#1e40af', '#6366f1', '#14b8a6']

// 加载统计卡片数据
async function loadStats() {
  try {
    const res = await request.get('/dashboard/stats')
    const d = res.data || {}
    statCards.value = [
      { label: '商品总数', value: d.productCount || 0, icon: 'Goods', bg: 'linear-gradient(135deg, #1a56db, #3b82f6)' },
      { label: '订单总数', value: d.orderCount || 0, icon: 'List', bg: 'linear-gradient(135deg, #0d9488, #14b8a6)' },
      { label: '用户总数', value: d.userCount || 0, icon: 'User', bg: 'linear-gradient(135deg, #d4a853, #f59e0b)' },
      { label: '销售总额', value: '¥' + (d.totalSales || 0).toFixed(2), icon: 'Money', bg: 'linear-gradient(135deg, #dc2626, #ef4444)' }
    ]
  } catch (e) {
    statCards.value = [
      { label: '商品总数', value: 0, icon: 'Goods', bg: 'linear-gradient(135deg, #1a56db, #3b82f6)' },
      { label: '订单总数', value: 0, icon: 'List', bg: 'linear-gradient(135deg, #0d9488, #14b8a6)' },
      { label: '用户总数', value: 0, icon: 'User', bg: 'linear-gradient(135deg, #d4a853, #f59e0b)' },
      { label: '销售总额', value: '¥0', icon: 'Money', bg: 'linear-gradient(135deg, #dc2626, #ef4444)' }
    ]
  }
}

// 初始化各图表
async function initCharts() {
  await nextTick()

  // 1. 销售趋势折线图
  try {
    const res = await request.get('/dashboard/salesTrend')
    const data = res.data || []
    const chart = echarts.init(salesTrendRef.value)
    charts.push(chart)
    chart.setOption({
      color: colors,
      tooltip: {
        trigger: 'axis',
        formatter: params => {
          const p = params[0]
          const item = data[p.dataIndex] || {}
          const yuan = Number(item.amount || 0)
          return `${p.name}<br/>销售额：¥${yuan.toFixed(2)}<br/>(约 ${(yuan / 1000).toFixed(2)} 千元)`
        }
      },
      grid: { left: 70, right: 30, top: 50, bottom: 30 },
      xAxis: { type: 'category', data: data.map(i => i.date), axisLabel: { fontSize: 11 } },
      yAxis: {
        type: 'value',
        name: '销售额 (千元)',
        nameLocation: 'end',
        nameGap: 18,
        nameTextStyle: { fontSize: 12, color: '#64748b', padding: [0, 0, 0, 4] }
      },
      series: [{ type: 'line', data: data.map(i => Number(((i.amount || 0) / 1000).toFixed(2))), smooth: true, areaStyle: { opacity: 0.15 }, lineStyle: { width: 3 } }]
    })
  } catch (e) { console.warn('salesTrend error', e) }

  // 2. 订单状态饼图
  try {
    const res = await request.get('/dashboard/orderStatus')
    const data = res.data || []
    const chart = echarts.init(orderStatusRef.value)
    charts.push(chart)
    const statusNames = { 0: '待付款', 1: '待发货', 2: '待收货', 3: '已完成', 4: '已取消' }
    chart.setOption({
      color: colors,
      tooltip: { trigger: 'item' },
      legend: { bottom: 0 },
      series: [{
        type: 'pie', radius: ['40%', '70%'],
        label: { formatter: '{b}: {c}' },
        data: data.map(i => ({ name: statusNames[i.status] || ('状态' + i.status), value: i.count }))
      }]
    })
  } catch (e) { console.warn('orderStatus error', e) }

  // 3. 分类销售饼图
  try {
    const res = await request.get('/dashboard/categorySales')
    const data = res.data || []
    const chart = echarts.init(categorySalesRef.value)
    charts.push(chart)
    chart.setOption({
      color: colors,
      tooltip: { trigger: 'item' },
      legend: { bottom: 0 },
      series: [{
        type: 'pie', radius: '65%',
        label: { formatter: '{b}\n{d}%' },
        data: data.map(i => ({ name: i.name || i.categoryName, value: i.value || i.amount || i.count }))
      }]
    })
  } catch (e) { console.warn('categorySales error', e) }

  // 4. 销量TOP10横向柱状图（已售件数 + 订单数）
  try {
    const res = await request.get('/dashboard/topSales')
    const data = (res.data || []).slice(0, 10).reverse()
    const chart = echarts.init(topSalesRef.value)
    charts.push(chart)
    chart.setOption({
      color: ['#1a56db'],
      tooltip: {
        trigger: 'axis',
        formatter: params => {
          const p = params[0]
          const item = data[p.dataIndex] || {}
          return `${item.name || p.name}<br/>已售件数：${item.value || 0}<br/>订单数：${item.orderCount || 0}`
        }
      },
      grid: { left: 140, right: 30, top: 10, bottom: 40 },
      xAxis: { type: 'value', name: '已售件数', minInterval: 1 },
      yAxis: { type: 'category', data: data.map(i => i.name?.length > 10 ? i.name.slice(0, 10) + '...' : i.name), axisLabel: { fontSize: 11 } },
      series: [{
        type: 'bar',
        data: data.map(i => i.value || 0),
        barWidth: 16,
        itemStyle: { borderRadius: [0, 4, 4, 0] },
        label: { show: true, position: 'right', formatter: '{c} 件' }
      }]
    })
  } catch (e) { console.warn('topSales error', e) }

  // 5. 产地销售分布
  try {
    const res = await request.get('/dashboard/originSales')
    const data = res.data || []
    const chart = echarts.init(originSalesRef.value)
    charts.push(chart)
    chart.setOption({
      color: colors,
      tooltip: { trigger: 'item' },
      legend: { bottom: 0 },
      series: [{
        type: 'pie', radius: ['35%', '65%'], roseType: 'area',
        data: data.map(i => ({ name: i.origin || i.name, value: i.value || i.amount || i.count }))
      }]
    })
  } catch (e) { console.warn('originSales error', e) }

  // 6. 商家平均评分（横向柱状图）
  try {
    const res = await request.get('/dashboard/merchantRating')
    const data = (res.data || []).slice().sort((a, b) => (a.avgRating || 0) - (b.avgRating || 0))
    const chart = echarts.init(ratingRef.value)
    charts.push(chart)
    chart.setOption({
      color: ['#d4a853'],
      tooltip: {
        trigger: 'axis',
        formatter: params => {
          const p = params[0]
          const item = data[p.dataIndex] || {}
          return `${p.name}<br/>平均评分：${(item.avgRating || 0).toFixed(2)}<br/>评价数：${item.reviewCount || 0}`
        }
      },
      grid: { left: 90, right: 30, top: 10, bottom: 30 },
      xAxis: { type: 'value', max: 5, min: 0, splitNumber: 5 },
      yAxis: { type: 'category', data: data.map(i => i.merchantName || '未知商家'), axisLabel: { fontSize: 12 } },
      series: [{
        type: 'bar',
        data: data.map(i => Number((i.avgRating || 0).toFixed(2))),
        barWidth: 18,
        itemStyle: { borderRadius: [0, 4, 4, 0] },
        label: { show: true, position: 'right', formatter: '{c} 分' }
      }]
    })
  } catch (e) { console.warn('merchantRating error', e) }

  // 7. 用户增长趋势
  try {
    const res = await request.get('/dashboard/userTrend')
    const data = res.data || []
    const chart = echarts.init(userTrendRef.value)
    charts.push(chart)
    chart.setOption({
      color: ['#0d9488'],
      tooltip: { trigger: 'axis' },
      grid: { left: 40, right: 20, top: 10, bottom: 30 },
      xAxis: { type: 'category', data: data.map(i => i.date), axisLabel: { fontSize: 10 } },
      yAxis: { type: 'value', minInterval: 1 },
      series: [{
        type: 'bar', data: data.map(i => i.count), barWidth: 18,
        itemStyle: { borderRadius: [4, 4, 0, 0] }
      }]
    })
  } catch (e) { console.warn('userTrend error', e) }
}

// 窗口resize时自适应
function handleResize() { charts.forEach(c => c?.resize()) }

onMounted(async () => {
  await loadStats()
  await initCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  charts.forEach(c => c?.dispose())
})
</script>

<style scoped>
.dashboard-page { padding: 0; }
.stat-cards { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-bottom: 20px; }
.stat-card {
  background: #fff; border-radius: 12px; padding: 20px; display: flex; align-items: center; gap: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}
.stat-icon {
  width: 52px; height: 52px; border-radius: 12px; display: flex; align-items: center; justify-content: center; color: #fff;
}
.stat-value { font-size: 24px; font-weight: 700; color: #1e293b; display: block; }
.stat-label { font-size: 13px; color: #94a3b8; }

.chart-row { display: flex; gap: 16px; margin-bottom: 16px; }
.chart-row.three { display: grid; grid-template-columns: repeat(3, 1fr); }
.chart-card {
  flex: 1; background: #fff; border-radius: 12px; padding: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}
.chart-card.wide { flex: 2; }
.chart-card h3 { font-size: 15px; color: #1a365d; margin-bottom: 12px; }
.chart-box { width: 100%; height: 300px; }
</style>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import axios from 'axios'

const loading = ref(false)
const exportLoading = ref(false)
const todayCount = ref(0)
const totalExpense = ref(0)
const totalIncome = ref(0)
const userCount = ref(0)
const chartRef = ref(null)
const barChartRef = ref(null)
let chartInstance = null
let barChartInstance = null
const latestRecords = ref([])
const dailyExpenseData = ref([])

async function fetchStats() {
  try {
    const res = await axios.get('/admin/records/stats')
    if (res.data?.code === 0 && res.data?.data) {
      const d = res.data.data
      todayCount.value = d.todayCount ?? 0
      totalExpense.value = d.totalExpense ?? 0
      totalIncome.value = d.totalIncome ?? 0
    }
  } catch (e) {
    console.error('fetchStats', e)
  }
}

async function fetchUserCount() {
  try {
    const res = await axios.get('/api/users')
    if (res.data?.code === 0 && Array.isArray(res.data.data)) {
      userCount.value = res.data.data.length
    }
  } catch (e) {
    console.error('fetchUserCount', e)
  }
}

function normalizeRecord(r) {
  if (!r || typeof r !== 'object') return null
  return {
    id: r.id ?? r.record_id ?? null,
    userId: r.userId ?? r.user_id ?? null,
    amount: r.amount != null ? Number(r.amount) : null,
    typeName: r.typeName ?? r.type_name ?? '',
    category: r.category ?? '',
    remark: r.remark ?? '',
    date: r.date ?? r.record_date ?? ''
  }
}

async function fetchLatestRecords() {
  try {
    const res = await axios.get('/api/records/latest')
    const payload = res.data?.data
    const rawList = Array.isArray(payload) ? payload : (Array.isArray(payload?.list) ? payload.list : [])
    if (import.meta.env.DEV && rawList.length === 0) {
      console.warn('[Dashboard] /api/records/latest 返回条数: 0，完整响应:', res.data)
    }
    const list = rawList.map(normalizeRecord).filter(Boolean)
    latestRecords.value = list
  } catch (e) {
    console.error('fetchLatestRecords', e)
    latestRecords.value = []
  }
}

async function fetchPieData() {
  try {
    const res = await axios.get('/admin/records/list', { params: { page: 1, size: 500 } })
    const payload = res.data?.data
    const rawList = Array.isArray(payload?.list) ? payload.list : (Array.isArray(payload) ? payload : [])
    if (import.meta.env.DEV && rawList.length === 0) {
      console.warn('[Dashboard] /admin/records/list 返回条数: 0，完整响应:', res.data)
    }
    const list = rawList.map(normalizeRecord).filter(Boolean)
    const expenseByCategory = {}
    list.forEach((r) => {
      const typeName = r.typeName ?? r.type_name ?? ''
      if (typeName === '支出' && (r.category || r.category === '')) {
        const name = (r.category || '').trim() || '未分类'
        const amt = r.amount != null ? Math.abs(Number(r.amount)) : 0
        expenseByCategory[name] = (expenseByCategory[name] || 0) + amt
      }
    })
    const pieData = Object.entries(expenseByCategory).map(([name, value]) => ({ name, value }))
    if (chartInstance && pieData.length) {
      chartInstance.setOption({
        series: [{
          type: 'pie',
          radius: ['40%', '65%'],
          center: ['45%', '50%'],
          avoidLabelOverlap: true,
          label: { position: 'outside', formatter: '{b}' },
          labelLine: { show: true },
          data: pieData
        }]
      })
    } else if (chartInstance) {
      chartInstance.setOption({
        series: [{
          type: 'pie',
          radius: ['40%', '65%'],
          center: ['45%', '50%'],
          avoidLabelOverlap: true,
          label: { position: 'outside' },
          labelLine: { show: true },
          data: [{ name: '暂无支出数据', value: 1 }]
        }]
      })
    }
  } catch (e) {
    console.error('fetchPieData', e)
  }
}

function buildEmptyDailyExpense() {
  const list = []
  for (let i = 14; i >= 0; i--) {
    const d = new Date()
    d.setDate(d.getDate() - i)
    list.push({ date: d.toISOString().slice(0, 10), total: 0 })
  }
  return list
}

async function fetchDailyExpense() {
  try {
    const res = await axios.get('/admin/records/daily-expense', { params: { days: 15 } })
    const raw = res.data?.data
    const list = Array.isArray(raw) ? raw : (raw?.list && Array.isArray(raw.list) ? raw.list : [])
    dailyExpenseData.value = list.length ? list : buildEmptyDailyExpense()
    updateBarChart()
  } catch (e) {
    console.error('fetchDailyExpense', e)
    dailyExpenseData.value = buildEmptyDailyExpense()
    updateBarChart()
  }
}

function updateBarChart() {
  if (!barChartInstance || !barChartRef.value) return
  let list = (dailyExpenseData.value || []).slice()
  list.sort((a, b) => {
    const da = (a.date || '').toString().slice(0, 10)
    const db = (b.date || '').toString().slice(0, 10)
    return da.localeCompare(db)
  })
  const dates = list.map((x) => (x.date || '').toString().slice(0, 10))
  const values = list.map((x) => Number(x.total) || 0)
  barChartInstance.setOption({
    xAxis: {
      type: 'category',
      data: dates.length ? dates : ['暂无数据'],
      axisLabel: { rotate: 30 },
      splitLine: { show: false }
    },
    yAxis: {
      type: 'value',
      name: '支出(元)',
      axisLine: { show: true },
      splitLine: { lineStyle: { type: 'dashed', color: '#e0e0e0', opacity: 0.6 } }
    },
    grid: { left: '12%', right: '10%', bottom: '22%', top: '15%', containLabel: true },
    tooltip: { trigger: 'axis', formatter: (params) => (params && params[0] ? `${params[0].name}<br/>支出: ¥${(params[0].value ?? 0).toFixed(2)}` : '') },
    dataZoom: [
      { type: 'slider', show: true, start: 0, end: 100, bottom: 8 },
      { type: 'inside', start: 0, end: 100 }
    ],
    series: [{
      type: 'line',
      smooth: true,
      symbol: 'circle',
      symbolSize: 8,
      lineStyle: { width: 3, color: '#4a90e2' },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(74, 144, 226, 0.35)' },
            { offset: 1, color: 'rgba(74, 144, 226, 0.02)' }
          ]
        }
      },
      data: values.length ? values : [0],
      emphasis: { focus: 'series' }
    }]
  }, { notMerge: false })
}

function initChart() {
  if (!chartRef.value) return
  chartInstance = echarts.init(chartRef.value)
  chartInstance.setOption({
    title: { text: '全站支出分类占比', left: 'center' },
    tooltip: { trigger: 'item' },
    legend: {
      orient: 'vertical',
      right: 16,
      top: 'middle',
      type: 'scroll',
      pageIconColor: '#409eff',
      pageTextStyle: { color: '#666' },
      pageButtonItemGap: 8
    },
    series: [{
      type: 'pie',
      radius: ['40%', '65%'],
      center: ['45%', '50%'],
      avoidLabelOverlap: true,
      label: { position: 'outside', formatter: '{b}' },
      labelLine: { show: true },
      data: []
    }]
  })
}

function initBarChart() {
  if (!barChartRef.value) return
  barChartInstance = echarts.init(barChartRef.value)
  barChartInstance.setOption({
    title: { text: '最近15天每日支出', left: 'center' },
    xAxis: { type: 'category', data: [], splitLine: { show: false } },
    yAxis: { type: 'value', splitLine: { lineStyle: { type: 'dashed', color: '#e0e0e0' } } },
    series: [{ type: 'line', smooth: true, symbol: 'circle', data: [] }]
  })
}

function onResize() {
  chartInstance?.resize()
  barChartInstance?.resize()
}

async function refreshData() {
  loading.value = true
  try {
    await Promise.all([fetchStats(), fetchUserCount(), fetchLatestRecords(), fetchDailyExpense()])
    await fetchPieData()
    ElMessage.success('已刷新')
  } finally {
    loading.value = false
  }
}

function onVisibilityChange() {
  if (document.visibilityState === 'visible') refreshData()
}

onMounted(async () => {
  initChart()
  initBarChart()
  loading.value = true
  await Promise.all([fetchStats(), fetchUserCount(), fetchLatestRecords(), fetchDailyExpense()])
  loading.value = false
  await fetchPieData()
  window.addEventListener('resize', onResize)
  document.addEventListener('visibilitychange', onVisibilityChange)
})

onUnmounted(() => {
  window.removeEventListener('resize', onResize)
  document.removeEventListener('visibilitychange', onVisibilityChange)
  chartInstance?.dispose()
  barChartInstance?.dispose()
})

function amountClass(record) {
  return record.typeName === '支出' ? 'amount-expense' : 'amount-income'
}

function escapeCsvCell(v) {
  const s = v == null ? '' : String(v)
  if (s.includes(',') || s.includes('"') || s.includes('\n')) return '"' + s.replace(/"/g, '""') + '"'
  return s
}

async function exportCsv() {
  exportLoading.value = true
  try {
    const list = []
    let page = 1
    const size = 500
    while (true) {
      const res = await axios.get('/admin/records/list', { params: { page, size, sortBy: 'date', sortOrder: 'desc' } })
      if (res.data?.code !== 0 || !res.data?.data?.list?.length) break
      list.push(...res.data.data.list)
      if (res.data.data.list.length < size) break
      page++
    }
    const headers = ['ID', '用户ID', '类型', '分类', '金额', '备注', '时间']
    const rows = list.map((r) => [
      r.id,
      r.userId,
      r.typeName,
      r.category,
      r.amount,
      r.remark,
      r.date
    ].map(escapeCsvCell).join(','))
    const csv = '\uFEFF' + headers.join(',') + '\n' + rows.join('\n')
    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8' })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `全站账单_${new Date().toISOString().slice(0, 10)}.csv`
    a.click()
    URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '导出失败')
  } finally {
    exportLoading.value = false
  }
}
</script>

<template>
  <div v-loading="loading" class="content">
    <div class="header-row">
      <h2 class="section-title">数据概览</h2>
      <div class="header-actions">
        <el-button :loading="loading" @click="refreshData">刷新</el-button>
        <el-button type="primary" :loading="exportLoading" @click="exportCsv">导出全站账单 CSV</el-button>
      </div>
    </div>
    <el-row :gutter="16" class="stat-row">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <el-statistic title="今日新增账单" :value="todayCount" />
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <el-statistic title="总支出" :value="totalExpense" :precision="2" prefix="¥" />
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <el-statistic title="总收入" :value="totalIncome" :precision="2" prefix="¥" />
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <el-statistic title="注册用户数" :value="userCount" />
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="16" class="chart-row">
      <el-col :xs="24" :lg="12">
        <el-card shadow="hover" class="chart-card">
          <div ref="chartRef" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="12">
        <el-card shadow="hover" class="chart-card">
          <div ref="barChartRef" class="chart bar-chart"></div>
        </el-card>
      </el-col>
    </el-row>
    <el-card shadow="hover" class="table-card">
      <template #header>全站最新 10 条账单</template>
      <el-table :data="latestRecords" stripe :row-key="(row, i) => row.id ?? `row-${i}`" style="width: 100%">
        <el-table-column label="ID" width="80">
          <template #default="{ row }">{{ row.id ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="用户ID" width="90">
          <template #default="{ row }">{{ row.userId ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="类型" width="80">
          <template #default="{ row }">{{ row.typeName || '-' }}</template>
        </el-table-column>
        <el-table-column label="分类" width="100">
          <template #default="{ row }">{{ row.category || '-' }}</template>
        </el-table-column>
        <el-table-column label="金额" width="120">
          <template #default="{ row }">
            <span :class="amountClass(row)">
              {{ row.typeName === '支出' ? '-' : '' }}¥{{ Math.abs(Number(row.amount != null ? row.amount : 0)).toFixed(2) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="备注" min-width="120" show-overflow-tooltip>
          <template #default="{ row }">{{ row.remark || '-' }}</template>
        </el-table-column>
        <el-table-column label="时间" width="180">
          <template #default="{ row }">{{ row.date || '-' }}</template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<style scoped>
.content { max-width: 1400px; margin: 0 auto; }
.header-row { display: flex; align-items: center; justify-content: space-between; flex-wrap: wrap; gap: 12px; margin-bottom: 20px; }
.header-actions { display: flex; align-items: center; gap: 8px; }
.section-title { margin: 0; font-size: 20px; font-weight: 600; }
.stat-row { margin-bottom: 20px; }
.stat-card { margin-bottom: 16px; }
.chart-row { margin-bottom: 20px; }
.chart-card { margin-bottom: 16px; }
.chart { width: 100%; height: 380px; }
.bar-chart { min-height: 380px; }
.table-card { margin-bottom: 20px; }
.amount-expense { color: #f56c6c; font-weight: 500; }
.amount-income { color: #67c23a; font-weight: 500; }
</style>

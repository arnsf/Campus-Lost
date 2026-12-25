<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts/core'
import { PieChart } from 'echarts/charts'
import { LegendComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { getStatsOverview } from '../api/stats'

echarts.use([PieChart, TooltipComponent, LegendComponent, CanvasRenderer])

const loading = ref(true)
const error = ref(false)
const stats = ref(null)

const typeChartRef = ref(null)
const claimChartRef = ref(null)
let typeChart = null
let claimChart = null

const ratePercent = computed(() => {
  const rate = Number(stats.value?.successRate || 0)
  return Math.min(Math.max(rate, 0), 100)
})

const returnRatePercent = computed(() => {
  const rate = Number(stats.value?.returnRate || 0)
  return Math.min(Math.max(rate, 0), 100)
})

// 待认领 = 总数 - 已认领 - 已归还 - 已关闭
const pendingCount = computed(() => {
  const s = stats.value || {}
  const total = Number(s.totalCount || 0)
  const claimed = Number(s.claimedCount || 0)
  const returned = Number(s.returnedCount || 0)
  const closed = Number(s.closedCount || 0)
  return Math.max(total - claimed - returned - closed, 0)
})

function formatRate(value) {
  const n = Number(value || 0)
  return `${Number.isInteger(n) ? n : n.toFixed(2)}%`
}

const basePieOption = {
  tooltip: {
    trigger: 'item',
    formatter: '{b}：{c} 条（{d}%）'
  },
  legend: {
    bottom: 0,
    left: 'center',
    icon: 'circle',
    itemWidth: 10,
    itemHeight: 10,
    textStyle: { color: '#6b7280', fontSize: 12 }
  }
}

function renderTypeChart(s) {
  if (!typeChartRef.value) return
  if (!typeChart) typeChart = echarts.init(typeChartRef.value)
  typeChart.setOption({
    ...basePieOption,
    series: [
      {
        name: '信息类型',
        type: 'pie',
        radius: ['46%', '66%'],
        center: ['50%', '44%'],
        avoidLabelOverlap: true,
        itemStyle: { borderRadius: 8, borderColor: '#ffffff', borderWidth: 2 },
        label: { color: '#374151', fontSize: 12, formatter: '{b}\n{c} 条' },
        labelLine: { length: 10, length2: 10, lineStyle: { color: '#cbd5e1' } },
        data: [
          { value: Number(s.lostCount || 0), name: '寻物启事', itemStyle: { color: '#2f6bff' } },
          { value: Number(s.foundCount || 0), name: '失物招领', itemStyle: { color: '#12b76a' } }
        ]
      }
    ]
  })
}

function renderClaimChart(s) {
  if (!claimChartRef.value) return
  if (!claimChart) claimChart = echarts.init(claimChartRef.value)
  claimChart.setOption({
    ...basePieOption,
    series: [
      {
        name: '处理状态',
        type: 'pie',
        radius: ['46%', '66%'],
        center: ['50%', '44%'],
        avoidLabelOverlap: true,
        itemStyle: { borderRadius: 8, borderColor: '#ffffff', borderWidth: 2 },
        label: { color: '#374151', fontSize: 12, formatter: '{b}\n{c} 条' },
        labelLine: { length: 10, length2: 10, lineStyle: { color: '#cbd5e1' } },
        data: [
          { value: pendingCount.value, name: '待认领', itemStyle: { color: '#c9d7f8' } },
          { value: Number(s.claimedCount || 0), name: '已认领', itemStyle: { color: '#f59e0b' } },
          { value: Number(s.returnedCount || 0), name: '已归还', itemStyle: { color: '#12b76a' } },
          { value: Number(s.closedCount || 0), name: '已关闭', itemStyle: { color: '#9ca3af' } }
        ]
      }
    ]
  })
}

function renderCharts(s) {
  renderTypeChart(s)
  renderClaimChart(s)
}

function handleResize() {
  typeChart?.resize()
  claimChart?.resize()
}

async function load() {
  loading.value = true
  error.value = false
  try {
    stats.value = await getStatsOverview()
    await nextTick()
    renderCharts(stats.value)
  } catch (e) {
    error.value = true
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  window.addEventListener('resize', handleResize)
  load()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  typeChart?.dispose()
  claimChart?.dispose()
  typeChart = null
  claimChart = null
})
</script>

<template>
  <div class="stats-page">
    <div class="page-head">
      <div>
        <h1>数据统计</h1>
        <p class="sub">统计口径：未删除的失物 / 招领信息</p>
      </div>
      <el-button :loading="loading" @click="load">
        <el-icon><Refresh /></el-icon>
        <span>刷新</span>
      </el-button>
    </div>

    <el-card v-if="error && !stats" shadow="never">
      <el-empty description="统计数据加载失败">
        <el-button type="primary" @click="load">重新加载</el-button>
      </el-empty>
    </el-card>

    <template v-else>
      <div v-loading="loading" class="stat-cards">
        <div class="stat-card">
          <div class="stat-icon blue"><el-icon><Files /></el-icon></div>
          <div class="stat-main">
            <span class="stat-label">总信息数</span>
            <strong class="stat-value">{{ stats?.totalCount ?? '-' }}</strong>
            <span class="stat-sub">全部失物 / 招领信息</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon indigo"><el-icon><Search /></el-icon></div>
          <div class="stat-main">
            <span class="stat-label">寻物启事（失物数）</span>
            <strong class="stat-value">{{ stats?.lostCount ?? '-' }}</strong>
            <span class="stat-sub">类型为「寻物启事」</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon green"><el-icon><Box /></el-icon></div>
          <div class="stat-main">
            <span class="stat-label">失物招领（招领数）</span>
            <strong class="stat-value">{{ stats?.foundCount ?? '-' }}</strong>
            <span class="stat-sub">类型为「失物招领」</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon amber"><el-icon><CircleCheck /></el-icon></div>
          <div class="stat-main">
            <span class="stat-label">已认领数</span>
            <strong class="stat-value">{{ stats?.claimedCount ?? '-' }}</strong>
            <span class="stat-sub">状态为「已认领」</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon teal"><el-icon><Finished /></el-icon></div>
          <div class="stat-main">
            <span class="stat-label">已归还数</span>
            <strong class="stat-value">{{ stats?.returnedCount ?? '-' }}</strong>
            <span class="stat-sub">状态为「已归还」（已结案）</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon gray"><el-icon><CircleClose /></el-icon></div>
          <div class="stat-main">
            <span class="stat-label">已关闭数</span>
            <strong class="stat-value">{{ stats?.closedCount ?? '-' }}</strong>
            <span class="stat-sub">状态为「已关闭」</span>
          </div>
        </div>
      </div>

      <div class="rate-grid">
        <el-card shadow="never" class="rate-card">
          <div class="rate-head">
            <div>
              <h2>认领成功率</h2>
              <p>已认领数 / 总信息数 × 100%，保留两位小数</p>
            </div>
            <strong class="rate-value">{{ formatRate(stats?.successRate) }}</strong>
          </div>
          <el-progress :percentage="ratePercent" :stroke-width="12" :show-text="false" color="#12b76a" />
          <div class="rate-meta">
            <span>已认领 {{ stats?.claimedCount ?? 0 }} 条</span>
            <span>已归还 {{ stats?.returnedCount ?? 0 }} 条</span>
            <span>待认领 {{ pendingCount }} 条</span>
          </div>
        </el-card>

        <el-card shadow="never" class="rate-card">
          <div class="rate-head">
            <div>
              <h2>归还率</h2>
              <p>已归还数 / 总信息数 × 100%，保留两位小数</p>
            </div>
            <strong class="rate-value return">{{ formatRate(stats?.returnRate) }}</strong>
          </div>
          <el-progress :percentage="returnRatePercent" :stroke-width="12" :show-text="false" color="#0ea5b7" />
          <div class="rate-meta">
            <span>已归还 {{ stats?.returnedCount ?? 0 }} 条</span>
            <span>已关闭 {{ stats?.closedCount ?? 0 }} 条</span>
            <span>总信息 {{ stats?.totalCount ?? 0 }} 条</span>
          </div>
        </el-card>
      </div>

      <div class="chart-grid">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="chart-head">
              <h2>信息类型分布</h2>
              <span>寻物启事 / 失物招领</span>
            </div>
          </template>
          <div ref="typeChartRef" class="chart"></div>
        </el-card>
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="chart-head">
              <h2>处理状态分布</h2>
              <span>待认领 / 已认领 / 已归还 / 已关闭</span>
            </div>
          </template>
          <div ref="claimChartRef" class="chart"></div>
        </el-card>
      </div>
    </template>
  </div>
</template>

<style scoped>
.stats-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.page-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.page-head h1 {
  margin: 0 0 6px;
  font-size: 18px;
  font-weight: 500;
  color: #1f2937;
}

.sub {
  margin: 0;
  font-size: 12px;
  color: #8a94a6;
}

.stat-cards {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 18px 20px;
  background: #ffffff;
  border: 1px solid #e8ecf3;
  border-radius: 12px;
}

.stat-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 46px;
  height: 46px;
  border-radius: 12px;
  font-size: 22px;
  flex-shrink: 0;
}

.stat-icon.blue {
  background: #eef3ff;
  color: #2f6bff;
}

.stat-icon.indigo {
  background: #eef0ff;
  color: #5b5bd6;
}

.stat-icon.green {
  background: #e9f9f1;
  color: #12b76a;
}

.stat-icon.amber {
  background: #fff6e5;
  color: #f59e0b;
}

.stat-icon.teal {
  background: #e6f7fa;
  color: #0ea5b7;
}

.stat-icon.gray {
  background: #f1f3f7;
  color: #6b7280;
}

.stat-main {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.stat-label {
  font-size: 12px;
  color: #8a94a6;
}

.stat-value {
  margin: 2px 0;
  font-size: 26px;
  font-weight: 600;
  line-height: 1.2;
  color: #1f2937;
}

.stat-sub {
  font-size: 12px;
  color: #a3acbd;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.rate-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.rate-card {
  padding: 4px 4px 2px;
}

.rate-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 14px;
}

.rate-head h2 {
  margin: 0 0 4px;
  font-size: 15px;
  font-weight: 500;
  color: #1f2937;
}

.rate-head p {
  margin: 0;
  font-size: 12px;
  color: #8a94a6;
}

.rate-value {
  font-size: 28px;
  font-weight: 600;
  color: #12b76a;
  line-height: 1;
}

.rate-value.return {
  color: #0ea5b7;
}

.rate-meta {
  display: flex;
  justify-content: space-between;
  margin-top: 10px;
  font-size: 12px;
  color: #8a94a6;
}

.chart-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.chart-card :deep(.el-card__header) {
  padding: 14px 18px;
}

.chart-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
}

.chart-head h2 {
  margin: 0;
  font-size: 15px;
  font-weight: 500;
  color: #1f2937;
}

.chart-head span {
  font-size: 12px;
  color: #8a94a6;
}

.chart {
  width: 100%;
  height: 300px;
}

@media (max-width: 1100px) {
  .stat-cards {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 860px) {
  .chart-grid,
  .rate-grid {
    grid-template-columns: 1fr;
  }
}
</style>

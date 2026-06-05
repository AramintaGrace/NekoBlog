<template>
  <div class="dashboard-container">
    <div class="dashboard-header">
      <h2 class="page-title">系统概览</h2>
      <span class="text-xs text-gray-400">数据实时更新</span>
    </div>

    <!-- ===== 统计卡片行 ===== -->
    <div class="stat-cards-grid">
      <div class="stat-card stat-card--blue">
        <div class="stat-card__body">
          <div class="stat-card__icon-box">📝</div>
          <div class="stat-card__info">
            <div class="stat-card__value">{{ stats.articleCount ?? '—' }}</div>
            <div class="stat-card__label">文章总数</div>
          </div>
        </div>
        <div class="stat-card__footer">
          <span class="stat-badge stat-badge--published">已发布 {{ stats.publishedArticleCount ?? 0 }}</span>
          <span class="stat-badge stat-badge--draft">草稿 {{ stats.draftArticleCount ?? 0 }}</span>
        </div>
      </div>

      <div class="stat-card stat-card--green">
        <div class="stat-card__body">
          <div class="stat-card__icon-box">🚀</div>
          <div class="stat-card__info">
            <div class="stat-card__value">{{ stats.projectCount ?? '—' }}</div>
            <div class="stat-card__label">开源项目总数</div>
          </div>
        </div>
        <div class="stat-card__footer">
          <span class="stat-badge stat-badge--published">已发布 {{ stats.publishedProjectCount ?? 0 }}</span>
          <span class="stat-badge stat-badge--draft">草稿 {{ stats.draftProjectCount ?? 0 }}</span>
        </div>
      </div>

      <div class="stat-card stat-card--purple">
        <div class="stat-card__body">
          <div class="stat-card__icon-box">📄</div>
          <div class="stat-card__info">
            <div class="stat-card__value">{{ stats.documentCount ?? '—' }}</div>
            <div class="stat-card__label">文档总数</div>
          </div>
        </div>
        <div class="stat-card__footer">
          <span class="text-xs text-gray-400">知识库文档</span>
        </div>
      </div>

      <div class="stat-card stat-card--orange">
        <div class="stat-card__body">
          <div class="stat-card__icon-box">🔗</div>
          <div class="stat-card__info">
            <div class="stat-card__value">{{ stats.navigationCount ?? '—' }}</div>
            <div class="stat-card__label">导航总数</div>
          </div>
        </div>
        <div class="stat-card__footer">
          <span class="text-xs text-gray-400">资源导航链接</span>
        </div>
      </div>
    </div>

    <!-- ===== 小型数据卡片行 ===== -->
    <div class="mini-cards-grid">
      <div class="mini-card">
        <span class="mini-card__icon">👁️</span>
        <span class="mini-card__label">文章总浏览量</span>
        <span class="mini-card__value">{{ formatNumber(stats.totalViews) }}</span>
      </div>
      <div class="mini-card">
        <span class="mini-card__icon">👁️</span>
        <span class="mini-card__label">项目总浏览量</span>
        <span class="mini-card__value">{{ formatNumber(stats.projectTotalViews) }}</span>
      </div>
      <div class="mini-card">
        <span class="mini-card__icon">❤️</span>
        <span class="mini-card__label">文章总点赞</span>
        <span class="mini-card__value">{{ formatNumber(stats.totalLikes) }}</span>
      </div>
      <div class="mini-card">
        <span class="mini-card__icon">❤️</span>
        <span class="mini-card__label">项目总点赞</span>
        <span class="mini-card__value">{{ formatNumber(stats.projectTotalLikes) }}</span>
      </div>
      <div class="mini-card">
        <span class="mini-card__icon">🏷️</span>
        <span class="mini-card__label">标签总数</span>
        <span class="mini-card__value">{{ formatNumber(stats.tagCount) }}</span>
      </div>
    </div>

    <!-- ===== 图表区域：2列 ===== -->
    <div class="charts-row">
      <div class="chart-panel">
        <h3 class="chart-panel__title">内容分布</h3>
        <VChart :option="pieOption" style="height:320px" autoresize />
      </div>
      <div class="chart-panel">
        <h3 class="chart-panel__title">浏览量对比</h3>
        <VChart :option="barOption" style="height:320px" autoresize />
      </div>
    </div>

    <!-- ===== 阅读排行全宽图表 ===== -->
    <div class="chart-panel chart-panel--full">
      <h3 class="chart-panel__title">📊 文章阅读排行 Top 10</h3>
      <div v-if="topArticles.length === 0" class="empty-state">暂无阅读数据</div>
      <VChart v-else :option="rankingOption" style="height:380px" autoresize />
    </div>

    <!-- ===== Docker 容器状态面板 ===== -->
    <div class="chart-panel chart-panel--full">
      <h3 class="chart-panel__title">🐳 Docker 容器运行状态</h3>
      <div class="docker-grid">
        <div
          v-for="c in containers"
          :key="c.name"
          class="docker-card"
          :class="statusClass(c)"
        >
          <div class="docker-card__header">
            <span class="docker-card__icon">{{ c.icon }}</span>
            <span class="docker-card__name">{{ c.displayName }}</span>
          </div>
          <div class="docker-card__status">
            <span class="docker-dot" :class="dotClass(c)"></span>
            <span class="docker-card__state">{{ statusLabel(c) }}</span>
          </div>
          <div class="docker-card__meta">
            <span class="docker-card__health">健康: {{ c.health || 'N/A' }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '@/utils/api'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { PieChart, BarChart } from 'echarts/charts'
import {
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent
} from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'

use([
  PieChart, BarChart,
  TitleComponent, TooltipComponent, LegendComponent, GridComponent,
  CanvasRenderer
])

const stats = ref({})
const topArticles = ref([])
const containers = ref([])

// ===== 工具函数 =====
function formatNumber(n) {
  if (n == null) return '—'
  return Number(n).toLocaleString()
}

function statusLabel(c) {
  if (c.status === 'running' && c.health === 'healthy') return '运行中'
  if (c.status === 'running' && c.health === 'starting') return '启动中'
  if (c.status === 'running') return '运行中'
  if (c.status === 'exited') return '已停止'
  if (c.status === 'not_found') return '未找到'
  return c.status || '未知'
}

function statusClass(c) {
  if (c.status === 'running' && c.health === 'healthy') return 'docker-card--healthy'
  if (c.status === 'running' && c.health === 'starting') return 'docker-card--starting'
  if (c.status === 'running') return 'docker-card--healthy'
  return 'docker-card--stopped'
}

function dotClass(c) {
  if (c.status === 'running' && c.health === 'healthy') return 'dot--green'
  if (c.status === 'running' && c.health === 'starting') return 'dot--yellow'
  if (c.status === 'running') return 'dot--green'
  return 'dot--red'
}

// ===== 内容分布环形图 =====
const pieOption = computed(() => ({
  tooltip: {
    trigger: 'item',
    formatter: '{b}: {c} ({d}%)'
  },
  legend: {
    bottom: 0,
    textStyle: { fontSize: 12, color: '#606266' },
    itemWidth: 10,
    itemHeight: 10
  },
  series: [{
    type: 'pie',
    radius: ['50%', '78%'],
    center: ['50%', '44%'],
    avoidLabelOverlap: false,
    itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 },
    label: { show: false },
    emphasis: {
      label: { show: true, fontSize: 16, fontWeight: 'bold' },
      scaleSize: 8
    },
    data: [
      { value: stats.value.publishedArticleCount || 0, name: '已发布文章', itemStyle: { color: '#409EFF' } },
      { value: stats.value.publishedProjectCount || 0, name: '已发布项目', itemStyle: { color: '#67C23A' } },
      { value: stats.value.documentCount || 0, name: '文档', itemStyle: { color: '#E6A23C' } },
      { value: stats.value.draftArticleCount || 0, name: '文章草稿', itemStyle: { color: '#909399' } },
      { value: stats.value.draftProjectCount || 0, name: '项目草稿', itemStyle: { color: '#C0C4CC' } },
      { value: stats.value.navigationCount || 0, name: '导航', itemStyle: { color: '#F56C6C' } },
      { value: stats.value.tagCount || 0, name: '标签', itemStyle: { color: '#9C27B0' } }
    ].filter(d => d.value > 0)
  }]
}))

// ===== 浏览量对比柱状图 =====
const barOption = computed(() => ({
  tooltip: {
    trigger: 'axis',
    axisPointer: { type: 'shadow' }
  },
  grid: {
    left: '3%', right: '8%', bottom: '3%', top: '12%',
    containLabel: true
  },
  xAxis: {
    type: 'category',
    data: ['文章浏览量', '项目浏览量', '文章点赞', '项目点赞'],
    axisLabel: { color: '#606266', fontSize: 12 },
    axisTick: { alignWithLabel: true }
  },
  yAxis: {
    type: 'value',
    axisLabel: { color: '#909399', fontSize: 11 },
    splitLine: { lineStyle: { color: '#f0f0f0', type: 'dashed' } }
  },
  series: [{
    type: 'bar',
    barWidth: '50%',
    data: [
      {
        value: stats.value.totalViews || 0,
        itemStyle: {
          color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: '#409EFF' },
              { offset: 1, color: '#79bbff' }
            ] },
          borderRadius: [6, 6, 0, 0]
        }
      },
      {
        value: stats.value.projectTotalViews || 0,
        itemStyle: {
          color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: '#67C23A' },
              { offset: 1, color: '#95d475' }
            ] },
          borderRadius: [6, 6, 0, 0]
        }
      },
      {
        value: stats.value.totalLikes || 0,
        itemStyle: {
          color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: '#F56C6C' },
              { offset: 1, color: '#fab6b6' }
            ] },
          borderRadius: [6, 6, 0, 0]
        }
      },
      {
        value: stats.value.projectTotalLikes || 0,
        itemStyle: {
          color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: '#E6A23C' },
              { offset: 1, color: '#f3d19e' }
            ] },
          borderRadius: [6, 6, 0, 0]
        }
      }
    ],
    label: {
      show: true,
      position: 'top',
      color: '#303133',
      fontSize: 12,
      fontWeight: 'bold'
    }
  }]
}))

// ===== 阅读排行横向柱状图 =====
const rankingOption = computed(() => {
  const data = [...topArticles.value].reverse()
  const names = data.map(a => a.title?.length > 18 ? a.title.slice(0, 18) + '…' : a.title)
  const values = data.map(a => a.viewCount || 0)
  const maxVal = Math.max(...values, 1)

  return {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      formatter: p => {
        const item = p[0]
        return `<strong>${item.name}</strong><br/>阅读量：${item.value}`
      }
    },
    grid: {
      left: '3%', right: '12%', bottom: '2%', top: '2%',
      containLabel: true
    },
    xAxis: {
      type: 'value',
      axisLabel: { color: '#909399', fontSize: 11 },
      splitLine: { lineStyle: { color: '#f0f0f0', type: 'dashed' } },
      max: Math.ceil(maxVal * 1.15)
    },
    yAxis: {
      type: 'category',
      data: names,
      axisLabel: { color: '#303133', fontSize: 12 },
      axisTick: { show: false },
      axisLine: { show: false },
      inverse: true
    },
    series: [{
      type: 'bar',
      barWidth: '65%',
      data: values.map((v, i) => ({
        value: v,
        itemStyle: {
          color: i >= data.length - 3
            ? { type: 'linear', x: 1, y: 0, x2: 0, y2: 0, colorStops: [{ offset: 0, color: '#ff6b6b' }, { offset: 1, color: '#feca57' }] }
            : { type: 'linear', x: 1, y: 0, x2: 0, y2: 0, colorStops: [{ offset: 0, color: '#409EFF' }, { offset: 1, color: '#74b9ff' }] },
          borderRadius: [0, 6, 6, 0]
        }
      })),
      label: {
        show: true,
        position: 'right',
        color: '#606266',
        fontSize: 11,
        formatter: '{c}'
      },
      emphasis: {
        itemStyle: { shadowBlur: 10, shadowColor: 'rgba(0,0,0,0.2)' }
      }
    }]
  }
})

// ===== 数据获取 =====
onMounted(async () => {
  // 系统概览统计
  try {
    const r = await api.get('/admin/statistics/overview')
    if (r.data?.code === 200) stats.value = r.data.data || {}
  } catch (e) {
    console.error('Failed to load overview stats:', e)
  }

  // 文章阅读排行 Top 10
  try {
    const r = await api.get('/articles/popular', { params: { limit: 10 } })
    if (r.data?.code === 200) topArticles.value = r.data.data || []
  } catch (e) {
    console.error('Failed to load popular articles:', e)
  }

  // Docker 容器状态
  try {
    const r = await api.get('/admin/statistics/docker-status')
    if (r.data?.code === 200) containers.value = r.data.data || []
  } catch (e) {
    console.error('Failed to load docker status:', e)
  }
})
</script>

<style scoped>
.dashboard-container {
  max-width: 1400px;
  margin: 0 auto;
}

.dashboard-header {
  display: flex;
  align-items: baseline;
  gap: 12px;
  margin-bottom: 20px;
}

.page-title {
  font-size: 1.5rem;
  font-weight: 700;
  color: #1a1a2e;
  margin: 0;
}

/* ===== 统计卡片 ===== */
.stat-cards-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 16px;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px 24px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.06), 0 1px 2px rgba(0,0,0,0.04);
  border: 1px solid #f0f0f0;
  transition: transform 0.2s, box-shadow 0.2s;
  position: relative;
  overflow: hidden;
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0; left: 0; right: 0;
  height: 3px;
}

.stat-card--blue::before  { background: linear-gradient(90deg, #409EFF, #79bbff); }
.stat-card--green::before { background: linear-gradient(90deg, #67C23A, #95d475); }
.stat-card--purple::before { background: linear-gradient(90deg, #9C27B0, #ce93d8); }
.stat-card--orange::before { background: linear-gradient(90deg, #E6A23C, #f3d19e); }

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}

.stat-card__body {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-card__icon-box {
  width: 48px;
  height: 48px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  background: #f8f9fa;
}

.stat-card__info {
  flex: 1;
}

.stat-card__value {
  font-size: 2rem;
  font-weight: 800;
  color: #1a1a2e;
  line-height: 1.1;
}

.stat-card--blue  .stat-card__value { color: #409EFF; }
.stat-card--green .stat-card__value { color: #67C23A; }
.stat-card--purple .stat-card__value { color: #9C27B0; }
.stat-card--orange .stat-card__value { color: #E6A23C; }

.stat-card__label {
  font-size: 0.85rem;
  color: #909399;
  margin-top: 2px;
}

.stat-card__footer {
  margin-top: 12px;
  padding-top: 10px;
  border-top: 1px solid #f5f5f5;
  display: flex;
  gap: 8px;
}

.stat-badge {
  font-size: 0.75rem;
  padding: 2px 8px;
  border-radius: 999px;
  font-weight: 500;
}

.stat-badge--published {
  background: #e8f5e9;
  color: #388e3c;
}

.stat-badge--draft {
  background: #f5f5f5;
  color: #9e9e9e;
}

/* ===== 小数据卡片 ===== */
.mini-cards-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 12px;
  margin-bottom: 16px;
}

.mini-card {
  background: #fff;
  border-radius: 10px;
  padding: 14px 16px;
  box-shadow: 0 1px 2px rgba(0,0,0,0.04);
  border: 1px solid #f0f0f0;
  display: flex;
  align-items: center;
  gap: 10px;
  transition: transform 0.15s;
}

.mini-card:hover {
  transform: translateY(-1px);
}

.mini-card__icon {
  font-size: 1.3rem;
}

.mini-card__label {
  flex: 1;
  font-size: 0.8rem;
  color: #909399;
}

.mini-card__value {
  font-size: 1.1rem;
  font-weight: 700;
  color: #303133;
}

/* ===== 图表面板 ===== */
.charts-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-bottom: 16px;
}

.chart-panel {
  background: #fff;
  border-radius: 12px;
  padding: 20px 24px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.06), 0 1px 2px rgba(0,0,0,0.04);
  border: 1px solid #f0f0f0;
  margin-bottom: 16px;
}

.chart-panel--full {
  grid-column: 1 / -1;
}

.chart-panel__title {
  font-size: 0.9rem;
  font-weight: 600;
  color: #606266;
  margin: 0 0 12px 0;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.empty-state {
  text-align: center;
  padding: 40px;
  color: #c0c4cc;
  font-size: 0.9rem;
}

/* ===== Docker 容器网格 ===== */
.docker-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 14px;
}

.docker-card {
  background: #fafafa;
  border-radius: 10px;
  padding: 18px 16px;
  border: 2px solid #e8e8e8;
  transition: all 0.25s;
  text-align: center;
}

.docker-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.08);
}

.docker-card--healthy {
  border-color: #b7eb8f;
  background: #f6ffed;
}

.docker-card--starting {
  border-color: #ffe58f;
  background: #fffbe6;
}

.docker-card--stopped {
  border-color: #ffa39e;
  background: #fff2f0;
}

.docker-card__header {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-bottom: 10px;
}

.docker-card__icon {
  font-size: 1.5rem;
}

.docker-card__name {
  font-weight: 700;
  font-size: 0.95rem;
  color: #303133;
}

.docker-card__status {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  margin-bottom: 6px;
}

.docker-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  display: inline-block;
}

.dot--green  { background: #52c41a; box-shadow: 0 0 6px rgba(82,196,26,0.5); }
.dot--yellow { background: #faad14; box-shadow: 0 0 6px rgba(250,173,20,0.5); animation: pulse 1.5s infinite; }
.dot--red    { background: #ff4d4f; box-shadow: 0 0 6px rgba(255,77,79,0.5); }

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.4; }
}

.docker-card__state {
  font-size: 0.85rem;
  font-weight: 600;
  color: #303133;
}

.docker-card__meta {
  font-size: 0.75rem;
  color: #909399;
}

.docker-card__health {
  font-size: 0.75rem;
  color: #909399;
}

/* ===== 响应式 ===== */
@media (max-width: 1200px) {
  .stat-cards-grid { grid-template-columns: repeat(2, 1fr); }
  .mini-cards-grid { grid-template-columns: repeat(3, 1fr); }
  .charts-row { grid-template-columns: 1fr; }
  .docker-grid { grid-template-columns: repeat(3, 1fr); }
}

@media (max-width: 768px) {
  .stat-cards-grid { grid-template-columns: 1fr; }
  .mini-cards-grid { grid-template-columns: repeat(2, 1fr); }
  .docker-grid { grid-template-columns: repeat(2, 1fr); }
}
</style>

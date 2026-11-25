<template>
  <div class="dashboard-container">
    <!-- ==================== 管理员首页 ==================== -->
    <template v-if="roleId === 1">
      <el-row :gutter="12" class="stats-row">
        <el-col :span="6">
          <div class="stat-card stat-card--blue">
            <div class="stat-card__icon"><el-icon :size="28"><Document /></el-icon></div>
            <div class="stat-card__content">
              <div class="stat-card__number">{{ adminStats.totalDocs || 0 }}</div>
              <div class="stat-card__label">文档总数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card stat-card--teal">
            <div class="stat-card__icon"><el-icon :size="28"><User /></el-icon></div>
            <div class="stat-card__content">
              <div class="stat-card__number">{{ adminStats.totalUsers || 0 }}</div>
              <div class="stat-card__label">用户总数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card stat-card--gold">
            <div class="stat-card__icon"><el-icon :size="28"><EditPen /></el-icon></div>
            <div class="stat-card__content">
              <div class="stat-card__number">{{ adminStats.pendingDocs || 0 }}</div>
              <div class="stat-card__label">待审核文档</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card stat-card--green">
            <div class="stat-card__icon"><el-icon :size="28"><Plus /></el-icon></div>
            <div class="stat-card__content">
              <div class="stat-card__number">{{ adminStats.monthDocs || 0 }}</div>
              <div class="stat-card__label">本月新增文档</div>
            </div>
          </div>
        </el-col>
      </el-row>
      <el-row :gutter="12" class="chart-row">
        <el-col :span="8">
          <div class="chart-card">
            <div class="chart-card__title">各分类文档数量</div>
            <div ref="categoryChartRef" class="chart-card__body"></div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="chart-card">
            <div class="chart-card__title">近12个月文档上传趋势</div>
            <div ref="trendChartRef" class="chart-card__body"></div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="chart-card">
            <div class="chart-card__title">文档审核状态分布</div>
            <div ref="adminAuditChartRef" class="chart-card__body"></div>
          </div>
        </el-col>
      </el-row>
      <el-row :gutter="12" class="chart-row">
        <el-col :span="6">
          <div class="chart-card">
            <div class="chart-card__title">各流域文档数量</div>
            <div ref="basinChartRef" class="chart-card__body"></div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="chart-card">
            <div class="chart-card__title">文档类型分布</div>
            <div ref="fileTypeChartRef" class="chart-card__body"></div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="chart-card">
            <div class="chart-card__title">近7天文档上传统计</div>
            <div ref="weekChartRef" class="chart-card__body"></div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="chart-card">
            <div class="chart-card__title">用户角色分布</div>
            <div ref="roleChartRef" class="chart-card__body"></div>
          </div>
        </el-col>
      </el-row>
    </template>

    <!-- ==================== 审核员首页 ==================== -->
    <template v-else-if="roleId === 2">
      <el-row :gutter="12" class="stats-row">
        <el-col :span="6">
          <div class="stat-card stat-card--gold">
            <div class="stat-card__icon"><el-icon :size="28"><EditPen /></el-icon></div>
            <div class="stat-card__content">
              <div class="stat-card__number">{{ auditorStats.pendingDocs || 0 }}</div>
              <div class="stat-card__label">待审核文档</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card stat-card--teal">
            <div class="stat-card__icon"><el-icon :size="28"><Check /></el-icon></div>
            <div class="stat-card__content">
              <div class="stat-card__number">{{ auditorStats.todayAudit || 0 }}</div>
              <div class="stat-card__label">今日已审核</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card stat-card--blue">
            <div class="stat-card__icon"><el-icon :size="28"><Calendar /></el-icon></div>
            <div class="stat-card__content">
              <div class="stat-card__number">{{ auditorStats.monthAudit || 0 }}</div>
              <div class="stat-card__label">本月已审核</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card stat-card--green">
            <div class="stat-card__icon"><el-icon :size="28"><Finished /></el-icon></div>
            <div class="stat-card__content">
              <div class="stat-card__number">{{ auditorStats.totalAudit || 0 }}</div>
              <div class="stat-card__label">累计已审核</div>
            </div>
          </div>
        </el-col>
      </el-row>
      <el-row :gutter="12" class="content-row">
        <el-col :span="14">
          <div class="list-card">
            <div class="list-card__header">
              <span class="list-card__title">待审核文档</span>
              <el-button type="primary" text size="small" @click="$router.push('/audit/pending')">查看全部</el-button>
            </div>
            <el-table :data="auditorStats.pendingList" size="small" stripe max-height="100%">
              <el-table-column prop="docTitle" label="文档标题" min-width="180" show-overflow-tooltip />
              <el-table-column prop="uploadByName" label="上传人" width="90" />
              <el-table-column prop="projectName" label="所属工程" min-width="160" show-overflow-tooltip />
              <el-table-column label="上传时间" width="160">
                <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
              </el-table-column>
            </el-table>
          </div>
        </el-col>
        <el-col :span="10">
          <el-row :gutter="12" style="height: 100%">
            <el-col :span="24" style="height: 50%">
              <div class="chart-card">
                <div class="chart-card__title">审核状态分布</div>
                <div ref="auditorPieChartRef" class="chart-card__body"></div>
              </div>
            </el-col>
            <el-col :span="24" style="height: 50%; margin-top: 12px">
              <div class="chart-card">
                <div class="chart-card__title">近7天审核趋势</div>
                <div ref="auditorTrendChartRef" class="chart-card__body"></div>
              </div>
            </el-col>
          </el-row>
        </el-col>
      </el-row>
    </template>

    <!-- ==================== 普通用户首页（roleId=3，仅检索+下载） ==================== -->
    <template v-else-if="roleId === 3">
      <el-row :gutter="12" class="stats-row">
        <el-col :span="6">
          <div class="stat-card stat-card--blue">
            <div class="stat-card__icon"><el-icon :size="28"><Document /></el-icon></div>
            <div class="stat-card__content">
              <div class="stat-card__number">{{ userStats.totalDocs || 0 }}</div>
              <div class="stat-card__label">系统文档总数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card stat-card--teal">
            <div class="stat-card__icon"><el-icon :size="28"><MapLocation /></el-icon></div>
            <div class="stat-card__content">
              <div class="stat-card__number">{{ userStats.totalBasins || 0 }}</div>
              <div class="stat-card__label">覆盖流域数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card stat-card--gold">
            <div class="stat-card__icon"><el-icon :size="28"><FolderOpened /></el-icon></div>
            <div class="stat-card__content">
              <div class="stat-card__number">{{ userStats.totalCategories || 0 }}</div>
              <div class="stat-card__label">文档分类数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card stat-card--green">
            <div class="stat-card__icon"><el-icon :size="28"><Download /></el-icon></div>
            <div class="stat-card__content">
              <div class="stat-card__number">{{ userStats.myDownloadCount || 0 }}</div>
              <div class="stat-card__label">我的下载次数</div>
            </div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="12" class="content-row">
        <!-- 左侧：我的下载记录 -->
        <el-col :span="14">
          <div class="list-card">
            <div class="list-card__header">
              <span class="list-card__title">我的下载记录</span>
              <el-button type="primary" text size="small" @click="$router.push('/document/list')">去检索文档</el-button>
            </div>
            <el-table :data="userStats.myRecentDownloads" size="small" stripe max-height="100%">
              <el-table-column prop="docTitle" label="文档标题" min-width="200" show-overflow-tooltip />
              <el-table-column prop="categoryName" label="分类" width="110" show-overflow-tooltip />
              <el-table-column prop="riverBasin" label="所在流域" width="110" show-overflow-tooltip />
              <el-table-column label="文件类型" width="90" align="center">
                <template #default="{ row }">
                  <el-tag size="small" type="info">{{ row.fileType || '--' }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="下载时间" width="160">
                <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
              </el-table-column>
              <template #empty>
                <el-empty description="还没有下载记录，去文档库找点资料吧" :image-size="80" />
              </template>
            </el-table>
          </div>
        </el-col>

        <!-- 右侧：流域分布 + 热门下载 -->
        <el-col :span="10">
          <el-row :gutter="12" style="height: 100%">
            <el-col :span="24" style="height: 50%">
              <div class="chart-card">
                <div class="chart-card__title">各流域文档分布</div>
                <div ref="userBasinChartRef" class="chart-card__body"></div>
              </div>
            </el-col>
            <el-col :span="24" style="height: 50%; margin-top: 12px">
              <div class="list-card list-card--compact">
                <div class="list-card__header">
                  <span class="list-card__title">热门下载</span>
                  <span class="list-card__sub">下载次数Top8</span>
                </div>
                <el-table :data="userStats.hotDocs" size="small" max-height="100%">
                  <el-table-column type="index" label="#" width="40" align="center" />
                  <el-table-column prop="docTitle" label="文档标题" show-overflow-tooltip />
                  <el-table-column prop="downloadCount" label="下载" width="60" align="center">
                    <template #default="{ row }">
                      <el-tag type="success" size="small">{{ row.downloadCount }}</el-tag>
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </el-col>
          </el-row>
        </el-col>
      </el-row>
    </template>

    <!-- ==================== 管理员（roleId=4 上传/检索）首页 ==================== -->
    <template v-else>
      <el-row :gutter="12" class="stats-row">
        <el-col :span="6">
          <div class="stat-card stat-card--blue">
            <div class="stat-card__icon"><el-icon :size="28"><Document /></el-icon></div>
            <div class="stat-card__content">
              <div class="stat-card__number">{{ userStats.myTotal || 0 }}</div>
              <div class="stat-card__label">我的文档</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card stat-card--gold">
            <div class="stat-card__icon"><el-icon :size="28"><EditPen /></el-icon></div>
            <div class="stat-card__content">
              <div class="stat-card__number">{{ userStats.myPending || 0 }}</div>
              <div class="stat-card__label">待审核</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card stat-card--green">
            <div class="stat-card__icon"><el-icon :size="28"><Check /></el-icon></div>
            <div class="stat-card__content">
              <div class="stat-card__number">{{ userStats.myApproved || 0 }}</div>
              <div class="stat-card__label">已通过</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card stat-card--red">
            <div class="stat-card__icon"><el-icon :size="28"><Close /></el-icon></div>
            <div class="stat-card__content">
              <div class="stat-card__number">{{ userStats.myRejected || 0 }}</div>
              <div class="stat-card__label">已驳回</div>
            </div>
          </div>
        </el-col>
      </el-row>
      <el-row :gutter="12" class="content-row">
        <el-col :span="14">
          <div class="list-card">
            <div class="list-card__header">
              <span class="list-card__title">我的最近文档</span>
              <el-button type="primary" text size="small" @click="$router.push('/document/list')">查看全部</el-button>
            </div>
            <el-table :data="userStats.recentDocs" size="small" stripe max-height="100%">
              <el-table-column prop="docTitle" label="文档标题" min-width="180" show-overflow-tooltip />
              <el-table-column prop="categoryName" label="分类" width="100" show-overflow-tooltip />
              <el-table-column label="审核状态" width="100">
                <template #default="{ row }">
                  <el-tag v-if="row.auditStatus === 0" type="warning" size="small">待审核</el-tag>
                  <el-tag v-else-if="row.auditStatus === 1" type="success" size="small">已通过</el-tag>
                  <el-tag v-else type="danger" size="small">已驳回</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="上传时间" width="160">
                <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
              </el-table-column>
            </el-table>
          </div>
        </el-col>
        <el-col :span="10">
          <el-row :gutter="12" style="height: 100%">
            <el-col :span="24" style="height: 50%">
              <div class="chart-card">
                <div class="chart-card__title">我的文档审核状态</div>
                <div ref="userPieChartRef" class="chart-card__body"></div>
              </div>
            </el-col>
            <el-col :span="24" style="height: 50%; margin-top: 12px">
              <div class="chart-card">
                <div class="chart-card__title">近7天上传统计</div>
                <div ref="userBarChartRef" class="chart-card__body"></div>
              </div>
            </el-col>
          </el-row>
        </el-col>
      </el-row>
    </template>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { Document, User, EditPen, Plus, Check, Close, Calendar, Finished, Download, MapLocation, FolderOpened } from '@element-plus/icons-vue'
import { getDashboardStats, getMyDashboardStats } from '@/api/dashboard'
import { useUserStore } from '@/store/index'
import { formatDate } from '@/utils/date'
import * as echarts from 'echarts'

const userStore = useUserStore()
const roleId = computed(() => userStore.user.roleId)

/* ============ 各角色数据 ============ */
const adminStats = reactive({})
const auditorStats = reactive({ pendingList: [] })
const userStats = reactive({ recentDocs: [] })

/* ============ 图表 ============ */
const categoryChartRef = ref(null)
const trendChartRef = ref(null)
const adminAuditChartRef = ref(null)
const basinChartRef = ref(null)
const fileTypeChartRef = ref(null)
const weekChartRef = ref(null)
const roleChartRef = ref(null)
const auditorPieChartRef = ref(null)
const auditorTrendChartRef = ref(null)
const userPieChartRef = ref(null)
const userBarChartRef = ref(null)
const userBasinChartRef = ref(null)

const chartInstances = []
const colorPalette = ['#1B3A5C', '#2A9D8F', '#3498DB', '#27AE60', '#D4A94F', '#5DADE2', '#48C9B0', '#85929E']
const auditColors = ['#D4A94F', '#27AE60', '#85929E']

function initChart(dom) {
  if (!dom) return null
  const instance = echarts.init(dom)
  chartInstances.push(instance)
  return instance
}

/* ============ 管理员图表 ============ */

function initCategoryChart(data) {
  const chart = initChart(categoryChartRef.value)
  if (!chart) return
  const filtered = data.filter(i => i.value > 0).sort((a, b) => a.value - b.value)
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 10, right: 30, top: 10, bottom: 10, containLabel: true },
    yAxis: {
      type: 'category', data: filtered.map(i => i.name),
      axisLabel: { fontSize: 11, width: 80, overflow: 'truncate' }
    },
    xAxis: { type: 'value', axisLabel: { fontSize: 10 }, splitLine: { lineStyle: { type: 'dashed', color: '#e8e8e8' } } },
    series: [{ type: 'bar', data: filtered.map(i => i.value), barMaxWidth: 18,
      label: { show: true, position: 'right', fontSize: 10, color: '#666' },
      itemStyle: { color: new echarts.graphic.LinearGradient(1,0,0,0,[{offset:0,color:'#3498DB'},{offset:1,color:'#1B3A5C'}]), borderRadius: [0,3,3,0] }
    }]
  })
}

function initTrendChart(data) {
  const chart = initChart(trendChartRef.value)
  if (!chart) return
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 10, right: 15, top: 10, bottom: 5, containLabel: true },
    xAxis: { type: 'category', data: data.map(i => i.month), boundaryGap: false, axisLabel: { fontSize: 10 } },
    yAxis: { type: 'value', axisLabel: { fontSize: 10 }, splitLine: { lineStyle: { type: 'dashed', color: '#e8e8e8' } } },
    series: [{ type: 'line', data: data.map(i => i.count), smooth: true, symbol: 'circle', symbolSize: 5,
      lineStyle: { color: '#2A9D8F', width: 2 }, itemStyle: { color: '#2A9D8F' },
      areaStyle: { color: new echarts.graphic.LinearGradient(0,0,0,1,[{offset:0,color:'rgba(42,157,143,0.35)'},{offset:1,color:'rgba(42,157,143,0.05)'}]) }
    }]
  })
}

function initPieChart(domRef, data, colors) {
  const chart = initChart(domRef)
  if (!chart) return
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0, itemWidth: 10, itemHeight: 10, textStyle: { fontSize: 10 } },
    series: [{ type: 'pie', radius: ['0%', '60%'], center: ['50%', '45%'], data,
      label: { fontSize: 10, formatter: '{b}\n{d}%' },
      itemStyle: { borderColor: '#fff', borderWidth: 1 },
      color: colors || colorPalette
    }]
  })
}

function initBarChart(domRef, xData, yData, gradientColors) {
  const chart = initChart(domRef)
  if (!chart) return
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 10, right: 10, top: 10, bottom: 5, containLabel: true },
    xAxis: { type: 'category', data: xData, axisLabel: { fontSize: 9, interval: 0, rotate: xData.length > 5 ? 30 : 0 } },
    yAxis: { type: 'value', axisLabel: { fontSize: 9 }, splitLine: { lineStyle: { type: 'dashed', color: '#e8e8e8' } } },
    series: [{ type: 'bar', data: yData, barMaxWidth: 24,
      itemStyle: { color: new echarts.graphic.LinearGradient(0,0,0,1, gradientColors), borderRadius: [3,3,0,0] }
    }]
  })
}

function initDonutChart(domRef, data, colors) {
  const chart = initChart(domRef)
  if (!chart) return
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0, itemWidth: 10, itemHeight: 10, textStyle: { fontSize: 9 } },
    color: colors || colorPalette,
    series: [{ type: 'pie', radius: ['35%', '60%'], center: ['50%', '42%'], data,
      label: { fontSize: 9, formatter: '{b}\n{d}%' },
      itemStyle: { borderColor: '#fff', borderWidth: 1 }
    }]
  })
}

function initLineChart(domRef, xData, yData, color) {
  const chart = initChart(domRef)
  if (!chart) return
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 10, right: 15, top: 10, bottom: 5, containLabel: true },
    xAxis: { type: 'category', data: xData, boundaryGap: false, axisLabel: { fontSize: 9 } },
    yAxis: { type: 'value', minInterval: 1, axisLabel: { fontSize: 9 }, splitLine: { lineStyle: { type: 'dashed', color: '#e8e8e8' } } },
    series: [{ type: 'line', data: yData, smooth: true, symbol: 'circle', symbolSize: 5,
      lineStyle: { color, width: 2 }, itemStyle: { color },
      areaStyle: { color: new echarts.graphic.LinearGradient(0,0,0,1,[{offset:0,color: color + '59'},{offset:1,color: color + '0d'}]) }
    }]
  })
}

/* ============ 数据加载 ============ */

async function loadAdminData() {
  const res = await getDashboardStats()
  if (res.code !== 200) return
  const d = res.data
  Object.assign(adminStats, d)
  await nextTick()
  initCategoryChart(d.categoryStats || [])
  initTrendChart(d.monthlyTrend || [])
  initPieChart(adminAuditChartRef.value, d.auditStatusStats || [], auditColors)
  initBarChart(basinChartRef.value, (d.riverBasinStats||[]).map(i=>i.name), (d.riverBasinStats||[]).map(i=>i.value),
    [{offset:0,color:'#2A9D8F'},{offset:1,color:'#1B3A5C'}])
  initDonutChart(fileTypeChartRef.value, d.fileTypeStats || [])
  initBarChart(weekChartRef.value, (d.last7DaysStats||[]).map(i=>i.date), (d.last7DaysStats||[]).map(i=>i.count),
    [{offset:0,color:'#5DADE2'},{offset:1,color:'#3498DB'}])
  initPieChart(roleChartRef.value, d.roleStats || [])
}

async function loadAuditorData() {
  const res = await getMyDashboardStats()
  if (res.code !== 200) return
  Object.assign(auditorStats, res.data)
  await nextTick()
  initPieChart(auditorPieChartRef.value, res.data.auditStatusStats || [], auditColors)
  const trend = res.data.last7DaysAudit || []
  initLineChart(auditorTrendChartRef.value, trend.map(i=>i.date), trend.map(i=>i.count), '#2A9D8F')
}

async function loadUserData() {
  const res = await getMyDashboardStats()
  if (res.code !== 200) return
  Object.assign(userStats, res.data)
  await nextTick()

  if (roleId.value === 3) {
    // 普通用户：流域分布柱图
    const basinData = (res.data.riverBasinStats || []).filter(i => i.value > 0)
    initBarChart(userBasinChartRef.value, basinData.map(i=>i.name), basinData.map(i=>i.value),
      [{offset:0,color:'#2A9D8F'},{offset:1,color:'#1B3A5C'}])
  } else {
    // 管理员（roleId=4）：原有审核状态饼图 + 近7天上传柱图
    const pieData = res.data.myAuditStatusStats || []
    initPieChart(userPieChartRef.value, pieData, auditColors)
    const bar = res.data.myLast7Days || []
    initBarChart(userBarChartRef.value, bar.map(i=>i.date), bar.map(i=>i.count),
      [{offset:0,color:'#5DADE2'},{offset:1,color:'#3498DB'}])
  }
}

function handleResize() {
  chartInstances.forEach(c => { if (c && !c.isDisposed()) c.resize() })
}

onMounted(async () => {
  try {
    if (roleId.value === 1) await loadAdminData()
    else if (roleId.value === 2) await loadAuditorData()
    else await loadUserData()  // roleId 3(普通用户) 和 4(管理员) 都使用用户维度的统计
  } catch (e) {
    console.error('获取仪表盘数据失败:', e)
  }
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  chartInstances.forEach(c => { if (c && !c.isDisposed()) c.dispose() })
})
</script>

<style lang="scss" scoped>
.dashboard-container {
  padding: 12px;
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 10px;
  overflow: hidden;
  background-color: #f0f2f5;
}

.stats-row { flex-shrink: 0; }

.stat-card {
  display: flex;
  align-items: center;
  padding: 14px 16px;
  border-radius: 8px;
  color: #fff;
  height: 80px;
  position: relative;
  overflow: hidden;

  &::after {
    content: '';
    position: absolute;
    right: -15px;
    top: -15px;
    width: 70px;
    height: 70px;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.1);
  }

  &__icon {
    width: 48px;
    height: 48px;
    border-radius: 10px;
    background: rgba(255, 255, 255, 0.2);
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    margin-right: 14px;
  }

  &__content { flex: 1; min-width: 0; }
  &__number { font-size: 26px; font-weight: 700; line-height: 1.2; }
  &__label { font-size: 12px; opacity: 0.85; margin-top: 2px; }

  &--blue { background: linear-gradient(135deg, #1B3A5C, #2c5a8a); }
  &--teal { background: linear-gradient(135deg, #2A9D8F, #3dbfae); }
  &--gold { background: linear-gradient(135deg, #D4A94F, #e0be6e); }
  &--green { background: linear-gradient(135deg, #27AE60, #3cc974); }
  &--red { background: linear-gradient(135deg, #c0392b, #e74c3c); }
}

.chart-row {
  flex: 1;
  min-height: 0;
}

.chart-card {
  background: #fff;
  border-radius: 6px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow: hidden;

  &__title {
    font-size: 13px;
    font-weight: 600;
    color: #1B3A5C;
    padding: 8px 12px 0;
    flex-shrink: 0;
  }

  &__body {
    flex: 1;
    min-height: 0;
    width: 100%;
  }
}

.content-row {
  flex: 1;
  min-height: 0;
}

.list-card {
  background: #fff;
  border-radius: 6px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow: hidden;

  &__header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 10px 14px;
    flex-shrink: 0;
    border-bottom: 1px solid #f0f0f0;
  }

  &__title {
    font-size: 14px;
    font-weight: 600;
    color: #1B3A5C;
  }

  &__sub {
    font-size: 12px;
    color: #909399;
  }

  :deep(.el-table) {
    flex: 1;
    min-height: 0;
  }
}
</style>

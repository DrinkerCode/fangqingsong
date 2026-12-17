<template>
  <div class="signin-list">
    <el-row :gutter="20" class="stats-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #E6C45E;">
              <el-icon><Calendar /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalCount || 0 }}</div>
              <div class="stat-label">总考勤次数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #67C23A;">
              <el-icon><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.activeUsers || 0 }}</div>
              <div class="stat-label">活跃人数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #409EFF;">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.todayCount || 0 }}</div>
              <div class="stat-label">今日签到</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #F7E48A;">
              <el-icon><TrendCharts /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.weekCount || 0 }}</div>
              <div class="stat-label">本周签到</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="hover" class="chart-card">
      <template #header>
        <div class="card-header">
          <span>近7天考勤趋势</span>
        </div>
      </template>
      <div ref="trendChartRef" class="chart-container"></div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import request from '@/utils/request'

const stats = ref({})
const trendData = ref([])
const trendChartRef = ref(null)

const fetchStats = async () => {
  try {
    const [statsRes, trendRes] = await Promise.all([
      request.get('/admin/attendance/stats/overall'),
      request.get('/admin/attendance/stats/trend')
    ])
    stats.value = statsRes || {}
    trendData.value = trendRes || []
    initChart()
  } catch (error) {
    ElMessage.error('获取数据失败')
  }
}

const initChart = () => {
  if (trendChartRef.value) {
    const chart = echarts.init(trendChartRef.value)
    const data = trendData.value.map(item => ({
      date: item.date,
      count: item.count
    }))
    
    chart.setOption({
      tooltip: {
        trigger: 'axis',
        formatter: '{b}<br/>签到次数: {c}'
      },
      xAxis: {
        type: 'category',
        data: data.map(d => d.date),
        axisLabel: { rotate: 30 }
      },
      yAxis: {
        type: 'value',
        minInterval: 1
      },
      series: [{
        type: 'line',
        data: data.map(d => d.count),
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: {
          color: '#E6C45E',
          width: 3
        },
        itemStyle: {
          color: '#E6C45E'
        },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(230, 196, 94, 0.3)' },
              { offset: 1, color: 'rgba(230, 196, 94, 0.05)' }
            ]
          }
        }
      }],
      grid: { left: '3%', right: '4%', bottom: '15%', containLabel: true }
    })
    
    window.addEventListener('resize', () => chart.resize())
  }
}

onMounted(() => {
  fetchStats()
})
</script>

<style scoped>
.signin-list {
  padding: 0;
}

.stats-cards {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 8px;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 15px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 28px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  line-height: 1.2;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.chart-card {
  border-radius: 8px;
}

.card-header {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.chart-container {
  height: 400px;
  width: 100%;
}
</style>

<template>
  <div class="warning-list">
    <el-row :gutter="20" class="stats-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #E6C45E;">
              <el-icon><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalCount || 0 }}</div>
              <div class="stat-label">总预警数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #F56C6C;">
              <el-icon><CircleClose /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.unprocessedCount || 0 }}</div>
              <div class="stat-label">未处理</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #E6A23C;">
              <el-icon><WarningFilled /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.highLevelCount || 0 }}</div>
              <div class="stat-label">高级预警</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #409EFF;">
              <el-icon><Check /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ processedCount }}</div>
              <div class="stat-label">已处理</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>近7天预警等级分布</span>
            </div>
          </template>
          <div ref="levelChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>预警等级占比</span>
            </div>
          </template>
          <div ref="pieChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import request from '@/utils/request'

const stats = ref({})
const levelDistribution = ref([])
const levelChartRef = ref(null)
const pieChartRef = ref(null)

const processedCount = computed(() => {
  return (stats.value.totalCount || 0) - (stats.value.unprocessedCount || 0)
})

const fetchStats = async () => {
  try {
    const [statsRes, distRes] = await Promise.all([
      request.get('/admin/emotion/stats/overall'),
      request.get('/admin/emotion/stats/distribution')
    ])
    stats.value = statsRes || {}
    levelDistribution.value = distRes || []
    initCharts()
  } catch (error) {
    ElMessage.error('获取数据失败')
  }
}

const initCharts = () => {
  if (levelChartRef.value) {
    const chart = echarts.init(levelChartRef.value)
    const data = levelDistribution.value.map(item => ({
      name: getLevelText(item.level),
      value: item.count
    }))
    
    chart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: {
        type: 'category',
        data: data.map(d => d.name)
      },
      yAxis: { type: 'value' },
      series: [{
        type: 'bar',
        data: data.map(d => d.value),
        itemStyle: {
          color: (params) => {
            const colors = { '高级': '#F56C6C', '中级': '#E6A23C', '低级': '#67C23A' }
            return colors[params.name] || '#E6C45E'
          },
          borderRadius: [4, 4, 0, 0]
        }
      }],
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true }
    })
    
    window.addEventListener('resize', () => chart.resize())
  }

  if (pieChartRef.value) {
    const chart = echarts.init(pieChartRef.value)
    const data = [
      { name: '高级', value: stats.value.highLevelCount || 0 },
      { name: '中级', value: stats.value.mediumLevelCount || 0 },
      { name: '低级', value: stats.value.lowLevelCount || 0 }
    ]
    
    chart.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: '5%', left: 'center' },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
        label: { show: false, position: 'center' },
        emphasis: {
          label: { show: true, fontSize: 20, fontWeight: 'bold' }
        },
        color: ['#F56C6C', '#E6A23C', '#67C23A'],
        data
      }]
    })
    
    window.addEventListener('resize', () => chart.resize())
  }
}

const getLevelText = (level) => {
  const map = { 'HIGH': '高级', 'MEDIUM': '中级', 'LOW': '低级' }
  return map[level] || level
}

onMounted(() => {
  fetchStats()
})
</script>

<style scoped>
.warning-list {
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

.chart-row {
  margin-bottom: 20px;
}

.card-header {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.chart-container {
  height: 350px;
  width: 100%;
}
</style>

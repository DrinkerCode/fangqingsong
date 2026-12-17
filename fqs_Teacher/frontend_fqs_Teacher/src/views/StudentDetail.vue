<template>
  <div class="student-detail">
    <el-page-header @back="goBack" content="学生详情" />
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <!-- 学生基本信息 -->
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>基本信息</span>
            </div>
          </template>
          <el-descriptions :column="3" border v-if="studentInfo">
            <el-descriptions-item label="姓名">{{ studentInfo.realName }}</el-descriptions-item>
            <el-descriptions-item label="用户名">{{ studentInfo.username }}</el-descriptions-item>
            <el-descriptions-item label="手机号">{{ studentInfo.phone || '-' }}</el-descriptions-item>
            <el-descriptions-item label="生日">{{ formatDate(studentInfo.birthday) }}</el-descriptions-item>
            <el-descriptions-item label="注册时间">{{ formatDate(studentInfo.createTime) }}</el-descriptions-item>
            <el-descriptions-item label="总考勤天数">{{ totalAttendanceDays || 0 }} 天</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>

    <!-- ECharts 可视化区域 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <!-- 情绪趋势图 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>情绪预警趋势（近30天）</span>
            </div>
          </template>
          <div ref="emotionTrendChart" style="width: 100%; height: 300px;"></div>
        </el-card>
      </el-col>

      <!-- 情绪类型分布 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>情绪类型分布（近30天）</span>
            </div>
          </template>
          <div ref="emotionDistChart" style="width: 100%; height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <!-- 考勤趋势图 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>考勤趋势（近30天）</span>
            </div>
          </template>
          <div ref="attendanceChart" style="width: 100%; height: 300px;"></div>
        </el-card>
      </el-col>

      <!-- 心愿趋势图 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>心愿记录趋势（近30天）</span>
            </div>
          </template>
          <div ref="blessingChart" style="width: 100%; height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 详细记录表格 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>情绪预警记录</span>
            </div>
          </template>
          <el-table :data="emotionWarnings" style="width: 100%" max-height="400">
            <el-table-column prop="content" label="内容" show-overflow-tooltip />
            <el-table-column prop="emotionType" label="情绪类型" width="120" />
            <el-table-column prop="warningLevel" label="警告级别" width="100">
              <template #default="scope">
                <el-tag :type="getWarningLevelType(scope.row.warningLevel)">
                  {{ scope.row.warningLevel }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="isProcessed" label="处理状态" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.isProcessed === 1 ? 'success' : 'warning'">
                  {{ scope.row.isProcessed === 1 ? '已处理' : '未处理' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="180">
              <template #default="scope">
                {{ formatDate(scope.row.createTime) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px; margin-bottom: 20px;">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>近期心愿记录</span>
            </div>
          </template>
          <el-table :data="blessings" style="width: 100%" max-height="400">
            <el-table-column prop="content" label="心愿内容" show-overflow-tooltip />
            <el-table-column prop="createTime" label="创建时间" width="180">
              <template #default="scope">
                {{ formatDate(scope.row.createTime) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { 
  getStudentDetail, 
  getEmotionTrend, 
  getEmotionDistribution,
  getUserWarnings,
  getAttendanceTrend,
  getTotalAttendanceDays,
  getBlessingTrend,
  getUserBlessings
} from '@/api'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const studentId = route.params.id

const studentInfo = ref(null)
const emotionWarnings = ref([])
const blessings = ref([])
const totalAttendanceDays = ref(0)

const emotionTrendChart = ref(null)
const emotionDistChart = ref(null)
const attendanceChart = ref(null)
const blessingChart = ref(null)

let emotionTrendInstance = null
let emotionDistInstance = null
let attendanceInstance = null
let blessingInstance = null

const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleString('zh-CN')
}

const getWarningLevelType = (level) => {
  const typeMap = {
    'low': 'success',
    'medium': 'warning',
    'high': 'danger'
  }
  return typeMap[level] || 'info'
}

const goBack = () => {
  router.back()
}

// 加载学生信息
const loadStudentInfo = async () => {
  try {
    studentInfo.value = await getStudentDetail(studentId)
  } catch (error) {
    ElMessage.error('加载学生信息失败')
    console.error(error)
  }
}

// 加载情绪预警数据
const loadEmotionData = async () => {
  try {
    // 获取情绪趋势
    const trend = await getEmotionTrend(studentId)
    renderEmotionTrendChart(trend)
    
    // 获取情绪分布
    const distribution = await getEmotionDistribution(studentId)
    renderEmotionDistChart(distribution)
    
    // 获取警告记录
    emotionWarnings.value = await getUserWarnings(studentId)
  } catch (error) {
    console.error('加载情绪数据失败:', error)
  }
}

// 加载考勤数据
const loadAttendanceData = async () => {
  try {
    // 获取考勤趋势
    const trend = await getAttendanceTrend(studentId)
    renderAttendanceChart(trend)
    
    // 获取总天数
    totalAttendanceDays.value = await getTotalAttendanceDays(studentId)
  } catch (error) {
    console.error('加载考勤数据失败:', error)
  }
}

// 加载心愿数据
const loadBlessingData = async () => {
  try {
    // 获取心愿趋势
    const trend = await getBlessingTrend(studentId)
    renderBlessingChart(trend)
    
    // 获取心愿记录
    blessings.value = await getUserBlessings(studentId)
  } catch (error) {
    console.error('加载心愿数据失败:', error)
  }
}

// 渲染情绪趋势图表
const renderEmotionTrendChart = (data) => {
  if (!emotionTrendChart.value) return
  
  emotionTrendInstance = echarts.init(emotionTrendChart.value)
  
  const dates = data.map(item => item.date)
  const counts = data.map(item => item.count)
  
  const option = {
    title: {
      text: '情绪预警次数',
      left: 'center',
      textStyle: {
        color: '#E6C45E', /* 柠檬黄 */
        fontSize: 14
      }
    },
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLabel: {
        rotate: 45
      }
    },
    yAxis: {
      type: 'value',
      minInterval: 1
    },
    series: [{
      data: counts,
      type: 'line',
      smooth: true,
      itemStyle: {
        color: '#E6C45E' /* 柠檬黄 */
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
    }]
  }
  
  emotionTrendInstance.setOption(option)
}

// 渲染情绪分布图表
const renderEmotionDistChart = (data) => {
  if (!emotionDistChart.value) return
  
  emotionDistInstance = echarts.init(emotionDistChart.value)
  
  const types = data.map(item => item.emotion_type)
  const counts = data.map(item => item.count)
  
  const option = {
    title: {
      text: '情绪类型占比',
      left: 'center',
      textStyle: {
        color: '#E6C45E', /* 柠檬黄 */
        fontSize: 14
      }
    },
    tooltip: {
      trigger: 'item'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [{
      type: 'pie',
      radius: '60%',
      data: data.map((item, index) => ({
        value: item.count,
        name: item.emotion_type
      })),
      emphasis: {
        itemStyle: {
          shadowBlur: 10,
          shadowOffsetX: 0,
          shadowColor: 'rgba(0, 0, 0, 0.5)'
        }
      },
      color: ['#E6C45E', '#F7E48A', '#D4B34D', '#C9A945', '#B89A3A'] /* 柠檬黄系列 */
    }]
  }
  
  emotionDistInstance.setOption(option)
}

// 渲染考勤趋势图表
const renderAttendanceChart = (data) => {
  if (!attendanceChart.value) return
  
  attendanceInstance = echarts.init(attendanceChart.value)
  
  const dates = data.map(item => item.date)
  const counts = data.map(item => item.count)
  
  const option = {
    title: {
      text: '考勤打卡次数',
      left: 'center',
      textStyle: {
        color: '#E6C45E', /* 柠檬黄 */
        fontSize: 14
      }
    },
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLabel: {
        rotate: 45
      }
    },
    yAxis: {
      type: 'value',
      minInterval: 1
    },
    series: [{
      data: counts,
      type: 'bar',
      itemStyle: {
        color: '#F7E48A' /* 浅柠檬黄 */
      }
    }]
  }
  
  attendanceInstance.setOption(option)
}

// 渲染心愿趋势图表
const renderBlessingChart = (data) => {
  if (!blessingChart.value) return
  
  blessingInstance = echarts.init(blessingChart.value)
  
  const dates = data.map(item => item.date)
  const counts = data.map(item => item.count)
  
  const option = {
    title: {
      text: '心愿发布次数',
      left: 'center',
      textStyle: {
        color: '#E6C45E', /* 柠檬黄 */
        fontSize: 14
      }
    },
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLabel: {
        rotate: 45
      }
    },
    yAxis: {
      type: 'value',
      minInterval: 1
    },
    series: [{
      data: counts,
      type: 'line',
      smooth: true,
      itemStyle: {
        color: '#F6BD16' /* 金黄色 */
      },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(246, 189, 22, 0.3)' },
            { offset: 1, color: 'rgba(246, 189, 22, 0.05)' }
          ]
        }
      }
    }]
  }
  
  blessingInstance.setOption(option)
}

onMounted(async () => {
  await loadStudentInfo()
  await loadEmotionData()
  await loadAttendanceData()
  await loadBlessingData()
  
  // 确保DOM更新后初始化图表
  await nextTick()
})
</script>

<style scoped>
.student-detail {
  width: 100%;
}

.card-header {
  font-weight: bold;
  color: #E6C45E; /* 柠檬黄 */
}
</style>

<template>
  <view class="page-container">
    <view class="header">
      <text class="header-title">步数统计鸭</text>
    </view>

    <view class="main-body">
      <view class="range-selector">
        <view 
          class="range-btn" 
          :class="{ active: range === 'week' }"
          @click="changeRange('week')"
        >近7天</view>
        <view 
          class="range-btn" 
          :class="{ active: range === 'month' }"
          @click="changeRange('month')"
        >近30天</view>
      </view>
      
      <view class="chart-card">
        <view class="chart-header">
          <view class="title-wrap">
            <view class="dot yellow"></view>
            <text class="chart-title">{{ range === 'week' ? '周' : '月' }}趋势分析</text>
          </view>
          <text class="target-tag">目标 8000 步</text>
        </view>

        <view class="chart-area">
          <view v-if="isEmpty" class="empty-state">
            <text class="empty-text">暂时还没有走动数据鸭</text>
          </view>
          <canvas
            v-else
            canvas-id="step-chart"
            id="step-chart"
            class="step-chart"
            @touchstart="handleTouchStart"
            @touchend="handleTouchEnd"
          ></canvas>
        </view>
      </view>
      
      <view class="stats-grid">
        <view class="stat-box highlight">
          <text class="stat-label">总步数</text>
          <text class="stat-value">{{ totalSteps }}</text>
        </view>
        <view class="stat-box">
          <text class="stat-label">平均每日</text>
          <text class="stat-value">{{ averageSteps }}</text>
        </view>
        <view class="stat-box">
          <text class="stat-label">最高记录</text>
          <text class="stat-value">{{ maxSteps }}</text>
        </view>
        <view class="stat-box">
          <text class="stat-label">消耗卡路里</text>
          <text class="stat-value">{{ totalCalories }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, watch, onMounted, computed, getCurrentInstance, nextTick } from 'vue';
import { stepApi } from '@/utils/api';

const props = defineProps({
  range: { type: String, default: 'week' }
});

const instance = getCurrentInstance();
const emit = defineEmits(['point-tap']);
const chartData = ref([]);
const isEmpty = ref(false);
const touchX = ref(0);
const range = ref(props.range);

// --- 计算属性 ---
const totalSteps = computed(() => chartData.value.reduce((sum, item) => sum + item.steps, 0));
const averageSteps = computed(() => chartData.value.length === 0 ? 0 : Math.round(totalSteps.value / chartData.value.length));
const maxSteps = computed(() => chartData.value.length === 0 ? 0 : Math.max(...chartData.value.map(item => item.steps)));
const totalCalories = computed(() => {
  const total = chartData.value.reduce((sum, item) => sum + parseFloat(item.calories || 0), 0);
  return total.toFixed(1);
});

const changeRange = (val) => {
  range.value = val;
  getChartData();
};

const getStepHistory = async () => {
  try {
    const today = new Date();
    const endDate = today.toISOString().split('T')[0];
    const startDate = new Date();
    startDate.setDate(today.getDate() - (range.value === 'week' ? 6 : 29));
    const startDateStr = startDate.toISOString().split('T')[0];
    
    const records = await stepApi.getStepRecordsByDateRange(startDateStr, endDate);
    
    const historyMap = {};
    records.forEach(record => {
      historyMap[record.record_date] = {
        steps: record.steps || 0,
        calories: (record.steps * 0.04).toFixed(1)
      };
    });
    return historyMap;
  } catch (error) {
    console.error('获取步数失败:', error);
    return {};
  }
};

const getChartData = async () => {
  const allHistory = await getStepHistory();
  const now = new Date();
  const days = range.value === 'week' ? 7 : 30;
  const tempData = [];
  
  for (let i = days - 1; i >= 0; i--) {
    const targetDate = new Date(now);
    targetDate.setDate(now.getDate() - i);
    const dateStr = targetDate.toISOString().split('T')[0];
    tempData.push({
      date: dateStr,
      steps: allHistory[dateStr]?.steps || 0,
      calories: allHistory[dateStr]?.calories || 0
    });
  }
  chartData.value = tempData;
  isEmpty.value = tempData.every(item => item.steps === 0);
  
  // 关键：等待 DOM 渲染后再绘图
  if (!isEmpty.value) {
    nextTick(() => {
      setTimeout(renderChart, 200); 
    });
  }
};

const renderChart = () => {
  const ctx = uni.createCanvasContext('step-chart', instance);
  const query = uni.createSelectorQuery().in(instance);
  
  query.select('.step-chart').boundingClientRect(rect => {
    if (!rect) return;
    const { width, height } = rect;
    
    const padding = { top: 30, right: 20, bottom: 40, left: 40 };
    const chartW = width - padding.left - padding.right;
    const chartH = height - padding.top - padding.bottom;
    
    const maxDataVal = Math.max(...chartData.value.map(item => item.steps), 0);
    const maxVal = maxDataVal < 8000 ? 10000 : maxDataVal + 2000;
    const stepY = chartH / maxVal;
    const barWidth = (chartW / chartData.value.length) * 0.6;
    const barGap = (chartW / chartData.value.length) * 0.4;

    // 1. 背景线
    ctx.setStrokeStyle('#F7F0D5');
    ctx.setLineWidth(1);
    for (let i = 0; i <= 4; i++) {
      const y = padding.top + chartH - (i * chartH / 4);
      ctx.beginPath();
      ctx.moveTo(padding.left, y);
      ctx.lineTo(width - padding.right, y);
      ctx.stroke();
      ctx.setFillStyle('#B3A47D');
      ctx.setFontSize(10);
      ctx.fillText(Math.round(maxVal * i / 4), 5, y + 4);
    }

    // 2. 目标线
    const targetY = padding.top + chartH - (8000 * stepY);
    ctx.setStrokeStyle('#E6C45E');
    ctx.setLineDash([4, 4], 0);
    ctx.beginPath();
    ctx.moveTo(padding.left, targetY);
    ctx.lineTo(width - padding.right, targetY);
    ctx.stroke();
    ctx.setLineDash([0, 0], 0); // 重置虚线

    // 3. 柱状图
    chartData.value.forEach((item, index) => {
      const x = padding.left + index * (barWidth + barGap) + barGap / 2;
      const barHeight = Math.max(item.steps * stepY, 2); // 即使0步也画个小点或设高度
      const y = padding.top + chartH - barHeight;
      
      // 渐变
      const gradient = ctx.createLinearGradient(x, y, x, y + barHeight);
      gradient.addColorStop(0, '#FFD700');
      gradient.addColorStop(1, '#FFEBA4');
      ctx.setFillStyle(gradient);
      
      // 这里的 roundRect 在某些小程序基座可能不兼容，改为 rect 或手动绘制
      ctx.fillRect(x, y, barWidth, barHeight);
      
      // X 轴日期
      if (range.value === 'week' || index % 5 === 0) {
        const d = item.date.split('-').slice(1).join('/');
        ctx.setFillStyle('#B3A47D');
        ctx.setFontSize(10);
        ctx.setTextAlign('center');
        ctx.fillText(d, x + barWidth / 2, height - 10);
      }
    });

    ctx.draw(); // 必须调用 draw() 才能在小程序显示
  }).exec();
};

const handleTouchStart = (e) => {
  touchX.value = e.touches[0].x;
};

const handleTouchEnd = () => {
  const query = uni.createSelectorQuery().in(instance);
  query.select('.step-chart').boundingClientRect(rect => {
    if (!rect) return;
    const paddingLeft = 40;
    const chartW = rect.width - paddingLeft - 20;
    const itemWidth = chartW / chartData.value.length;
    const idx = Math.floor((touchX.value - paddingLeft) / itemWidth);
    
    if (idx >= 0 && idx < chartData.value.length) {
      uni.showToast({
        title: `${chartData.value[idx].date}: ${chartData.value[idx].steps}步`,
        icon: 'none'
      });
    }
  }).exec();
};

onMounted(() => {
  getChartData();
});
</script>

<style scoped>
.page-container {
  min-height: 100vh;
  background-color: #FFFDF5;
}
.header {
  background-color: #E6C45E;
  padding: 60rpx 20rpx 40rpx;
  text-align: center;
}
.header-title {
  color: #FFF;
  font-size: 36rpx;
  font-weight: bold;
}
.main-body { padding: 30rpx; }

.range-selector {
  display: flex;
  background-color: #F7F0D5;
  border-radius: 50rpx;
  padding: 10rpx;
  margin-bottom: 40rpx;
}
.range-btn {
  flex: 1;
  text-align: center;
  padding: 15rpx 0;
  font-size: 26rpx;
  color: #B3A47D;
  border-radius: 40rpx;
}
.range-btn.active {
  background-color: #FFF;
  color: #E6C45E;
  font-weight: bold;
}

.chart-card {
  background-color: #FFF;
  border-radius: 30rpx;
  padding: 30rpx;
  box-shadow: 0 10rpx 30rpx rgba(220, 210, 170, 0.2);
  margin-bottom: 30rpx;
}
.chart-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 30rpx;
}
.chart-area {
  width: 100%;
  height: 400rpx; /* 确保有固定高度 */
}
.step-chart {
  width: 100%;
  height: 100%;
  display: block; /* 防止 inline 导致的间隙 */
}

.stats-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20rpx;
}
.stat-box {
  background: #FFF;
  padding: 30rpx;
  border-radius: 20rpx;
  border: 1rpx solid #F0E6CC;
}
.stat-value {
  font-size: 40rpx;
  font-weight: bold;
  color: #E6C45E;
  display: block;
}
.stat-label {
  font-size: 24rpx;
  color: #B3A47D;
}
</style>
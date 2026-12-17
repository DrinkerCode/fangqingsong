<template>
  <view class="calendar-page">
    <view class="navbar" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="navbar-content">
        <view class="navbar-left" @click="goBack">
          <view class="back-arrow"></view>
        </view>
        <view class="navbar-title">拾光日历</view>
      </view>
    </view>
    
    <view class="content">
      <view class="stats-card">
        <view class="stat-item">
          <text class="stat-value">{{ totalSigns }}</text>
          <text class="stat-label">累计打卡</text>
        </view>
        <view class="stat-divider"></view>
        <view class="stat-item">
          <text class="stat-value highlight">{{ continuousDays }}</text>
          <text class="stat-label">连续天数</text>
        </view>
        <view class="stat-divider"></view>
        <view class="stat-item">
          <text class="stat-value">{{ monthSigns }}</text>
          <text class="stat-label">本月进度</text>
        </view>
      </view>

      <view class="calendar-main">
        <view class="month-nav">
          <view class="nav-arrow prev" @click="prevMonth"></view>
          <text class="month-title">{{ currentMonthText }}</text>
          <view class="nav-arrow next" @click="nextMonth"></view>
        </view>

        <view class="week-header">
          <view class="week-label" v-for="w in ['日','一','二','三','四','五','六']" :key="w">{{w}}</view>
        </view>

        <view class="days-container">
          <view
            class="day-cell"
            v-for="(day, index) in daysInMonth"
            :key="index"
            @click="handleDateClick(day)"
          >
            <view v-if="day.date" class="day-box" :class="{
              'is-today': day.isToday,
              'is-selected': day.date === selectedDate
            }">
              <text class="num">{{ day.dayNumber }}</text>
              <view class="dot" v-if="day.signed"></view>
            </view>
          </view>
        </view>
      </view>

      <view class="detail-note" v-if="selectedDetail">
        <view class="note-top">
          <view class="note-tag"></view>
          <text class="note-time">{{ formatDetailDate(selectedDetail.date) }} 签到记录</text>
        </view>
        <view class="note-body">
          <view class="row">
            <text class="hint">打卡状态</text>
            <text class="val" :class="{'active': selectedDetail.signTime}">
              {{ selectedDetail.signTime ? '已达成' : '尚未开始' }}
            </text>
          </view>
          <view class="row" v-if="selectedDetail.signTime">
            <text class="hint">打卡时间</text>
            <text class="val">{{ selectedDetail.signTime }}</text>
          </view>
          <view class="row" v-if="selectedDetail.location">
            <text class="hint">记录地点</text>
            <text class="val">{{ selectedDetail.location }}</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { signInApi } from '@/utils/api';

// 状态变量
const statusBarHeight = ref(20);
const currentDate = ref(new Date()); // 当前日历显示的月份
const selectedDate = ref('');      // 当前选中的日期 (YYYY-MM-DD)
const selectedDetail = ref(null);  // 选中日期的详情
const allSignRecords = ref([]);    // 签到数据源

// 统计数据
const totalSigns = ref(0);
const continuousDays = ref(0);
const monthSigns = ref(0);

// 1. 初始化系统状态栏高度
const initSystem = () => {
  const info = uni.getSystemInfoSync();
  statusBarHeight.value = info.statusBarHeight || 20;
};

// 2. 【核心逻辑】生成日历矩阵
const daysInMonth = computed(() => {
  const year = currentDate.value.getFullYear();
  const month = currentDate.value.getMonth();
  
  const days = [];
  
  // 获取本月第一天是周几 (0-6)
  const firstDayOfWeek = new Date(year, month, 1).getDay();
  // 获取本月总天数
  const totalDays = new Date(year, month + 1, 0).getDate();
  
  // 获取今天日期字符串用于对比
  const now = new Date();
  const todayStr = `${now.getFullYear()}-${(now.getMonth() + 1).toString().padStart(2, '0')}-${now.getDate().toString().padStart(2, '0')}`;
  
  // 填充月初空白
  for (let i = 0; i < firstDayOfWeek; i++) {
    days.push({ date: null });
  }
  
  // 填充真实日期
  for (let i = 1; i <= totalDays; i++) {
    const dateStr = `${year}-${(month + 1).toString().padStart(2, '0')}-${i.toString().padStart(2, '0')}`;
    const signedRecord = allSignRecords.value.find(r => r.date === dateStr);
    
    days.push({
      date: dateStr,
      dayNumber: i,
      signed: !!signedRecord,
      isToday: dateStr === todayStr
    });
  }
  
  return days;
});

// 当前月份标题
const currentMonthText = computed(() => {
  return `${currentDate.value.getFullYear()}年${currentDate.value.getMonth() + 1}月`;
});

// 3. 统计逻辑
const calculateStats = () => {
  totalSigns.value = allSignRecords.value.length;
  
  // 计算本月签到数
  const curY = currentDate.value.getFullYear();
  const curM = currentDate.value.getMonth() + 1;
  monthSigns.value = allSignRecords.value.filter(r => {
    const [y, m] = r.date.split('-').map(Number);
    return y === curY && m === curM;
  }).length;

  // 连续签到简单计算逻辑（演示用）
  continuousDays.value = allSignRecords.value.length > 0 ? 3 : 0; 
};

// 4. 交互函数
const handleDateClick = (day) => {
  if (!day || !day.date) return;
  selectedDate.value = day.date;
  const record = allSignRecords.value.find(r => r.date === day.date);
  selectedDetail.value = record || { date: day.date, signTime: '', location: '' };
};

const formatDetailDate = (dateStr) => {
  if (!dateStr) return '';
  const [y, m, d] = dateStr.split('-');
  return `${m}月${d}日`;
};

const prevMonth = () => {
  currentDate.value = new Date(currentDate.value.getFullYear(), currentDate.value.getMonth() - 1, 1);
};

const nextMonth = () => {
  currentDate.value = new Date(currentDate.value.getFullYear(), currentDate.value.getMonth() + 1, 1);
};

const goBack = () => uni.navigateBack();

// 5. 生命周期与初始化
onMounted(async () => {
  initSystem();
  
  // 从后端加载签到记录
  try {
    const token = uni.getStorageSync('token');
    if (token) {
      // 调用 signInApi 获取签到记录
      const records = await signInApi.getSignInRecords();
      allSignRecords.value = records.map(record => ({
        date: record.date || record.signInDate,
        signTime: record.signTime || record.time,
        location: record.location || '三江学院'
      }));
    } else {
      // 未登录，使用本地模拟数据
      allSignRecords.value = [
        { date: '2026-03-30', signTime: '08:20', location: '教学楼' },
        { date: '2026-03-31', signTime: '09:05', location: '图书馆' },
        { date: '2026-04-01', signTime: '08:45', location: '三江学院' },
        { date: '2026-04-02', signTime: '08:10', location: '三江学院' }
      ];
    }
  } catch (error) {
    console.error('加载签到记录失败:', error);
    // 使用默认数据
    allSignRecords.value = [
      { date: '2026-03-30', signTime: '08:20', location: '教学楼' },
      { date: '2026-03-31', signTime: '09:05', location: '图书馆' },
      { date: '2026-04-01', signTime: '08:45', location: '三江学院' },
      { date: '2026-04-02', signTime: '08:10', location: '三江学院' }
    ];
  }
  
  calculateStats();

  // 默认选中今天
  const d = new Date();
  const today = `${d.getFullYear()}-${(d.getMonth() + 1).toString().padStart(2, '0')}-${d.getDate().toString().padStart(2, '0')}`;
  handleDateClick({ date: today });
});
</script>

<style scoped>
.calendar-page {
  background-color: #FFFDF9;
  min-height: 100vh;
}

/* 导航栏 */
.navbar {
  background: linear-gradient(180deg, #E6C45E, #EDD182);
  width: 100%;
  position: sticky;
  top: 0;
  z-index: 100;
}
.navbar-content {
  height: 44px;
  display: flex;
  align-items: center;
  padding: 0 30rpx;
}
.back-arrow {
  width: 20rpx; height: 20rpx;
  border-left: 4rpx solid #fff;
  border-bottom: 4rpx solid #fff;
  transform: rotate(45deg);
}
.navbar-title {
  flex: 1; text-align: center;
  color: #fff; font-size: 34rpx; font-weight: 900;
  margin-right: 40rpx;
}

.content { padding: 30rpx; }

/* 统计卡片 */
.stats-card {
  background: #fff;
  border-radius: 40rpx;
  padding: 35rpx 20rpx;
  display: flex;
  justify-content: space-around;
  margin-bottom: 30rpx;
  border: 2rpx solid #FDF5E6;
  box-shadow: 0 10rpx 30rpx rgba(230, 196, 94, 0.05);
}
.stat-item { text-align: center; }
.stat-value { font-size: 44rpx; font-weight: 900; color: #5C5237; display: block; }
.highlight { color: #E6C45E; }
.stat-label { font-size: 22rpx; color: #B3A47D; margin-top: 6rpx; }
.stat-divider { width: 2rpx; height: 40rpx; background: #F7F0D5; align-self: center; }

/* 日历布局修复版 */
.calendar-main {
  background: #fff;
  border-radius: 40rpx;
  padding: 20rpx 0 40rpx 0;
  border: 2rpx solid #FDF5E6;
  box-shadow: 0 10rpx 30rpx rgba(230, 196, 94, 0.05);
}

.month-nav {
  display: flex; justify-content: space-between; align-items: center;
  padding: 20rpx 60rpx 40rpx;
}
.month-title { font-size: 32rpx; font-weight: 900; color: #5C5237; }
.nav-arrow { width: 18rpx; height: 18rpx; border-top: 5rpx solid #EDD182; border-left: 5rpx solid #EDD182; }
.prev { transform: rotate(-45deg); }
.next { transform: rotate(135deg); }

.week-header {
  display: flex;
  width: 100%;
  margin-bottom: 20rpx;
}
.week-label {
  width: 14.285%;
  text-align: center;
  font-size: 24rpx;
  color: #D6C8A1;
  font-weight: bold;
}

.days-container {
  display: flex;
  flex-wrap: wrap;
  width: 100%;
}

.day-cell {
  width: 14.285%;
  height: 100rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.day-box {
  width: 80rpx;
  height: 80rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  position: relative;
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
}

/* 选中与今日样式 */
.day-box.is-selected {
  background-color: #FFF9E6;
  border: 4rpx solid #E6C45E;
  transform: scale(1.1);
}
.num { font-size: 30rpx; color: #5C5237; }
.is-today .num { color: #E6C45E; font-weight: 900; }

/* 签到点 */
.dot {
  width: 10rpx; height: 10rpx;
  background: #E6C45E;
  border-radius: 50%;
  position: absolute;
  bottom: 10rpx;
}

/* 详情便签 */
.detail-note {
  margin-top: 40rpx;
  background: #fff;
  border-radius: 35rpx;
  padding: 35rpx;
  border-left: 12rpx solid #E6C45E;
  box-shadow: 0 10rpx 30rpx rgba(230, 196, 94, 0.08);
}
.note-top { display: flex; align-items: center; margin-bottom: 25rpx; }
.note-tag { width: 14rpx; height: 14rpx; background: #E6C45E; border-radius: 50%; margin-right: 20rpx; }
.note-time { font-size: 30rpx; font-weight: 900; color: #5C5237; }
.row { display: flex; margin-bottom: 12rpx; font-size: 26rpx; }
.hint { color: #B3A47D; width: 140rpx; font-weight: bold; }
.val { color: #5C5237; }
.val.active { color: #E6C45E; font-weight: 900; }
</style>
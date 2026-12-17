<template>
  <view class="records-page">
    <view class="navbar" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="navbar-content">
        <view class="back-btn" @click="goBack"></view>
        <text class="navbar-title">签到记录</text>
      </view>
    </view>
    
    <view class="content">
      <!-- 统计卡片 -->
      <view class="stats-card">
        <view class="stats-header">
          <text class="stats-title">累计签到</text>
          <text class="stats-count">{{ totalDays }}<text class="stats-unit">天</text></text>
        </view>
        <view class="stats-sub">
          <text>本月已签到 {{ currentMonthDays }} 天</text>
        </view>
      </view>
      
      <!-- 记录列表 -->
      <view class="records-section">
        <view class="section-title">签到记录</view>
        
        <view v-if="loading" class="loading-state">
          <view class="loading-spinner"></view>
          <text class="loading-txt">加载中...</text>
        </view>
        
        <view v-else-if="records.length === 0" class="empty-state">
          <view class="empty-icon"></view>
          <text class="empty-txt">暂无签到记录</text>
        </view>
        
        <view v-else class="records-list">
          <view v-for="(item, index) in records" :key="index" class="records-item">
            <view class="item-left">
              <view class="item-dot" :class="{ 'active': item.status === 1 }"></view>
              <view class="item-info">
                <text class="item-location">{{ item.location || '三江学院' }}</text>
                <text class="item-time">{{ formatTime(item.signTime) }}</text>
              </view>
            </view>
            <view class="item-right">
              <text class="item-date">{{ formatDate(item.signTime) }}</text>
              <text class="item-status" :class="{ 'signed': item.status === 1 }">
                {{ item.status === 1 ? '已签到' : '未签到' }}
              </text>
            </view>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { signInRecordsApi } from '@/utils/api';
import { onShow } from '@dcloudio/uni-app';

const statusBarHeight = ref(20);
const records = ref([]);
const totalDays = ref(0);
const currentMonthDays = ref(0);
const loading = ref(false);

// 格式化日期（MM/DD）
const formatDate = (timeStr) => {
  if (!timeStr) return '';
  const date = new Date(timeStr);
  const month = (date.getMonth() + 1).toString().padStart(2, '0');
  const day = date.getDate().toString().padStart(2, '0');
  return `${month}/${day}`;
};

// 格式化时间（HH:mm）
const formatTime = (timeStr) => {
  if (!timeStr) return '';
  const date = new Date(timeStr);
  const hours = date.getHours().toString().padStart(2, '0');
  const minutes = date.getMinutes().toString().padStart(2, '0');
  return `${hours}:${minutes}`;
};

// 加载签到记录
const loadRecords = async () => {
  loading.value = true;
  
  try {
    const token = uni.getStorageSync('token');
    if (!token) {
      console.log('未登录，使用本地数据');
      loadLocalData();
      return;
    }
    
    // 调用后端 API 获取签到记录
    const recordsList = await signInRecordsApi.getRecords();
    console.log('签到记录响应:', recordsList);
    
    records.value = recordsList || [];
    
    // 计算总天数
    totalDays.value = recordsList.length;
      
    // 计算本月天数
    const now = new Date();
    const currentMonth = now.getMonth();
    const currentYear = now.getFullYear();
      
    currentMonthDays.value = recordsList.filter(item => {
      const signDate = new Date(item.signTime);
      return signDate.getMonth() === currentMonth && 
             signDate.getFullYear() === currentYear;
    }).length;
      
    console.log('✓ 加载签到记录:', records.value.length, '条');
    console.log('总天数:', totalDays.value, '本月天数:', currentMonthDays.value);
  } catch (error) {
    console.error('加载签到记录失败:', error);
    loadLocalData();
  } finally {
    loading.value = false;
  }
};

// 加载本地数据（备用）
const loadLocalData = () => {
  const signInData = uni.getStorageSync('todaySignIn');
  if (signInData && signInData.isSigned) {
    records.value = [{
      id: 1,
      userId: 1,
      signTime: new Date().toISOString(),
      location: '三江学院宿舍',
      status: 1
    }];
    totalDays.value = 1;
    currentMonthDays.value = 1;
    console.log('✓ 使用本地签到数据');
  }
};

const goBack = () => uni.navigateBack();

// 页面显示时加载数据
onShow(() => {
  loadRecords();
});
</script>

<style scoped>
.records-page {
  background-color: #FFFDF9;
  min-height: 100vh;
}

/* 导航栏 */
.navbar {
  background: linear-gradient(180deg, #E6C45E, #EDD182);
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
.back-btn {
  width: 20rpx;
  height: 20rpx;
  border-left: 4rpx solid #fff;
  border-bottom: 4rpx solid #fff;
  transform: rotate(45deg);
}
.navbar-title {
  flex: 1;
  text-align: center;
  color: #fff;
  font-size: 34rpx;
  font-weight: 900;
  margin-right: 20rpx;
}

.content {
  padding: 30rpx;
}

/* 统计卡片 */
.stats-card {
  background: linear-gradient(135deg, #FFF9E6, #FFF);
  border-radius: 30rpx;
  padding: 40rpx 30rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 10rpx 30rpx rgba(230, 196, 94, 0.15);
  border: 2rpx solid #FDF5E6;
}
.stats-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15rpx;
}
.stats-title {
  font-size: 28rpx;
  color: #B3A47D;
  font-weight: bold;
}
.stats-count {
  font-size: 56rpx;
  font-weight: 900;
  color: #E6C45E;
}
.stats-unit {
  font-size: 24rpx;
  margin-left: 8rpx;
}
.stats-sub {
  font-size: 24rpx;
  color: #D6C8A1;
  text-align: right;
}

/* 记录区域 */
.records-section {
  background-color: #fff;
  border-radius: 30rpx;
  padding: 30rpx;
  box-shadow: 0 10rpx 30rpx rgba(0, 0, 0, 0.05);
}
.section-title {
  font-size: 30rpx;
  font-weight: 900;
  color: #5C5237;
  margin-bottom: 25rpx;
  padding-left: 15rpx;
  border-left: 6rpx solid #E6C45E;
}

/* 加载状态 */
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80rpx 0;
}
.loading-spinner {
  width: 60rpx;
  height: 60rpx;
  border: 4rpx solid #FDF5E6;
  border-top-color: #E6C45E;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}
@keyframes spin {
  to { transform: rotate(360deg); }
}
.loading-txt {
  margin-top: 20rpx;
  font-size: 26rpx;
  color: #B3A47D;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80rpx 0;
}
.empty-icon {
  width: 120rpx;
  height: 120rpx;
  background-color: #FDF5E6;
  border-radius: 50%;
  margin-bottom: 20rpx;
  position: relative;
}
.empty-icon::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 60rpx;
  height: 60rpx;
  border: 4rpx solid #D6C8A1;
  border-radius: 50%;
}
.empty-txt {
  font-size: 26rpx;
  color: #B3A47D;
}

/* 记录列表 */
.records-list {
  display: flex;
  flex-direction: column;
}
.records-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 25rpx 0;
  border-bottom: 1rpx solid #F5F0E6;
}
.records-item:last-child {
  border-bottom: none;
}
.item-left {
  display: flex;
  align-items: center;
  flex: 1;
}
.item-dot {
  width: 16rpx;
  height: 16rpx;
  background-color: #D6C8A1;
  border-radius: 50%;
  margin-right: 20rpx;
  flex-shrink: 0;
}
.item-dot.active {
  background-color: #E6C45E;
  box-shadow: 0 0 10rpx #E6C45E;
}
.item-info {
  display: flex;
  flex-direction: column;
}
.item-location {
  font-size: 28rpx;
  font-weight: bold;
  color: #5C5237;
  margin-bottom: 8rpx;
}
.item-time {
  font-size: 24rpx;
  color: #B3A47D;
}
.item-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
}
.item-date {
  font-size: 26rpx;
  font-weight: bold;
  color: #5C5237;
  margin-bottom: 8rpx;
}
.item-status {
  font-size: 22rpx;
  color: #B3A47D;
  padding: 4rpx 12rpx;
  background-color: #F5F0E6;
  border-radius: 12rpx;
}
.item-status.signed {
  color: #E6C45E;
  background-color: #FFF9E6;
}
</style>

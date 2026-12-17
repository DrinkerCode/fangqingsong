<template>
  <view class="birthday-page">
    <view class="navbar">
      <view class="navbar-left" @click="goBack">
        <view class="back-arrow"></view>
      </view>
      <view class="navbar-title">填写生日</view>
      <view class="navbar-right"></view>
    </view>
    
    <view class="content">
      <view class="info-card">
        <view class="card-dot"></view>
        <text class="info-tips">完善生日信息，小鸭会记住你的重要时刻鸭</text>
      </view>

      <view class="form-container">
        <view class="form-item">
          <view class="form-label">选择出生日期</view>
          <picker mode="date" :value="selectedDate" start="1900-01-01" :end="endDate" @change="onDateChange">
            <view class="form-input">
              <text :class="{ 'placeholder': !selectedDate }">
                {{ selectedDate || '点击选择日期' }}
              </text>
              <view class="dropdown-triangle"></view>
            </view>
          </picker>
        </view>
        
        <button class="submit-btn" @click="submitBirthday">保存信息</button>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';

const selectedDate = ref('');

// 计算今天的日期，作为选择器的终点
const endDate = computed(() => {
  const now = new Date();
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`;
});

const onDateChange = (e) => {
  selectedDate.value = e.detail.value;
};

const submitBirthday = () => {
  if (!selectedDate.value) {
    uni.showToast({ title: '请先选择日期鸭', icon: 'none' });
    return;
  }
  
  const userInfo = uni.getStorageSync('userInfo') || {};
  uni.setStorageSync('userInfo', { ...userInfo, birthday: selectedDate.value });
  
  uni.showToast({ title: '已记住你的生日', icon: 'success' });
  
  setTimeout(() => {
    uni.navigateBack();
  }, 1000);
};

const goBack = () => {
  uni.navigateBack();
};

onMounted(() => {
  const userInfo = uni.getStorageSync('userInfo') || {};
  if (userInfo.birthday) {
    selectedDate.value = userInfo.birthday;
  }
});
</script>

<style scoped>
.birthday-page {
  background-color: #FFFDF5; /* 柠檬奶油背景 */
  min-height: 100vh;
  color: #5C5237;
}

/* 导航栏样式：对齐小黄鸭色系 */
.navbar {
  width: 100%;
  height: 88rpx;
  background-color: #E6C45E;
  position: fixed;
  top: 0;
  left: 0;
  z-index: 999;
  display: flex;
  align-items: center;
  padding: 0 30rpx;
  padding-top: var(--status-bar-height); /* 适配刘海屏 */
  box-sizing: content-box;
}

.navbar-left, .navbar-right { width: 80rpx; }

.back-arrow {
  width: 20rpx;
  height: 20rpx;
  border-left: 5rpx solid #FFFFFF;
  border-bottom: 5rpx solid #FFFFFF;
  transform: rotate(45deg);
}

.navbar-title {
  flex: 1;
  text-align: center;
  color: #FFFFFF;
  font-size: 34rpx;
  font-weight: 900;
}

/* 主内容区 */
.content {
  padding: 40rpx;
  padding-top: calc(100rpx + var(--status-bar-height) + 40rpx);
}

/* 提示卡片 */
.info-card {
  background-color: #FFFAEA;
  border: 1rpx solid #E6D9B8;
  border-radius: 24rpx;
  padding: 24rpx 30rpx;
  margin-bottom: 40rpx;
  display: flex;
  align-items: center;
}

.card-dot {
  width: 12rpx;
  height: 12rpx;
  background-color: #E6C45E;
  border-radius: 50%;
  margin-right: 20rpx;
}

.info-tips {
  font-size: 24rpx;
  color: #8F815E;
  font-weight: bold;
}

/* 表单容器 */
.form-container {
  background-color: #FFFFFF;
  border-radius: 36rpx;
  padding: 50rpx 40rpx;
  box-shadow: 0 8rpx 30rpx rgba(220, 210, 170, 0.15);
  border: 1rpx solid #F0E6CC;
}

.form-label {
  font-size: 30rpx;
  font-weight: bold;
  color: #5C5237;
  margin-bottom: 24rpx;
  display: block;
}

.form-input {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100rpx;
  border: 2rpx solid #F7F0D5;
  border-radius: 24rpx;
  padding: 0 30rpx;
  background-color: #FFFDF5;
}

.form-input text {
  font-size: 30rpx;
  color: #5C5237;
}

.form-input .placeholder {
  color: #D6C8A1;
}

.dropdown-triangle {
  width: 0;
  height: 0;
  border-left: 10rpx solid transparent;
  border-right: 10rpx solid transparent;
  border-top: 12rpx solid #D6C8A1;
}

/* 提交按钮：标志性黄色 */
.submit-btn {
  width: 100%;
  height: 100rpx;
  line-height: 100rpx;
  background-color: #E6C45E;
  color: #FFFFFF;
  border-radius: 28rpx;
  font-size: 32rpx;
  font-weight: 900;
  border: none;
  margin-top: 50rpx;
  box-shadow: 0 6rpx 20rpx rgba(230, 196, 94, 0.3);
}

.submit-btn:active {
  transform: scale(0.98);
  background-color: #D9B341;
}
</style>